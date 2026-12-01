// Pure calculation core: JDK only. No Spring, JPA, I/O, clock or randomness.
// ArchitectureTest enforces this.
plugins { `java-library` }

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
tasks.named("check") { dependsOn("jacocoTestCoverageVerification") }
