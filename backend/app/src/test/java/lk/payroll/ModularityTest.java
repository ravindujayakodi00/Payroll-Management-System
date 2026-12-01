package lk.payroll;

import org.junit.jupiter.api.Test;
import org.springframework.modulith.core.ApplicationModules;
import org.springframework.modulith.docs.Documenter;

/** Fails the build if a module reaches into another module's internals or modules form a cycle. */
class ModularityTest {

  private final ApplicationModules modules = ApplicationModules.of(PayrollApplication.class);

  @Test
  void modulesRespectBoundaries() {
    modules.verify();
  }

  @Test
  void writesModuleDocumentation() {
    // Generates C4/PlantUML module diagrams under build/spring-modulith-docs.
    new Documenter(modules).writeDocumentation();
  }
}
