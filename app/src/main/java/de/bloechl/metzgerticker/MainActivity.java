package de.bloechl.metzgerticker;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.webkit.JavascriptInterface;
import android.webkit.WebResourceRequest;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;

/** Zeigt die mitgelieferte Seite an. Alle fremden Links öffnen sich außerhalb der App. */
public class MainActivity extends Activity {
    private WebView web;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        web = new WebView(this);
        web.getSettings().setJavaScriptEnabled(true);
        web.getSettings().setDomStorageEnabled(true);
        web.addJavascriptInterface(new Bruecke(), "App");
        web.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) {
                oeffnen(r.getUrl());
                return true;
            }
        });
        setContentView(web);
        if (state == null || web.restoreState(state) == null) {
            web.loadUrl("file:///android_asset/index.html");
        }
    }

    private void oeffnen(Uri u) {
        String s = u.getScheme();
        String aktion;
        if ("https".equals(s)) aktion = Intent.ACTION_VIEW;
        else if ("tel".equals(s)) aktion = Intent.ACTION_DIAL;
        else if ("mailto".equals(s)) aktion = Intent.ACTION_SENDTO;
        else return;
        try {
            startActivity(new Intent(aktion, u));
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, "Dafür ist keine App installiert.", Toast.LENGTH_SHORT).show();
        }
    }

    private class Bruecke {
        @JavascriptInterface
        public void teilen(String text) {
            Intent i = new Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, text);
            runOnUiThread(() -> startActivity(Intent.createChooser(i, "Einkaufszettel teilen")));
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        web.saveState(out);
    }

    @Override
    protected void onPause() { web.onPause(); super.onPause(); }

    @Override
    protected void onResume() { super.onResume(); web.onResume(); }

    @Override
    public void onBackPressed() {
        if (web.canGoBack()) web.goBack(); else super.onBackPressed();
    }

    @Override
    protected void onDestroy() { web.destroy(); super.onDestroy(); }
}
