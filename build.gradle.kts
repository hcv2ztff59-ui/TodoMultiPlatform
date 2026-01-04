plugins {
    // Questo è l'UNICO blocco plugins permesso
    kotlin("multiplatform") version "1.9.22"
}

repositories {
    mavenCentral()
}

kotlin {
    // Configurazione per Windows 64-bit
    mingwX64("windows") {
        binaries.executable {
            // Se il tuo Main.kt inizia con "package org.example"
            // e la funzione è "fun main()", l'entryPoint deve essere questo:
            entryPoint = "org.example.main"
        }
    }

    macosArm64("macos") {
        binaries.executable {
            entryPoint = "org.example.main"
        }
    }

    // Oppure questo per l'iPhone Simulator
    // Target iOS Simulator (Silicon)
    iosSimulatorArm64("ios") {
        binaries.executable {
            entryPoint = "org.example.main"
        }
        // NOTA: Se in futuro vorrai un'app vera con interfaccia in SwiftUI,
        // qui userai 'binaries.framework' invece di 'executable'
    }

    sourceSets {
        val commonMain by getting {
            dependencies {
                // Librerie Multiplatform
                implementation("org.jetbrains.kotlinx:kotlinx-datetime:0.6.1")
                implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.9.0")
            }
        }

        // Questi set vengono creati automaticamente dal target mingwX64 sopra

    }
}