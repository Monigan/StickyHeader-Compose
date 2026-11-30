import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    id("com.android.library")
    kotlin("multiplatform")
    kotlin("plugin.compose")
    id("com.vanniktech.maven.publish") version "0.34.0"
}

kotlin {
    androidTarget {
        publishLibraryVariants("release")
        compilerOptions { jvmTarget.set(JvmTarget.JVM_17) }
    }
    iosArm64()
    iosSimulatorArm64()

    sourceSets.commonMain.dependencies {
        api("org.jetbrains.compose.foundation:foundation:1.9.3")
    }
}

android {
    namespace = "io.github.monigan.stickyavatar"
    compileSdk = 36
    defaultConfig { minSdk = 23 }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

mavenPublishing {
    coordinates("io.github.monigan", "sticky-avatar", "0.1.0")
    publishToMavenCentral()
    if (!providers.gradleProperty("unsignedLocalPublication").isPresent) {
        signAllPublications()
    }
    pom {
        name.set("Sticky Avatar")
        description.set("A Compose chat list with bottom-pinned sender avatars.")
        url.set("https://github.com/Monigan/StickyHeader-Compose")
        licenses {
            license {
                name.set("Apache License, Version 2.0")
                url.set("https://www.apache.org/licenses/LICENSE-2.0")
            }
        }
        developers {
            developer {
                id.set("Monigan")
                url.set("https://github.com/Monigan")
            }
        }
        scm {
            url.set("https://github.com/Monigan/StickyHeader-Compose")
            connection.set("scm:git:https://github.com/Monigan/StickyHeader-Compose.git")
            developerConnection.set("scm:git:ssh://git@github.com/Monigan/StickyHeader-Compose.git")
        }
    }
}
