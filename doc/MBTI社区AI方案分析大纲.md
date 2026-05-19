# MBTI社区AI功能完整方案分析

## 1. 背景与目标

你已经有一个“16型人格 MBTI 社区网站”，希望在现有社区能力上增加 AI 功能。核心想法是：

- AI 首次与用户交互时询问或确认用户 MBTI。
- 如果用户资料中已经有 MBTI，则直接读取，不重复询问。
- AI 根据用户 MBTI 自动调整回复语气、表达结构和建议风格。
- AI 基于本地 MBTI 知识库进行 RAG 检索增强，而不是只靠大模型自由发挥。
- AI 可以服务于社区里的发帖、评论、私聊、人格分析、关系建议等场景。

当前 `yu-ai-agent` 项目中已经实现了和该功能高度相似的能力，包括：

- 本地 Markdown 知识库加载。
- 本地向量库 RAG 检索。
- Query Rewrite 查询改写。
- 文档元数据过滤。
- 多轮会话记忆。
- 动态模型调用。
- SSE 流式响应。
- Advisor 请求治理。
- 工具调用与 MCP 扩展。

因此，MBTI 社区 AI 功能不需要从零开始设计，可以在当前项目技术实现基础上演进。

## 2. 目标功能定义

### 2.1 核心功能

#### 2.1.1 MBTI 首次识别

当用户第一次使用 AI 功能时，系统需要判断用户是否已有 MBTI 信息。

如果已有：

```text
用户资料中存在 mbti = INFP
AI 直接进入 INFP 个性化回复模式
```

如果没有：

```text
AI 先询问：为了让我用更适合你的方式回复，你可以告诉我你的 MBTI 吗？例如 INFP、ENTJ。如果不确定，也可以选择“不知道”。
```

#### 2.1.2 MBTI 个性化回复

AI 根据用户 MBTI 调整：

- 回复语气。
- 建议结构。
- 表达方式。
- 共情程度。
- 逻辑拆解程度。
- 行动建议密度。

示例：

```text
INFP 用户：更温和、共情、尊重感受，先安抚再建议。
ENTJ 用户：更直接、目标导向、结构化，优先给方案和行动步骤。
INTP 用户：更理性、分析型，强调逻辑和原因。
ESFJ 用户：更温暖、关系导向，重视他人感受与互动方式。
```

#### 2.1.3 本地 MBTI RAG 知识库

将 16 种人格对应的沟通风格、典型困扰、关系建议、职场建议等内容整理成本地 Markdown 文档，并向量化后供 AI 检索。

目标不是让 AI “凭感觉模仿 MBTI”，而是：

```text
用户问题 + 用户 MBTI + 本地 MBTI 知识库检索结果 + 会话记忆 -> 个性化 AI 回复
```

#### 2.1.4 社区场景扩展

该能力可用于：

- AI 私聊助手。
- AI 发帖建议。
- AI 评论润色。
- AI 人格分析报告。
- AI 关系沟通建议。
- AI 职场沟通建议。
- AI 社区内容总结。

## 3. 当前项目可复用技术实现

### 3.1 本地 RAG 知识库能力

当前项目已经有完整的本地 RAG 链路。

相关代码：

- 文档加载与元数据注入：[LoveAppDocumentLoader.java](D:/AiAgent/bac_Code/yu-ai-agent/src/main/java/com/song/yuaiagent/rag/LoveAppDocumentLoader.java)
- 本地向量库初始化：[LoveAppVectorStoreConfig.java](D:/AiAgent/bac_Code/yu-ai-agent/src/main/java/com/song/yuaiagent/rag/config/LoveAppVectorStoreConfig.java)
- Query Rewrite：[QueryRewrite.java](D:/AiAgent/bac_Code/yu-ai-agent/src/main/java/com/song/yuaiagent/rag/QueryRewrite.java)
- RAG 问答入口：[LoveApp.java](D:/AiAgent/bac_Code/yu-ai-agent/src/main/java/com/song/yuaiagent/app/LoveApp.java)
- 自定义检索过滤：[LoveAppRagCustomAdvisorFactory.java](D:/AiAgent/bac_Code/yu-ai-agent/src/main/java/com/song/yuaiagent/rag/LoveAppRagCustomAdvisorFactory.java)

当前项目的实现思路：

```text
classpath*:document/*.md
  -> MarkdownDocumentReader 解析
  -> 添加 filename/status 元数据
  -> KeywordMetadataEnricher 自动补充关键词
  -> SimpleVectorStore.add()
  -> QuestionAnswerAdvisor 或 RetrievalAugmentationAdvisor 检索增强
```

迁移到 MBTI 社区后，应改造成：

```text
classpath*:document/mbti/*.md
  -> MarkdownDocumentReader 解析
  -> 添加 mbti/scene/tone/filename 元数据
  -> KeywordMetadataEnricher 自动补充关键词
  -> VectorStore.add()
  -> 按 mbti + scene 过滤检索
  -> 生成个性化回答
```

### 3.2 文档元数据过滤能力

当前项目中已经通过 `FilterExpressionBuilder` 实现按文档元数据过滤。

相关代码：

- [LoveAppRagCustomAdvisorFactory.java](D:/AiAgent/bac_Code/yu-ai-agent/src/main/java/com/song/yuaiagent/rag/LoveAppRagCustomAdvisorFactory.java)

当前项目逻辑类似：

```java
Filter.Expression expression = new FilterExpressionBuilder()
        .eq("status", status)
        .build();
```

MBTI 社区中可以改造成：

```java
Filter.Expression expression = new FilterExpressionBuilder()
        .eq("mbti", mbti)
        .build();
```

如果要进一步结合场景：

```java
Filter.Expression expression = new FilterExpressionBuilder()
        .and(
                new FilterExpressionBuilder().eq("mbti", mbti).build(),
                new FilterExpressionBuilder().eq("scene", scene).build()
        );
```

最终效果：

```text
INFP 用户提问“我不知道怎么回朋友消息”
  -> 只检索 INFP 相关知识
  -> 如果识别出场景是“社交沟通”
  -> 进一步检索 INFP + 社交沟通知识
```

### 3.3 Query Rewrite 能力

当前项目中已经使用 Spring AI 的 `RewriteQueryTransformer` 做查询改写。

相关代码：

- [QueryRewrite.java](D:/AiAgent/bac_Code/yu-ai-agent/src/main/java/com/song/yuaiagent/rag/QueryRewrite.java)

当前作用：

```text
用户原始问题 -> 改写成更适合向量检索的问题
```

在 MBTI 场景中尤其有价值，因为用户提问往往很口语化。

示例：

```text
用户输入：我是 INFP，最近和朋友聊天总觉得累，咋办？
Query Rewrite 后：INFP 用户在社交沟通中感到疲惫时如何调整边界和表达方式？
```

这样可以提升本地知识库命中率。

### 3.4 多轮会话记忆能力

当前项目已经实现数据库会话记忆。

相关代码：

- [DatabaseChatMemory.java](D:/AiAgent/bac_Code/yu-ai-agent/src/main/java/com/song/yuaiagent/Memory/DatabaseChatMemory.java)
- [ChatMessage.java](D:/AiAgent/bac_Code/yu-ai-agent/src/main/java/com/song/yuaiagent/domain/ChatMessage.java)
- [ChatMessageRepository.java](D:/AiAgent/bac_Code/yu-ai-agent/src/main/java/com/song/yuaiagent/Repository/ChatMessageRepository.java)
- [ChatMessageMapper.java](D:/AiAgent/bac_Code/yu-ai-agent/src/main/java/com/song/yuaiagent/Mapper/ChatMessageMapper.java)
- [MessageConvertor.java](D:/AiAgent/bac_Code/yu-ai-agent/src/main/java/com/song/yuaiagent/Convertor/MessageConvertor.java)

当前项目基于 `conversationId` 保存聊天上下文，并限制读取最近 N 条消息。

MBTI 社区应拆成两类记忆：

```text
短期记忆：当前对话上下文，使用 conversationId。
长期画像：用户 MBTI、偏好语气、历史偏好，使用 userId。
```

原因是：

- `conversationId` 适合短期对话。
- `userId` 适合长期用户画像。
- MBTI 不应该每次从历史聊天中解析，应该存到用户画像表。

### 3.5 动态 System Prompt 能力

当前项目中 `LoveApp` 和 `ChatService` 使用固定 System Prompt。

相关代码：

- [LoveApp.java](D:/AiAgent/bac_Code/yu-ai-agent/src/main/java/com/song/yuaiagent/app/LoveApp.java)
- [ChatService.java](D:/AiAgent/bac_Code/yu-ai-agent/src/main/java/com/song/yuaiagent/Service/ChatService.java)

MBTI 社区需要将固定 Prompt 改造成动态 Prompt：

```text
基础角色 Prompt
+ 用户 MBTI
+ 当前场景
+ 回答风格要求
+ 安全边界
+ RAG 上下文
```

动态 Prompt 是实现“AI 根据 MBTI 改变语气”的关键。

### 3.6 SSE 流式响应能力

当前项目已经提供 SSE 流式接口。

相关代码：

- Flux 流式响应：[LoveApp.java](D:/AiAgent/bac_Code/yu-ai-agent/src/main/java/com/song/yuaiagent/app/LoveApp.java)
- SseEmitter 接口：[AIController.java](D:/AiAgent/bac_Code/yu-ai-agent/src/main/java/com/song/yuaiagent/controller/AIController.java)

MBTI 社区中可用于：

- AI 私聊实时打字。
- AI 发帖建议实时生成。
- AI 评论润色实时返回。
- AI 人格报告逐步生成。

### 3.7 Advisor 治理能力

当前项目已有一组 AI 请求治理 Advisor。

相关代码：

- 敏感词拦截：[SensitiveWordAdvisor.java](D:/AiAgent/bac_Code/yu-ai-agent/src/main/java/com/song/yuaiagent/advisor/SensitiveWordAdvisor.java)
- 请求日志：[MyLoggerAdvisor.java](D:/AiAgent/bac_Code/yu-ai-agent/src/main/java/com/song/yuaiagent/advisor/MyLoggerAdvisor.java)
- Redis 限流：[RedissonRateLimitAdvisor.java](D:/AiAgent/bac_Code/yu-ai-agent/src/main/java/com/song/yuaiagent/advisor/RedissonRateLimitAdvisor.java)
- Advisor 链路编排：[ChatService.java](D:/AiAgent/bac_Code/yu-ai-agent/src/main/java/com/song/yuaiagent/Service/ChatService.java)

MBTI 社区上线后，这部分非常重要。建议保留并扩展为：

```text
AI 请求进入
  -> 登录态校验
  -> 用户限流
  -> 敏感内容检测
  -> 日志记录
  -> 读取用户画像
  -> RAG 检索
  -> 模型生成
  -> 结果审计或后处理
```

## 4. 推荐总体架构

### 4.1 架构图

```mermaid
flowchart TD
    A["用户在MBTI社区发起AI请求"] --> B["MbtiAiController"]
    B --> C["MbtiAiService"]
    C --> D["UserProfileService读取MBTI画像"]
    D --> E{"是否已有MBTI"}
    E -- "没有" --> F["返回MBTI询问引导"]
    E -- "已有" --> G["QueryRewrite改写问题"]
    G --> H["MbtiRagAdvisorFactory构建检索器"]
    H --> I["VectorStore按mbti/scene过滤检索"]
    I --> J["MbtiPromptBuilder生成动态Prompt"]
    J --> K["ChatClient调用大模型"]
    K --> L["DatabaseChatMemory保存上下文"]
    L --> M["普通响应或SSE流式响应"]
```

### 4.2 推荐模块划分

建议在真实 MBTI 社区项目中新增以下模块：

```text
com.xxx.mbti.ai
  controller
    MbtiAiController.java
  service
    MbtiAiService.java
    UserProfileService.java
  rag
    MbtiDocumentLoader.java
    MbtiVectorStoreConfig.java
    MbtiRagAdvisorFactory.java
    MbtiQueryRewrite.java
  prompt
    MbtiPromptBuilder.java
  memory
    DatabaseChatMemory.java
  domain
    UserProfile.java
    MbtiAiReport.java
  advisor
    SensitiveWordAdvisor.java
    RedissonRateLimitAdvisor.java
    MyLoggerAdvisor.java
```

如果真实社区项目不是 Spring Boot 后端，也可以将这套 AI 能力独立成一个 AI 服务：

```text
MBTI社区主站
  -> HTTP/SSE 调用
MBTI AI 服务
  -> Spring Boot + Spring AI + RAG + 用户画像
```

这种拆分更适合后期扩展。

## 5. 本地 MBTI RAG 知识库设计

### 5.1 目录结构

推荐目录：

```text
src/main/resources/document/mbti/
  INFP-沟通风格.md
  INFP-亲密关系.md
  INFP-职场建议.md
  INFP-情绪调节.md
  ENTJ-沟通风格.md
  ENTJ-亲密关系.md
  ENTJ-职场建议.md
  ENTJ-情绪调节.md
  ...
```

不建议只创建 16 个大文件：

```text
INFP.md
ENTJ.md
```

原因是大文件会降低检索粒度。按人格 + 场景拆分后，RAG 更容易命中具体片段。

### 5.2 文件命名规则

建议统一格式：

```text
{MBTI}-{场景}.md
```

示例：

```text
INFP-社交沟通.md
INTJ-职场协作.md
ESFJ-亲密关系.md
ENTP-观点表达.md
```

可解析出：

```text
mbti = INFP
scene = 社交沟通
```

### 5.3 文档内容模板

```markdown
# INFP 社交沟通建议

## 人格沟通特点
INFP 类型用户通常重视真实感受、价值一致性和被理解感。

## 适合的回复语气
- 温和
- 共情
- 避免命令式表达
- 多使用选择型建议

## 常见困扰
- 容易在社交中过度消耗
- 不喜欢强迫性表达
- 面对冲突时可能倾向回避

## 建议策略
- 先确认自己的感受
- 使用“我感到...”表达方式
- 给自己设置社交边界

## 示例回答
如果你最近觉得聊天很累，可以先允许自己暂停一下。你不需要马上回应所有消息，可以用温和但明确的方式告诉对方：“我今天有点累，晚点认真回你。”
```

### 5.4 元数据设计

每个文档进入向量库时建议注入：

```text
filename: INFP-社交沟通.md
mbti: INFP
scene: 社交沟通
tone: 温和共情
source: local
```

后续可以支持：

```text
version: v1
author: admin
updatedAt: 2026-05-16
```

## 6. 核心代码设计

以下代码是方案级示例，真实落地时可以参考当前项目写法改造。

### 6.1 MBTI 文档加载器

当前项目参考：

- [LoveAppDocumentLoader.java](D:/AiAgent/bac_Code/yu-ai-agent/src/main/java/com/song/yuaiagent/rag/LoveAppDocumentLoader.java)

建议新增：

```java
@Component
@RequiredArgsConstructor
public class MbtiDocumentLoader {

    private final ResourcePatternResolver resourcePatternResolver;

    public List<Document> loadDocuments() {
        List<Document> documents = new ArrayList<>();

        try {
            Resource[] resources = resourcePatternResolver.getResources("classpath*:document/mbti/*.md");
            for (Resource resource : resources) {
                String filename = resource.getFilename();
                MbtiFileMeta meta = parseFilename(filename);

                MarkdownDocumentReaderConfig config = MarkdownDocumentReaderConfig.builder()
                        .withHorizontalRuleCreateDocument(true)
                        .withIncludeCodeBlock(false)
                        .withIncludeBlockquote(false)
                        .withAdditionalMetadata("filename", filename)
                        .withAdditionalMetadata("mbti", meta.mbti())
                        .withAdditionalMetadata("scene", meta.scene())
                        .build();

                MarkdownDocumentReader reader = new MarkdownDocumentReader(resource, config);
                documents.addAll(reader.get());
            }
        } catch (IOException e) {
            throw new RuntimeException("加载MBTI知识库失败", e);
        }

        return documents;
    }

    private MbtiFileMeta parseFilename(String filename) {
        String name = filename.replace(".md", "");
        String[] parts = name.split("-", 2);
        if (parts.length != 2) {
            throw new IllegalArgumentException("MBTI知识库文件名格式错误：" + filename);
        }
        return new MbtiFileMeta(parts[0].toUpperCase(), parts[1]);
    }

    private record MbtiFileMeta(String mbti, String scene) {
    }
}
```

### 6.2 MBTI 向量库配置

当前项目参考：

- [LoveAppVectorStoreConfig.java](D:/AiAgent/bac_Code/yu-ai-agent/src/main/java/com/song/yuaiagent/rag/config/LoveAppVectorStoreConfig.java)

建议新增：

```java
@Configuration
@RequiredArgsConstructor
public class MbtiVectorStoreConfig {

    private final MbtiDocumentLoader mbtiDocumentLoader;
    private final MyKeywordEnricher myKeywordEnricher;

    @Bean
    VectorStore mbtiVectorStore(EmbeddingModel dashscopeEmbeddingModel) {
        SimpleVectorStore vectorStore = SimpleVectorStore.builder(dashscopeEmbeddingModel).build();
        List<Document> documents = mbtiDocumentLoader.loadDocuments();
        List<Document> enrichedDocuments = myKeywordEnricher.enrichDocuments(documents);
        vectorStore.add(enrichedDocuments);
        return vectorStore;
    }
}
```

### 6.3 MBTI RAG Advisor 工厂

当前项目参考：

- [LoveAppRagCustomAdvisorFactory.java](D:/AiAgent/bac_Code/yu-ai-agent/src/main/java/com/song/yuaiagent/rag/LoveAppRagCustomAdvisorFactory.java)

建议新增：

```java
public class MbtiRagAdvisorFactory {

    public static Advisor create(VectorStore vectorStore, String mbti, String scene) {
        FilterExpressionBuilder builder = new FilterExpressionBuilder();

        Filter.Expression expression;
        if (scene == null || scene.isBlank()) {
            expression = builder.eq("mbti", mbti).build();
        } else {
            expression = builder.and(
                    builder.eq("mbti", mbti),
                    builder.eq("scene", scene)
            ).build();
        }

        DocumentRetriever retriever = VectorStoreDocumentRetriever.builder()
                .vectorStore(vectorStore)
                .filterExpression(expression)
                .similarityThreshold(0.5)
                .topK(5)
                .build();

        return RetrievalAugmentationAdvisor.builder()
                .documentRetriever(retriever)
                .build();
    }
}
```

### 6.4 动态 Prompt 构建器

当前项目参考：

- [LoveApp.java](D:/AiAgent/bac_Code/yu-ai-agent/src/main/java/com/song/yuaiagent/app/LoveApp.java)
- [ChatService.java](D:/AiAgent/bac_Code/yu-ai-agent/src/main/java/com/song/yuaiagent/Service/ChatService.java)

建议新增：

```java
@Component
public class MbtiPromptBuilder {

    public String build(String mbti, String scene) {
        return """
                你是一个16型人格MBTI社区的AI助手。

                当前用户的MBTI是：%s。
                当前场景是：%s。

                回复要求：
                1. 根据用户MBTI调整表达方式，但不要把MBTI当成绝对标签。
                2. 回答时要结合知识库内容和用户当前问题。
                3. 不要说“你一定是怎样的人”，应使用“你可能更倾向于...”。
                4. 给出具体、可执行的建议。
                5. 保持尊重、友好、非评判的社区氛围。
                6. 如果问题涉及心理危机、伤害自己或他人，应建议寻求现实中的专业帮助。
                """.formatted(mbti, scene == null ? "通用咨询" : scene);
    }
}
```

### 6.5 用户画像服务

建议新增长期用户画像能力，不要只依赖会话记忆。

```java
@Service
@RequiredArgsConstructor
public class UserProfileService {

    private final UserProfileRepository userProfileRepository;

    public Optional<String> getMbti(Long userId) {
        return userProfileRepository.findByUserId(userId)
                .map(UserProfile::getMbti);
    }

    public void saveMbti(Long userId, String mbti) {
        validateMbti(mbti);
        UserProfile profile = userProfileRepository.findByUserId(userId)
                .orElseGet(() -> new UserProfile(userId));
        profile.setMbti(mbti.toUpperCase());
        userProfileRepository.save(profile);
    }

    private void validateMbti(String mbti) {
        Set<String> allowed = Set.of(
                "INTJ", "INTP", "ENTJ", "ENTP",
                "INFJ", "INFP", "ENFJ", "ENFP",
                "ISTJ", "ISFJ", "ESTJ", "ESFJ",
                "ISTP", "ISFP", "ESTP", "ESFP"
        );
        if (!allowed.contains(mbti.toUpperCase())) {
            throw new IllegalArgumentException("非法MBTI类型：" + mbti);
        }
    }
}
```

### 6.6 MBTI AI Service

当前项目参考：

- [LoveApp.java](D:/AiAgent/bac_Code/yu-ai-agent/src/main/java/com/song/yuaiagent/app/LoveApp.java)
- [ChatService.java](D:/AiAgent/bac_Code/yu-ai-agent/src/main/java/com/song/yuaiagent/Service/ChatService.java)

建议新增：

```java
@Service
@RequiredArgsConstructor
public class MbtiAiService {

    private final ChatClient chatClient;
    private final VectorStore mbtiVectorStore;
    private final QueryRewrite queryRewrite;
    private final UserProfileService userProfileService;
    private final MbtiPromptBuilder promptBuilder;

    public String chat(Long userId, String conversationId, String message, String scene) {
        Optional<String> mbtiOptional = userProfileService.getMbti(userId);

        if (mbtiOptional.isEmpty()) {
            return "为了让我用更适合你的方式回复，你可以告诉我你的MBTI吗？例如 INFP、ENTJ。如果不确定，也可以先选择“不知道”。";
        }

        String mbti = mbtiOptional.get();
        String rewrittenMessage = queryRewrite.doQueryRewrite(message);
        Advisor ragAdvisor = MbtiRagAdvisorFactory.create(mbtiVectorStore, mbti, scene);

        ChatResponse response = chatClient.prompt()
                .system(promptBuilder.build(mbti, scene))
                .user(rewrittenMessage)
                .advisors(advisor -> advisor.param(ChatMemory.CONVERSATION_ID, conversationId))
                .advisors(ragAdvisor)
                .call()
                .chatResponse();

        return response.getResult().getOutput().getText();
    }
}
```

### 6.7 SSE 流式接口

当前项目参考：

- [AIController.java](D:/AiAgent/bac_Code/yu-ai-agent/src/main/java/com/song/yuaiagent/controller/AIController.java)
- [LoveApp.java](D:/AiAgent/bac_Code/yu-ai-agent/src/main/java/com/song/yuaiagent/app/LoveApp.java)

建议接口：

```java
@RestController
@RequestMapping("/ai/mbti")
@RequiredArgsConstructor
public class MbtiAiController {

    private final MbtiAiService mbtiAiService;

    @GetMapping("/chat")
    public ApiResponse<String> chat(Long userId, String conversationId, String message, String scene) {
        return ApiResponse.success(mbtiAiService.chat(userId, conversationId, message, scene));
    }

    @GetMapping(value = "/chat/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> chatStream(Long userId, String conversationId, String message, String scene) {
        return mbtiAiService.chatStream(userId, conversationId, message, scene);
    }
}
```

## 7. 数据库设计

### 7.1 用户画像表

```sql
CREATE TABLE user_profile (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    mbti VARCHAR(8) NULL,
    preferred_tone VARCHAR(64) NULL,
    ai_style VARCHAR(64) NULL,
    created_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_user_id (user_id),
    KEY idx_mbti (mbti)
);
```

字段说明：

| 字段 | 说明 |
| --- | --- |
| user_id | 社区用户 ID |
| mbti | 用户 MBTI 类型 |
| preferred_tone | 用户偏好的 AI 语气 |
| ai_style | 用户选择的 AI 回复风格 |
| created_time | 创建时间 |
| updated_time | 更新时间 |

### 7.2 AI 会话表

当前项目已有类似实现：

- [ChatMessage.java](D:/AiAgent/bac_Code/yu-ai-agent/src/main/java/com/song/yuaiagent/domain/ChatMessage.java)
- [DatabaseChatMemory.java](D:/AiAgent/bac_Code/yu-ai-agent/src/main/java/com/song/yuaiagent/Memory/DatabaseChatMemory.java)

建议字段：

```sql
CREATE TABLE ai_chat_message (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    conversation_id VARCHAR(128) NOT NULL,
    user_id BIGINT NOT NULL,
    message_type VARCHAR(32) NOT NULL,
    content TEXT NOT NULL,
    created_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    KEY idx_conversation_id (conversation_id),
    KEY idx_user_id (user_id)
);
```

### 7.3 AI 请求日志表

可选，用于排查问题和统计成本。

```sql
CREATE TABLE ai_request_log (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    conversation_id VARCHAR(128) NOT NULL,
    mbti VARCHAR(8) NULL,
    scene VARCHAR(64) NULL,
    request_text TEXT NOT NULL,
    response_text MEDIUMTEXT NULL,
    model_name VARCHAR(64) NULL,
    success TINYINT NOT NULL DEFAULT 1,
    error_message TEXT NULL,
    created_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    KEY idx_user_id (user_id),
    KEY idx_mbti (mbti),
    KEY idx_created_time (created_time)
);
```

## 8. API 设计

### 8.1 保存用户 MBTI

```http
POST /api/user/profile/mbti
Content-Type: application/json
```

请求：

```json
{
  "userId": 10001,
  "mbti": "INFP"
}
```

响应：

```json
{
  "code": 0,
  "message": "ok",
  "data": true
}
```

### 8.2 MBTI AI 普通对话

```http
POST /api/ai/mbti/chat
Content-Type: application/json
```

请求：

```json
{
  "userId": 10001,
  "conversationId": "conv-10001-001",
  "message": "我最近和朋友聊天总是很累，应该怎么办？",
  "scene": "社交沟通"
}
```

响应：

```json
{
  "code": 0,
  "message": "ok",
  "data": "如果你偏 INFP，那么你可能更需要在社交中保留一点独处空间..."
}
```

### 8.3 MBTI AI 流式对话

```http
GET /api/ai/mbti/chat/stream?userId=10001&conversationId=conv-001&message=...&scene=社交沟通
Accept: text/event-stream
```

用途：

- AI 私聊。
- 发帖助手。
- 评论助手。

### 8.4 AI 发帖建议

```http
POST /api/ai/mbti/post/suggestion
```

请求：

```json
{
  "userId": 10001,
  "draft": "我想发一个帖子，说自己最近很容易内耗，但不知道怎么写",
  "targetScene": "发帖建议"
}
```

响应：

```json
{
  "code": 0,
  "message": "ok",
  "data": {
    "title": "INFP 的内耗时刻：我该如何和自己相处？",
    "content": "最近我发现自己很容易因为一些小事反复思考...",
    "tags": ["INFP", "内耗", "情绪调节"]
  }
}
```

## 9. 技术栈与依赖版本

当前项目主模块依赖来源：

- [pom.xml](D:/AiAgent/bac_Code/yu-ai-agent/pom.xml)

MCP 服务模块依赖来源：

- [yu-image-search-mcp-server/pom.xml](D:/AiAgent/bac_Code/yu-ai-agent/yu-image-search-mcp-server/pom.xml)

### 9.1 主服务技术栈

| 技术 | 当前版本 | 用途 |
| --- | --- | --- |
| Java | 21 | 后端开发语言 |
| Spring Boot | 3.5.12 | Web 服务基础框架 |
| Spring AI Alibaba Agent Framework | 1.1.2.2 | Agent 能力支持 |
| Spring AI Alibaba DashScope Starter | 1.1.2.1 | 通义千问模型接入 |
| DashScope SDK Java | 2.22.12 | 阿里云百炼 DashScope SDK |
| Spring AI Markdown Document Reader | 1.1.2 | Markdown 知识库加载 |
| Spring AI Advisors Vector Store | 1.1.2 | RAG Advisor 支持 |
| Spring AI PgVector Store | 1.1.2 | PgVector 向量库支持 |
| Spring AI MCP Client | 1.1.2 | MCP 客户端 |
| MyBatis-Plus | 3.5.12 | 数据库 ORM |
| MySQL Connector J | Spring Boot 管理 | MySQL 数据库连接 |
| PostgreSQL Driver | Spring Boot 管理 | PostgreSQL/PgVector 连接 |
| Redisson | 3.52.0 | Redis 限流 |
| Hutool | 5.8.38 | 工具类、HTTP 调用等 |
| Jsoup | 1.19.1 | 网页抓取 |
| iText Core | 9.1.0 | PDF 生成 |
| Knife4j OpenAPI | 4.4.0 | 接口文档 |
| LangChain4j DashScope | 1.0.0-beta2 | 备用/演示模型接入 |

### 9.2 MCP 服务技术栈

| 技术 | 当前版本 | 用途 |
| --- | --- | --- |
| Java | 21 | MCP 服务开发语言 |
| Spring Boot | 3.5.13 | MCP 服务基础框架 |
| Spring AI MCP Server WebMVC | 1.1.2 | MCP Server |
| Hutool | 5.8.38 | HTTP 调用、JSON 处理 |

## 10. MBTI 功能与当前项目代码映射

| MBTI 社区目标功能 | 当前项目类似实现 | 当前代码路径 |
| --- | --- | --- |
| 本地知识库加载 | 恋爱知识库 Markdown 加载 | [LoveAppDocumentLoader.java](D:/AiAgent/bac_Code/yu-ai-agent/src/main/java/com/song/yuaiagent/rag/LoveAppDocumentLoader.java) |
| 本地向量库初始化 | SimpleVectorStore 初始化 | [LoveAppVectorStoreConfig.java](D:/AiAgent/bac_Code/yu-ai-agent/src/main/java/com/song/yuaiagent/rag/config/LoveAppVectorStoreConfig.java) |
| RAG 检索增强 | QuestionAnswerAdvisor / RetrievalAugmentationAdvisor | [LoveApp.java](D:/AiAgent/bac_Code/yu-ai-agent/src/main/java/com/song/yuaiagent/app/LoveApp.java) |
| 按 MBTI 过滤知识库 | 当前按 status 过滤 | [LoveAppRagCustomAdvisorFactory.java](D:/AiAgent/bac_Code/yu-ai-agent/src/main/java/com/song/yuaiagent/rag/LoveAppRagCustomAdvisorFactory.java) |
| 查询改写 | RewriteQueryTransformer | [QueryRewrite.java](D:/AiAgent/bac_Code/yu-ai-agent/src/main/java/com/song/yuaiagent/rag/QueryRewrite.java) |
| 多轮对话记忆 | DatabaseChatMemory | [DatabaseChatMemory.java](D:/AiAgent/bac_Code/yu-ai-agent/src/main/java/com/song/yuaiagent/Memory/DatabaseChatMemory.java) |
| 流式响应 | Flux / SseEmitter | [AIController.java](D:/AiAgent/bac_Code/yu-ai-agent/src/main/java/com/song/yuaiagent/controller/AIController.java) |
| 结构化输出 | entity 映射报告对象 | [ChatService.java](D:/AiAgent/bac_Code/yu-ai-agent/src/main/java/com/song/yuaiagent/Service/ChatService.java) |
| 请求限流 | RedissonRateLimitAdvisor | [RedissonRateLimitAdvisor.java](D:/AiAgent/bac_Code/yu-ai-agent/src/main/java/com/song/yuaiagent/advisor/RedissonRateLimitAdvisor.java) |
| 敏感词拦截 | SensitiveWordAdvisor | [SensitiveWordAdvisor.java](D:/AiAgent/bac_Code/yu-ai-agent/src/main/java/com/song/yuaiagent/advisor/SensitiveWordAdvisor.java) |
| 日志记录 | MyLoggerAdvisor | [MyLoggerAdvisor.java](D:/AiAgent/bac_Code/yu-ai-agent/src/main/java/com/song/yuaiagent/advisor/MyLoggerAdvisor.java) |
| 工具调用 | ToolCallback 统一注册 | [ToolRegistration.java](D:/AiAgent/bac_Code/yu-ai-agent/src/main/java/com/song/yuaiagent/Tool/config/ToolRegistration.java) |
| MCP 扩展 | 图片搜索 MCP Server | [ImageSearchTool.java](D:/AiAgent/bac_Code/yu-ai-agent/yu-image-search-mcp-server/src/main/java/com/song/yuimagesearchmcpserver/tool/ImageSearchTool.java) |

## 11. 功能落地优先级

### 11.1 第一阶段：核心 MVP

目标：先跑通 MBTI 个性化 RAG 对话。

任务：

1. 新增 MBTI 知识库目录。
2. 新增 16 种人格基础 Markdown 文档。
3. 实现 `MbtiDocumentLoader`。
4. 实现 `MbtiVectorStoreConfig`。
5. 实现 `MbtiRagAdvisorFactory`。
6. 实现用户 MBTI 画像读取。
7. 实现普通 AI 对话接口。

验收标准：

```text
用户 INFP 提问时，只检索 INFP 相关知识。
用户 ENTJ 提问时，只检索 ENTJ 相关知识。
同一问题对不同 MBTI 用户生成不同语气和建议结构。
```

### 11.2 第二阶段：社区产品化

目标：接入真实社区使用场景。

任务：

1. 接入社区用户体系。
2. 增加用户 MBTI 保存接口。
3. 增加 SSE 流式对话。
4. 增加 AI 发帖建议。
5. 增加 AI 评论润色。
6. 增加请求日志与限流。

验收标准：

```text
前端能实时显示 AI 回复。
用户无需每次重复输入 MBTI。
普通用户和高频用户有不同限流策略。
AI 生成内容能直接用于发帖或评论。
```

### 11.3 第三阶段：增强能力

目标：提高智能化和社区差异化。

任务：

1. 增加人格分析报告。
2. 增加关系匹配分析。
3. 增加社区帖子自动总结。
4. 增加 MCP 图片搜索或配图推荐。
5. 增加用户反馈闭环。

验收标准：

```text
用户可以生成结构化 MBTI 分析报告。
AI 可以基于帖子内容生成总结。
系统可以根据用户反馈优化知识库。
```

## 12. 风险与边界

### 12.1 MBTI 标签化风险

风险：

```text
AI 可能把 MBTI 当成绝对判断，给用户贴标签。
```

解决：

Prompt 中必须约束：

```text
MBTI 只作为沟通偏好参考，不作为绝对人格判断。
不要说“你一定...”，应说“你可能更倾向于...”。
```

### 12.2 知识库质量风险

风险：

```text
如果本地知识库内容不专业，RAG 会放大错误内容。
```

解决：

- 知识库内容需要人工审核。
- 每个文档注明适用场景。
- 不要加入未经验证的心理学结论。

### 12.3 心理咨询边界

风险：

```text
用户可能提出心理危机、自伤、他伤等高风险问题。
```

解决：

- Prompt 明确 AI 不是心理医生。
- 高风险内容建议寻求现实专业帮助。
- 敏感词和风险识别 Advisor 需要扩展。

### 12.4 工具调用安全风险

当前项目有终端、文件、下载等工具：

- [TerminalOperationTool.java](D:/AiAgent/bac_Code/yu-ai-agent/src/main/java/com/song/yuaiagent/Tool/TerminalOperationTool.java)
- [FileOperationTool.java](D:/AiAgent/bac_Code/yu-ai-agent/src/main/java/com/song/yuaiagent/Tool/FileOperationTool.java)
- [ResourceDownloadTool.java](D:/AiAgent/bac_Code/yu-ai-agent/src/main/java/com/song/yuaiagent/Tool/ResourceDownloadTool.java)

这些不建议直接开放给真实社区用户。

建议：

```text
第一阶段不要接入终端操作、文件操作、资源下载工具。
只保留 RAG、对话、结构化输出、SSE。
```

## 13. 测试方案

### 13.1 RAG 检索测试

测试点：

- INFP 用户是否只检索 INFP 文档。
- ENTJ 用户是否只检索 ENTJ 文档。
- scene 为空时是否只按 mbti 过滤。
- scene 存在时是否按 mbti + scene 过滤。

### 13.2 个性化语气测试

同一问题分别用不同 MBTI 测试：

```text
问题：我最近和朋友聊天很累，应该怎么办？
```

期望：

```text
INFP：更温和、共情、边界感。
ENTJ：更直接、行动清单、目标导向。
INTP：更重视原因分析和认知拆解。
ESFJ：更关注关系维护和沟通氛围。
```

### 13.3 用户画像测试

测试点：

- 用户未填写 MBTI 时，AI 返回引导问题。
- 用户填写 MBTI 后，后续不重复询问。
- 修改 MBTI 后，AI 回复风格随之变化。

### 13.4 会话记忆测试

当前项目已有类似测试：

- [LoveAppTest.java](D:/AiAgent/bac_Code/yu-ai-agent/src/test/java/com/song/yuaiagent/app/LoveAppTest.java)

建议新增：

```text
testMbtiProfileLoaded
testMbtiRagFilter
testMbtiSceneFilter
testMbtiStreamChat
testDifferentMbtiDifferentStyle
```

## 14. 简历/项目表述建议

如果该功能落地，可以在简历中这样描述：

```text
基于 Spring AI 构建 MBTI 个性化 RAG 问答能力，将 16 型人格知识库拆分为本地 Markdown 文档并注入 mbti/scene 元数据，通过 VectorStoreDocumentRetriever 的 filterExpression 实现按人格类型和场景精准检索；结合用户画像、会话记忆与动态 System Prompt，使 AI 能根据用户 MBTI 自动调整回复语气、建议结构和表达方式。
```

更工程化的版本：

```text
设计并实现社区 AI 个性化服务，支持用户 MBTI 画像持久化、Query Rewrite、本地向量知识库检索、SSE 流式响应和 Advisor 请求治理；在真实社区发帖、评论、私聊等场景中提供人格化 AI 辅助能力。
```

## 15. 总结

当前 `yu-ai-agent` 项目已经具备实现 MBTI 社区 AI 功能的大部分底层能力。最值得迁移的是：

- 本地 RAG 知识库。
- 元数据过滤检索。
- Query Rewrite。
- 动态 Prompt。
- 数据库会话记忆。
- SSE 流式响应。
- Advisor 限流、日志、敏感词治理。

最终落地后的核心链路是：

```text
用户请求
  -> 读取用户 MBTI 画像
  -> 没有 MBTI 则引导填写
  -> 有 MBTI 则 Query Rewrite
  -> 按 mbti/scene 检索本地知识库
  -> 构建动态 Prompt
  -> 调用大模型生成个性化回复
  -> 保存会话记忆
  -> 普通响应或 SSE 流式返回
```

这套方案能让 MBTI 社区的 AI 不只是“聊天机器人”，而是一个理解用户人格偏好、社区语境和具体问题的个性化智能助手。
