# API 接口文档 V1

Base URL（示例）：`/api`

统一响应：
```json
{
  "code": 0,
  "msg": "success",
  "data": {}
}
```

---

## 1. 认证模块

## 1.1 注册
`POST /auth/register`

Request:
```json
{
  "username": "demo_user",
  "password": "123456Ab!",
  "mobile": "13800000000",
  "smsCode": "123456"
}
```

Response:
```json
{
  "code": 0,
  "msg": "success",
  "data": {
    "userId": 10001
  }
}
```

## 1.2 密码登录
`POST /auth/login/password`

Request:
```json
{
  "account": "demo_user",
  "password": "123456Ab!"
}
```

Response:
```json
{
  "code": 0,
  "msg": "success",
  "data": {
    "token": "satoken_xxx",
    "tokenName": "satoken",
    "expiresIn": 7200
  }
}
```

## 1.3 微信登录
`POST /auth/login/wechat`

Request:
```json
{
  "code": "wx_login_code"
}
```

Response:
```json
{
  "code": 0,
  "msg": "success",
  "data": {
    "token": "satoken_xxx"
  }
}
```

## 1.4 发送短信验证码
`POST /auth/sms/send`

Request:
```json
{
  "mobile": "13800000000",
  "scene": "LOGIN"
}
```

## 1.5 短信登录
`POST /auth/login/sms`

Request:
```json
{
  "mobile": "13800000000",
  "smsCode": "123456"
}
```

---

## 2. 对话模块

## 2.1 创建会话
`POST /chat/session/create`

Request:
```json
{
  "title": "我的第一段对话",
  "modelCode": "DEEPSEEK_CHAT"
}
```

Response:
```json
{
  "code": 0,
  "msg": "success",
  "data": {
    "sessionId": 90001
  }
}
```

## 2.2 会话列表
`GET /chat/session/list?pageNum=1&pageSize=20`

## 2.3 发送消息（非流式）
`POST /chat/message/send`

Request:
```json
{
  "sessionId": 90001,
  "modelCode": "DEEPSEEK_CHAT",
  "content": "你好，请介绍一下你自己",
  "stream": false
}
```

Response:
```json
{
  "code": 0,
  "msg": "success",
  "data": {
    "reply": "你好，我是AI助手...",
    "usage": {
      "promptTokens": 20,
      "completionTokens": 80,
      "totalTokens": 100
    }
  }
}
```

## 2.4 发送消息（流式SSE）
`POST /chat/message/send` + `stream=true`  
响应类型：`text/event-stream`

## 2.5 历史消息
`GET /chat/message/history?sessionId=90001&pageNum=1&pageSize=50`

## 2.6 删除会话
`DELETE /chat/session/{sessionId}`

---

## 3. Token与订阅模块

## 3.1 查询我的额度
`GET /token/quota`

Response:
```json
{
  "code": 0,
  "msg": "success",
  "data": {
    "level": "VIP_MONTH",
    "dailyLimit": 200000,
    "dailyUsed": 10240,
    "dailyRemain": 189760,
    "expireAt": "2026-04-01 00:00:00"
  }
}
```

## 3.2 套餐列表
`GET /subscription/plans`

Response:
```json
{
  "code": 0,
  "msg": "success",
  "data": [
    {"planCode":"VIP_MONTH","priceFen":1990,"tokenLimit":2000000,"days":30},
    {"planCode":"VIP_QUARTER","priceFen":4990,"tokenLimit":7000000,"days":90},
    {"planCode":"VIP_YEAR","priceFen":15990,"tokenLimit":30000000,"days":365}
  ]
}
```

## 3.3 创建订阅订单
`POST /subscription/order/create`

Request:
```json
{
  "planCode": "VIP_MONTH"
}
```

---

## 4. 支付模块

## 4.1 微信预支付
`POST /payment/wechat/prepay`

Request:
```json
{
  "orderNo": "SUB202603020001"
}
```

Response:
```json
{
  "code": 0,
  "msg": "success",
  "data": {
    "timeStamp": "1719999999",
    "nonceStr": "abc123",
    "packageValue": "prepay_id=wx123",
    "signType": "RSA",
    "paySign": "xxxx"
  }
}
```

## 4.2 微信回调
`POST /payment/wechat/callback`

说明：微信服务器调用，需验签与幂等。

---

## 5. 错误码（建议）

- `0`：成功
- `4001`：参数错误
- `4002`：未登录/登录失效
- `4003`：无权限
- `4004`：验证码错误
- `4005`：账号或密码错误
- `4101`：Token额度不足
- `4209`：请求过于频繁（限流）
- `5000`：系统异常