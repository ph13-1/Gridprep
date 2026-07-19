# ReVanced Chrome Patches

A [ReVanced](https://revanced.app) patch bundle for **Google Chrome for Android**
that unlocks extra features and settings normally hidden or disabled in the
stock app.

> [!IMPORTANT]
> This repository ships **patches (source code)**, not a modified Chrome APK.
> Nothing here redistributes Google Chrome. Following the ReVanced model, you
> apply these patches yourself to a copy of Chrome you already have on your own
> device, for your own use. No ads are removed, no payments are bypassed, and no
> security controls are defeated — the patches only surface features and
> preferences that already exist inside Chrome.

## What you get

| Patch | Default | What it does |
| --- | --- | --- |
| **Enable command-line flags** | on | Lets you turn on *any* Chrome experimental feature or switch via the `chrome-command-line` file, even on a non-debuggable build. This is the big one — it exposes Chrome's entire flag catalog as user settings. |
| **ReVanced settings** | on | Adds a small on-device settings store (injected as an extension) that backs the runtime toggles below. |
| **Disable telemetry** | on | Stops UMA usage & diagnostics metrics from being collected and uploaded, independent of the in-app preference. |
| **Force web dark mode** | off | Renders every website in dark mode ("Darken websites") without hunting for the hidden setting. |
| **Default to desktop site** | off | Opens every new tab in desktop-site mode by default. |

Patches marked *off* are opt-in — you select them when building. This is the
standard ReVanced UX: the set of patches you apply *is* your feature selection.

### Using command-line flags after patching

Once the **Enable command-line flags** patch is applied, drop a file at:

```
/data/local/tmp/chrome-command-line
```

whose contents are a leading placeholder token followed by your switches, e.g.:

```
_ --enable-features=ReadAloud,TabGroupsContinuation --force-dark-mode --top-controls-hide-threshold=0
```

Restart Chrome and the flags take effect. Browse `chrome://flags` for the full
list of feature names.

## Building

These patches are written against the [ReVanced Patcher](https://github.com/revanced/revanced-patcher).

### Prerequisites

- JDK 11+
- A GitHub token with the `read:packages` scope (GitHub Packages hosts the
  Patcher artifact). Put it in `~/.gradle/gradle.properties` or export it:

  ```properties
  gpr.user=your-github-username
  gpr.key=ghp_yourtoken
  ```

  (`GITHUB_ACTOR` / `GITHUB_TOKEN` environment variables also work, e.g. in CI.)

### Build the patch bundle

```bash
./gradlew build
```

This produces the patches jar under `patches/build/libs/` and compiles the
injected extension in `extension/`.

### Apply the patches

Use the [ReVanced CLI](https://github.com/revanced/revanced-cli) against a copy
of the Chrome APK on your machine:

```bash
java -jar revanced-cli.jar patch \
  --patch-bundle patches/build/libs/patches.jar \
  --out chrome-revanced.apk \
  com.android.chrome.apk
```

Then install the result on your own device.

## Project layout

```
.
├── patches/                         # The ReVanced patches (Kotlin)
│   └── src/main/kotlin/app/revanced/patches/chrome/
│       ├── Constants.kt             # Supported Chrome channels
│       ├── misc/commandline/        # Enable command-line flags (flagship)
│       ├── misc/telemetry/          # Disable UMA metrics
│       ├── misc/settings/           # Injects the settings store extension
│       ├── layout/darkmode/         # Force web dark mode
│       └── layout/desktopmode/      # Default to desktop site
└── extension/                       # Code injected into the patched APK (Java)
    └── src/main/java/app/revanced/extension/chrome/
        └── ChromeSettings.java      # On-device settings store
```

## A note on fingerprints

ReVanced patches locate the methods they modify with **fingerprints** (string
constants, signatures, access flags). Chrome is heavily obfuscated and ships a
new build roughly every four weeks, so a fingerprint that resolves on one
milestone may miss on the next. Each fingerprint in this repo documents the
signal it keys off and where to look if it stops resolving. Treat the string
constants as *starting points* to verify against your target Chrome version —
this is normal maintenance for any ReVanced bundle, not a bug.

## License

[GNU GPL v3](./LICENSE), the same license ReVanced uses.
