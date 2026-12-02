package lk.payroll;

import java.nio.file.Path;
import java.util.Objects;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.test.context.DynamicPropertyRegistrar;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;
import org.testcontainers.utility.MountableFile;

/**
 * Starts a throwaway PostgreSQL (same version as local/production) for integration tests.
 *
 * <p>It runs the same role-setup script as local Docker Compose ({@code
 * infra/postgres/init/01-app-roles.sh}), and the app connects exactly as it does for real: as the
 * restricted {@code payroll_app} role, while Flyway migrates as {@code payroll_owner}. This matters
 * because the container's default superuser would silently bypass row-level security and make
 * tenant-isolation tests meaningless.
 */
@TestConfiguration(proxyBeanMethods = false)
class TestcontainersConfiguration {

  static final String APP_ROLE = "payroll_app";
  static final String APP_PASSWORD = "payroll_app_test";
  static final String OWNER_ROLE = "payroll_owner";
  static final String OWNER_PASSWORD = "payroll_owner_test";

  @Bean
  PostgreSQLContainer postgresContainer() {
    String initDir =
        Objects.requireNonNull(
            System.getProperty("payroll.postgres-init-dir"),
            "System property payroll.postgres-init-dir is not set (it is set by Gradle)");
    Path initScript = Path.of(initDir, "01-app-roles.sh").toAbsolutePath();
    return new PostgreSQLContainer(DockerImageName.parse("postgres:17.12-alpine"))
        .withEnv("PAYROLL_OWNER_PASSWORD", OWNER_PASSWORD)
        .withEnv("PAYROLL_APP_PASSWORD", APP_PASSWORD)
        .withCopyFileToContainer(
            MountableFile.forHostPath(initScript, 0755),
            "/docker-entrypoint-initdb.d/01-app-roles.sh");
  }

  @Bean
  DynamicPropertyRegistrar databaseProperties(PostgreSQLContainer postgres) {
    return registry -> {
      registry.add("spring.datasource.url", postgres::getJdbcUrl);
      registry.add("spring.datasource.username", () -> APP_ROLE);
      registry.add("spring.datasource.password", () -> APP_PASSWORD);
      registry.add("spring.flyway.user", () -> OWNER_ROLE);
      registry.add("spring.flyway.password", () -> OWNER_PASSWORD);
      registry.add("spring.flyway.placeholders.appRole", () -> APP_ROLE);
    };
  }
}
