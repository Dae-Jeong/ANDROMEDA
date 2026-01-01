plugins {
    `kotlin-dsl`
}

repositories {
    gradlePluginPortal()
    mavenCentral()
}

dependencies {
    implementation("org.springframework.boot:spring-boot-gradle-plugin:4.0.1")
    implementation("com.diffplug.spotless:spotless-plugin-gradle:8.1.0")
}
