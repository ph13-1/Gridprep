package app.revanced.extension.chrome;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Backing store and accessor for the settings this patch bundle adds to Chrome.
 *
 * Patches inject calls to these static methods at the relevant decision points
 * in Chrome so that behaviour becomes user-configurable at runtime instead of
 * being hard-forced by the patch. Values are persisted in a private
 * SharedPreferences file that the injected settings screen reads and writes.
 *
 * Keeping the logic here (rather than as raw smali in each patch) means the
 * patches stay tiny and the interesting behaviour is normal, testable Java.
 */
public final class ChromeSettings {

    private static final String PREFERENCES_NAME = "revanced_chrome";

    // Setting keys. Mirrored by the injected preference screen.
    public static final String KEY_FORCE_WEB_DARK_MODE = "force_web_dark_mode";
    public static final String KEY_DEFAULT_DESKTOP_SITE = "default_desktop_site";
    public static final String KEY_DISABLE_TELEMETRY = "disable_telemetry";
    public static final String KEY_ENABLE_COMMAND_LINE = "enable_command_line";

    private static SharedPreferences preferences;

    private ChromeSettings() {}

    /**
     * Called once from Chrome's Application.onCreate (injected by the settings
     * patch) so later accessors have a Context to work with.
     */
    public static void init(Context context) {
        preferences = context.getApplicationContext()
                .getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE);
    }

    public static boolean getBoolean(String key, boolean defaultValue) {
        if (preferences == null) return defaultValue;
        return preferences.getBoolean(key, defaultValue);
    }

    public static void putBoolean(String key, boolean value) {
        if (preferences == null) return;
        preferences.edit().putBoolean(key, value).apply();
    }
}
