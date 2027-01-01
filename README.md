# SwayamAI Agent

A native Android AI-assisted graphic-design app.

## Implemented in the current branch

- Native Android / Jetpack Compose interface with Home, Agent, Projects and Settings.
- Multi-provider settings: users can add provider name, HTTPS endpoint, model ID and API key; enable/disable profiles; select a preferred provider.
- AES-GCM encrypted provider-profile storage using an Android Keystore key.
- Auto Switch setting defaults to ON. When enabled, the app can try another enabled, user-configured provider after a failed request. It never rotates accounts or bypasses provider quotas. When OFF, only the selected provider is attempted.
- OpenAI Chat Completions-compatible text adapter for OpenAI API, Gemini's OpenAI-compatible endpoint, and compatible custom gateways.
- Gemini image-generation adapter using a Gemini image model; generated PNG files are saved to Pictures/SwayamAI through MediaStore.
- Reference image selection and external PhotoCraft hand-off.
- GitHub Actions builds a debug APK and runs unit tests.

## Provider setup

Open SwayamAI → More → AI Providers.

For Gemini, an example configuration is:
- Endpoint: `https://generativelanguage.googleapis.com/v1beta/openai`
- Model: choose a model supported by your Google AI API account.

For OpenAI, an example configuration is:
- Endpoint: `https://api.openai.com/v1`
- Model: choose a model enabled for your OpenAI API account.

For another provider, use its HTTPS OpenAI Chat Completions-compatible base endpoint and model ID. Some services use different request formats and will need a dedicated adapter; arbitrary API URLs are not automatically compatible.

API keys are stored encrypted on the device using Android Keystore-backed AES-GCM. Never paste keys into chats or commit them to source control.

**Billing note:** ChatGPT Plus/Pro subscriptions do not include OpenAI API credits. OpenAI API access and billing are separate. Gemini API usage is also subject to Google's quota and billing rules.

## Current limitations — do not mistake these for completed features

- Gemini image rendering is wired to the Agent screen and saves PNG output, but it has not yet been validated against a live API key and physical Android device in this repository's CI.
- Image generation currently uses Gemini. Other configured providers are used for text planning; their image-generation APIs vary and are not yet integrated.
- Generated output is a flattened PNG. A full native multi-layer banner editor, layer manipulation and round-trip editing are not yet implemented.
- PhotoCraft is currently launched as a separate Android app with an image hand-off. Its Rust/egui engine is **not embedded** inside SwayamAI.
- Automated visual QA with an image-correction loop, durable task checkpoints, undo/redo and PSD export are not yet complete.
- A compatible provider, valid API key, model access, network connection and provider quota are required. Auto Switch only tries profiles the user has explicitly configured and enabled.

## PhotoCraft engine integration

The Android PhotoCraft community ports are Rust/egui applications with Android-specific native shells and build requirements. Embedding the engine inside this Compose app requires integrating and building the native Rust engine and Android host, not merely adding an app-launch intent. Current code does not claim that integration is complete. See the community port and its build notes before attempting a native merge:
- https://github.com/morte2437/photocraft-android
- https://github.com/Idea-atmosphere/PhotoDroid

## Build

GitHub Actions builds the debug APK with JDK 17, Android SDK 35 and Gradle 8.9.

    gradle :app:assembleDebug
    gradle :app:testDebugUnitTest

The Android SDK and a compatible JDK are required.
