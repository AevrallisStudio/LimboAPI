import net.minecraftforge.licenser.LicenseExtension

plugins {
    `java-library`
}

extensions.configure<LicenseExtension> {
    setHeader(rootProject.file("vendor/fastprepare-api-1.1.0/HEADER.txt"))
}

tasks.matching { it.name.startsWith("checkstyle") || it.name.startsWith("spotbugs") }.configureEach {
    enabled = false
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
