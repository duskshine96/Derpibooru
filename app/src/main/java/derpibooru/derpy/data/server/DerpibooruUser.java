package derpibooru.derpy.data.server;

import android.os.Parcel;
import android.os.Parcelable;

import java.util.Collections;

public class DerpibooruUser implements Parcelable {
    private final boolean mIsLoggedIn;
    private final String mUsername;
    private final String mAvatarUrl;
    private DerpibooruFilter mCurrentFilter;

    public DerpibooruUser(String username, String avatarUrl) {
        mUsername = username;
        mAvatarUrl = avatarUrl;
        mIsLoggedIn = !username.isEmpty();
    }

    public static DerpibooruUser anonymous() {
        return new DerpibooruUser("", "https://derpicdn.net/img/view/2016/11/8/1291192.svg")
                .setCurrentFilter(new DerpibooruFilter(
                        0, "Default filter",
                        Collections.<Integer>emptyList(),
                        Collections.<Integer>emptyList()));
    }

    public boolean isLoggedIn() {
        return mIsLoggedIn;
    }

    public String getUsername() {
        return mUsername;
    }

    public String getAvatarUrl() {
        return mAvatarUrl;
    }

    public DerpibooruFilter getCurrentFilter() {
        return mCurrentFilter;
    }

    public DerpibooruUser setCurrentFilter(DerpibooruFilter newFilter) {
        mCurrentFilter = newFilter;
        return this;
    }

    @Override
    public int describeContents() {
        return 0;
    }

    protected DerpibooruUser(Parcel in) {
        mIsLoggedIn = (in.readInt() == 1);
        mUsername = in.readString();
        mAvatarUrl = in.readString();
        mCurrentFilter = in.readParcelable(DerpibooruFilter.class.getClassLoader());
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeInt(mIsLoggedIn ? 1 : 0);
        dest.writeString(mUsername);
        dest.writeString(mAvatarUrl);
        dest.writeParcelable(mCurrentFilter, flags);
    }

    @SuppressWarnings("unused")
    public static final Parcelable.Creator<DerpibooruUser> CREATOR = new Parcelable.Creator<DerpibooruUser>() {
        @Override
        public DerpibooruUser createFromParcel(Parcel in) {
            return new DerpibooruUser(in);
        }

        @Override
        public DerpibooruUser[] newArray(int size) {
            return new DerpibooruUser[size];
        }
    };
}