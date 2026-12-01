package lk.payroll;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.modulith.Modulithic;

/**
 * Entry point. Each direct sub-package of {@code lk.payroll} is a Spring Modulith application
 * module (tenancy, employee, payroll, ...). Modules may only use each other's top-level package
 * (their public API) or domain events — {@code ModularityTest} enforces this.
 */
@Modulithic(systemName = "Payroll", sharedModules = "shared")
@SpringBootApplication
public class PayrollApplication {

  public static void main(String[] args) {
    SpringApplication.run(PayrollApplication.class, args);
  }
}
