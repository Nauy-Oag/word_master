# Word Master - 智能背单词系统

一个基于 Spring Boot 3 + Vue 3 的现代化背单词应用，采用艾宾浩斯遗忘曲线算法优化复习间隔。

## 技术栈

### 后端
- Java 17+
- Spring Boot 3.2.x
- MyBatis Plus 3.5.x
- MySQL 8.0
- JWT 认证

### 前端
- Vue 3 (Composition API)
- Vite 5
- Tailwind CSS
- Element Plus
- Pinia
- Vue Router
- ECharts

## 项目结构

```
├── backend/                    # 后端项目
│   ├── src/main/java/com/wordmaster/
│   │   ├── config/            # 配置类
│   │   ├── controller/        # 控制器
│   │   ├── service/           # 业务逻辑
│   │   ├── mapper/            # 数据访问层
│   │   ├── entity/            # 实体类
│   │   ├── dto/               # 数据传输对象
│   │   ├── common/            # 公共类
│   │   ├── interceptor/       # 拦截器
│   │   └── util/              # 工具类
│   └── sql/                   # 数据库脚本
│
└── frontend/                  # 前端项目
    ├── src/
    │   ├── api/               # API 接口
    │   ├── components/        # 公共组件
    │   ├── layouts/           # 布局组件
    │   ├── router/            # 路由配置
    │   ├── store/             # Pinia 状态管理
    │   └── views/             # 页面组件
    └── ...
```

## 快速开始

### 1. 数据库配置

```bash
# 登录 MySQL 并执行建表脚本
mysql -u root -p < backend/sql/schema.sql
```

### 2. 启动后端

```bash
cd backend

# 修改 application.yml 中的数据库配置
# 然后运行
mvn spring-boot:run
```

后端默认运行在 `http://localhost:8080/api`

### 3. 启动前端

```bash
cd frontend

# 安装依赖
npm install

# 开发模式运行
npm run dev
```

前端默认运行在 `http://localhost:3000`

## 核心功能

### 1. 用户认证
- 用户注册与登录
- JWT Token 认证
- 路由守卫保护

### 2. 词库浏览
- 分页查看单词列表
- 按关键词搜索
- 按分类/难度筛选

### 3. 背单词核心
- 卡片式背诵界面
- 点击翻转查看释义
- 三种反馈："认识"、"模糊"、"不认识"
- 基于艾宾浩斯曲线的复习算法

### 4. 进度统计
- 今日已学单词数
- 待复习单词数
- 已掌握单词数
- 可视化图表展示

## API 文档

启动后端后访问 Swagger UI:
```
http://localhost:8080/api/doc.html
```

## 学习算法

采用改进的艾宾浩斯遗忘曲线算法：

| 反馈类型 | 掌握等级变化 | 下次复习间隔 |
|---------|-------------|-------------|
| 不认识   | -2 (最低0)  | 1分钟       |
| 模糊     | -1 (最低0)  | 当前间隔/2  |
| 认识     | +1 (最高5)  | 根据等级递增 |

复习间隔梯度：1分钟 → 5分钟 → 30分钟 → 12小时 → 1天 → 3天 → 7天

## 截图预览

### 登录页面
现代化的玻璃态设计，深色主题

### 背单词界面
卡片翻转动画，流畅的交互体验

### Dashboard
统计图表展示学习进度

## License

MIT License

