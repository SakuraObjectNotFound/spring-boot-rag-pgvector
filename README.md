# spring-boot-rag-pgvector

Minimal **Spring Boot + Spring AI + pgvector** RAG example: ingest text, embed it, and answer
questions using only retrieved context.

Companion article: [Add RAG to an Existing Spring Boot App](https://zhongjiarong.eu.cc/blog/spring-ai-rag-existing-spring-boot/) · 中文说明: [README.zh-CN.md](README.zh-CN.md)

## Stack

- Java 17, Spring Boot 3.5, Spring AI 1.0
- PostgreSQL 16 + pgvector
- OpenAI-compatible chat and embedding API

## Quick start

```bash
docker compose up -d
export OPENAI_API_KEY=sk-...        # Windows PowerShell: $env:OPENAI_API_KEY="sk-..."
mvn spring-boot:run
```

## API

Ingest:

```bash
curl -X POST http://localhost:8080/api/documents \
  -H "Content-Type: application/json" \
  -d '{"chunks":[{"text":"Orders before 2pm ship the same day.","source":"shipping.md","tenantId":"demo"}]}'
```

Ask:

```bash
curl -X POST http://localhost:8080/api/ask \
  -H "Content-Type: application/json" \
  -d '{"question":"When will an order placed at 4pm ship?","tenantId":"demo"}'
```

## How it works

```text
POST /api/documents -> embed chunks -> pgvector
POST /api/ask       -> embed question -> topK + tenant filter -> prompt -> answer + sources
```

Key files: `VectorStoreConfig`, `IngestionService`, `RagService`, `RagController`.

## Production checklist

- Authorize `tenantId` from the authenticated user, not the request body.
- Replace `initializeSchema(true)` with a migration.
- Add chunking, deduplication, and re-embedding when the embedding model changes.
- Add rate limits, moderation, prompt-injection defenses, and evaluation.
- Do not log secrets or full prompts by default.
- The `rag` database credentials in `docker-compose.yml` are for local demo only; set
  `POSTGRES_PASSWORD` before exposing the service.

## License

MIT
