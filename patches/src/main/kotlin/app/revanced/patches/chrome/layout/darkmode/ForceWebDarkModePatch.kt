package app.revanced.patches.chrome.layout.darkmode

import app.revanced.patcher.extensions.InstructionExtensions.addInstructions
import app.revanced.patcher.fingerprint
import app.revanced.patcher.patch.bytecodePatch
import app.revanced.patches.chrome.Chrome
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * PLACEHOLDER / UNVERIFIED fingerprint — not confirmed against any real Chrome
 * APK. Web-content darkening is largely a Blink (native) feature, so a Java-layer
 * target of this shape may not even exist. See FEASIBILITY.md.
 *
 * Intended to match the method that reports whether "Darken websites"
 * (web-contents dark mode) is enabled for the current profile.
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
