rootProject.name = "andromeda"

// 하위 모듈 포함
include("common")
include("api")
include("batch")

// 저장소 및 의존성 관리 중앙화 (Gradle 권장 사항)
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        mavenCentral()
    }
}
