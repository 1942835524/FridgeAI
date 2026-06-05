# FridgeAI 家庭餐饮管家

> 基于 LLM Agent 的智能家庭餐饮管理系统，参考 Claude Code 架构设计

## 技术栈

- **后端**: Java 17 + Spring Boot 3.2 + MyBatis-Plus
- **前端**: Vue3 + TypeScript + Element Plus
- **数据库**: MySQL 8.0 + Redis 7.x
- **AI**: LLM API (Agent Loop + Tool Calling)
- **部署**: Docker Compose

## 快速启动

### 1. 环境要求

- JDK 17+
- Maven 3.9+
- Node.js 18+
- Docker & Docker Compose

### 2. 配置环境变量

编辑 `.env` 文件，填入你的 LLM API Key：

```env
LLM_API_KEY=your-api-key-here
LLM_BASE_URL=https://token-plan-sgp.xiaomimimo.com/v1
```

### 3. 启动数据库

```bash
docker compose up -d mysql redis
```

### 4. 启动后端

```bash
cd backend
mvn spring-boot:run
```

### 5. 启动前端

```bash
cd frontend
npm install
npm run dev
```

### 6. 访问

- 前端: http://localhost:5173
- 后端 API: http://localhost:8080/api

## 一键部署

```bash
docker compose up -d
```

访问 http://localhost 即可使用。

## API 文档

### Agent 对话

```
POST /api/chat
Body: { "sessionId": "xxx", "userId": 1, "message": "家里有什么食材？" }
Response: SSE 流式返回
```

### 食材库存

```
GET  /api/fridge/list?userId=1&category=all
POST /api/fridge/confirm-purchase
Body: { "userId": 1, "items": [...], "source": "manual" }
```

### 健康管理

```
POST /api/health/goal
GET  /api/health/goal?userId=1
POST /api/health/meal/log
GET  /api/health/meal/today?userId=1
```

## 项目结构

```
FridgeAI/
├── backend/                    # Spring Boot 后端
│   └── src/main/java/com/fridgeai/
│       ├── agent/              # Agent 核心（AgentService, ClaudeClient, ToolChain）
│       ├── tools/              # 工具实现（食谱搜索、库存查询等）
│       ├── service/            # 业务服务
│       ├── entity/             # 数据库实体
│       ├── mapper/             # MyBatis Mapper
│       ├── controller/         # REST API
│       ├── config/             # 配置类
│       └── common/             # 通用工具
├── frontend/                   # Vue3 前端
│   └── src/
│       ├── views/              # 页面组件
│       ├── components/         # 通用组件
│       └── api/                # API 调用
├── sql/                        # 数据库初始化脚本
└── docker-compose.yml          # Docker 部署配置
```

## 架构亮点

- **Agent Loop**: 参考 Claude Code 的 while 循环模式，调用 LLM → 执行工具 → 结果回传
- **ToolChain**: 策略模式 + Spring IoC 自动发现，新增工具只需实现接口
- **AOP Hook**: Spring AOP 实现 PreToolUse/PostToolUse 拦截，日志/指标零侵入
- **Memory 系统**: LLM 自动提取用户偏好，MySQL 持久化 + Redis 缓存
- **Context Compact**: 四层上下文压缩，支持 50+ 轮长对话
