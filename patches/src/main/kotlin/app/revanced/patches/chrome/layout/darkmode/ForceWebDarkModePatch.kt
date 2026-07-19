package app.revanced.patches.chrome.layout.darkmode

import app.revanced.patcher.extensions.InstructionExtensions.addInstructions
import app.revanced.patcher.fingerprint
import app.revanced.patcher.patch.bytecodePatch
import app.revanced.patches.chrome.Chrome
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * Matches the method that reports whether "Darken websites" (web-contents dark
 * mode) is enabled for the current profile. Chrome gates this behind a settings
 * toggle that itself only appears when dark theme is active; forcing the check
 * to `true` applies dark rendering to every page regardless of that toggle.
 */
internal val webContentsDarkModeEnabledFingerprint = fingerprint {
    accessFlags(AccessFlags.PUBLIC, AccessFlags.STATIC)
    returns("Z")
    parameters("Landroid/content/Context;")
    // Feature-flag string Chrome checks for the web-contents darkening feature.
    strings("DarkenWebsitesCheckboxInThemesSetting")
}

/**
 * Force web dark mode.
 *
 * Makes Chrome render all web content in dark mode ("Darken websites")
 * unconditionally, without the user having to hunt for the setting — which on
 * stock Chrome is hidden unless the app theme is already dark.
 */
@Suppress("unused")
val forceWebDarkModePatch = bytecodePatch(
    name = "Force web dark mode",
    description = "Renders all websites in dark mode regardless of the site's own theme.",
    use = false, // Off by default; the user opts in when selecting patches.
) {
    compatibleWith(*Chrome.ALL_CHANNELS)

    execute {
        webContentsDarkModeEnabledFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x1
                return v0
            """,
        )
    }
}
