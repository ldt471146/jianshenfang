# 健身房管理系统

基于 `Vue 3 + Vite`、`Spring Boot + MyBatis-Plus + Spring Security`、`MySQL` 的本地健身房管理系统，适合在 `IDEA` 中直接运行。系统覆盖管理员端与普通用户/会员端的核心业务，并采用企业简洁风界面。

## 技术栈

- 前端：`Vue 3`、`Vite`、`TypeScript`、`Pinia`、`Vue Router`、`Element Plus`、`Tailwind CSS`
- 后端：`Spring Boot 2.7.18`、`MyBatis-Plus`、`Spring Security`、`JWT`
- 数据库：`MySQL 8`

## 功能模块

- 用户管理：新增、编辑、查询、停用
- 会员管理：办卡、续费、会员状态与费用记录
- 教练管理：新增、编辑、删除、查询
- 课程管理：课程发布、维护、容量显示
- 课程预约：预约、取消、预约记录查询
- 公告管理：公告发布、维护、查看
- 个人中心：资料维护、修改密码
- 工作台：管理员概览与用户常用入口

## 目录说明

- `frontend/`：Vue 前端工程
- `backend/`：Spring Boot 后端工程
- `sql/`：手工建表与种子脚本
- `docs/`：需求冻结与实施计划
- `outputs/runtime/vibe-sessions/run-20260330-gym/`：运行回执

## 环境要求

- `JDK 8+`，本机验证通过 `JDK 17`
- `Maven 3.9+`
- `Node.js 22+`、`npm 10+`
- `MySQL 8`

## 数据库配置

后端默认连接：

- 数据库名：`gym_management`
- 用户名：`root`
- 密码：`123456`

配置文件位置：`backend/src/main/resources/application.yml`

说明：

- 后端启动时会自动执行 `backend/src/main/resources/schema.sql`
- 后端启动时会通过 `DataInitializer` 自动写入演示数据
- `sql/schema.sql` 与 `sql/seed.sql` 用于手工初始化或答辩演示

## 手工初始化数据库

```bash
mysql -uroot -p123456 < sql/schema.sql
mysql -uroot -p123456 < sql/seed.sql
```

## 启动方式

### 方式一：IDEA 启动后端

1. 用 IDEA 打开 `backend/`
2. 等待 Maven 依赖导入完成
3. 运行启动类 `com.gym.GymManagementApplication`
4. 打开健康接口：`http://localhost:8080/api/public/health`

### 方式二：命令行启动后端

```bash
cd backend
mvn spring-boot:run
```

### 启动前端

```bash
cd frontend
npm install
npm run dev
```

前端默认地址：`http://localhost:5173`

## 默认演示账号

- 管理员：`admin / 123456`
- 会员用户：`member / 123456`
- 普通用户：`user01 / 123456`

## 已验证命令

- `backend/`：`mvn test -q`
- `backend/`：`mvn -DskipTests package`
- `frontend/`：`npm run build`
- 后端冒烟：`GET /api/public/health`
- 前端冒烟：`GET http://127.0.0.1:5173/login`

## 界面说明

- 登录页背景图使用本地文件 `frontend/src/assets/gym-login-bg.svg`
- 整体视觉参考 `corporate-clean-style-pack` 与 `corporate-clean-hard-prompt.md`
- 管理页采用统一卡片、表格、弹窗与表单风格

## 常见问题

- MySQL 连接失败：确认本地 `MySQL` 服务已启动，且 `root / 123456` 可登录
- 端口冲突：检查 `8080` 与 `5173` 是否被其他程序占用
- 未出现演示数据：确认数据库为空后重启后端，或手工执行 `sql/seed.sql`
- IDEA 启动失败：确认项目 SDK 不低于 `JDK 8`
