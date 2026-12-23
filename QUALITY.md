# Quality Assurance Standard

This repository follows the Mobin Apps QA baseline.

## Automated checks

The **Quality Gate** workflow runs for pull requests targeting `main`, every push to `main`, and manual dispatch. The check is named **Quality Gate / quality**.

- Verify that the application version and version code are valid in the Gradle build configuration. The README is maintained as a stable product overview and is not used as release metadata.
- Run the project's automated test suite.
- Compile the app and build a debug APK without using release-signing secrets.
- Build the production React/Vite smoke-test sample on Node.js 26 and verify generated assets.
- The release workflow independently runs its release build, APK identity checks, and permanent signing-certificate verification before publishing.

## Project-specific automated commands

- `gradle testDebugUnitTest`
- `gradle assembleDebug`

## Manual device checks still required

These checks cannot be fully simulated by GitHub-hosted CI:

- اجرای فایل‌های HTML/CSS/JavaScript محلی و پروژه‌های چندفایلی
- انتخاب فایل و پوشه، ذخیره‌سازی و اجرای پروژه‌های Vite/React روی دستگاه واقعی
- بررسی خروج از تمام‌صفحه، چرخش صفحه و بازیابی پس از بستن برنامه

## Release rule

A release must not be published when the metadata check, unit tests, compilation, APK packaging, or release-signature verification fails. Passing CI does not replace testing on physical Android devices.

The React/Vite sample pins its direct dependencies so Dependabot can resolve the installed Vite line without guessing from a floating version range. Dependabot monitors npm, Gradle, and GitHub Actions dependencies weekly.
