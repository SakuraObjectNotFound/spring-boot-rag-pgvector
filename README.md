# spring-boot-rag-pgvector

A minimal, runnable **Spring Boot + Spring AI + pgvector** example: ingest text chunks, embed them,
and answer questions using only the retrieved context.

This is the companion repository for the article
[Add RAG to an Existing Spring Boot App with Spring AI and pgvector](https://zhongjiarong.eu.cc/blog/spring-ai-rag-existing-spring-boot/).

## Stack

- Java 17
- Spring Boot 3.5
- Spring AI 1.0
- PostgreSQL 16 + pgvector
- OpenAI-compatible chat and embedding API

## Quick start

1. Start PostgreSQL with pgvector:

   ```bash
   docker compose up -d
   ```

2. Set your API key:

   ```bash
   # macOS / Linux
   export OPENAI_API_KEY=sk-...

   # Windows PowerShell
   $env:OPENAI_API_KEY="sk-..."
   ```

3. Run the app:

   ```bash
   mvn spring-boot:run
   ```

4. Ingest a few chunks:

   ```bash
   curl -X POST http://localhost:8080/api/documents \
     -H "Content-Type: application/json" \
     -d '{
       "chunks": [
         {
           "text": "Orders placed before 2pm ship the same day. Orders after 2pm ship the next business day.",
           "source": "shipping-policy.md",
           "tenantId": "demo"
         }
       ]
     }'
   ```

5. Ask a question:

   ```bash
   curl -X POST http://localhost:8080/api/ask \
     -H "Content-Type: application/json" \
     -d '{"question": "When will an order placed at 4pm ship?", "tenantId": "demo"}'
   ```

The response contains the answer and the source metadata used to produce it.

## How it works

```text
POST /api/documents
  -> split text into chunks (caller's responsibility in this demo)
  -> embed chunks and store vectors in pgvector
POST /api/ask
  -> embed the question
  -> similarity search filtered by tenantId
  -> build a context prompt
  -> call the chat model
  -> return answer + sources
```

Key files:

- `VectorStoreConfig.java` — `PgVectorStore` bean with 1536 dimensions and HNSW.
- `IngestionService.java` — chunks to `Document` with `source` and `tenantId`.
- `RagService.java` — retrieval, tenant filter, prompt assembly, sources.
- `RagController.java` — two HTTP endpoints.

## This is a demo, not a production template

Before using it for real:

- Validate and authorize `tenantId` from the authenticated user, not the request body.
- Replace `initializeSchema(true)` with a migration (Flyway/Liquibase).
- Add chunking, deduplication, and re-embedding when the embedding model changes.
- Add rate limits, input/output moderation, and prompt-injection defenses.
- Add evaluation: retrieval recall and answer quality are separate metrics.
- Do not log secrets or full prompts by default.

## Why the tenant filter is in the query

Retrieving another tenant's chunks and filtering them after the fact is a data leak waiting to
happen. The filter belongs in the vector search itself. The demo validates the tenant string; a
real app should bind it from the authenticated principal.

## License

MIT
