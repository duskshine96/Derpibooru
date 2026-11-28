package derpibooru.derpy.server.providers;

import android.content.Context;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.List;

import derpibooru.derpy.data.server.DerpibooruFilter;
import derpibooru.derpy.data.server.DerpibooruImageThumb;
import derpibooru.derpy.data.server.DerpibooruTagDetailed;
import derpibooru.derpy.server.QueryHandler;
import derpibooru.derpy.server.parsers.ImageListParser;

public class RankingImageListProvider extends ImageListProvider {
    private static final String ALL_TIME = "520w";
    /* 520 weeks (10 years) effectively equals to 'All Time' */

    private RankingsType mListType;
    private String mTime = ALL_TIME;

    public RankingImageListProvider(Context context, QueryHandler<List<DerpibooruImageThumb>> handler,
                                    DerpibooruFilter imageListFilter) {
        super(context, handler, imageListFilter);
    }

    /**
     * Sets ranking list type (either Top Scoring or Most commented).
     *
     * @param listType type of a ranking list
     */
    public RankingImageListProvider type(RankingsType listType) {
        mListType = listType;
        return this;
    }

    /**
     * Sets time limit for a ranking list in days
     * (the default value is All Time).
     *
     * @param hours time limit in hours
     */
    public RankingImageListProvider inHours(int hours) {
        mTime = Integer.toString(hours) + "h";
        return this;
    }

    /**
     * Sets time limit for a ranking list in days
     * (the default value is All Time).
     *
     * @param days time limit in days
     */
    public RankingImageListProvider inDays(int days) {
        mTime = Integer.toString(days) + "d";
        return this;
    }

    /**
     * Sets time limit for a ranking list in weeks
     * (the default value is All Time).
     *
     * @param weeks time limit in weeks
     */
    public RankingImageListProvider inWeeks(int weeks) {
        mTime = Integer.toString(weeks) + "w";
        return this;
    }

    @Override
    protected String generateUrl() {
        StringBuilder sb = new StringBuilder();
        sb.append(DERPIBOORU_DOMAIN);
        sb.append(DERPIBOORU_API_ENDPOINT);
        sb.append("search/images?q=");
        if (ALL_TIME.equals(mTime)) {
            sb.append("*");
        } else {
            try {
                sb.append(URLEncoder.encode("created_at.gte:" + dateLimit(), "UTF-8"));
            } catch (UnsupportedEncodingException e) {
                /* UTF-8 is always available */
                sb.append("*");
            }
        }
        sb.append("&sf=");
        sb.append(mListType == RankingsType.TopScoring ? "score" : "comment_count");
        sb.append("&sd=desc");
        sb.append("&per_page=");
        sb.append(IMAGES_PER_PAGE);
        sb.append("&page=");
        sb.append(super.getCurrentPage());
        return sb.toString();
    }

    private String dateLimit() {
        int amount;
        long multiplier;
        if (mTime.endsWith("h")) {
            amount = Integer.parseInt(mTime.substring(0, mTime.length() - 1));
            multiplier = 60L * 60L * 1000L;
        } else if (mTime.endsWith("d")) {
            amount = Integer.parseInt(mTime.substring(0, mTime.length() - 1));
            multiplier = 24L * 60L * 60L * 1000L;
        } else if (mTime.endsWith("w")) {
            amount = Integer.parseInt(mTime.substring(0, mTime.length() - 1));
            multiplier = 7L * 24L * 60L * 60L * 1000L;
        } else {
            amount = 0;
            multiplier = 0;
        }
        long limit = System.currentTimeMillis() - amount * multiplier;
        java.text.SimpleDateFormat format = new java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US);
        format.setTimeZone(java.util.TimeZone.getTimeZone("UTC"));
        return format.format(new java.util.Date(limit));
    }

    @Override
    public void fetchImages(List<DerpibooruTagDetailed> spoileredTags) {
        super.executeQuery(new ImageListParser(spoileredTags));
    }

    public enum RankingsType {
        TopScoring(1),
        MostCommented(2);

        private int mValue;

        RankingsType(int value) {
            mValue = value;
        }

        public static RankingsType fromValue(int value) {
            for (RankingsType type : values()) {
                if (type.mValue == value) {
                    return type;
                }
            }
            return TopScoring;
        }

        public int toValue() {
            return mValue;
        }
    }
}
