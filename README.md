# PremiumAds × Google AdMob NextGen — Android Example

A minimal, ready-to-run Android app that demonstrates mediating PremiumAds demand
through Google's **next-generation Mobile Ads SDK** (`ads-mobile-sdk`) using the
**PremiumAds NextGen mediation adapter**.

It loads every supported ad format from a set of demo ad units and prints the full
lifecycle (load → impression → click → reward → dismiss) to an on-screen log.

**Supported formats:** Banner · Interstitial · Rewarded · Rewarded Interstitial · App Open

> ℹ️ Native ads are not enabled in adapter `1.0.0` — the Google NextGen SDK `1.0.0`
> does not yet expose the mediation click bridge required for native. Support will
> land when the underlying SDK adds it.

## Requirements

- Android Studio (Ladybug or newer)
- JDK 17+ (the Gradle build targets JVM 17; the Gradle daemon uses a JDK 21 toolchain it auto-provisions)
- Android device or emulator on API 24+

## Getting started

```bash
git clone https://github.com/premium-ads/googleads-adapter-nextgen-example.git
cd googleads-adapter-nextgen-example
```

1. Open the project in Android Studio (or build from the CLI).
2. Create `local.properties` pointing at your Android SDK (Android Studio does this
   automatically on first open). See `local.properties.example`.
3. Run the `app` configuration on a device/emulator.
4. Tap each button to load that format and watch the log.

CLI build:

```bash
./gradlew :app:assembleDebug
```

## How it's wired

The example pulls both the Google NextGen SDK and the PremiumAds adapter straight
from Maven — no local source checkout needed.

**`settings.gradle.kts`** — add the PremiumAds Artifactory repo:

```kotlin
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        maven { url = uri("https://repo.premiumads.net/artifactory/mobile-ads-sdk/") }
    }
}
```

**`app/build.gradle.kts`** — depend on the SDK and the adapter:

```kotlin
dependencies {
    implementation("com.google.android.libraries.ads.mobile.sdk:ads-mobile-sdk:1.0.0")
    implementation("net.premiumads.sdk:admob-adapter-nextgen:1.0.0")
}
```

**Initialize the SDK** — NextGen requires `initialize` to be called off the main thread:

```kotlin
thread {
    MobileAds.initialize(
        context,
        InitializationConfig.Builder(appId).build()
    ) { status ->
        // ready to load ads
    }
}
```

See [`MainActivity.kt`](app/src/main/java/net/premiumads/sample/nextgen/MainActivity.kt)
for the complete load/show flow of every format.

## AdMob custom event configuration

In the [AdMob console](https://apps.admob.com), add a **Custom Event** for each
mediated ad unit pointing at the adapter:

| Field | Value |
|-------|-------|
| **Class Name** | `net.premiumads.sdk.adapter.nextgen.PremiumAdsNextGenAdapter` |
| **Parameter** | Your PremiumAds ad unit ID |

The same class name works for all supported formats — the adapter auto-detects the
format from the mediation request.

## Demo ad units

The IDs in `MainActivity.kt` and `AndroidManifest.xml` are PremiumAds demo units for
quick verification. **Replace them with your own AdMob app ID and ad unit IDs** before
shipping.

## Debug logging

```kotlin
PremiumAdsNextGenAdapter.setDebug(true)
```

Filter logcat:

```bash
adb logcat -s PremiumAdsAdapter:V
```

## Documentation

- [Android NextGen integration guide](https://docs.premiumads.net/v2.0/docs/google-admob-android-nextgen)
- [Test ad units](https://docs.premiumads.net/v2.0/docs/enabling-test-ads)

## Support

Contact your PremiumAds account manager or email support@premiumads.net
