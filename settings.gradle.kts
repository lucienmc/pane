// Pane alone, built for every Minecraft version in stonecutter.properties.toml (Stonecutter: one source tree, version
// blocks in comments). Other builds (parley, skyblocknet-economy) take it in as their ':pane' project from ../pane with
// build.gradle, the version checked in (vcsVersion); they don't read this file.
pluginManagement {
    repositories {
        maven("https://maven.fabricmc.net/")
        maven("https://maven.kikugie.dev/releases")
        gradlePluginPortal()
    }
    plugins {
        id("org.jetbrains.kotlin.jvm") version providers.gradleProperty("kotlin_version").get()
    }
}

plugins {
    id("dev.kikugie.stonecutter") version "0.10.1"
    // fabric-loom-remap and Mojang's mappings before 26.1, fabric-loom on the unobfuscated game from 26.1
    id("dev.kikugie.loom-back-compat") version "0.4.4"
}

stonecutter {
    create(rootProject) {
        for (v in listOf("1.19.2", "1.20.1", "1.21.1", "1.21.11", "26.4.1")) version(v).buildscript("build.mc.gradle.kts")
        // the version in src/: what build.gradle builds when another build takes Pane in
        vcsVersion = "1.20.1"
    }
}

rootProject.name = "pane"
