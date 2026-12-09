package dev.javaainotes.rag;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.oauth2.jwt.Jwt;

final class TenantIdentity {

  private TenantIdentity() {}

  static String requireTenantId(Jwt jwt) {
    Object tenantClaim = jwt.getClaims().get("tenant_id");
    if (!(tenantClaim instanceof String tenantId)
        || !tenantId.matches("[a-zA-Z0-9_-]{1,64}")) {
      throw new AccessDeniedException("Token must contain a valid tenant_id claim");
    }
    return tenantId;
  }
}
