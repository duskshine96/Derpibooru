package derpibooru.derpy.server.requesters;

import android.content.Context;

import derpibooru.derpy.Derpibooru;
import derpibooru.derpy.data.server.DerpibooruFilter;
import derpibooru.derpy.server.QueryHandler;

/**
 * In Philomena the active filter is selected per request via the {@code filter_id}
 * parameter, so switching filters is a local operation.
 */
public class FilterChangeRequester {
    private final Context mContext;
    private final QueryHandler<Boolean> mHandler;
    private final DerpibooruFilter mNewFilter;

    public FilterChangeRequester(Context context, QueryHandler<Boolean> handler,
                                 DerpibooruFilter newFilter) {
        mContext = context;
        mHandler = handler;
        mNewFilter = newFilter;
    }

    public void fetch() {
        ((Derpibooru) mContext.getApplicationContext()).setFilterId(mNewFilter.getId());
        mHandler.onQueryExecuted(true);
    }
}
