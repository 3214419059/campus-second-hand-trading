package com.campus.secondhand;

import com.campus.secondhand.common.enums.ErrorMsg;
import com.campus.secondhand.config.AliyunOssProperties;
import com.campus.secondhand.config.DeepSeekProperties;
import com.campus.secondhand.dto.ChatBargainRespondDTO;
import com.campus.secondhand.dto.ChatSendDTO;
import com.campus.secondhand.dto.IdleItemQueryDTO;
import com.campus.secondhand.dto.ReportCreateDTO;
import com.campus.secondhand.dto.WantedItemCreateDTO;
import com.campus.secondhand.dto.WantedItemQueryDTO;
import com.campus.secondhand.dto.WantedItemUpdateDTO;
import com.campus.secondhand.entity.Admin;
import com.campus.secondhand.entity.ChatMessage;
import com.campus.secondhand.entity.IdleItem;
import com.campus.secondhand.entity.Notification;
import com.campus.secondhand.entity.Order;
import com.campus.secondhand.entity.Report;
import com.campus.secondhand.entity.User;
import com.campus.secondhand.entity.WantedItem;
import com.campus.secondhand.exception.BusinessException;
import com.campus.secondhand.security.JwtUtil;
import com.campus.secondhand.security.LoginSessionService;
import com.campus.secondhand.security.LoginUser;
import com.campus.secondhand.security.TokenBlacklistService;
import com.campus.secondhand.security.VerifyCodeService;
import com.campus.secondhand.service.ChatService;
import com.campus.secondhand.service.FileService;
import com.campus.secondhand.service.IdleItemService;
import com.campus.secondhand.service.NotificationService;
import com.campus.secondhand.service.OrderService;
import com.campus.secondhand.service.ReportService;
import com.campus.secondhand.service.UserService;
import com.campus.secondhand.service.WantedItemService;
import com.campus.secondhand.service.impl.FileServiceImpl;
import com.campus.secondhand.service.impl.OrderReviewServiceImpl;
import com.campus.secondhand.service.impl.UserServiceImpl;
import com.campus.secondhand.util.AliyunOssManager;
import com.campus.secondhand.util.DeepSeekImageClassifier;
import com.campus.secondhand.util.RedisCacheService;
import com.campus.secondhand.util.SensitiveWordFilter;
import com.campus.secondhand.vo.ImageClassifyVo;
import com.campus.secondhand.vo.PageVo;
import com.campus.secondhand.vo.UnreadSummaryVo;
import com.campus.secondhand.vo.UserProfileVo;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 应用上下文与核心组件（JWT / BCrypt / Redis / 阿里云 OSS / DFA敏感词 / 验证码 / 信用分 / DeepSeek分类）单元测试
 */
@SpringBootTest
class CampusTradingApplicationTests {

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private TokenBlacklistService tokenBlacklistService;

    @Autowired
    private LoginSessionService loginSessionService;

    @Autowired
    private FileService fileService;

    @Autowired
    private SensitiveWordFilter sensitiveWordFilter;

    @Autowired
    private VerifyCodeService verifyCodeService;

    @Autowired
    private DeepSeekImageClassifier deepSeekImageClassifier;

    @Autowired
    private UserService userService;

    @Autowired
    private IdleItemService idleItemService;

    @Autowired
    private OrderService orderService;

    @Autowired
    private WantedItemService wantedItemService;

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private ChatService chatService;

    @Autowired
    private ReportService reportService;

    @Autowired
    private RedisCacheService redisCacheService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void contextLoads() {
        assertNotNull(passwordEncoder);
        assertNotNull(jwtUtil);
        assertNotNull(tokenBlacklistService);
        assertNotNull(loginSessionService);
        assertNotNull(fileService);
        assertNotNull(sensitiveWordFilter);
        assertNotNull(verifyCodeService);
        assertNotNull(deepSeekImageClassifier);
        assertNotNull(userService);
    }

    @Test
    void bcryptEncodeAndMatch() {
        String encoded = passwordEncoder.encode("123456");
        assertTrue(encoded.startsWith("$2a$"));
        assertTrue(passwordEncoder.matches("123456", encoded));
        assertFalse(passwordEncoder.matches("wrong", encoded));
        assertTrue(passwordEncoder.matches("123456",
                "$2a$10$9DfL2Aa4vjUgREiHehEDt.qrzs7PktTFPH3vbcliRekmXdHiXQG0q"));
    }

    @Test
    void jwtPayloadContainsIdAndNicknameAndSupportsBlacklist() {
        String token = jwtUtil.generateToken(36L, "小新", LoginUser.ROLE_USER);
        LoginUser parsed = jwtUtil.parseToken(token);
        assertNotNull(parsed);
        assertEquals(36L, parsed.getId());
        assertEquals("小新", parsed.getNickname());
        assertEquals(LoginUser.ROLE_USER, parsed.getRole());
        assertFalse(tokenBlacklistService.isBlacklisted(parsed.getJti()));

        tokenBlacklistService.blacklist(parsed);
        assertTrue(tokenBlacklistService.isBlacklisted(parsed.getJti()));
        Long blacklistTtlSec = redisCacheService.getExpireSeconds("auth:token:blacklist:" + parsed.getJti());
        assertNotNull(blacklistTtlSec);
        assertTrue(blacklistTtlSec > 0 && blacklistTtlSec <= 86400, "黑名单 TTL 应不超过 24 小时，实际: " + blacklistTtlSec);
    }

    @Test
    void banningUserBlacklistsAllActiveTokensAndPreventsReuseAfterUnban() throws Exception {
        Long testUid = 900000000L + (System.currentTimeMillis() % 1000000L);
        LoginUser freshUser = null;
        try {
            // 模拟同一用户在多端登录产生两个活跃 Token + 一个未登记的历史 Token
            String legacyToken = jwtUtil.generateToken(testUid, "测试封禁用户", LoginUser.ROLE_USER);
            LoginUser legacyUser = jwtUtil.parseToken(legacyToken);

            String tokenA = jwtUtil.generateToken(testUid, "测试封禁用户", LoginUser.ROLE_USER);
            LoginUser userA = jwtUtil.parseToken(tokenA);
            tokenBlacklistService.registerActiveToken(userA);

            String tokenB = jwtUtil.generateToken(testUid, "测试封禁用户", LoginUser.ROLE_USER);
            LoginUser userB = jwtUtil.parseToken(tokenB);
            tokenBlacklistService.registerActiveToken(userB);

            assertFalse(tokenBlacklistService.isBlacklisted(userA));
            assertFalse(tokenBlacklistService.isBlacklisted(userB));

            // 稍作等待确保封禁时间戳晚于历史 Token 签发时间
            Thread.sleep(5);

            // 管理员封号：所有活跃 Token 立刻写入 Redis 黑名单 + 标记封禁状态
            int count = tokenBlacklistService.blacklistAllUserTokens(testUid);
            assertEquals(2, count);
            assertTrue(tokenBlacklistService.isUserBanned(testUid));
            assertTrue(tokenBlacklistService.isBlacklisted(userA.getJti()));
            assertTrue(tokenBlacklistService.isBlacklisted(userB.getJti()));
            assertTrue(tokenBlacklistService.isBlacklisted(userA));
            assertTrue(tokenBlacklistService.isBlacklisted(userB));
            assertTrue(tokenBlacklistService.isBlacklisted(legacyUser));

            // 管理员解封后：旧 Token 仍永久处于黑名单不可复活，但重新登录签发的新 Token 可正常使用
            Thread.sleep(5);
            tokenBlacklistService.clearUserBannedFlag(testUid);
            assertFalse(tokenBlacklistService.isUserBanned(testUid));
            assertTrue(tokenBlacklistService.isBlacklisted(userA));
            assertTrue(tokenBlacklistService.isBlacklisted(userB));
            assertTrue(tokenBlacklistService.isBlacklisted(legacyUser));

            String freshToken = jwtUtil.generateToken(testUid, "测试封禁用户", LoginUser.ROLE_USER);
            freshUser = jwtUtil.parseToken(freshToken);
            tokenBlacklistService.registerActiveToken(freshUser);
            assertFalse(tokenBlacklistService.isBlacklisted(freshUser));
        } finally {
            if (freshUser != null) {
                tokenBlacklistService.blacklist(freshUser);
            }
            tokenBlacklistService.clearUserBannedFlag(testUid);
        }
    }

    @Test
    void loginSessionSavesAndRemovesUserAndAdminInRedis() {
        User testUser = new User();
        testUser.setId(999999L);
        testUser.setAccountNumber("19900000000");
        testUser.setNickname("测试同学");
        testUser.setUserPassword("should-not-be-stored");

        loginSessionService.saveUser(testUser);
        User cachedUser = loginSessionService.getUser(999999L);
        assertNotNull(cachedUser);
        assertEquals("测试同学", cachedUser.getNickname());
        assertNull(cachedUser.getUserPassword());
        loginSessionService.removeUser(999999L);
        assertNull(loginSessionService.getUser(999999L));

        Admin testAdmin = new Admin();
        testAdmin.setId(999999L);
        testAdmin.setAccountNumber("testadmin");
        testAdmin.setAdminName("测试管理员");
        testAdmin.setAdminPassword("should-not-be-stored");

        loginSessionService.saveAdmin(testAdmin);
        Admin cachedAdmin = loginSessionService.getAdmin(999999L);
        assertNotNull(cachedAdmin);
        assertEquals("测试管理员", cachedAdmin.getAdminName());
        assertNull(cachedAdmin.getAdminPassword());
        loginSessionService.removeAdmin(999999L);
        assertNull(loginSessionService.getAdmin(999999L));
    }

    @Test
    void aliyunOssUrlAndFileValidationWorkCorrectly() {
        AliyunOssProperties props = new AliyunOssProperties();
        props.setEndpoint("https://oss-cn-hangzhou.aliyuncs.com/");
        props.setBucketName("campus-demo-bucket");
        props.setAccessKeyId("test-id");
        props.setAccessKeySecret("test-secret");

        AliyunOssManager manager = new AliyunOssManager(props);
        String url = manager.buildPublicUrl("campus-secondhand/2026/12/22/demo.jpg");
        assertEquals("https://campus-demo-bucket.oss-cn-hangzhou.aliyuncs.com/campus-secondhand/2026/12/22/demo.jpg", url);
        assertEquals("campus-secondhand/2026/12/22/demo.jpg", manager.extractObjectKey(url));
        assertNull(manager.extractObjectKey("https://evil.example.com/campus-secondhand/demo.jpg"));

        // 校验非法扩展名拦截
        MockMultipartFile badFile = new MockMultipartFile(
                "file", "hack.exe", "application/octet-stream", new byte[]{1, 2, 3});
        BusinessException ex = assertThrows(BusinessException.class, () -> fileService.uploadImage(badFile));
        assertEquals(ErrorMsg.FILE_TYPE_ERROR, ex.getErrorMsg());

        // 未填写真实 OSS 密钥时应抛出清晰的配置提示异常（使用独立未配置实例，避免触发真实 Bucket 上传）
        AliyunOssProperties unconfiguredProps = new AliyunOssProperties();
        unconfiguredProps.setEnabled(true);
        FileServiceImpl unconfiguredFileService = new FileServiceImpl(
                unconfiguredProps, new AliyunOssManager(unconfiguredProps));
        MockMultipartFile validImg = new MockMultipartFile(
                "file", "photo.jpg", "image/jpeg", new byte[]{1, 2, 3, 4});
        BusinessException ossEx = assertThrows(BusinessException.class,
                () -> unconfiguredFileService.uploadImage(validImg));
        assertEquals(ErrorMsg.FILE_OSS_NOT_CONFIGURED, ossEx.getErrorMsg());
    }

    @Test
    void dfaSensitiveWordFilterDetectsAndIgnoresCorrectly() {
        List<String> hits = sensitiveWordFilter.findSensitiveWords("期末代考、论文代写，绝不涉校园贷，再来一次代考");
        assertTrue(hits.contains("代考"));
        assertTrue(hits.contains("论文代写"));
        assertTrue(hits.contains("校园贷"));
        assertEquals(3, hits.size()); // 去重保序
        assertTrue(sensitiveWordFilter.containsSensitiveWord("低价出售管制刀具一把"));

        assertFalse(sensitiveWordFilter.containsSensitiveWord("九成新高等数学同济第七版，图书馆一楼门口自提"));
        assertTrue(sensitiveWordFilter.findSensitiveWords("").isEmpty());

        // 独立实例验证自定义词库与大小写不敏感匹配
        SensitiveWordFilter custom = new SensitiveWordFilter(null);
        custom.buildTrie(List.of("TestBad", "违规词"));
        assertEquals(List.of("testbad", "违规词"), custom.findSensitiveWords("包含 testbad 和 违规词 的文案"));
    }

    @Test
    void campusVerifyCodeValidatesEmailAndConsumesOnce() {
        // 非校园邮箱应被拦截
        BusinessException badEmailEx = assertThrows(BusinessException.class,
                () -> verifyCodeService.sendCode("register", "student@gmail.com"));
        assertEquals(ErrorMsg.EMAIL_FORMAT_ERROR, badEmailEx.getErrorMsg());

        // 合法校园邮箱发送、错误码拒绝、正确码一次性消费
        String email = "junit_test_" + System.currentTimeMillis() + "@campus.edu.cn";
        String code = verifyCodeService.sendCode("register", email);
        assertNotNull(code);
        assertTrue(code.matches("\\d{6}"));

        assertFalse(verifyCodeService.verifyAndConsume("register", email, "000000"));
        assertFalse(verifyCodeService.verifyAndConsume("login", email, code)); // 场景隔离
        assertTrue(verifyCodeService.verifyAndConsume("register", email, code));
        assertFalse(verifyCodeService.verifyAndConsume("register", email, code)); // 不可二次复用
    }

    @Test
    @Transactional
    void creditScoreCalculationLevelAndBoundsWorkCorrectly() {
        // 评分与信用分动态变动规则校验（+2/+1/0/-3/-5）
        assertEquals(2, OrderReviewServiceImpl.calculateCreditDelta((byte) 5));
        assertEquals(1, OrderReviewServiceImpl.calculateCreditDelta((byte) 4));
        assertEquals(0, OrderReviewServiceImpl.calculateCreditDelta((byte) 3));
        assertEquals(-3, OrderReviewServiceImpl.calculateCreditDelta((byte) 2));
        assertEquals(-5, OrderReviewServiceImpl.calculateCreditDelta((byte) 1));

        // 信用等级分段校验
        assertEquals("信用极好", UserServiceImpl.resolveCreditLevel(115));
        assertEquals("信用优秀", UserServiceImpl.resolveCreditLevel(100));
        assertEquals("信用良好", UserServiceImpl.resolveCreditLevel(85));
        assertEquals("信用一般", UserServiceImpl.resolveCreditLevel(65));
        assertEquals("信用较低", UserServiceImpl.resolveCreditLevel(40));

        // 数据库层 0~120 边界钳制验证（@Transactional 自动回滚，finally 清理 Redis 缓存防脏读）
        User existing = userService.getUser(36L);
        assertNotNull(existing);
        try {
            userService.adjustCreditScore(36L, 50);
            assertEquals(120, userService.getUser(36L).getCreditScore());
            assertDoesNotThrow(() -> userService.assertCreditScoreForPublish(36L));

            // 降至 59 分时应被发布门槛（60分）拦截
            userService.adjustCreditScore(36L, -61);
            assertEquals(59, userService.getUser(36L).getCreditScore());
            BusinessException lowEx = assertThrows(BusinessException.class,
                    () -> userService.assertCreditScoreForPublish(36L));
            assertEquals(ErrorMsg.CREDIT_SCORE_TOO_LOW, lowEx.getErrorMsg());

            // 恢复至 60 分时应允许发布
            userService.adjustCreditScore(36L, 1);
            assertEquals(60, userService.getUser(36L).getCreditScore());
            assertDoesNotThrow(() -> userService.assertCreditScoreForPublish(36L));

            userService.adjustCreditScore(36L, -200);
            assertEquals(0, userService.getUser(36L).getCreditScore());
        } finally {
            loginSessionService.removeUser(36L);
            redisCacheService.evictUserProfile(36L);
        }
    }

    @Test
    void deepSeekImageClassifierFallbackAndResponseParsingWork() throws Exception {
        // 1. 未配置 API Key 时的本地语义兜底测试（使用独立未配置实例保证确定性）
        DeepSeekProperties unconfigured = new DeepSeekProperties();
        unconfigured.setEnabled(true);
        unconfigured.setApiKey("");
        DeepSeekImageClassifier fallbackClassifier = new DeepSeekImageClassifier(unconfigured, objectMapper);

        ImageClassifyVo digital = fallbackClassifier.classifyByImageUrl("https://oss.example.com/a.jpg", "二手 MacBook 笔记本电脑");
        assertEquals(1, digital.getIdleLabel());
        assertEquals("数码科技", digital.getCategoryName());
        assertEquals("fallback", digital.getSource());

        ImageClassifyVo book = fallbackClassifier.classifyByImageUrl("https://oss.example.com/b.jpg", "考研数学真题教材");
        assertEquals(2, book.getIdleLabel());
        assertEquals("教材书籍", book.getCategoryName());

        ImageClassifyVo sport = fallbackClassifier.classifyByImageUrl("https://oss.example.com/c.jpg", "尤尼克斯羽毛球拍");
        assertEquals(4, sport.getIdleLabel());
        assertEquals("运动健身", sport.getCategoryName());

        ImageClassifyVo grad = fallbackClassifier.classifyByImageUrl("https://oss.example.com/d.jpg", "大四毕业宿舍清仓打包");
        assertEquals(5, grad.getIdleLabel());
        assertEquals("毕业闲置", grad.getCategoryName());

        ImageClassifyVo notice = fallbackClassifier.classifyByImageUrl("https://oss.example.com/e.jpg", "图书馆失物招领公告");
        assertEquals(6, notice.getIdleLabel());
        assertEquals("校园公告", notice.getCategoryName());

        ImageClassifyVo daily = fallbackClassifier.classifyByImageUrl("https://oss.example.com/f.jpg", "宿舍折叠收纳箱");
        assertEquals(3, daily.getIdleLabel());
        assertEquals("生活用品", daily.getCategoryName());

        // 2. DeepSeek OpenAI 兼容 Chat Completions 响应解析测试（字符串 content + Markdown 包裹 + 数组 content + 越界修正）
        String stringContentResp = """
                {
                  "id": "chatcmpl-test-1",
                  "model": "deepseek-flash",
                  "choices": [
                    {
                      "index": 0,
                      "message": {
                        "role": "assistant",
                        "content": "```json\\n{\\"idleLabel\\": 1, \\"suggestedTitle\\": \\"九五新机械键盘\\", \\"suggestedDescription\\": \\"自用无线机械键盘，外观整洁无明显磨损，支持校内当面验货自提。\\", \\"suggestedCondition\\": \\"95新\\", \\"confidence\\": 0.96, \\"reason\\": \\"识别到机械键盘外观\\"}\\n```"
                      }
                    }
                  ]
                }
                """;
        String extracted1 = deepSeekImageClassifier.extractOutputText(stringContentResp);
        assertNotNull(extracted1);
        ImageClassifyVo parsed1 = deepSeekImageClassifier.parseResultJson(extracted1);
        assertEquals(1, parsed1.getIdleLabel());
        assertEquals("数码科技", parsed1.getCategoryName());
        assertEquals("九五新机械键盘", parsed1.getSuggestedTitle());
        assertNotNull(parsed1.getSuggestedDescription());
        assertTrue(parsed1.getSuggestedDescription().contains("机械键盘"));
        assertEquals("95新", parsed1.getSuggestedCondition());
        assertEquals(0.96, parsed1.getConfidence(), 0.001);
        assertEquals("deepseek", parsed1.getSource());

        String arrayContentResp = """
                {
                  "id": "chatcmpl-test-2",
                  "model": "deepseek-flash",
                  "choices": [
                    {
                      "index": 0,
                      "message": {
                        "role": "assistant",
                        "content": [
                          {
                            "type": "text",
                            "text": "{\\"idleLabel\\": 99, \\"suggestedTitle\\": \\"未知物品\\", \\"suggestedCondition\\": \\"很新\\", \\"confidence\\": 1.5, \\"reason\\": \\"测试边界修正\\"}"
                          }
                        ]
                      }
                    }
                  ]
                }
                """;
        String extracted2 = deepSeekImageClassifier.extractOutputText(arrayContentResp);
        assertNotNull(extracted2);
        ImageClassifyVo parsed2 = deepSeekImageClassifier.parseResultJson(extracted2);
        assertEquals(3, parsed2.getIdleLabel()); // 非法标签默认归类 3
        assertEquals("9成新", parsed2.getSuggestedCondition()); // 非法成色默认归类 9成新
        assertEquals(1.0, parsed2.getConfidence(), 0.001); // 置信度钳制上限 1.0
        assertNotNull(parsed2.getSuggestedDescription()); // 未提供描述时自动生成兜底文案
        assertEquals("deepseek", parsed2.getSource());
    }

    @Test
    void searchIdleItemsExcludesCurrentUserOwnItems() {
        IdleItemQueryDTO allQuery = new IdleItemQueryDTO();
        allQuery.setPage(1);
        allQuery.setNums(50);
        PageVo<IdleItem> allResult = idleItemService.searchIdleItems(allQuery);
        assertFalse(allResult.getList().isEmpty());
        Long targetUserId = allResult.getList().get(0).getUserId();

        IdleItemQueryDTO excludeQuery = new IdleItemQueryDTO();
        excludeQuery.setPage(1);
        excludeQuery.setNums(50);
        excludeQuery.setExcludeUserId(targetUserId);
        PageVo<IdleItem> filteredResult = idleItemService.searchIdleItems(excludeQuery);

        assertTrue(filteredResult.getList().stream().noneMatch(item -> targetUserId.equals(item.getUserId())));
        assertTrue(filteredResult.getCount() < allResult.getCount());
    }

    @Test
    @Transactional
    void orderStateMachineAcceptLockRejectCancelAndConfirmSoldWorks() {
        Long sellerId = 36L;
        Long buyerA = 37L;
        Long buyerB = 38L;

        // 1. 卖家发布测试闲置
        IdleItem item = new IdleItem();
        item.setUserId(sellerId);
        item.setIdleName("单元测试-算法导论第四版");
        item.setIdleDetails("九五新教材，图书馆一楼面交");
        item.setPictureList("[]");
        item.setIdlePrice(new BigDecimal("48.00"));
        item.setIdlePlace("图书馆 一楼大厅");
        item.setIdleLabel(2);
        item.setItemCondition("95新");
        item.setIdleStatus((byte) 1);
        item.setReleaseTime(new Date());
        assertTrue(idleItemService.addIdleItem(item));
        assertNotNull(item.getId());

        // 2. 两位买家同时下单：商品此时仍保持在售(1)，等待卖家接单
        Order orderA = new Order();
        orderA.setOrderNumber("TEST_A_" + System.currentTimeMillis());
        orderA.setUserId(buyerA);
        orderA.setIdleId(item.getId());
        orderA.setOrderPrice(new BigDecimal("45.00"));
        orderA.setTradeType(Order.TRADE_TYPE_FACE_TO_FACE);
        orderA.setMeetupTime("今天下午 17:30");
        assertTrue(orderService.addOrder(orderA));
        assertEquals((byte) 1, idleItemService.getIdleItem(item.getId()).getIdleStatus());

        Order orderB = new Order();
        orderB.setOrderNumber("TEST_B_" + System.currentTimeMillis());
        orderB.setUserId(buyerB);
        orderB.setIdleId(item.getId());
        orderB.setOrderPrice(new BigDecimal("48.00"));
        orderB.setTradeType(Order.TRADE_TYPE_FACE_TO_FACE);
        assertTrue(orderService.addOrder(orderB));

        // 3. 卖家接单买家A -> 商品锁定(4)，竞争订单B自动拒绝(5)
        Order accepted = orderService.acceptOrder(orderA.getId(), sellerId);
        assertEquals(Order.STATUS_ACCEPTED_MEETUP, accepted.getOrderStatus());
        assertNotNull(accepted.getAcceptTime());
        assertEquals((byte) 4, idleItemService.getIdleItem(item.getId()).getIdleStatus());
        assertEquals(Order.STATUS_REJECTED, orderService.getOrder(orderB.getId()).getOrderStatus());

        // 4. 取消已接单订单A -> 商品自动解锁恢复在售(1)
        Order canceled = orderService.cancelOrder(orderA.getId(), buyerA, false, "改约其他教材");
        assertEquals(Order.STATUS_CANCELED, canceled.getOrderStatus());
        assertEquals((byte) 1, idleItemService.getIdleItem(item.getId()).getIdleStatus());

        // 5. 新订单走完整成交闭环：下单 -> 接单锁定(4) -> 当面交接(2) -> 确认收货(3) -> 商品自动标记售出(5)
        Order orderC = new Order();
        orderC.setOrderNumber("TEST_C_" + System.currentTimeMillis());
        orderC.setUserId(buyerA);
        orderC.setIdleId(item.getId());
        orderC.setOrderPrice(new BigDecimal("45.00"));
        orderC.setTradeType(Order.TRADE_TYPE_FACE_TO_FACE);
        assertTrue(orderService.addOrder(orderC));

        orderService.acceptOrder(orderC.getId(), sellerId);
        Order delivered = orderService.deliverOrder(orderC.getId(), sellerId);
        assertEquals(Order.STATUS_DELIVERED, delivered.getOrderStatus());

        Order completed = orderService.confirmReceipt(orderC.getId(), buyerA);
        assertEquals(Order.STATUS_COMPLETED, completed.getOrderStatus());
        assertEquals((byte) 1, completed.getPaymentStatus());
        assertEquals((byte) 5, idleItemService.getIdleItem(item.getId()).getIdleStatus());

        // 6. 校验个人主页历史成交统计已计入本次完成订单
        UserProfileVo sellerProfile = userService.getUserProfile(sellerId);
        assertTrue(sellerProfile.getSoldCount() >= 1);
        assertTrue(sellerProfile.getTotalDealCount() >= sellerProfile.getSoldCount());
        assertTrue(sellerProfile.getSoldOrders().stream().anyMatch(o -> o.getId().equals(orderC.getId())));

        // 7. 校验订单交易纠纷举报
        ReportCreateDTO dispute = new ReportCreateDTO();
        dispute.setOrderId(orderC.getId());
        dispute.setReasonType("实物成色与描述严重不符");
        dispute.setReasonDetail("测试交易纠纷关联订单");
        Report savedReport = reportService.submitReport(buyerA, dispute);
        assertEquals(Report.SCENE_ORDER_DISPUTE, savedReport.getReportScene());
        assertEquals(orderC.getId(), savedReport.getOrderId());
        assertEquals(sellerId, savedReport.getTargetUserId());
    }

    @Test
    @Transactional
    void wantedItemNotificationAndImBargainLoopWorks() {
        Long buyerId = 38L;
        Long sellerId = 36L;

        // 1. 求购发布敏感词拦截 + 正常发布/检索/标记已求到
        WantedItemCreateDTO badDto = new WantedItemCreateDTO();
        badDto.setTitle("找期末代考");
        badDto.setDescription("违规测试");
        badDto.setCategoryLabel(2);
        badDto.setMaxPrice(new BigDecimal("100.00"));
        badDto.setTradePlace("图书馆");
        assertThrows(BusinessException.class, () -> wantedItemService.createWantedItem(buyerId, badDto));

        WantedItemCreateDTO okDto = new WantedItemCreateDTO();
        okDto.setTitle("求购单元测试数据结构教材");
        okDto.setDescription("严蔚敏版，九成新以上");
        okDto.setCategoryLabel(2);
        okDto.setMaxPrice(new BigDecimal("28.00"));
        okDto.setItemCondition("9成新");
        okDto.setTradePlace("图书馆 一楼大厅");
        WantedItem created = wantedItemService.createWantedItem(buyerId, okDto);
        assertNotNull(created.getId());

        WantedItemQueryDTO q = new WantedItemQueryDTO();
        q.setKeyword("单元测试数据结构");
        PageVo<WantedItem> found = wantedItemService.searchWantedItems(q);
        assertTrue(found.getList().stream().anyMatch(w -> w.getId().equals(created.getId())));

        WantedItemUpdateDTO upd = new WantedItemUpdateDTO();
        upd.setId(created.getId());
        upd.setStatus(WantedItem.STATUS_FULFILLED);
        WantedItem fulfilled = wantedItemService.updateWantedItem(buyerId, upd);
        assertEquals(WantedItem.STATUS_FULFILLED, fulfilled.getStatus());

        // 2. IM 议价卡片发送与卖家同意响应 + 通知未读统计
        ChatSendDTO bargainSend = new ChatSendDTO();
        bargainSend.setReceiverId(sellerId);
        bargainSend.setIdleId(135L);
        bargainSend.setMsgType((byte) 4);
        bargainSend.setContent("{\"price\":\"25.00\",\"note\":\"25元今天自提可以吗\",\"idleName\":\"Python\"}");
        ChatMessage bargainMsg = chatService.sendMessage(buyerId, bargainSend);
        assertNotNull(bargainMsg.getId());
        assertTrue(bargainMsg.getContent().contains("PENDING"));

        ChatBargainRespondDTO respond = new ChatBargainRespondDTO();
        respond.setMessageId(bargainMsg.getId());
        respond.setAccepted(true);
        respond.setReplyNote("同意25元成交");
        ChatMessage acceptedMsg = chatService.respondBargain(sellerId, respond);
        assertTrue(acceptedMsg.getContent().contains("ACCEPTED"));

        // 校验买家收到 CONSULT 通知并且未读统计 > 0
        List<Notification> buyerNotifs = notificationService.getMyNotifications(buyerId, Notification.TYPE_CONSULT, 10);
        assertFalse(buyerNotifs.isEmpty());
        UnreadSummaryVo summary = notificationService.getUnreadSummary(buyerId);
        assertTrue(summary.getConsultUnread() >= 1);
        assertTrue(summary.getTotalUnread() >= 1);
    }

    @Test
    void hotDataRedisCacheWithRandomTtlAndEvictionWorks() {
        String testKey = "cache:test:hot:" + System.currentTimeMillis();
        java.util.concurrent.atomic.AtomicInteger loadCounter = new java.util.concurrent.atomic.AtomicInteger(0);
        try {
            // 1. 首次访问触发回源加载并写入 Redis（随机 TTL 120~240 秒），第二次访问直接命中缓存
            String first = redisCacheService.getOrLoad(testKey, String.class, 120, 240, () -> {
                loadCounter.incrementAndGet();
                return "cached-hot-value";
            });
            assertEquals("cached-hot-value", first);
            assertEquals(1, loadCounter.get());

            Long ttl = redisCacheService.getExpireSeconds(testKey);
            assertNotNull(ttl);
            assertTrue(ttl >= 100 && ttl <= 240, "随机 TTL 应位于合理区间内，实际: " + ttl);

            String second = redisCacheService.getOrLoad(testKey, String.class, 120, 240, () -> {
                loadCounter.incrementAndGet();
                return "should-not-reload";
            });
            assertEquals("cached-hot-value", second);
            assertEquals(1, loadCounter.get());

            // 2. 缓存失效后再次访问重新加载
            redisCacheService.evict(testKey);
            String third = redisCacheService.getOrLoad(testKey, String.class, 120, 240, () -> {
                loadCounter.incrementAndGet();
                return "reloaded-value";
            });
            assertEquals("reloaded-value", third);
            assertEquals(2, loadCounter.get());

            // 3. 验证真实高频接口首次访问自动写入 Redis 且带随机 TTL（个人主页 + 分类统计 + 商品详情）
            redisCacheService.evictUserProfile(36L);
            UserProfileVo profile = userService.getUserProfile(36L);
            assertNotNull(profile);
            Long profileTtl = redisCacheService.getExpireSeconds(redisCacheService.userProfileKey(36L));
            assertNotNull(profileTtl);
            assertTrue(profileTtl > 0 && profileTtl <= 480);

            redisCacheService.evictStatsCategory();
            List<java.util.Map<String, Object>> stats = idleItemService.getCategoryStatistics();
            assertNotNull(stats);
            Long statsTtl = redisCacheService.getExpireSeconds(RedisCacheService.KEY_STATS_CATEGORY);
            assertNotNull(statsTtl);
            assertTrue(statsTtl > 0 && statsTtl <= 900);

            // 4. 验证列表缓存版本号递增使旧 Key 立即切换
            String listKeyBefore = redisCacheService.idleListKey("page=1");
            redisCacheService.bumpIdleListVersion();
            String listKeyAfter = redisCacheService.idleListKey("page=1");
            assertNotEquals(listKeyBefore, listKeyAfter);
        } finally {
            redisCacheService.evict(testKey);
        }
    }
}
