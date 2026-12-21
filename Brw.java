import android.app.Activity;
import android.content.Context;
import android.graphics.Color;
import android.os.Handler;
import android.os.Looper;
import android.text.InputType;
import android.util.Log;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.io.FileWriter;
import java.lang.reflect.Field;
import java.net.URLEncoder;
import java.util.Map;

public class Brw implements Runnable, View.OnClickListener, View.OnTouchListener, TextView.OnEditorActionListener {
    static Brw ui;
    static String pkg = "";
    final String first;
    Activity a;
    LinearLayout root, body;
    TextView title, min, max, close, back, fwd, reload, grip;
    EditText bar;
    WebView wv;
    TextView mute;
    FrameLayout area;
    float d, dx, dy;
    int w, h, sw, sh;
    boolean isMin, isMax;
    float oldX, oldY, oldS;

    Brw(String u) { first = u; }

    public static void start(Context c, String u) {
        pkg = c.getPackageName();
        new Handler(Looper.getMainLooper()).post(ui != null ? ui : new Brw(u));
    }

    static Activity activity() throws Exception {
        Class<?> at = Class.forName("android.app.ActivityThread");
        Object th = at.getMethod("currentActivityThread").invoke(null);
        Field f = at.getDeclaredField("mActivities");
        f.setAccessible(true);
        for (Object r : ((Map<?, ?>) f.get(th)).values()) {
            Field af = r.getClass().getDeclaredField("activity");
            af.setAccessible(true);
            Activity x = (Activity) af.get(r);
            if (x != null && !x.isFinishing()) return x;
        }
        return null;
    }

    public void run() {
        try {
            if (root != null) {
                root.setVisibility(root.getVisibility() == View.VISIBLE ? View.GONE : View.VISIBLE);
                return;
            }
            a = activity();
            if (a == null) { log("activity tidak ada"); return; }
            build();
            ui = this;
            log("jendela dibuat");
        } catch (Throwable t) {
            log("error " + t);
        }
    }

    int dp(int v) { return (int) (v * d); }

    TextView btn(LinearLayout p, String s) {
        TextView t = new TextView(a);
        t.setText(s);
        t.setTextColor(Color.WHITE);
        t.setTextSize(16);
        t.setGravity(Gravity.CENTER);
        t.setOnClickListener(this);
        p.addView(t, new LinearLayout.LayoutParams(dp(36), dp(32)));
        return t;
    }

    LinearLayout row(int color) {
        LinearLayout l = new LinearLayout(a);
        l.setBackgroundColor(color);
        return l;
    }

    void build() {
        d = a.getResources().getDisplayMetrics().density;
        sw = a.getResources().getDisplayMetrics().widthPixels;
        sh = a.getResources().getDisplayMetrics().heightPixels;
        w = sw * 7 / 10;
        h = sh * 7 / 10;

        root = new LinearLayout(a);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.rgb(32, 33, 36));
        root.setClickable(true);

        LinearLayout head = row(Color.rgb(20, 21, 24));
        title = new TextView(a);
        title.setText("Browser");
        title.setTextColor(Color.WHITE);
        title.setSingleLine(true);
        title.setGravity(Gravity.CENTER_VERTICAL);
        title.setPadding(dp(10), 0, 0, 0);
        title.setOnTouchListener(this);
        head.addView(title, new LinearLayout.LayoutParams(0, dp(32), 1));
        min = btn(head, "—");
        max = btn(head, "□");
        close = btn(head, "✕");
        root.addView(head);

        body = new LinearLayout(a);
        body.setOrientation(LinearLayout.VERTICAL);
        LinearLayout tools = row(Color.rgb(45, 46, 50));
        back = btn(tools, "◀");
        fwd = btn(tools, "▶");
        reload = btn(tools, "⟳");
        mute = btn(tools, "🔊");
        bar = new EditText(a);
        bar.setSingleLine(true);
        bar.setTextSize(13);
        bar.setTextColor(Color.WHITE);
        bar.setHintTextColor(Color.GRAY);
        bar.setHint("Cari atau ketik URL");
        bar.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI);
        bar.setImeOptions(EditorInfo.IME_ACTION_GO | EditorInfo.IME_FLAG_NO_EXTRACT_UI);
        bar.setSelectAllOnFocus(true);
        bar.setOnEditorActionListener(this);
        tools.addView(bar, new LinearLayout.LayoutParams(0, dp(36), 1));
        body.addView(tools);

        wv = new WebView(a);
        wv.getSettings().setJavaScriptEnabled(true);
        wv.getSettings().setDomStorageEnabled(true);
        wv.setWebChromeClient(new android.webkit.WebChromeClient() {
            View full;
            CustomViewCallback cb;
            public void onShowCustomView(View v, CustomViewCallback c) {
                if (full != null) { c.onCustomViewHidden(); return; }
                full = v;
                cb = c;
                v.setBackgroundColor(Color.BLACK);
                area.addView(v, new FrameLayout.LayoutParams(-1, -1));
            }
            public void onHideCustomView() {
                if (full == null) return;
                ((android.view.ViewGroup) full.getParent()).removeView(full);
                full = null;
                cb.onCustomViewHidden();
            }
            public boolean onConsoleMessage(android.webkit.ConsoleMessage m) {
                if (m.message().startsWith("BRW ")) {
                    try {
                        FileWriter f = new FileWriter("/storage/emulated/0/Android/media/" + pkg + "/brw_media.log", true);
                        f.write(m.message() + "\n");
                        f.close();
                    } catch (Throwable t) {}
                }
                return true;
            }
        });
        wv.setWebViewClient(new WebViewClient() {
            public boolean shouldOverrideUrlLoading(WebView v, String u) {
                return !u.startsWith("http");
            }
            public void onPageStarted(WebView v, String u, android.graphics.Bitmap icon) {
                if (u.startsWith("https://m.youtube.com") && !u.contains("app=desktop")) {
                    v.stopLoading();
                    v.loadUrl(u.replace("//m.youtube.com", "//www.youtube.com")
                        + (u.contains("?") ? "&" : "?") + "app=desktop&persist_app=1");
                }
            }
            public void onPageFinished(WebView v, String u) {
                title.setText(v.getTitle());
                if (!bar.hasFocus()) bar.setText(u);
                v.evaluateJavascript("if(!window.__b){window.__b=1;var l=function(m){console.log('BRW '+m)};"
                    + "['play','playing','pause','waiting','stalled','error'].forEach(function(n){document.addEventListener(n,function(e){var x=e.target;"
                    + "l(n+' t='+x.currentTime+' rs='+x.readyState+' vis='+document.visibilityState+(x.error?' err='+x.error.code:''))},true)});"
                    + "var p=HTMLMediaElement.prototype.pause;HTMLMediaElement.prototype.pause=function(){if(Date.now()-(window.__t||0)<1500)return p.apply(this,arguments);l('pause diblok')};['touchstart','touchend','click'].forEach(function(n){window.addEventListener(n,function(){window.__t=Date.now()},true)})}", null);
            }
        });
        area = new FrameLayout(a);
        area.addView(wv, new FrameLayout.LayoutParams(-1, -1));
        body.addView(area, new LinearLayout.LayoutParams(-1, 0, 1));

        LinearLayout foot = row(Color.rgb(20, 21, 24));
        foot.setGravity(Gravity.END);
        grip = new TextView(a);
        grip.setText("◢");
        grip.setTextColor(Color.LTGRAY);
        grip.setGravity(Gravity.CENTER);
        grip.setOnTouchListener(this);
        foot.addView(grip, new LinearLayout.LayoutParams(dp(40), dp(24)));
        body.addView(foot);
        root.addView(body, new LinearLayout.LayoutParams(-1, 0, 1));

        a.addContentView(root, new FrameLayout.LayoutParams(w, h, Gravity.TOP | Gravity.LEFT));
        root.setPivotX(0);
        root.setPivotY(0);
        root.setX((sw - w) / 2);
        root.setY((sh - h) / 2);
        wv.loadUrl(first);
    }

    void size(int nw, int nh) {
        FrameLayout.LayoutParams p = (FrameLayout.LayoutParams) root.getLayoutParams();
        p.width = nw;
        p.height = nh;
        root.setLayoutParams(p);
    }

    public void onClick(View v) {
        if (v == back && wv.canGoBack()) wv.goBack();
        else if (v == fwd && wv.canGoForward()) wv.goForward();
        else if (v == reload) wv.reload();
        else if (v == mute) wv.evaluateJavascript("var x=document.querySelector('video');if(x)x.muted=!x.muted", null);
        else if (v == close) root.setVisibility(View.GONE);
        else if (v == min) {
            isMin = !isMin;
            body.setVisibility(isMin ? View.GONE : View.VISIBLE);
            size(isMin ? dp(220) : w, isMin ? -2 : h);
        } else if (v == max && !isMin) {
            isMax = !isMax;
            if (isMax) { oldX = root.getX(); oldY = root.getY(); }
            if (isMax) oldS = root.getScaleX();
            zoom(isMax ? Math.min((float) sw / w, (float) sh / h) : oldS);
            root.setX(isMax ? 0 : oldX);
            root.setY(isMax ? 0 : oldY);
        }
    }

    void zoom(float z) {
        root.setScaleX(z);
        root.setScaleY(z);
    }

    public boolean onTouch(View v, MotionEvent e) {
        if (isMax) return true;
        int act = e.getActionMasked();
        if (act == MotionEvent.ACTION_DOWN) {
            dx = e.getRawX() - (v == title ? root.getX() : w * root.getScaleX());
            dy = e.getRawY() - root.getY();
        } else if (act == MotionEvent.ACTION_MOVE) {
            if (v == title) {
                root.setX(Math.max(0, Math.min(sw - dp(80), e.getRawX() - dx)));
                root.setY(Math.max(0, Math.min(sh - dp(32), e.getRawY() - dy)));
            } else {
                float z = (e.getRawX() - dx) / w;
                zoom(Math.max(0.4f, Math.min(Math.min((float) sw / w, (float) sh / h), z)));
            }
        }
        return true;
    }

    public boolean onEditorAction(TextView t, int id, KeyEvent k) {
        String s = bar.getText().toString().trim();
        if (s.length() == 0) return true;
        try {
            if (!s.startsWith("http")) {
                if (s.contains(".") && !s.contains(" ")) s = "https://" + s;
                else s = "https://www.google.com/search?q=" + URLEncoder.encode(s, "UTF-8");
            }
        } catch (Exception ex) { return true; }
        wv.loadUrl(s);
        bar.clearFocus();
        ((InputMethodManager) a.getSystemService(Context.INPUT_METHOD_SERVICE)).hideSoftInputFromWindow(bar.getWindowToken(), 0);
        return true;
    }

    static void log(String s) {
        Log.i("brw", "java: " + s);
        try {
            FileWriter f = new FileWriter("/data/data/" + pkg + "/brw.log", true);
            f.write("java: " + s + "\n");
            f.close();
        } catch (Throwable t) {}
    }
}
