package derpibooru.derpy.server.parsers;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.Collections;
import java.util.List;

import derpibooru.derpy.data.server.DerpibooruComment;
import derpibooru.derpy.data.server.DerpibooruTagDetailed;

/**
 * Parses a single {@code GET /api/v1/json/comments/{id}} response.
 */
public class CommentParser implements ServerResponseParser<DerpibooruComment> {
    public CommentParser(List<DerpibooruTagDetailed> spoileredTags,
                         List<DerpibooruTagDetailed> hiddenTagIds) {
        /* The JSON API returns Markdown, so tag-based HTML filtering is no longer needed. */
    }

    public CommentParser() {
        this(Collections.<DerpibooruTagDetailed>emptyList(),
             Collections.<DerpibooruTagDetailed>emptyList());
    }

    @Override
    public DerpibooruComment parseResponse(String rawResponse) throws Exception {
        JSONObject root = new JSONObject(rawResponse);
        return fromJson(root.getJSONObject("comment"));
    }

    public static DerpibooruComment fromJson(JSONObject comment) throws JSONException {
        int id = comment.optInt("id", 0);
        String author = comment.optString("author", "");
        if (author.isEmpty() || "null".equals(author)) {
            author = "Unknown";
        }
        String avatar = comment.optString("avatar", "");
        if (avatar.isEmpty() || "null".equals(avatar)) {
            avatar = UserDataParser.DEFAULT_AVATAR_SRC;
        }
        String text = MarkdownToHtml.convert(comment.optString("body", ""));
        String postedAt = comment.optString("created_at", "");
        return new DerpibooruComment(id, author, avatar, text, postedAt);
    }
}
