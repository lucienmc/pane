// Pane for one Minecraft version (versions/<version>/), from the shared src/. build.gradle is the same for the
// version checked in, as other builds take Pane in.
plugins {
    id("dev.kikugie.loom-back-compat")
    id("org.jetbrains.kotlin.jvm")
    `maven-publish`
}

version = "${sc.properties["mod.version"]}+${sc.current.version}"
group = "dev.pane"
base.archivesName = "pane"

/** The Java the game version runs on, and so the bytecode its jar may have. */
val java: Int = when {
    sc.current.parsed >= "26.1" -> 25
    sc.current.parsed >= "1.20.5" -> 21
    else -> 17
}

dependencies {
    minecraft("com.mojang:minecraft:${sc.current.version}")
    loomx.applyMojangMappings()
    modImplementation("net.fabricmc:fabric-loader:${sc.properties["deps.fabric_loader"]}")
    modImplementation("net.fabricmc.fabric-api:fabric-api:${sc.properties["deps.fabric_api"]}")
    modImplementation("net.fabricmc:fabric-language-kotlin:${sc.properties["deps.fabric_kotlin"]}")

    testImplementation(platform("org.junit:junit-bom:6.1.3"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.processResources {
    val props = mapOf("version" to project.version.toString(), "minecraft" to sc.properties["mod.mc_compat"], "java" to ">=$java")
    inputs.properties(props)
    filesMatching("fabric.mod.json") { expand(props) }
}

java {
    toolchain { languageVersion = JavaLanguageVersion.of(25) }
}
tasks.withType<JavaCompile>().configureEach { options.release = java }
kotlin {
    compilerOptions {
        jvmTarget = org.jetbrains.kotlin.gradle.dsl.JvmTarget.fromTarget(java.toString())
        freeCompilerArgs.add("-Xjdk-release=$java")
    }
}

tasks.test { useJUnitPlatform() }

// dev.pane:pane:<version>+<game version> in the local Maven repository: what Parley's versions build against
// (cd ../pane && ./gradlew publishToMavenLocal)
publishing {
    publications {
        create<MavenPublication>("mod") {
            artifactId = "pane"
            from(components["java"])
        }
    }
}
