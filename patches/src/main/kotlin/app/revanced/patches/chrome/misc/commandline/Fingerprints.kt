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
 * PLACEHOLDER / UNVERIFIED — the literal below (`"debug-app"`) is a guess, not a
 * confirmed match. Note also that Chrome 135+ ships this capability natively
 * (`chrome://flags/#enable-command-line-on-non-rooted-devices`), so on current
 * Chrome this patch is largely redundant. See FEASIBILITY.md.
 */
internal val commandLineDebugCheckFingerprint = fingerprint {
    accessFlags(AccessFlags.PRIVATE, AccessFlags.STATIC)
    returns("Z")
    parameters("Landroid/content/Context;")
    strings("debug-app")
}
