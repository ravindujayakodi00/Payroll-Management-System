package lk.payroll.engine;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noFields;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

/**
 * Keeps the payroll engine pure (docs/02-architecture.md §1): no frameworks, no I/O, no hidden
 * clock or randomness, no floating-point money. Same inputs must always give the same result.
 */
@AnalyzeClasses(
    packages = "lk.payroll.engine",
    importOptions = ImportOption.DoNotIncludeTests.class)
class ArchitectureTest {

  @ArchTest
  static final ArchRule noFrameworksOrIo =
      noClasses()
          .should()
          .dependOnClassesThat()
          .resideInAnyPackage(
              "org.springframework..",
              "jakarta..",
              "javax.persistence..",
              "org.hibernate..",
              "java.sql..",
              "java.net..",
              "java.nio.file..")
          .because("the engine must stay a pure function of its inputs");

  @ArchTest
  static final ArchRule noHiddenClockOrRandomness =
      noClasses()
          .should()
          .dependOnClassesThat()
          .haveFullyQualifiedName("java.time.Clock")
          .orShould()
          .dependOnClassesThat()
          .haveFullyQualifiedName("java.util.Random")
          .orShould()
          .callMethod(System.class, "currentTimeMillis")
          .orShould()
          .callMethod(java.time.LocalDate.class, "now")
          .orShould()
          .callMethod(java.time.Instant.class, "now")
          .because("dates must be passed in as inputs so results are reproducible");

  @ArchTest
  static final ArchRule noFloatingPointFields =
      noFields()
          .should()
          .haveRawType(double.class)
          .orShould()
          .haveRawType(float.class)
          .orShould()
          .haveRawType(Double.class)
          .orShould()
          .haveRawType(Float.class)
          .because("money and rates must use BigDecimal, never floating point");
}
