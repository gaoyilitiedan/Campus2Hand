# Campus2Hand — 校园二手交易平台

> 本项目源码位于 `C:\Users\27355\Desktop\Exercise\Campus2Hand`

## 项目概述

Campus2Hand 是一个专为高校学生设计的校园二手交易平台，支持商品发布、搜索浏览、在线聊天、订单管理、评价系统等完整交易流程。

- **前端**：Vue 3 + TypeScript + Vite
- **后端**：Java 17 + Spring Boot 3.x + MyBatis-Plus
- **数据库**：MySQL 8.0 + Redis 7.x
- **测试**：Playwright E2E 自动化测试

---

## 项目目录结构

```
Campus2Hand/
├── frontend/                          # 前端模块 (Vue 3 + Vite)
│   ├── src/                           #   前端源码目录
│   │   ├── api/                       #     API 接口封装层
│   │   │   ├── auth.ts                #       认证相关接口（登录、注册、刷新Token）
│   │   │   ├── index.ts               #       通用接口
│   │   │   ├── order.ts               #       订单相关接口
│   │   │   ├── product.ts             #       商品相关接口
│   │   │   └── request.ts             #       Axios 请求封装（拦截器、错误处理）
│   │   ├── assets/                    #     静态资源文件
│   │   │   └── style.css              #       全局样式
│   │   ├── components/                #     公共可复用组件
│   │   │   ├── AppHeader.vue          #       顶部导航栏组件
│   │   │   ├── AppSidebar.vue         #       侧边栏组件
│   │   │   ├── ImageCarousel.vue      #       图片轮播组件
│   │   │   ├── Pagination.vue         #       分页组件
│   │   │   ├── ProductCard.vue        #       商品卡片组件
│   │   │   ├── StarRating.vue         #       星级评分组件
│   │   │   └── StatusBadge.vue        #       状态标签组件
│   │   ├── composables/               #     组合式函数 (Composables)
│   │   │   └── useAbortController.ts  #       请求取消控制器
│   │   ├── layouts/                   #     布局组件
│   │   │   └── MainLayout.vue         #       主布局（含侧边栏、导航栏）
│   │   ├── mock/                      #     Mock 模拟数据
│   │   │   └── data.ts                #       模拟数据定义
│   │   ├── router/                    #     前端路由配置
│   │   │   └── index.ts               #       Vue Router 路由规则定义
│   │   ├── store/                     #     状态管理 (Pinia)
│   │   │   └── auth.ts                #       用户认证状态管理
│   │   ├── utils/                     #     工具函数
│   │   │   └── format.ts              #       格式化工具（日期、价格等）
│   │   └── views/                     #     页面组件
│   │       ├── Home.vue               #       首页（商品搜索与浏览）
│   │       ├── Login.vue              #       登录 / 注册页
│   │       ├── ProductDetail.vue      #       商品详情页
│   │       ├── PublishProduct.vue     #       发布商品页
│   │       ├── MyProducts.vue         #       我的商品管理页
│   │       ├── MyOrders.vue           #       我的订单列表页
│   │       ├── OrderDetail.vue        #       订单详情页
│   │       ├── MyReviews.vue          #       我的评价页
│   │       ├── MyDisputes.vue         #       我的纠纷/投诉页
│   │       ├── Messages.vue           #       消息/聊天页
│   │       ├── Profile.vue            #       个人中心页
│   │       └── Admin.vue              #       管理后台页
│   ├── tests/                         #     Playwright E2E 测试
│   │   ├── global-setup.ts            #       测试全局初始化（登录态设置）
│   │   ├── api.spec.ts                #       API 集成测试
│   │   ├── auth.spec.ts               #       认证模块测试
│   │   ├── product.spec.ts            #       商品搜索与浏览测试
│   │   ├── publish.spec.ts            #       商品发布测试
│   │   ├── order.spec.ts              #       订单模块测试
│   │   └── profile.spec.ts            #       用户中心测试
│   ├── index.html                     #     HTML 入口文件
│   ├── package.json                   #     npm 依赖与脚本配置
│   ├── vite.config.ts                 #     Vite 构建配置
│   ├── tsconfig.json                  #     TypeScript 编译配置
│   └── playwright.config.ts           #     Playwright 测试配置
│
├── backend/                           # 后端模块 (Spring Boot 微服务)
│   ├── campus2hand-common/            #   公共模块 — 提供全局通用能力
│   │   ├── config/                    #     全局配置类
│   │   │   ├── MyBatisPlusConfig.java #       MyBatis-Plus 配置（分页插件等）
│   │   │   ├── RedisConfig.java       #       Redis 缓存配置
│   │   │   └── WebMvcConfig.java      #       WebMVC 配置（拦截器、CORS）
│   │   ├── constant/                  #     常量定义
│   │   │   ├── ErrorCode.java         #       统一错误码枚举
│   │   │   ├── OrderStatus.java       #       订单状态常量
│   │   │   └── ProductStatus.java     #       商品状态常量
│   │   ├── dto/                       #     通用数据传输对象
│   │   │   ├── ApiResponse.java       #       统一 API 响应封装
│   │   │   └── PageResponse.java      #       分页响应封装
│   │   ├── exception/                 #     全局异常处理
│   │   │   ├── BusinessException.java #       自定义业务异常
│   │   │   └── GlobalExceptionHandler.java #  全局异常处理器
│   │   ├── service/                   #     公共接口
│   │   │   ├── ReviewStatsProvider.java #     评论统计服务接口
│   │   │   └── SellerStatsProvider.java #     卖家统计服务接口
│   │   └── util/                      #     工具类
│   │       ├── JwtUtil.java           #       JWT Token 生成与解析
│   │       ├── MaskUtil.java          #       数据脱敏工具
│   │       ├── PriceUtil.java         #       价格处理工具
│   │       └── SnowflakeIdGenerator.java #   雪花算法 ID 生成器
│   │
│   ├── campus2hand-auth/              #   认证服务模块 — 用户身份认证
│   │   ├── controller/                #     控制器层
│   │   │   └── AuthController.java    #       登录、注册、刷新Token、重置密码接口
│   │   ├── dto/                       #     请求/响应 DTO
│   │   │   ├── LoginRequest.java      #       登录请求体
│   │   │   ├── LoginResponse.java     #       登录响应体（含 Token）
│   │   │   ├── RegisterRequest.java   #       注册请求体
│   │   │   ├── RefreshTokenRequest.java #    刷新Token请求体
│   │   │   ├── ChangePasswordRequest.java #  修改密码请求体
│   │   │   ├── ForgotPasswordRequest.java #  忘记密码请求体
│   │   │   ├── ResetPasswordRequest.java #   重置密码请求体
│   │   │   └── SendVerifyCodeRequest.java #  发送验证码请求体
│   │   ├── entity/                    #     数据实体
│   │   │   ├── User.java              #       用户实体
│   │   │   ├── EmailToken.java        #       邮箱Token实体
│   │   │   └── EmailVerification.java #       邮箱验证实体
│   │   ├── mapper/                    #     数据访问层 (MyBatis-Plus)
│   │   │   ├── UserMapper.java        #       用户表 Mapper
│   │   │   ├── RefreshTokenMapper.java#       RefreshToken 表 Mapper
│   │   │   └── EmailVerificationMapper.java # 邮箱验证表 Mapper
│   │   ├── security/                  #     安全相关
│   │   │   ├── SecurityConfig.java    #       Spring Security 安全配置
│   │   │   ├── JwtAuthenticationFilter.java # JWT 认证过滤器
│   │   │   └── CurrentUserHolder.java #       当前用户信息持有者
│   │   └── service/                   #     业务逻辑层
│   │       ├── AuthService.java       #       认证业务逻辑
│   │       └── EmailService.java      #       邮件发送服务
│   │
│   ├── campus2hand-product/           #   商品服务模块 — 商品发布与管理
│   │   ├── controller/                #     控制器层
│   │   │   └── ProductController.java #       商品 CRUD、搜索、收藏接口
│   │   ├── dto/                       #     请求/响应 DTO
│   │   │   ├── PublishProductRequest.java #  发布商品请求体
│   │   │   ├── UpdateProductRequest.java #   更新商品请求体
│   │   │   ├── ProductSearchRequest.java #   商品搜索请求体（关键词、分类、价格区间）
│   │   │   ├── ProductListResponse.java #    商品列表响应体
│   │   │   └── ProductDetailResponse.java #  商品详情响应体
│   │   ├── entity/                    #     数据实体
│   │   │   ├── Product.java           #       商品实体
│   │   │   ├── ProductImage.java      #       商品图片实体
│   │   │   └── Favorite.java          #       收藏实体
│   │   ├── mapper/                    #     数据访问层
│   │   │   ├── ProductMapper.java     #       商品表 Mapper
│   │   │   ├── ProductImageMapper.java #      商品图片表 Mapper
│   │   │   └── FavoriteMapper.java    #       收藏表 Mapper
│   │   └── service/                   #     业务逻辑层
│   │       ├── ProductService.java    #       商品业务逻辑
│   │       └── ImageService.java      #       图片存储服务
│   │
│   ├── campus2hand-order/             #   订单服务模块 — 订单全生命周期管理
│   │   ├── controller/                #     控制器层
│   │   │   └── OrderController.java   #       订单创建、查询、状态更新接口
│   │   ├── dto/                       #     请求/响应 DTO
│   │   │   ├── CreateOrderRequest.java #      创建订单请求体
│   │   │   └── OrderResponse.java     #       订单响应体
│   │   ├── entity/                    #     数据实体
│   │   │   └── Order.java             #       订单实体
│   │   ├── mapper/                    #     数据访问层
│   │   │   └── OrderMapper.java       #       订单表 Mapper
│   │   └── service/                   #     业务逻辑层
│   │       ├── OrderService.java      #       订单业务逻辑
│   │       └── SellerStatsProviderImpl.java # 卖家统计实现
│   │
│   ├── campus2hand-user/              #   用户服务模块 — 用户信息管理
│   │   ├── controller/                #     控制器层
│   │   │   └── UserController.java    #       个人信息、信誉分、登录历史接口
│   │   ├── dto/                       #     请求/响应 DTO
│   │   │   ├── UpdateProfileRequest.java #    更新个人信息请求体
│   │   │   ├── UserProfileResponse.java #    用户信息响应体
│   │   │   ├── BindPhoneRequest.java  #       绑定手机请求体
│   │   │   ├── ReputationResponse.java #     信誉分响应体
│   │   │   └── LoginHistoryResponse.java #   登录历史响应体
│   │   ├── entity/                    #     数据实体
│   │   │   └── LoginHistory.java      #       登录历史实体
│   │   ├── mapper/                    #     数据访问层
│   │   │   └── LoginHistoryMapper.java #      登录历史表 Mapper
│   │   └── service/                   #     业务逻辑层
│   │       └── UserService.java       #       用户业务逻辑
│   │
│   ├── campus2hand-chat/              #   聊天服务模块 — 实时通信
│   │   ├── controller/                #     控制器层
│   │   │   └── ChatController.java    #       会话列表、历史消息接口
│   │   ├── dto/                       #     请求/响应 DTO
│   │   │   ├── SendMessageRequest.java #      发送消息请求体
│   │   │   ├── MessageResponse.java   #       消息响应体
│   │   │   └── ConversationResponse.java #    会话响应体
│   │   ├── entity/                    #     数据实体
│   │   │   ├── Conversation.java      #       会话实体
│   │   │   └── Message.java           #       消息实体
│   │   ├── mapper/                    #     数据访问层
│   │   │   ├── ConversationMapper.java #      会话表 Mapper
│   │   │   └── MessageMapper.java     #       消息表 Mapper
│   │   ├── service/                   #     业务逻辑层
│   │   │   └── ChatService.java       #       聊天业务逻辑
│   │   └── websocket/                 #     WebSocket 实时通信
│   │       ├── WebSocketConfig.java   #       WebSocket 配置
│   │       └── ChatWebSocketHandler.java #    WebSocket 消息处理器
│   │
│   ├── campus2hand-review/            #   评价服务模块 — 交易评价
│   │   ├── controller/                #     控制器层
│   │   │   └── ReviewController.java  #       评价创建、查询接口
│   │   ├── dto/                       #     请求/响应 DTO
│   │   │   ├── CreateReviewRequest.java #     创建评价请求体
│   │   │   └── ReviewResponse.java    #       评价响应体
│   │   ├── entity/                    #     数据实体
│   │   │   └── Review.java            #       评价实体（星级、内容）
│   │   ├── mapper/                    #     数据访问层
│   │   │   └── ReviewMapper.java      #       评价表 Mapper
│   │   └── service/                   #     业务逻辑层
│   │       ├── ReviewService.java     #       评价业务逻辑
│   │       └── ReviewStatsProviderImpl.java # 评论统计实现
│   │
│   ├── campus2hand-dispute/           #   纠纷服务模块 — 投诉与仲裁
│   │   ├── controller/                #     控制器层
│   │   │   └── DisputeController.java #       纠纷提交、查询、处理接口
│   │   ├── dto/                       #     请求/响应 DTO
│   │   │   ├── CreateDisputeRequest.java #    创建纠纷请求体
│   │   │   └── DisputeResponse.java   #       纠纷响应体
│   │   ├── entity/                    #     数据实体
│   │   │   ├── Dispute.java           #       纠纷实体
│   │   │   └── DisputeComment.java    #       纠纷评论实体
│   │   ├── mapper/                    #     数据访问层
│   │   │   ├── DisputeMapper.java     #       纠纷表 Mapper
│   │   │   └── DisputeCommentMapper.java #   纠纷评论表 Mapper
│   │   └── service/                   #     业务逻辑层
│   │       └── DisputeService.java    #       纠纷业务逻辑
│   │
│   ├── campus2hand-notification/      #   通知服务模块 — 消息推送
│   │   ├── controller/                #     控制器层
│   │   │   └── NotificationController.java #  通知查询接口
│   │   ├── entity/                    #     数据实体
│   │   │   └── Notification.java      #       通知实体
│   │   ├── event/                     #     事件驱动
│   │   │   ├── OrderStatusEvent.java  #       订单状态变更事件
│   │   │   └── NotificationEventListener.java # 通知事件监听器
│   │   ├── mapper/                    #     数据访问层
│   │   │   └── NotificationMapper.java #      通知表 Mapper
│   │   └── service/                   #     业务逻辑层
│   │       └── NotificationService.java #     通知业务逻辑
│   │
│   ├── campus2hand-admin/             #   管理后台服务模块
│   │   ├── controller/                #     控制器层
│   │   │   └── AdminController.java   #       商品审核、纠纷处理、数据统计接口
│   │   ├── dto/                       #     请求/响应 DTO
│   │   │   ├── AuditRequest.java      #       审核请求体
│   │   │   └── StatisticsResponse.java #      统计数据响应体
│   │   └── service/                   #     业务逻辑层
│   │       └── AdminService.java      #       管理后台业务逻辑
│   │
│   ├── campus2hand-job/               #   定时任务模块 — 自动化任务调度
│   │   ├── OrderTimeoutJob.java       #     订单超时处理任务（自动取消未支付订单）
│   │   └── DisputeTimeoutJob.java     #     纠纷超时处理任务（自动仲裁超时纠纷）
│   │
│   ├── campus2hand-server/            #   服务聚合启动模块
│   │   ├── src/main/java/com/campus2hand/
│   │   │   ├── Campus2HandApplication.java # Spring Boot 主启动类
│   │   │   └── config/H2MailConfig.java #   H2 邮件配置（开发环境模拟邮件）
│   │   ├── resources/
│   │   │   ├── application.yml        #       主配置文件
│   │   │   ├── application-dev.yml    #       开发环境配置
│   │   │   ├── application-h2.yml     #       H2 内存数据库配置（测试用）
│   │   │   ├── application-prod.yml   #       生产环境配置
│   │   │   └── db/                    #       数据库迁移脚本
│   │   │       ├── h2/schema.sql      #         H2 数据库建表脚本
│   │   │       └── migration/         #         Flyway 迁移脚本
│   │   │           ├── V1__init_schema.sql #   初始建表
│   │   │           ├── V2__seed_data.sql    #   种子数据
│   │   │           ├── V3__add_product_bid_columns.sql # 商品竞标字段
│   │   │           └── V4__add_order_bid_columns.sql   # 订单竞标字段
│   ├── pom.xml                       #     Maven 父 POM（模块依赖管理）
│   ├── seed_mysql.sql                #     MySQL 初始化脚本
│   ├── GenHash.java                  #     哈希生成工具
│   └── 实现文档.md                    #     后端实现说明文档
│
├── docs/                             # 项目文档
│   ├── spec.md                       #   功能规格说明书
│   ├── 系统架构设计与技术选型.md        #   系统架构设计文档
│   ├── API接口设计.md                  #   API 接口文档
│   ├── 数据库设计与初始化.md            #   数据库设计文档
│   ├── tasks.md                      #   任务清单
│   └── checklist.md                  #   检查清单
│
├── .trae/                            # Trae IDE 配置
│   └── documents/                    #   Trae 项目文档
│       ├── backend-documentation-index.md # 后端文档索引
│       ├── trae-directory-guide.md   #   Trae 目录指南
│       └── vue3-prototype-plan.md    #   Vue3 原型计划
│
├── README.md                         # 项目说明文档（原始）
├── .gitignore                        # Git 忽略规则
└── query                             # 查询文件（用途不明）
```

---

## 模块职责总结

### 前端 — 用户交互层

| 模块            | 作用                            |
| ------------- | ----------------------------- |
| `api/`        | 封装所有后端 API 调用，统一管理请求地址与错误处理   |
| `components/` | 可复用 UI 组件，如导航栏、商品卡片、分页、轮播等    |
| `views/`      | 业务页面，每个页面对应一个独立功能模块           |
| `router/`     | 前端路由映射，定义页面间导航规则              |
| `store/`      | Pinia 状态管理，存储用户登录态等全局数据       |
| `utils/`      | 工具函数集合（日期格式化、价格格式化等）          |
| `tests/`      | Playwright E2E 自动化测试，覆盖所有核心功能 |

### 后端 — 微服务业务层

| 模块                         | 作用                                   |
| -------------------------- | ------------------------------------ |
| `campus2hand-common`       | 公共基础设施：全局异常处理、统一响应、JWT 工具、ID 生成器、配置类 |
| `campus2hand-auth`         | 用户认证：登录/注册、JWT 双令牌机制、密码管理、邮箱验证       |
| `campus2hand-product`      | 商品管理：商品发布/编辑/下架、多条件搜索、图片管理、收藏        |
| `campus2hand-order`        | 订单管理：订单创建、状态流转（待付款→已付款→已发货→已收货→已完成）  |
| `campus2hand-user`         | 用户管理：个人信息编辑、信誉分、登录历史、手机绑定            |
| `campus2hand-chat`         | 实时聊天：WebSocket 双向通信、会话管理、消息持久化       |
| `campus2hand-review`       | 评价系统：交易后双向评价、星级评分、信誉分累计              |
| `campus2hand-dispute`      | 纠纷处理：投诉工单提交、平台仲裁、纠纷状态跟踪              |
| `campus2hand-notification` | 通知推送：基于事件驱动的系统通知（订单状态变更通知等）          |
| `campus2hand-admin`        | 管理后台：商品审核、纠纷仲裁、平台数据统计                |
| `campus2hand-job`          | 定时任务：订单超时自动取消、纠纷超时自动仲裁               |
| `campus2hand-server`       | 服务聚合入口：Spring Boot 启动类、多环境配置、数据库迁移   |

### 文档层

| 文件                    | 作用                          |
| --------------------- | --------------------------- |
| `docs/系统架构设计与技术选型.md` | 系统整体架构图、技术栈选型说明、部署架构        |
| `docs/API接口设计.md`     | 所有 RESTful API 接口定义、请求/响应格式 |
| `docs/数据库设计与初始化.md`   | 数据库 ER 图、表结构设计、字段说明         |
| `docs/spec.md`        | 功能规格说明书，定义所有功能需求            |
| `docs/tasks.md`       | 开发任务清单与分工                   |
| `docs/checklist.md`   | 检查清单，用于功能验证                 |

---

## 完整启动流程

### 环境要求

| 依赖          | 版本要求    | 用途               |
| ----------- | ------- | ---------------- |
| **JDK**     | 17+     | 运行后端 Spring Boot |
| **Maven**   | 3.8+    | 后端项目构建           |
| **MySQL**   | 8.0+    | 关系型数据库（dev 模式必需） |
| **Redis**   | 7.x     | 缓存（两种模式都需要）      |
| **Node.js** | >= 18.x | 运行前端             |
| **npm**     | >= 9.x  | 前端依赖管理           |

---

### 第一步：启动 Redis

后端无论使用哪种模式（MySQL / H2），都需要 Redis 缓存服务。

**使用 Docker 启动 Redis（推荐）：**

```bash
docker run -d --name redis -p 6379:6379 redis:7
```

**Windows 本地安装：**

- 下载 Redis for Windows（或使用 WSL2）
- 启动 Redis 服务端，确保 `localhost:6379` 可访问

---

### 第二步：启动后端（二选一）

后端支持两种启动模式，根据你的环境选择其中之一。

#### 方式 A：使用 MySQL（dev 模式，功能完整）

> 需要预先安装 MySQL 8.0+ 并确保 Redis 已启动。

**1. 创建数据库**

```bash
mysql -u root -p
```

```sql
CREATE DATABASE campus2hand DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

**2. 导入种子数据**

```bash
# 在项目 backend 目录下执行
mysql -u root -p campus2hand < seed_mysql.sql
```

> **注意**：导入的 `seed_mysql.sql` 中数据库名为 `campus2hand_dev`，请先将其改为 `campus2hand`，或直接在 SQL 文件中将 `USE campus2hand_dev;` 改为 `USE campus2hand;`。

**3. 确认数据库配置**

`application.yml` 中默认的数据库连接信息：

| 配置项  | 默认值              |
| ---- | ---------------- |
| 地址   | `localhost:3306` |
| 数据库名 | `campus2hand`    |
| 用户名  | `root`           |
| 密码   | `W147258369qqq.` |

如需修改，编辑 [application.yml](file:///C:\Users\27355\Desktop\Exercise\Campus2Hand\backend\campus2hand-server\src\main\resources\application.yml) 中的对应项。

**4. 编译并启动**

```bash
# 进入后端目录
cd backend

# 编译打包（跳过测试）
mvn clean package -DskipTests

# 启动服务（默认端口 8080）
java -jar campus2hand-server/target/campus2hand-server-1.0.0-SNAPSHOT.jar
```

启动后，数据库表结构由 Flyway 自动迁移创建，无需手动建表。

---

### 第三步：启动前端

```bash
# 进入前端目录
cd frontend

# 安装依赖（首次启动或依赖更新时需要）
npm install

# 启动开发服务器（默认 http://localhost:3000）
npm run dev
```

前端开发服务器配置（来自 [vite.config.ts](file:///C:\Users\27355\Desktop\Exercise\Campus2Hand\frontend\vite.config.ts)）：

- 端口：`3000`
- API 代理：`/api` → `http://localhost:8080`

即前端请求 `/api/xxx` 时会自动转发到后端 `http://localhost:8080/api/xxx`，无需手动配置跨域。

---

### 第四步：访问系统

| 服务                  | 地址                                                                             |
| ------------------- | ------------------------------------------------------------------------------ |
| 前端页面                | [http://localhost:3000](http://localhost:3000)                                 |
| 后端 API              | [http://localhost:8080](http://localhost:8080)                                 |
| Swagger API 文档      | [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html) |
| H2 Console（仅 h2 模式） | [http://localhost:8080/h2-console](http://localhost:8080/h2-console)           |

---

### 测试账号（仅 MySQL + seed 数据模式）

| 角色       | 学号                                     | 密码         |
| -------- | -------------------------------------- | ---------- |
| 管理员      | `admin001` | `Pass1234` |
| 学生用户（张三） | `2024010101`                           | `Pass1234` |
| 学生用户（李四） | `2024010102`                           | `Pass1234` |

> H2 模式不含种子数据，需注册新账号使用。

---

### 启动流程图解

```
┌────────────────────────────────────────────────────────┐
│                    前置条件检查                          │
├────────────────────────────────────────────────────────┤
│ 1. JDK 17 是否已安装？    java -version                │
│ 2. Maven 3.8+ 是否已安装？ mvn -version               │
│ 3. Node.js >= 18 是否已安装？ node -v                  │
│ 4. Redis 7.x 是否已启动？                              │
│ 5. MySQL 8.0 是否已安装并启动？（选择方式A时需要）       │
└────────────────────────────────────────────────────────┘
                        │
                        ▼
┌────────────────────────────────────────────────────────┐
│               选择后端启动模式                           │
├────────────────────────────────────────────────────────┤
│                                                        │
│  方式 A: MySQL 模式                                     │
│  (功能完整, 有演示数据)                                   │
│                                                        │
│  1. 创建数据库 campus2hand                               │
│  2. 导入 seed_mysql.sql                                 │
│  3. 启动: 默认 profile                                   │
│                                                        │
└────────────────────────────────────────────────────────┘
                        │
                        ▼
┌────────────────────────────────────────────────────────┐
│             编译后端 (backend/)                         │
│                                                        │
│  cd backend                                            │
│  mvn clean package -DskipTests                         │
│  java -jar campus2hand-server/target/xxx.jar           │
│                                                        │
│  ✓ 后端启动成功 → http://localhost:8080                 │
└────────────────────────────────────────────────────────┘
                        │
                        ▼
┌────────────────────────────────────────────────────────┐
│             启动前端 (frontend/)                        │
│                                                        │
│  cd frontend                                           │
│  npm install        (首次启动)                          │
│  npm run dev        (开发服务器)                        │
│                                                        │
│  ✓ 前端启动成功 → http://localhost:3000                 │
└────────────────────────────────────────────────────────┘
                        │
                        ▼
┌────────────────────────────────────────────────────────┐
│                      🎉 完成                           │
│           打开浏览器访问 http://localhost:3000           │
└────────────────────────────────────────────────────────┘
```

### 常见问题

**Q: 后端启动报错 `Access denied for user 'root'`**

A: 修改 [application.yml](file:///C:\Users\27355\Desktop\Exercise\Campus2Hand\backend\campus2hand-server\src\main\resources\application.yml) 中的 `spring.datasource.password` 为你的 MySQL 密码。

**Q: 后端启动报错 `Redis connection refused`**

A: 确保 Redis 服务已启动。Windows 下可在 WSL2 中启动 Redis，或安装 Redis for Windows。

**Q: 后端启动报错 `Unknown database 'campus2hand'`**

A: 先登录 MySQL 执行 `CREATE DATABASE campus2hand;` 创建数据库。

**Q: 前端启动报错 `Cannot find module 'vue'`**

A: 执行 `cd frontend && npm install` 安装依赖。

**Q: 前端页面白屏或 API 请求 404**

A: 确保后端先启动完毕（端口 8080 可访问），前端 `npm run dev` 会自动将 `/api` 请求代理到后端。前后端需要同时运行。|
