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

    implementation(libs.spring.boot.starter.batch)

    runtimeOnly(libs.postgresql)
}

tasks.named<org.springframework.boot.gradle.tasks.bundling.BootJar>("bootJar") {
    archiveFileName.set("andromeda-batch.jar")
}
