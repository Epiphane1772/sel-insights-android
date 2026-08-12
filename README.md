# SEL Insights for Android

Native Kotlin and Jetpack Compose client for [SEL Insights](https://selinsights.selconsulting.io). It keeps authentication, Scotty approval, Stripe Checkout, analysis, receipts, and account security in the production server-owned flows while providing native Android navigation, loading, and connectivity controls.

## Requirements

- Android Studio
- Android SDK 36
- Android 8.0 (API 26) or later

## Run

1. Open this directory in Android Studio.
2. Unlock and connect a phone with USB debugging enabled.
3. Select the `app` run configuration and the phone.
4. Press Run.

No API keys or customer credentials are stored in the app.

## Tests

```sh
./gradlew testDebugUnitTest
./gradlew assembleDebug
```
