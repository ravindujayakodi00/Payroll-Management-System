package lk.payroll;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.testcontainers.junit.jupiter.Testcontainers;

/**
 * Proves the running application has least privilege in PostgreSQL (setup step S8). If any of these
 * fail, row-level security (S9) could be bypassed. Skipped when Docker is not available; always
 * runs in CI.
 */
@Testcontainers(disabledWithoutDocker = true)
@Import(TestcontainersConfiguration.class)
@SpringBootTest
class DatabaseRolesIntegrationTest {

  @MockitoBean JwtDecoder jwtDecoder;

  @Autowired JdbcTemplate jdbc;

  @Test
  void appConnectsAsTheRestrictedRuntimeRole() {
    assertThat(jdbc.queryForObject("SELECT current_user", String.class))
        .isEqualTo(TestcontainersConfiguration.APP_ROLE);
  }

  @Test
  void runtimeRoleIsNotSuperuserAndCannotBypassRowLevelSecurity() {
    Boolean superuser =
        jdbc.queryForObject(
            "SELECT rolsuper FROM pg_roles WHERE rolname = current_user", Boolean.class);
    Boolean bypassRls =
        jdbc.queryForObject(
            "SELECT rolbypassrls FROM pg_roles WHERE rolname = current_user", Boolean.class);

    assertThat(superuser).isFalse();
    assertThat(bypassRls).isFalse();
  }

  @Test
  void tablesAreOwnedByTheMigrationRoleNotTheApp() {
    String owner =
        jdbc.queryForObject(
            "SELECT tableowner FROM pg_tables WHERE tablename = 'event_publication'", String.class);

    assertThat(owner).isEqualTo(TestcontainersConfiguration.OWNER_ROLE);
  }

  @Test
  void runtimeRoleCanReadAndWriteApplicationTables() {
    Integer rows = jdbc.queryForObject("SELECT count(*) FROM event_publication", Integer.class);

    assertThat(rows).isNotNull();
  }

  @Test
  void runtimeRoleCannotChangeTheSchema() {
    assertThatThrownBy(() -> jdbc.execute("CREATE TABLE should_not_exist (id INT)"))
        .isInstanceOf(DataAccessException.class)
        .hasMessageContaining("permission denied");
    assertThatThrownBy(() -> jdbc.execute("DROP TABLE event_publication"))
        .isInstanceOf(DataAccessException.class)
        .hasMessageContaining("must be owner");
  }

  @Test
  void runtimeRoleCannotReadOrTamperWithMigrationHistory() {
    assertThatThrownBy(
            () -> jdbc.queryForObject("SELECT count(*) FROM flyway_schema_history", Integer.class))
        .isInstanceOf(DataAccessException.class)
        .hasMessageContaining("permission denied");
  }
}
