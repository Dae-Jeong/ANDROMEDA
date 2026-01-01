plugins {
    id("andromeda.spring-boot-app")
}

dependencies {
    // Spring Boot BOM
    implementation(platform(libs.spring.boot.dependencies))

    // 공통 의존성
    compileOnly(libs.lombok)
    annotationProcessor(libs.lombok)
    testImplementation(libs.spring.boot.starter.test)
    testRuntimeOnly(libs.junit.platform.launcher)

    // 모듈 특화 의존성
    implementation(project(":common"))

    implementation(libs.spring.boot.starter.web)
    implementation(libs.spring.boot.starter.security)
    implementation(libs.spring.boot.starter.validation)

    implementation(libs.jjwt.api)
    runtimeOnly(libs.jjwt.impl)
    runtimeOnly(libs.jjwt.jackson)

    runtimeOnly(libs.postgresql)
    runtimeOnly(libs.h2)  // 개발/테스트용 인메모리 DB
}

tasks.named<org.springframework.boot.gradle.tasks.bundling.BootJar>("bootJar") {
    archiveFileName.set("andromeda-api.jar")
}
