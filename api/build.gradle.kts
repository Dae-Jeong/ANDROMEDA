plugins {
    id("andromeda.spring-boot-app")
}

dependencies {
    implementation(project(":common"))
    testImplementation(testFixtures(project(":common")))

    // Web
    implementation(libs.spring.boot.starter.web)
    implementation(libs.spring.boot.starter.security)
    implementation(libs.spring.boot.starter.validation)

    // API Documentation
    implementation(libs.springdoc.openapi.starter.webmvc.ui)

    // JWT
    implementation(libs.jjwt.api)
    runtimeOnly(libs.jjwt.impl)
    runtimeOnly(libs.jjwt.jackson)

    // Database
    runtimeOnly(libs.postgresql)
    runtimeOnly(libs.h2)

    // E2E Test
    testImplementation(libs.spring.boot.starter.jdbc)
    testImplementation(libs.spring.boot.starter.data.jpa)

    // Logging
    implementation(libs.logstash.logback.encoder)
}
