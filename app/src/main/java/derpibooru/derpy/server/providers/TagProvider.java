package derpibooru.derpy.server.providers;

import android.content.Context;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.List;

import derpibooru.derpy.data.server.DerpibooruTagDetailed;
import derpibooru.derpy.server.QueryHandler;
import derpibooru.derpy.server.parsers.TagListParser;
import derpibooru.derpy.storage.TagStorage;

public class TagProvider extends Provider<List<DerpibooruTagDetailed>> {
    private static final int TAGS_PER_REQUEST = 100;

    private List<DerpibooruTagDetailed> mCachedTags = new ArrayList<>();
    private TagStorage mTagStorage;

    private List<Integer> mRequestedTagIds;

    private boolean mOverrideCache = false;

    public TagProvider(Context context, QueryHandler<List<DerpibooruTagDetailed>> handler) {
        super(context, handler);
        mTagStorage = new TagStorage(context);
    }

    public TagProvider tags(List<Integer> tagIds) {
        mRequestedTagIds = tagIds;
        return this;
    }

    public TagProvider overrideCache() {
        mOverrideCache = true;
        return this;
    }

    @Override
    protected String generateUrl() {
        StringBuilder query = new StringBuilder();
        for (int tagId : mRequestedTagIds) {
            if (query.length() > 0) {
                query.append(" OR ");
            }
            query.append("id:").append(tagId);
        }
        try {
            return DERPIBOORU_DOMAIN + DERPIBOORU_API_ENDPOINT
                    + "search/tags?q=" + URLEncoder.encode(query.toString(), "UTF-8")
                    + "&per_page=" + TAGS_PER_REQUEST;
        } catch (UnsupportedEncodingException e) {
            return null;
        }
    }

    @Override
    public void fetch() {
        if (mRequestedTagIds == null || mRequestedTagIds.isEmpty()) {
            mHandler.onQueryExecuted(new ArrayList<DerpibooruTagDetailed>());
            return;
        }
        if (mOverrideCache || !areTagsCached()) {
            super.executeQuery(new TagListParser(mCachedTags));
        }
    }

    @Override
    protected void cacheResponse(List<DerpibooruTagDetailed> tagsFromServer) {
        for (DerpibooruTagDetailed tag : tagsFromServer) {
            mTagStorage.setTag(tag);
        }
    }

    private boolean areTagsCached() {
        List<Integer> tagsToBeFetchedFromServer = new ArrayList<>();
        for (Integer tagId : mRequestedTagIds) {
            DerpibooruTagDetailed tag = mTagStorage.getTag(tagId);
            if (tag != null) {
                mCachedTags.add(tag);
            } else {
                tagsToBeFetchedFromServer.add(tagId);
            }
        }
        if (tagsToBeFetchedFromServer.isEmpty()) {
            mHandler.onQueryExecuted(mCachedTags);
            return true;
        }
        mRequestedTagIds = tagsToBeFetchedFromServer;
        return false;
    }
}
