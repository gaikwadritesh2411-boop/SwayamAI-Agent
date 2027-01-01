# SwayamAI Agent

A native Android application for a mobile autonomous AI graphic-design workflow.

## Current implementation

- Native Android / Jetpack Compose interface with Home, Agent, Projects and Settings.
- Gemini API adapter (gemini-3.8-flash) that converts Marathi, Hindi or English briefs into a design execution plan.
- Provider API key encrypted locally with an AES-GCM key held in Android Keystore.
- Reference image selection using Android's system photo picker.
- Optional hand-off of a selected image to the separately installed PhotoCraft Android app through Android content-sharing permission.
- GitHub Actions builds a debug APK and runs unit tests.

## Important current limitations

- The AI currently plans a design; it does not yet autonomously render or edit a final banner.
- PhotoCraft connection is an external app hand-off, not an embedded PhotoCraft engine. The editor must be installed separately. The integration uses an unofficial Android port and is not endorsed by upstream PhotoCraft maintainers.
- Multi-provider failover, persistent execution checkpoints, in-app layered editing, automated visual QA, and reliable PSD export are not complete.
- A Gemini API key and active Google AI API quota are required for live AI requests. ChatGPT subscriptions do not include Gemini API credits.

## Configure Gemini

1. Open SwayamAI Agent → More.
2. Use “Google AI Studio मधून API key घ्या” to open the official API-key page.
3. Create a key in your own Google account.
4. Paste it into the password-style Gemini API Key field and save it.
5. Return to Agent and submit a brief.

The key is encrypted with Android Keystore and is not included in source control. Do not paste API keys into chats or public issues. API usage is subject to Google's quota, availability and billing rules. The app performs one bounded retry for transient errors and does not retry quota-limit responses.

## PhotoCraft

SwayamAI can pass a selected reference image to the separate PhotoCraft Android application. If PhotoCraft is not installed, the app opens the community Android port's releases page. The current community port is an ARM64 Android prototype; check release notes and device compatibility before installing.

## Build

GitHub Actions builds the debug APK with JDK 17, Android SDK 35 and Gradle 8.9.

    gradle :app:assembleDebug
    gradle :app:testDebugUnitTest

The Android SDK and a compatible JDK are required.

## Security

Never commit API keys, signing keys, passwords, or personal data. Provider credentials are stored using Android Keystore-backed AES-GCM encryption. The app uses HTTPS for provider calls.