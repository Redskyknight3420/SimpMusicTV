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

fun buildSecret(name: String): String = "\"${localProperties.getProperty(name).orEmpty()}\""

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.compose.compiler)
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
        // The first build that somewhat works: every page is reachable with the D-pad and every
        // control on them does something.
        versionName = "1.0.0"
        ndk {
            abiFilters += listOf("armeabi-v7a", "arm64-v8a", "x86_64")
        }

        // The full build carries its own keys, as the phone app does; FOSS carries none and the
        // corresponding settings hide themselves. TV must not ship upstream's keys.
        buildConfigField("String", "sentryDsn", if (isFullBuild) buildSecret("SENTRY_DSN") else "\"\"")
        buildConfigField("String", "lastfmApiKey", if (isFullBuild) buildSecret("LASTFM_API_KEY") else "\"\"")
        buildConfigField("String", "lastfmSecret", if (isFullBuild) buildSecret("LASTFM_SECRET") else "\"\"")
        buildConfigField("String", "discordClientId", if (isFullBuild) buildSecret("DISCORD_CLIENT_ID") else "\"\"")
    }

    buildTypes {
        release {
            // R8 stays off until keep rules for the full Compose UI have been tested.
            isMinifyEnabled = false
        }
        // Debug carries the SAME id and name as the release build, with no ".dev" suffix on either.
        // The 1.0.0 APK everyone installs is this build, because it is the signed one — an id of
        // its own would have left every user's account and settings behind the day a signed release
        // arrived, and the two would have sat on the TV as two different apps.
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
    implementation(libs.foundation)
    implementation(libs.compose.ui)
    implementation(libs.compose.material3)
    implementation(libs.koin.compose)
    implementation(libs.koin.compose.viewmodel)
    implementation(libs.androidx.lifecycle.runtimeCompose)
    implementation(libs.navigation.compose)
    implementation(libs.coil.compose)
    implementation(libs.coil.network.okhttp)

    // The picture of a music video is a Media3 Compose surface over the session player, and that
    // surface is the library's own Compose UI rather than the View it replaced on a phone.
    implementation(libs.media3.compose)
}
