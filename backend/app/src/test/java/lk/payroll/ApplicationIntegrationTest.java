package lk.payroll;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.testcontainers.junit.jupiter.Testcontainers;

/**
 * Starts the whole application against a real PostgreSQL (Testcontainers): Flyway, JPA, Batch and
 * Modulith must all boot. Skipped automatically when Docker is not available.
 */
@Testcontainers(disabledWithoutDocker = true)
@Import(TestcontainersConfiguration.class)
@SpringBootTest
class ApplicationIntegrationTest {

  @MockitoBean JwtDecoder jwtDecoder;

  @Test
  void contextLoads() {}
}
