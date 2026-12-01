// Shared build conventions for every backend module.
// (Can move to a `build-logic` convention plugin once there are more modules.)
import com.github.spotbugs.snom.Confidence
import com.github.spotbugs.snom.Effort
import com.github.spotbugs.snom.SpotBugsTask
import net.ltgt.gradle.errorprone.CheckSeverity
import net.ltgt.gradle.errorprone.errorprone

plugins {
    alias(libs.plugins.spring.boot) apply false
    alias(libs.plugins.spotless) apply false
    alias(libs.plugins.errorprone) apply false
    alias(libs.plugins.spotbugs) apply false
    alias(libs.plugins.pitest) apply false
}

val catalog = the<org.gradle.accessors.dm.LibrariesForLibs>()

subprojects {
    apply(plugin = "java")
    apply(plugin = "jacoco")
    apply(plugin = "com.diffplug.spotless")
    apply(plugin = "net.ltgt.errorprone")
    apply(plugin = "com.github.spotbugs")

    group = "lk.payroll"
    version = "0.0.1-SNAPSHOT"

    repositories { mavenCentral() }

    extensions.configure<JavaPluginExtension> {
        toolchain { languageVersion = JavaLanguageVersion.of(25) }
    }

    dependencies {
        // Spring Boot BOM manages versions of JUnit, AssertJ, Testcontainers, etc. for ALL modules.
        // It only pins versions; it does not add Spring to the classpath.
        "implementation"(platform(catalog.spring.boot.bom))
        "testImplementation"(platform(catalog.spring.boot.bom))
        "testImplementation"(catalog.junit.jupiter)
        "testImplementation"(catalog.assertj.core)
        "testRuntimeOnly"(catalog.junit.platform.launcher)

        // Null-safety annotations (@Nullable, @NullMarked). Compile-time only.
        "compileOnly"(catalog.jspecify)
        "testCompileOnly"(catalog.jspecify)

        // Static analysis
        "errorprone"(catalog.errorprone.core)
        "errorprone"(catalog.nullaway)
        "spotbugsPlugins"(catalog.findsecbugs)
    }

    tasks.withType<JavaCompile>().configureEach {
        options.encoding = "UTF-8"
        options.compilerArgs.addAll(listOf("-Xlint:all", "-Werror", "-parameters"))

        // Error Prone: catches common Java bugs at compile time. Warnings fail the build (-Werror).
        // NullAway: proves there are no unchecked nulls in our code (production code only).
        options.errorprone {
            disableWarningsInGeneratedCode = true
            if (name.contains("Test")) {
                check("NullAway", CheckSeverity.OFF)
            } else {
                check("NullAway", CheckSeverity.ERROR)
                option("NullAway:AnnotatedPackages", "lk.payroll")
                option("NullAway:JSpecifyMode", "true")
            }
        }
    }

    // SpotBugs + FindSecBugs: bytecode analysis for bugs and security issues (SQL injection,
    // weak crypto, path traversal, ...). Any finding fails the build.
    extensions.configure<com.github.spotbugs.snom.SpotBugsExtension> {
        toolVersion = catalog.versions.spotbugs.asProvider().get()
        effort = Effort.MAX
        reportLevel = Confidence.MEDIUM
        excludeFilter = rootProject.file("config/spotbugs/exclude.xml")
    }
    tasks.withType<SpotBugsTask>().configureEach {
        reports.create("html") { required = true }
    }
    // Test code is checked by Error Prone; SpotBugs on tests is mostly noise.
    tasks.named("spotbugsTest") { enabled = false }

    tasks.withType<Test>().configureEach {
        useJUnitPlatform()
        finalizedBy("jacocoTestReport")
    }

    tasks.named<JacocoReport>("jacocoTestReport") {
        reports { xml.required = true; html.required = true }
    }

    extensions.configure<com.diffplug.gradle.spotless.SpotlessExtension> {
        java {
            googleJavaFormat(catalog.versions.google.java.format.get())
            removeUnusedImports()
            trimTrailingWhitespace()
            endWithNewline()
        }
    }
}
