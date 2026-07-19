package app.revanced.patches.chrome

/**
 * Package names of the officially supported Chrome distribution channels.
 *
 * A user applies these patches to their own copy of the Chrome APK. The stable
 * channel (`com.android.chrome`) is the primary target; the others are declared
 * so the same patch bundle can be applied to Beta/Dev/Canary builds.
 */
internal object Chrome {
    const val STABLE = "com.android.chrome"
    const val BETA = "com.chrome.beta"
    const val DEV = "com.chrome.dev"
    const val CANARY = "com.chrome.canary"

    val ALL_CHANNELS = arrayOf(STABLE, BETA, DEV, CANARY)
}

/** Fully-qualified name of the injected extension entry point. */
internal const val EXTENSION_CLASS_DESCRIPTOR = "Lapp/revanced/extension/chrome/ChromeSettings;"
