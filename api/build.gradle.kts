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

    // JWT
    implementation(libs.jjwt.api)
    runtimeOnly(libs.jjwt.impl)
    runtimeOnly(libs.jjwt.jackson)

    // Database
    runtimeOnly(libs.postgresql)
    runtimeOnly(libs.h2)

    // Logging
    implementation(libs.logstash.logback.encoder)
}
