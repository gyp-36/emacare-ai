# EmoCare AI2 API 接口文档

> 更新时间：2026-06-20

## 概述

本项目采用前后端分离架构，后端基于 Spring Boot，前端基于 Vue 3。

## 基础信息

- **Base URL**: `/api`
- **认证方式**: Bearer Token (JWT)
- **数据格式**: JSON

## 认证说明

除登录/注册外，所有接口需要在请求头中携带 JWT Token：

```
Authorization: Bearer <token>
```

---

## 用户模块 `/api/user`

### 1. 用户注册

**POST** `/api/user/register`

**请求体：**
```json
{
  "username": "string",
  "password": "string",
  "email": "string",
  "phone": "string"
}
```

**响应：**
```json
{
  "code": 200,
  "message": "注册成功",
  "data": {
    "id": 1,
    "username": "string",
    "email": "string",
    "phone": "string",
    "emergencyContact": null,
    "emergencyPhone": null,
    "createTime": "2026-06-20T10:00:00",
    "updateTime": "2026-06-20T10:00:00"
  }
}
```

---

### 2. 用户登录

**POST** `/api/user/login`

**请求体：**
```json
{
  "username": "string",
  "password": "string"
}
```

**响应：**
```json
{
  "code": 200,
  "message": "登录成功",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiJ9..."
  }
}
```

---

### 3. 获取用户信息

**GET** `/api/user/info`

**认证：** 需要

**响应：**
```json
{
  "code": 200,
  "message": "成功",
  "data": {
    "id": 1,
    "username": "string",
    "email": "string",
    "phone": "string",
    "emergencyContact": "string",
    "emergencyPhone": "string",
    "createTime": "2026-06-20T10:00:00",
    "updateTime": "2026-06-20T10:00:00"
  }
}
```

---

### 4. 更新用户信息

**PUT** `/api/user/profile`

**认证：** 需要

**请求体：**
```json
{
  "email": "string",
  "phone": "string",
  "emergencyContact": "string",
  "emergencyPhone": "string"
}
```

**响应：**
```json
{
  "code": 200,
  "message": "更新成功",
  "data": {
    "id": 1,
    "username": "string",
    "email": "string",
    "phone": "string",
    "emergencyContact": "string",
    "emergencyPhone": "string",
    "createTime": "2026-06-20T10:00:00",
    "updateTime": "2026-06-20T10:00:00"
  }
}
```

---

## 情绪分析模块 `/api/emotion`

### 5. 文本情绪分析

**POST** `/api/emotion/text`

**认证：** 需要

**请求体：**
```json
{
  "textContent": "string"
}
```

**响应：**
```json
{
  "code": 200,
  "message": "成功",
  "data": {
    "fusedEmotion": "string",
    "riskLevel": "string",
    "riskScore": 0.0,
    "comfortText": "string",
    "relaxationPlan": "string",
    "advice": "string"
  }
}
```

---

### 6. 多模态融合分析

**POST** `/api/emotion/fuse`

**认证：** 需要

**请求体：**
```json
{
  "textContent": "string"
}
```

**响应：**
```json
{
  "code": 200,
  "message": "成功",
  "data": {
    "fusedEmotion": "string",
    "riskLevel": "string",
    "riskScore": 0.0,
    "comfortText": "string",
    "relaxationPlan": "string",
    "advice": "string"
  }
}
```

---

### 7. 获取情绪历史

**GET** `/api/emotion/history`

**认证：** 需要

**查询参数：**
| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| page | int | 否 | 页码，默认 1 |
| size | int | 否 | 每页数量，默认 10 |

**响应：**
```json
{
  "code": 200,
  "message": "成功",
  "data": {
    "records": [
      {
        "id": 1,
        "userId": 1,
        "inputType": 1,
        "inputContent": "string",
        "textEmotion": "string",
        "textConfidence": 0.95,
        "voiceEmotion": null,
        "voiceConfidence": null,
        "faceEmotion": null,
        "faceConfidence": null,
        "fusedEmotion": "string",
        "riskLevel": 1,
        "riskScore": 0.2,
        "createTime": "2026-06-20T10:00:00"
      }
    ],
    "total": 100,
    "page": 1,
    "size": 10
  }
}
```

---

## 报告模块 `/api/report`

### 8. 生成周报

**POST** `/api/report/weekly`

**认证：** 需要

**响应：**
```json
{
  "code": 200,
  "message": "周报生成成功",
  "data": {
    "id": 1,
    "userId": 1,
    "reportType": "weekly",
    "content": "string",
    "createTime": "2026-06-20T10:00:00"
  }
}
```

---

### 9. 生成月报

**POST** `/api/report/monthly`

**认证：** 需要

**响应：**
```json
{
  "code": 200,
  "message": "月报生成成功",
  "data": {
    "id": 1,
    "userId": 1,
    "reportType": "monthly",
    "content": "string",
    "createTime": "2026-06-20T10:00:00"
  }
}
```

---

### 10. 获取报告列表

**GET** `/api/report/list`

**认证：** 需要

**响应：**
```json
{
  "code": 200,
  "message": "成功",
  "data": [
    {
      "id": 1,
      "userId": 1,
      "reportType": "weekly",
      "content": "string",
      "createTime": "2026-06-20T10:00:00"
    }
  ]
}
```

---

## 接口统计

| 模块 | 接口数 |
|------|--------|
| 用户模块 | 4 |
| 情绪分析模块 | 3 |
| 报告模块 | 3 |
| **总计** | **10** |
