package derpibooru.derpy.storage;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Stores the Derpibooru API key and the selected filter ID.
 * <p>
 * Derpibooru's HTML pages are protected by an anti-bot challenge that a native
 * HTTP client cannot pass, so the app authenticates with an API key instead of
 * a cookie-based login form.
 */
public class ApiKeyStorage {
    private static final String PREFERENCES_NAME = "derpibooru.auth";
    private static final String KEY_API_KEY = "api_key";
    private static final String KEY_FILTER_ID = "filter_id";

    private final SharedPreferences mPreferences;

    public ApiKeyStorage(Context context) {
        mPreferences = context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE);
    }

    public String getApiKey() {
        return clean(mPreferences.getString(KEY_API_KEY, ""));
    }

    public void setApiKey(String apiKey) {
        mPreferences.edit().putString(KEY_API_KEY, clean(apiKey)).apply();
    }

    public void clearApiKey() {
        mPreferences.edit().remove(KEY_API_KEY).apply();
    }

    /**
     * Removes invisible characters (zero-width spaces, line breaks, quotes) that
     * can sneak in when the key is copied from a web page or a chat.
     */
    private static String clean(String apiKey) {
        return apiKey == null ? "" : apiKey.replaceAll("[^A-Za-z0-9]", "");
    }

    public int getFilterId() {
        return mPreferences.getInt(KEY_FILTER_ID, 0);
    }

    public void setFilterId(int filterId) {
        mPreferences.edit().putInt(KEY_FILTER_ID, filterId).apply();
    }
}
