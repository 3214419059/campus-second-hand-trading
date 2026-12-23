-- ============================================================
-- 校园二手交易平台 v2 业务扩展迁移脚本（四大核心模块）
-- ============================================================
USE `second_hand_trading`;
SET NAMES utf8mb4;

-- 1. 扩展 sh_user：学号/工号、校园邮箱、实名认证与信用积分
ALTER TABLE `sh_user`
  ADD COLUMN `student_no` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '学号/工号',
  ADD COLUMN `campus_email` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '校园邮箱',
  ADD COLUMN `real_name` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '真实姓名',
  ADD COLUMN `college` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '所属院系',
  ADD COLUMN `campus_card_url` varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '校园卡认证图片URL',
  ADD COLUMN `auth_status` tinyint NOT NULL DEFAULT 0 COMMENT '校园身份认证状态（0未认证、1审核中、2已认证、3已驳回）',
  ADD COLUMN `auth_remark` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '认证审核备注',
  ADD COLUMN `credit_score` int NOT NULL DEFAULT 100 COMMENT '信用积分（初始100，范围0-120）',
  ADD UNIQUE INDEX `uk_student_no`(`student_no`),
  ADD UNIQUE INDEX `uk_campus_email`(`campus_email`);

-- 为存量测试用户补全校园学号、校园邮箱与已认证状态，便于直接演示交易闭环
UPDATE `sh_user` SET `student_no` = '2022010036', `campus_email` = 'xiaoxin@campus.edu.cn', `real_name` = '林小新', `college` = '计算机学院', `auth_status` = 2, `credit_score` = 100 WHERE `id` = 36;
UPDATE `sh_user` SET `student_no` = '2022010037', `campus_email` = 'shanshan@campus.edu.cn', `real_name` = '陈山山', `college` = '软件学院', `auth_status` = 2, `credit_score` = 100 WHERE `id` = 37;
UPDATE `sh_user` SET `student_no` = '2022010038', `campus_email` = 'xuanhua@campus.edu.cn', `real_name` = '张美美', `college` = '外国语学院', `auth_status` = 2, `credit_score` = 100 WHERE `id` = 38;
UPDATE `sh_user` SET `student_no` = '2022010039', `campus_email` = 'nana@campus.edu.cn', `real_name` = '李娜', `college` = '经济管理学院', `auth_status` = 2, `credit_score` = 100 WHERE `id` = 39;
UPDATE `sh_user` SET `student_no` = '2022010040', `campus_email` = 'zhangxiaozhang@campus.edu.cn', `real_name` = '张洪', `college` = '机械工程学院', `auth_status` = 2, `credit_score` = 100 WHERE `id` = 40;
UPDATE `sh_user` SET `student_no` = '2022010043', `campus_email` = 'zhangliang@campus.edu.cn', `real_name` = '张亮', `college` = '电子信息学院', `auth_status` = 2, `credit_score` = 100 WHERE `id` = 43;

-- 2. 扩展 sh_idle_item：商品成色（idle_status 新增 3=草稿箱）
ALTER TABLE `sh_idle_item`
  ADD COLUMN `item_condition` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '9成新' COMMENT '商品成色（全新/99新/95新/9成新/8成新及以下）' AFTER `idle_label`;

-- 3. 新增浏览历史表 sh_browse_history
CREATE TABLE IF NOT EXISTS `sh_browse_history` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '自增主键',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `idle_id` bigint NOT NULL COMMENT '商品ID',
  `view_time` datetime NOT NULL COMMENT '最近浏览时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_user_idle`(`user_id`, `idle_id`) USING BTREE,
  INDEX `idx_user_time`(`user_id`, `view_time`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '用户浏览历史表' ROW_FORMAT = DYNAMIC;

-- 4. 新增站内 IM 聊天消息表 sh_chat_message
CREATE TABLE IF NOT EXISTS `sh_chat_message` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '自增主键',
  `sender_id` bigint NOT NULL COMMENT '发送者用户ID',
  `receiver_id` bigint NOT NULL COMMENT '接收者用户ID',
  `idle_id` bigint NULL DEFAULT NULL COMMENT '关联商品ID',
  `content` varchar(1024) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '消息内容',
  `msg_type` tinyint NOT NULL DEFAULT 1 COMMENT '消息类型（1文本、2图片、3自提约定）',
  `is_read` tinyint NOT NULL DEFAULT 0 COMMENT '是否已读（0未读、1已读）',
  `create_time` datetime NOT NULL COMMENT '发送时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_sender_receiver`(`sender_id`, `receiver_id`, `create_time`) USING BTREE,
  INDEX `idx_receiver_read`(`receiver_id`, `is_read`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '站内即时聊天消息表' ROW_FORMAT = DYNAMIC;

-- 5. 新增订单双向评价表 sh_order_review
CREATE TABLE IF NOT EXISTS `sh_order_review` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '自增主键',
  `order_id` bigint NOT NULL COMMENT '订单ID',
  `idle_id` bigint NOT NULL COMMENT '商品ID',
  `reviewer_id` bigint NOT NULL COMMENT '评价人用户ID',
  `reviewee_id` bigint NOT NULL COMMENT '被评价人用户ID',
  `reviewer_role` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '评价人角色（BUYER/SELLER）',
  `rating` tinyint NOT NULL COMMENT '评分（1-5星）',
  `content` varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '评价内容',
  `credit_delta` int NOT NULL DEFAULT 0 COMMENT '本次评价导致的信用分变动',
  `create_time` datetime NOT NULL COMMENT '评价时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_order_reviewer`(`order_id`, `reviewer_id`) USING BTREE,
  INDEX `idx_reviewee`(`reviewee_id`, `create_time`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '订单双向评价表' ROW_FORMAT = DYNAMIC;

-- 6. 新增用户举报表 sh_report
CREATE TABLE IF NOT EXISTS `sh_report` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '自增主键',
  `reporter_id` bigint NOT NULL COMMENT '举报人用户ID',
  `idle_id` bigint NOT NULL COMMENT '被举报商品ID',
  `target_user_id` bigint NOT NULL COMMENT '被举报卖家ID',
  `reason_type` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '举报类型',
  `reason_detail` varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '举报详情说明',
  `evidence_urls` varchar(1024) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '证据图片JSON数组',
  `status` tinyint NOT NULL DEFAULT 0 COMMENT '处理状态（0待处理、1成立并已下架、2已驳回）',
  `handle_remark` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '管理员处理说明',
  `handler_id` bigint NULL DEFAULT NULL COMMENT '处理管理员ID',
  `create_time` datetime NOT NULL COMMENT '举报时间',
  `handle_time` datetime NULL DEFAULT NULL COMMENT '处理时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_report_status`(`status`, `create_time`) USING BTREE,
  INDEX `idx_report_idle`(`idle_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '用户举报表' ROW_FORMAT = DYNAMIC;

-- 7. 新增敏感词库表 sh_sensitive_word
CREATE TABLE IF NOT EXISTS `sh_sensitive_word` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '自增主键',
  `word` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '敏感词',
  `category` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '违规违禁' COMMENT '词库分类',
  `enabled` tinyint NOT NULL DEFAULT 1 COMMENT '是否启用（1启用、0停用）',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_word`(`word`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '平台敏感词库表' ROW_FORMAT = DYNAMIC;

INSERT IGNORE INTO `sh_sensitive_word` (`word`, `category`, `enabled`) VALUES
  ('代考', '学术违规', 1),
  ('替考', '学术违规', 1),
  ('论文代写', '学术违规', 1),
  ('毕业论文代做', '学术违规', 1),
  ('假证', '违法违禁', 1),
  ('办证', '违法违禁', 1),
  ('管制刀具', '危险违禁', 1),
  ('烟花爆竹', '危险违禁', 1),
  ('赌博', '违法违禁', 1),
  ('刷单', '欺诈广告', 1),
  ('高利贷', '非法金融', 1),
  ('校园贷', '非法金融', 1),
  ('微信号加我', '站外引流', 1),
  ('走私', '违法违禁', 1),
  ('盗版光盘', '侵权违禁', 1);
