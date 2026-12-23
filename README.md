# 校园二手闲置交易平台（Campus Second-Hand Trading Platform）

面向本校师生的全栈校园二手闲置流转社区，采用 **Spring Boot 3 + Vue 3 + Element Plus + MySQL 8 + Redis + WebSocket + 阿里云 OSS + DeepSeek Flash** 构建，完整覆盖从「校园邮箱注册 → 实名认证 → 发布/求购 → 站内 IM 议价 → 接单锁货 → 校内自提成交 → 双向评价信用分 → 纠纷裁决与封号强退」的全交易闭环。

---

## 核心特性

### 1. 用户身份、信用分与安全鉴权
- **校园邮箱验证与直连后缀**：注册页与邮箱验证码登录页直连 `@campus.edu.cn` 后缀，Redis 5 分钟有效（开发模式支持回显验证码）。
- **无状态 JWT + Redis 鉴权**：BCrypt 密码加密、Redis 登录态缓存、Token 黑名单。
- **管理员封号立即踢下线**：封号瞬间将该用户全部多端活跃 Token 写入 Redis 黑名单并设置用户级撤销时间线，同时通过 WebSocket 推送 `FORCE_LOGOUT` 强制断开连接，前端弹窗强退并清理本地登录态；解封后旧 Token 仍不可复活。
- **校园实名认证与信用分准入**：支持校园卡提交与后台审核；可配置发布商品最低信用分门槛（默认 `>= 60` 分，`campus.auth.min-credit-score-for-publish`），低于 60 分仅可存草稿、禁止发布或重新上架。

### 2. 商品发布、AI 辅助分类与多维检索
- **DeepSeek Flash 图像识别辅助分类**：上传商品实拍图（直传阿里云 OSS）自动调用 `deepseek-flash` 推荐分类、标题与成色，未配置 API Key 或网络异常时自动平滑降级为本地语义兜底。
- **草稿箱与毕业生批量发布**：支持单件发布/编辑、草稿暂存、毕业生一键批量清仓，以及在售(1)/下架(2)/草稿(3)/交易锁定(4)/已售出(5)全状态保护。
- **高频热点 Redis 缓存（随机 TTL）**：对商品详情、集市多维检索列表、公开个人主页、商品公开留言、求购广场列表及后台运营统计看板接入首次加载缓存与区间随机 TTL，写操作及交易状态流转自动精准失效。

### 3. 六环节交易闭环、求购广场与全站实时推送
- **校内求购广场**：支持发布求购需求、预算与自提点，卖家可一键「我有此物 · 私信报价」。
- **站内实时 IM 议价**：基于 WebSocket 单例客户端，支持实时聊天、结构化议价卡片（卖家同意/婉拒、达成后一键按议价金额下单）与自提点约定。
- **订单全状态机**：下单申请(0) → 卖家接单锁定商品(1, `idle=4`) / 卖家拒绝(5) → 当面交接(2) / 取消自动解锁(4, `idle=1`) → 买家确认收货(3, 自动标记已售出 `idle=5`) → 双向评价与信用分联动。
- **安全治理与管理后台**：DFA 敏感词初审、商品违规与订单交易纠纷举报、后台用户封禁/实名审核/商品订单/数据统计看板。

---

## 技术栈

| 层级 | 技术选型 |
| :--- | :--- |
| 后端 | Java 17、Spring Boot 3.3.6、Spring Security、MyBatis、WebSocket、JWT (jjwt)、Redis、HikariCP |
| 前端 | Vue 3.5、Vite 6、Element Plus、Vue Router 4、Axios、ECharts 5 |
| 存储与 AI | MySQL 8.0、Redis 6+、阿里云 OSS、DeepSeek Flash (`deepseek-flash`) |

---

## 目录结构

```text
second-handtrading/
├── backend/                                      # Spring Boot 3 后端
│   ├── second_hand_trading.sql                   # 最新全量数据库建库与演示数据 SQL（15 张表）
│   └── src/main/
│       ├── java/com/campus/secondhand/           # 后端源码（controller / service / mapper / security / util）
│       └── resources/
│           ├── application.yml                   # 公共配置（含信用分门槛、DeepSeek、JWT 配置）
│           ├── application-dev.yml               # 开发环境配置（支持自动引入 application-local.yml）
│           ├── application-local.example.yml     # 本地私钥配置模板
│           └── db/                               # schema.sql 与 v2/v3 增量迁移脚本
└── frontend/                                     # Vue 3 + Vite 前端
    ├── src/
    │   ├── api/                                  # 接口封装
    │   ├── components/                           # 前台页面与管理后台模块
    │   ├── styles/theme.css                      # 全站自然克制校园风设计令牌
    │   └── utils/                                # Axios 拦截器、Auth、WebSocket 客户端
    └── vite.config.js                            # 开发服务默认监听 8081 端口
```

---

## 快速开始

### 1. 环境准备
- JDK 17+、Maven 3.8+
- Node.js 18+、npm
- MySQL 8.0+、Redis

### 2. 导入最新数据库
直接导入最新全量 SQL（包含全部 15 张表结构与演示数据，自动建库 `second_hand_trading`）：

```bash
mysql -u root -p < backend/second_hand_trading.sql
```

### 3. 配置本地私有参数（数据库 / Redis / 阿里云 OSS / DeepSeek）
复制模板文件：

```bash
cp backend/src/main/resources/application-local.example.yml backend/src/main/resources/application-local.yml
```

在 `application-local.yml` 中填入你本机的 MySQL 密码、Redis 密码；如需图片直传 OSS 或体验真实 `deepseek-flash` 图像识类，请一并填入对应密钥（不填 DeepSeek Key 仍可正常运行并自动使用本地兜底分类）。

> 也可直接通过环境变量注入：`DB_PASSWORD`、`REDIS_PASSWORD`、`ALIYUN_OSS_ACCESS_KEY_ID`、`ALIYUN_OSS_ACCESS_KEY_SECRET`、`ALIYUN_OSS_BUCKET_NAME`、`DEEPSEEK_API_KEY`。

### 4. 启动后端（默认端口 `8080`）

```bash
mvn -f backend/pom.xml spring-boot:run
# 或先测试打包再运行
mvn -f backend/pom.xml clean package
java -jar backend/target/server-1.0-SNAPSHOT.jar
```

### 5. 启动前端（默认端口 `8081`）

```bash
cd frontend
npm install
npm run dev
```

启动后访问：`http://localhost:8081`

---

## 默认演示账号（密码均为 `123456`）

| 角色 | 手机号 / 账号 | 校园邮箱 | 昵称 |
| :--- | :--- | :--- | :--- |
| 普通用户（已实名） | `98765432110` | `xiaoxin@campus.edu.cn` | 小新 |
| 普通用户（已实名） | `15263698569` | `xuanhua@campus.edu.cn` | 宣化街 |
| 管理员 | `admin` | - | 超级管理员 |
