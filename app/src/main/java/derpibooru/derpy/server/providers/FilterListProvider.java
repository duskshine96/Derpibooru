package derpibooru.derpy.server.providers;

import android.content.Context;

import java.util.List;

import derpibooru.derpy.Derpibooru;
import derpibooru.derpy.data.server.DerpibooruFilter;
import derpibooru.derpy.server.QueryHandler;
import derpibooru.derpy.server.parsers.FilterListParser;

public class FilterListProvider extends Provider<List<DerpibooruFilter>> {
    public FilterListProvider(Context context, QueryHandler<List<DerpibooruFilter>> handler) {
        super(context, handler);
    }

    @Override
    protected String generateUrl() {
        Derpibooru app = (Derpibooru) mContext.getApplicationContext();
        String endpoint = app.getApiKey().isEmpty() ? "filters/system" : "filters/user";
        return DERPIBOORU_DOMAIN + DERPIBOORU_API_ENDPOINT + endpoint;
    }

    @Override
    public void fetch() {
        super.executeQuery(new FilterListParser());
    }
}
