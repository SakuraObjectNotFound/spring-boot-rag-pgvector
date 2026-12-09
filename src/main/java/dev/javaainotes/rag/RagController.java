package dev.javaainotes.rag;

import java.util.List;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class RagController {

  private final IngestionService ingestionService;
  private final RagService ragService;

  public RagController(IngestionService ingestionService, RagService ragService) {
    this.ingestionService = ingestionService;
    this.ragService = ragService;
  }

  @PostMapping("/documents")
  public void ingest(@RequestBody IngestRequest request) {
    ingestionService.ingest(request.chunks());
  }

  @PostMapping("/ask")
  public Answer ask(@RequestBody AskRequest request) {
    return ragService.ask(request.question(), request.tenantId());
  }
}

record ChunkRequest(String text, String source, String tenantId) {}

record IngestRequest(List<ChunkRequest> chunks) {}

record AskRequest(String question, String tenantId) {}

record Answer(String answer, List<String> sources) {}
