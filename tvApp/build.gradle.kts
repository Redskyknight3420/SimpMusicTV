import com.codingfeline.buildkonfig.compiler.FieldSpec.Type.STRING
import java.util.Properties

val isFullBuild: Boolean =
    try {
        extra["isFullBuild"] == "true"
    } catch (e: Exception) {
        false
    }

val localProperties =
    Properties().apply {
        val file = rootProject.file("local.properties")
        if (file.exists()) file.inputStream().use { load(it) }
    }

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.build.config)
}

android {
    namespace = "io.github.tvfork.music"
    compileSdk {
        version = release(37) { minorApiLevel = 2 }
    }

    defaultConfig {
        // Change before releasing. It must not be the upstream id.
        applicationId = "io.github.tvfork.music"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "0.2.0"
        ndk {
            abiFilters += listOf("armeabi-v7a", "arm64-v8a", "x86_64")
        }
    }

    buildTypes {
        release {
            // R8 stays off until keep rules for the full Compose UI have been tested.
            isMinifyEnabled = false
        }
        debug {
            applicationIdSuffix = ".dev"
            versionNameSuffix = "-dev"
        }
    }

    compileOptions {
        isCoreLibraryDesugaringEnabled = true
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    packaging {
        jniLibs.useLegacyPackaging = true
        resources {
            // Same conflicts the phone app excludes.
            excludes += "META-INF/META-INF/DEPENDENCIES"
            excludes += "META-INF/LICENSE"
            excludes += "META-INF/LICENSE.txt"
            excludes += "META-INF/license.txt"
            excludes += "META-INF/NOTICE"
            excludes += "META-INF/NOTICE.txt"
            excludes += "META-INF/notice.txt"
            excludes += "META-INF/ASL2.0"
            excludes += "META-INF/asm-license.txt"
            excludes += "META-INF/notice"
            excludes += "META-INF/*.kotlin_module"
            excludes += "META-INF/versions/9/OSGI-INF/MANIFEST.MF"
            excludes += "META-INF/*.md"
            excludes += "com/atilika/kuromoji/ipadic/*.bin"
        }
    }
}

buildkonfig {
    packageName = "io.github.tvfork.music"
    exposeObjectWithName = "BuildKonfig"
    defaultConfigs {
        // The full build carries its own keys, as the phone app does; FOSS carries none and the
        // corresponding settings hide themselves. TV must not ship upstream's keys.
        val full = isFullBuild
        buildConfigField(STRING, "sentryDsn", if (full) localProperties.getProperty("SENTRY_DSN") ?: "" else "")
        buildConfigField(STRING, "lastfmApiKey", if (full) localProperties.getProperty("LASTFM_API_KEY") ?: "" else "")
        buildConfigField(STRING, "lastfmSecret", if (full) localProperties.getProperty("LASTFM_SECRET") ?: "" else "")
        buildConfigField(STRING, "discordClientId", if (full) localProperties.getProperty("DISCORD_CLIENT_ID") ?: "" else "")
    }
}

dependencies {
    coreLibraryDesugaring(libs.desugaring)

    implementation(projects.composeApp)
    implementation(projects.data)

    if (isFullBuild) {
        implementation(projects.crashlytics)
    } else {
        implementation(projects.crashlyticsEmpty)
    }

    implementation(libs.appcompat)
    implementation(libs.core.ktx)
    implementation(libs.activity.compose)
    implementation(libs.cmptoast)
    implementation(libs.uri)

    implementation(platform(libs.koin.bom))
    implementation(libs.koin.core)
    implementation(libs.koin.android)

    implementation(libs.coroutines.android)

    // The screens themselves live in :composeApp. This module only hosts them, so Compose UI comes
    // with activity-compose rather than being declared again here.
    implementation(platform(libs.compose.bom))
    implementation(libs.activity.compose)
}
