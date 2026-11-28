package derpibooru.derpy.server.providers;

import android.content.Context;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.List;

import derpibooru.derpy.data.server.DerpibooruFilter;
import derpibooru.derpy.data.server.DerpibooruImageThumb;
import derpibooru.derpy.data.server.DerpibooruSearchOptions;
import derpibooru.derpy.server.QueryHandler;

public class SearchProvider extends ImageListProvider {
    private DerpibooruSearchOptions mSearchOptions;

    public SearchProvider(Context context, QueryHandler<List<DerpibooruImageThumb>> handler,
                          DerpibooruFilter imageListFilter) {
        super(context, handler, imageListFilter);
    }

    public SearchProvider searching(DerpibooruSearchOptions options) {
        mSearchOptions = options;
        return this;
    }

    @Override
    protected String generateUrl() {
        try {
            StringBuilder sb = new StringBuilder();
            sb.append(DERPIBOORU_DOMAIN)
                    .append(DERPIBOORU_API_ENDPOINT)
                    .append("search/images?q=")
                    .append(URLEncoder.encode(buildSearchQuery(), "UTF-8"))
                    .append("&sf=").append(sortByParams())
                    .append("&sd=").append(sortDirectionParams())
                    .append("&per_page=").append(IMAGES_PER_PAGE)
                    .append("&page=").append(super.getCurrentPage());
            return sb.toString();
        } catch (UnsupportedEncodingException e) {
            return null;
        }
    }

    private String buildSearchQuery() {
        List<String> terms = new ArrayList<>();
        String query = mSearchOptions.getSearchQuery();
        if (query != null && !query.isEmpty() && !"*".equals(query.trim())) {
            terms.add(query.trim());
        }
        String userFilter = mSearchOptions.getFilterParams();
        if (userFilter != null && !userFilter.isEmpty()) {
            terms.add(userFilter);
        }
        if (mSearchOptions.getMinScore() != null) {
            terms.add("score.gte:" + mSearchOptions.getMinScore());
        }
        if (mSearchOptions.getMaxScore() != null) {
            terms.add("score.lte:" + mSearchOptions.getMaxScore());
        }
        StringBuilder builder = new StringBuilder();
        for (String term : terms) {
            if (builder.length() > 0) {
                builder.append(' ');
            }
            builder.append(term);
        }
        return builder.length() == 0 ? "*" : builder.toString();
    }

    private String sortByParams() {
        switch (mSearchOptions.getSortBy()) {
            case CreatedAt:
                return "created_at";
            case Relevance:
                return "relevance";
            case Score:
                return "score";
            case Width:
                return "width";
            case Height:
                return "height";
            case Comments:
                return "comment_count";
            case Random:
                return "random";
        }
        return "";
    }

    private String sortDirectionParams() {
        switch (mSearchOptions.getSortDirection()) {
            case Descending:
                return "desc";
            case Ascending:
                return "asc";
        }
        return "";
    }
}
