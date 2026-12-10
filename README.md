# Classroom 32

A private, offline-first Android study coach for UPSC Civil Services (Prelims), NEET, SQL and Python.
It plans your week, quizzes you, brings topics back on a spaced schedule and reports your progress.
An optional online build can use an AI provider you choose, with your own API key.

Specification: `CLASSROOM 32_ Complete Secure Development Blueprint (.md).md`.
This repository implements **Phase 0 (security baseline) and Phase 1 (academic MVP)** of that blueprint.

> **Status:** the source was written without a local Android toolchain. It has **not been compiled or
> tested yet**. The first GitHub Actions run is the first real build. See `docs/gate-report.md`.

## Get the APK from GitHub (no Android Studio needed)

1. Create an empty repository on GitHub (private is fine).
2. In this folder (`classroom32`), run:
   ```
   git init
   git add .
   git commit -m "Classroom 32"
   git branch -M main
   git remote add origin https://github.com/<you>/<repo>.git
   git push -u origin main
   ```
3. Open the **Actions** tab. The **Build APK** workflow starts by itself. You can also run it with
   **Run workflow**.
4. When the run finishes, open it and download the artifacts at the bottom:
   - `classroom32-offline-apk`: the offline build. No internet permission at all.
   - `classroom32-online-apk`: the same app plus the opt-in AI provider screen.
   - `gate-reports`: the permission lists, dependency lists and test reports.
5. Unzip, copy the `.apk` to your phone and install it (allow "install unknown apps" for your file manager).

If a step fails, open the failed step in the run log and send me the error text.

The two builds can be installed side by side (the online one has the id suffix `.online`).

## Add your own syllabus and questions

Put CSV or JSON files in `content/` (see `content/README.md`), push, and download the new APK.
Or import one file inside the app: **Settings > My Content**.
Only questions that say `VERIFIED` and give a `source` and `license` count toward official scores.
The bundled questions are original samples, labelled "sample, unverified". They are for trying the app.
They are **not** previous-year questions and are not a complete question bank.

## Use an AI provider (online build only)

Settings > AI settings. Type a provider name (OpenAI, Claude, Gemini, Groq) or any other name for a
custom OpenAI-compatible server (needs an `https://` base URL and a model name). Paste your API key,
read the consent screen and agree. Default model names may be out of date. Replace them with a current one
from your provider. To add a provider in code, write one class that implements `AiProvider` and add it to
`aiProviders()` in `android/app/src/onlineOptIn/.../AiBackend.kt`.

## What is in the build

| Area | Status |
|---|---|
| Onboarding, optional app lock, privacy pledge | built |
| Planner (weighted priority, prerequisites, buffer, reschedule of missed blocks) | built |
| Study timer with crash recovery | built |
| Daily, weekly and monthly quizzes, negative marking, crash-safe submit | built |
| Active recall and spaced review, mastery estimate | built |
| Daily and weekly reports with saved snapshots | built |
| Offline scripted teacher | built |
| Opt-in AI teacher, explanations, practice-question generation | built (online build) |
| 32 simulated classmates, 3D classroom, focus mode, app hiding or locking | **not built** (later phases) |

## Layout

```
android/            Gradle project (module app, flavors offline and onlineOptIn)
content/            your syllabus and question files, bundled into the APK
docs/               threat model, permissions, dependencies, gate report
tests/security/     manifest fixtures used by the CI self-test
.github/workflows/  APK build and security gates
```

Unlike blueprint section 10, the code is one Gradle module with packages instead of many modules.
This keeps the build simple and the dependency list short.

## Build locally

Install JDK 17, the Android SDK and Gradle 8.9, then run in `android/`:
`gradle assembleOfflineDebug assembleOnlineOptInDebug checkManifests checkDependencies testOfflineDebugUnitTest`.
No Gradle wrapper jar is committed. Run `gradle wrapper` once if you want one.
