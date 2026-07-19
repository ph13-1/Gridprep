# Feasibility: can ReVanced meaningfully patch Google Chrome?

This document exists because the patches in this repo were initially written and
described more confidently than the facts support. Below is the honest,
sourced analysis. Short version: **ReVanced is the wrong tool for adding real
features to Chrome, and a Chromium fork is the right one.**

## 1. Chrome is not a ReVanced target

ReVanced maintains patches for a fixed roster of apps (YouTube, YouTube Music,
Reddit clients, X/Twitter, TikTok, Spotify, Photos, and similar). Chrome — and
web browsers generally — are not among them. There are app-agnostic *universal*
patches (e.g. change-package-name, disable-screen-capture-restriction,
enable-debugging) that can technically apply to almost any APK including Chrome,
but there is no maintained "Chrome patch set."

Sources:
- ReVanced patches: https://github.com/ReVanced/revanced-patches
- ReVanced patch list: https://revanced.app/patches

## 2. Most of Chrome's behavior is native C++, which ReVanced cannot reach

ReVanced Patcher operates on **Java/Dalvik bytecode** (`.dex`). The behaviors a
"feature unlock" would want to change — the feature-flag system (`FeatureList`),
web-content dark-mode rendering (Blink), and much of UMA telemetry — live in
Chrome's **native `libchrome.so`**, reached from Java only through thin JNI
bindings. You cannot patch native code with a dex bytecode patcher.

This is the core reason patches like "force web dark mode" or "disable
telemetry" in this repo are unreliable-to-impossible: the decision logic isn't
in the layer being patched.

Sources:
- Chromium Java optimization / JNI native method handling:
  https://chromium.googlesource.com/chromium/src/build/+/HEAD/android/docs/java_optimization.md

## 3. Chrome release builds are obfuscated, and fingerprints rot fast

Chrome release APKs are processed with **R8/ProGuard**: class and method names
are stripped or renamed, and many string constants are optimized away. That
makes fingerprinting (ReVanced's method-location mechanism) much harder than for
ReVanced's usual targets. Combined with Chrome's ~4-week release cadence, any
fingerprint that does resolve is likely to break on the next milestone.

**The fingerprint strings in this repo's example patches were not verified
against any real Chrome APK.** They are placeholders illustrating patch shape.

Sources:
- R8/ProGuard usage in Chrome:
  https://chromium.googlesource.com/chromium/src/build/+/HEAD/android/docs/java_optimization.md
- Chromium APK ProGuard flags:
  https://chromium.googlesource.com/chromium/src/+/HEAD/base/android/proguard/chromium_apk.flags

## 4. The flagship "command-line flags" patch is largely obsolete

The one genuinely high-value idea here — letting Chrome read
`/data/local/tmp/chrome-command-line` on a non-debuggable build to unlock its
entire flag catalog — **is already built into Chrome 135+ (2025)** as
`chrome://flags/#enable-command-line-on-non-rooted-devices`. On any current
Chrome, a user just toggles that flag (no root, no patch) and writes the file
via ADB. The patch adds value only on old (<135) Chrome versions.

Sources:
- https://www.chromium.org/developers/how-tos/run-chromium-with-flags/
- https://commandlinux.com/chrome/chrome-flags-enable-command-line-on-non-rooted-devices/

## 5. What actually delivers a feature-rich Chrome

Because the meaningful changes are native, the real-world solution is a
**Chromium fork built from source**, applying patches before compilation:

- **Cromite** (https://github.com/uazo/cromite) — maintained Bromite successor;
  built-in ad-block, anti-fingerprinting, always-incognito, external-intent
  blocking; added alpha Chrome-extension support on Android in January 2026.
- **Brave** — Chromium fork with ad/tracker blocking and extensive settings.
- Build **Chromium** yourself with source patches (the mechanism all forks use).

## What this repo is still good for

- A **correct, compilable example** of ReVanced Patcher project structure, the
  Kotlin patch DSL, and the injected-extension mechanism.
- A **learning reference** for how ReVanced patches are shaped.
- A **starting point** *if* someone wants to attempt the narrow slice that is
  feasible: Java-layer or universal patches, verified against a specific,
  pinned Chrome build — accepting that it will break on updates and cannot touch
  native features.

It is **not** a working tool for producing a feature-enhanced Chrome APK.
