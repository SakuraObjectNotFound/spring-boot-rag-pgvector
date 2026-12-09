package dev.javaainotes.rag;

import java.util.List;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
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
  public void ingest(@RequestBody IngestRequest request, @AuthenticationPrincipal Jwt jwt) {
    String tenantId = TenantIdentity.requireTenantId(jwt);
    ingestionService.ingest(request.chunks(), tenantId);
  }

  @PostMapping("/ask")
  public Answer ask(@RequestBody AskRequest request, @AuthenticationPrincipal Jwt jwt) {
    String tenantId = TenantIdentity.requireTenantId(jwt);
    return ragService.ask(request.question(), tenantId);
  }
}

record ChunkRequest(String text, String source) {}

record IngestRequest(List<ChunkRequest> chunks) {}

record AskRequest(String question) {}

record Answer(String answer, List<String> sources) {}
