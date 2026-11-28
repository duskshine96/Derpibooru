package derpibooru.derpy;

import android.app.Application;

import java.io.IOException;

import derpibooru.derpy.storage.ApiKeyStorage;
import okhttp3.HttpUrl;
import okhttp3.Interceptor;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class Derpibooru extends Application {
    private static final String API_HOST = "derpibooru.org";
    private static final String API_PATH_PREFIX = "/api/v1/json/";

    /**
     * An application-wide OkHttpClient that provides connection re-use, a shared response
     * cache, etc.
     */
    private OkHttpClient mHttpClient;
    private ApiKeyStorage mApiKeyStorage;

    @Override
    public void onCreate() {
        super.onCreate();
        mApiKeyStorage = new ApiKeyStorage(getApplicationContext());
        initializeHttpClient();
    }

    public OkHttpClient getHttpClient() {
        return mHttpClient;
    }

    private void initializeHttpClient() {
        mHttpClient = new OkHttpClient.Builder()
                .addInterceptor(new Interceptor() {
                    @Override
                    public Response intercept(Chain chain) throws IOException {
                        Request request = chain.request();
                        HttpUrl url = request.url();

                        if (API_HOST.equals(url.host())) {
                            HttpUrl.Builder builder = url.newBuilder();
                            String apiKey = getApiKey();
                            if (!apiKey.isEmpty() && url.queryParameter("key") == null) {
                                builder.addQueryParameter("key", apiKey);
                            }
                            int filterId = getFilterId();
                            if (filterId > 0
                                    && url.encodedPath().startsWith(API_PATH_PREFIX)
                                    && url.queryParameter("filter_id") == null) {
                                builder.addQueryParameter("filter_id", Integer.toString(filterId));
                            }
                            request = request.newBuilder()
                                    .url(builder.build())
                                    .header("User-Agent", "Derpibooru-Android/2.0.1")
                                    .build();
                        }
                        return chain.proceed(request);
                    }
                })
                .build();
    }

    /**
     * Returns the API key associated with the current user, or an empty string.
     */
    public String getApiKey() {
        return mApiKeyStorage.getApiKey();
    }

    public void setApiKey(String key) {
        mApiKeyStorage.setApiKey(key);
    }

    public void clearApiKey() {
        mApiKeyStorage.clearApiKey();
        mApiKeyStorage.setFilterId(0);
    }

    public int getFilterId() {
        return mApiKeyStorage.getFilterId();
    }

    public void setFilterId(int filterId) {
        mApiKeyStorage.setFilterId(filterId);
    }
}
