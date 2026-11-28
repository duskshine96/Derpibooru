package derpibooru.derpy.ui;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import com.google.android.material.snackbar.Snackbar;
import androidx.appcompat.app.AppCompatActivity;
import android.view.MenuItem;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;

import derpibooru.derpy.Derpibooru;
import derpibooru.derpy.R;
import derpibooru.derpy.UserManager;
import derpibooru.derpy.data.server.DerpibooruUser;

public class LoginActivity extends AppCompatActivity {
    private static final String API_KEY_PAGE = "https://derpibooru.org/registrations/edit";
    private static final int REQUEST_WEB_LOGIN = 2001;

    private EditText mApiKeyText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        mApiKeyText = findViewById(R.id.textApiKey);

        findViewById(R.id.buttonLogin).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                validateInputDataAndLogin();
            }
        });
        findViewById(R.id.buttonWebLogin).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivityForResult(new Intent(LoginActivity.this, WebLoginActivity.class),
                                       REQUEST_WEB_LOGIN);
            }
        });
        findViewById(R.id.textApiKeyLink).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(API_KEY_PAGE)));
            }
        });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_WEB_LOGIN && resultCode == Activity.RESULT_OK) {
            setResult(Activity.RESULT_OK);
            finish();
        }
    }

    /* Respond to ActionBar's Up (Back) button */
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            setResult(Activity.RESULT_CANCELED);
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public void onBackPressed() {
        setResult(Activity.RESULT_CANCELED);
        super.onBackPressed();
    }

    private void validateInputDataAndLogin() {
        String apiKey = mApiKeyText.getText().toString().replaceAll("[^A-Za-z0-9]", "");
        if (apiKey.length() < 10) {
            showSnackbar(R.string.activity_login_invalid_api_key);
            return;
        }

        ((Derpibooru) getApplication()).setApiKey(apiKey);
        showProgressBar();

        UserManager userManager = new UserManager(this);
        userManager.setOnUserRefreshListener(new UserManager.OnUserRefreshListener() {
            @Override
            public void onUserRefreshed(DerpibooruUser user) {
                setResult(Activity.RESULT_OK);
                finish();
            }

            @Override
            public void onRefreshFailed() {
                ((Derpibooru) getApplication()).clearApiKey();
                hideProgressBar();
                showSnackbar(R.string.activity_login_failed_request);
            }
        });
        userManager.refresh();
    }

    private void showProgressBar() {
        findViewById(R.id.progressLogin).setVisibility(View.VISIBLE);
        findViewById(R.id.buttonLogin).setVisibility(View.GONE);
        findViewById(R.id.buttonWebLogin).setVisibility(View.GONE);

        mApiKeyText.setEnabled(false);

        InputMethodManager inputManager =
                (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
        if (inputManager != null) {
            inputManager.hideSoftInputFromWindow(mApiKeyText.getWindowToken(), 0);
        }
    }

    private void hideProgressBar() {
        findViewById(R.id.progressLogin).setVisibility(View.GONE);
        findViewById(R.id.buttonLogin).setVisibility(View.VISIBLE);
        findViewById(R.id.buttonWebLogin).setVisibility(View.VISIBLE);
        mApiKeyText.setEnabled(true);
    }

    private void showSnackbar(int stringResId) {
        Snackbar.make(findViewById(R.id.viewLogin), getString(stringResId), Snackbar.LENGTH_LONG).show();
    }
}
