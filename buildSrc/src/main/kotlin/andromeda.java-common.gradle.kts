/**
 * 모든 Java 모듈의 공통 설정
 *
 * - Java 21, Spring Boot BOM, Lombok, 테스트 프레임워크
 * - Dependency Locking, Spotless (google-java-format)
 */

plugins {
    java
    id("com.diffplug.spotless")
}

group = "me.daejeong"
version = "0.0.1-SNAPSHOT"

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(21))
    }
}

// =============================================================================
// Dependencies
// =============================================================================

val springBootBom = "org.springframework.boot:spring-boot-dependencies:4.0.1"

dependencies {
    // BOM
    "implementation"(platform(springBootBom))
    "annotationProcessor"(platform(springBootBom))
    "testImplementation"(platform(springBootBom))
    "testAnnotationProcessor"(platform(springBootBom))

    // Lombok
    "compileOnly"("org.projectlombok:lombok")
    "annotationProcessor"("org.projectlombok:lombok")
    "testCompileOnly"("org.projectlombok:lombok")
    "testAnnotationProcessor"("org.projectlombok:lombok")

    // Test
    "testImplementation"("org.springframework.boot:spring-boot-starter-test")
    "testRuntimeOnly"("org.junit.platform:junit-platform-launcher")

    // Testcontainers (2.x uses testcontainers- prefix)
    "testImplementation"("org.testcontainers:testcontainers:2.0.3")
    "testImplementation"("org.testcontainers:testcontainers-junit-jupiter:2.0.3")
    "testImplementation"("org.testcontainers:testcontainers-postgresql:2.0.3")
    "testImplementation"("org.springframework.boot:spring-boot-testcontainers")
}

// =============================================================================
// Dependency Locking
// =============================================================================

dependencyLocking {
    lockAllConfigurations()
}

// =============================================================================
// Spotless
// =============================================================================

spotless {
    java {
        googleJavaFormat()
        removeUnusedImports()
        trimTrailingWhitespace()
        endWithNewline()
    }
}

// =============================================================================
// Test
// =============================================================================

tasks.named<Test>("test") {
    useJUnitPlatform()
}
