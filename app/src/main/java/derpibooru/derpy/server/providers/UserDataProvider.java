package derpibooru.derpy.server.providers;

import android.content.Context;

import derpibooru.derpy.Derpibooru;
import derpibooru.derpy.data.internal.UserData;
import derpibooru.derpy.data.server.DerpibooruUser;
import derpibooru.derpy.server.QueryHandler;
import derpibooru.derpy.server.parsers.UserFilterParser;

public class UserDataProvider extends Provider<DerpibooruUser> {
    public UserDataProvider(Context context, QueryHandler<DerpibooruUser> handler) {
        super(context, handler);
    }

    public void refreshUserData() {
        fetch();
    }

    @Override
    protected String generateUrl() {
        return DERPIBOORU_DOMAIN + DERPIBOORU_API_ENDPOINT + "filters/user";
    }

    @Override
    public void fetch() {
        Derpibooru app = (Derpibooru) mContext.getApplicationContext();
        if (app.getApiKey().isEmpty()) {
            mHandler.onQueryExecuted(DerpibooruUser.anonymous());
            return;
        }

        /* The user endpoint needs two requests: filters/user (user id + filter),
         * then profiles/{id} (name and avatar). */
        new UserFilterProvider(mContext, new QueryHandler<UserData>() {
            @Override
            public void onQueryExecuted(UserData userData) {
                if (userData == null) {
                    mHandler.onQueryExecuted(DerpibooruUser.anonymous());
                    return;
                }
                new ProfileProvider(mContext, new QueryHandler<UserData>() {
                    @Override
                    public void onQueryExecuted(UserData profile) {
                        mHandler.onQueryExecuted(
                                new DerpibooruUser(profile.name, profile.avatarUrl)
                                        .setCurrentFilter(profile.filter));
                    }

                    @Override
                    public void onQueryFailed() {
                        mHandler.onQueryFailed();
                    }
                }, userData.userId, userData).fetch();
            }

            @Override
            public void onQueryFailed() {
                mHandler.onQueryFailed();
            }
        }).fetch();
    }

    private static class UserFilterProvider extends Provider<UserData> {
        UserFilterProvider(Context context, QueryHandler<UserData> handler) {
            super(context, handler);
        }

        @Override
        protected String generateUrl() {
            return DERPIBOORU_DOMAIN + DERPIBOORU_API_ENDPOINT + "filters/user";
        }

        @Override
        public void fetch() {
            Derpibooru app = (Derpibooru) mContext.getApplicationContext();
            super.executeQuery(new UserFilterParser(app.getFilterId()));
        }
    }
}
