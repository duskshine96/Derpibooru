package derpibooru.derpy.server.parsers;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import derpibooru.derpy.data.server.DerpibooruComment;
import derpibooru.derpy.data.server.DerpibooruTagDetailed;

public class CommentListParser implements ServerResponseParser<List<DerpibooruComment>> {
    public CommentListParser(List<DerpibooruTagDetailed> spoileredTags,
                             List<DerpibooruTagDetailed> hiddenTagIds) {
        /* The JSON API returns Markdown, so tag-based HTML filtering is no longer needed. */
    }

    public CommentListParser() {
        this(Collections.<DerpibooruTagDetailed>emptyList(),
             Collections.<DerpibooruTagDetailed>emptyList());
    }

    @Override
    public List<DerpibooruComment> parseResponse(String rawResponse) throws Exception {
        JSONObject root = new JSONObject(rawResponse);
        JSONArray comments = root.optJSONArray("comments");
        List<DerpibooruComment> commentList = new ArrayList<>();
        if (comments == null) {
            return commentList;
        }
        for (int i = 0; i < comments.length(); i++) {
            commentList.add(CommentParser.fromJson(comments.getJSONObject(i)));
        }
        return commentList;
    }
}
