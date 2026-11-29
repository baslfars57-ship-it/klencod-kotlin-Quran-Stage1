# Quran — Stage 1

Native Android app (Kotlin + Jetpack Compose), min Android 9 (API 28), offline reading after install. No INTERNET permission, Firebase, KSP, Node, Room, or Google Services.

## Build via GitHub Actions
1. Upload this folder's contents to a GitHub repository (branch `main`).
2. Open Actions > Build Quran APK > Run workflow (or push to main).
3. Download artifact `Quran-debug-apk`, extract, install APK.

First build requires network access in GitHub Actions to download the Quran JSON from AlQuran Cloud and Gradle dependencies. Data is validated (114 surahs, expected ayah counts, 6236 verses, basic text checks) and bundled into APK assets. App itself has no Internet permission.

This validation is structural, not a proof of orthographic authenticity; compare source text against a trusted Mushaf before publishing. API source: AlQuran Cloud Uthmani endpoint.

## Optional local data
Place a compatible AlQuran Cloud JSON response at `quran-data/quran.json` (the raw API response, with `data.surahs[].ayahs[]`) to bypass downloading the data during build.
