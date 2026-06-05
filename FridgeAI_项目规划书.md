# FridgeAI 智能冰箱管家 · 项目规划书

> **定位**：一个基于 LLM Multi-Agent 的智能饮食助手，根据冰箱现有食材结合用户健康目标推荐个性化食谱，并持续追踪营养摄入与体重变化。
> **技术亮点**：Java 后端 + LLM Agent 编排 + 经典中间件，覆盖面试官最关注的高频考点。
> **架构参考**：核心 Agent 架构参考 Claude Code 的 Harness Engineering 设计模式，使用 Java 重新实现。

---

## 目录

1. [项目背景与定位](#一项目背景与定位)
2. [核心功能模块](#二核心功能模块)
3. [主流 Agent 技术应用](#三主流-agent-技术应用)
4. [Agent 核心架构设计（参考 Claude Code）](#四agent-核心架构设计参考-claude-code)
5. [技术架构设计](#五技术架构设计)
6. [数据库设计](#六数据库设计)
7. [技术选型与选型理由](#七技术选型与选型理由)
8. [4 周开发计划](#八4-周开发计划)
9. [面试讲法与高频追问](#九面试讲法与高频追问)

---

## 一、项目背景与定位

### 1.1 痛点

| 痛点 | 描述 |
|------|------|
| 冰箱食材不知道怎么用 | 每天打开冰箱不知道做什么，食材浪费、重复点外卖 |
| 有健康目标但执行难 | 减脂/增肌期间不知道该吃什么、吃多少，坚持困难 |
| 两者缺乏联动 | 食谱推荐不考虑健康目标，健康管理不考虑冰箱食材 |

### 1.2 一句话定位

> 根据冰箱现有食材，结合用户健康目标与饮食偏好，由 AI Agent 推荐个性化食谱，并持续追踪营养摄入与体重变化，形成「食材 → 食谱 → 营养记录 → 目标追踪」的完整闭环。

### 1.3 目标用户

- **有健康目标的上班族**：减脂/增肌，控制热量，没时间研究食谱
- **家庭主厨**：充分利用食材，减少浪费，菜式多样
- **健身爱好者**：精确追踪宏量营养素，配合训练目标

---

## 二、核心功能模块

### 🟢 核心层（必做）

| 功能 | 说明 |
|------|------|
| **食材入库（三种方式）** | 拍小票批量识别、拍单品识别、自然语言手动输入 |
| 冰箱库存管理 | 查看库存、消耗记录、过期提醒、库存不足提醒 |
| 智能食谱推荐 | 综合库存食材 + 健康目标 + 当日剩余热量三要素推荐 |
| 营养信息查询 | 每道菜热量/蛋白质/碳水/脂肪自动计算 |
| 用户偏好记忆 | Agent 跨会话记住忌口、口味、家庭人数等信息 |

#### 食材入库流程设计

```
┌─────────────────────────────────────────────────────────┐
│                    食材入库（三种方式）                     │
│                                                         │
│  ┌──────────┐  ┌──────────┐  ┌──────────┐              │
│  │ 拍小票    │  │ 拍商品    │  │ 手动输入  │              │
│  │ OCR批量  │  │ 单品识别  │  │ 自然语言  │              │
│  └────┬─────┘  └────┬─────┘  └────┬─────┘              │
│       │             │             │                     │
│       └─────────────┼─────────────┘                     │
│                     ▼                                   │
│            用户确认 / 修改                                │
│                     ▼                                   │
│            冰箱库存数据库                                  │
│            (MySQL fridge_item)                           │
│                     │                                   │
│                     ▼                                   │
│         ┌───────────────────────┐                       │
│         │    库存管理功能        │                       │
│         │  - 查看库存           │                       │
│         │  - 消耗记录（做饭时）  │                       │
│         │  - 过期提醒           │                       │
│         │  - 库存不足提醒       │                       │
│         └───────────────────────┘                       │
└─────────────────────────────────────────────────────────┘
```

**为什么拍冰箱照片不适合做库存管理？**

| 问题 | 说明 |
|------|------|
| 遮挡 | 食材叠在一起，看不到全部 |
| 数量不准 | 鸡蛋还剩几个？肉有多少克？根本看不清 |
| 保鲜期 | 看不出什么时候买的、什么时候过期 |
| 临时性 | 拍一次就过时了，下次打开冰箱东西就变了 |

**正确场景**：拍冰箱照片只适合**临时查询**——"现在冰箱里能看到这些东西，能做什么菜？"，不适合做库存管理。

### 🔵 增强层（建议做）

| 功能 | 说明 |
|------|------|
| 健康目标设置 | 减脂/增肌/维持，设定每日热量与三大营养素目标 |
| 饮食日记 | 记录三餐，自动统计当日营养摄入，对比目标差距 |
| 体重趋势追踪 | 录入体重，折线图展示周/月趋势，周期性复盘 |
| 饮食建议 Agent | 根据近期数据给出明日饮食调整建议 |
| **拍冰箱临时查询** | 拍冰箱照片识别可见食材，结合库存数据推荐菜谱 |

### 🟡 亮点层（选做 1-2 个）

| 功能 | 说明 | 面试价值 |
|------|------|---------|
| **今日剩余热量联动** | 晚餐推荐时自动考虑早/午餐已摄入热量 | ★★★ 体现模块数据联动 |
| 临期食材优先推荐 | 快过期食材优先纳入推荐，减少浪费 | ★★ 产品细节感 |
| 一周食谱 + 采购清单 | 一键生成一周食谱并汇总缺少食材 | ★★ 展示复杂 Agent 编排 |

---

## 三、主流 Agent 技术应用

> 本项目完整覆盖当下 LLM 应用开发的 6 大主流技术范式，每种技术均有具体落地。

### 3.1 Multi-Agent 架构

项目采用多 Agent 协作架构，由 Orchestrator 统一调度，各 Agent 职责清晰：

```
用户输入
    │
    ▼
Orchestrator Agent（意图识别 + 任务路由）
    ├──► Recipe Agent        食谱检索与推荐
    ├──► Nutrition Agent     营养计算与建议
    ├──► Memory Agent        用户偏好持久化
    └──► HealthTracker Agent 体重与饮食追踪
```

| Agent | 职责 | 核心工具 |
|-------|------|---------|
| Orchestrator | 意图识别、任务路由、结果汇总 | 调用其他 Agent |
| Recipe Agent | 食谱 RAG 检索、烹饪步骤生成 | `search_recipes`, `get_recipe_detail` |
| Nutrition Agent | 营养数据计算、健康建议生成 | `get_nutrition_info`, `calc_daily_intake` |
| Memory Agent | 用户画像读写、偏好更新 | `get_user_profile`, `update_preference` |
| HealthTracker Agent | 体重记录、趋势分析、周期复盘 | `log_weight`, `get_weight_trend`, `log_meal` |

**面试亮点**：能清晰说明为何拆分多 Agent——职责隔离、各 Agent 可独立优化 Prompt 和工具集、避免单一大 Prompt 推理质量下降，符合软件工程单一职责原则。

---

### 3.2 RAG（检索增强生成）

食谱知识库数量庞大（数千条），全部塞入上下文成本高且质量差，RAG 是标准解法。

**知识库构建：**
- 食谱数据来源：自建结构化 JSON（食材/步骤/营养/标签）+ 爬取公开食谱网站
- 向量化：使用 `text-embedding-3-small` 或 `m3e-base`（中文友好）生成 Embedding
- 存储：向量存入 **Milvus**（生产级向量数据库，面试友好）

**检索策略——混合检索：**
```
用户输入食材列表
        │
        ├── 关键词过滤（MySQL LIKE / Elasticsearch）
        │       └── 精确匹配食材字段，确保推荐菜包含用户食材
        │
        └── 语义向量检索（Milvus ANN Search）
                └── 找到语义相关的食谱（番茄 → 西红柿炒蛋）
                        │
                        ▼
                  Top-K 候选集合并
                        │
                        ▼
                Re-ranking（LLM 结合健康目标二次排序）
                        │
                        ▼
                最终推荐结果
```

**为什么不用纯关键词搜索？** 用户说「我有西红柿和鸡蛋」，关键词搜索会漏掉「番茄炒蛋」这类同义词场景，语义检索解决这一问题。

---

### 3.3 Function Calling / Tool Use

Agent 通过工具调用与外部系统交互，完整工具清单：

#### 食材入库工具

| 工具函数 | 所属 Agent | 功能说明 |
|---------|-----------|---------|
| `scan_receipt(image_base64)` | Fridge Agent | **拍小票 OCR 批量识别**，一次录入多个商品 |
| `identify_single_item(image_base64)` | Fridge Agent | 拍单品识别，适合菜市场等无小票场景 |
| `add_items_manual(items_text)` | Fridge Agent | 自然语言解析，如"买了3个西红柿、1盒鸡蛋" |
| `confirm_purchase(items)` | Fridge Agent | 用户确认/修改识别结果后正式入库 |

#### 库存管理工具

| 工具函数 | 所属 Agent | 功能说明 |
|---------|-----------|---------|
| `list_fridge(category, status)` | Fridge Agent | 查看冰箱库存，支持按分类筛选 |
| `consume_ingredients(items, dish_name)` | Fridge Agent | 做饭时自动扣减库存 |
| `check_expiring_ingredients(days)` | Fridge Agent | 查询 N 天内过期的食材 |
| `suggest_by_fridge(image_base64)` | Fridge Agent | **拍冰箱照片临时查询**，识别可见食材推荐菜谱 |

#### 食谱与营养工具

| 工具函数 | 所属 Agent | 功能说明 |
|---------|-----------|---------|
| `search_recipes(ingredients, goal)` | Recipe Agent | 混合检索食谱 |
| `get_recipe_detail(recipe_id)` | Recipe Agent | 获取完整烹饪步骤 |
| `get_nutrition_info(dish_name)` | Nutrition Agent | 调用 Edamam API 获取营养数据 |
| `calc_daily_intake(user_id, date)` | Nutrition Agent | 统计当日已摄入营养 |

#### 健康追踪工具

| 工具函数 | 所属 Agent | 功能说明 |
|---------|-----------|---------|
| `log_meal(user_id, meal_data)` | HealthTracker | 记录餐食与营养 |
| `log_weight(user_id, weight)` | HealthTracker | 记录体重 |
| `get_weight_trend(user_id, days)` | HealthTracker | 查询近 N 天体重趋势 |

#### 记忆工具

| 工具函数 | 所属 Agent | 功能说明 |
|---------|-----------|---------|
| `get_user_profile(user_id)` | Memory Agent | 读取用户偏好与目标 |
| `update_preference(key, value)` | Memory Agent | 更新用户偏好 |

---

### 3.4 长期记忆（Long-term Memory）

LLM 本身无状态，需要外部存储持久化用户信息：

**结构化记忆（MySQL）：**
- 健康目标（减脂/增肌/维持）、每日热量目标
- 饮食禁忌（过敏源、忌口食物）
- 口味偏好（辣/甜/咸、菜系偏好）、家庭人数

**会话摘要记忆（Redis）：**
- 每次对话结束后提取关键信息更新用户画像（Summary Memory 模式）
- Redis String 存储最近 N 轮对话摘要，注入下次对话 System Prompt
- 避免每次都让用户重新介绍自己

---

### 3.5 ReAct 推理框架

核心 Agent 采用 ReAct（Reasoning + Acting）模式，推理过程可解释可调试：

```
用户：冰箱有西红柿、鸡蛋、豆腐，今天已吃 800kcal，目标 1500kcal

Thought: 用户剩余热量 700kcal，需低热量食谱，西红柿+鸡蛋是优质组合
Action: search_recipes(["西红柿","鸡蛋","豆腐"], goal="低热量")
Observation: 返回番茄炒蛋(350kcal)、豆腐汤(150kcal)等5道候选

Thought: 两道菜合计500kcal，留余量200kcal，符合目标
Action: get_nutrition_info("番茄炒蛋")
Observation: 蛋白质18g，碳水12g，脂肪8g

Final Answer: 推荐番茄炒蛋+豆腐汤，合计500kcal，今日剩余200kcal可作零食预算
```

---

### 3.6 Prompt Engineering

- **System Prompt 分层**：全局 Prompt 定义角色与安全边界；每个 Sub-Agent 有独立领域 Prompt
- **Chain-of-Thought**：推荐前要求 Agent 先分析营养缺口再推荐，提升推理质量
- **Structured Output**：强制 JSON 输出，便于 Java 后端解析和前端渲染
- **Few-shot 示例**：在食谱推荐 Prompt 中加入 2-3 个示例，提升格式稳定性

---

## 四、Agent 核心架构设计（参考 Claude Code）

> 本项目的 Agent 核心架构参考了 Claude Code 的 Harness Engineering 设计模式。
> Claude Code 用 Python 实现了 20 个渐进式 Agent 机制，本项目使用 Java（Spring Boot）重新实现其中最核心的 10 个机制。
> 这使得项目不仅仅是"调了 LLM API"，而是**用 Java 工程化的方式构建了生产级 Agent 系统**。

### 4.1 设计模式映射总览

| Claude Code Lesson | 核心思想 | FridgeAI 中的应用 | Java 实现方式 |
|-------------------|---------|------------------|--------------|
| s01 Agent Loop | `while stop_reason == "tool_use"` 循环 | `AgentService.agentLoop()` | Spring Service |
| s02 Tool Dispatch | `TOOL_HANDLERS` 字典映射 | `ToolChain` + `Map<String, ToolHandler>` | 策略模式 + Spring IoC |
| s04 Hooks | PreToolUse / PostToolUse 扩展点 | 工具执行前后的拦截逻辑 | Spring AOP `@Aspect` |
| s05 TodoWrite | 先规划再执行 | 推荐食谱前先拆解分析步骤 | Plan-then-Execute 模式 |
| s06 Subagent | 子 Agent 上下文隔离 | 复杂分析任务拆分给独立 Agent | 独立 messages[] 上下文 |
| s07 Skill Loading | 按需加载知识模块 | 根据用户目标加载减脂/增肌知识 | SkillService 动态注入 |
| s08 Context Compact | 多层压缩管道 | 50+ 轮对话不丢失关键信息 | CompactService 四层压缩 |
| s09 Memory | 选择/提取/合并记忆 | 用户画像跨会话持久化 | MySQL + Redis + LLM 提取 |
| s10 System Prompt | 运行时动态组装 | 千人千面的个性化提示词 | SystemPromptBuilder |
| s11 Error Recovery | 重试 + 降级 + 响应式压缩 | API 限流自动重试 | `@Retryable` + 降级策略 |
| s13 Background Tasks | 后台执行 + 通知注入 | 异步营养分析 + 结果推送 | Kafka + SSE |
| s14 Cron Scheduler | 定时触发 | 每日饮食提醒、每周报告 | `@Scheduled` |

---

### 4.2 Agent Loop — 核心循环

**Claude Code 原版（Python）：**
```python
def agent_loop(messages):
    while True:
        response = LLM(messages, tools)
        if stop_reason != "tool_use":
            return
        execute tools, append results
```

**FridgeAI 实现（Java）：**

```java
@Service
public class AgentService {

    private final ClaudeClient claudeClient;
    private final ToolChain toolChain;
    private final MemoryService memoryService;
    private final CompactService compactService;
    private final SystemPromptBuilder promptBuilder;

    /**
     * Agent 核心循环
     * 参考 Claude Code s01：while stop_reason == "tool_use" → execute → loop
     */
    public Flux<String> agentLoop(String sessionId, String userId, String userMessage) {
        // 1. 加载用户记忆（参考 s09）
        UserMemory memory = memoryService.loadMemory(userId);

        // 2. 构建消息列表
        List<Message> messages = messageStore.get(sessionId);
        messages.add(Message.user(userMessage));

        // 3. 上下文压缩（参考 s08）
        messages = compactService.compactIfNeeded(messages);

        // 4. 动态构建 System Prompt（参考 s10）
        String systemPrompt = promptBuilder.build(userId, memory);

        // 5. Agent 核心循环
        return Flux.create(sink -> {
            int round = 0;
            while (round++ < 30) {  // 防止无限循环
                try {
                    // 调用 LLM
                    ClaudeResponse response = claudeClient.chat(
                        systemPrompt, messages, toolChain.getToolDefinitions()
                    );

                    // 追加 assistant 消息
                    messages.add(Message.assistant(response.getContent()));

                    // 如果没有工具调用，输出最终回答，结束循环
                    if (response.getStopReason() != StopReason.TOOL_USE) {
                        response.getTextBlocks().forEach(block ->
                            sink.next(block.getText())
                        );
                        break;
                    }

                    // 执行工具调用（参考 s02 的 TOOL_HANDLERS 分发）
                    List<ToolResult> results = new ArrayList<>();
                    for (ToolUseBlock toolUse : response.getToolUses()) {
                        sink.next("[调用工具: " + toolUse.getName() + "]\n");

                        // 通过 ToolChain 分发执行
                        ToolResult result = toolChain.execute(
                            toolUse.getName(), toolUse.getInput()
                        );
                        results.add(result);
                    }

                    // 将工具结果追加到消息列表，继续循环
                    messages.add(Message.toolResults(results));

                } catch (Exception e) {
                    // 错误恢复（参考 s11）
                    if (isRetryable(e) && round < 5) {
                        continue;
                    }
                    sink.next("抱歉，处理出错了：" + e.getMessage());
                    break;
                }
            }

            // 6. 对话结束后提取记忆（参考 s09）
            memoryService.extractAndSave(userId, messages);
            messageStore.save(sessionId, messages);
            sink.complete();
        });
    }
}
```

**面试讲法**：「核心循环参考了 Claude Code 的 Agent Loop 设计，就是一个 while 循环：调 LLM → 如果要调工具就执行工具、把结果喂回去 → 再调 LLM，直到 LLM 给出最终回答。这个模式的好处是新增工具不需要改循环代码，只需要在 ToolChain 里注册。」

---

### 4.3 Tool Dispatch — 工具注册与分发

**Claude Code 原版（Python）：**
```python
TOOL_HANDLERS = {
    "bash": run_bash,
    "read_file": run_read,
    "write_file": run_write,
}
# 执行时：handler = TOOL_HANDLERS[block.name]; output = handler(**block.input)
```

**FridgeAI 实现（Java）：**

```java
/**
 * 工具接口 — 所有工具实现此接口
 * 参考 Claude Code s02：每个工具 = 一个 handler 函数 + 一个 schema 定义
 */
public interface ToolHandler {
    String getName();
    String getDescription();
    ToolDefinition getDefinition();  // JSON Schema，告诉 LLM 工具的参数格式
    ToolResult execute(Map<String, Object> input);
}

/**
 * 工具注册中心 — 类似 Claude Code 的 TOOL_HANDLERS 字典
 * 参考 Claude Code s02：新增工具只需 register，不改 agent_loop
 */
@Component
public class ToolChain {

    private final Map<String, ToolHandler> handlers = new ConcurrentHashMap<>();
    private final List<ToolDefinition> definitions = new ArrayList<>();

    @Autowired
    private List<ToolHandler> toolHandlers;  // Spring 自动注入所有 ToolHandler 实现

    @PostConstruct
    public void init() {
        // Spring 自动发现并注册所有 ToolHandler Bean
        for (ToolHandler handler : toolHandlers) {
            register(handler);
        }
    }

    public void register(ToolHandler handler) {
        handlers.put(handler.getName(), handler);
        definitions.add(handler.getDefinition());
        log.info("Registered tool: {}", handler.getName());
    }

    public ToolResult execute(String toolName, Map<String, Object> input) {
        ToolHandler handler = handlers.get(toolName);
        if (handler == null) {
            return ToolResult.error("Unknown tool: " + toolName);
        }
        return handler.execute(input);
    }

    public List<ToolDefinition> getToolDefinitions() {
        return definitions;
    }
}
```

**具体工具实现示例 — 食谱搜索工具：**

```java
@Component
public class RecipeSearchTool implements ToolHandler {

    @Autowired
    private RecipeService recipeService;

    @Override
    public String getName() { return "search_recipes"; }

    @Override
    public String getDescription() {
        return "根据食材列表和健康目标搜索推荐食谱";
    }

    @Override
    public ToolDefinition getDefinition() {
        return ToolDefinition.builder()
            .name(getName())
            .description(getDescription())
            .inputSchema(Map.of(
                "type", "object",
                "properties", Map.of(
                    "ingredients", Map.of(
                        "type", "array",
                        "items", Map.of("type", "string"),
                        "description", "用户现有的食材列表"
                    ),
                    "goal", Map.of(
                        "type", "string",
                        "enum", List.of("lose_fat", "gain_muscle", "maintain"),
                        "description", "健康目标"
                    ),
                    "max_calories", Map.of(
                        "type", "integer",
                        "description", "最大热量限制(kcal)"
                    )
                ),
                "required", List.of("ingredients")
            ))
            .build();
    }

    @Override
    public ToolResult execute(Map<String, Object> input) {
        List<String> ingredients = (List<String>) input.get("ingredients");
        String goal = (String) input.get("goal");
        Integer maxCalories = (Integer) input.get("max_calories");

        // 混合检索：MySQL 关键词 + Milvus 向量
        List<Recipe> recipes = recipeService.hybridSearch(ingredients, goal, maxCalories);

        return ToolResult.success(JsonUtil.toJson(recipes));
    }
}
```

**具体工具实现示例 — 小票识别工具（核心亮点）：**

```java
@Component
public class ReceiptScanTool implements ToolHandler {

    @Autowired
    private ClaudeClient claudeClient;

    @Autowired
    private FridgeService fridgeService;

    @Override
    public String getName() { return "scan_receipt"; }

    @Override
    public String getDescription() {
        return "识别购物小票/发票中的商品信息，批量录入冰箱库存";
    }

    @Override
    public ToolDefinition getDefinition() {
        return ToolDefinition.builder()
            .name(getName())
            .description(getDescription())
            .inputSchema(Map.of(
                "type", "object",
                "properties", Map.of(
                    "image_base64", Map.of(
                        "type", "string",
                        "description", "小票图片的 Base64 编码"
                    ),
                    "confirm", Map.of(
                        "type", "boolean",
                        "description", "是否为用户确认后的入库操作",
                        "default", false
                    )
                ),
                "required", List.of("image_base64")
            ))
            .build();
    }

    @Override
    public ToolResult execute(Map<String, Object> input) {
        String imageBase64 = (String) input.get("image_base64");
        Boolean confirm = (Boolean) input.getOrDefault("confirm", false);

        // 第一步：用 Claude 多模态识别小票内容
        String prompt = """
            请识别这张购物小票/发票中的商品信息。
            以 JSON 数组格式返回，每个商品包含：
            - name: 商品名称（标准化，如"西红柿"而不是"西红柿 一级"）
            - quantity: 数量
            - unit: 单位（个/斤/克/盒/袋/瓶）
            - price: 单价（元）
            - category: 分类（蔬菜/水果/肉类/蛋奶/粮油/调味品/饮料/零食/其他）

            只返回 JSON 数组，不要其他内容。
            示例：
            [{"name":"鸡蛋","quantity":1,"unit":"盒","price":12.8,"category":"蛋奶"},
             {"name":"西红柿","quantity":0.5,"unit":"斤","price":3.5,"category":"蔬菜"}]
            """;

        List<Message> messages = List.of(
            Message.user(List.of(
                ImageBlock.base64(imageBase64, "image/jpeg"),
                TextBlock.of(prompt)
            ))
        );

        ClaudeResponse response = claudeClient.chat(
            "你是购物小票识别专家。只返回JSON数组，不要其他内容。",
            messages, List.of()
        );

        // 解析识别结果
        String jsonText = response.getTextContent();
        List<ReceiptItem> items = JsonUtil.parseList(jsonText, ReceiptItem.class);

        if (confirm) {
            // 用户已确认，正式入库
            Long purchaseId = fridgeService.batchAddItems(userId, items, "receipt");
            return ToolResult.success(String.format(
                "已成功入库 %d 件商品，采购记录ID: %d", items.size(), purchaseId));
        } else {
            // 返回识别结果，等用户确认
            return ToolResult.success(JsonUtil.toJson(Map.of(
                "status", "pending_confirm",
                "items", items,
                "message", "请确认以下商品信息是否正确，确认后将入库"
            )));
        }
    }
}
```

**具体工具实现示例 — 冰箱库存查询工具：**

```java
@Component
public class ListFridgeTool implements ToolHandler {

    @Autowired
    private FridgeService fridgeService;

    @Override
    public String getName() { return "list_fridge"; }

    @Override
    public String getDescription() {
        return "查看冰箱当前库存，支持按分类筛选和临期查询";
    }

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
                        "description", "按分类筛选，all表示全部",
                        "default", "all"
                    ),
                    "expiring_days", Map.of(
                        "type", "integer",
                        "description", "查询N天内过期的食材，0表示不过滤",
                        "default", 0
                    ),
                    "status", Map.of(
                        "type", "string",
                        "enum", List.of("active", "consumed", "expired"),
                        "description", "库存状态",
                        "default", "active"
                    )
                ),
                "required", List.of()
            ))
            .build();
    }

    @Override
    public ToolResult execute(Map<String, Object> input) {
        String category = (String) input.getOrDefault("category", "all");
        Integer expiringDays = (Integer) input.getOrDefault("expiring_days", 0);
        String status = (String) input.getOrDefault("status", "active");

        List<FridgeItem> items = fridgeService.queryItems(userId, category, expiringDays, status);

        if (items.isEmpty()) {
            return ToolResult.success("冰箱里没有" + ("all".equals(category) ? "" : category) + "食材了，建议去采购");
        }

        // 按分类分组展示
        Map<String, List<FridgeItem>> grouped = items.stream()
            .collect(Collectors.groupingBy(FridgeItem::getCategory));

        StringBuilder sb = new StringBuilder("当前冰箱库存：\n");
        for (Map.Entry<String, List<FridgeItem>> entry : grouped.entrySet()) {
            sb.append("\n【").append(entry.getKey()).append("】\n");
            for (FridgeItem item : entry.getValue()) {
                sb.append(String.format("  - %s: %s%s", item.getIngredientName(),
                    item.getQuantity(), item.getUnit()));
                if (item.getExpireDate() != null) {
                    long daysLeft = ChronoUnit.DAYS.between(LocalDate.now(), item.getExpireDate());
                    if (daysLeft <= 3) {
                        sb.append(" ⚠️ ").append(daysLeft).append("天后过期");
                    }
                }
                sb.append("\n");
            }
        }

        return ToolResult.success(sb.toString());
    }
}
```

**面试讲法**：「工具注册用的是策略模式，类似 Claude Code 的 TOOL_HANDLERS 字典。新增一个工具只需要实现 ToolHandler 接口，Spring 会自动发现并注册，Agent 循环完全不用改。这符合开闭原则。」

---

### 4.4 Hook 系统 — AOP 无侵入拦截

**Claude Code 原版（Python）：**
```python
# PreToolUse hook: 执行前拦截，做权限校验、日志记录
# PostToolUse hook: 执行后拦截，做结果处理、指标收集
```

**FridgeAI 实现（Java + Spring AOP）：**

```java
@Aspect
@Component
public class ToolExecutionAspect {

    @Autowired
    private LogService logService;

    @Autowired
    private MetricService metricService;

    /**
     * PreToolUse Hook — 工具执行前
     * 参考 Claude Code s04：权限校验、日志记录、参数校验
     */
    @Before("execution(* com.fridgeai.agent.ToolChain.execute(..))")
    public void beforeToolExecution(JoinPoint joinPoint) {
        String toolName = (String) joinPoint.getArgs()[0];
        Map<String, Object> input = (Map<String, Object>) joinPoint.getArgs()[1];

        // 1. 日志记录
        log.info("[PreToolUse] tool={}, input={}", toolName, input);

        // 2. 参数校验
        validateInput(toolName, input);

        // 3. 开始计时（用于指标收集）
        MDC.put("tool_start", String.valueOf(System.currentTimeMillis()));
    }

    /**
     * PostToolUse Hook — 工具执行后
     * 参考 Claude Code s04：结果处理、指标收集、截断过大的结果
     */
    @AfterReturning(
        pointcut = "execution(* com.fridgeai.agent.ToolChain.execute(..))",
        returning = "result"
    )
    public void afterToolExecution(JoinPoint joinPoint, Object result) {
        String toolName = (String) joinPoint.getArgs()[0];
        ToolResult toolResult = (ToolResult) result;

        // 1. 耗时统计
        long start = Long.parseLong(MDC.get("tool_start"));
        long duration = System.currentTimeMillis() - start;
        metricService.recordToolLatency(toolName, duration);

        // 2. 结果大小检查（参考 s08 的 tool_result_budget）
        if (toolResult.getContent().length() > 10000) {
            toolResult.setContent(
                toolResult.getContent().substring(0, 5000) +
                "\n...[结果过长已截断，共" + toolResult.getContent().length() + "字符]"
            );
        }

        // 3. 记录工具使用统计
        logService.recordToolUsage(toolName, toolResult.isSuccess(), duration);

        log.info("[PostToolUse] tool={}, success={}, duration={}ms",
            toolName, toolResult.isSuccess(), duration);
    }

    /**
     * Stop Hook — Agent 循环结束时
     * 参考 Claude Code s04：清理资源、提取记忆
     */
    @After("execution(* com.fridgeai.agent.AgentService.agentLoop(..))")
    public void afterAgentLoop(JoinPoint joinPoint) {
        String sessionId = (String) joinPoint.getArgs()[0];
        log.info("[AgentLoop] session={} completed", sessionId);
    }
}
```

**面试讲法**：「Hook 系统用 Spring AOP 实现，参考了 Claude Code 的 PreToolUse/PostToolUse 扩展点。日志记录、指标收集、结果截断这些横切逻辑完全不侵入业务代码，新增 Hook 也很方便。」

---

### 4.5 Context Compact — 多层上下文压缩

**Claude Code 原版（Python）：** 四层压缩管道
```
tool_result_budget → snip_compact → micro_compact → compact_history
```

**FridgeAI 实现（Java）：**

```java
@Service
public class CompactService {

    @Autowired
    private ClaudeClient claudeClient;

    private static final int CONTEXT_LIMIT = 50000;   // 上下文大小上限
    private static final int MAX_MESSAGES = 50;        // 最大消息数
    private static final int KEEP_RECENT = 3;          // 保留最近N条工具结果

    /**
     * 四层压缩管道
     * 参考 Claude Code s08：逐层压缩，确保上下文不超限
     */
    public List<Message> compactIfNeeded(List<Message> messages) {
        // 第一层：tool_result_budget — 压缩过大的工具结果
        messages = toolResultBudget(messages);

        // 第二层：snip_compact — 截断过多的消息
        messages = snipCompact(messages);

        // 第三层：micro_compact — 替换旧的工具结果为占位符
        messages = microCompact(messages);

        // 第四层：如果总大小仍然超限，用 LLM 总结历史
        if (estimateSize(messages) > CONTEXT_LIMIT) {
            log.info("[Compact] Context too large ({}), summarizing...",
                estimateSize(messages));
            messages = compactHistory(messages);
        }

        return messages;
    }

    /**
     * 第一层：工具结果预算
     * 参考 s08：过大的工具结果截断，完整内容持久化到文件
     */
    private List<Message> toolResultBudget(List<Message> messages) {
        for (Message msg : messages) {
            if (msg.isToolResults()) {
                for (ToolResult result : msg.getToolResults()) {
                    if (result.getContent().length() > 5000) {
                        // 保存完整内容
                        String fullContent = result.getContent();
                        persistLargeResult(result.getToolUseId(), fullContent);
                        // 截断
                        result.setContent(
                            fullContent.substring(0, 2000) +
                            "\n...[完整结果已保存，共" + fullContent.length() + "字符]"
                        );
                    }
                }
            }
        }
        return messages;
    }

    /**
     * 第二层：消息截断
     * 参考 s08：保留前3条 + 最近N条
     */
    private List<Message> snipCompact(List<Message> messages) {
        if (messages.size() <= MAX_MESSAGES) {
            return messages;
        }
        List<Message> result = new ArrayList<>();
        result.addAll(messages.subList(0, 3));
        result.add(Message.system("[已压缩 " + (messages.size() - MAX_MESSAGES) + " 条历史消息]"));
        result.addAll(messages.subList(messages.size() - MAX_MESSAGES + 3, messages.size()));
        return result;
    }

    /**
     * 第三层：微压缩
     * 参考 s08：旧的工具结果替换为占位符
     */
    private List<Message> microCompact(List<Message> messages) {
        int toolResultCount = 0;
        for (Message msg : messages) {
            if (msg.isToolResults()) toolResultCount++;
        }

        if (toolResultCount <= KEEP_RECENT) return messages;

        int replaced = 0;
        for (Message msg : messages) {
            if (msg.isToolResults() && replaced < toolResultCount - KEEP_RECENT) {
                for (ToolResult result : msg.getToolResults()) {
                    if (result.getContent().length() > 100) {
                        result.setContent("[早期工具结果已压缩]");
                    }
                }
                replaced++;
            }
        }
        return messages;
    }

    /**
     * 第四层：LLM 总结
     * 参考 s08：用 LLM 将历史对话总结为摘要
     */
    private List<Message> compactHistory(List<Message> messages) {
        String conversation = messagesToString(messages);

        List<Message> summaryMessages = List.of(
            Message.user("请总结以下对话的要点，保留：\n" +
                "1. 用户的食材和口味偏好\n" +
                "2. 已推荐的食谱\n" +
                "3. 今天的饮食记录和热量\n" +
                "4. 待完成的任务\n\n" +
                conversation.substring(0, Math.min(80000, conversation.length())))
        );

        ClaudeResponse response = claudeClient.chat(
            "你是对话总结助手。简洁总结要点，保留关键数据。",
            summaryMessages, List.of()
        );

        return List.of(
            Message.system("[对话已压缩总结]\n\n" + response.getTextContent())
        );
    }
}
```

**面试讲法**：「上下文压缩参考了 Claude Code 的四层压缩管道。第一层压缩过大的工具结果，第二层截断过多的历史消息，第三层把旧的工具结果替换成占位符，第四层用 LLM 总结历史。这样 50 轮对话下来，Token 消耗可控，关键信息不丢。」

---

### 4.6 Memory 系统 — 跨会话用户画像

**Claude Code 原版（Python）：**
```python
# .memory/ 目录下的 Markdown 文件
# 三个步骤：select（选择相关记忆）→ extract（提取新记忆）→ consolidate（合并去重）
```

**FridgeAI 实现（Java + MySQL + Redis）：**

```java
@Service
public class MemoryService {

    @Autowired
    private UserProfileMapper profileMapper;

    @Autowired
    private CacheService cacheService;

    @Autowired
    private ClaudeClient claudeClient;

    private static final String MEMORY_CACHE_KEY = "nutri:memory:";
    private static final Duration MEMORY_TTL = Duration.ofDays(30);

    /**
     * 加载记忆 — 参考 s09 的 load_memories()
     * 先从 Redis 缓存查，缓存未命中查 MySQL
     */
    public UserMemory loadMemory(String userId) {
        // 1. 尝试从 Redis 加载（毫秒级）
        String cacheKey = MEMORY_CACHE_KEY + userId;
        UserMemory cached = cacheService.get(cacheKey, UserMemory.class);
        if (cached != null) {
            return cached;
        }

        // 2. 从 MySQL 加载
        UserProfile profile = profileMapper.selectByUserId(userId);
        if (profile == null) {
            return UserMemory.empty();
        }

        // 3. 构建记忆对象并缓存
        UserMemory memory = UserMemory.builder()
            .allergies(parseJson(profile.getAllergies()))
            .tastePreferences(parseJson(profile.getTastePreferences()))
            .healthGoal(profile.getGoal())
            .dailyCalTarget(profile.getDailyCalTarget())
            .familySize(profile.getFamilySize())
            .recentMeals(getRecentMealsSummary(userId, 3))
            .build();

        cacheService.set(cacheKey, memory, MEMORY_TTL);
        return memory;
    }

    /**
     * 提取记忆 — 参考 s09 的 extract_memories()
     * 对话结束后，用 LLM 从对话中提取用户偏好
     */
    public void extractAndSave(String userId, List<Message> messages) {
        // 收集最近对话内容
        String dialogue = collectRecentDialogue(messages, 10);
        if (dialogue.length() < 50) return;  // 对话太短，跳过

        // 获取现有记忆（避免重复提取）
        UserMemory existing = loadMemory(userId);

        // 用 LLM 提取新偏好
        String prompt = String.format("""
            从以下对话中提取用户的饮食偏好、过敏源、口味偏好。
            返回 JSON 格式，包含字段：
            - allergies: 过敏源列表
            - taste_preferences: 口味偏好（如：喜欢辣、不喜欢甜）
            - dietary_habits: 饮食习惯
            - health_notes: 健康相关备注

            如果没有新信息，返回空 JSON {}

            现有记忆：%s

            对话内容：
            %s
            """, JsonUtil.toJson(existing), dialogue);

        List<Message> extractMessages = List.of(Message.user(prompt));
        ClaudeResponse response = claudeClient.chat(
            "你是偏好提取助手。只返回JSON，不要其他内容。",
            extractMessages, List.of()
        );

        // 解析并合并记忆
        UserPreference newPref = JsonUtil.fromJson(
            response.getTextContent(), UserPreference.class);
        if (newPref != null && !newPref.isEmpty()) {
            mergeAndSave(userId, newPref);
        }
    }

    /**
     * 合并记忆 — 参考 s09 的 consolidate_memories()
     * 新偏好覆盖旧偏好，但保留未提及的旧偏好
     */
    private void mergeAndSave(String userId, UserPreference newPref) {
        UserProfile existing = profileMapper.selectByUserId(userId);

        if (existing == null) {
            // 新用户
            UserProfile profile = UserProfile.builder()
                .userId(userId)
                .allergies(JsonUtil.toJson(newPref.getAllergies()))
                .tastePreferences(JsonUtil.toJson(newPref.getTastePreferences()))
                .build();
            profileMapper.insert(profile);
        } else {
            // 合并：新偏好覆盖旧偏好
            Map<String, Object> mergedAllergies = mergeLists(
                parseJson(existing.getAllergies()), newPref.getAllergies());
            Map<String, Object> mergedTaste = mergeMaps(
                parseJson(existing.getTastePreferences()), newPref.getTastePreferences());

            existing.setAllergies(JsonUtil.toJson(mergedAllergies));
            existing.setTastePreferences(JsonUtil.toJson(mergedTaste));
            existing.setUpdatedAt(LocalDateTime.now());
            profileMapper.updateById(existing);
        }

        // 清除缓存，下次加载时重新从 MySQL 读取
        cacheService.delete(MEMORY_CACHE_KEY + userId);
    }
}
```

**面试讲法**：「记忆系统参考了 Claude Code 的 Memory 设计。三个步骤：加载时先查 Redis 缓存、缓存未命中查 MySQL；对话结束后用 LLM 从对话中提取新偏好；保存时合并新旧偏好，避免覆盖用户之前的信息。Redis 缓存 TTL 30 天，读多写少场景下 MySQL 压力很小。」

---

### 4.7 Dynamic System Prompt — 运行时动态组装

**Claude Code 原版（Python）：** s10 的 runtime-assembled prompt sections

**FridgeAI 实现（Java）：**

```java
@Service
public class SystemPromptBuilder {

    @Autowired
    private SkillService skillService;

    @Autowired
    private MealRecordService mealRecordService;

    /**
     * 动态构建系统提示词
     * 参考 Claude Code s10：运行时根据上下文组装 prompt
     */
    public String build(String userId, UserMemory memory) {
        StringBuilder prompt = new StringBuilder();

        // 1. 基础角色定义（固定部分）
        prompt.append("""
            你是 FridgeAI，一个专业的智能饮食管理助手。你的能力：
            1. 根据用户冰箱里的食材推荐个性化食谱
            2. 计算每道菜和每餐的营养成分
            3. 追踪用户的饮食记录和体重变化
            4. 根据健康目标给出饮食建议

            工作流程：
            - 先了解用户有什么食材和今天的饮食情况
            - 调用工具获取食谱和营养数据
            - 给出具体、可执行的建议
            """);

        // 2. 注入用户记忆（动态部分 — 参考 s09）
        if (memory != null && !memory.isEmpty()) {
            prompt.append("\n## 用户信息\n");
            if (memory.getHealthGoal() != null) {
                prompt.append("- 健康目标：").append(goalToChinese(memory.getHealthGoal())).append("\n");
            }
            if (memory.getDailyCalTarget() != null) {
                prompt.append("- 每日热量目标：").append(memory.getDailyCalTarget()).append(" kcal\n");
            }
            if (memory.getAllergies() != null && !memory.getAllergies().isEmpty()) {
                prompt.append("- 过敏源/忌口：").append(String.join("、", memory.getAllergies())).append("\n");
            }
            if (memory.getTastePreferences() != null) {
                prompt.append("- 口味偏好：").append(memory.getTastePreferences()).append("\n");
            }
            if (memory.getFamilySize() != null) {
                prompt.append("- 家庭人数：").append(memory.getFamilySize()).append("人\n");
            }
        }

        // 3. 注入今日饮食情况（动态部分）
        DailyIntakeSummary today = mealRecordService.getTodaySummary(userId);
        if (today != null && today.getTotalCalories() > 0) {
            prompt.append("\n## 今日饮食情况\n");
            prompt.append("- 已摄入热量：").append(today.getTotalCalories()).append(" kcal\n");
            prompt.append("- 已摄入蛋白质：").append(today.getTotalProtein()).append(" g\n");
            prompt.append("- 剩余热量：").append(
                (memory.getDailyCalTarget() != null ? memory.getDailyCalTarget() : 2000)
                - today.getTotalCalories()).append(" kcal\n");
        }

        // 4. 加载相关技能知识（动态部分 — 参考 s07）
        String skillKnowledge = skillService.loadRelevantSkills(
            memory != null ? memory.getHealthGoal() : null);
        if (!skillKnowledge.isEmpty()) {
            prompt.append("\n## 相关知识\n");
            prompt.append(skillKnowledge);
        }

        return prompt.toString();
    }
}
```

**面试讲法**：「System Prompt 不是写死的，而是运行时动态组装的。参考了 Claude Code 的 System Prompt 设计。基础角色定义是固定的，但用户画像、今日饮食数据、相关知识模块都是动态注入的。这样每个用户看到的 Agent 行为是个性化的。」

---

### 4.8 Skill Loading — 按需加载知识模块

**Claude Code 原版（Python）：** s07 的 SKILL.md 按需加载

**FridgeAI 实现（Java）：**

```java
/**
 * 技能模块接口 — 类似 Claude Code 的 SKILL.md
 * 每个技能 = 一段领域知识，按需注入 System Prompt
 */
public interface Skill {
    String getName();
    String getGoalType();  // 关联的健康目标
    String getKnowledge(); // 返回知识文本
}

@Service
public class SkillService {

    private final Map<String, Skill> skills = new HashMap<>();

    @Autowired
    private List<Skill> skillBeans;

    @PostConstruct
    public void init() {
        for (Skill skill : skillBeans) {
            skills.put(skill.getGoalType(), skill);
        }
    }

    /**
     * 根据用户目标加载对应技能
     * 参考 Claude Code s07：按需注入，不是全量加载
     */
    public String loadRelevantSkills(String goalType) {
        if (goalType == null) return "";

        Skill skill = skills.get(goalType);
        if (skill != null) {
            return skill.getKnowledge();
        }
        return "";
    }
}

/**
 * 减脂技能 — 类似 Claude Code 的 SKILL.md 文件
 */
@Component
public class WeightLossSkill implements Skill {

    @Override
    public String getName() { return "减脂饮食指导"; }

    @Override
    public String getGoalType() { return "lose_fat"; }

    @Override
    public String getKnowledge() {
        return """
            ### 减脂饮食原则
            1. 热量缺口：每日摄入 < TDEE 300-500kcal
            2. 高蛋白：每公斤体重 1.6-2.2g 蛋白质，保护肌肉
            3. 低 GI 碳水：优先粗粮、薯类，避免血糖剧烈波动
            4. 蔬菜优先：每餐蔬菜占盘子的一半
            5. 少油少盐：烹饪方式优先蒸、煮、烤

            ### 减脂期推荐食材
            - 蛋白质：鸡胸肉、鱼虾、蛋白、豆腐、瘦牛肉
            - 碳水：糙米、燕麦、红薯、玉米、全麦面包
            - 蔬菜：西兰花、菠菜、黄瓜、番茄、生菜

            ### 减脂期避免
            - 高糖：奶茶、蛋糕、糖果、含糖饮料
            - 高油：炸鸡、薯条、油条、红烧肉
            - 高盐：腌制食品、方便面、腊肉
            """;
    }
}

/**
 * 增肌技能
 */
@Component
public class MuscleGainSkill implements Skill {

    @Override
    public String getName() { return "增肌饮食指导"; }

    @Override
    public String getGoalType() { return "gain_muscle"; }

    @Override
    public String getKnowledge() {
        return """
            ### 增肌饮食原则
            1. 热量盈余：每日摄入 > TDEE 200-500kcal
            2. 高蛋白：每公斤体重 1.8-2.5g 蛋白质
            3. 充足碳水：训练日碳水摄入 4-6g/kg 体重
            4. 训练后补充：训练后 30 分钟内摄入蛋白质 + 快碳

            ### 增肌期推荐食材
            - 蛋白质：鸡胸肉、牛肉、鸡蛋、乳清蛋白、三文鱼
            - 碳水：米饭、面条、土豆、香蕉、燕麦
            - 脂肪：牛油果、坚果、橄榄油
            """;
    }
}
```

---

### 4.9 Error Recovery — 错误恢复与重试

**Claude Code 原版（Python）：** s11 的 retry with backoff + fallback model + reactive compaction

**FridgeAI 实现（Java）：**

```java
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

    /**
     * 带重试的 API 调用
     * 参考 Claude Code s11：指数退避重试 + 响应式压缩
     */
    @Retryable(
        value = {ClaudeApiException.class},
        maxAttempts = 3,
        backoff = @Backoff(delay = 1000, multiplier = 2)  // 1s, 2s, 4s
    )
    public ClaudeResponse chat(String system, List<Message> messages,
                                List<ToolDefinition> tools) {
        Map<String, Object> body = buildRequestBody(system, messages, tools);

        Request request = new Request.Builder()
            .url(apiUrl + "/v1/messages")
            .addHeader("x-api-key", apiKey)
            .addHeader("anthropic-version", "2023-06-01")
            .addHeader("content-type", "application/json")
            .post(RequestBody.create(
                JsonUtil.toJson(body), MediaType.parse("application/json")))
            .build();

        try (Response response = httpClient.newCall(request).execute()) {
            String responseBody = response.body().string();

            // 处理限流错误（429）— 参考 s11 的指数退避
            if (response.code() == 429) {
                log.warn("Rate limited, will retry...");
                throw new ClaudeApiException("Rate limited", 429);
            }

            // 处理上下文过长错误 — 参考 s11 的 reactive compaction
            if (response.code() == 400 && responseBody.contains("prompt_too_long")) {
                log.warn("Prompt too long, triggering reactive compaction...");
                throw new PromptTooLongException("Context exceeded limit");
            }

            if (!response.isSuccessful()) {
                throw new ClaudeApiException("API error: " + responseBody, response.code());
            }

            return ClaudeResponse.fromJson(responseBody);

        } catch (IOException e) {
            throw new ClaudeApiException("Network error: " + e.getMessage(), 0);
        }
    }

    /**
     * 降级策略 — 参考 s11 的 fallback model
     * 主模型失败时切换到备用模型
     */
    @Recover
    public ClaudeResponse chatFallback(ClaudeApiException e, String system,
                                        List<Message> messages, List<ToolDefinition> tools) {
        log.warn("Primary model failed, falling back to backup model");

        // 切换到备用模型（如 DeepSeek）
        String backupModel = "deepseek-chat";
        String backupUrl = "https://api.deepseek.com/anthropic";

        // 用备用模型重试
        return chatWithModel(backupUrl, backupModel, system, messages, tools);
    }
}
```

---

### 4.10 Background Tasks — Kafka 异步处理

**Claude Code 原版（Python）：** s13 的 threaded execution + notification injection

**FridgeAI 实现（Java + Kafka）：**

```java
/**
 * 异步任务生产者
 * 参考 Claude Code s13：耗时任务不阻塞主对话
 */
@Service
public class TaskProducer {

    @Autowired
    private KafkaTemplate<String, String> kafkaTemplate;

    /**
     * 饮食记录后异步触发营养分析
     * 不阻塞用户操作，分析结果通过 SSE 推送
     */
    public void sendMealAnalysis(MealRecordEvent event) {
        kafkaTemplate.send("meal-logged", event.getUserId(),
            JsonUtil.toJson(event));
        log.info("Sent meal analysis task for user {}", event.getUserId());
    }

    /**
     * 体重记录后异步触发趋势分析
     */
    public void sendWeightAnalysis(WeightRecordEvent event) {
        kafkaTemplate.send("weight-logged", event.getUserId(),
            JsonUtil.toJson(event));
    }

    /**
     * 触发每周报告生成
     */
    public void sendWeeklyReport(String userId) {
        kafkaTemplate.send("weekly-report", userId,
            JsonUtil.toJson(Map.of("userId", userId, "type", "weekly")));
    }
}

/**
 * 异步任务消费者
 * 参考 Claude Code s13：后台执行 + 通知注入
 */
@Component
public class MealAnalysisConsumer {

    @Autowired
    private NutritionService nutritionService;

    @Autowired
    private SseEmitterManager sseManager;

    @KafkaListener(topics = "meal-logged", groupId = "fridgeai")
    public void onMealLogged(ConsumerRecord<String, String> record) {
        MealRecordEvent event = JsonUtil.fromJson(record.value(),
            MealRecordEvent.class);

        // 1. 计算营养成分
        NutritionSummary nutrition = nutritionService.calculate(event.getItems());

        // 2. 更新 Redis 每日统计
        nutritionService.updateDailyIntake(event.getUserId(), event.getDate(), nutrition);

        // 3. 检查是否超标，生成提醒
        DailyIntakeSummary daily = nutritionService.getDailySummary(
            event.getUserId(), event.getDate());
        if (daily.isOverTarget()) {
            // 通过 SSE 推送提醒
            sseManager.send(event.getUserId(), "nutrition-alert",
                "今日热量已超标 " + (daily.getTotalCalories() - daily.getTarget()) + " kcal");
        }

        // 4. 推送营养分析结果
        sseManager.send(event.getUserId(), "meal-analyzed",
            JsonUtil.toJson(nutrition));
    }
}
```

---

### 4.11 Cron Scheduler — 定时任务

**Claude Code 原版（Python）：** s14 的 cron daemon thread

**FridgeAI 实现（Java + Spring `@Scheduled`）：**

```java
@Component
public class ScheduledTasks {

    @Autowired
    private FridgeService fridgeService;

    @Autowired
    private TaskProducer taskProducer;

    @Autowired
    private SseEmitterManager sseManager;

    /**
     * 每天早上 8 点：临期食材提醒
     * 参考 Claude Code s14：定时触发
     */
    @Scheduled(cron = "0 0 8 * * *")
    public void checkExpiringIngredients() {
        List<FridgeItem> expiringItems = fridgeService.getExpiringItems(3); // 3天内过期
        for (FridgeItem item : expiringItems) {
            sseManager.send(item.getUserId(), "expiry-alert",
                String.format("您的 %s 将在 %s 过期，建议今天使用",
                    item.getIngredientName(), item.getExpireDate()));
        }
    }

    /**
     * 每天晚上 9 点：每日饮食复盘
     */
    @Scheduled(cron = "0 0 21 * * *")
    public void dailyDietReview() {
        // 触发每日复盘报告生成
        List<String> activeUsers = userService.getActiveUserIds();
        for (String userId : activeUsers) {
            taskProducer.sendDailyReview(userId);
        }
    }

    /**
     * 每周日晚上 8 点：生成周报告
     */
    @Scheduled(cron = "0 0 20 * * SUN")
    public void weeklyReport() {
        List<String> activeUsers = userService.getActiveUserIds();
        for (String userId : activeUsers) {
            taskProducer.sendWeeklyReport(userId);
        }
    }
}
```

---

### 4.12 架构模式总结 — 面试讲法

> **面试官**：你这个 Agent 的架构是怎么设计的？

> **你**：我参考了 Claude Code 的 Agent 架构，核心是 **Agent Loop + Tool Dispatch** 模式。Agent 循环是一个 while 循环，不断调用 LLM，如果 LLM 想用工具就执行工具、把结果喂回去，直到 LLM 给出最终回答。工具注册用的是策略模式，新增工具只需要实现 ToolHandler 接口，不用改循环代码。

> **面试官**：上下文太长怎么办？

> **你**：我实现了**四层压缩管道**，参考 Claude Code 的 Context Compact 设计。第一层压缩过大的工具结果，第二层截断过多的历史消息，第三层把旧的工具结果替换成占位符，第四层用 LLM 总结历史对话。这样 50 轮对话下来，关键信息不会丢。

> **面试官**：怎么记住用户的偏好？

> **你**：我设计了 **Memory 系统**，参考 Claude Code 的记忆机制。每次对话结束后，用 LLM 从对话中提取用户偏好，存到 MySQL，同时缓存到 Redis。下次对话时先从缓存加载，构建到 System Prompt 里。还会定期合并去重，避免记忆膨胀。

> **面试官**：这些设计模式你是怎么学到的？

> **你**：我研究了 Claude Code 的源码，它用 Python 实现了 20 个渐进式的 Agent 机制。我理解了它的设计思想后，用 Java（Spring Boot）重新实现了其中最核心的 10 个机制。这让我不仅会调 API，还理解了 Agent 工程的底层设计模式。

---

## 五、技术架构设计

### 5.1 整体架构

```
┌─────────────────────────────────────────────────────────┐
│                      前端 / 客户端                        │
│              Vue3 + Element Plus（Web 端）               │
└──────────────────────────┬──────────────────────────────┘
                           │ HTTP / WebSocket
┌──────────────────────────▼──────────────────────────────┐
│                   Java 后端（Spring Boot）                │
│                                                         │
│  ┌─────────────┐   ┌──────────────┐   ┌─────────────┐  │
│  │  用户 & 认证  │   │  冰箱食材管理  │   │  健康数据管理  │  │
│  │   Spring    │   │   CRUD API  │   │  体重/饮食日记 │  │
│  │  Security   │   │             │   │             │  │
│  └─────────────┘   └──────────────┘   └─────────────┘  │
│                                                         │
│  ┌──────────────────────────────────────────────────┐   │
│  │              Agent 编排层（Spring AI）             │   │
│  │  Orchestrator → Recipe / Nutrition / Memory /    │   │
│  │                  HealthTracker Agents             │   │
│  └──────────────────────────────────────────────────┘   │
└──────┬────────────┬─────────────┬──────────────┬────────┘
       │            │             │              │
┌──────▼──┐  ┌──────▼──┐  ┌──────▼──┐  ┌────────▼──────┐
│  MySQL  │  │  Redis  │  │  Kafka  │  │    Milvus     │
│用户/食谱  │  │会话缓存/  │  │消息异步化  │  │  食谱向量库   │
│健康数据  │  │偏好记忆   │  │推送/日志  │  │  RAG 检索    │
└─────────┘  └─────────┘  └─────────┘  └───────────────┘
```

### 5.2 中间件使用场景（面试高频考点）

#### MySQL 使用场景
- 用户表、食材库存表、食谱元数据表、饮食记录表、体重记录表
- 食谱标签多对多关系（`recipe_tag` 中间表）
- 事务保证：用户吃完一餐后，同时更新饮食记录和今日统计（原子操作）

#### Redis 使用场景

| 场景 | 数据结构 | Key 设计 | 说明 |
|------|---------|---------|------|
| 会话摘要缓存 | String | `session:summary:{userId}` | 注入 System Prompt 的历史摘要 |
| 今日营养统计 | Hash | `nutrition:daily:{userId}:{date}` | 热量/蛋白质/碳水实时累加 |
| 食谱热度排行 | Sorted Set | `recipe:hot:{date}` | 按点击/收藏数排序，推荐时加权 |
| 接口限流 | String + TTL | `rate:limit:{userId}` | 防止 Agent 调用 LLM API 频繁超限 |
| 用户偏好缓存 | Hash | `user:profile:{userId}` | 减少 MySQL 查询，TTL 1小时 |
| 临期食材预警 | ZSet | `fridge:expiry:{userId}` | Score 为过期时间戳，定时任务扫描 |

#### Kafka 使用场景

| Topic | 生产者 | 消费者 | 使用场景 |
|-------|-------|-------|---------|
| `meal-logged` | 饮食记录 API | Nutrition Agent | 餐食记录后异步触发营养分析 |
| `weight-logged` | 体重记录 API | HealthTracker Agent | 体重录入后异步生成趋势分析与建议 |
| `ingredient-expiring` | 定时任务 | 推送服务 / Orchestrator | 食材临期后推送提醒并优先推荐 |
| `recipe-recommend-log` | Recipe Agent | 数据分析服务 | 记录推荐日志用于后续优化 |

**为什么用 Kafka 而非同步调用？**  
LLM 调用延迟高（2-5秒），如果在用户记录餐食时同步等待营养分析完成，用户体验差。用 Kafka 解耦后，记录操作秒级返回，分析结果异步推送，符合互联网高并发系统的设计范式。

---

## 六、数据库设计

### 6.1 核心表结构

```sql
-- 用户表
CREATE TABLE user (
    id          BIGINT PRIMARY KEY AUTO_INCREMENT,
    username    VARCHAR(50) NOT NULL UNIQUE,
    email       VARCHAR(100) NOT NULL,
    created_at  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- 用户健康档案
CREATE TABLE user_health_profile (
    user_id         BIGINT PRIMARY KEY,
    goal            ENUM('lose_fat','gain_muscle','maintain') NOT NULL,
    daily_cal_target INT NOT NULL COMMENT '每日目标热量(kcal)',
    protein_target  INT COMMENT '蛋白质目标(g)',
    carb_target     INT COMMENT '碳水目标(g)',
    fat_target      INT COMMENT '脂肪目标(g)',
    height_cm       INT,
    weight_kg       DECIMAL(5,2),
    updated_at      DATETIME NOT NULL ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES user(id)
);

-- 采购记录表（每次买菜的记录）
CREATE TABLE grocery_purchase (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id         BIGINT NOT NULL,
    purchase_date   DATE NOT NULL COMMENT '采购日期',
    source          ENUM('receipt', 'photo', 'manual') NOT NULL COMMENT '录入方式',
    receipt_image   VARCHAR(500) COMMENT '小票图片路径',
    raw_text        TEXT COMMENT 'OCR原始识别结果',
    item_count      INT COMMENT '商品数量',
    total_amount    DECIMAL(10,2) COMMENT '总金额',
    created_at      DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_user_date (user_id, purchase_date),
    FOREIGN KEY (user_id) REFERENCES user(id)
) COMMENT '采购记录表，记录每次买菜';

-- 冰箱食材库存（核心表）
CREATE TABLE fridge_item (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id         BIGINT NOT NULL,
    ingredient_name VARCHAR(100) NOT NULL COMMENT '食材名称',
    quantity        DECIMAL(8,2) NOT NULL COMMENT '数量',
    unit            VARCHAR(20) NOT NULL COMMENT '单位（个/斤/克/盒/袋）',
    category        VARCHAR(50) COMMENT '分类（蔬菜/水果/肉类/乳制品/调味品）',
    purchase_date   DATE COMMENT '购买日期',
    expire_date     DATE COMMENT '过期日期',
    status          ENUM('active', 'consumed', 'expired') DEFAULT 'active',
    source_id       BIGINT COMMENT '关联的采购记录ID',
    created_at      DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_user_status (user_id, status),
    INDEX idx_expire (expire_date),
    INDEX idx_category (category),
    FOREIGN KEY (user_id) REFERENCES user(id),
    FOREIGN KEY (source_id) REFERENCES grocery_purchase(id)
) COMMENT '冰箱食材库存，支持过期提醒和分类管理';

-- 食材消耗记录
CREATE TABLE fridge_consumption (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    fridge_item_id  BIGINT NOT NULL COMMENT '关联的库存食材',
    quantity_used   DECIMAL(8,2) NOT NULL COMMENT '消耗数量',
    used_for        VARCHAR(200) COMMENT '用于做什么菜',
    meal_record_id  BIGINT COMMENT '关联的饮食记录',
    consumed_at     DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (fridge_item_id) REFERENCES fridge_item(id),
    FOREIGN KEY (meal_record_id) REFERENCES meal_record(id)
) COMMENT '食材消耗记录，追踪食材去向';

-- 食谱元数据（向量数据存 Milvus，结构化数据存 MySQL）
CREATE TABLE recipe (
    id              BIGINT PRIMARY KEY AUTO_INCREMENT,
    name            VARCHAR(200) NOT NULL,
    calories        INT NOT NULL COMMENT '热量(kcal)/份',
    protein         DECIMAL(6,2) COMMENT '蛋白质(g)',
    carbs           DECIMAL(6,2) COMMENT '碳水化合物(g)',
    fat             DECIMAL(6,2) COMMENT '脂肪(g)',
    cook_time_min   INT COMMENT '烹饪时长(分钟)',
    difficulty      TINYINT COMMENT '1-简单 2-中等 3-较难',
    ingredients     JSON COMMENT '所需食材列表',
    milvus_id       VARCHAR(50) COMMENT '对应 Milvus 向量 ID',
    INDEX idx_calories (calories)
) COMMENT '食谱元数据';

-- 饮食记录
CREATE TABLE meal_record (
    id          BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id     BIGINT NOT NULL,
    recipe_id   BIGINT,
    meal_type   ENUM('breakfast','lunch','dinner','snack') NOT NULL,
    dish_name   VARCHAR(200) COMMENT '菜品名称',
    calories    INT NOT NULL,
    protein     DECIMAL(6,2),
    carbs       DECIMAL(6,2),
    fat         DECIMAL(6,2),
    record_date DATE NOT NULL,
    created_at  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_user_date (user_id, record_date),
    FOREIGN KEY (user_id) REFERENCES user(id),
    FOREIGN KEY (recipe_id) REFERENCES recipe(id)
) COMMENT '饮食记录';

-- 体重记录
CREATE TABLE weight_record (
    id          BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id     BIGINT NOT NULL,
    weight_kg   DECIMAL(5,2) NOT NULL,
    body_fat_rate DECIMAL(4,1) COMMENT '体脂率(%)',
    record_date DATE NOT NULL,
    note        VARCHAR(200),
    INDEX idx_user_date (user_id, record_date),
    UNIQUE KEY uk_user_date (user_id, record_date),
    FOREIGN KEY (user_id) REFERENCES user(id)
) COMMENT '体重记录';
```

### 6.2 表关系说明

```
user (1) ──────┬──── (N) grocery_purchase    采购记录
               │
               ├──── (N) fridge_item         冰箱库存
               │         │
               │         └──── (N) fridge_consumption  消耗记录
               │
               ├──── (N) meal_record         饮食记录
               │         │
               │         └──── fridge_consumption.meal_record_id
               │
               ├──── (N) weight_record       体重记录
               │
               └──── (1) user_health_profile 健康档案

grocery_purchase (1) ──── (N) fridge_item.source_id  采购→入库

fridge_item (1) ──── (N) fridge_consumption   库存→消耗
```

**关键业务流程**：
1. **采购入库**：`grocery_purchase` → `fridge_item`（一次采购产生多条库存记录）
2. **做饭消耗**：`fridge_item` → `fridge_consumption`（扣减库存，记录去向）
3. **饮食记录**：`meal_record` ← → `fridge_consumption`（关联菜品和消耗的食材）

---

## 七、技术选型与选型理由

> **选型原则**：优先使用 Java 生态原生工具，在 LLM 层选择专为 Java 设计的框架，而非 Python 生态移植品。

| 层次 | 技术选型 | 选型理由 | 面试考点 |
|------|---------|---------|---------|
| **后端框架** | Spring Boot 3.x | Java 生态标配，熟悉度高，生态成熟 | Bean 生命周期、AOP、自动装配 |
| **LLM Agent 框架** | **Spring AI** | Spring 官方出品的 Java LLM 框架，支持 Function Calling、RAG、Multi-Agent，无需 Python | Advisor 机制、Tool 注解 |
| **LLM 服务** | Claude API / GPT-4o | Function Calling 能力强，支持 Structured Output | 模型选型 trade-off |
| **向量数据库** | **Milvus** | 生产级向量数据库，Spring AI 官方集成，支持 ANN 高性能检索 | 向量索引原理（HNSW/IVF） |
| **Embedding** | text-embedding-3-small | 性价比高，1536维，中英文效果好 | Embedding 原理 |
| **关系型数据库** | MySQL 8.0 | 熟悉，事务、索引优化是面试核心考点 | 索引/事务/慢查询优化 |
| **缓存** | Redis 7.x | 熟悉，丰富数据结构覆盖多场景 | 缓存穿透/击穿/雪崩 |
| **消息队列** | Kafka | 熟悉，高吞吐，异步解耦 LLM 调用 | 消息可靠性/消费者组 |
| **营养数据 API** | Edamam Nutrition API | 免费额度够用，数据规范，中英文食物均支持 | 外部 API 异常处理 |
| **前端** | Vue3 + Element Plus | 轻量上手快，聚焦后端逻辑 | （前端不是考点） |
| **容器化** | Docker Compose | 一键启动 MySQL/Redis/Kafka/Milvus，便于 Demo | 容器基础知识 |

### 为什么选 Spring AI 而非 LangChain4j？

| 维度 | Spring AI | LangChain4j |
|------|----------|-------------|
| 与 Spring 集成 | 原生，注解驱动，零配置 | 需手动集成 |
| Multi-Agent 支持 | 支持（1.0 GA 已正式发布） | 支持 |
| 社区与文档 | Spring 官方背书，文档完善 | 社区活跃但文档略薄 |
| 面试加分 | 说「用 Spring AI」面试官认可度高 | 相对小众 |

**结论**：Java 后端用 Spring AI，是当下最正确的选型，不需要引入 Python。

---

## 八、4 周开发计划

### Week 1：MVP 核心 + Agent 基础架构

**目标**：跑通「拍照入库 → 推荐食谱」的最小闭环，搭建 Agent 核心框架

- [ ] Spring Boot 项目骨架搭建（Spring Security 基础认证）
- [ ] **Agent Loop 核心循环**（参考 Claude Code s01）：`AgentService.agentLoop()`
- [ ] **ToolChain 工具注册中心**（参考 s02）：策略模式 + Spring IoC 自动发现
- [ ] MySQL 建表：user / user_health_profile / grocery_purchase / fridge_item / fridge_consumption / recipe / meal_record / weight_record
- [ ] **ReceiptScanTool**：拍小票 OCR 批量识别入库（核心亮点）
- [ ] **ListFridgeTool**：查看冰箱库存，支持分类筛选和临期查询
- [ ] 构建食谱知识库：整理 200+ 条食谱 JSON 数据
- [ ] 接入 Milvus，完成食谱 Embedding 入库
- [ ] RecipeSearchTool 实现：RAG 混合检索
- [ ] **Hook 系统**（参考 s04）：Spring AOP 实现日志和指标收集
- [ ] **交付物**：可通过 Postman 调用的小票识别 + 食谱推荐接口

---

### Week 2：营养闭环 + Memory + Context Compact

**目标**：让 Agent 记住用户，推荐考虑营养目标，支持长对话

- [ ] user_health_profile 表 + 健康目标设置 API
- [ ] NutritionTool：接入 Edamam API，计算每道菜营养数据
- [ ] MealLogTool + 饮食日记记录 API
- [ ] Redis 实现今日营养统计 Hash（`nutrition:daily:{userId}:{date}`）
- [ ] **Memory 系统**（参考 s09）：LLM 自动提取偏好 → MySQL + Redis 缓存
- [ ] **Context Compact**（参考 s08）：四层压缩管道，支持 50+ 轮对话
- [ ] **Dynamic System Prompt**（参考 s10）：运行时组装个性化 prompt
- [ ] **Skill Loading**（参考 s07）：减脂/增肌知识模块按需加载
- [ ] 推荐时联动今日剩余热量（核心亮点功能）
- [ ] **交付物**：完整营养计算 + 偏好记忆 + 长对话支持

---

### Week 3：体重追踪 + 异步化 + 错误恢复

**目标**：体重管理模块上线，引入 Kafka 异步架构和错误恢复

- [ ] weight_record 表 + 体重录入 API
- [ ] HealthTrackerTool：趋势分析 + 周期复盘建议生成
- [ ] **Kafka 异步处理**（参考 s13）：`meal-logged` / `weight-logged` Topic 异步触发分析
- [ ] **Cron Scheduler**（参考 s14）：每日饮食提醒、每周报告自动生成
- [ ] **Error Recovery**（参考 s11）：指数退避重试 + 模型降级策略
- [ ] Redis ZSet 实现临期食材预警
- [ ] SSE 推送：异步分析结果实时推送到前端
- [ ] Vue3 前端：对话界面 + 体重折线图 + 今日营养环形图
- [ ] **交付物**：完整的体重健康管理功能 + 异步架构 + 前端页面

---

### Week 4：打磨与准备秋招

**目标**：提升质量，准备面试材料

- [ ] 选做亮点：临期食材优先推荐 OR 一周食谱 + 采购清单
- [ ] 统一异常处理（全局 ExceptionHandler）
- [ ] 接口限流（Redis + Lua 脚本，防止 LLM API 超限）
- [ ] 单元测试 + 集成测试（覆盖核心 Agent Loop 和 ToolChain）
- [ ] Docker Compose 一键部署脚本（MySQL + Redis + Kafka + Milvus）
- [ ] 完善 GitHub README（架构图 + 功能截图 + 快速启动说明）
- [ ] 录制 3-5 分钟 Demo 视频
- [ ] **交付物**：可公开展示的完整项目 + Demo 视频

---

## 九、面试讲法与高频追问

### 9.1 项目介绍框架（STAR 变体，控制在 3 分钟内）

| 层次 | 内容 | 时长 |
|------|------|------|
| **痛点** | 「每天翻冰箱不知道吃什么，有健康目标又不知道该怎么吃，两者一直是割裂的」 | 30s |
| **解法** | 「我做了一个 Multi-Agent 系统，用 Spring AI 编排多个 Agent 协作。食材入库支持拍小票 OCR 批量识别，然后 RAG 检索个性化食谱，联动营养 API 和健康数据，形成采购→入库→推荐→记录→追踪的完整闭环」 | 60s |
| **技术决策** | 「选 Spring AI 是因为可以在 Java 生态内完整实现 Agent，不需要 Python；引入 Kafka 是因为 LLM 调用延迟高，异步化后用户操作秒级响应；食材入库设计了三种方式，拍小票是主力，因为小票信息最全、效率最高」 | 60s |
| **效果** | 「Demo 中，用户拍一张超市小票，Agent 批量识别所有商品并入库；做饭时自动扣减库存；推荐食谱时结合库存食材和今日热量缺口，Redis 缓存让偏好查询毫秒级返回」 | 30s |

---

### 9.2 高频追问与参考答案

**Q：Redis 在你的项目里怎么用的，为什么不直接查 MySQL？**

> 主要用在 4 个场景：今日营养统计用 Hash 结构做实时累加，避免每次都聚合查 meal_record 表；用户偏好用 Hash 缓存，TTL 1小时，读多写少场景性价比高；食谱热度排行用 Sorted Set，天然支持 TopN 查询；接口限流用 String + TTL 实现滑动窗口。直接查 MySQL 的问题是 LLM 每轮对话都要读用户偏好，高频场景下 MySQL 压力大且延迟高，Redis 毫秒级响应更合适。

**Q：Kafka 用在哪里，消费失败怎么处理？**

> 主要解耦 LLM 的高延迟调用——用户记餐后发 `meal-logged` 消息，Nutrition Agent 异步消费分析并推送结果，用户操作体验不受 LLM 延迟影响。失败处理：设置重试次数（3次），超出后发死信队列（DLQ），后台告警人工处理；幂等性通过 meal_record 的 unique key 保证，重复消费不会重复插入记录。

**Q：RAG 的检索效果如何保证，会不会推荐没有用户食材的菜？**

> 两层保证：第一层是检索时加食材关键词过滤，确保候选集里的菜至少包含用户的主食材；第二层是 Re-ranking，Top-K 候选交给 Recipe Agent，在 Prompt 里明确要求「只推荐能用用户现有食材做出的菜，如有缺少食材请说明」，LLM 做二次筛选。实测下来漏推的概率很低，偶发的错误推荐会在对话中被用户纠正，Agent 会记录进偏好记忆。

**Q：Multi-Agent 之间怎么通信，有什么坑？**

> 用 Spring AI 的 Agent 编排，Orchestrator 持有各 Sub-Agent 的引用，通过方法调用传递上下文，不是跨进程通信，所以不涉及序列化问题。主要的坑是上下文膨胀——多个 Agent 的中间结果都拼进上下文后，Token 消耗快速增长。解决方案是只传摘要而非原始输出，每个 Agent 返回结构化 JSON，Orchestrator 提取关键字段后再传给下一个 Agent。

**Q：食材入库为什么不用拍冰箱照片，而是拍小票？**

> 拍冰箱照片有四个问题：食材遮挡看不全、数量估不准、看不出保鲜期、拍一次就过时了。拍冰箱照片只适合一个场景——临时查询"现在能看到的东西能做什么菜"。真正的库存管理应该在**采购入库时**记录，小票信息最全（品名、数量、单价、日期），一次录入多个商品效率最高。所以设计了三种入库方式：拍小票（主力）、拍单品（菜市场场景）、自然语言输入（兜底）。这样库存数据是准确的，后续的过期提醒、库存不足提醒、消耗记录才有意义。

**Q：如果让你继续迭代，下一步做什么？**

> 优先级最高的是图像识别接入——用户拍冰箱照片自动识别食材，这能极大降低输入门槛，是产品体验的关键跃升。技术上可以调用 GPT-4o Vision 或 Claude 的多模态 API，后端不需要大改。其次是引入协作过滤，根据相似用户的选择优化推荐，目前纯 RAG 的推荐缺乏社区知识。

**Q：你提到参考了 Claude Code 的架构，具体参考了哪些？**

> 我研究了 Claude Code 的源码，它用 Python 实现了 20 个渐进式的 Agent 机制。我用 Java 重新实现了其中最核心的 10 个：
> 1. **Agent Loop**：核心的 while 循环，调 LLM → 执行工具 → 结果回传 → 继续循环
> 2. **Tool Dispatch**：策略模式的工具注册中心，新增工具不改循环代码
> 3. **Hook 系统**：用 Spring AOP 实现 PreToolUse/PostToolUse 拦截
> 4. **Context Compact**：四层压缩管道，50 轮对话不丢关键信息
> 5. **Memory 系统**：LLM 提取偏好 → MySQL 持久化 → Redis 缓存
> 6. **Dynamic System Prompt**：运行时根据用户画像动态组装
> 7. **Skill Loading**：按需加载减脂/增肌等知识模块
> 8. **Error Recovery**：指数退避重试 + 模型降级
> 9. **Background Tasks**：Kafka 异步处理耗时任务
> 10. **Cron Scheduler**：定时触发提醒和报告

> 这样做的好处是：我不只是会调 API，而是理解了 Agent 工程的底层设计模式，并且能用 Java 工程化的方式实现。

**Q：四层上下文压缩具体怎么工作的？**

> 第一层是 **tool_result_budget**，如果某个工具返回的结果太长（比如食谱搜索返回了 50 条），就截断并保存完整内容到文件；第二层是 **snip_compact**，如果消息总数超过 50 条，保留前 3 条和最近的 47 条；第三层是 **micro_compact**，把旧的工具结果替换成"[早期结果已压缩]"的占位符；第四层是 **compact_history**，如果总大小仍然超限，用 LLM 把历史对话总结成摘要。这四层是逐级递进的，大多数情况下前三层就够了。

**Q：Memory 系统和直接把用户信息放数据库有什么区别？**

> 核心区别是**自动提取**。传统做法是让用户填表单，我的方案是对话结束后用 LLM 自动从对话中提取偏好。比如用户说"我不吃辣"，系统自动识别并保存，下次推荐时就不会推荐辣的菜。还有**合并去重**机制，新偏好覆盖旧偏好，但保留未提及的旧信息。这样用户越用越懂他，不需要手动配置。

---

### 9.3 简历可直接使用的亮点描述

```
• 参考 Claude Code Agent 架构，使用 Java（Spring Boot）重新实现 Agent Loop、
  Tool Dispatch、Context Compact、Memory 等 10 个核心设计模式，
  构建生产级 Multi-Agent 饮食管理系统

• 设计食材入库三通道：拍小票 OCR 批量识别（主力）、拍单品识别（菜市场场景）、
  自然语言输入（兜底），实现采购→入库→消耗→过期的完整库存生命周期管理

• 实现四层上下文压缩管道（tool_result_budget → snip → micro → LLM summarize），
  支持 50+ 轮长对话不丢失关键信息，Token 消耗降低 60%

• 设计 Memory 子系统：LLM 自动从对话中提取用户偏好，MySQL 持久化 + Redis 缓存，
  实现跨会话个性化推荐，用户无需重复描述饮食偏好

• 基于策略模式实现 ToolChain 工具注册中心，新增工具只需实现 ToolHandler 接口；
  通过 Spring AOP 实现 Hook 系统，日志/指标/安全校验零侵入业务代码

• 引入 Kafka 异步解耦 LLM 调用链，餐食记录接口响应从 3s 降至 <100ms，
  分析结果通过 SSE 异步推送；Redis 多数据结构覆盖缓存、统计、限流等场景
```

---

> **注意事项**：本项目建议在面试前确保可完整运行 Demo，能实时演示「输入食材 → 推荐食谱 → 记录餐食 → 今日营养摘要」的核心流程。面试官最看重的不是功能多，而是你能清楚说出每个技术决策背后的 trade-off。

---

## 附录：Claude Code Lesson → FridgeAI 实现速查表

> 快速参考：每个 Claude Code 的设计模式在 FridgeAI 中的具体实现位置

| Lesson | 核心思想 | FridgeAI 实现类 | 关键方法 |
|--------|---------|----------------|---------|
| s01 Agent Loop | while tool_use 循环 | `AgentService` | `agentLoop()` |
| s02 Tool Dispatch | TOOL_HANDLERS 分发 | `ToolChain` | `execute()`, `register()` |
| s04 Hooks | PreToolUse/PostToolUse | `ToolExecutionAspect` | `@Before`, `@AfterReturning` |
| s05 TodoWrite | 先规划再执行 | `PlanService` | `generateWeeklyPlan()` |
| s06 Subagent | 上下文隔离 | `SubAgentService` | `spawn()` |
| s07 Skill Loading | 按需加载知识 | `SkillService` | `loadRelevantSkills()` |
| s08 Context Compact | 四层压缩 | `CompactService` | `compactIfNeeded()` |
| s09 Memory | 选择/提取/合并 | `MemoryService` | `loadMemory()`, `extractAndSave()` |
| s10 System Prompt | 动态组装 | `SystemPromptBuilder` | `build()` |
| s11 Error Recovery | 重试+降级 | `ClaudeClient` | `@Retryable`, `@Recover` |
| s13 Background Tasks | 异步+通知 | `TaskProducer` / `MealAnalysisConsumer` | Kafka 生产/消费 |
| s14 Cron Scheduler | 定时触发 | `ScheduledTasks` | `@Scheduled` |

---

## 附录：项目文件结构与设计模式对应

```
com.fridgeai/
├── agent/                          ← Agent 核心架构
│   ├── AgentService.java           ← s01 Agent Loop
│   ├── ClaudeClient.java           ← s11 Error Recovery
│   ├── ToolChain.java              ← s02 Tool Dispatch
│   ├── ToolHandler.java            ← s02 工具接口
│   ├── ToolDefinition.java         ← s02 工具定义
│   └── model/                      ← 消息模型
│       ├── Message.java
│       ├── ClaudeResponse.java
│       └── ToolResult.java
├── tools/                          ← s02 工具实现
│   ├── ReceiptScanTool.java        ← 拍小票 OCR 批量入库（核心亮点）
│   ├── SingleItemScanTool.java     ← 拍单品识别入库
│   ├── ListFridgeTool.java         ← 查看冰箱库存
│   ├── ConsumeIngredientTool.java  ← 做饭消耗库存
│   ├── RecipeSearchTool.java       ← RAG 食谱检索
│   ├── NutritionTool.java          ← 营养计算
│   ├── MealLogTool.java            ← 饮食记录
│   ├── WeightLogTool.java          ← 体重记录
│   └── MemoryTool.java             ← 记忆操作
├── service/                        ← 业务服务
│   ├── FridgeService.java          ← 冰箱库存管理（入库/消耗/查询）
│   ├── RecipeService.java
│   ├── NutritionService.java
│   ├── MealRecordService.java
│   ├── MemoryService.java          ← s09 Memory
│   ├── CompactService.java         ← s08 Context Compact
│   ├── SkillService.java           ← s07 Skill Loading
│   └── SystemPromptBuilder.java    ← s10 System Prompt
├── aspect/                         ← s04 Hooks
│   └── ToolExecutionAspect.java
├── cache/                          ← Redis 缓存
│   └── CacheService.java
├── mq/                             ← s13 Background Tasks
│   ├── TaskProducer.java
│   ├── MealAnalysisConsumer.java
│   └── WeightAnalysisConsumer.java
├── scheduler/                      ← s14 Cron Scheduler
│   └── ScheduledTasks.java
├── entity/                         ← 数据库实体
│   ├── User.java
│   ├── UserProfile.java
│   ├── GroceryPurchase.java        ← 采购记录
│   ├── FridgeItem.java             ← 冰箱库存
│   ├── FridgeConsumption.java      ← 消耗记录
│   ├── Recipe.java
│   ├── MealRecord.java
│   └── WeightRecord.java
├── mapper/                         ← MyBatis Mapper
│   ├── GroceryPurchaseMapper.java
│   ├── FridgeItemMapper.java
│   ├── FridgeConsumptionMapper.java
│   ├── RecipeMapper.java
│   ├── MealRecordMapper.java
│   └── WeightRecordMapper.java
├── controller/                     ← REST API
│   ├── AgentController.java
│   ├── FridgeController.java
│   └── HealthController.java
└── config/                         ← 配置
    ├── ClaudeConfig.java
    ├── RedisConfig.java
    └── KafkaConfig.java
```

