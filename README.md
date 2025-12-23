# MyGnuCash - 会计系统

一个仿照 GnuCash 的会计系统，使用 Vue 3 和 Spring Boot 构建。

## 功能特性

### I. 总账会计
1. **企业初始化** - 企业名称、规模、注册资金
2. **管理会计科目** - 支持资产、负债、所有者权益、收入、费用等科目类型
3. **做分录** - 创建和管理会计分录，支持借贷平衡验证
4. **过账** - 将分录过账到总账
5. **对账** - 支持账目核对
6. **处理税务** - 税务处理功能
7. **定期业务** - 定期业务处理
8. **多货币处理** (可选)
9. **做会计报表**
   - 资产负债表
   - 利润表
   - 现金流量表

### II. 业务管理
1. **采购 (应付会计)**
   - 供应商管理
   - 订单管理
   - 项目管理 (可选)

2. **销售 (应收会计)**
   - 客户管理
   - 销售单管理 (发票)
   - 项目管理 (可选)

3. **员工费用**
   - 员工管理
   - 费用管理

## 技术栈

### 后端
- Spring Boot 3.2.0
- Spring Data JPA
- H2 Database (开发环境)
- MySQL (生产环境可选)
- Maven

### 前端
- Vue 3
- Vue Router
- Element Plus
- Axios

## 项目结构

```
myguncash/
├── backend/                 # Spring Boot 后端
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/myguncash/
│   │   │   │   ├── entity/      # 实体类
│   │   │   │   ├── repository/  # 数据访问层
│   │   │   │   ├── service/      # 业务逻辑层
│   │   │   │   ├── controller/  # 控制器层
│   │   │   │   └── config/      # 配置类
│   │   │   └── resources/
│   │   │       └── application.yml
│   │   └── test/
│   └── pom.xml
└── frontend/                # Vue 前端
    ├── src/
    │   ├── views/           # 页面组件
    │   ├── router/          # 路由配置
    │   ├── api/             # API 调用
    │   └── App.vue
    ├── public/
    └── package.json
```

## 快速开始

### 后端启动

1. 进入后端目录：
```bash
cd backend
```

2. 使用 Maven 构建和运行：
```bash
mvn spring-boot:run
```

后端服务将在 `http://localhost:8080/api` 启动。

### 前端启动

1. 进入前端目录：
```bash
cd frontend
```

2. 安装依赖：
```bash
npm install
```

3. 启动开发服务器：
```bash
npm run serve
```

前端应用将在 `http://localhost:3000` 启动。

## API 端点

### 企业
- `GET /api/companies` - 获取所有企业
- `POST /api/companies` - 创建企业
- `PUT /api/companies/{id}` - 更新企业
- `DELETE /api/companies/{id}` - 删除企业

### 会计科目
- `GET /api/accounts` - 获取所有科目
- `POST /api/accounts` - 创建科目
- `PUT /api/accounts/{id}` - 更新科目
- `DELETE /api/accounts/{id}` - 删除科目

### 分录
- `GET /api/journal-entries` - 获取所有分录
- `POST /api/journal-entries` - 创建分录
- `POST /api/journal-entries/{id}/post` - 过账
- `DELETE /api/journal-entries/{id}` - 删除分录

### 报表
- `GET /api/reports/balance-sheet?date={date}` - 资产负债表
- `GET /api/reports/income-statement?startDate={start}&endDate={end}` - 利润表
- `GET /api/reports/cash-flow-statement?startDate={start}&endDate={end}` - 现金流量表

更多 API 端点请参考各个 Controller 类。

## 数据库

默认使用 H2 内存数据库，数据在应用重启后会丢失。如需持久化，可以配置 MySQL：

在 `application.yml` 中修改：
```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/myguncash
    username: root
    password: yourpassword
    driver-class-name: com.mysql.cj.jdbc.Driver
```

## 开发说明

- 后端使用 Spring Boot 的自动配置，实体类会自动创建表结构
- 前端使用 Vue 3 Composition API
- 前后端通过 RESTful API 通信
- CORS 已配置，支持跨域请求

## 许可证

MIT License

