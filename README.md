# SwayamAI Agent

A fresh, native Android project for an autonomous AI graphic-design agent.

## Product direction

SwayamAI Agent is intended to:
- run as a native Android application (not a browser-only PWA);
- accept a brief and reference images, then plan and execute design tasks;
- use PhotoCraft as the graphics engine through a documented, testable integration boundary;
- preserve editable project data and export PNG; PSD export will be added only when a reliable layer-preserving exporter is available;
- validate outputs and retry recoverable failures;
- support multiple explicitly configured AI providers with safe failover, checkpoints, and no quota circumvention.

## Current status

This repository starts from a clean slate. The first milestone is the Android app foundation and build automation. PhotoCraft integration, agent orchestration, provider adapters, and advanced export are later milestones and must be verified on real devices before being described as complete.

## Project structure

- `app/` — native Android application.
- `docs/ARCHITECTURE.md` — system boundaries and technical decisions.
- `docs/ROADMAP.md` — staged implementation plan.
- `.github/workflows/android-ci.yml` — Android build check.

## Build

Open this project in Android Studio and build the `app` module, or run:

```bash
gradle :app:assembleDebug
```

The Android SDK and a compatible JDK are required. GitHub Actions runs the same Gradle build in CI.

## Security

Never commit API keys, signing keys, passwords, or personal data. Provider credentials must be stored using Android Keystore-backed storage in a later implementation.
