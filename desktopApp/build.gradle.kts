import org.jetbrains.compose.desktop.application.dsl.TargetFormat
import org.gradle.api.tasks.bundling.Zip
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import java.security.MessageDigest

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
            packageVersion = "3.6.3"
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
val portableBuildDirectory = layout.buildDirectory.dir("compose/binaries/main/portable")
val portablePayloadFile = portableBuildDirectory.map { it.file("trade-profit-payload.zip") }
val generatedPortableLauncher = layout.buildDirectory.file("generated/portableLauncher/PortableLauncher.cs")
val portableExecutable = portableBuildDirectory.map { it.file("trade-profit-windows-portable.exe") }

val packagePortablePayload = tasks.register<Zip>("packagePortablePayload") {
    group = "distribution"
    description = "Builds the embedded payload for the one-file Windows launcher."
    dependsOn("createDistributable")

    archiveFileName.set(portablePayloadFile.map { it.asFile.name })
    destinationDirectory.set(portableBuildDirectory)

    from(portableAppDirectory)
}

val generatePortableLauncher = tasks.register("generatePortableLauncher") {
    dependsOn(packagePortablePayload)
    val launcherTemplate = layout.projectDirectory.file("src/portableLauncher/PortableLauncher.cs")
    inputs.file(launcherTemplate)
    inputs.file(portablePayloadFile)
    inputs.property("appVersion", "3.6.3")
    outputs.file(generatedPortableLauncher)

    doLast {
        val payload = portablePayloadFile.get().asFile
        val payloadHash = MessageDigest.getInstance("SHA-256")
            .digest(payload.readBytes())
            .joinToString("") { "%02x".format(it) }
        val source = launcherTemplate.asFile.readText()
            .replace("@APP_VERSION@", "3.6.3")
            .replace("@PAYLOAD_SHA256@", payloadHash)
        val output = generatedPortableLauncher.get().asFile
        output.parentFile.mkdirs()
        output.writeText(source)
    }
}

tasks.register<Exec>("packagePortableExe") {
    group = "distribution"
    description = "Builds a self-contained one-file Windows portable executable."
    dependsOn(generatePortableLauncher)
    inputs.file(generatedPortableLauncher)
    inputs.file(portablePayloadFile)
    inputs.file("src/main/resources/trade-profit-icon.ico")
    outputs.file(portableExecutable)

    doFirst {
        require(System.getProperty("os.name").startsWith("Windows", ignoreCase = true)) {
            "The portable Windows executable must be built on Windows."
        }
        val windowsDirectory = System.getenv("WINDIR") ?: "C:/Windows"
        val frameworkDirectories = listOf(
            file("$windowsDirectory/Microsoft.NET/Framework64/v4.0.30319"),
            file("$windowsDirectory/Microsoft.NET/Framework/v4.0.30319")
        )
        val frameworkDirectory = frameworkDirectories.firstOrNull {
            it.resolve("csc.exe").isFile
        } ?: error("The Windows .NET Framework C# compiler was not found.")
        val output = portableExecutable.get().asFile
        output.parentFile.mkdirs()

        commandLine(
            frameworkDirectory.resolve("csc.exe").absolutePath,
            "/nologo",
            "/target:winexe",
            "/platform:x64",
            "/optimize+",
            "/reference:${frameworkDirectory.resolve("System.IO.Compression.dll").absolutePath}",
            "/reference:${frameworkDirectory.resolve("System.IO.Compression.FileSystem.dll").absolutePath}",
            "/reference:${frameworkDirectory.resolve("System.Windows.Forms.dll").absolutePath}",
            "/win32icon:${file("src/main/resources/trade-profit-icon.ico").absolutePath}",
            "/resource:${portablePayloadFile.get().asFile.absolutePath},TradeProfit.Payload",
            "/out:${output.absolutePath}",
            generatedPortableLauncher.get().asFile.absolutePath
        )
    }
}
