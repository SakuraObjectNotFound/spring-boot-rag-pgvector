# spring-boot-rag-pgvector

Minimal **Spring Boot + Spring AI + pgvector** RAG example: ingest text, embed it, and answer
questions using only retrieved context.

Companion article: [Add RAG to an Existing Spring Boot App](https://objectnotfound.top/blog/spring-ai-rag-existing-spring-boot/) · 中文说明: [README.zh-CN.md](README.zh-CN.md)

## Stack

- Java 17, Spring Boot 3.5, Spring AI 1.0
- PostgreSQL 16 + pgvector
- OpenAI-compatible chat and embedding API

## Quick start

```bash
docker compose up -d
export OPENAI_API_KEY=sk-...        # Windows PowerShell: $env:OPENAI_API_KEY="sk-..."
export JWT_ISSUER_URI=https://your-idp.example.com/
export JWT_AUDIENCE=rag-api
mvn spring-boot:run
```

## API

The issuer's access token needs the matching audience and a string tenant_id claim. Obtain that token through your identity provider's documented flow, then assign it to TOKEN before sending the requests.

Ingest:

```bash
curl -X POST http://localhost:8080/api/documents \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d '{"chunks":[{"text":"Orders before 2pm ship the same day.","source":"shipping.md"}]}'
```

Ask:

```bash
curl -X POST http://localhost:8080/api/ask \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d '{"question":"When will an order placed at 4pm ship?"}'
```

## How it works

```text
POST /api/documents -> embed chunks -> pgvector
POST /api/ask       -> embed question -> topK + tenant filter -> prompt -> answer + sources
```

- [SecurityConfig](src/main/java/dev/javaainotes/rag/SecurityConfig.java) — Validates bearer tokens.
- [TenantIdentity](src/main/java/dev/javaainotes/rag/TenantIdentity.java) — Reads tenant identity from the token.
- [IngestionService](src/main/java/dev/javaainotes/rag/IngestionService.java) — Attaches tenant and source metadata to each chunk.
- [RagService](src/main/java/dev/javaainotes/rag/RagService.java) — Retrieves up to five chunks from the same tenant and returns the answer with distinct source names.
- [RagController](src/main/java/dev/javaainotes/rag/RagController.java) — Defines both HTTP endpoints and their request and response records.
- [VectorStoreConfig](src/main/java/dev/javaainotes/rag/VectorStoreConfig.java) — Configures the pgvector store.

## Production checklist

- Configure a trusted JWT issuer and API audience. The issuer must put the caller's authorized tenant in the tenant_id claim.
- The API derives tenant scope from the verified claim and assigns it to every ingested chunk.
- Issue a bearer token before calling either endpoint; the request body carries no tenant identity.
- Replace `initializeSchema(true)` with a migration.
- Add chunking, deduplication, and re-embedding when the embedding model changes.
- Add rate limits, moderation, prompt-injection defenses, and evaluation.
- Do not log secrets or full prompts by default.
- The `rag` database credentials in `docker-compose.yml` are for local demo only; set
  `POSTGRES_PASSWORD` before exposing the service.

## License

MIT
