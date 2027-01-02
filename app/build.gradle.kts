// Statistics Lover Play Store release: Android 16 / API 36
plugins {
    id("com.android.application")
}

// Firebase config is supplied privately at build time; keep local/CI builds buildable without it.
if (file("google-services.json").exists()) {
    apply(plugin = "com.google.gms.google-services")
}

val releaseKeystorePath = System.getenv("KEYSTORE_FILE")
val debugAppUrl = providers.gradleProperty("appUrl")
    .orElse("https://statistics-lover-git-develop-statistics-lover.vercel.app/app-start")
    .get()
val releaseAppUrl = providers.gradleProperty("releaseAppUrl")
    .orElse("https://statistics-lover.vercel.app/app-start")
    .get()

android {
    namespace = "com.statisticslover.app"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.statisticslover.app"
        minSdk = 24
        targetSdk = 36
        versionCode = 47
        versionName = "1.0.46"
    }

    flavorDimensions += "distribution"
    productFlavors {
        create("playStore") {
            dimension = "distribution"
            // Google Play manages updates. Never use the sideload APK installer in this variant.
            buildConfigField("boolean", "ENABLE_SELF_UPDATE", "false")
        }
        create("direct") {
            dimension = "distribution"
            // The private/direct distribution retains the existing user-initiated APK updater.
            buildConfigField("boolean", "ENABLE_SELF_UPDATE", "true")
        }
    }

    buildFeatures {
        buildConfig = true
    }

    signingConfigs {
        create("release") {
            if (!releaseKeystorePath.isNullOrBlank()) {
                storeFile = file(releaseKeystorePath)
                storePassword = System.getenv("KEYSTORE_PASSWORD")
                keyAlias = System.getenv("KEY_ALIAS")
                keyPassword = System.getenv("KEY_PASSWORD")
            }
        }
    }

    buildTypes {
        debug {
            buildConfigField("String", "APP_URL", "\"$debugAppUrl\"")
            applicationIdSuffix = ".debug"
            versionNameSuffix = "-debug"
        }
        release {
            if (!releaseKeystorePath.isNullOrBlank()) {
                signingConfig = signingConfigs.getByName("release")
            }
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            buildConfigField("String", "APP_URL", "\"$releaseAppUrl\"")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    implementation("androidx.appcompat:appcompat:1.7.1")
    implementation("androidx.activity:activity:1.10.1")
    implementation("androidx.core:core:1.15.0")
    implementation("androidx.core:core-splashscreen:1.2.0")
    implementation("androidx.webkit:webkit:1.14.0")
    implementation(platform("com.google.firebase:firebase-bom:35.3.0"))
    implementation("com.google.firebase:firebase-messaging")
}
