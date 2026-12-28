// 1.0.41 HD circular splash finalized
import java.net.URL
import java.net.HttpURLConnection

plugins {
    id("com.android.application")
}

val releaseKeystorePath = System.getenv("KEYSTORE_FILE")

// Razorpay's official WebView UPI Intent bridge SDK (AAR).
val razorpayWebViewAar = layout.buildDirectory.file("razorpay/tez-client-api-0.9.4.aar")
val downloadRazorpayWebViewSdk by tasks.registering {
    outputs.file(razorpayWebViewAar)
    doLast {
        val target = razorpayWebViewAar.get().asFile
        target.parentFile.mkdirs()
        val connection = URL(
            "https://rzp-1415-prod-mobile.s3.amazonaws.com/android/googlepay-sdk/tez-client-api-0.9.4.aar"
        ).openConnection() as HttpURLConnection
        connection.connectTimeout = 15_000
        connection.readTimeout = 30_000
        connection.getInputStream().use { input ->
            target.outputStream().use { output -> input.copyTo(output) }
        }
        check(target.isFile && target.length() > 0L) {
            "Razorpay WebView UPI SDK download failed."
        }
    }
}

android {
    namespace = "com.statisticslover.app"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.statisticslover.app"
        minSdk = 24
        targetSdk = 35
        versionCode = 44
        versionName = "1.0.43"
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
            buildConfigField("String", "APP_URL", "\"https://statistics-lover.vercel.app/app-start\"")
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
            buildConfigField("String", "APP_URL", "\"https://statistics-lover.vercel.app/app-start\"")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

tasks.named("preBuild") { dependsOn(downloadRazorpayWebViewSdk) }

dependencies {
    implementation("androidx.appcompat:appcompat:1.7.1")
    implementation("androidx.activity:activity:1.10.1")
    implementation("androidx.core:core:1.15.0")
    implementation("androidx.core:core-splashscreen:1.2.0")
    implementation("androidx.webkit:webkit:1.14.0")
    implementation(files(razorpayWebViewAar))
}
