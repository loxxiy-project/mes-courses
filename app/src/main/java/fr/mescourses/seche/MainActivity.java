package fr.mescourses.seche;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.webkit.JavascriptInterface;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import com.google.mlkit.vision.barcode.common.Barcode;
import com.google.mlkit.vision.codescanner.GmsBarcodeScanner;
import com.google.mlkit.vision.codescanner.GmsBarcodeScannerOptions;
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning;

import org.json.JSONObject;

public class MainActivity extends Activity {
  private WebView web;

  private void sendJs(final String js) {
    runOnUiThread(new Runnable() {
      @Override
      public void run() {
        if (web != null) web.evaluateJavascript(js, null);
      }
    });
  }

  private void sendCode(String code) {
    sendJs("window.onScan && window.onScan(" + (code == null ? "null" : JSONObject.quote(code)) + ")");
  }

  private void sendError(String msg) {
    sendJs("window.onScanError && window.onScanError(" + JSONObject.quote(msg == null ? "" : msg) + ")");
  }

  public class Bridge {
    @JavascriptInterface
    public void scan() {
      runOnUiThread(new Runnable() {
        @Override
        public void run() {
          try {
            GmsBarcodeScannerOptions opts = new GmsBarcodeScannerOptions.Builder()
                .setBarcodeFormats(Barcode.FORMAT_EAN_13, Barcode.FORMAT_EAN_8, Barcode.FORMAT_UPC_A, Barcode.FORMAT_UPC_E)
                .build();
            GmsBarcodeScanner scanner = GmsBarcodeScanning.getClient(MainActivity.this, opts);
            scanner.startScan()
                .addOnSuccessListener(b -> sendCode(b.getRawValue()))
                .addOnCanceledListener(() -> sendCode(null))
                .addOnFailureListener(e -> sendError(e.getMessage()));
          } catch (Throwable t) {
            sendError(t.getMessage());
          }
        }
      });
    }
  }

  @Override
  protected void onCreate(Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    getWindow().setStatusBarColor(Color.parseColor("#1d6b3c"));
    web = new WebView(this);
    WebSettings s = web.getSettings();
    s.setJavaScriptEnabled(true);
    s.setDomStorageEnabled(true);
    s.setAllowFileAccess(true);
    s.setCacheMode(WebSettings.LOAD_DEFAULT);
    web.addJavascriptInterface(new Bridge(), "Android");
    web.setWebViewClient(new WebViewClient() {
      @Override
      public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest req) {
        Uri u = req.getUrl();
        if ("file".equals(u.getScheme())) return false;
        startActivity(new Intent(Intent.ACTION_VIEW, u));
        return true;
      }
    });
    setContentView(web);
    if (savedInstanceState != null) web.restoreState(savedInstanceState);
    else web.loadUrl("file:///android_asset/index.html");
  }

  @Override
  protected void onSaveInstanceState(Bundle out) {
    super.onSaveInstanceState(out);
    web.saveState(out);
  }

  @Override
  public void onBackPressed() {
    if (web.canGoBack()) web.goBack(); else super.onBackPressed();
  }
}
