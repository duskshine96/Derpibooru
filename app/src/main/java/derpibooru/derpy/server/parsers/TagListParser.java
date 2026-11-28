package derpibooru.derpy.server.parsers;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

import derpibooru.derpy.data.server.DerpibooruTagDetailed;

public class TagListParser implements ServerResponseParser<List<DerpibooruTagDetailed>> {
    private List<DerpibooruTagDetailed> mTagsToAppend;

    public TagListParser(List<DerpibooruTagDetailed> tagsToAppend) {
        mTagsToAppend = tagsToAppend;
    }

    @Override
    public List<DerpibooruTagDetailed> parseResponse(String rawResponse) throws JSONException {
        ArrayList<DerpibooruTagDetailed> output = new ArrayList<>();

        JSONObject json = new JSONObject(rawResponse);
        JSONArray tags = json.optJSONArray("tags");
        if (tags == null) {
            tags = new JSONArray();
        }

        int tagCount = tags.length();
        for (int x = 0; x < tagCount; x++) {
            JSONObject source = tags.getJSONObject(x);
            String spoilerUri = source.optString("spoiler_image_uri", "");
            String spoilerUrl = spoilerUri.isEmpty() ? "" : absoluteUrl(spoilerUri);
            DerpibooruTagDetailed tag = new DerpibooruTagDetailed(
                    source.optInt("id", 0),
                    source.optInt("images", 0),
                    source.optString("name", ""),
                    source.optString("short_description", ""),
                    source.optString("description", ""),
                    spoilerUrl);
            output.add(tag);
        }

        output.addAll(mTagsToAppend);
        return output;
    }

    private String absoluteUrl(String url) {
        if (url.startsWith("http://") || url.startsWith("https://")) {
            return url;
        }
        return "https:" + url;
    }
}
