package com.femtoweb.browser;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.webkit.SslErrorHandler;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.net.http.SslError;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {

    private WebView webView;
    private EditText urlBar;
    private TextView tabTitle;
    private ProgressBar progressBar;
    private Button uaButton;

    private String defaultUserAgent;
    private String[] uaNames;
    private String[] uaValues;
    private int selectedUa = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        webView = (WebView) findViewById(R.id.web_view);
        urlBar = (EditText) findViewById(R.id.url_bar);
        tabTitle = (TextView) findViewById(R.id.tab_title);
        progressBar = (ProgressBar) findViewById(R.id.progress_bar);
        uaButton = (Button) findViewById(R.id.ua_button);

        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        defaultUserAgent = settings.getUserAgentString();

        uaNames = new String[] {
            "Varsayılan (Android WebView)",
            "Android mobil",
            "Linux masaüstü"
        };

        uaValues = new String[] {
            defaultUserAgent,
            "Mozilla/5.0 (Linux; Android 4.2.2; Mobile) AppleWebKit/534.30 (KHTML, like Gecko) Version/4.0 Safari/534.30",
            "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/534.30 (KHTML, like Gecko) Chrome/ Chromium Safari/534.30"
        };

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageStarted(WebView view, String url, android.graphics.Bitmap favicon) {
                progressBar.setVisibility(View.VISIBLE);
                progressBar.setProgress(0);
                urlBar.setText(url);
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                progressBar.setProgress(100);
                progressBar.setVisibility(View.GONE);
                urlBar.setText(url);
                if (view.getTitle() != null && view.getTitle().length() > 0) {
                    tabTitle.setText(view.getTitle());
                }
            }

            @Override
            public void onReceivedError(WebView view, int errorCode,
                    String description, String failingUrl) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(MainActivity.this,
                    "Sayfa yüklenemedi: " + description,
                    Toast.LENGTH_LONG).show();
            }

            @Override
            public void onReceivedSslError(WebView view, SslErrorHandler handler,
                    SslError error) {
                handler.cancel();
                progressBar.setVisibility(View.GONE);
                new AlertDialog.Builder(MainActivity.this)
                    .setTitle("HTTPS sertifika hatası")
                    .setMessage("Güvenli bağlantının sertifikası doğrulanamadı.\n\n"
                        + error.getUrl()
                        + "\n\nBağlantı güvenlik nedeniyle iptal edildi.")
                    .setPositiveButton("Tamam", null)
                    .show();
            }
        });

        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onProgressChanged(WebView view, int newProgress) {
                progressBar.setProgress(newProgress);
                if (newProgress >= 100) {
                    progressBar.setVisibility(View.GONE);
                } else {
                    progressBar.setVisibility(View.VISIBLE);
                }
            }

            @Override
            public void onReceivedTitle(WebView view, String title) {
                if (title != null && title.length() > 0) {
                    tabTitle.setText(title);
                }
            }
        });

        urlBar.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView view, int actionId, KeyEvent event) {
                if (actionId == EditorInfo.IME_ACTION_GO ||
                    (event != null && event.getKeyCode() == KeyEvent.KEYCODE_ENTER &&
                     event.getAction() == KeyEvent.ACTION_DOWN)) {
                    loadUrl(urlBar.getText().toString());
                    return true;
                }
                return false;
            }
        });

        uaButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                showUserAgentDialog();
            }
        });

        // Long-press the existing UA control to open read-only diagnostics.
        uaButton.setOnLongClickListener(new View.OnLongClickListener() {
            @Override
            public boolean onLongClick(View view) {
                showNetworkDiagnostics();
                return true;
            }
        });
    }

    private void loadUrl(String address) {
        address = address.trim();
        if (address.length() == 0) {
            return;
        }

        String lowerAddress = address.toLowerCase();
        if (!lowerAddress.startsWith("http://") &&
            !lowerAddress.startsWith("https://")) {
            address = "https://" + address;
        }

        urlBar.setText(address);
        webView.loadUrl(address);

        InputMethodManager imm = (InputMethodManager)
            getSystemService(Context.INPUT_METHOD_SERVICE);
        if (imm != null) {
            imm.hideSoftInputFromWindow(urlBar.getWindowToken(), 0);
        }
    }

    private void showUserAgentDialog() {
        new AlertDialog.Builder(this)
            .setTitle("User-Agent profili")
            .setSingleChoiceItems(uaNames, selectedUa,
                new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        selectedUa = which;
                        webView.getSettings().setUserAgentString(uaValues[which]);
                        dialog.dismiss();
                        Toast.makeText(MainActivity.this,
                            "User-Agent değiştirildi. Sayfayı yenileyin.",
                            Toast.LENGTH_SHORT).show();
                    }
                })
            .setNegativeButton("İptal", null)
            .show();
    }

    @Override
    public void onBackPressed() {
        if (webView != null && webView.canGoBack()) {
            webView.goBack();
        } else {
            super.onBackPressed();
        }
    }
}

    private void showNetworkDiagnostics() {
        new AlertDialog.Builder(MainActivity.this)
            .setTitle("Ağ tanılaması")
            .setMessage(NetworkDiagnostics.createReport())
            .setPositiveButton("Tamam", null)
            .show();
    }
