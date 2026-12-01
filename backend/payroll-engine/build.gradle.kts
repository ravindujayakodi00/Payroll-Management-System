// Pure calculation core: JDK only. No Spring, JPA, I/O, clock or randomness.
// ArchitectureTest enforces this.
plugins {
    `java-library`
    alias(libs.plugins.pitest)
}

dependencies {
    testImplementation(libs.jqwik)
    testImplementation(libs.archunit.junit5)
}

// The engine holds money logic, so it gets the strictest coverage gate.
tasks.named<JacocoCoverageVerification>("jacocoTestCoverageVerification") {
    violationRules {
        rule {
            limit { counter = "LINE"; minimum = "0.95".toBigDecimal() }
            limit { counter = "BRANCH"; minimum = "0.95".toBigDecimal() }
        }
    }
}

// Mutation testing: PIT makes small changes to the code (e.g. `+` -> `-`, `<` -> `<=`) and checks
// that at least one test fails for each change. Surviving mutants = code the tests don't really
// verify. Coverage says "this line ran"; mutation score says "a test would notice if it were wrong".
pitest {
    pitestVersion = libs.versions.pitest.asProvider().get()
    junit5PluginVersion = libs.versions.pitest.junit5.get()
    targetClasses = setOf("lk.payroll.engine.*")
    // ArchUnit rules inspect structure, not behaviour, so they can't kill mutants.
    excludedTestClasses = setOf("lk.payroll.engine.ArchitectureTest")
    mutationThreshold = 80
    timestampedReports = false
    outputFormats = setOf("HTML", "XML")
    threads = 4
}

tasks.named("check") { dependsOn("jacocoTestCoverageVerification", "pitest") }
