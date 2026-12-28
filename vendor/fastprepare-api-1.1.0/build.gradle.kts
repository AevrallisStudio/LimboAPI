plugins {
    `java-library`
}

dependencies {
    api(project(":vendor-commons-utils"))
    compileOnly(files(rootProject.file("libs/velocity-4.4.1-1.jar")))
    compileOnly(libs.tool.spotbugs.annotations)
}

tasks.withType<Jar>().configureEach {
    from(rootProject.file("vendor/LICENSE-AGPL-3.0.txt")) {
        into("META-INF/licenses")
    }
}
