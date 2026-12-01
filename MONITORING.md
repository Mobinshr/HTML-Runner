# Diagnostics and performance monitoring

This project includes optional, consent-based Sentry monitoring.

## What is monitored

- Unhandled application crashes and Android ANRs.
- App release, Android version, device model, and crash stack traces.
- Sampled app-start / UI performance traces.
- System and process memory details when Android reports memory pressure.

The app asks for permission before initializing Sentry. Choosing **فعلاً نه** keeps telemetry disabled for that launch; the prompt can be answered on a later launch. No files, document contents, location, or entered text are intentionally collected. Sentry's default PII collection is disabled. Also enable **Prevent Storing of IP Addresses** in this Sentry project's Security & Privacy settings.

## Enable the service

1. Create a dedicated Sentry project named `HTML Runner` in your Sentry organization and copy that project's DSN. Use a separate project and DSN for each app.
2. In this GitHub repository, open **Settings → Secrets and variables → Actions → New repository secret**.
3. Create a secret named `SENTRY_DSN` and paste this repository's dedicated project DSN. Do not reuse another app's DSN.
4. Run the Android release workflow again and install the new APK.
5. On first launch, accept the in-app diagnostics prompt. Events then appear in the Sentry project.

Without the repository secret, the SDK remains inactive and no diagnostics prompt is shown.

## Performance overhead

Tracing is sampled at 10%. Continuous profiling, session replay, screenshots, and user identifiers are not enabled. Memory-pressure events are rate-limited to one per process session.
