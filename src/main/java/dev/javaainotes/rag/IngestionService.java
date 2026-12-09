package dev.javaainotes.rag;

import java.util.List;
import java.util.Map;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

@Service
public class IngestionService {

  private final VectorStore vectorStore;

  public IngestionService(VectorStore vectorStore) {
    this.vectorStore = vectorStore;
  }

  public void ingest(List<ChunkRequest> chunks, String tenantId) {
    List<Document> documents = chunks.stream()
        .map(chunk -> new Document(
            chunk.text(),
            Map.of("source", chunk.source(), "tenantId", tenantId)))
        .toList();
    vectorStore.add(documents);
  }
}
