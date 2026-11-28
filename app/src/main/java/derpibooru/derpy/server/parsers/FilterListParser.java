package derpibooru.derpy.server.parsers;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

import derpibooru.derpy.data.server.DerpibooruFilter;

public class FilterListParser implements ServerResponseParser<List<DerpibooruFilter>> {
    @Override
    public List<DerpibooruFilter> parseResponse(String rawResponse) throws JSONException {
        JSONObject json = new JSONObject(rawResponse);
        List<DerpibooruFilter> filters = new ArrayList<>();

        JSONArray combined = json.optJSONArray("filters");
        if (combined != null) {
            filters.addAll(parseFilterArray(combined));
        } else {
            JSONArray system = json.optJSONArray("system_filters");
            if (system != null) {
                filters.addAll(parseFilterArray(system));
            }
            JSONArray user = json.optJSONArray("user_filters");
            if (user != null) {
                filters.addAll(parseFilterArray(user));
            }
        }
        return filters;
    }

    private List<DerpibooruFilter> parseFilterArray(JSONArray array) throws JSONException {
        List<DerpibooruFilter> output = new ArrayList<>();
        for (int x = 0; x < array.length(); x++) {
            output.add(UserFilterParser.parseFilter(array.getJSONObject(x)));
        }
        return output;
    }
}
