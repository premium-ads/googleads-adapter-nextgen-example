plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "net.premiumads.sample.nextgen"
    compileSdk = 35

    defaultConfig {
        applicationId = "net.premiumads.sample.nextgen"
        minSdk = 24
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
}

dependencies {
    // Google Mobile Ads NextGen SDK
    implementation("com.google.android.libraries.ads.mobile.sdk:ads-mobile-sdk:1.0.0")
    // PremiumAds mediation adapter (NextGen) — published to repo.premiumads.net
    implementation("net.premiumads.sdk:admob-adapter-nextgen:1.0.0")
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("com.google.android.material:material:1.12.0")
    implementation("androidx.constraintlayout:constraintlayout:2.1.4")
}
