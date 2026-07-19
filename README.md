# ReVanced Chrome Patches (experimental scaffold)

An experimental [ReVanced Patcher](https://github.com/revanced/revanced-patcher)
project that *explores* patching **Google Chrome for Android** to expose extra
features and settings.

> [!WARNING]
> **Read this before assuming anything here works.** This repository is an
> honest scaffold and learning exercise, **not** a working, verified patch
> bundle. The example patches use **placeholder fingerprints that have not been
> verified against any real Chrome APK**, and — more importantly — Chrome is a
> poor fit for ReVanced for structural reasons (see
> [FEASIBILITY.md](./FEASIBILITY.md)). If your goal is a Chrome with extra
> features *today*, a Chromium fork such as **[Cromite](https://github.com/uazo/cromite)**
> or **Brave** is the approach that actually delivers it. Details below.

## The honest summary

- **What is real here:** the project structure, the ReVanced Patcher DSL usage
  (Patcher `21.0.0`), the Gradle build, and the injected Java extension. These
  compile and reflect how a real ReVanced bundle is organized.
- **What is *not* real:** the patches' fingerprints (the string constants that
  locate Chrome's methods) are **illustrative placeholders**, not verified
  matches. Applying this bundle as-is will most likely fail to resolve.
- **Why Chrome is hard:** most of the behavior these patches target (feature
  flags, dark-mode rendering, telemetry) lives in Chrome's **native C++**
  layer, which ReVanced — a Java/dex bytecode patcher — **cannot reach**. Chrome
  release builds are also R8/ProGuard-obfuscated and ship ~every 4 weeks, so
  fingerprints are hard to write and rot quickly. See
  [FEASIBILITY.md](./FEASIBILITY.md) for the full analysis.

> [!IMPORTANT]
> This repository ships **patches (source code)**, not a modified Chrome APK.
> Nothing here redistributes Google Chrome. Following the ReVanced model, you
> would apply patches yourself to a copy of Chrome you already have, for your own
> use. No ads are removed, no payments are bypassed, and no security controls are
> defeated.

## Example patches (unverified)

These are written as teaching examples of the *shape* of a ReVanced patch. Treat
every fingerprint as a `TODO: verify against target APK`.

| Example patch | What it would do | Reality check |
| --- | --- | --- |
| **Enable command-line flags** | Force Chrome to read `chrome-command-line` on non-debuggable builds | **Largely obsolete:** Chrome 135+ ships this natively at `chrome://flags/#enable-command-line-on-non-rooted-devices` — no patch or root needed. |
| **Disable telemetry** | Stop UMA metrics collection | UMA is substantially native; a Java-layer patch may not fully disable it. Unverified fingerprint. |
| **Force web dark mode** | Render all sites dark | Web-content darkening is a Blink (native) feature; the Java toggle may not exist as fingerprinted. Unverified. |
| **Default to desktop site** | New tabs in desktop mode | Plausible Java-layer target, but fingerprint unverified. |
| **ReVanced settings** | Inject an on-device settings store | The extension mechanism is real; wiring it into Chrome's `Application.onCreate` is unverified. |

### The command-line flag approach (works *without* this repo)

The single most useful "extra settings" lever for Chrome needs no patching on a
current version. Enable `chrome://flags/#enable-command-line-on-non-rooted-devices`,
then (via ADB) write a file at:

```
/data/local/tmp/chrome-command-line
```

with a leading placeholder token followed by your switches, e.g.:

```
_ --enable-features=SomeFeature --force-dark-mode
```

Force-stop and relaunch Chrome. Browse `chrome://flags` for the feature catalog.
This is a genuinely useful power-user path and requires nothing from this repo.

## If you actually want a feature-rich Chrome

Because the interesting behavior is native, the real-world solution is a
**Chromium fork built from source**, not an after-the-fact APK patch:

- **[Cromite](https://github.com/uazo/cromite)** — maintained Bromite successor,
  built-in ad-block, anti-fingerprinting, always-incognito, and (as of Jan 2026)
  alpha Chrome-extension support on Android.
- **Brave** — Chromium fork with ad/tracker blocking and many settings.
- Build **Chromium** yourself and apply source patches (how all of the above
  work).

## Building the scaffold

Written against the [ReVanced Patcher](https://github.com/revanced/revanced-patcher).

### Prerequisites

- JDK 11+
- A GitHub token with `read:packages` scope (GitHub Packages hosts the Patcher).
  Put it in `~/.gradle/gradle.properties` or export it:

  ```properties
  gpr.user=your-github-username
  gpr.key=ghp_yourtoken
  ```

  (`GITHUB_ACTOR` / `GITHUB_TOKEN` environment variables also work in CI.)

### Compile

```bash
./gradlew build
```

This builds the patches module and the injected extension. It does **not**
produce a working patched Chrome — the fingerprints must be verified against a
real Chrome APK first (see FEASIBILITY.md).

## Project layout

```
.
├── FEASIBILITY.md                   # Honest analysis of what is/isn't possible
├── patches/                         # ReVanced patches (Kotlin) — EXAMPLES, unverified
│   └── src/main/kotlin/app/revanced/patches/chrome/
│       ├── Constants.kt             # Supported Chrome channels
│       ├── misc/commandline/        # Enable command-line flags (mostly obsolete)
│       ├── misc/telemetry/          # Disable UMA metrics (unverified)
│       ├── misc/settings/           # Injects the settings store extension
│       ├── layout/darkmode/         # Force web dark mode (unverified)
│       └── layout/desktopmode/      # Default to desktop site (unverified)
└── extension/                       # Code injected into the patched APK (Java)
    └── src/main/java/app/revanced/extension/chrome/
        └── ChromeSettings.java      # On-device settings store
```

## License

[GNU GPL v3](./LICENSE), the same license ReVanced uses.
