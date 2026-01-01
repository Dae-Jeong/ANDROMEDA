// Spring Boot 애플리케이션 모듈 설정 (api, batch)

plugins {
    id("andromeda.java-common")
    id("org.springframework.boot")
}

// 각 모듈에서 platform(libs.spring.boot.dependencies)를 추가해야 함

// bootJar 기본 활성화, jar 비활성화
tasks.named<org.springframework.boot.gradle.tasks.bundling.BootJar>("bootJar") {
    enabled = true
}

tasks.named<Jar>("jar") {
    enabled = false
}
