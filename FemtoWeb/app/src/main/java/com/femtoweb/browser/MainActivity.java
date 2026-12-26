
package com.femtoweb.browser;

import android.app.Activity;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.content.Context;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.EditText;
import android.widget.TextView;

public class MainActivity extends Activity {

    private WebView webView;
    private EditText urlBar;
    private TextView tabTitle;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        webView = (WebView) findViewById(R.id.web_view);
        urlBar = (EditText) findViewById(R.id.url_bar);
        tabTitle = (TextView) findViewById(R.id.tab_title);

        webView.getSettings().setJavaScriptEnabled(true);

        webView.setWebViewClient(new WebViewClient());

        urlBar.setOnEditorActionListener(
            new TextView.OnEditorActionListener() {
                @Override
                public boolean onEditorAction(
                    TextView view,
                    int actionId,
                    KeyEvent event) {

                    if (actionId == EditorInfo.IME_ACTION_GO ||
                        (event != null &&
                        event.getKeyCode() == KeyEvent.KEYCODE_ENTER &&
                        event.getAction() == KeyEvent.ACTION_DOWN)) {

                        loadUrl(urlBar.getText().toString());
                        return true;
                    }

                    return false;
                }
            }
        );
    }

    private void loadUrl(String address) {

        address = address.trim();

        if (address.length() == 0) {
            return;
        }

        if (!address.startsWith("http://") &&
            !address.startsWith("https://")) {

            address = "https://" + address;
        }

        urlBar.setText(address);

        webView.loadUrl(address);

        InputMethodManager imm =
            (InputMethodManager) getSystemService(
                Context.INPUT_METHOD_SERVICE);

        imm.hideSoftInputFromWindow(
            urlBar.getWindowToken(), 0);
    }

    @Override
    public void onBackPressed() {
        if (webView.canGoBack()) {
            webView.goBack();
        } else {
            super.onBackPressed();
        }
    }
}

