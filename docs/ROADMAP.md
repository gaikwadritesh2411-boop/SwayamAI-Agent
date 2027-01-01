# Roadmap

## Milestone 0 — clean foundation
- [x] Create a new, independent repository.
- [x] Add a native Kotlin + Jetpack Compose Android app shell.
- [x] Add a basic Android CI build workflow.
- [ ] Verify the build in CI and resolve any dependency/toolchain issues.

## Milestone 1 — usable Android workspace
- [ ] Reference-image import using Android Photo Picker.
- [ ] Brief editor, project creation, local project persistence, and task history.
- [ ] Task state model with resumable checkpoints.
- [ ] Accessible Marathi, Hindi, and English UI text.

## Milestone 2 — agent core
- [ ] Structured task planner and tool registry.
- [ ] Safe execution loop with explicit step logs.
- [ ] Cancellation, pause/resume, retries, and checkpoint recovery.
- [ ] Output validation and correction loop.

## Milestone 3 — AI providers
- [ ] Provider-neutral request/response model.
- [ ] Secure API credential storage.
- [ ] Configurable providers and model selection.
- [ ] Bounded retries, backoff, budget limits, and authorized provider failover.
- [ ] Clear distinction between ChatGPT subscription and API billing.

## Milestone 4 — PhotoCraft
- [ ] Audit the chosen PhotoCraft source and Android runtime.
- [ ] Confirm the Android automation surface and licensing.
- [ ] Implement and test the PhotoCraft adapter.
- [ ] Round-trip a simple design project and export a PNG.

## Milestone 5 — professional graphic design
- [ ] Editable layers and typography controls.
- [ ] Marathi/Hindi font handling and text shaping tests.
- [ ] Face/logo preservation and asset placement checks.
- [ ] Reference-guided layout and visual validation.
- [ ] Layered interchange format; evaluate PSD export.

## Release gates
No milestone is complete until it builds, its behavior is tested, and limitations are documented. A GitHub commit alone is not proof that an Android APK works on the user's device.
