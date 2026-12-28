plugins {
    `java-library`
    `maven-publish`
}

dependencies {
    compileOnly(libs.tool.spotbugs.annotations)
}

publishing {
    publications {
        create<MavenPublication>("mavenJava") {
            from(components["java"])
        }
    }
}

tasks.withType<Jar>().configureEach {
    from(rootProject.file("vendor/LICENSE-AGPL-3.0.txt")) {
        into("META-INF/licenses")
    }
}
