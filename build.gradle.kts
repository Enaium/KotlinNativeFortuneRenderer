import org.gradle.internal.os.OperatingSystem

plugins {
    kotlin("multiplatform") version "2.4.10"
    kotlin("plugin.serialization") version "2.4.10"
}

group = "cn.enaium"
version = "1.0-SNAPSHOT"

repositories {
    mavenLocal()
    mavenCentral()
    google()
}

kotlin {
    sourceSets {

        jvm {
            mainRun {
                mainClass = "MainKt"
            }
        }

        macosArm64 {
            binaries.executable()
        }

        linuxX64 {
            binaries.executable()
        }

        commonMain {
            dependencies {
                implementation("cn.enaium.sdl:sdl-kmp:1.0.2")
                implementation("cn.enaium.glm:glm-kmp:1.0.0")
                implementation("io.github.vinceglb:filekit-core:0.15.0")
                implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.11.0")
                implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.11.0")
            }
        }
    }
}

tasks.withType(JavaExec::class.java).configureEach {
    if (name == "jvmRun") {
        if (OperatingSystem.current().isMacOsX) {
            jvmArgs("--enable-native-access=ALL-UNNAMED", "-XstartOnFirstThread")
        }
    }
}
