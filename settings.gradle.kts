dependencyResolutionManagement {
    repositories {
        mavenCentral()
        maven {
            name = "papermc-repo"
            url = uri("https://repo.papermc.io/repository/maven-public/")
        }
    }
}

enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

rootProject.name = "limboapi"

include("api")
include("plugin")

include("vendor-commons-config")
project(":vendor-commons-config").projectDir = file("vendor/java-commons/config")

include("vendor-commons-kyori")
project(":vendor-commons-kyori").projectDir = file("vendor/java-commons/kyori")

include("vendor-commons-utils")
project(":vendor-commons-utils").projectDir = file("vendor/java-commons/utils")

include("vendor-commons-velocity")
project(":vendor-commons-velocity").projectDir = file("vendor/java-commons/velocity")

include("vendor-fastprepare")
project(":vendor-fastprepare").projectDir = file("vendor/fastprepare-api-1.1.0")
