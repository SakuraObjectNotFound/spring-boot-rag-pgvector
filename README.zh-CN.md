# spring-boot-rag-pgvector（中文说明）

最小可运行的 **Spring Boot + Spring AI + pgvector** RAG 示例：文本入库、向量化，回答时只使用检索到的上下文。

配套文章：[用 Spring AI 给现有 Spring Boot 服务加上 RAG](https://objectnotfound.top/zh/blog/spring-ai-rag-existing-spring-boot/) · English: [README.md](README.md)

## 技术栈

- Java 17、Spring Boot 3.5、Spring AI 1.0
- PostgreSQL 16 + pgvector
- OpenAI 兼容的 chat / embedding API

## 快速开始

```bash
docker compose up -d
export OPENAI_API_KEY=sk-...        # Windows PowerShell: $env:OPENAI_API_KEY="sk-..."
export JWT_ISSUER_URI=https://your-idp.example.com/
export JWT_AUDIENCE=rag-api
mvn spring-boot:run
```

## API

身份提供方签发的 access token 需要带有匹配的 audience 和字符串类型 tenant_id claim。按身份提供方文档取得 token，再把值赋给 TOKEN 后调用接口。

入库：

```bash
curl -X POST http://localhost:8080/api/documents \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d '{"chunks":[{"text":"Orders before 2pm ship the same day.","source":"shipping.md"}]}'
```

提问：

```bash
curl -X POST http://localhost:8080/api/ask \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d '{"question":"When will an order placed at 4pm ship?"}'
```

## 原理

```text
POST /api/documents -> 分块嵌入 -> pgvector
POST /api/ask       -> 问题嵌入 -> topK + 租户过滤 -> 拼提示词 -> 回答 + 来源
```

- [SecurityConfig](src/main/java/dev/javaainotes/rag/SecurityConfig.java) — 校验访问令牌。
- [TenantIdentity](src/main/java/dev/javaainotes/rag/TenantIdentity.java) — 从令牌读取租户标识。
- [IngestionService](src/main/java/dev/javaainotes/rag/IngestionService.java) — 为每段文本写入租户和来源。
- [RagService](src/main/java/dev/javaainotes/rag/RagService.java) — 在同一租户内检索最多五段文本，返回回答和去重后的来源。
- [RagController](src/main/java/dev/javaainotes/rag/RagController.java) — 定义两个 HTTP 接口和请求、响应字段。
- [VectorStoreConfig](src/main/java/dev/javaainotes/rag/VectorStoreConfig.java) — 配置 pgvector 向量存储。

## 上生产前

- 配置可信 JWT issuer 和 API audience。issuer 需要在 token 的 tenant_id claim 中写入调用者获准访问的租户。
- API 从已验证的 claim 读取租户范围，并把该值写入每个入库 chunk 的 metadata。
- 调用两个接口前先获取 bearer token；请求体只携带问题或文档内容。
- 用 migration 取代 `initializeSchema(true)`。
- 补分块、去重；换 embedding 模型时重新嵌入。
- 加限流、内容审核、提示词注入防护、评估。
- 默认不要记录密钥和完整 prompt。
- `docker-compose.yml` 里的 `rag` 数据库密码只用于本地 demo；对外暴露前设置
  `POSTGRES_PASSWORD`。

## License

MIT
