# 16Lab Backend Agent Guide

## 项目定位

本项目是“基于 MBTI 人格分类的图文社区与 AI 个性化聊天助手平台”的 Spring Boot 后端。核心目标是围绕 16 型人格构建社区内容、用户互动、MBTI 测试、内容治理、后台管理和 AI 个性化对话能力。

项目选题来自 `doc/十六人格社区选题分析.md`，AI 方向参考 `doc/MBTI社区AI方案分析大纲.md`。后续改动应优先服务毕业设计展示价值：功能闭环清晰、接口可演示、业务边界稳定。

## 技术栈

- Java 17
- Spring Boot 3.3.5
- Spring Security + JWT
- MyBatis-Plus 3.5.7
- MySQL
- Redis
- Spring Mail
- Aliyun OSS
- Minimax Chat Completions API
- Maven

## 主要目录

- `src/main/java/com/lab16`: Java 源码根包。
- `src/main/resources/application.yml`: 本地应用配置。
- `sql/schema.sql`: 数据库建表与初始化数据。
- `doc`: 选题分析、AI 方案分析等项目文档。
- `scripts`: API 测试脚本与辅助数据。
- `target`: Maven 构建产物，不要手动维护。

## 核心业务模块

- `auth`: 注册、登录、邮箱验证码、图片验证码、设置密码、当前用户信息。
- `user`: 用户主页、资料维护、MBTI 设置与历史记录。
- `personality`: 16 型人格介绍、A/T 变体介绍。
- `mbti`: 18 题 MBTI 测试、结果计算、测试记录、保存到用户资料。
- `community`: 16 型人格社区、组合社区、社区帖子列表。
- `post`: 图文帖子、热门流、关注流、标签流、浏览量、发布、编辑、删除。
- `comment`: 评论、二级回复、删除、敏感词检测。
- `interaction`: 点赞、收藏、关注用户、关注社区、通知。
- `report`: 帖子、评论、用户举报。
- `search`: 用户、帖子、话题、社区搜索。
- `file`: 通用上传、头像上传、帖子图片上传，当前面向 OSS。
- `ai`: AI 会话、消息记录、MBTI 个性化 Prompt、知识上下文、Minimax 调用。
- `admin`: 用户、帖子、审核、评论、举报、社区、标签、MBTI 题库、敏感词、通知、统计、AI 记录管理。

## 业务规则

- MBTI 社区是产品主线，功能设计应围绕人格类型、人格社区、人格测试和个性化 AI 展开。
- 帖子采用审核机制：`post` 保存当前展示内容，`post_version` 保存创建或编辑版本，后台审核通过后再展示。
- 用户 MBTI 支持公开或隐藏，并保留变更历史。
- 评论发布前必须经过敏感词检测。
- AI 回复应读取当前会话的 `mbtiUsed`，没有 MBTI 时先引导用户提供，不要直接编造人格类型。
- AI 应把 MBTI 作为沟通偏好参考，不应作绝对人格判断；避免“你一定……”这类标签化表达。
- AI 会话上下文来自数据库最近消息，回复前应拼接 MBTI 知识上下文和动态 Prompt。
- 后台接口应保持管理员权限语义，普通用户不能访问后台治理能力。

## 代码约定

- 新业务按现有分层放置：`controller`、`service`、`service.impl`、`mapper`、`entity`、`dto`、`vo`。
- 控制器统一返回 `Result<T>` 或 `PageResult<T>`。
- 需要登录的接口从 `SecurityUtils.requireUserId()` 获取用户 ID；允许游客场景可使用 `SecurityUtils.getCurrentUserId()`。
- 参数校验优先使用 Jakarta Validation 注解和 `@Valid`。
- 业务错误使用 `BusinessException`，不要直接向控制器抛裸 `RuntimeException`。
- 数据访问优先使用 MyBatis-Plus Mapper 和 `LambdaQueryWrapper`。
- 状态值应沿用现有字符串枚举语义，例如 `NORMAL`、`BANNED`、`PENDING`、`PUBLISHED`、`HIDDEN`、`DELETED`。
- 新增接口路径保持 `/api/...` 风格，后台接口保持 `/api/admin/...`。
- 不要手动修改 `target` 下的编译产物。

## 数据库注意事项

- 表结构以 `sql/schema.sql` 为准，字段命名使用下划线，Java 实体使用驼峰，依赖 MyBatis-Plus 自动映射。
- 新增字段时同步更新 entity、DTO/VO、相关 Mapper 查询、管理端接口和初始化 SQL。
- 计数类字段如点赞数、收藏数、评论数、关注数需要和关系表操作保持一致。
- 涉及帖子审核时，注意 `post`、`post_version`、`post_image`、`post_tag`、`post_version_tag` 的同步关系。

## AI 功能方向

当前项目已经有基础 AI 会话能力，后续增强可按以下优先级推进：

1. 基于用户资料自动读取 MBTI，而不是只依赖会话手动传入。
2. 将 MBTI 知识库拆为本地 Markdown 文档，例如 `INFP-社交沟通.md`、`ENTJ-职场建议.md`。
3. 引入 RAG 检索时按 `mbti` 和 `scene` 元数据过滤。
4. 增加 Query Rewrite，提高口语化问题的知识库命中率。
5. 增加 SSE 流式响应，用于 AI 私聊、发帖建议、评论润色。
6. 增加 AI 请求限流、日志、敏感内容识别和结果后处理。

AI 安全边界：

- 不要把心理咨询、医疗建议、法律建议包装成确定结论。
- 涉及自伤、他伤、严重心理危机时，应建议用户寻求现实中的专业帮助。
- 不要把终端、文件操作、资源下载等高权限工具直接开放给真实社区用户。

## 配置与安全

- `application.yml` 当前包含本地数据库、Redis、邮箱、OSS、Minimax 配置。不要在代码中硬编码新的密钥。
- 如果需要提交可共享配置，优先新增示例配置或说明文档，不要扩散真实凭据。
- 本地默认数据库为 `lab16_mbti`，Redis 默认 `localhost:6379`。
- Minimax 相关配置位于 `lab16.minimax`。
- OSS 相关配置位于 `lab16.oss`。

## 常用命令

```powershell
mvn test
mvn package
mvn spring-boot:run
```

运行前请确认本地 MySQL、Redis 和必要第三方配置可用。若只修改文档，不需要运行 Maven 测试。

## 开发检查清单

- 是否遵守现有模块分层和命名风格。
- 是否保持 `/api` 返回结构一致。
- 是否正确处理登录用户和权限边界。
- 是否同步更新数据库、实体、DTO/VO 和接口。
- 是否避免修改 `target`、IDE 配置和无关文件。
- 是否考虑帖子审核、敏感词、举报、通知等社区治理链路。
- 是否避免让 AI 对 MBTI 作绝对化、标签化判断。
