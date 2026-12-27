package io.github.temsilpro;
import android.app.Activity;
import android.content.*;
import android.net.*;
import android.os.*;
import android.webkit.*;
import android.widget.Toast;
import java.io.InputStream;
import java.util.*;

public class MainActivity extends Activity {
  static final String HOST = "temsilpro.github.io", HOME = "https://" + HOST + "/";
  WebView w; ValueCallback<Uri[]> cb;

  boolean online() {
    ConnectivityManager c = (ConnectivityManager) getSystemService(CONNECTIVITY_SERVICE);
    NetworkCapabilities n = c.getNetworkCapabilities(c.getActiveNetwork());
    return n != null && n.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED);
  }
  // Internet yoksa uygulama icindeki kopyadan acilir; adres ayni oldugu icin kayitlar korunur.
  WebResourceResponse local(WebResourceRequest r) {
    Uri u = r.getUrl();
    if (!HOST.equals(u.getHost()) || !"GET".equals(r.getMethod()) || online()) return null;
    String p = u.getPath() == null || u.getPath().equals("/") ? "index.html" : u.getPath().substring(1);
    try {
      InputStream in = getAssets().open("www/" + p);
      String e = p.substring(p.lastIndexOf('.') + 1), m;
      switch (e) { case "html": m = "text/html"; break; case "js": m = "text/javascript"; break; case "json": m = "application/json"; break;
        case "webmanifest": m = "application/manifest+json"; break; case "png": m = "image/png"; break; case "jpg": m = "image/jpeg"; break; default: m = "video/mp4"; }
      return new WebResourceResponse(m, m.startsWith("image") || m.startsWith("video") ? null : "utf-8", in);
    } catch (Exception x) { return null; }
  }
  void external(Uri u) {
    try { startActivity(new Intent(Intent.ACTION_VIEW, u).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)); }
    catch (Exception e) { Toast.makeText(this, "Bu bağlantıyı açacak uygulama bulunamadı", Toast.LENGTH_LONG).show(); }
  }
  @Override protected void onCreate(Bundle b) {
    super.onCreate(b);
    w = new WebView(this); w.setBackgroundColor(0xFF052B55); setContentView(w);
    WebSettings s = w.getSettings();
    s.setJavaScriptEnabled(true); s.setDomStorageEnabled(true); s.setDatabaseEnabled(true); s.setTextZoom(100); s.setMinimumFontSize(1); s.setMinimumLogicalFontSize(1);
    s.setAllowFileAccess(false); s.setSupportMultipleWindows(false); s.setJavaScriptCanOpenWindowsAutomatically(true);
    s.setUserAgentString(s.getUserAgentString() + " TemsilProApp/8.96");
    if (Build.VERSION.SDK_INT >= 24) ServiceWorkerController.getInstance().setServiceWorkerClient(new ServiceWorkerClient() {
      @Override public WebResourceResponse shouldInterceptRequest(WebResourceRequest r) { return local(r); } });
    w.setWebViewClient(new WebViewClient() {
      @Override public WebResourceResponse shouldInterceptRequest(WebView v, WebResourceRequest r) { return local(r); }
      boolean go(Uri u) {
        if (HOST.equals(u.getHost())) return false;
        String c = u.getScheme();
        if ("https".equals(c) || "http".equals(c) || "tel".equals(c) || "mailto".equals(c) || "whatsapp".equals(c)) external(u);
        return true;
      }
      @Override public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) { return r.isForMainFrame() && go(r.getUrl()); }
      @Override public boolean shouldOverrideUrlLoading(WebView v, String u) { return go(Uri.parse(u)); }
    });
    w.setWebChromeClient(new WebChromeClient() {
      @Override public boolean onShowFileChooser(WebView v, ValueCallback<Uri[]> f, FileChooserParams p) {
        if (cb != null) cb.onReceiveValue(null); cb = f;
        try { startActivityForResult(p.createIntent(), 7); return true; } catch (Exception e) { cb = null; return false; }
      }
    });
    w.setDownloadListener((u, a, d, m, l) -> {
      if (u.startsWith("http")) external(Uri.parse(u));
      else Toast.makeText(this, "Takvim dosyası için temsilpro.github.io adresini tarayıcıda açın", Toast.LENGTH_LONG).show(); });
    if (b == null || w.restoreState(b) == null) w.loadUrl(HOME);
  }
  @Override protected void onSaveInstanceState(Bundle b) { super.onSaveInstanceState(b); w.saveState(b); }
  @Override protected void onActivityResult(int q, int r, Intent i) {
    if (q == 7 && cb != null) { cb.onReceiveValue(WebChromeClient.FileChooserParams.parseResult(r, i)); cb = null; }
  }
  @Override public void onBackPressed() { if (w.canGoBack()) w.goBack(); else moveTaskToBack(true); }
}
