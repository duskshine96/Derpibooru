package derpibooru.derpy.ui;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.webkit.CookieManager;
import android.webkit.ValueCallback;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import derpibooru.derpy.Derpibooru;
import derpibooru.derpy.R;

/**
 * Email/password login through the real Derpibooru web page.
 * <p>
 * The site protects its HTML pages with an Anubis proof-of-work challenge that a
 * plain HTTP client cannot pass. A WebView executes the challenge and the normal
 * login form, then this activity reads the user's API key from the profile
 * settings page and stores it for the JSON API.
 */
public class WebLoginActivity extends AppCompatActivity {
    private static final String LOGIN_URL = "https://derpibooru.org/sessions/new";
    private static final String SETTINGS_URL = "https://derpibooru.org/registrations/edit";
    private static final int MAX_EXTRACTION_ATTEMPTS = 4;

    private WebView mWebView;
    private ProgressBar mProgress;
    private boolean mSawLoginPage;
    private int mExtractionAttempts;

    @SuppressLint("SetJavaScriptEnabled")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_web_login);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(R.string.activity_web_login_title);
        }

        mWebView = findViewById(R.id.webView);
        mProgress = findViewById(R.id.progressWebLogin);

        WebSettings settings = mWebView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setDatabaseEnabled(true);
        settings.setAllowFileAccess(false);
        settings.setAllowContentAccess(false);
        settings.setBuiltInZoomControls(false);
        settings.setDisplayZoomControls(false);
        settings.setLoadWithOverviewMode(true);
        settings.setUseWideViewPort(true);

        mWebView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, String url) {
                return handleExternalScheme(url);
            }

            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                    return handleExternalScheme(request.getUrl().toString());
                }
                return false;
            }

            @Override
            public void onPageStarted(WebView view, String url, Bitmap favicon) {
                mProgress.setVisibility(View.VISIBLE);
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                mProgress.setVisibility(View.GONE);
                handleFinishedPage(url);
            }

            @Override
            public void onReceivedError(WebView view, WebResourceRequest request,
                                        WebResourceError error) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M
                        && request.isForMainFrame()) {
                    showLoadError();
                }
            }

            @Override
            public void onReceivedError(WebView view, int errorCode,
                                        String description, String failingUrl) {
                if (Build.VERSION.SDK_INT < Build.VERSION_CODES.M) {
                    showLoadError();
                }
            }
        });

        mWebView.loadUrl(LOGIN_URL);
    }

    private boolean handleExternalScheme(String url) {
        Uri uri = Uri.parse(url);
        String scheme = uri.getScheme();
        if (scheme != null && !"http".equalsIgnoreCase(scheme) && !"https".equalsIgnoreCase(scheme)) {
            try {
                startActivity(new Intent(Intent.ACTION_VIEW, uri));
            } catch (Exception ignored) {
                /* no app for this scheme */
            }
            return true;
        }
        return false;
    }

    private void handleFinishedPage(String url) {
        if (url == null) {
            return;
        }
        Log.d("WebLogin", "page finished: " + url);
        String path = Uri.parse(url).getPath();
        if (path == null) {
            path = "";
        }

        if (path.startsWith("/sessions") || path.contains("/users/sign_in")) {
            mSawLoginPage = true;
            return;
        }
        if (path.contains("/registrations/edit") || path.contains("/users/edit")) {
            mExtractionAttempts = 0;
            extractApiKey();
            return;
        }
        if (mSawLoginPage) {
            /* A successful login redirects away from the login/2FA pages. */
            mSawLoginPage = false;
            mWebView.loadUrl(SETTINGS_URL);
        } else if ("/".equals(path) || path.isEmpty()) {
            /* Possibly an existing session: check for a logged-in datastore. */
            checkForExistingSession();
        }
    }

    private void checkForExistingSession() {
        mWebView.evaluateJavascript(
                "(function(){var d=document.querySelector('.js-datastore');"
                        + "return d?(d.getAttribute('data-user-name')||''):'';})()",
                new ValueCallback<String>() {
                    @Override
                    public void onReceiveValue(String value) {
                        String name = cleanJsonString(value);
                        if (!name.isEmpty()) {
                            mWebView.loadUrl(SETTINGS_URL);
                        }
                    }
                });
    }

    private void extractApiKey() {
        mWebView.evaluateJavascript(
                "(function(){"
                        + "var e=document.getElementById('api-key');"
                        + "if(e&&e.textContent.trim())return e.textContent.trim();"
                        + "var c=document.querySelectorAll('code');"
                        + "for(var i=0;i<c.length;i++){var t=c[i].textContent.trim();"
                        + "if(/^[A-Za-z0-9]{20}$/.test(t))return t;}"
                        + "return '';})()",
                new ValueCallback<String>() {
                    @Override
                    public void onReceiveValue(String value) {
                        final String key = sanitizeApiKey(value);
                        Log.d("WebLogin", "API key extraction result length: " + key.length());
                        if (key.length() >= 10) {
                            onApiKeyReceived(key);
                        } else if (mExtractionAttempts < MAX_EXTRACTION_ATTEMPTS) {
                            mExtractionAttempts++;
                            mWebView.postDelayed(new Runnable() {
                                @Override
                                public void run() {
                                    if (!isFinishing()) {
                                        extractApiKey();
                                    }
                                }
                            }, 500);
                        } else {
                            Toast.makeText(WebLoginActivity.this,
                                           R.string.activity_web_login_key_not_found,
                                           Toast.LENGTH_LONG).show();
                        }
                    }
                });
    }

    private void onApiKeyReceived(String key) {
        ((Derpibooru) getApplication()).setApiKey(key);
        CookieManager.getInstance().removeAllCookies(null);
        Toast.makeText(this, R.string.activity_web_login_success, Toast.LENGTH_SHORT).show();
        setResult(RESULT_OK);
        finish();
    }

    private void showLoadError() {
        if (!isFinishing()) {
            Toast.makeText(this, R.string.activity_web_login_failed, Toast.LENGTH_LONG).show();
        }
    }

    private String cleanJsonString(String value) {
        if (value == null) {
            return "";
        }
        String cleaned = value.trim();
        if (cleaned.startsWith("\"") && cleaned.endsWith("\"") && cleaned.length() >= 2) {
            cleaned = cleaned.substring(1, cleaned.length() - 1);
        }
        return cleaned.replace("\\\"", "\"").replace("\\/", "/");
    }

    private String sanitizeApiKey(String value) {
        String cleaned = cleanJsonString(value);
        return cleaned.replaceAll("[^A-Za-z0-9]", "");
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public void onBackPressed() {
        if (mWebView != null && mWebView.canGoBack()) {
            mWebView.goBack();
        } else {
            super.onBackPressed();
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (mWebView != null) {
            mWebView.onPause();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (mWebView != null) {
            mWebView.onResume();
        }
    }

    @Override
    protected void onDestroy() {
        if (mWebView != null) {
            mWebView.stopLoading();
            mWebView.loadUrl("about:blank");
            mWebView.destroy();
            mWebView = null;
        }
        super.onDestroy();
    }
}
