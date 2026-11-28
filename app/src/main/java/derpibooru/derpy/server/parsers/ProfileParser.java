package derpibooru.derpy.server.parsers;

import org.json.JSONObject;

import derpibooru.derpy.data.internal.UserData;

/**
 * Parses {@code GET /api/v1/json/profiles/{id}}.
 */
public class ProfileParser implements ServerResponseParser<UserData> {
    private final UserData mUserData;

    public ProfileParser(UserData userData) {
        mUserData = userData;
    }

    @Override
    public UserData parseResponse(String rawResponse) throws Exception {
        JSONObject root = new JSONObject(rawResponse);
        JSONObject user = root.getJSONObject("user");
        mUserData.name = user.optString("name", "");
        String avatar = user.optString("avatar_url", "");
        if (avatar.isEmpty() || "null".equals(avatar)) {
            mUserData.avatarUrl = UserDataParser.DEFAULT_AVATAR_SRC;
        } else {
            mUserData.avatarUrl = avatar.startsWith("http") ? avatar : "https:" + avatar;
        }
        return mUserData;
    }
}
