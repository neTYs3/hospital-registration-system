# 前端启动说明

## 环境要求

- Node.js 18+
- npm 9+

## 启动
以下命令默认在项目根目录执行

```cmd
cd frontend
npm install
npm run dev
```

启动成功后访问：

```text
http://localhost:5173
```

后端默认接口地址：

```text
http://localhost:8080/api
```

如需修改接口地址，可新建 `.env`：

```text
VITE_API_BASE=http://localhost:8080/api
```

## 页面说明

- 患者登录后显示：就诊人管理、科室医生查询、未来 7 天号源、预约成功详情、我的预约记录、取消预约。
- 管理员登录后显示：科室医生查询、未来 7 天号源、医生排班管理、预约统计面板。
- 患者看不到管理员排班功能；管理员不能进行患者预约。

## 构建检查

```cmd
npm run build
```
