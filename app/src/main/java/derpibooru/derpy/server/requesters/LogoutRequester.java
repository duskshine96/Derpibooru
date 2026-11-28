package derpibooru.derpy.server.requesters;

import android.content.Context;

import derpibooru.derpy.Derpibooru;
import derpibooru.derpy.server.QueryHandler;

public class LogoutRequester {
    private final Context mContext;
    private final QueryHandler<Boolean> mHandler;

    public LogoutRequester(Context context, QueryHandler<Boolean> handler) {
        mContext = context;
        mHandler = handler;
    }

    public void fetch() {
        ((Derpibooru) mContext.getApplicationContext()).clearApiKey();
        mHandler.onQueryExecuted(true);
    }
}
