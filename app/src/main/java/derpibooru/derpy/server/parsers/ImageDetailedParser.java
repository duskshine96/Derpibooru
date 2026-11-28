package derpibooru.derpy.server.parsers;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;

import derpibooru.derpy.data.comparators.DerpibooruTagTypeComparator;
import derpibooru.derpy.data.server.DerpibooruImageDetailed;
import derpibooru.derpy.data.server.DerpibooruImageInteraction;
import derpibooru.derpy.data.server.DerpibooruImageThumb;
import derpibooru.derpy.data.server.DerpibooruTag;
import derpibooru.derpy.server.parsers.objects.ImageInteractionsParserObject;

/**
 * Parses {@code GET /api/v1/json/images/{id}}.
 */
public class ImageDetailedParser implements ServerResponseParser<DerpibooruImageDetailed> {
    @Override
    public DerpibooruImageDetailed parseResponse(String rawResponse) throws Exception {
        JSONObject root = new JSONObject(rawResponse);
        JSONObject image = root.getJSONObject("image");

        JSONArray interactionsJson = root.optJSONArray("interactions");
        ImageInteractionsParserObject interactions = new ImageInteractionsParserObject(
                interactionsJson == null ? "[]" : interactionsJson.toString());

        int imageId = image.getInt("id");
        JSONObject representations = image.optJSONObject("representations");
        String thumbUrl = representations == null ? "" : absoluteUrl(representations.optString("thumb", ""));
        String largeUrl = representations == null ? "" : absoluteUrl(representations.optString("large", ""));
        String downloadUrl = representations == null ? "" : absoluteUrl(representations.optString("full", largeUrl));

        EnumSet<DerpibooruImageInteraction.InteractionType> imageInteractions =
                interactions.getImageInteractionsForImage(imageId);

        DerpibooruImageThumb thumb = new DerpibooruImageThumb(
                imageId,
                image.optInt("upvotes", 0),
                image.optInt("downvotes", 0),
                image.optInt("faves", 0),
                image.optInt("comment_count", 0),
                thumbUrl,
                largeUrl,
                "",
                imageInteractions);

        String uploader = image.optString("uploader", "");
        if (uploader.isEmpty() || "null".equals(uploader)) {
            uploader = "Unknown";
        }

        String description = MarkdownToHtml.convert(image.optString("description", ""));

        List<DerpibooruTag> tags = parseTags(image);
        List<String> favedBy = Collections.emptyList();

        return new DerpibooruImageDetailed(
                thumb,
                image.optString("source_url", ""),
                downloadUrl,
                uploader,
                description,
                image.optString("created_at", ""),
                tags,
                favedBy);
    }

    private List<DerpibooruTag> parseTags(JSONObject image) throws JSONException {
        JSONArray names = image.optJSONArray("tags");
        JSONArray ids = image.optJSONArray("tag_ids");
        List<DerpibooruTag> tags = new ArrayList<>();
        if (names == null) {
            return tags;
        }
        for (int i = 0; i < names.length(); i++) {
            String name = names.optString(i, "");
            if (name.isEmpty()) {
                continue;
            }
            int id = (ids != null && i < ids.length()) ? ids.optInt(i, 0) : 0;
            tags.add(new DerpibooruTag(id, 0, name));
        }
        Collections.sort(tags, new DerpibooruTagTypeComparator(false));
        return tags;
    }

    private String absoluteUrl(String url) {
        if (url == null || url.isEmpty()) {
            return "";
        }
        if (url.startsWith("http://") || url.startsWith("https://")) {
            return url;
        }
        if (url.startsWith("//")) {
            return "https:" + url;
        }
        return "https:" + url;
    }
}
