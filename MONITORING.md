# Diagnostics and performance monitoring

This project includes optional, consent-based Sentry monitoring.

## What is monitored

- Unhandled application crashes and Android ANRs.
- App release, Android version, device model, and crash stack traces.
- Sampled app-start / UI performance traces.
- System and process memory details when Android reports memory pressure.

The app asks for permission before initializing Sentry. Choosing **فعلاً نه** keeps telemetry disabled for that launch; the prompt can be answered on a later launch. No files, document contents, location, or entered text are intentionally collected. Sentry's default PII collection is disabled.

## Enable the service

1. Create one Sentry project for the Mobinshr Android apps and copy its DSN.
2. In this GitHub repository, open **Settings → Secrets and variables → Actions → New repository secret**.
3. Create a secret named `SENTRY_DSN` and paste the DSN. The same DSN may be reused across Mobinshr projects; release/package tags distinguish each app.
4. Run the Android release workflow again and install the new APK.
5. On first launch, accept the in-app diagnostics prompt. Events then appear in the Sentry project.

Without the repository secret, the SDK remains inactive and no diagnostics prompt is shown.

## Performance overhead

Tracing is sampled at 10%. Continuous profiling, session replay, screenshots, and user identifiers are not enabled. Memory-pressure events are rate-limited to one per process session.
