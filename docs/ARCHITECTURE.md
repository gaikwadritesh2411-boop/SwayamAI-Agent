# Architecture

## Principles

1. Native-first Android application. The UI is Kotlin + Jetpack Compose.
2. The agent must be observable: show plan, current step, tool result, and recoverable errors.
3. Work is checkpointed. A process restart must not silently discard a design task.
4. Provider failover is policy-based and transparent. It may switch only to a configured provider/key that the user is authorized to use.
5. PhotoCraft integration is behind an adapter. The app must not assume the desktop CLI, MCP server, or JSON control channel is available in an Android build until verified.

## Planned modules

- **Android UI** — brief entry, reference-image selection, task progress, preview, project history, settings.
- **Agent Orchestrator** — converts the brief into a structured plan, schedules tools, tracks task state, requests confirmation for destructive actions.
- **Provider Router** — provider adapters, health checks, bounded retries, backoff, budget controls, and failover between configured providers.
- **Design Project Model** — editable document, layers, text, asset references, canvas dimensions, and versioned checkpoints.
- **PhotoCraft Adapter** — capability detection and a narrow command interface to the selected PhotoCraft runtime.
- **Validation** — checks dimensions, missing assets, text overflow, output readability, and export integrity.
- **Export** — PNG first; layered interchange next; PSD only after a tested PSD writer or compatible exporter is selected.

## Provider failover safety

A rate limit or temporary provider outage can trigger bounded backoff and then a switch to another configured provider. Authentication errors, invalid requests, policy refusals, and exhausted user budgets must not be hidden by endless retries. The app must never rotate identities or accounts to evade a provider's quota or rate limits. ChatGPT subscriptions are not API keys; API access and billing are separate.

## PhotoCraft integration gate

Before integrating, inspect the exact upstream revision, Android port status, license obligations, build requirements, and exposed automation interface. Keep upstream code attribution and license notices. If no stable Android automation API exists, add a small explicit bridge rather than pretending the desktop interface works on Android.

## Security

- Do not store provider secrets in source control or plain preferences.
- Use Android Keystore-backed encryption for local credentials.
- Redact secrets from logs and crash reports.
- Treat imported images and documents as untrusted input.
- Keep user project files local by default; disclose any cloud processing.

## Current implementation

The repository currently contains only the initial Compose shell and build configuration. No AI provider, autonomous tool execution, PhotoCraft runtime, PSD export, or API key storage is implemented yet.
