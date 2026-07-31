import org.jetbrains.compose.desktop.application.dsl.TargetFormat
import org.gradle.api.tasks.bundling.Zip
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    id("org.jetbrains.kotlin.jvm")
    id("org.jetbrains.kotlin.plugin.compose")
    id("org.jetbrains.kotlin.plugin.serialization")
    id("org.jetbrains.compose")
}

kotlin {
    compilerOptions.jvmTarget.set(JvmTarget.JVM_17)
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

sourceSets {
    main {
        resources.srcDir("../app/src/main/assets")
    }
}

dependencies {
    implementation(project(":core"))
    implementation(platform("io.github.jan-tennert.supabase:bom:3.0.0"))
    implementation("io.github.jan-tennert.supabase:auth-kt")
    implementation("io.github.jan-tennert.supabase:postgrest-kt")
    implementation("io.ktor:ktor-client-cio:3.0.0-rc-1")
    implementation(compose.desktop.currentOs)
    implementation(compose.material3)
    implementation(compose.materialIconsExtended)
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-swing:1.9.0")
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.7.3")
}

compose.desktop {
    application {
        mainClass = "com.example.tradeprofit.desktop.MainKt"

        nativeDistributions {
            targetFormats(TargetFormat.Exe, TargetFormat.Msi)
            packageName = "Trade Profit"
            packageVersion = "3.6.1"
            vendor = "Trade Profit"
            description = "A private Dofus trade and profit tracker"
            windows {
                menuGroup = "Trade Profit"
                shortcut = true
                perUserInstall = true
                iconFile.set(project.file("src/main/resources/trade-profit-icon.ico"))
            }
        }
    }
}

val portableAppDirectory = layout.buildDirectory.dir("compose/binaries/main/app/Trade Profit")

tasks.register<Zip>("packagePortableZip") {
    group = "distribution"
    description = "Builds a self-contained portable Windows ZIP."
    dependsOn("createDistributable")

    archiveFileName.set("trade-profit-windows-portable.zip")
    destinationDirectory.set(layout.buildDirectory.dir("compose/binaries/main/portable"))

    from(portableAppDirectory) {
        into("Trade Profit")
    }
}
