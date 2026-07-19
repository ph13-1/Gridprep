package app.revanced.patches.chrome.misc.commandline

import app.revanced.patcher.extensions.InstructionExtensions.addInstructions
import app.revanced.patcher.patch.bytecodePatch
import app.revanced.patches.chrome.Chrome

/**
 * Enable Chrome command-line flags.
 *
 * Chrome exposes an enormous surface of experimental features and settings
 * through command-line switches (the same ones normally reachable only via
 * `chrome://flags` or a rooted device). On stock release builds these are
 * ignored: Chrome refuses to read its command-line file unless the build is
 * debuggable.
 *
 * This patch removes that restriction so the user can drop their own flags into
 *
 *     /data/local/tmp/chrome-command-line
 *
 * for example:
 *
 *     _ --enable-features=ReadAloud,TabGroupsContinuation --force-dark-mode
 *
 * and have them take effect on the patched (non-debuggable) build. This is the
 * single highest-leverage patch in the bundle: it turns Chrome's entire flag
 * catalog into user-configurable settings.
 */
@Suppress("unused")
val enableCommandLineFlagsPatch = bytecodePatch(
    name = "Enable command-line flags",
    description = "Lets you enable any Chrome experimental feature or setting via " +
        "the chrome-command-line file, even on a non-debuggable build.",
) {
    compatibleWith(*Chrome.ALL_CHANNELS)

    execute {
        // Force the "is command line allowed?" guard to return true unconditionally.
        commandLineDebugCheckFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x1
                return v0
            """,
        )
    }
}
