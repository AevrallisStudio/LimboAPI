import net.minecraftforge.licenser.LicenseExtension

plugins {
    `java-library`
    `maven-publish`
}

sourceSets {
    main {
        java.srcDir(rootProject.file("vendor/elytrium-java-commons-1.2.3/kyori/src/main/java"))
    }
}


extensions.configure<LicenseExtension> {
    setHeader(rootProject.file("vendor/java-commons/HEADER.txt"))
}

tasks.matching { it.name.startsWith("checkstyle") || it.name.startsWith("spotbugs") }.configureEach {
    enabled = false
}


dependencies {
    compileOnly(files(rootProject.file("libs/velocity-4.4.1-1.jar")))
    compileOnly(libs.tool.jetbrains.annotations)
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
