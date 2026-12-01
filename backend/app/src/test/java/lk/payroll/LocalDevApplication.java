package lk.payroll;

import org.springframework.boot.SpringApplication;

/**
 * Runs the app locally with a Testcontainers PostgreSQL instead of Docker Compose: {@code ./gradlew
 * :app:bootTestRun}. Needs Docker.
 */
public class LocalDevApplication {

  public static void main(String[] args) {
    SpringApplication.from(PayrollApplication::main)
        .with(TestcontainersConfiguration.class)
        .run(args);
  }
}
