// 모든 Java 모듈의 공통 설정

plugins {
    java
}

group = "me.daejeong"
version = "0.0.1-SNAPSHOT"

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(21))
    }
}

tasks.named<Test>("test") {
    useJUnitPlatform()
}
