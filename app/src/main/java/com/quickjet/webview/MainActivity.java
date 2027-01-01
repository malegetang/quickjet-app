package com.quickjet.webview;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.text.InputType;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {

    private static final String PREF_NAME = "quickjet";
    private static final String KEY_ADDR = "addr";
    private static final String BG_DARK = "#12213F";
    private static final String TXT_SUB = "#9FB4D9";
    private static final String TXT_TIP = "#7C90B4";

    private WebView web;
    private String addr = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        SharedPreferences sp = getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        addr = sp.getString(KEY_ADDR, "");
        if (addr.length() > 0) {
            openWeb();
        } else {
            openSetup();
        }
    }

    private int dp(float v) {
        return (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v,
                getResources().getDisplayMetrics());
    }

    private void openSetup() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.parseColor(BG_DARK));
        root.setPadding(dp(24), dp(56), dp(24), dp(24));
        root.setGravity(Gravity.CENTER_HORIZONTAL);

        TextView title = new TextView(this);
        title.setText("快捷下载");
        title.setTextColor(Color.WHITE);
        title.setTextSize(26);
        title.setGravity(Gravity.CENTER);
        root.addView(title, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView sub = new TextView(this);
        sub.setText("连接电脑上的快捷下载\n手机和电脑要连同一个 WiFi");
        sub.setTextColor(Color.parseColor(TXT_SUB));
        sub.setTextSize(14);
        sub.setGravity(Gravity.CENTER);
        sub.setPadding(0, dp(10), 0, dp(28));
        root.addView(sub, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        final EditText input = new EditText(this);
        input.setHint("192.168.3.26:18777");
        input.setHintTextColor(Color.parseColor(TXT_TIP));
        input.setTextColor(Color.WHITE);
        input.setTextSize(16);
        input.setSingleLine(true);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI);
        root.addView(input, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        Button go = new Button(this);
        go.setText("连接");
        go.setTextSize(17);
        LinearLayout.LayoutParams btnLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        btnLp.topMargin = dp(20);
        root.addView(go, btnLp);

        TextView tip = new TextView(this);
        tip.setText("地址在电脑页面右上角，形如\nhttp://192.168.3.26:18777\n电脑重启路由器后 IP 可能会变，变了过来改一下");
        tip.setTextColor(Color.parseColor(TXT_TIP));
        tip.setTextSize(12);
        tip.setPadding(0, dp(16), 0, 0);
        root.addView(tip, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        go.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String t = input.getText().toString().trim();
                if (t.length() == 0) {
                    Toast.makeText(MainActivity.this, "先填一个地址", Toast.LENGTH_SHORT).show();
                    return;
                }
                t = t.replace(" ", "");
                if (!t.startsWith("http://") && !t.startsWith("https://")) {
                    t = "http://" + t;
                }
                addr = t;
                getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
                        .edit().putString(KEY_ADDR, addr).apply();
                openWeb();
            }
        });

        setContentView(root);
    }

    private void openWeb() {
        web = new WebView(this);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setDatabaseEnabled(true);
        s.setUseWideViewPort(true);
        s.setLoadWithOverviewMode(true);
        s.setBuiltInZoomControls(false);
        s.setDisplayZoomControls(false);
        s.setMediaPlaybackRequiresUserGesture(false);
        s.setCacheMode(WebSettings.LOAD_DEFAULT);
        s.setMixedContentMode(WebSettings.MIXED_CONTENT_ALWAYS_ALLOW);

        web.setBackgroundColor(Color.parseColor("#F2F4F8"));
        web.setWebChromeClient(new WebChromeClient());
        web.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, String url) {
                view.loadUrl(url);
                return true;
            }

            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                view.loadUrl(request.getUrl().toString());
                return true;
            }

            @Override
            public void onReceivedError(WebView view, int errorCode, String description,
                                        String failingUrl) {
                String html = "<html><head><meta name='viewport' content='width=device-width,initial-scale=1'>"
                        + "</head><body style='margin:0;padding:40px 24px;font-family:sans-serif;"
                        + "background:#F2F4F8;color:#40506B;line-height:1.9'>"
                        + "<h2 style='font-size:19px;color:#1A2233'>连不上电脑</h2>"
                        + "<p style='font-size:14px'>按顺序检查：</p>"
                        + "<p style='font-size:14px'>1. 电脑上的「快捷下载」是不是开着<br>"
                        + "2. 手机和电脑是不是同一个 WiFi（手机别用流量）<br>"
                        + "3. 地址是不是变了（电脑重启路由器后 IP 会变）<br>"
                        + "4. 电脑上「放行防火墙（手机访问）.bat」是不是点过</p>"
                        + "<p style='font-size:13px;color:#7C90B4;margin-top:24px'>"
                        + "改地址：按手机返回键，选「重新填地址」</p>"
                        + "</body></html>";
                view.loadDataWithBaseURL(null, html, "text/html", "utf-8", null);
            }
        });

        web.loadUrl(addr);
        setContentView(web, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
    }

    private void resetAddress() {
        addr = "";
        getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
                .edit().remove(KEY_ADDR).apply();
        if (web != null) {
            web.destroy();
            web = null;
        }
        openSetup();
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_BACK) {
            if (web != null && web.canGoBack()) {
                web.goBack();
                return true;
            }
            new AlertDialog.Builder(this)
                    .setTitle("快捷下载")
                    .setItems(new String[]{"重新填地址", "退出"}, new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface d, int which) {
                            if (which == 0) {
                                resetAddress();
                            } else {
                                finish();
                            }
                        }
                    })
                    .show();
            return true;
        }
        return super.onKeyDown(keyCode, event);
    }

    @Override
    protected void onDestroy() {
        if (web != null) {
            web.destroy();
            web = null;
        }
        super.onDestroy();
    }
}
