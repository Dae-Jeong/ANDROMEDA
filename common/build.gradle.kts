plugins {
    id("andromeda.spring-library")
    `java-test-fixtures`
}

dependencies {
    implementation(libs.spring.context)
    implementation(libs.jackson.databind)
    implementation(libs.spring.boot.starter.validation)
    implementation(libs.spring.boot.starter.data.jpa)
}
