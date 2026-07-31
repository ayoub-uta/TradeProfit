import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("org.jetbrains.kotlin.plugin.serialization")
}

val localEnvironment = Properties().apply {
    val envFile = rootProject.file(".env")
    if (envFile.isFile) {
        envFile.inputStream().use(::load)
    }
}

fun secret(name: String): String? =
    System.getenv(name)?.takeIf { it.isNotBlank() }
        ?: localEnvironment.getProperty(name)?.takeIf { it.isNotBlank() }

android {
    namespace = "com.example.tradeprofit"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.example.tradeprofit"
        minSdk = 24
        targetSdk = 35
        versionCode = 11
        versionName = "3.6.2"
        manifestPlaceholders["appLabel"] = "Trade Profit"
        buildConfigField(
            "String",
            "SUPABASE_URL",
            "\"${secret("SUPABASE_URL").orEmpty()}\""
        )
        buildConfigField(
            "String",
            "SUPABASE_PUBLISHABLE_KEY",
            "\"${secret("SUPABASE_PUBLISHABLE_KEY").orEmpty()}\""
        )
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    val releaseSigningConfig = listOf(
        secret("TRADEPROFIT_KEYSTORE_PATH"),
        secret("TRADEPROFIT_KEYSTORE_PASSWORD"),
        secret("TRADEPROFIT_KEY_ALIAS"),
        secret("TRADEPROFIT_KEY_PASSWORD")
    ).takeIf { values -> values.all { !it.isNullOrBlank() } }?.let { values ->
        signingConfigs.create("releaseFromEnvironment") {
            storeFile = rootProject.file(values[0]!!)
            storePassword = values[1]
            keyAlias = values[2]
            keyPassword = values[3]
        }
    }

    buildTypes {
        getByName("debug") {
            applicationIdSuffix = ".preview"
            versionNameSuffix = "-preview"
            manifestPlaceholders["appLabel"] = "Trade Profit Preview"
        }
        getByName("release") {
            isMinifyEnabled = true
            isShrinkResources = true
            releaseSigningConfig?.let { signingConfig = it }
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
        create("optimized") {
            initWith(getByName("release"))
            applicationIdSuffix = ".preview"
            versionNameSuffix = "-optimized"
            manifestPlaceholders["appLabel"] = "Trade Profit Preview"
            signingConfig = signingConfigs.getByName("debug")
            matchingFallbacks += listOf("release")
        }
    }

    compileOptions {
        isCoreLibraryDesugaringEnabled = true
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
}

dependencies {
    implementation(project(":core"))
    implementation(platform("io.github.jan-tennert.supabase:bom:3.0.0"))
    implementation("io.github.jan-tennert.supabase:auth-kt")
    implementation("io.github.jan-tennert.supabase:postgrest-kt")
    implementation("io.ktor:ktor-client-okhttp:3.0.0-rc-1")
    coreLibraryDesugaring("com.android.tools:desugar_jdk_libs:2.1.4")
    implementation(platform("androidx.compose:compose-bom:2024.12.01"))
    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.7")
    implementation("androidx.activity:activity-compose:1.10.0")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    debugImplementation("androidx.compose.ui:ui-tooling")
}
