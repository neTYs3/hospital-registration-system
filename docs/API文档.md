# API 文档

基础地址：

```text
http://localhost:8080/api
```

## 状态码说明

| 状态码 | 含义 |
| --- | --- |
| 200 | 请求成功 |
| 400 | 参数不合法 |
| 401 | 登录失败 |
| 403 | 权限不足 |
| 404 | 资源不存在 |
| 409 | 业务冲突，如重复预约、号源约满、超时取消 |
| 500 | 系统异常 |

错误响应示例：

```json
{
  "timestamp": "2026-06-02T10:00:00",
  "status": 409,
  "message": "同一就诊人同一科室同一天只能预约一次"
}
```

## 登录

`POST /auth/login`

请求：

```json
{
  "account": "patient@example.com",
  "password": "123456"
}
```

响应：

```json
{
  "id": 1,
  "account": "patient@example.com",
  "role": "PATIENT"
}
```

## 注册

`POST /auth/register`

请求：

```json
{
  "account": "new@example.com",
  "password": "123456"
}
```

## 就诊人列表

`GET /users/{userId}/patients`

## 添加就诊人

`POST /users/{userId}/patients`

请求：

```json
{
  "name": "张三",
  "idCard": "440100199001011234",
  "phone": "13800138000"
}
```

## 科室列表与科室搜索

`GET /departments`

`GET /departments?keyword=内科`

响应：

```json
[
  {
    "id": 1,
    "name": "内科",
    "description": "常见内科疾病、慢性病复诊与健康管理"
  }
]
```

## 医生列表

按科室查询：

`GET /departments/{departmentId}/doctors`

按科室或医生姓名搜索：

`GET /doctors?keyword=王明`

响应：

```json
[
  {
    "id": 1,
    "departmentId": 1,
    "departmentName": "内科",
    "name": "王明",
    "title": "主任医师",
    "specialty": "高血压、糖尿病、呼吸道感染",
    "introduction": "从事内科临床工作20年，擅长慢病综合管理。"
  }
]
```

## 医生排班查询

`GET /doctors/{doctorId}/schedules`

响应：

```json
[
  {
    "id": 1,
    "doctorId": 1,
    "scheduleDate": "2026-06-03",
    "period": "MORNING",
    "totalCount": 15,
    "availableCount": 15,
    "status": "AVAILABLE"
  }
]
```

## 提交预约

`POST /appointments`

请求：

```json
{
  "userId": 1,
  "patientId": 1,
  "scheduleId": 1
}
```

响应：

```json
{
  "id": 1,
  "appointmentNo": "REG20260602A1B2C3D4",
  "patientId": 1,
  "patientName": "张三",
  "departmentId": 1,
  "departmentName": "内科",
  "doctorId": 1,
  "doctorName": "王明",
  "appointmentDate": "2026-06-03",
  "period": "MORNING",
  "status": "PENDING",
  "notificationSent": true,
  "createdAt": "2026-06-02T10:00:00",
  "cancellable": true
}
```

## 预约记录查询

`GET /users/{userId}/appointments`

## 取消预约

`POST /users/{userId}/appointments/{appointmentId}/cancel`

规则：

- 只有待就诊状态可以取消。
- 预约创建后 30 分钟内可以取消。
- 取消后恢复对应号源数量。

## 管理员维护医生排班

`PUT /admin/schedules`

请求：

```json
{
  "adminUserId": 3,
  "doctorId": 1,
  "scheduleDate": "2026-06-03",
  "period": "MORNING",
  "totalCount": 20,
  "status": "AVAILABLE"
}
```

说明：

- `adminUserId` 必须对应 `ADMIN` 用户。
- 非管理员调用会返回 `403`。

## 管理员统计面板

`GET /admin/stats?adminUserId=3`

响应：

```json
{
  "totalAppointments": 10,
  "pendingAppointments": 8,
  "dailyAppointments": [
    {
      "date": "2026-06-03",
      "count": 5
    }
  ],
  "hotDepartments": [
    {
      "departmentId": 1,
      "departmentName": "内科",
      "count": 5
    }
  ]
}
```
