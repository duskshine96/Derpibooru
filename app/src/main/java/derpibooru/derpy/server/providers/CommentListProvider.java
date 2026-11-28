package derpibooru.derpy.server.providers;

import android.content.Context;

import java.util.List;

import derpibooru.derpy.data.server.DerpibooruComment;
import derpibooru.derpy.data.server.DerpibooruFilter;
import derpibooru.derpy.data.server.DerpibooruTagDetailed;
import derpibooru.derpy.server.QueryHandler;
import derpibooru.derpy.server.parsers.CommentListParser;

public class CommentListProvider extends PaginatedListProvider<DerpibooruComment> {
    private final DerpibooruFilter mFilter;

    private int mImageId;

    public CommentListProvider(Context context, QueryHandler<List<DerpibooruComment>> handler,
                               DerpibooruFilter userFilter) {
        super(context, handler);
        mFilter = userFilter;
    }

    /**
     * Returns a CommentListProvider for the particular image ID.
     *
     * @param id image ID
     */
    public CommentListProvider id(int id) {
        mImageId = id;
        return this;
    }

    @Override
    protected String generateUrl() {
        StringBuilder sb = new StringBuilder();
        sb.append(DERPIBOORU_DOMAIN);
        sb.append(DERPIBOORU_API_ENDPOINT);
        sb.append("search/comments?q=image_id:");
        sb.append(mImageId);
        sb.append("&per_page=25");
        sb.append("&page=");
        sb.append(getCurrentPage());
        return sb.toString();
    }

    @Override
    public void fetch() {
        super.executeQuery(new CommentListParser());
    }
}
