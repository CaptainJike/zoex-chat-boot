# AI 对话小程序（Spring Boot 4.0.3 + Spring AI）项目说明

## 1. 项目概要

本项目旨在构建一个面向微信生态的 **AI 对话小程序后端系统**，支持多模型（如 DeepSeek、OpenAI）对话能力，具备用户体系、订���计费、Token 配额控制、对话记录、微信登录与微信支付等完整商业化能力。

### 1.1 建设目标
- 搭建可扩展、可商用的 AI 对话后端服务。
- 提供多登录方式（注册/登录、微信一键登录、手机号验证码登录）。
- 提供多模型路由与统一调用能力（DeepSeek/OpenAI等）。
- 建立按用户等级管理的 Token 消耗与配额系统（普通用户限额 + VIP 订阅）。
- 支持微信支付订阅（月/季/年）与会员权益自动生效。
- 提供安全鉴权、接口限流、缓存加速、审计日志等基础能力。

### 1.2 技术选型（建议）
- **JDK**: 21（建议 LTS）
- **Spring Boot**: 4.0.3
- **Spring AI**: 多模型统一接入
- **ORM**: MyBatis-Plus
- **数据库**: MySQL（首选）/ PostgreSQL（可选）
- **缓存**: Redis
- **鉴权**: Sa-Token
- **工具库**: Hutool、MapStruct（建议替代 maptutil，类型转换更稳定）
- **接口文档**: Springdoc OpenAPI（Swagger）
- **构建工具**: Maven
- **消息/异步**（可选）: RabbitMQ / Kafka（用于异步落库、计费事件）

---

## 2. 核心需求文档（PRD 简版）

## 2.1 用户与账号体系

### 2.1.1 注册与登录
支持以下方式：
1. 用户名/邮箱/手机号 + 密码注册登录
2. 微信小程序一键登录（通过 `code2session` 换取 openId/unionId）
3. 手机号 + 验证码登录（短信���务商可选腾讯云/阿里云）

### 2.1.2 账号安全
- 密码加密存储（BCrypt）
- 登录失败次数限制与风控
- 异地登录/敏感操作可触发二次验证（可选）

---

## 2.2 AI 对话能力

### 2.2.1 模型选择
- 支持用户在会话维度选择模型，例如：
  - DeepSeek Chat
  - OpenAI GPT 系列
- 支持模型参数配置：温度、TopP、MaxTokens 等（按平台能力开放）

### 2.2.2 会话管理
- 新建会话
- 会话上下文连续对话
- 查询历史会话列表
- 会话归档/删除

### 2.2.3 对话日志
- 保存用户问题、模型回答、耗时、token 消耗、模型名称、状态码
- 支持按用户/会话/时间范围查询
- 支持运营审计导出（可选）

---

## 2.3 Token 配额与订阅体系

### 2.3.1 用户分层
- **普通用户（Free）**：每日限额 N Token（可配置）
- **VIP 用户（Subscription）**：
  - 月付
  - 季付
  - 年付
  - 对应不同等级与 Token 配额上限/速率上限

### 2.3.2 配额策略
- 按日重置免费额度（自然日 00:00）
- 优先扣减“日免费额度”，再扣减“订阅额度”（按策略配置）
- 超额后提示购买/续费
- 记录每次扣费流水（可审计）

### 2.3.3 计费单元
- 按模型返回的 `prompt_tokens + completion_tokens` 计费
- 可配置模型单价（每 1K token 成本）
- 支持成本监控与利润分析（管理后台可选）

---

## 2.4 支付体系（微信支付）

### 2.4.1 支付场景
- 小程序内购买 VIP 订阅（月/季/年）

### 2.4.2 必要能力
- 下单接口（统一下单）
- 支付回调验签
- 订阅状态更新（生效、续费、到期）
- 幂等处理（避免重复发放权益）
- 退款（可选）

---

## 2.5 安全与治理

### 2.5.1 鉴权
- 使用 Sa-Token 实现登录态和权限控制
- 用户端 token + 刷新机制（按 Sa-Token 策略）
- 管理端 RBAC（可选）

### 2.5.2 限流
- 基于 Redis + 拦截器实现接口限流：
  - 按用户ID
  - 按IP
  - 按接口维度
- 防刷、防爆破、防高频调用

### 2.5.3 数据安全
- 敏感字段脱敏（手机号等）
- 关键接口签名校验（可选）
- 审计日志（登录、支付、订阅、封禁等）

---

## 2.6 UI 体验要求（小程序端）
- 界面风格参考 OpenAI Chat 风格（简洁、对话流为主）
- 核心页面：
  - 登录/授权页
  - 对话主页
  - 模型选择面板
  - 历史记录页
  - 个人中心（订阅/额度/支付）
- 首屏响应时间优化（缓存用户资料与最近会话）

---

## 3. 系统架构设计（建议）

## 3.1 分层架构
- `api`：Controller 层（REST 接口）
- `application`：应用服务层（业务编排）
- `domain`：领域模型层（核心规则：配额、订阅、计费）
- `infrastructure`：基础设施层（DB、Redis、第三方API、支付）
- `common`：公共工具、统一响应、异常处理、枚举等

## 3.2 核心模块
1. `auth-module`：注册、登录、微信登录、验证码登录
2. `chat-module`：会话、消息、模型调用、流式输出
3. `billing-module`：Token 统计、扣减、配额控制
4. `subscription-module`：套餐、订单、权益生效、到期处理
5. `payment-module`：微信支付下单与回调
6. `admin-module`（可选）：运营配置、模型配置、风控规则

---

## 4. 数据库设计（核心表）

> 以下为建议表结构（逻辑层面）

- `user`：用户基础信息（账号、手机号、微信openId/unionId、状态）
- `user_auth`：认证凭据（密码hash、登录渠道）
- `user_profile`：用户扩展资料
- `chat_session`：会话信息（用户、标题、模型、状态）
- `chat_message`：消息明细（role、content、token、耗时）
- `model_config`：模型配置（名称、渠道、key策略、单价）
- `token_account`：用户Token账户（当日额度、剩余额度）
- `token_consumption_log`：Token消耗流水
- `subscription_plan`：订阅套餐（月/季/年、价格、额度）
- `subscription_order`：订阅订单
- `payment_order`：支付订单
- `payment_callback_log`：支付回调日志
- `sms_code_log`：短信验证码记录
- `operation_audit_log`：操作审计日志

---

## 5. 接口清单（V1）

## 5.1 认证类
- `POST /api/auth/register`
- `POST /api/auth/login/password`
- `POST /api/auth/login/wechat`
- `POST /api/auth/login/sms`
- `POST /api/auth/sms/send`
- `POST /api/auth/logout`

## 5.2 对话类
- `POST /api/chat/session/create`
- `GET /api/chat/session/list`
- `POST /api/chat/message/send`（支持 SSE 流式）
- `GET /api/chat/message/history`
- `DELETE /api/chat/session/{id}`

## 5.3 配额与订阅
- `GET /api/token/quota`
- `GET /api/subscription/plans`
- `POST /api/subscription/order/create`
- `GET /api/subscription/status`

## 5.4 支付
- `POST /api/payment/wechat/prepay`
- `POST /api/payment/wechat/callback`
- `GET /api/payment/order/{orderNo}`

---

## 6. 非功能性要求

- 可用性：核心接口可用性 >= 99.9%
- 性能：对话接口 P95 < 2s（不含模型生成耗时）
- 安全：通过基本渗透测试，防SQL注入/XSS/重放
- 可观测性：日志、指标、链路追踪（建议 Micrometer + Prometheus + Grafana）
- 可扩展性：支持新增模型供应商的 SPI 接入

---

## 7. 里程碑规划（建议）

### M1（1~2周）
- 用户体系（注册/登录/微信登录/短信登录）
- 基础鉴权（Sa-Token）
- 基础对话（单模型）
- 会话与消息落库

### M2（1~2周）
- 多模型接入（DeepSeek/OpenAI）
- Token 消耗统计与限额控制
- Redis 缓存 + 限流

### M3（1~2周）
- 订阅体系（月/季/年）
- 微信支付打通（下单+回调+权益发放）
- 风控与审计完善

### M4（1周）
- 稳定性优化、压测、灰度上线
- 运维文档与应急预案

---

## 8. 风险与注意事项

1. **Spring Boot 4.0.3 生态兼容性**：需确认第三方依赖兼容版本（尤其 Sa-Token、MyBatis-Plus、Spring AI）。
2. **模型计费差异**：不同厂商 token 计费规则不同，需统一换算层。
3. **微信支付回调幂等**：必须做订单状态机和幂等键。
4. **合规要求**：涉及用户数据与内容安全，建议预留内容审核能力。

---

## 9. 快速启动（后续开发时可补充）

```bash
# 1. 启动依赖（mysql/redis）
# 2. 配置 application.yml（数据库、redis、模型apikey、微信配置）
# 3. 执行数据库初始化脚本
# 4. 启动项目
mvn clean spring-boot:run
```

---

## 10. 后续可扩展功能

- 管理后台（运营配置、套餐配置、模型路由策略）
- 邀请裂变、优惠券、活动中心
- 多租户版本（企业客户）
- RAG 知识库问答
- A/B 模型对比与自动路由

---

# 附：你当前需求的精炼版（可给团队同步）

你要做的是一个可商用的 AI 对话微信小程序后端，核心包括：
1. 多方式登录（账号、微信、短信）  
2. 多模型聊天（DeepSeek/OpenAI）  
3. 对话历史与日志  
4. Token 配额限制与订阅等级（月/季/年）  
5. 微信支付打通与权益自动发放  
6. 安全鉴权 + 限流 + Redis缓存  
7. MyBatis-Plus + MySQL/PG 持久化  
8. 技术栈尽量采用成熟开源方案（Sa-Token、Hutool、MapStruct 等）