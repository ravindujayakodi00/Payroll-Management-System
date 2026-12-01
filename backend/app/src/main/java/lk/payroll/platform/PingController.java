package lk.payroll.platform;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Authenticated smoke-test endpoint: proves the frontend → API → token validation path works. */
@RestController
@RequestMapping("/api/v1/ping")
class PingController {

  record PingResponse(String status, String subject) {}

  @GetMapping
  PingResponse ping(@AuthenticationPrincipal Jwt jwt) {
    return new PingResponse("ok", jwt.getSubject());
  }
}
