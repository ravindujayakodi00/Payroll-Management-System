plugins {
    alias(libs.plugins.spring.boot)
}

dependencies {
    implementation(project(":payroll-engine"))
    implementation(project(":rules-lk"))

    implementation(platform(libs.spring.modulith.bom))

    implementation("org.springframework.boot:spring-boot-starter-webmvc")
    implementation("org.springframework.boot:spring-boot-starter-validation")
    implementation("org.springframework.boot:spring-boot-starter-actuator")
    implementation("org.springframework.boot:spring-boot-starter-security")
    implementation("org.springframework.boot:spring-boot-starter-security-oauth2-resource-server")
    implementation("org.springframework.boot:spring-boot-starter-data-jpa")
    implementation("org.springframework.boot:spring-boot-starter-flyway")
    implementation("org.springframework.boot:spring-boot-starter-batch")
    implementation("org.flywaydb:flyway-database-postgresql")
    implementation("org.springframework.modulith:spring-modulith-starter-core")
    implementation("org.springframework.modulith:spring-modulith-starter-jpa")
    implementation(libs.springdoc.webmvc.ui)
    runtimeOnly("org.postgresql:postgresql")
    runtimeOnly("org.springframework.modulith:spring-modulith-actuator")

    testImplementation(platform(libs.spring.modulith.bom))
    testImplementation("org.springframework.boot:spring-boot-starter-webmvc-test")
    testImplementation("org.springframework.boot:spring-boot-starter-security-test")
    testImplementation("org.springframework.boot:spring-boot-starter-data-jpa-test")
    testImplementation("org.springframework.boot:spring-boot-testcontainers")
    testImplementation("org.springframework.modulith:spring-modulith-starter-test")
    testImplementation("org.testcontainers:testcontainers-junit-jupiter")
    testImplementation("org.testcontainers:testcontainers-postgresql")
    testImplementation(libs.archunit.junit5)
}

// Integration tests run the same Postgres role-setup script as local Docker Compose.
val postgresInitDir = rootProject.layout.projectDirectory.dir("../infra/postgres/init")
tasks.withType<Test>().configureEach {
    inputs.dir(postgresInitDir).withPropertyName("postgresInitDir")
    systemProperty("payroll.postgres-init-dir", postgresInitDir.asFile.absolutePath)
}
tasks.named<JavaExec>("bootTestRun") {
    systemProperty("payroll.postgres-init-dir", postgresInitDir.asFile.absolutePath)
}
