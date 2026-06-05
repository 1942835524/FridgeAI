# FridgeAI 智能冰箱管家 · 项目执行计划书

> 本文档是项目规划书的详细执行版本，包含每日任务分解、技术实现细节、验收标准和风险预案。
> 总工期：6 周（可压缩至 4 周高强度开发）

---

## 目录

1. [执行概览](#一执行概览)
2. [前置准备（Day 0）](#二前置准备day-0)
3. [第一阶段：Agent 核心 + 食材入库（Week 1）](#三第一阶段agent-核心--食材入库week-1)
4. [第二阶段：营养闭环 + Memory（Week 2）](#四第二阶段营养闭环--memoryweek-2)
5. [第三阶段：异步架构 + 体重追踪（Week 3）](#五第三阶段异步架构--体重追踪week-3)
6. [第四阶段：前端开发（Week 4）](#六第四阶段前端开发week-4)
7. [第五阶段：打磨与部署（Week 5）](#七第五阶段打磨与部署week-5)
8. [第六阶段：简历包装 + 面试准备（Week 6）](#八第六阶段简历包装--面试准备week-6)
9. [风险预案](#九风险预案)
10. [验收清单](#十验收清单)

---

## 一、执行概览

### 1.1 整体时间线

```
Week 1  ████████████████████  Agent 核心 + 食材入库
Week 2  ████████████████████  营养闭环 + Memory
Week 3  ████████████████████  异步架构 + 体重追踪
Week 4  ████████████████████  前端开发
Week 5  ████████████████████  打磨与部署
Week 6  ████████████████████  简历包装 + 面试准备
```

### 1.2 里程碑节点

| 里程碑 | 时间 | 验收标准 |
|--------|------|---------|
| M1：Agent 能跑 | Week 1 结束 | curl 调用能完成小票识别→入库→食谱推荐 |
| M2：营养闭环 | Week 2 结束 | 推荐食谱时考虑今日剩余热量，记住用户偏好 |
| M3：异步上线 | Week 3 结束 | Kafka 异步处理，体重趋势分析，定时提醒 |
| M4：前端可用 | Week 4 结束 | 浏览器能完成完整流程，UI 基本美观 |
| M5：线上部署 | Week 5 结束 | 任何人通过 URL 可访问 Demo |
| M6：秋招就绪 | Week 6 结束 | 简历、博客、Demo 视频全部就绪 |

### 1.3 每日时间分配建议

| 时段 | 时长 | 内容 |
|------|------|------|
| 上午 | 3h | 核心开发（写代码） |
| 下午 | 3h | 核心开发（写代码） |
| 晚上 | 2h | 测试 + 文档 + 学习 |

---

## 二、前置准备（Day 0）

> 在正式开发前，花 1 天完成环境搭建和基础准备。

### 2.1 开发环境

```bash
# Java 环境
- JDK 17+（推荐 Amazon Corretto 17）
- Maven 3.8+
- IntelliJ IDEA（社区版即可）

# 数据库
- MySQL 8.0（本地安装或 Docker）
- Redis 7.x（本地安装或 Docker）
- Docker Desktop（用于运行 Kafka、Milvus）

# 前端环境
- Node.js 18+
- pnpm（推荐）或 npm

# API Key
- Claude API Key（从 console.anthropic.com 获取）
- Edamam Nutrition API Key（免费注册）
```

### 2.2 项目初始化

```bash
# 1. 创建项目目录
mkdir fridgeai && cd fridgeai

# 2. 初始化 Spring Boot 项目（使用 Spring Initializr）
# 选择：Spring Web, Spring Security, MyBatis-Plus, Redis, Kafka

# 3. 初始化前端项目
npx create-next-app@latest frontend --typescript --tailwind

# 4. 创建 GitHub 仓库
git init
git remote add origin https://github.com/yourusername/fridgeai.git
```

### 2.3 Docker Compose（开发环境）

```yaml
# docker-compose.dev.yml
version: '3.8'
services:
  mysql:
    image: mysql:8.0
    environment:
      MYSQL_ROOT_PASSWORD: root123
      MYSQL_DATABASE: fridgeai
    ports:
      - "3306:3306"
    volumes:
      - mysql_data:/var/lib/mysql

  redis:
    image: redis:7-alpine
    ports:
      - "6379:6379"

  zookeeper:
    image: confluentinc/cp-zookeeper:7.5.0
    environment:
      ZOOKEEPER_CLIENT_PORT: 2181

  kafka:
    image: confluentinc/cp-kafka:7.5.0
    depends_on:
      - zookeeper
    ports:
      - "9092:9092"
    environment:
      KAFKA_BROKER_ID: 1
      KAFKA_ZOOKEEPER_CONNECT: zookeeper:2181
      KAFKA_ADVERTISED_LISTENERS: PLAINTEXT://localhost:9092
      KAFKA_OFFSETS_TOPIC_REPLICATION_FACTOR: 1

  milvus:
    image: milvusdb/milvus:v2.3.0
    ports:
      - "19530:19530"
    environment:
      ETCD_USE_EMBED: "true"
      COMMON_STORAGETYPE: local

volumes:
  mysql_data:
```

### 2.4 交付物

- [ ] 所有开发环境安装完成
- [ ] Docker Compose 能一键启动所有中间件
- [ ] Spring Boot 项目骨架能启动（空项目跑通）
- [ ] Next.js 项目能启动（默认页面显示）
- [ ] GitHub 仓库创建完成

---

## 三、第一阶段：Agent 核心 + 食材入库（Week 1）

> 目标：跑通「拍小票 → 识别入库 → 推荐食谱」的最小闭环

### Day 1：Spring Boot 项目骨架 + 数据库建表

**上午（3h）**：
- [ ] 配置 `pom.xml` 依赖（Spring Boot 3.x, MyBatis-Plus, Redis, Kafka）
- [ ] 配置 `application.yml`（数据源、Redis、Kafka 连接信息）
- [ ] 创建项目目录结构（参考规划书附录）

**下午（3h）**：
- [ ] 编写 MySQL 建表 SQL（user, user_health_profile, grocery_purchase, fridge_item, fridge_consumption, recipe, meal_record, weight_record）
- [ ] 执行建表脚本，验证表结构
- [ ] 创建 MyBatis-Plus 实体类（User, FridgeItem, Recipe 等）
- [ ] 创建 Mapper 接口

**晚上（2h）**：
- [ ] 编写简单的 CRUD 测试（验证数据库连接）
- [ ] 提交代码到 GitHub

**交付物**：Spring Boot 项目能启动，数据库表创建完成

```java
// 示例：application.yml 核心配置
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/fridgeai?useSSL=false&serverTimezone=Asia/Shanghai
    username: root
    password: root123
    driver-class-name: com.mysql.cj.jdbc.Driver
  redis:
    host: localhost
    port: 6379
  kafka:
    bootstrap-servers: localhost:9092

mybatis-plus:
  mapper-locations: classpath:mapper/*.xml
  configuration:
    map-underscore-to-camel-case: true
```

---

### Day 2：Claude API 集成 + Agent Loop

**上午（3h）**：
- [ ] 创建 `ClaudeClient` 类，封装 Claude API 调用
- [ ] 实现基础的 `chat()` 方法（非流式）
- [ ] 测试 Claude API 连通性

**下午（3h）**：
- [ ] 创建 `AgentService` 类，实现核心 Agent Loop
- [ ] 创建 `Message`、`ClaudeResponse`、`ToolResult` 模型类
- [ ] 实现基础的消息管理（内存中存储 messages 列表）

**晚上（2h）**：
- [ ] 编写单元测试：验证 Agent Loop 能正常调用 Claude 并返回结果
- [ ] 处理异常情况（API 超时、限流等）

**交付物**：Agent 能进行简单的对话（无工具调用）

```java
// 核心代码参考
@Service
public class ClaudeClient {

    @Value("${claude.api.key}")
    private String apiKey;

    @Value("${claude.api.url:https://api.anthropic.com}")
    private String apiUrl;

    private final OkHttpClient httpClient = new OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(120, TimeUnit.SECONDS)
        .build();

    public ClaudeResponse chat(String system, List<Message> messages,
                                List<ToolDefinition> tools) {
        // 构建请求体
        Map<String, Object> body = new HashMap<>();
        body.put("model", "claude-sonnet-4-6");
        body.put("max_tokens", 8000);
        body.put("system", system);
        body.put("messages", messages.stream()
            .map(Message::toApiFormat)
            .collect(Collectors.toList()));
        if (tools != null && !tools.isEmpty()) {
            body.put("tools", tools.stream()
                .map(ToolDefinition::toApiFormat)
                .collect(Collectors.toList()));
        }

        // 发送请求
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
            return ClaudeResponse.fromJson(response.body().string());
        } catch (IOException e) {
            throw new RuntimeException("Claude API call failed", e);
        }
    }
}
```

---

### Day 3：ToolChain 工具注册中心

**上午（3h）**：
- [ ] 创建 `ToolHandler` 接口
- [ ] 创建 `ToolDefinition` 类（JSON Schema 定义）
- [ ] 创建 `ToolChain` 类，实现工具注册和分发

**下午（3h）**：
- [ ] 实现第一个工具：`ListFridgeTool`（查看冰箱库存）
- [ ] 编写工具的 JSON Schema 定义
- [ ] 测试工具注册和调用

**晚上（2h）**：
- [ ] 集成 ToolChain 到 AgentService
- [ ] 测试 Agent 能调用工具并返回结果

**交付物**：Agent 能调用 ListFridgeTool 查询库存

```java
// 工具接口
public interface ToolHandler {
    String getName();
    String getDescription();
    ToolDefinition getDefinition();
    ToolResult execute(Map<String, Object> input);
}

// 工具注册中心
@Component
public class ToolChain {
    private final Map<String, ToolHandler> handlers = new ConcurrentHashMap<>();

    @Autowired
    private List<ToolHandler> toolHandlers;

    @PostConstruct
    public void init() {
        for (ToolHandler handler : toolHandlers) {
            handlers.put(handler.getName(), handler);
        }
    }

    public ToolResult execute(String toolName, Map<String, Object> input) {
        ToolHandler handler = handlers.get(toolName);
        if (handler == null) {
            return ToolResult.error("Unknown tool: " + toolName);
        }
        return handler.execute(input);
    }

    public List<ToolDefinition> getToolDefinitions() {
        return handlers.values().stream()
            .map(ToolHandler::getDefinition)
            .collect(Collectors.toList());
    }
}
```

---

### Day 4：小票识别工具（核心亮点）

**上午（3h）**：
- [ ] 创建 `ReceiptScanTool` 类
- [ ] 实现 Claude 多模态调用（图片 + 文本）
- [ ] 编写小票识别的 Prompt

**下午（3h）**：
- [ ] 实现识别结果解析（JSON 数组）
- [ ] 实现两步流程：先识别返回待确认 → 用户确认后入库
- [ ] 编写 `FridgeService.batchAddItems()` 方法

**晚上（2h）**：
- [ ] 测试小票识别功能（用真实小票照片）
- [ ] 优化 Prompt 提升识别准确率

**交付物**：拍小票能识别商品并入库

```java
// 小票识别核心逻辑
@Component
public class ReceiptScanTool implements ToolHandler {

    @Override
    public ToolResult execute(Map<String, Object> input) {
        String imageBase64 = (String) input.get("image_base64");
        Boolean confirm = (Boolean) input.getOrDefault("confirm", false);

        // 用 Claude 多模态识别小票
        String prompt = """
            请识别这张购物小票中的商品信息。
            以 JSON 数组格式返回，每个商品包含：
            - name: 商品名称
            - quantity: 数量
            - unit: 单位（个/斤/克/盒/袋）
            - category: 分类（蔬菜/水果/肉类/蛋奶/粮油/调味品/其他）

            只返回 JSON 数组，不要其他内容。
            """;

        List<Message> messages = List.of(
            Message.user(List.of(
                ImageBlock.base64(imageBase64, "image/jpeg"),
                TextBlock.of(prompt)
            ))
        );

        ClaudeResponse response = claudeClient.chat(
            "你是购物小票识别专家。只返回JSON数组。",
            messages, List.of()
        );

        List<ReceiptItem> items = JsonUtil.parseList(
            response.getTextContent(), ReceiptItem.class);

        if (confirm) {
            // 用户确认后入库
            Long purchaseId = fridgeService.batchAddItems(userId, items, "receipt");
            return ToolResult.success("已入库 " + items.size() + " 件商品");
        } else {
            // 返回识别结果待确认
            return ToolResult.success(JsonUtil.toJson(Map.of(
                "status", "pending_confirm",
                "items", items
            )));
        }
    }
}
```

---

### Day 5：食谱搜索工具 + 数据准备

**上午（3h）**：
- [ ] 创建 `RecipeSearchTool` 类
- [ ] 实现 MySQL 关键词搜索（食材匹配）
- [ ] 编写食谱数据 JSON（首批 50 道家常菜）

**下午（3h）**：
- [ ] 准备食谱种子数据（SQL INSERT 语句）
- [ ] 导入食谱数据到 MySQL
- [ ] 实现基础的推荐算法（食材匹配度 + 热量匹配）

**晚上（2h）**：
- [ ] 测试食谱搜索功能
- [ ] 优化推荐结果排序

**交付物**：输入食材列表能返回匹配的食谱

```sql
-- 食谱种子数据示例
INSERT INTO recipe (name, calories, protein, carbs, fat, cook_time_min, difficulty, ingredients) VALUES
('西红柿炒鸡蛋', 250, 18.5, 12.0, 15.0, 15, 1, '["鸡蛋","西红柿","食用油","盐","糖"]'),
('番茄蛋花汤', 120, 8.0, 8.0, 6.0, 10, 1, '["鸡蛋","西红柿","香油","盐","葱花"]'),
('蒜蓉西兰花', 80, 5.0, 6.0, 4.0, 10, 1, '["西兰花","大蒜","食用油","盐"]'),
('红烧鸡腿', 350, 28.0, 10.0, 22.0, 30, 2, '["鸡腿","生抽","老抽","料酒","姜","蒜","冰糖"]'),
('清炒时蔬', 60, 3.0, 5.0, 3.0, 8, 1, '["时蔬","大蒜","食用油","盐"]'),
-- ... 继续添加更多食谱
```

---

### Day 6：Hook 系统 + REST API

**上午（3h）**：
- [ ] 创建 `ToolExecutionAspect`（Spring AOP）
- [ ] 实现 PreToolUse Hook（日志记录）
- [ ] 实现 PostToolUse Hook（耗时统计、结果截断）

**下午（3h）**：
- [ ] 创建 `AgentController`（REST API）
- [ ] 实现 `/api/chat` 接口（接收用户消息，返回 Agent 回复）
- [ ] 实现 `/api/fridge/scan-receipt` 接口（上传小票图片）

**晚上（2h）**：
- [ ] 用 Postman 测试所有 API
- [ ] 修复发现的 Bug

**交付物**：完整的 REST API 可通过 Postman 调用

```java
@RestController
@RequestMapping("/api")
public class AgentController {

    @Autowired
    private AgentService agentService;

    @PostMapping("/chat")
    public Flux<String> chat(@RequestBody ChatRequest request) {
        return agentService.agentLoop(
            request.getSessionId(),
            request.getUserId(),
            request.getMessage()
        );
    }

    @PostMapping("/fridge/scan-receipt")
    public ResponseEntity<?> scanReceipt(
            @RequestParam("image") MultipartFile file,
            @RequestParam("userId") Long userId) {
        String base64 = Base64.getEncoder().encodeToString(file.getBytes());
        // 调用 ReceiptScanTool
        ToolResult result = toolChain.execute("scan_receipt",
            Map.of("image_base64", base64));
        return ResponseEntity.ok(result.getContent());
    }
}
```

---

### Day 7：集成测试 + Bug 修复

**全天（8h）**：
- [ ] 端到端测试：拍小票 → 识别 → 确认 → 入库 → 推荐食谱
- [ ] 修复发现的所有 Bug
- [ ] 优化错误处理和边界情况
- [ ] 编写 README.md（项目说明、启动方式、API 文档）

**交付物**：Week 1 里程碑验收

**验收标准**：
```bash
# 1. 上传小票图片，返回识别结果
curl -X POST http://localhost:8080/api/fridge/scan-receipt \
  -F "image=@receipt.jpg" \
  -F "userId=1"

# 2. 确认识别结果，入库
curl -X POST http://localhost:8080/api/fridge/confirm-purchase \
  -H "Content-Type: application/json" \
  -d '{"userId":1, "items": [...]}'

# 3. 查询库存
curl http://localhost:8080/api/fridge/list?userId=1

# 4. 推荐食谱
curl -X POST http://localhost:8080/api/chat \
  -H "Content-Type: application/json" \
  -d '{"sessionId":"test","userId":1,"message":"冰箱里能做什么菜？"}'
```

---

## 四、第二阶段：营养闭环 + Memory（Week 2）

> 目标：让 Agent 记住用户，推荐考虑营养目标，支持长对话

### Day 8：营养数据工具

**上午（3h）**：
- [ ] 创建 `NutritionTool` 类
- [ ] 集成 Edamam Nutrition API（或使用本地营养数据表）
- [ ] 实现 `get_nutrition_info()` 方法

**下午（3h）**：
- [ ] 创建本地营养成分表（100+ 种常见食物）
- [ ] 实现 `calc_daily_intake()` 方法（统计当日摄入）
- [ ] 创建 `MealRecordService`（饮食记录服务）

**晚上（2h）**：
- [ ] 测试营养计算功能
- [ ] 验证热量计算准确性

**交付物**：能查询食物营养成分，能统计每日摄入

---

### Day 9：Redis 缓存 + 每日统计

**上午（3h）**：
- [ ] 配置 Redis 连接（`RedisConfig`）
- [ ] 创建 `CacheService` 封装 Redis 操作
- [ ] 实现今日营养统计 Hash（`nutrition:daily:{userId}:{date}`）

**下午（3h）**：
- [ ] 实现用户偏好缓存（`user:profile:{userId}`）
- [ ] 实现会话消息缓存（`session:{sessionId}`）
- [ ] 实现接口限流（`rate:limit:{userId}`）

**晚上（2h）**：
- [ ] 测试缓存命中率
- [ ] 验证缓存过期策略

**交付物**：Redis 缓存层完成，热点数据查询毫秒级

```java
@Service
public class CacheService {

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    // 今日营养统计
    public void addDailyCalories(String userId, LocalDate date, double calories) {
        String key = "nutrition:daily:" + userId + ":" + date;
        redisTemplate.opsForHash().increment(key, "calories", (long) calories);
        redisTemplate.expire(key, Duration.ofDays(2));
    }

    public Double getDailyCalories(String userId, LocalDate date) {
        String key = "nutrition:daily:" + userId + ":" + date;
        Object val = redisTemplate.opsForHash().get(key, "calories");
        return val != null ? Double.parseDouble(val.toString()) : 0.0;
    }

    // 用户偏好缓存
    public void cacheProfile(Long userId, UserProfile profile) {
        String key = "user:profile:" + userId;
        redisTemplate.opsForValue().set(key, profile, Duration.ofHours(1));
    }

    public UserProfile getCachedProfile(Long userId) {
        String key = "user:profile:" + userId;
        return (UserProfile) redisTemplate.opsForValue().get(key);
    }
}
```

---

### Day 10：Memory 系统

**上午（3h）**：
- [ ] 创建 `MemoryService` 类
- [ ] 实现 `loadMemory()` 方法（从 Redis/MySQL 加载用户画像）
- [ ] 实现 `extractAndSave()` 方法（LLM 提取偏好并保存）

**下午（3h）**：
- [ ] 编写偏好提取的 Prompt
- [ ] 实现记忆合并逻辑（新偏好覆盖旧偏好，保留未提及的旧信息）
- [ ] 集成 Memory 到 AgentService

**晚上（2h）**：
- [ ] 测试跨会话记忆（第二次对话能记住第一次的偏好）
- [ ] 优化提取 Prompt 的准确性

**交付物**：Agent 能记住用户偏好，跨会话有效

---

### Day 11：Context Compact 上下文压缩

**上午（3h）**：
- [ ] 创建 `CompactService` 类
- [ ] 实现第一层：`toolResultBudget()`（压缩过大的工具结果）
- [ ] 实现第二层：`snipCompact()`（截断过多的消息）

**下午（3h）**：
- [ ] 实现第三层：`microCompact()`（替换旧工具结果为占位符）
- [ ] 实现第四层：`compactHistory()`（LLM 总结历史）
- [ ] 集成 Compact 到 AgentService

**晚上（2h）**：
- [ ] 测试 50+ 轮长对话
- [ ] 验证关键信息不丢失

**交付物**：支持长对话，Token 消耗可控

---

### Day 12：Dynamic System Prompt + Skill Loading

**上午（3h）**：
- [ ] 创建 `SystemPromptBuilder` 类
- [ ] 实现动态组装：基础角色 + 用户记忆 + 今日饮食 + 技能知识
- [ ] 测试个性化 Prompt 效果

**下午（3h）**：
- [ ] 创建 `SkillService` 类
- [ ] 实现减脂技能（`WeightLossSkill`）
- [ ] 实现增肌技能（`MuscleGainSkill`）
- [ ] 实现按需加载逻辑

**晚上（2h）**：
- [ ] 测试不同目标用户的推荐差异
- [ ] 优化 Prompt 内容

**交付物**：千人千面的个性化推荐

---

### Day 13：热量联动 + 饮食记录

**上午（3h）**：
- [ ] 创建 `MealLogTool` 类
- [ ] 实现饮食记录功能（记录三餐）
- [ ] 实现做饭时自动扣减库存（`ConsumeIngredientTool`）

**下午（3h）**：
- [ ] 实现今日剩余热量计算
- [ ] 推荐食谱时联动剩余热量（核心亮点功能）
- [ ] 测试热量联动效果

**晚上（2h）**：
- [ ] 端到端测试：记录早餐 → 记录午餐 → 推荐晚餐（考虑剩余热量）
- [ ] 修复发现的 Bug

**交付物**：营养闭环完成

---

### Day 14：集成测试 + Week 2 验收

**全天（8h）**：
- [ ] 端到端测试完整流程
- [ ] 测试 Memory 跨会话有效性
- [ ] 测试长对话（50+ 轮）
- [ ] 测试热量联动
- [ ] 修复所有 Bug
- [ ] 更新 README.md

**验收标准**：
```bash
# 1. 设置健康目标
curl -X POST http://localhost:8080/api/health/goal \
  -d '{"userId":1, "goal":"lose_fat", "dailyCalTarget":1800}'

# 2. 记录早餐
curl -X POST http://localhost:8080/api/meal/log \
  -d '{"userId":1, "mealType":"breakfast", "dishName":"燕麦牛奶", "calories":350}'

# 3. 推荐午餐（应考虑剩余热量 1450 kcal）
curl -X POST http://localhost:8080/api/chat \
  -d '{"sessionId":"test","userId":1,"message":"推荐午餐"}'

# 4. 验证 Memory（新会话能记住偏好）
curl -X POST http://localhost:8080/api/chat \
  -d '{"sessionId":"test2","userId":1,"message":"我不吃辣"}'
# 再开新会话测试
curl -X POST http://localhost:8080/api/chat \
  -d '{"sessionId":"test3","userId":1,"message":"推荐晚餐"}'
# 应该不会推荐辣的菜
```

---

## 五、第三阶段：异步架构 + 体重追踪（Week 3）

> 目标：体重管理模块上线，引入 Kafka 异步架构

### Day 15：Kafka 集成

**上午（3h）**：
- [ ] 配置 Kafka 连接（`KafkaConfig`）
- [ ] 创建 Kafka Topic（`meal-logged`, `weight-logged`, `weekly-report`）
- [ ] 创建 `TaskProducer` 类（消息生产者）

**下午（3h）**：
- [ ] 创建 `MealAnalysisConsumer` 类（消息消费者）
- [ ] 实现餐食记录后异步触发营养分析
- [ ] 实现分析结果通过 SSE 推送到前端

**晚上（2h）**：
- [ ] 测试异步处理流程
- [ ] 验证消息消费的幂等性

**交付物**：Kafka 异步处理链路完成

```java
// 消息生产者
@Service
public class TaskProducer {

    @Autowired
    private KafkaTemplate<String, String> kafkaTemplate;

    public void sendMealAnalysis(MealRecordEvent event) {
        kafkaTemplate.send("meal-logged", event.getUserId().toString(),
            JsonUtil.toJson(event));
    }
}

// 消息消费者
@Component
public class MealAnalysisConsumer {

    @KafkaListener(topics = "meal-logged", groupId = "fridgeai")
    public void onMealLogged(ConsumerRecord<String, String> record) {
        MealRecordEvent event = JsonUtil.fromJson(record.value(),
            MealRecordEvent.class);

        // 计算营养成分
        NutritionSummary nutrition = nutritionService.calculate(event.getItems());

        // 更新 Redis 每日统计
        cacheService.addDailyCalories(event.getUserId(), event.getDate(),
            nutrition.getCalories());

        // 检查是否超标
        if (isOverTarget(event.getUserId())) {
            sseManager.send(event.getUserId(), "nutrition-alert",
                "今日热量已超标！");
        }
    }
}
```

---

### Day 16：SSE 推送 + 体重记录

**上午（3h）**：
- [ ] 实现 `SseEmitterManager`（SSE 连接管理）
- [ ] 实现前端 SSE 连接和消息接收
- [ ] 测试实时推送效果

**下午（3h）**：
- [ ] 创建 `WeightLogTool` 类
- [ ] 实现体重记录功能
- [ ] 创建 `WeightRecordMapper`

**晚上（2h）**：
- [ ] 测试体重记录 API
- [ ] 验证数据正确入库

**交付物**：SSE 推送 + 体重记录完成

---

### Day 17：体重趋势分析

**上午（3h）**：
- [ ] 实现体重趋势查询（最近 7 天/30 天）
- [ ] 实现趋势分析（上升/下降/平稳）
- [ ] 实现周期复盘建议生成

**下午（3h）**：
- [ ] 创建 `AnalysisTool` 类
- [ ] 实现 `get_weight_trend()` 方法
- [ ] 实现饮食趋势分析

**晚上（2h）**：
- [ ] 测试趋势分析功能
- [ ] 验证分析结果准确性

**交付物**：体重趋势分析完成

---

### Day 18：Cron 定时任务

**上午（3h）**：
- [ ] 创建 `ScheduledTasks` 类
- [ ] 实现每日临期食材提醒（每天早 8 点）
- [ ] 实现每日饮食复盘（每天晚 9 点）

**下午（3h）**：
- [ ] 实现每周报告生成（每周日晚 8 点）
- [ ] 实现报告内容生成（LLM 生成周报）
- [ ] 测试定时任务触发

**晚上（2h）**：
- [ ] 验证定时任务正常运行
- [ ] 优化报告内容质量

**交付物**：定时任务完成

---

### Day 19：Error Recovery 错误恢复

**上午（3h）**：
- [ ] 实现 `@Retryable` 重试机制（指数退避）
- [ ] 实现限流错误处理（429 状态码）
- [ ] 实现上下文过长错误处理（reactive compaction）

**下午（3h）**：
- [ ] 实现模型降级策略（主模型失败切换备用模型）
- [ ] 实现全局异常处理（`@ControllerAdvice`）
- [ ] 测试各种异常场景

**晚上（2h）**：
- [ ] 验证重试机制生效
- [ ] 验证降级策略生效

**交付物**：错误恢复机制完成

---

### Day 20-21：集成测试 + Week 3 验收

**全天（8h） x 2天**：
- [ ] 完整流程测试（入库 → 推荐 → 记录 → 分析 → 提醒）
- [ ] Kafka 异步处理测试
- [ ] SSE 推送测试
- [ ] 定时任务测试
- [ ] 错误恢复测试
- [ ] 性能测试（并发请求）
- [ ] 修复所有 Bug

**验收标准**：
```bash
# 1. 记录餐食后异步分析
curl -X POST http://localhost:8080/api/meal/log \
  -d '{"userId":1, "mealType":"lunch", "dishName":"红烧鸡腿", "calories":350}'
# 应该立即返回，分析结果通过 SSE 推送

# 2. 记录体重
curl -X POST http://localhost:8080/api/weight/log \
  -d '{"userId":1, "weight":75.5}'

# 3. 查询体重趋势
curl http://localhost:8080/api/weight/trend?userId=1&days=7

# 4. 验证定时任务（查看日志）
# 应该在每天 8:00/21:00/周日 20:00 看到任务执行日志
```

---

## 六、第四阶段：前端开发（Week 4）

> 目标：完成 Next.js 前端，实现完整的用户界面

### Day 22：前端项目初始化 + 对话界面

**上午（3h）**：
- [ ] 初始化 Next.js 项目（TypeScript + Tailwind CSS）
- [ ] 安装依赖（shadcn/ui, recharts, react-markdown）
- [ ] 创建基础布局组件

**下午（3h）**：
- [ ] 创建 `ChatBox` 对话组件
- [ ] 实现消息发送和接收
- [ ] 实现流式输出（SSE）

**晚上（2h）**：
- [ ] 样式美化
- [ ] 测试对话功能

**交付物**：基础对话界面

---

### Day 23：图片上传 + 小票识别界面

**上午（3h）**：
- [ ] 创建 `ImageUpload` 图片上传组件
- [ ] 实现拖拽上传和预览
- [ ] 调用后端小票识别 API

**下午（3h）**：
- [ ] 创建识别结果确认界面
- [ ] 实现商品列表展示和编辑
- [ ] 实现确认入库操作

**晚上（2h）**：
- [ ] 测试完整的小票识别流程
- [ ] 优化用户体验

**交付物**：小票识别界面完成

---

### Day 24：冰箱库存界面

**上午（3h）**：
- [ ] 创建 `FridgeView` 库存展示组件
- [ ] 实现分类筛选（蔬菜/水果/肉类等）
- [ ] 实现临期食材高亮提醒

**下午（3h）**：
- [ ] 创建 `RecipeCard` 食谱卡片组件
- [ ] 实现食谱推荐结果展示
- [ ] 实现食谱详情展开

**晚上（2h）**：
- [ ] 测试库存和食谱界面
- [ ] 样式优化

**交付物**：冰箱库存和食谱界面完成

---

### Day 25：饮食日历 + 营养统计

**上午（3h）**：
- [ ] 创建 `MealCalendar` 饮食日历组件
- [ ] 实现按日期查看饮食记录
- [ ] 实现每日营养统计展示

**下午（3h）**：
- [ ] 创建 `NutritionPie` 营养饼图组件
- [ ] 创建 `CalorieChart` 热量趋势图组件
- [ ] 实现数据可视化

**晚上（2h）**：
- [ ] 测试图表展示效果
- [ ] 优化图表样式

**交付物**：饮食日历和营养统计界面完成

---

### Day 26：体重追踪界面

**上午（3h）**：
- [ ] 创建 `WeightChart` 体重趋势图组件
- [ ] 实现体重记录输入界面
- [ ] 实现趋势分析展示

**下午（3h）**：
- [ ] 创建 `Dashboard` 数据看板页面
- [ ] 汇总展示：今日热量、本周体重、库存概况
- [ ] 实现响应式布局

**晚上（2h）**：
- [ ] 测试数据看板
- [ ] 样式优化

**交付物**：体重追踪和数据看板界面完成

---

### Day 27-28：前端集成测试 + Week 4 验收

**全天（8h） x 2天**：
- [ ] 完整流程测试（前端操作全流程）
- [ ] 响应式适配（手机/平板/桌面）
- [ ] 浏览器兼容性测试
- [ ] 性能优化（懒加载、图片优化）
- [ ] 修复所有 Bug
- [ ] 部署前端到 Vercel（测试环境）

**验收标准**：
- 浏览器能完成完整流程：拍小票 → 入库 → 推荐 → 记录 → 查看统计
- UI 基本美观，无明显样式问题
- 移动端能正常使用

---

## 七、第五阶段：打磨与部署（Week 5）

> 目标：提升质量，部署到生产环境

### Day 29：单元测试 + 集成测试

**全天（8h）**：
- [ ] 编写核心模块单元测试（AgentService, ToolChain, MemoryService）
- [ ] 编写集成测试（完整流程测试）
- [ ] 测试覆盖率 > 60%
- [ ] 修复测试发现的 Bug

---

### Day 30：Docker Compose 部署

**全天（8h）**：
- [ ] 编写后端 Dockerfile
- [ ] 编写 docker-compose.yml（包含所有服务）
- [ ] 测试一键部署
- [ ] 配置环境变量和密钥管理

```yaml
# docker-compose.yml
version: '3.8'
services:
  mysql:
    image: mysql:8.0
    environment:
      MYSQL_ROOT_PASSWORD: ${MYSQL_PASSWORD}
      MYSQL_DATABASE: fridgeai
    volumes:
      - mysql_data:/var/lib/mysql

  redis:
    image: redis:7-alpine

  zookeeper:
    image: confluentinc/cp-zookeeper:7.5.0
    environment:
      ZOOKEEPER_CLIENT_PORT: 2181

  kafka:
    image: confluentinc/cp-kafka:7.5.0
    depends_on:
      - zookeeper
    environment:
      KAFKA_BROKER_ID: 1
      KAFKA_ZOOKEEPER_CONNECT: zookeeper:2181
      KAFKA_ADVERTISED_LISTENERS: PLAINTEXT://kafka:9092

  backend:
    build: ./backend
    ports:
      - "8080:8080"
    depends_on:
      - mysql
      - redis
      - kafka
    environment:
      SPRING_DATASOURCE_URL: jdbc:mysql://mysql:3306/fridgeai
      SPRING_REDIS_HOST: redis
      SPRING_KAFKA_BOOTSTRAP_SERVERS: kafka:9092
      CLAUDE_API_KEY: ${CLAUDE_API_KEY}

  frontend:
    build: ./frontend
    ports:
      - "3000:3000"
    depends_on:
      - backend

volumes:
  mysql_data:
```

---

### Day 31：云服务器部署

**全天（8h）**：
- [ ] 购买云服务器（阿里云/腾讯云，2核4G 即可）
- [ ] 安装 Docker 和 Docker Compose
- [ ] 部署后端到云服务器
- [ ] 配置域名和 SSL 证书（可选）
- [ ] 测试线上访问

---

### Day 32：前端部署 + CI/CD

**全天（8h）**：
- [ ] 部署前端到 Vercel
- [ ] 配置环境变量（API 地址）
- [ ] 配置 GitHub Actions（自动构建、测试）
- [ ] 测试完整的 CI/CD 流程

---

### Day 33：性能优化 + 安全加固

**全天（8h）**：
- [ ] 接口限流优化（Redis + Lua 脚本）
- [ ] SQL 查询优化（添加索引、优化慢查询）
- [ ] 缓存策略优化（预热热点数据）
- [ ] 安全加固（CORS、SQL 注入防护、XSS 防护）

---

### Day 34-35：Week 5 验收

**全天（8h） x 2天**：
- [ ] 线上环境完整测试
- [ ] 性能测试（并发 100 用户）
- [ ] 安全测试
- [ ] 修复所有 Bug
- [ ] 更新文档

**验收标准**：
- 任何人通过 URL 可访问 Demo
- 响应时间 < 3 秒（普通请求）
- 无明显安全漏洞

---

## 八、第六阶段：简历包装 + 面试准备（Week 6）

> 目标：准备面试材料，确保能清晰讲解项目

### Day 36：GitHub 项目页完善

**全天（8h）**：
- [ ] 完善 README.md
  - 项目简介
  - 功能截图
  - 技术架构图
  - 快速启动说明
  - API 文档链接
- [ ] 添加 LICENSE
- [ ] 整理代码结构，添加注释
- [ ] 提交所有代码

---

### Day 37：Demo 视频录制

**全天（8h）**：
- [ ] 录制 3-5 分钟 Demo 视频
  - 开场：项目简介（30s）
  - 功能演示：拍小票 → 入库 → 推荐 → 记录 → 统计（2min）
  - 技术亮点：Agent Loop、Memory、Context Compact（1min）
  - 结尾：技术栈总结（30s）
- [ ] 视频剪辑和字幕
- [ ] 上传到 B 站/YouTube

---

### Day 38：技术博客撰写

**全天（8h）**：
- [ ] 撰写技术博客（掘金/知乎/个人博客）
  - 项目背景和痛点
  - 技术架构设计
  - 核心难点和解决方案
  - 踩坑记录和经验总结
- [ ] 配图和代码示例
- [ ] 发布并分享

---

### Day 39：简历优化

**全天（8h）**：
- [ ] 整理简历项目描述
- [ ] 准备面试话术（参考规划书 9.1）
- [ ] 准备高频问题答案（参考规划书 9.2）
- [ ] 让同学/朋友模拟面试

---

### Day 40-42：面试模拟 + 查漏补缺

**全天（8h） x 3天**：
- [ ] 模拟面试（每天至少 2 次）
- [ ] 记录不熟悉的问题，针对性复习
- [ ] 完善项目细节
- [ ] 准备反问面试官的问题

---

## 九、风险预案

### 9.1 技术风险

| 风险 | 概率 | 影响 | 预案 |
|------|------|------|------|
| Claude API 限流 | 中 | 高 | 实现重试机制 + 降级到备用模型（DeepSeek） |
| 小票识别准确率低 | 中 | 中 | 优化 Prompt + 允许用户手动修改 |
| Kafka 消息丢失 | 低 | 高 | 开启消息持久化 + 消费者幂等性 |
| Redis 内存不足 | 低 | 中 | 设置合理的 TTL + 定期清理 |
| 前端 SSE 连接断开 | 中 | 中 | 实现自动重连机制 |

### 9.2 进度风险

| 风险 | 概率 | 影响 | 预案 |
|------|------|------|------|
| 某个功能开发超时 | 高 | 中 | 优先完成核心功能，非核心功能可延后 |
| 中间件环境问题 | 中 | 高 | 使用 Docker Compose 一键部署，减少环境问题 |
| API Key 费用超预算 | 低 | 中 | 设置用量限制 + 使用本地模型（可选） |

### 9.3 应急方案

**如果 Week 1 未完成**：
- 砍掉 Milvus，纯 MySQL 关键词搜索
- 砍掉小票 OCR，先做手动输入

**如果 Week 2 未完成**：
- 砍掉 Context Compact，限制对话轮数
- 砍掉 Skill Loading，使用固定 Prompt

**如果 Week 3 未完成**：
- 砍掉 Kafka，改为同步处理
- 砍掉定时任务

**如果 Week 4 未完成**：
- 使用 Streamlit 替代 Next.js（开发更快）
- 或只保留后端 API，用 Postman 演示

---

## 十、验收清单

### 10.1 功能验收

- [ ] 拍小票能识别商品并入库
- [ ] 冰箱库存能正确展示和管理
- [ ] 做饭时能自动扣减库存
- [ ] 食谱推荐能考虑库存食材和热量目标
- [ ] 饮食能正确记录和统计
- [ ] 体重能正确记录和趋势分析
- [ ] 用户偏好能跨会话记忆
- [ ] 长对话（50+ 轮）不丢失关键信息
- [ ] 临期食材能正确提醒
- [ ] 定时任务能正常触发

### 10.2 技术验收

- [ ] Agent Loop 核心循环正常工作
- [ ] ToolChain 工具注册和分发正常
- [ ] Hook 系统日志和指标收集正常
- [ ] Memory 系统提取和合并正常
- [ ] Context Compact 四层压缩正常
- [ ] Kafka 异步处理正常
- [ ] Redis 缓存命中率 > 80%
- [ ] 接口限流正常生效
- [ ] 错误重试和降级正常

### 10.3 部署验收

- [ ] Docker Compose 一键部署成功
- [ ] 云服务器部署成功
- [ ] 前端 Vercel 部署成功
- [ ] CI/CD 流程正常
- [ ] 线上 Demo 可正常访问

### 10.4 文档验收

- [ ] README.md 完整（项目说明、架构图、启动方式、API 文档）
- [ ] 代码注释清晰
- [ ] 技术博客已发布
- [ ] Demo 视频已上传
- [ ] 简历已更新

---

## 附录：每日开发检查表

每天结束时，对照检查：

```markdown
## Day X 开发记录

### 今日完成
- [ ] 任务1
- [ ] 任务2
- [ ] 任务3

### 遇到的问题
- 问题1：xxx
- 问题2：xxx

### 明日计划
- [ ] 任务1
- [ ] 任务2

### 代码提交
- commit: xxx
- 分支: xxx
```

---

> **最后提醒**：这个计划是理想情况下的安排。实际开发中，某个功能可能比预期花更多时间，这是正常的。关键是**保持灵活**，优先完成核心功能，非核心功能可以延后或砍掉。面试官看重的是你能清晰讲解项目的设计思路和 trade-off，而不是功能的数量。
