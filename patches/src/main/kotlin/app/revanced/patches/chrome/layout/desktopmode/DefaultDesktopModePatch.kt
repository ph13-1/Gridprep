package app.revanced.patches.chrome.layout.desktopmode

import app.revanced.patcher.extensions.InstructionExtensions.addInstructions
import app.revanced.patcher.fingerprint
import app.revanced.patcher.patch.bytecodePatch
import app.revanced.patches.chrome.Chrome
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * Matches the accessor that returns the global "Request desktop site" default
 * for new tabs. Chrome defaults this to `false` (mobile). Forcing it to `true`
 * makes every new tab load the desktop version of a site.
 */
internal val desktopModeDefaultFingerprint = fingerprint {
    accessFlags(AccessFlags.PUBLIC)
    returns("Z")
    parameters()
    strings("desktop_site.peripheral")
}

/**
 * Default to desktop site.
 *
 * Exposes a new-tab default that stock Chrome only offers as a per-site or
 * manual toggle: open every new tab in "Desktop site" mode.
 */
@Suppress("unused")
val defaultDesktopModePatch = bytecodePatch(
    name = "Default to desktop site",
    description = "Requests the desktop version of every website by default in new tabs.",
    use = false,
) {
    compatibleWith(*Chrome.ALL_CHANNELS)

    execute {
        desktopModeDefaultFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x1
                return v0
            """,
        )
    }
}
