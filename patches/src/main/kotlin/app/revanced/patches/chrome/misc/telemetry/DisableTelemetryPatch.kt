package app.revanced.patches.chrome.misc.telemetry

import app.revanced.patcher.extensions.InstructionExtensions.addInstructions
import app.revanced.patcher.fingerprint
import app.revanced.patcher.patch.bytecodePatch
import app.revanced.patches.chrome.Chrome
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * Matches the guard that decides whether UMA/metrics collection is permitted.
 * On stock Chrome this reflects the "Usage & diagnostics" preference; the patch
 * hard-disables it so metrics are never gathered even if the preference is on.
 */
internal val metricsReportingEnabledFingerprint = fingerprint {
    accessFlags(AccessFlags.PUBLIC, AccessFlags.STATIC)
    returns("Z")
    strings("Uma.IsClientIdRegenerated")
}

/**
 * Disable usage & diagnostics telemetry.
 *
 * Turns off UMA metrics collection at the source, independent of the in-app
 * "Help make Chrome better" preference. A privacy-oriented setting the stock
 * app doesn't guarantee.
 */
@Suppress("unused")
val disableTelemetryPatch = bytecodePatch(
    name = "Disable telemetry",
    description = "Stops Chrome from collecting and uploading usage & diagnostics (UMA) metrics.",
) {
    compatibleWith(*Chrome.ALL_CHANNELS)

    execute {
        metricsReportingEnabledFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """,
        )
    }
}
