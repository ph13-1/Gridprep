package app.revanced.patches.chrome.misc.settings

import app.revanced.patcher.extensions.InstructionExtensions.addInstructions
import app.revanced.patcher.fingerprint
import app.revanced.patcher.patch.bytecodePatch
import app.revanced.patches.chrome.Chrome
import app.revanced.patches.chrome.EXTENSION_CLASS_DESCRIPTOR
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * Matches Chrome's `Application.onCreate`, the earliest point at which a
 * process-wide `Context` is available. We inject the settings-store bootstrap
 * here so every other patch can read user preferences.
 */
internal val applicationOnCreateFingerprint = fingerprint {
    accessFlags(AccessFlags.PUBLIC)
    returns("V")
    parameters()
    custom { method, classDef ->
        method.name == "onCreate" && classDef.superclass == "Landroid/app/Application;"
    }
}

/**
 * Initialize ReVanced settings.
 *
 * Bootstraps the injected [ChromeSettings][app.revanced.extension.chrome.ChromeSettings]
 * store so the other patches in this bundle can expose their behaviour as
 * runtime-configurable settings rather than hard-coded forces. Every feature
 * patch that reads a preference depends on this patch.
 */
@Suppress("unused")
val settingsPatch = bytecodePatch(
    name = "ReVanced settings",
    description = "Adds the ReVanced settings store that backs the extra Chrome features.",
) {
    compatibleWith(*Chrome.ALL_CHANNELS)

    // Bundles the compiled extension (ChromeSettings and friends) into the APK.
    extendWith("extensions/chrome.rve")

    execute {
        // ChromeSettings.init(this) at the top of Application.onCreate.
        applicationOnCreateFingerprint.method.addInstructions(
            0,
            """
                invoke-static { p0 }, $EXTENSION_CLASS_DESCRIPTOR->init(Landroid/content/Context;)V
            """,
        )
    }
}
