plugins {
    id("andromeda.spring-boot-app")
}

dependencies {
    implementation(project(":common"))
    testImplementation(testFixtures(project(":common")))

    implementation(libs.spring.boot.starter.batch)

    // Database
    runtimeOnly(libs.postgresql)
}
