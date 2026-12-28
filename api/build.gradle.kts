@file:Suppress("GroovyAssignabilityCheck")

import net.minecraftforge.licenser.LicenseExtension
import net.minecraftforge.licenser.LicenseProperties
import org.gradle.kotlin.dsl.closureOf

plugins {
    `java-library`
    `maven-publish`
}

tasks.withType<JavaCompile> {
    options.release.set(25)
    options.encoding = "UTF-8"
}

val velocityJar = rootProject.file("libs/velocity-4.4.1-1.jar")
if (!velocityJar.isFile) {
    throw GradleException(
        "Missing local Velocity dependency: ${velocityJar.absolutePath}. " +
            "Copy the official velocity-4.4.1-1.jar into the root libs directory."
    )
}

dependencies {
    compileOnly(files(velocityJar))

    api(project(":vendor-commons-config"))
    api(project(":vendor-commons-utils"))
    api(project(":vendor-commons-velocity"))
    api(project(":vendor-commons-kyori"))
    api(libs.minecraft.adventure.nbt)

    compileOnly(libs.tool.spotbugs.annotations)
    compileOnly(libs.tool.checker.qual)
}

extensions.configure<LicenseExtension> {
    matching(
        "**/mcprotocollib/**",
        closureOf<LicenseProperties> {
            setHeader(rootProject.file("HEADER_MCPROTOCOLLIB.txt"))
        }
    )
    setHeader(file("HEADER.txt"))
}

tasks.named<Javadoc>("javadoc") {
    options.encoding = "UTF-8"
}

val sourcesJar by tasks.registering(Jar::class) {
    archiveClassifier.set("sources")
    from(sourceSets.main.get().allSource)
}

val javadocJar by tasks.registering(Jar::class) {
    archiveClassifier.set("javadoc")
    from(tasks.javadoc)
}

publishing {
    publications.create<MavenPublication>("publication") {
        from(components["java"])

        artifact(javadocJar)
        artifact(sourcesJar)
    }
}

tasks.named("publishToMavenLocal") {
    dependsOn(
        ":vendor-commons-config:publishToMavenLocal",
        ":vendor-commons-utils:publishToMavenLocal",
        ":vendor-commons-velocity:publishToMavenLocal",
        ":vendor-commons-kyori:publishToMavenLocal"
    )
}

artifacts {
    archives(javadocJar)
    archives(sourcesJar)
}

@Suppress("UNCHECKED_CAST")
val getCurrentShortRevision = rootProject.extra["getCurrentShortRevision"] as () -> String


val versionStringProvider = provider {
    if (version.toString().contains("-")) {
        "${version} (git-${getCurrentShortRevision()})"
    } else {
        version.toString()
    }
}

val copyTask by tasks.register<Copy>("generateTemplates") {
    val versionString = versionStringProvider.get()
    inputs.property("version", versionString)
    from(file("src/main/templates"))
    into(layout.buildDirectory.dir("generated/sources/templates"))
    expand("version" to versionString)
}

sourceSets.main.configure {
    java.srcDir(copyTask.outputs)
}
