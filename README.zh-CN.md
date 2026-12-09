# spring-boot-rag-pgvector（中文说明）

最小可运行的 **Spring Boot + Spring AI + pgvector** RAG 示例：文本入库、向量化，回答时只使用检索到的上下文。

配套文章：[Add RAG to an Existing Spring Boot App](https://zhongjiarong.eu.cc/blog/spring-ai-rag-existing-spring-boot/) · English: [README.md](README.md)

## 技术栈

- Java 17、Spring Boot 3.5、Spring AI 1.0
- PostgreSQL 16 + pgvector
- OpenAI 兼容的 chat / embedding API

## 快速开始

```bash
docker compose up -d
export OPENAI_API_KEY=sk-...        # Windows PowerShell: $env:OPENAI_API_KEY="sk-..."
mvn spring-boot:run
```

## API

入库：

```bash
curl -X POST http://localhost:8080/api/documents \
  -H "Content-Type: application/json" \
  -d '{"chunks":[{"text":"Orders before 2pm ship the same day.","source":"shipping.md","tenantId":"demo"}]}'
```

提问：

```bash
curl -X POST http://localhost:8080/api/ask \
  -H "Content-Type: application/json" \
  -d '{"question":"When will an order placed at 4pm ship?","tenantId":"demo"}'
```

## 原理

```text
POST /api/documents -> 分块嵌入 -> pgvector
POST /api/ask       -> 问题嵌入 -> topK + 租户过滤 -> 拼提示词 -> 回答 + 来源
```

关键文件：`VectorStoreConfig`、`IngestionService`、`RagService`、`RagController`。

## 上生产前

- `tenantId` 必须来自登录用户，不能信请求体。
- 用 migration 取代 `initializeSchema(true)`。
- 补分块、去重；换 embedding 模型时重新嵌入。
- 加限流、内容审核、提示词注入防护、评估。
- 默认不要记录密钥和完整 prompt。
- `docker-compose.yml` 里的 `rag` 数据库密码只用于本地 demo；对外暴露前设置
  `POSTGRES_PASSWORD`。

## License

MIT
