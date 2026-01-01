plugins {
    id("andromeda.spring-library")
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
    implementation(libs.spring.context)
    implementation(libs.jackson.databind)
    implementation(libs.spring.boot.starter.validation)
    implementation(libs.spring.boot.starter.data.jpa)
}
