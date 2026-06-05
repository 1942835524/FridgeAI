# FridgeAI 智能冰箱管家 · 详细执行规划书（修订版）

> **版本**：v2.0（基于架构评审报告修订）
> **修订依据**：整合 `FridgeAI_架构评审报告.md` 中的 P0–P3 问题修复方案
> **核心变化**：
> 1. 拆分为 **MVP 版（4 周）** 和 **完整版（8 周）**，面试前先保证 MVP 跑通
> 2. 将架构评审中的 10 项修复清单按优先级嵌入各阶段开发任务
> 3. 每日任务量砍半，增加缓冲时间，降低烂尾风险
> 4. 统一 `userId` 为 `Long`、修正小票确认流程、精简 Multi-Agent 等关键修正
> 5. 前端框架统一为 **Vue3 + Element Plus**（与规划书一致）

---

## 目录

1. [总体规划与里程碑](#一总体规划与里程碑)
2. [架构评审修复清单（嵌入开发流程）](#二架构评审修复清单)
3. [前置准备：Day 0 环境搭建](#三前置准备day-0)
4. [Phase 1：Agent 核心骨架（Week 1）](#四phase-1agent-核心骨架week-1)
5. [Phase 2：食材入库 + 食谱推荐（Week 2）](#五phase-2食材入库--食谱推荐week-2)
6. [Phase 3：营养闭环 + Memory（Week 3）](#六phase-3营养闭环--memoryweek-3)
7. [Phase 4：前端 + 部署（Week 4 — MVP 交付）](#七phase-4前端--部署week-4--mvp-交付)
8. [Phase 5：增强功能（Week 5-6 — 完整版）](#八phase-5增强功能week-5-6--完整版)
9. [Phase 6：打磨与面试准备（Week 7-8）](#九phase-6打磨与面试准备week-7-8)
10. [风险预案与降级策略](#十风险预案与降级策略)
11. [验收清单](#十一验收清单)
12. [每日开发检查模板](#十二每日开发检查模板)

---

## 一、总体规划与里程碑

### 1.1 双版本策略

```
┌─────────────────────────────────────────────────────────────────┐
│                    MVP 版（4 周）— 必须交付                       │
│  核心闭环：Agent Loop → 小票入库 → 食谱推荐 → 营养记录 → 基础前端  │
└───────────────────────────────┬─────────────────────────────────┘
                                │ 增量叠加
┌───────────────────────────────▼─────────────────────────────────┐
│                 完整版（+4 周 = 8 周）— 争取交付                   │
│  Kafka 异步 + 体重追踪 + 定时任务 + 高级前端 + 部署上线             │
└─────────────────────────────────────────────────────────────────┘
```

### 1.2 里程碑节点

| 里程碑 | 时间 | 验收标准 | 优先级 |
|--------|------|---------|--------|
| **M1：Agent 能跑** | Week 1 结束 | curl 调用能完成对话（无工具），Agent Loop 循环正常 | 🔴 必须 |
| **M2：入库闭环** | Week 2 结束 | 拍小票 → 识别 → 前端确认 → 入库 → 查库存 → 推荐食谱 | 🔴 必须 |
| **M3：营养闭环** | Week 3 结束 | 推荐考虑剩余热量，记住用户偏好，支持长对话 | 🔴 必须 |
| **M4：前端可用** | Week 4 结束 | 浏览器能完成完整流程，Docker Compose 一键启动 | 🔴 必须 |
| M5：异步上线 | Week 6 结束 | Kafka 异步处理，体重趋势分析，定时提醒 | 🟡 争取 |
| M6：线上部署 | Week 7 结束 | 任何人通过 URL 可访问 Demo | 🟡 争取 |
| M7：秋招就绪 | Week 8 结束 | 简历、博客、Demo 视频全部就绪 | 🟡 争取 |

### 1.3 每日时间分配

| 时段 | 时长 | 内容 | 说明 |
|------|------|------|------|
| 上午 | 2.5h | 核心编码 | 精力最好的时段写核心逻辑 |
| 下午 | 2.5h | 核心编码 | 继续开发 + 调试 |
| 晚上 | 1.5h | 测试 + 文档 + 学习 | 提交代码、写日志、查文档 |
| **日均** | **6.5h** | | 低于原计划的 8h，留出弹性 |

---

## 二、架构评审修复清单

> 以下问题来自 `FridgeAI_架构评审报告.md`，已按优先级嵌入各阶段任务。

### 2.1 修复总览

| 优先级 | 问题 | 修复方案 | 嵌入阶段 | 预估耗时 |
|--------|------|---------|---------|---------|
| **P0** | `userId` 类型不一致（String vs Long） | 统一为 `Long`，工具通过 `AgentContext` 获取 | Phase 1, Day 2 | 0.5h |
| **P0** | 小票确认流程设计缺陷 | 确认入库改为前端直接调 REST API，不经过 Agent | Phase 2, Day 8 | 0.5h |
| **P1** | Milvus 过度设计 | MVP 阶段用 MySQL LIKE + Spring AI SimpleVectorStore | Phase 2, Day 9 | 已简化 |
| **P1** | Multi-Agent 拆分过细 | MVP 用单 Agent + ToolChain，完整版再拆 2-3 个 | Phase 1, Day 3 | 已简化 |
| **P1** | 数据库缺 `created_at`、外键循环依赖 | 建表时统一补全，明确 `fridge_consumption` 关联方向 | Phase 1, Day 1 | 0.5h |
| **P2** | Kafka 消费者无 DLQ | `KafkaConfig` 中配置 `DefaultErrorHandler` + DLQ | Phase 5, Day 29 | 0.5h |
| **P2** | 降级模型 URL 错误 | 改为 Claude Haiku（同 API 格式），或用适配器模式 | Phase 1, Day 4 | 0.5h |
| **P2** | `compactHistory()` 无频率限制 | 加入同会话最多 3 次限制，引入 Token 估算 | Phase 3, Day 15 | 0.5h |
| **P3** | `@Scheduled` 多实例重复 | 代码注释标注 TODO，面试时主动说明 | Phase 5, Day 31 | 0.1h |
| **P3** | 工具执行上下文 `userId` 来源不明 | `AgentContext` 对象 + `ThreadLocal` 注入 | Phase 1, Day 2 | 已含 |

### 2.2 关键修正详解

#### 修正 1：统一 `userId` 为 Long + AgentContext 注入

```java
// 新增：Agent 上下文对象
@Data
@Builder
public class AgentContext {
    private Long userId;        // 统一 Long 类型
    private String sessionId;
    private Map<String, Object> metadata;
}

// 修改：ToolHandler 接口增加 context 参数
public interface ToolHandler {
    String getName();
    String getDescription();
    ToolDefinition getDefinition();
    ToolResult execute(AgentContext context, Map<String, Object> input);  // 新增 context
}

// 修改：AgentService 入口存入 ThreadLocal
public Flux<String> agentLoop(String sessionId, Long userId, String userMessage) {
    AgentContext context = AgentContext.builder()
        .userId(userId)
        .sessionId(sessionId)
        .build();
    AgentContextHolder.set(context);  // ThreadLocal
    try {
        // ... 核心循环
    } finally {
        AgentContextHolder.clear();
    }
}
```

#### 修正 2：小票确认流程改为前端直接操作

```
原设计（有缺陷）：
  用户上传图片 → Agent 调用 ReceiptScanTool → 返回 pending_confirm
  → 用户说"确认" → LLM 理解意图 → 再次调用 Tool → 入库
  ❌ LLM 可能误解"确认"的意图

修正后：
  用户上传图片 → 前端调用 POST /api/fridge/scan-receipt → 返回识别结果 JSON
  → 前端展示可编辑表格 → 用户点击"确认入库"按钮
  → 前端直接调用 POST /api/fridge/confirm-purchase → 入库
  ✅ 确认流程不经过 Agent，交互清晰
```

#### 修正 3：向量检索降级方案

```
MVP 阶段（Week 2）：
  MySQL LIKE 关键词匹配 → 够用，500 条食谱无需向量检索

完整版（Week 5-6，可选）：
  Spring AI SimpleVectorStore（内存向量）→ 跑通 RAG 流程
  或 pgvector / Chroma → 生产级方案

面试话术：
  "当前数据量小，先用 MySQL 关键词匹配验证业务流程。
   架构上预留了向量检索接口，生产化时接入 Milvus/pgvector 即可。"
```

---

## 三、前置准备：Day 0

> 目标：1 天完成所有环境搭建，确保开发环境可用。

### 3.1 环境清单

```bash
# Java 环境
- JDK 17+（推荐 Amazon Corretto 17）
- Maven 3.9+
- IntelliJ IDEA（社区版）

# 数据库 & 中间件（Docker Compose 一键启动）
- MySQL 8.0
- Redis 7.x
- Docker Desktop

# 前端环境
- Node.js 18+
- pnpm

# API Key（提前准备）
- Claude API Key（console.anthropic.com）
- Edamam Nutrition API Key（免费注册）
```

### 3.2 Docker Compose（开发环境）

```yaml
# docker-compose.dev.yml
version: '3.8'
services:
  mysql:
    image: mysql:8.0
    environment:
      MYSQL_ROOT_PASSWORD: root123
      MYSQL_DATABASE: fridgeai
      MYSQL_CHARACTER_SET_SERVER: utf8mb4
      MYSQL_COLLATION_SERVER: utf8mb4_unicode_ci
    ports:
      - "3306:3306"
    volumes:
      - mysql_data:/var/lib/mysql
      - ./sql/init.sql:/docker-entrypoint-initdb.d/init.sql

  redis:
    image: redis:7-alpine
    ports:
      - "6379:6379"
    command: redis-server --maxmemory 256mb --maxmemory-policy allkeys-lru

volumes:
  mysql_data:
```

> **注意**：MVP 阶段不需要 Kafka 和 Milvus。Week 5 再引入。

### 3.3 项目初始化

```bash
# 1. 创建项目目录
mkdir fridgeai && cd fridgeai

# 2. 使用 Spring Initializr 创建后端项目
#    选择：Spring Web, Spring Security, MyBatis-Plus, Redis
#    Group: com.fridgeai, Artifact: fridgeai

# 3. 创建前端项目
npm create vue@latest frontend
# 选择：TypeScript, Vue Router, Pinia

# 4. 初始化 Git
git init
git remote add origin https://github.com/yourusername/fridgeai.git
```

### 3.4 交付物

- [ ] `docker-compose.dev.yml` 能 `docker compose up -d` 启动 MySQL + Redis
- [ ] Spring Boot 空项目能启动（端口 8080）
- [ ] Vue3 项目能启动（端口 5173）
- [ ] Git 仓库创建完成，首次提交

---

## 四、Phase 1：Agent 核心骨架（Week 1）

> **目标**：搭建 Agent 核心框架，实现 Agent Loop + ToolChain，能进行基础对话
> **修复嵌入**：P0 userId 统一、P1 Multi-Agent 精简、P2 降级模型修正

---

### Day 1：Spring Boot 骨架 + 数据库建表

**上午（2.5h）**：
- [ ] 配置 `pom.xml` 依赖

```xml
<!-- 核心依赖 -->
<dependencies>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-web</artifactId>
    </dependency>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-data-redis</artifactId>
    </dependency>
    <dependency>
        <groupId>com.baomidou</groupId>
        <artifactId>mybatis-plus-spring-boot3-starter</artifactId>
        <version>3.5.5</version>
    </dependency>
    <dependency>
        <groupId>com.mysql</groupId>
        <artifactId>mysql-connector-j</artifactId>
        <scope>runtime</scope>
    </dependency>
    <dependency>
        <groupId>com.squareup.okhttp3</groupId>
        <artifactId>okhttp</artifactId>
        <version>4.12.0</version>
    </dependency>
    <dependency>
        <groupId>com.fasterxml.jackson.core</groupId>
        <artifactId>jackson-databind</artifactId>
    </dependency>
    <dependency>
        <groupId>org.projectlombok</groupId>
        <artifactId>lombok</artifactId>
        <optional>true</optional>
    </dependency>
</dependencies>
```

- [ ] 配置 `application.yml`

```yaml
server:
  port: 8080

spring:
  datasource:
    url: jdbc:mysql://localhost:3306/fridgeai?useSSL=false&serverTimezone=Asia/Shanghai&characterEncoding=utf8mb4
    username: root
    password: root123
    driver-class-name: com.mysql.cj.jdbc.Driver
  data:
    redis:
      host: localhost
      port: 6379

mybatis-plus:
  mapper-locations: classpath:mapper/*.xml
  configuration:
    map-underscore-to-camel-case: true

claude:
  api:
    key: ${CLAUDE_API_KEY:your-api-key-here}
    url: https://api.anthropic.com
    model: claude-sonnet-4-6
    max-tokens: 8000
```

**下午（2.5h）**：
- [ ] 创建项目目录结构

```
src/main/java/com/fridgeai/
├── agent/          # Agent 核心（Phase 1 重点）
├── tools/          # 工具实现（Phase 2 重点）
├── service/        # 业务服务
├── entity/         # 数据库实体
├── mapper/         # MyBatis Mapper
├── controller/     # REST API
├── cache/          # Redis 缓存
├── config/         # 配置类
├── common/         # 通用工具（JsonUtil, Result 等）
└── aspect/         # AOP 切面
```

- [ ] 编写 MySQL 建表 SQL（已按架构评审修正）

```sql
-- 用户表（统一 BIGINT）
CREATE TABLE `user` (
    id          BIGINT PRIMARY KEY AUTO_INCREMENT,
    username    VARCHAR(50) NOT NULL UNIQUE,
    email       VARCHAR(100) NOT NULL,
    created_at  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- 用户健康档案（补全 created_at）
CREATE TABLE user_health_profile (
    user_id         BIGINT PRIMARY KEY,
    goal            ENUM('lose_fat','gain_muscle','maintain') NOT NULL,
    daily_cal_target INT NOT NULL COMMENT '每日目标热量(kcal)',
    protein_target  INT COMMENT '蛋白质目标(g)',
    carb_target     INT COMMENT '碳水目标(g)',
    fat_target      INT COMMENT '脂肪目标(g)',
    height_cm       INT,
    weight_kg       DECIMAL(5,2),
    family_size     TINYINT DEFAULT 1 COMMENT '家庭人数',
    allergies       JSON COMMENT '过敏源列表',
    taste_preferences JSON COMMENT '口味偏好',
    created_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES `user`(id)
);

-- 采购记录表
CREATE TABLE grocery_purchase (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id         BIGINT NOT NULL,
    purchase_date   DATE NOT NULL,
    source          ENUM('receipt', 'photo', 'manual') NOT NULL,
    receipt_image   VARCHAR(500),
    raw_text        TEXT,
    item_count      INT,
    total_amount    DECIMAL(10,2),
    created_at      DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_user_date (user_id, purchase_date),
    FOREIGN KEY (user_id) REFERENCES `user`(id)
);

-- 冰箱食材库存
CREATE TABLE fridge_item (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id         BIGINT NOT NULL,
    ingredient_name VARCHAR(100) NOT NULL,
    quantity        DECIMAL(8,2) NOT NULL,
    unit            VARCHAR(20) NOT NULL,
    category        VARCHAR(50),
    purchase_date   DATE,
    expire_date     DATE,
    status          ENUM('active', 'consumed', 'expired') DEFAULT 'active',
    source_id       BIGINT,
    created_at      DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_user_status (user_id, status),
    INDEX idx_expire (expire_date),
    FOREIGN KEY (user_id) REFERENCES `user`(id),
    FOREIGN KEY (source_id) REFERENCES grocery_purchase(id)
);

-- 食材消耗记录（明确关联方向：meal_record → fridge_consumption）
CREATE TABLE fridge_consumption (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    fridge_item_id  BIGINT NOT NULL,
    quantity_used   DECIMAL(8,2) NOT NULL,
    used_for        VARCHAR(200),
    meal_record_id  BIGINT,
    consumed_at     DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (fridge_item_id) REFERENCES fridge_item(id),
    FOREIGN KEY (meal_record_id) REFERENCES meal_record(id)
);

-- 食谱表
CREATE TABLE recipe (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    name            VARCHAR(200) NOT NULL,
    calories        INT NOT NULL,
    protein         DECIMAL(6,2),
    carbs           DECIMAL(6,2),
    fat             DECIMAL(6,2),
    cook_time_min   INT,
    difficulty      TINYINT,
    ingredients     JSON,
    steps           JSON COMMENT '烹饪步骤',
    tags            JSON COMMENT '标签（减脂/增肌/快手菜等）',
    created_at      DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_calories (calories)
);

-- 饮食记录
CREATE TABLE meal_record (
    id          BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id     BIGINT NOT NULL,
    recipe_id   BIGINT,
    meal_type   ENUM('breakfast','lunch','dinner','snack') NOT NULL,
    dish_name   VARCHAR(200),
    calories    INT NOT NULL,
    protein     DECIMAL(6,2),
    carbs       DECIMAL(6,2),
    fat         DECIMAL(6,2),
    record_date DATE NOT NULL,
    created_at  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_user_date (user_id, record_date),
    FOREIGN KEY (user_id) REFERENCES `user`(id)
);

-- 体重记录
CREATE TABLE weight_record (
    id          BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id     BIGINT NOT NULL,
    weight_kg   DECIMAL(5,2) NOT NULL,
    body_fat_rate DECIMAL(4,1),
    record_date DATE NOT NULL,
    note        VARCHAR(200),
    created_at  DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_user_date (user_id, record_date),
    UNIQUE KEY uk_user_date (user_id, record_date),
    FOREIGN KEY (user_id) REFERENCES `user`(id)
);
```

- [ ] 创建 MyBatis-Plus 实体类（8 个 Entity）

**晚上（1.5h）**：
- [ ] 创建 Mapper 接口
- [ ] 启动项目验证数据库连接
- [ ] Git 首次提交：`feat: project skeleton + database schema`

**交付物**：项目能启动，8 张表创建完成

---

### Day 2：Claude API 客户端 + AgentContext

**上午（2.5h）**：
- [ ] 创建 `ClaudeClient` 类（封装 Claude API 调用）

```java
@Service
@Slf4j
public class ClaudeClient {

    @Value("${claude.api.key}")
    private String apiKey;

    @Value("${claude.api.url}")
    private String apiUrl;

    @Value("${claude.api.model}")
    private String model;

    @Value("${claude.api.max-tokens}")
    private int maxTokens;

    private final OkHttpClient httpClient = new OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(120, TimeUnit.SECONDS)
        .build();

    public ClaudeResponse chat(String system, List<Message> messages,
                                List<ToolDefinition> tools) {
        Map<String, Object> body = new HashMap<>();
        body.put("model", model);
        body.put("max_tokens", maxTokens);
        body.put("system", system);
        body.put("messages", messages.stream()
            .map(Message::toApiFormat)
            .collect(Collectors.toList()));
        if (tools != null && !tools.isEmpty()) {
            body.put("tools", tools.stream()
                .map(ToolDefinition::toApiFormat)
                .collect(Collectors.toList()));
        }

        Request request = new Request.Builder()
            .url(apiUrl + "/v1/messages")
            .addHeader("x-api-key", apiKey)
            .addHeader("anthropic-version", "2023-06-01")
            .addHeader("content-type", "application/json")
            .post(RequestBody.create(
                JsonUtil.toJson(body),
                MediaType.parse("application/json")))
            .build();

        try (Response response = httpClient.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new ClaudeApiException("API error: " + response.code(), response.code());
            }
            return ClaudeResponse.fromJson(response.body().string());
        } catch (IOException e) {
            throw new ClaudeApiException("Network error: " + e.getMessage(), 0);
        }
    }
}
```

- [ ] 创建消息模型类：`Message.java`, `ClaudeResponse.java`, `ToolResult.java`

**下午（2.5h）**：
- [ ] 创建 `AgentContext` + `AgentContextHolder`（修复 P0 userId 问题）

```java
// AgentContext.java
@Data
@Builder
public class AgentContext {
    private Long userId;
    private String sessionId;
}

// AgentContextHolder.java（ThreadLocal）
public class AgentContextHolder {
    private static final ThreadLocal<AgentContext> CONTEXT = new ThreadLocal<>();

    public static void set(AgentContext context) { CONTEXT.set(context); }
    public static AgentContext get() { return CONTEXT.get(); }
    public static void clear() { CONTEXT.remove(); }
}
```

- [ ] 创建 `ToolHandler` 接口（带 `AgentContext` 参数）
- [ ] 创建 `ToolDefinition` 类

**晚上（1.5h）**：
- [ ] 编写单元测试：验证 Claude API 连通性
- [ ] 提交代码：`feat: ClaudeClient + AgentContext + message models`

**交付物**：能调用 Claude API 返回结果，AgentContext 框架就绪

---

### Day 3：Agent Loop + ToolChain

**上午（2.5h）**：
- [ ] 创建 `ToolChain`（工具注册中心，策略模式 + Spring IoC）

```java
@Component
@Slf4j
public class ToolChain {
    private final Map<String, ToolHandler> handlers = new ConcurrentHashMap<>();
    private final List<ToolDefinition> definitions = new ArrayList<>();

    @Autowired
    private List<ToolHandler> toolHandlers;

    @PostConstruct
    public void init() {
        for (ToolHandler handler : toolHandlers) {
            handlers.put(handler.getName(), handler);
            definitions.add(handler.getDefinition());
            log.info("Registered tool: {}", handler.getName());
        }
    }

    public ToolResult execute(String toolName, AgentContext context, Map<String, Object> input) {
        ToolHandler handler = handlers.get(toolName);
        if (handler == null) {
            return ToolResult.error("Unknown tool: " + toolName);
        }
        return handler.execute(context, input);
    }

    public List<ToolDefinition> getToolDefinitions() {
        return definitions;
    }
}
```

**下午（2.5h）**：
- [ ] 创建 `AgentService`（核心 Agent Loop）

```java
@Service
@Slf4j
public class AgentService {

    @Autowired private ClaudeClient claudeClient;
    @Autowired private ToolChain toolChain;
    @Autowired private MemoryService memoryService;
    @Autowired private CompactService compactService;
    @Autowired private SystemPromptBuilder promptBuilder;

    private final Map<String, List<Message>> messageStore = new ConcurrentHashMap<>();

    public Flux<String> agentLoop(String sessionId, Long userId, String userMessage) {
        AgentContext context = AgentContext.builder()
            .userId(userId).sessionId(sessionId).build();
        AgentContextHolder.set(context);

        return Flux.create(sink -> {
            try {
                // 1. 加载用户记忆
                UserMemory memory = memoryService.loadMemory(userId);

                // 2. 构建消息列表
                List<Message> messages = messageStore.computeIfAbsent(
                    sessionId, k -> new ArrayList<>());
                messages.add(Message.user(userMessage));

                // 3. 上下文压缩
                messages = compactService.compactIfNeeded(messages);

                // 4. 动态 System Prompt
                String systemPrompt = promptBuilder.build(userId, memory);

                // 5. Agent 核心循环
                int round = 0;
                while (round++ < 30) {
                    ClaudeResponse response = claudeClient.chat(
                        systemPrompt, messages, toolChain.getToolDefinitions());

                    messages.add(Message.assistant(response.getContent()));

                    if (response.getStopReason() != StopReason.TOOL_USE) {
                        response.getTextBlocks().forEach(b -> sink.next(b.getText()));
                        break;
                    }

                    List<ToolResult> results = new ArrayList<>();
                    for (ToolUseBlock toolUse : response.getToolUses()) {
                        sink.next("[调用工具: " + toolUse.getName() + "]\n");
                        ToolResult result = toolChain.execute(
                            toolUse.getName(), context, toolUse.getInput());
                        results.add(result);
                    }
                    messages.add(Message.toolResults(results));
                }

                // 6. 对话结束后提取记忆
                memoryService.extractAndSave(userId, messages);
                messageStore.put(sessionId, messages);

            } catch (Exception e) {
                sink.next("抱歉，处理出错了：" + e.getMessage());
            } finally {
                AgentContextHolder.clear();
                sink.complete();
            }
        });
    }
}
```

- [ ] 创建空的 `MemoryService`, `CompactService`, `SystemPromptBuilder`（先返回默认值，后续迭代填充）

**晚上（1.5h）**：
- [ ] 编写单元测试：验证 Agent Loop 能正常对话（无工具调用）
- [ ] 提交代码：`feat: AgentService + ToolChain core loop`

**交付物**：Agent 能进行简单对话（curl 调用返回结果）

---

### Day 4：第一个工具 + Hook 系统

**上午（2.5h）**：
- [ ] 实现 `ListFridgeTool`（查看冰箱库存）

```java
@Component
public class ListFridgeTool implements ToolHandler {

    @Autowired private FridgeService fridgeService;

    @Override
    public String getName() { return "list_fridge"; }

    @Override
    public String getDescription() { return "查看冰箱当前库存"; }

    @Override
    public ToolDefinition getDefinition() {
        return ToolDefinition.builder()
            .name(getName())
            .description(getDescription())
            .inputSchema(Map.of(
                "type", "object",
                "properties", Map.of(
                    "category", Map.of(
                        "type", "string",
                        "enum", List.of("蔬菜","水果","肉类","蛋奶","粮油","调味品","all"),
                        "description", "按分类筛选",
                        "default", "all"
                    )
                ),
                "required", List.of()
            ))
            .build();
    }

    @Override
    public ToolResult execute(AgentContext context, Map<String, Object> input) {
        String category = (String) input.getOrDefault("category", "all");
        List<FridgeItem> items = fridgeService.queryActiveItems(context.getUserId(), category);
        // ... 格式化输出
        return ToolResult.success(formatted);
    }
}
```

**下午（2.5h）**：
- [ ] 创建 `ToolExecutionAspect`（Spring AOP Hook 系统）

```java
@Aspect
@Component
@Slf4j
public class ToolExecutionAspect {

    @Before("execution(* com.fridgeai.agent.ToolChain.execute(..))")
    public void beforeTool(JoinPoint jp) {
        String toolName = (String) jp.getArgs()[0];
        log.info("[PreToolUse] tool={}", toolName);
        MDC.put("tool_start", String.valueOf(System.currentTimeMillis()));
    }

    @AfterReturning(pointcut = "execution(* com.fridgeai.agent.ToolChain.execute(..))", returning = "result")
    public void afterTool(JoinPoint jp, Object result) {
        long start = Long.parseLong(MDC.get("tool_start"));
        long duration = System.currentTimeMillis() - start;
        ToolResult tr = (ToolResult) result;
        log.info("[PostToolUse] tool={}, success={}, duration={}ms",
            jp.getArgs()[0], tr.isSuccess(), duration);
    }
}
```

- [ ] 创建 `FridgeService`（基础 CRUD）

**晚上（1.5h）**：
- [ ] 测试：Agent 调用 `list_fridge` 工具返回库存
- [ ] 提交代码：`feat: ListFridgeTool + AOP Hook system`

**交付物**：Agent 能调用工具查询库存

---

### Day 5：REST API + 异常处理

**上午（2.5h）**：
- [ ] 创建 `AgentController`

```java
@RestController
@RequestMapping("/api")
public class AgentController {

    @Autowired private AgentService agentService;

    @PostMapping("/chat")
    public Flux<String> chat(@RequestBody ChatRequest request) {
        return agentService.agentLoop(
            request.getSessionId(),
            request.getUserId(),
            request.getMessage()
        );
    }
}
```

- [ ] 创建 `FridgeController`（CRUD 接口）

**下午（2.5h）**：
- [ ] 全局异常处理 `GlobalExceptionHandler`
- [ ] 统一响应体 `ApiResult<T>`
- [ ] Claude API 错误分类处理（429 限流、400 参数错误、500 服务端错误）

**晚上（1.5h）**：
- [ ] 用 Postman 测试所有 API
- [ ] 提交代码：`feat: REST API + exception handling`

**交付物**：完整的 REST API 可通过 Postman 调用

---

### Day 6-7：单元测试 + Week 1 验收

**Day 6（6.5h）**：
- [ ] 编写 `AgentServiceTest`（Mock ClaudeClient，验证循环逻辑）
- [ ] 编写 `ToolChainTest`（验证工具注册和分发）
- [ ] 编写 `FridgeServiceTest`（验证 CRUD）
- [ ] 修复测试发现的 Bug

**Day 7（6.5h）**：
- [ ] 端到端测试：curl → AgentController → AgentService → ClaudeClient
- [ ] 编写 README.md（项目说明、启动方式、API 文档）
- [ ] Git 提交：`test: unit tests for Week 1 milestone`

**Week 1 验收标准**：
```bash
# 基础对话
curl -X POST http://localhost:8080/api/chat \
  -H "Content-Type: application/json" \
  -d '{"sessionId":"test","userId":1,"message":"你好"}'

# 工具调用（需先手动插入测试数据）
curl -X POST http://localhost:8080/api/chat \
  -H "Content-Type: application/json" \
  -d '{"sessionId":"test","userId":1,"message":"冰箱里有什么？"}'
```

---

## 五、Phase 2：食材入库 + 食谱推荐（Week 2）

> **目标**：跑通「拍小票 → 识别 → 前端确认 → 入库 → 推荐食谱」完整闭环
> **修复嵌入**：P0 小票确认流程修正、P1 向量检索降级

---

### Day 8：小票识别工具（核心亮点）

**上午（2.5h）**：
- [ ] 创建 `ReceiptScanTool`（仅负责识别，不负责入库）

```java
@Component
public class ReceiptScanTool implements ToolHandler {

    @Autowired private ClaudeClient claudeClient;

    @Override
    public String getName() { return "scan_receipt"; }

    @Override
    public ToolResult execute(AgentContext context, Map<String, Object> input) {
        String imageBase64 = (String) input.get("image_base64");

        String prompt = """
            请识别这张购物小票中的商品信息。
            以 JSON 数组格式返回，每个商品包含：
            - name: 商品名称
            - quantity: 数量
            - unit: 单位（个/斤/克/盒/袋）
            - category: 分类（蔬菜/水果/肉类/蛋奶/粮油/调味品/其他）
            只返回 JSON 数组。
            """;

        // Claude 多模态调用
        ClaudeResponse response = claudeClient.chat(
            "你是购物小票识别专家。只返回JSON。",
            List.of(Message.user(List.of(
                ImageBlock.base64(imageBase64, "image/jpeg"),
                TextBlock.of(prompt)
            ))),
            List.of()
        );

        List<ReceiptItem> items = JsonUtil.parseList(response.getTextContent(), ReceiptItem.class);
        return ToolResult.success(JsonUtil.toJson(items));
    }
}
```

**下午（2.5h）**：
- [ ] 创建 `POST /api/fridge/scan-receipt`（上传图片，返回识别结果 JSON）
- [ ] 创建 `POST /api/fridge/confirm-purchase`（前端确认后调用，直接入库）

> **关键修正**：确认入库是独立的 REST 接口，不经过 Agent。前端展示可编辑表格，用户点击确认后直接调用此接口。

**晚上（1.5h）**：
- [ ] 测试：上传小票图片，验证识别结果
- [ ] 优化 Prompt 提升准确率
- [ ] 提交代码：`feat: ReceiptScanTool + confirm-purchase API`

---

### Day 9：食谱搜索工具 + 种子数据

**上午（2.5h）**：
- [ ] 准备食谱种子数据（100 道家常菜 JSON）
- [ ] 创建 `RecipeService`（MySQL 关键词搜索）

> **降级方案**：MVP 阶段用 MySQL `LIKE` + `JSON_CONTAINS` 匹配食材，不引入向量数据库。

```java
@Service
public class RecipeService {

    public List<Recipe> searchByIngredients(List<String> ingredients, Integer maxCalories) {
        // 构建 SQL：匹配包含任意指定食材的食谱
        QueryWrapper<Recipe> wrapper = new QueryWrapper<>();
        if (maxCalories != null) {
            wrapper.le("calories", maxCalories);
        }
        // 按食材匹配数量排序
        List<Recipe> all = recipeMapper.selectList(wrapper);
        return all.stream()
            .sorted(Comparator.comparingInt(r -> -countMatches(r.getIngredients(), ingredients)))
            .limit(10)
            .collect(Collectors.toList());
    }
}
```

**下午（2.5h）**：
- [ ] 创建 `RecipeSearchTool`
- [ ] 导入食谱数据到 MySQL
- [ ] 测试食谱搜索功能

**晚上（1.5h）**：
- [ ] 提交代码：`feat: RecipeSearchTool + seed data`

**交付物**：输入食材能返回匹配的食谱

---

### Day 10：消耗工具 + 手动输入工具

**上午（2.5h）**：
- [ ] 创建 `ConsumeIngredientTool`（做饭时扣减库存）
- [ ] 创建 `AddItemsManualTool`（自然语言输入，如"买了3个西红柿"）

**下午（2.5h）**：
- [ ] 实现 `FridgeService.consumeIngredients()` 方法
- [ ] 实现库存状态管理（active/consumed/expired）

**晚上（1.5h）**：
- [ ] 端到端测试：手动输入 → 入库 → 查库存 → 做饭消耗
- [ ] 提交代码：`feat: ConsumeIngredientTool + AddItemsManualTool`

---

### Day 11-14：集成测试 + Week 2 验收

**Day 11-12（13h）**：
- [ ] 端到端测试完整流程：拍小票 → 识别 → 确认入库 → 查库存 → 推荐食谱
- [ ] 修复所有 Bug
- [ ] 补充边界情况处理（空图片、识别失败、库存为空等）

**Day 13-14（13h）**：
- [ ] 编写集成测试
- [ ] 更新 README.md
- [ ] Git 提交

**Week 2 验收标准**：
```bash
# 1. 上传小票，返回识别结果
curl -X POST http://localhost:8080/api/fridge/scan-receipt \
  -F "image=@receipt.jpg" -F "userId=1"

# 2. 确认入库（前端直接调用）
curl -X POST http://localhost:8080/api/fridge/confirm-purchase \
  -H "Content-Type: application/json" \
  -d '{"userId":1, "items":[{"name":"鸡蛋","quantity":1,"unit":"盒","category":"蛋奶"}]}'

# 3. 查询库存
curl http://localhost:8080/api/fridge/list?userId=1

# 4. 推荐食谱
curl -X POST http://localhost:8080/api/chat \
  -H "Content-Type: application/json" \
  -d '{"sessionId":"test","userId":1,"message":"冰箱里能做什么菜？"}'
```

---

## 六、Phase 3：营养闭环 + Memory（Week 3）

> **目标**：推荐考虑营养目标，记住用户偏好，支持长对话
> **修复嵌入**：P2 compactHistory 频率限制

---

### Day 15：营养数据工具

**上午（2.5h）**：
- [ ] 创建 `NutritionTool`（本地营养数据表，100+ 种常见食物）
- [ ] 创建营养成分 JSON 文件

**下午（2.5h）**：
- [ ] 实现 `calc_daily_intake()` 方法
- [ ] 创建 `MealRecordService`
- [ ] 创建 `MealLogTool`（记录三餐）

**晚上（1.5h）**：
- [ ] 测试营养计算功能
- [ ] 提交代码

---

### Day 16：Redis 缓存 + 每日统计

**上午（2.5h）**：
- [ ] 配置 `RedisConfig`
- [ ] 创建 `CacheService`（封装 Redis 操作）

```java
@Service
public class CacheService {

    @Autowired private RedisTemplate<String, Object> redisTemplate;

    public void addDailyCalories(Long userId, LocalDate date, double calories) {
        String key = "nutrition:daily:" + userId + ":" + date;
        redisTemplate.opsForHash().increment(key, "calories", (long) calories);
        redisTemplate.expire(key, Duration.ofDays(2));
    }

    public Double getDailyCalories(Long userId, LocalDate date) {
        String key = "nutrition:daily:" + userId + ":" + date;
        Object val = redisTemplate.opsForHash().get(key, "calories");
        return val != null ? Double.parseDouble(val.toString()) : 0.0;
    }
}
```

**下午（2.5h）**：
- [ ] 实现用户偏好缓存（`user:profile:{userId}`）
- [ ] 实现会话消息缓存
- [ ] 实现接口限流（`rate:limit:{userId}`）

**晚上（1.5h）**：
- [ ] 测试缓存功能
- [ ] 提交代码

---

### Day 17：Memory 系统

**上午（2.5h）**：
- [ ] 实现 `MemoryService.loadMemory()`（Redis → MySQL 二级缓存）
- [ ] 实现 `MemoryService.extractAndSave()`（LLM 提取偏好）

```java
@Service
public class MemoryService {

    public void extractAndSave(Long userId, List<Message> messages) {
        String dialogue = collectRecentDialogue(messages, 10);
        if (dialogue.length() < 50) return;

        UserMemory existing = loadMemory(userId);
        String prompt = String.format("""
            从以下对话中提取用户饮食偏好。返回 JSON：
            {"allergies":[], "taste_preferences":{}, "dietary_habits":""}
            如果没有新信息，返回 {}
            现有记忆：%s
            对话：%s
            """, JsonUtil.toJson(existing), dialogue);

        ClaudeResponse response = claudeClient.chat(
            "只返回JSON。", List.of(Message.user(prompt)), List.of());

        UserPreference newPref = JsonUtil.fromJson(response.getTextContent(), UserPreference.class);
        if (newPref != null && !newPref.isEmpty()) {
            mergeAndSave(userId, newPref);
        }
    }
}
```

**下午（2.5h）**：
- [ ] 实现记忆合并逻辑
- [ ] 集成 Memory 到 AgentService

**晚上（1.5h）**：
- [ ] 测试跨会话记忆
- [ ] 提交代码

---

### Day 18：Context Compact（含 P2 修复）

**上午（2.5h）**：
- [ ] 实现 `CompactService` 四层压缩

```java
@Service
public class CompactService {

    private static final int CONTEXT_LIMIT = 50000;
    private static final int MAX_MESSAGES = 50;
    private static final int KEEP_RECENT = 3;
    private static final int MAX_COMPACT_HISTORY_CALLS = 3; // P2 修复：频率限制

    private final Map<String, Integer> compactCallCount = new ConcurrentHashMap<>();

    public List<Message> compactIfNeeded(String sessionId, List<Message> messages) {
        messages = toolResultBudget(messages);
        messages = snipCompact(messages);
        messages = microCompact(messages);

        if (estimateSize(messages) > CONTEXT_LIMIT) {
            Integer count = compactCallCount.getOrDefault(sessionId, 0);
            if (count >= MAX_COMPACT_HISTORY_CALLS) {
                // P2 修复：超出限制，强制清除历史
                messages = forceCompact(messages);
            } else {
                messages = compactHistory(messages);
                compactCallCount.put(sessionId, count + 1);
            }
        }
        return messages;
    }
}
```

**下午（2.5h）**：
- [ ] 实现 `SystemPromptBuilder`（动态组装）
- [ ] 实现 `SkillService`（减脂/增肌知识模块）

**晚上（1.5h）**：
- [ ] 测试 50+ 轮长对话
- [ ] 提交代码

---

### Day 19-21：热量联动 + 集成测试

**Day 19（6.5h）**：
- [ ] 推荐食谱时联动今日剩余热量
- [ ] 端到端测试：记录早餐 → 记录午餐 → 推荐晚餐（考虑剩余热量）

**Day 20-21（13h）**：
- [ ] 完整流程测试
- [ ] Memory 跨会话测试
- [ ] 长对话测试
- [ ] 修复所有 Bug

**Week 3 验收标准**：
```bash
# 设置健康目标
curl -X POST http://localhost:8080/api/health/goal \
  -d '{"userId":1, "goal":"lose_fat", "dailyCalTarget":1800}'

# 记录早餐
curl -X POST http://localhost:8080/api/meal/log \
  -d '{"userId":1, "mealType":"breakfast", "dishName":"燕麦牛奶", "calories":350}'

# 推荐午餐（应考虑剩余热量 1450 kcal）
curl -X POST http://localhost:8080/api/chat \
  -d '{"sessionId":"test","userId":1,"message":"推荐午餐"}'
```

---

## 七、Phase 4：前端 + 部署（Week 4 — MVP 交付）

> **目标**：完成 Vue3 前端，Docker Compose 一键部署，MVP 交付

---

### Day 22：前端项目初始化 + 对话界面

**上午（2.5h）**：
- [ ] 初始化 Vue3 项目（TypeScript + Vue Router + Pinia）
- [ ] 安装依赖（Element Plus, axios, marked）
- [ ] 创建基础布局组件

**下午（2.5h）**：
- [ ] 创建 `ChatBox` 对话组件
- [ ] 实现消息发送和接收（SSE 流式输出）
- [ ] 调用 `/api/chat` 接口

**晚上（1.5h）**：
- [ ] 样式美化
- [ ] 提交代码

---

### Day 23：图片上传 + 小票识别界面

**上午（2.5h）**：
- [ ] 创建 `ImageUpload` 组件（拖拽上传 + 预览）
- [ ] 调用 `/api/fridge/scan-receipt` 接口

**下午（2.5h）**：
- [ ] 创建识别结果确认界面（可编辑表格）
- [ ] 实现"确认入库"按钮 → 调用 `/api/fridge/confirm-purchase`

**晚上（1.5h）**：
- [ ] 测试完整小票识别流程
- [ ] 提交代码

---

### Day 24：冰箱库存 + 食谱界面

**全天（6.5h）**：
- [ ] 创建 `FridgeView` 库存展示组件（分类筛选、临期高亮）
- [ ] 创建 `RecipeCard` 食谱卡片组件
- [ ] 调用相关 API

---

### Day 25：饮食记录 + 营养统计

**全天（6.5h）**：
- [ ] 创建 `MealCalendar` 饮食日历组件
- [ ] 创建 `NutritionPie` 营养饼图组件（echarts）
- [ ] 创建 `CalorieChart` 热量趋势图

---

### Day 26-28：Docker Compose 部署 + MVP 验收

**Day 26（6.5h）**：
- [ ] 编写后端 `Dockerfile`
- [ ] 编写 `docker-compose.yml`（MySQL + Redis + Backend + Frontend）

```yaml
version: '3.8'
services:
  mysql:
    image: mysql:8.0
    environment:
      MYSQL_ROOT_PASSWORD: ${MYSQL_PASSWORD:-root123}
      MYSQL_DATABASE: fridgeai
    volumes:
      - mysql_data:/var/lib/mysql
      - ./sql/init.sql:/docker-entrypoint-initdb.d/init.sql

  redis:
    image: redis:7-alpine

  backend:
    build: ./backend
    ports:
      - "8080:8080"
    depends_on:
      - mysql
      - redis
    environment:
      SPRING_DATASOURCE_URL: jdbc:mysql://mysql:3306/fridgeai
      SPRING_DATA_REDIS_HOST: redis
      CLAUDE_API_KEY: ${CLAUDE_API_KEY}

  frontend:
    build: ./frontend
    ports:
      - "80:80"
    depends_on:
      - backend

volumes:
  mysql_data:
```

**Day 27-28（13h）**：
- [ ] 测试一键部署
- [ ] 完整流程测试（前端操作全流程）
- [ ] 移动端适配
- [ ] 修复所有 Bug

**MVP 验收标准**：
- ✅ Docker Compose 一键启动
- ✅ 浏览器能完成：拍小票 → 入库 → 推荐 → 记录 → 查看统计
- ✅ Agent 能记住用户偏好（跨会话）
- ✅ 推荐考虑今日剩余热量
- ✅ UI 基本美观，无明显样式问题

---

## 八、Phase 5：增强功能（Week 5-6 — 完整版）

> 以下功能在 MVP 交付后，根据时间充裕度选择性实现。

### Week 5：Kafka 异步 + 体重追踪

**Day 29-30：Kafka 集成**
- [ ] Docker Compose 添加 Kafka + Zookeeper
- [ ] 配置 `KafkaConfig`（含 DLQ 配置 — 修复 P2）

```java
@Bean
public ConcurrentKafkaListenerContainerFactory<String, String> kafkaListenerContainerFactory() {
    var factory = new ConcurrentKafkaListenerContainerFactory<String, String>();
    factory.setCommonErrorHandler(new DefaultErrorHandler(
        new DeadLetterPublishingRecoverer(kafkaTemplate),
        new FixedBackOff(1000L, 3)
    ));
    return factory;
}
```

- [ ] 创建 `TaskProducer` + `MealAnalysisConsumer`
- [ ] 实现异步营养分析

**Day 31-32：SSE 推送 + 体重记录**
- [ ] 实现 `SseEmitterManager`
- [ ] 创建 `WeightLogTool` + `WeightRecordMapper`
- [ ] 实现体重趋势分析

**Day 33-34：定时任务 + 错误恢复**
- [ ] 实现 `ScheduledTasks`（临期提醒、每日复盘、每周报告）
- [ ] 实现 `@Retryable` 重试机制
- [ ] 实现模型降级策略（Claude Sonnet → Claude Haiku — 修复 P2）

**Day 35：集成测试**
- [ ] Kafka 异步处理测试
- [ ] SSE 推送测试
- [ ] 定时任务测试

---

### Week 6：高级前端 + 部署

**Day 36-37：体重追踪界面 + Dashboard**
- [ ] `WeightChart` 体重趋势图
- [ ] `Dashboard` 数据看板

**Day 38-39：向量检索（可选）**
- [ ] 接入 Spring AI SimpleVectorStore
- [ ] 实现 RAG 混合检索

**Day 40-42：云服务器部署 + CI/CD**
- [ ] 购买云服务器（2 核 4G）
- [ ] Docker Compose 部署到云服务器
- [ ] 前端部署到 Vercel / Nginx
- [ ] 配置 GitHub Actions CI/CD

---

## 九、Phase 6：打磨与面试准备（Week 7-8）

### Day 43-44：性能优化 + 安全加固
- [ ] 接口限流优化（Redis + Lua 脚本）
- [ ] SQL 查询优化（添加索引）
- [ ] 安全加固（CORS、XSS 防护）

### Day 45-46：GitHub 项目页 + README
- [ ] 完善 README.md（架构图、功能截图、快速启动）
- [ ] 添加 LICENSE
- [ ] 整理代码注释

### Day 47-48：Demo 视频 + 技术博客
- [ ] 录制 3-5 分钟 Demo 视频
- [ ] 撰写技术博客（掘金/知乎）

### Day 49-56：简历优化 + 面试模拟
- [ ] 整理简历项目描述（参考规划书 9.3）
- [ ] 准备面试话术（参考规划书 9.1 + 9.2）
- [ ] 模拟面试（每天 2 次）
- [ ] 记录不熟悉的问题，针对性复习

---

## 十、风险预案与降级策略

### 10.1 进度风险

| 情况 | 降级方案 |
|------|---------|
| Week 1 未完成 | 砍掉 Hook 系统，简化 AgentService |
| Week 2 未完成 | 小票识别改为手动输入，食谱搜索只用 MySQL LIKE |
| Week 3 未完成 | 砍掉 Context Compact，限制对话轮数为 20；砍掉 Skill Loading |
| Week 4 未完成 | 前端用 Streamlit 替代 Vue3（开发更快）；或只保留后端 API，Postman 演示 |
| 完整版来不及 | 只保留 MVP，Kafka/体重/定时任务作为"已规划未实现"在面试中提及 |

### 10.2 技术风险

| 风险 | 预案 |
|------|------|
| Claude API 限流 | `@Retryable` 指数退避 + 降级到 Claude Haiku |
| 小票识别准确率低 | 优化 Prompt + 允许用户手动修改 |
| Redis 内存不足 | 设置合理 TTL + 定期清理 |
| API Key 费用超预算 | 设置用量限制 + 使用 Haiku 替代 Sonnet |

### 10.3 面试风险

| 风险 | 预案 |
|------|------|
| 面试官追问 Milvus | "当前数据量小用 MySQL，架构预留向量接口" |
| 面试官追问生产级 | "参考了生产级设计模式，Demo 级别实现" |
| 面试官追问 Token 优化数据 | "实现四层压缩，支持 50+ 轮长对话"（不写具体百分比） |

---

## 十一、验收清单

### 11.1 MVP 验收（Week 4 结束）

- [ ] Agent Loop 核心循环正常工作
- [ ] ToolChain 工具注册和分发正常
- [ ] 小票识别 → 前端确认 → 入库流程完整
- [ ] 冰箱库存正确展示和管理
- [ ] 食谱推荐能匹配库存食材
- [ ] 营养信息正确计算
- [ ] 用户偏好能跨会话记忆
- [ ] 推荐考虑今日剩余热量
- [ ] Docker Compose 一键部署成功
- [ ] 浏览器能完成完整流程

### 11.2 完整版验收（Week 8 结束）

- [ ] Kafka 异步处理正常
- [ ] SSE 推送正常
- [ ] 体重记录和趋势分析正常
- [ ] 定时任务正常触发
- [ ] 错误重试和降级正常
- [ ] 线上 Demo 可访问
- [ ] README 完整
- [ ] Demo 视频已上传
- [ ] 技术博客已发布
- [ ] 简历已更新

---

## 十二、每日开发检查模板

```markdown
## Day X 开发记录（YYYY-MM-DD）

### 今日计划
- [ ] 任务1
- [ ] 任务2
- [ ] 任务3

### 实际完成
- [x] 任务1
- [ ] 任务2（延迟原因：xxx）

### 遇到的问题
- 问题1：xxx → 解决方案：xxx

### 明日调整
- 任务2 移到明天
- 任务3 拆分为两天

### 代码提交
- commit: `feat: xxx`
- 分支: `feature/xxx`

### 耗时统计
- 编码：xh
- 调试：xh
- 文档：xh
```

---

> **核心原则**：先跑通核心闭环，再逐步叠加复杂度。面试官看重的是你能清晰讲解设计思路和 trade-off，而不是功能数量。宁可功能少但讲得深，也不要功能多但哪个都说不清。
>
> **最后提醒**：每天结束时对照检查表，如果连续 2 天任务完成率低于 60%，说明计划仍然过于激进，需要进一步砍减范围。
