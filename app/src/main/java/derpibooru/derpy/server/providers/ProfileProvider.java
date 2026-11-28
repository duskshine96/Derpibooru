package derpibooru.derpy.server.providers;

import android.content.Context;

import derpibooru.derpy.data.internal.UserData;
import derpibooru.derpy.server.QueryHandler;
import derpibooru.derpy.server.parsers.ProfileParser;

public class ProfileProvider extends Provider<UserData> {
    private final int mUserId;
    private final UserData mUserData;

    public ProfileProvider(Context context, QueryHandler<UserData> handler,
                           int userId, UserData userData) {
        super(context, handler);
        mUserId = userId;
        mUserData = userData;
    }

    @Override
    protected String generateUrl() {
        return DERPIBOORU_DOMAIN + DERPIBOORU_API_ENDPOINT + "profiles/" + mUserId;
    }

    @Override
    public void fetch() {
        super.executeQuery(new ProfileParser(mUserData));
    }
}
