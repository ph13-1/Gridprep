package app.revanced.patches.chrome.misc.commandline

import app.revanced.patcher.fingerprint
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * Matches the guard inside `org.chromium.base.CommandLineInitUtil` that decides
 * whether Chrome is allowed to read its command-line file
 * (`/data/local/tmp/chrome-command-line`).
 *
 * On release builds this returns `false` unless the device is debuggable or
 * developer settings are enabled, so command-line flags are normally ignored.
 * The [enableCommandLineFlagsPatch] forces it to `true`.
 *
 * The literal below (`"debug-app"`) is the developer-settings key Chrome reads
 * from `Settings.Global`. Verify it against your target Chrome version — Chrome
 * obfuscates aggressively and string constants shift between milestones.
 */
internal val commandLineDebugCheckFingerprint = fingerprint {
    accessFlags(AccessFlags.PRIVATE, AccessFlags.STATIC)
    returns("Z")
    parameters("Landroid/content/Context;")
    strings("debug-app")
}
