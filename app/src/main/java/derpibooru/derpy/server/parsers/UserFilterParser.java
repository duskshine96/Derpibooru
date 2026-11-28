package derpibooru.derpy.server.parsers;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

import derpibooru.derpy.Derpibooru;
import derpibooru.derpy.data.internal.UserData;
import derpibooru.derpy.data.server.DerpibooruFilter;

/**
 * Parses {@code GET /api/v1/json/filters/user}. The first filter is the user's
 * default filter; if the app has a selected filter ID that one is used instead.
 */
public class UserFilterParser implements ServerResponseParser<UserData> {
    private final int mSelectedFilterId;

    public UserFilterParser(int selectedFilterId) {
        mSelectedFilterId = selectedFilterId;
    }

    @Override
    public UserData parseResponse(String rawResponse) throws Exception {
        JSONObject root = new JSONObject(rawResponse);
        JSONArray filters = root.optJSONArray("filters");
        if (filters == null || filters.length() == 0) {
            return null;
        }

        JSONObject selected = null;
        for (int i = 0; i < filters.length(); i++) {
            JSONObject filter = filters.getJSONObject(i);
            if (filter.optInt("id", 0) == mSelectedFilterId) {
                selected = filter;
                break;
            }
        }
        if (selected == null) {
            selected = filters.getJSONObject(0);
        }

        int userId = selected.optInt("user_id", 0);
        DerpibooruFilter filter = parseFilter(selected);
        return new UserData(userId, filter);
    }

    public static DerpibooruFilter parseFilter(JSONObject source) throws JSONException {
        List<Integer> hiddenIds = intList(source.optJSONArray("hidden_tag_ids"));
        List<Integer> spoileredIds = intList(source.optJSONArray("spoilered_tag_ids"));
        String description = source.optString("description", "");
        return new DerpibooruFilter(
                source.optInt("id", 0),
                source.optString("name", "Default filter"),
                hiddenIds,
                spoileredIds,
                description,
                new ArrayList<String>(),
                new ArrayList<String>(),
                source.optBoolean("system", false),
                source.optInt("user_count", 0));
    }

    private static List<Integer> intList(JSONArray array) throws JSONException {
        List<Integer> out = new ArrayList<>();
        if (array == null) {
            return out;
        }
        for (int i = 0; i < array.length(); i++) {
            out.add(array.getInt(i));
        }
        return out;
    }
}
