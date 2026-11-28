package derpibooru.derpy.data.internal;

import derpibooru.derpy.data.server.DerpibooruFilter;

/**
 * Intermediate result when loading the current user from the JSON API.
 */
public class UserData {
    public final int userId;
    public final DerpibooruFilter filter;
    public String name = "";
    public String avatarUrl = "";

    public UserData(int userId, DerpibooruFilter filter) {
        this.userId = userId;
        this.filter = filter;
    }
}
