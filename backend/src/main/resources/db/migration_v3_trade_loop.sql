-- ============================================================
-- 校园二手交易平台 v3 交易闭环完善迁移脚本
-- 覆盖：订单接单锁定/拒绝取消/面交收货/售出标记、求购发布、消息推送提醒、交易纠纷举报
-- ============================================================
USE `second_hand_trading`;
SET NAMES utf8mb4;

-- 1. 扩展 sh_idle_item 状态说明（1在售、2已下架、0已删除、3草稿箱、4交易锁定、5已售出）
ALTER TABLE `sh_idle_item`
  MODIFY COLUMN `idle_status` tinyint NOT NULL COMMENT '状态（发布1、下架2、删除0、草稿箱3、交易锁定4、已售出5）';

-- 2. 扩展 sh_order：当面交易/约定时间/备注/拒单取消原因/接单交接完成时间轴
ALTER TABLE `sh_order`
  MODIFY COLUMN `order_status` tinyint NOT NULL COMMENT '订单状态（0待卖家接单、1已接单待面交、2已交接待收货、3已完成、4已取消、5卖家已拒绝）',
  ADD COLUMN `trade_type` tinyint NOT NULL DEFAULT 1 COMMENT '交易方式（1校内当面交易、2在线模拟支付）' AFTER `payment_way`,
  ADD COLUMN `meetup_time` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '约定校内自提时间' AFTER `trade_type`,
  ADD COLUMN `order_remark` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '买家下单备注/议价说明' AFTER `meetup_time`,
  ADD COLUMN `cancel_reason` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '取消或卖家拒绝原因' AFTER `order_remark`,
  ADD COLUMN `accept_time` datetime NULL DEFAULT NULL COMMENT '卖家接单锁定时间' AFTER `payment_time`,
  ADD COLUMN `deliver_time` datetime NULL DEFAULT NULL COMMENT '卖家确认交接时间' AFTER `accept_time`,
  ADD COLUMN `finish_time` datetime NULL DEFAULT NULL COMMENT '买家确认收货完成时间' AFTER `deliver_time`,
  ADD INDEX `idx_order_idle_status`(`idle_id`, `order_status`),
  ADD INDEX `idx_order_user_status`(`user_id`, `order_status`);

-- 历史已支付订单默认标注为在线模拟支付
UPDATE `sh_order` SET `trade_type` = 2 WHERE `payment_status` = 1;

-- 3. 扩展 sh_report：支持订单交易纠纷举报与违规商品反馈双场景
ALTER TABLE `sh_report`
  ADD COLUMN `order_id` bigint NULL DEFAULT NULL COMMENT '关联订单ID（交易纠纷举报时填写）' AFTER `idle_id`,
  ADD COLUMN `report_scene` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT 'IDLE_VIOLATION' COMMENT '举报场景（IDLE_VIOLATION违规商品反馈、ORDER_DISPUTE交易纠纷举报）' AFTER `target_user_id`,
  ADD INDEX `idx_report_order`(`order_id`);

-- 4. 扩展 sh_chat_message 消息类型注释（新增 4=议价卡片）
ALTER TABLE `sh_chat_message`
  MODIFY COLUMN `msg_type` tinyint NOT NULL DEFAULT 1 COMMENT '消息类型（1文本、2图片、3自提约定、4议价卡片）';

-- 5. 新增校内求购发布表 sh_wanted_item
CREATE TABLE IF NOT EXISTS `sh_wanted_item` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '自增主键',
  `user_id` bigint NOT NULL COMMENT '发布求购的买家用户ID',
  `title` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '求购标题',
  `description` varchar(1024) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '求购详情与成色规格要求',
  `category_label` int NOT NULL COMMENT '分类标签（1数码科技、2教材书籍、3生活用品、4运动健身、5毕业闲置）',
  `max_price` decimal(10, 2) NOT NULL DEFAULT 0.00 COMMENT '期望最高预算（元）',
  `item_condition` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '9成新' COMMENT '期望最低成色',
  `trade_place` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '期望校内自提地点',
  `status` tinyint NOT NULL DEFAULT 1 COMMENT '状态（1求购中、2已求到、0已删除）',
  `create_time` datetime NOT NULL COMMENT '发布时间',
  `update_time` datetime NOT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_wanted_status_time`(`status`, `create_time`) USING BTREE,
  INDEX `idx_wanted_user`(`user_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '校内求购信息表' ROW_FORMAT = DYNAMIC;

INSERT INTO `sh_wanted_item` (`user_id`, `title`, `description`, `category_label`, `max_price`, `item_condition`, `trade_place`, `status`, `create_time`, `update_time`)
SELECT * FROM (
  SELECT 38 AS user_id, '求购高等数学同济第七版上下册教材' AS title, '希望笔记整洁、无缺页，附带习题全解更佳，可在图书馆一楼大厅当面验书自提。' AS description, 2 AS category_label, 35.00 AS max_price, '9成新' AS item_condition, '图书馆 一楼大厅' AS trade_place, 1 AS status, NOW() AS create_time, NOW() AS update_time
  UNION ALL
  SELECT 39, '急求宿舍用护眼台灯/折叠小桌板', '九成新以上，支持充插两用优先，女生宿舍9号楼或一食堂门口自提都可以。', 3, 50.00, '95新', '女生宿舍 9号楼 一层', 1, NOW(), NOW()
  UNION ALL
  SELECT 36, '求购二手静音机械键盘或蓝牙鼠标', '平时写代码用，希望按键无双击、成色良好，支持南门菜鸟驿站或男生宿舍11号楼面交验货。', 1, 160.00, '9成新', '男生宿舍 11号楼 一楼大厅', 1, NOW(), NOW()
) AS seed
WHERE NOT EXISTS (SELECT 1 FROM `sh_wanted_item` LIMIT 1);

-- 6. 新增全站消息推送提醒表 sh_notification（新咨询 / 新订单 / 新评价 / 系统通知）
CREATE TABLE IF NOT EXISTS `sh_notification` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '自增主键',
  `user_id` bigint NOT NULL COMMENT '接收用户ID',
  `type` varchar(24) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '提醒类型（CONSULT新咨询、ORDER新订单与动态、REVIEW新评价、SYSTEM系统通知）',
  `title` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '提醒标题',
  `content` varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '提醒正文',
  `related_id` bigint NULL DEFAULT NULL COMMENT '关联业务ID',
  `related_url` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '前端点击跳转路由',
  `is_read` tinyint NOT NULL DEFAULT 0 COMMENT '是否已读（0未读、1已读）',
  `create_time` datetime NOT NULL COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_notify_user_read`(`user_id`, `is_read`, `create_time`) USING BTREE,
  INDEX `idx_notify_user_type`(`user_id`, `type`, `create_time`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '全站消息推送提醒表' ROW_FORMAT = DYNAMIC;
