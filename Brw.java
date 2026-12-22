import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.ScaleGestureDetector;
import android.widget.ProgressBar;
import android.os.Handler;
import android.os.Looper;
import android.text.InputType;
import android.util.Log;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.webkit.CookieManager;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.io.FileWriter;
import java.lang.reflect.Field;
import java.net.URLEncoder;
import java.util.Map;

public class Brw implements Runnable, View.OnClickListener, View.OnTouchListener, TextView.OnEditorActionListener {
    static final String DESK = "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36";
    static final String[] ADS = {"doubleclick.net", "googlesyndication.com", "googleadservices.com",
        "adservice.google", "adsystem.com", "adnxs.com", "taboola.com", "outbrain.com",
        "popads", "popcash", "propellerads", "exoclick"};
    static final String TT = "(function(){if(window.__tt)return;window.__tt=1;"
        + "var RB=/nanti saja|not now|maybe later|tidak sekarang|lain kali/i;"
        + "var RP=/pengalaman lebih lengkap|full app experience|full experience|great features on the app|open tiktok|buka tiktok|buka aplikasi|open app|get the app|dapatkan aplikasi/i;"
        + "var busy=0;"
        + "function kill2(){var bs=document.querySelectorAll('button,a,div[role=button]');"
        + "for(var i=0;i<bs.length;i++){var x=(bs[i].innerText||'').trim();"
        + "if(!/^(open tiktok|buka tiktok)$/i.test(x))continue;"
        + "var e=bs[i],f=null;"
        + "for(var k=0;k<8&&e&&e!==document.body;k++){"
        + "if((e.innerText||'').length>=400)break;"
        + "var p=getComputedStyle(e).position;if(p==='fixed'||p==='absolute')f=e;e=e.parentElement}"
        + "if(f){f.style.display='none';var s=f.previousElementSibling;"
        + "if(s&&!(s.innerText||'').trim()&&getComputedStyle(s).position==='fixed')s.style.display='none';"
        + "document.body.style.overflow=''}}}"
        + "function scan(){busy=0;kill2();"
        + "var ds=document.querySelectorAll('[role=dialog],[class*=Modal],[class*=modal],[class*=Popup],[class*=popup],[class*=Banner],[class*=banner]');"
        + "for(var i=0;i<ds.length;i++){var d=ds[i];var t=d.innerText||'';"
        + "if(t.length>600||!RP.test(t))continue;"
        + "var bs=d.querySelectorAll('button,a,div[role=button],span');var done=0;"
        + "for(var j=0;j<bs.length;j++){var x=(bs[j].innerText||'').trim();if(x.length<30&&RB.test(x)){bs[j].click();done=1;break}}"
        + "if(!done){var c=d.querySelector('[aria-label*=lose],[aria-label*=utup],[class*=lose]');if(c){c.click();done=1}}"
        + "if(!done)d.style.display='none';"
        + "document.body.style.overflow='';}}"
        + "new MutationObserver(function(){if(!busy){busy=1;setTimeout(scan,300)}}).observe(document.documentElement,{childList:true,subtree:true});"
        + "setInterval(function(){var vs=document.querySelectorAll('video');for(var i=0;i<vs.length;i++){if(vs[i].muted){vs[i].muted=false;vs[i].volume=1}}},800);"
        + "scan();})()";
    static boolean isAppLink(String u) {
        if (u == null) return false;
        if (!u.startsWith("http")) return true;
        String h = android.net.Uri.parse(u).getHost();
        if (h == null) return false;
        if (h.endsWith("onelink.me") || h.startsWith("snssdk") || h.endsWith("apps.apple.com") || h.endsWith("itunes.apple.com")) return true;
        return h.equals("play.google.com") && u.contains("/store");
    }

    static boolean isTT(String u) {
        String h = u == null ? null : android.net.Uri.parse(u).getHost();
        return h != null && h.endsWith("tiktok.com");
    }

    static Brw ui;
    static String pkg = "";
    final String first;
    Activity a;
    SharedPreferences sp;
    LinearLayout root, body, panel;
    ScrollView sv;
    TextView title, min, max, close, back, fwd, reload, gear, grip;
    EditText bar;
    WebView wv;
    FrameLayout area;
    ProgressBar prog;
    ScaleGestureDetector sg;
    float pz = 1, tmp = 1;
    long lt;
    View fr;
    float d, dx, dy, oldX, oldY, px = -1, py = -1, us = 1;
    int w, h, sw, sh, pg = 100, uis = 100;
    boolean isMin, isMax, isMini, desk, js = true, pOpen, adb = true, skip = true;
    float spd = 1f;
    String mode = "s";
    int lastFit;
    java.util.HashSet<WebView> dm = new java.util.HashSet<WebView>();
    String lnk, img;
    int alpha = 100;
    boolean nextPriv;
    java.util.HashSet<WebView> priv = new java.util.HashSet<WebView>();
    LinearLayout findRow;
    EditText findBar;
    TextView mini, fup, fdn, fx, mdrag, mexit, mgrip;
    LinearLayout mbar, headL, toolsL, footL, tabRow;
    android.widget.HorizontalScrollView tabScroll;
    java.util.ArrayList<WebView> tabs = new java.util.ArrayList<WebView>();
    String home;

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
            sp = a.getSharedPreferences("brw", 0);
            uis = sp.getInt("ui", 60);
            alpha = sp.getInt("alpha", 100);
            w = sp.getInt("w", 0);
            h = sp.getInt("h", 0);
            px = sp.getFloat("px", -1);
            py = sp.getFloat("py", -1);
            pg = sp.getInt("pg", 100);
            desk = sp.getBoolean("desk", false);
            js = sp.getBoolean("js", true);
            spd = sp.getFloat("spd", 1f);
            adb = sp.getBoolean("adb", true);
            skip = sp.getBoolean("skip", true);
            home = sp.getString("home", first);
            build();
            ui = this;
            log("jendela dibuat");
        } catch (Throwable t) {
            log("error " + t);
        }
    }

    int dp(int v) { return (int) (v * d * us); }

    TextView btn(LinearLayout p, String s) {
        TextView t = new TextView(a);
        t.setText(s);
        t.setTextColor(Color.WHITE);
        t.setTextSize(16 * us);
        t.setGravity(Gravity.CENTER);
        t.setOnClickListener(this);
        p.addView(t, new LinearLayout.LayoutParams(dp(36), dp(32)));
        return t;
    }

    GradientDrawable rr(int c, int r) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(c);
        g.setCornerRadius(dp(r));
        return g;
    }

    LinearLayout row(int color) {
        LinearLayout l = new LinearLayout(a);
        l.setBackgroundColor(color);
        return l;
    }

    void makeWeb(String url) {
        wv = new WebView(a);
        wv.getSettings().setDomStorageEnabled(true);
        applySettings();
        wv.setWebChromeClient(new WebChromeClient() {
            public void onProgressChanged(WebView v, int p) {
                if (v != wv) return;
                prog.setProgress(p);
                prog.setVisibility(p < 100 ? View.VISIBLE : View.GONE);
            }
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
                ((ViewGroup) full.getParent()).removeView(full);
                full = null;
                cb.onCustomViewHidden();
            }
        });
        wv.setWebViewClient(new WebViewClient() {
            public android.webkit.WebResourceResponse shouldInterceptRequest(WebView v, android.webkit.WebResourceRequest r) {
                if (adb) {
                    String u = r.getUrl().toString();
                    for (String h : ADS) {
                        if (u.contains(h)) return new android.webkit.WebResourceResponse("text/plain", "utf-8", new java.io.ByteArrayInputStream(new byte[0]));
                    }
                }
                return null;
            }
            public boolean shouldOverrideUrlLoading(WebView v, String u) {
                return isAppLink(u);
            }
            public void onPageStarted(WebView v, String u, android.graphics.Bitmap icon) {
                if (isAppLink(u)) { v.stopLoading(); if (v.canGoBack()) v.goBack(); return; }
                v.getSettings().setMediaPlaybackRequiresUserGesture(!isTT(u));
                boolean want = desk || isTT(u);
                if (want != dm.contains(v)) {
                    setDesk(v, want);
                    v.stopLoading();
                    v.loadUrl(u);
                    return;
                }
                pz = 1;
                if (u.startsWith("https://m.youtube.com") && !u.contains("app=desktop")) {
                    v.stopLoading();
                    v.loadUrl(u.replace("//m.youtube.com", "//www.youtube.com")
                        + (u.contains("?") ? "&" : "?") + "app=desktop&persist_app=1");
                }
            }
            public void onPageFinished(WebView v, String u) {
                if (!priv.contains(v)) addHist(v.getTitle(), u);
                if (v == wv) {
                    title.setText(v.getTitle());
                    if (!bar.hasFocus()) bar.setText(u);
                }
                refreshTabs();
                v.evaluateJavascript("window.__rate=" + spd + ";window.__skip=" + skip + ";if(!window.__c){window.__c=1;setInterval(function(){var v=document.querySelector('video');if(!v)return;var ad=document.querySelector('.ad-showing');if(window.__skip){var b=document.querySelector('.ytp-ad-skip-button,.ytp-ad-skip-button-modern,.ytp-skip-ad-button');if(b)b.click();var c=document.querySelector('.ytp-ad-overlay-close-button');if(c)c.click();if(ad&&isFinite(v.duration)&&v.duration>0)v.currentTime=v.duration}if(window.__rate&&!ad&&v.playbackRate!=window.__rate)v.playbackRate=window.__rate},500)}", null);
                v.evaluateJavascript("if(!window.__b){window.__b=1;var p=HTMLMediaElement.prototype.pause;HTMLMediaElement.prototype.pause=function(){if(Date.now()-(window.__t||0)<1500)return p.apply(this,arguments)};['touchstart','touchend','click'].forEach(function(n){window.addEventListener(n,function(){window.__t=Date.now()},true)})}", null);
                String th = android.net.Uri.parse(u).getHost();
                if (th != null && th.endsWith("tiktok.com")) v.evaluateJavascript(TT, null);
                if (dm.contains(v)) v.evaluateJavascript(vp(), null);
            }
        });
        sg = new ScaleGestureDetector(a, new ScaleGestureDetector.SimpleOnScaleGestureListener() {
            public boolean onScale(ScaleGestureDetector g) {
                tmp = Math.max(0.5f / pz, Math.min(3f / pz, tmp * g.getScaleFactor()));
                wv.setPivotX(g.getFocusX());
                wv.setPivotY(g.getFocusY());
                wv.setScaleX(tmp);
                wv.setScaleY(tmp);
                return true;
            }
            public void onScaleEnd(ScaleGestureDetector g) {
                pz = pz * tmp;
                tmp = 1;
                wv.setScaleX(1);
                wv.setScaleY(1);
                wv.evaluateJavascript("document.documentElement.style.zoom=" + pz, null);
            }
        });
        wv.setOnTouchListener(new View.OnTouchListener() {
            public boolean onTouch(View v, MotionEvent e) {
                sg.onTouchEvent(e);
                return sg.isInProgress();
            }
        });
        wv.setOnLongClickListener(new View.OnLongClickListener() {
            public boolean onLongClick(View v) {
                if (isMini) return false;
                WebView.HitTestResult r = ((WebView) v).getHitTestResult();
                int ty = r.getType();
                String ex = r.getExtra();
                if (ex == null) return false;
                if (ty == WebView.HitTestResult.SRC_ANCHOR_TYPE) { lnk = ex; img = null; }
                else if (ty == WebView.HitTestResult.IMAGE_TYPE || ty == WebView.HitTestResult.SRC_IMAGE_ANCHOR_TYPE) { img = ex; lnk = null; }
                else return false;
                mode = "l";
                pOpen = true;
                sv.setVisibility(View.VISIBLE);
                fillPanel();
                return true;
            }
        });
        wv.setDownloadListener(new android.webkit.DownloadListener() {
            public void onDownloadStart(String url, String ua, String cd, String mime, long len) {
                dl(url, ua, cd, mime);
            }
        });
        if (nextPriv) {
            priv.add(wv);
            nextPriv = false;
            wv.getSettings().setCacheMode(WebSettings.LOAD_NO_CACHE);
            wv.getSettings().setSaveFormData(false);
        }
        tabs.add(wv);
        wv.loadUrl(url);
    }

    void setDesk(WebView x, boolean d) {
        WebSettings st = x.getSettings();
        st.setUserAgentString(d ? DESK : null);
        st.setUseWideViewPort(d);
        st.setLoadWithOverviewMode(d);
        x.setInitialScale(d ? fitPct(x) : (pg == 100 ? 0 : pg));
        if (d) dm.add(x); else dm.remove(x);
    }

    void applySettings() {
        wv.getSettings().setJavaScriptEnabled(js);
        setDesk(wv, desk);
    }

    void build() {
        d = a.getResources().getDisplayMetrics().density;
        sw = a.getResources().getDisplayMetrics().widthPixels;
        sh = a.getResources().getDisplayMetrics().heightPixels;
        us = uis / 100f;
        if (w == 0 || h == 0) { w = sw * 7 / 10; h = sh * 7 / 10; }
        else {
            w = Math.min(w, sw);
            h = Math.min(h, sh);
            if (px > sw - dp(80) || py > sh - dp(32)) { px = -1; py = -1; }
        }

        root = new LinearLayout(a);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackground(rr(0xFF1E1F24, 14));
        root.setClipToOutline(true);
        root.setClickable(true);

        LinearLayout head = headL = row(0xFF16171B);
        title = new TextView(a);
        title.setText("Browser");
        title.setTextColor(Color.WHITE);
        title.setTextSize(14 * us);
        title.setSingleLine(true);
        title.setGravity(Gravity.CENTER_VERTICAL);
        title.setPadding(dp(10), 0, 0, 0);
        title.setOnTouchListener(this);
        head.addView(title, new LinearLayout.LayoutParams(0, dp(32), 1));
        mini = btn(head, "◱");
        min = btn(head, "—");
        max = btn(head, "□");
        close = btn(head, "✕");
        close.setTextColor(0xFFFF6B6B);
        root.addView(head);

        body = new LinearLayout(a);
        body.setOrientation(LinearLayout.VERTICAL);
        LinearLayout tools = toolsL = row(0xFF1E1F24);
        back = btn(tools, "◀");
        fwd = btn(tools, "▶");
        reload = btn(tools, "⟳");
        gear = btn(tools, "⚙");
        bar = new EditText(a);
        bar.setSingleLine(true);
        bar.setBackground(rr(0xFF33353B, 18));
        bar.setPadding(dp(14), 0, dp(14), 0);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setIncludeFontPadding(false);
        bar.setTextSize(13 * us);
        bar.setTextColor(Color.WHITE);
        bar.setHintTextColor(Color.GRAY);
        bar.setHint("Cari atau ketik URL");
        bar.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI);
        bar.setImeOptions(EditorInfo.IME_ACTION_GO | EditorInfo.IME_FLAG_NO_EXTRACT_UI);
        bar.setSelectAllOnFocus(true);
        bar.setOnEditorActionListener(this);
        tools.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams bl = new LinearLayout.LayoutParams(0, dp(34), 1);
        bl.setMargins(dp(4), dp(4), dp(8), dp(4));
        tools.addView(bar, bl);
        body.addView(tools);
        tabScroll = new android.widget.HorizontalScrollView(a);
        tabScroll.setBackgroundColor(0xFF16171B);
        tabScroll.setHorizontalScrollBarEnabled(false);
        tabRow = new LinearLayout(a);
        tabRow.setGravity(Gravity.CENTER_VERTICAL);
        tabScroll.addView(tabRow);
        body.addView(tabScroll, new LinearLayout.LayoutParams(-1, dp(34)));
        findRow = row(0xFF16171B);
        findRow.setGravity(Gravity.CENTER_VERTICAL);
        findBar = new EditText(a);
        findBar.setSingleLine(true);
        findBar.setTextSize(13 * us);
        findBar.setTextColor(Color.WHITE);
        findBar.setHintTextColor(Color.GRAY);
        findBar.setHint("Cari di halaman");
        findBar.setBackground(rr(0xFF33353B, 18));
        findBar.setPadding(dp(14), 0, dp(14), 0);
        findBar.setGravity(Gravity.CENTER_VERTICAL);
        findBar.setIncludeFontPadding(false);
        findBar.setImeOptions(EditorInfo.IME_ACTION_SEARCH | EditorInfo.IME_FLAG_NO_EXTRACT_UI);
        findBar.setOnEditorActionListener(this);
        LinearLayout.LayoutParams fl = new LinearLayout.LayoutParams(0, dp(30), 1);
        fl.setMargins(dp(6), dp(3), dp(6), dp(3));
        findRow.addView(findBar, fl);
        fup = btn(findRow, "▲");
        fdn = btn(findRow, "▼");
        fx = btn(findRow, "✕");
        findRow.setVisibility(View.GONE);
        body.addView(findRow);
        prog = new ProgressBar(a, null, android.R.attr.progressBarStyleHorizontal);
        prog.setMax(100);
        prog.setVisibility(View.GONE);
        prog.setProgressTintList(android.content.res.ColorStateList.valueOf(0xFF8AB4F8));
        body.addView(prog, new LinearLayout.LayoutParams(-1, dp(2)));

        if (wv == null) {
            String[] us0 = sp.getString("tabs", "").split("\n");
            for (String x : us0) if (x.startsWith("http") && tabs.size() < 8) makeWeb(x);
            if (tabs.isEmpty()) makeWeb(home);
            wv = tabs.get(Math.min(sp.getInt("tabact", 0), tabs.size() - 1));
        }
        else ((ViewGroup) wv.getParent()).removeView(wv);
        area = new FrameLayout(a);
        area.addView(wv, new FrameLayout.LayoutParams(-1, -1));
        sv = new ScrollView(a);
        sv.setBackgroundColor(Color.rgb(32, 33, 36));
        panel = new LinearLayout(a);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(dp(10), dp(6), dp(10), dp(6));
        sv.addView(panel);
        sv.setVisibility(pOpen ? View.VISIBLE : View.GONE);
        area.addView(sv, new FrameLayout.LayoutParams(-1, -1));
        mbar = new LinearLayout(a);
        mbar.setBackground(rr(0x99000000, 10));
        mdrag = btn(mbar, "✥");
        mdrag.setOnTouchListener(this);
        mexit = btn(mbar, "◱");
        FrameLayout.LayoutParams ml = new FrameLayout.LayoutParams(-2, -2, Gravity.TOP | Gravity.END);
        ml.setMargins(0, dp(4), dp(4), 0);
        mbar.setVisibility(View.GONE);
        area.addView(mbar, ml);
        mgrip = new TextView(a);
        mgrip.setText("◢");
        mgrip.setTextColor(0xCCFFFFFF);
        mgrip.setGravity(Gravity.CENTER);
        mgrip.setBackground(rr(0x99000000, 10));
        mgrip.setOnTouchListener(this);
        FrameLayout.LayoutParams gl = new FrameLayout.LayoutParams(dp(36), dp(28), Gravity.BOTTOM | Gravity.END);
        gl.setMargins(0, 0, dp(4), dp(4));
        mgrip.setVisibility(View.GONE);
        area.addView(mgrip, gl);
        fillPanel();
        body.addView(area, new LinearLayout.LayoutParams(-1, 0, 1));

        LinearLayout foot = footL = row(0xFF16171B);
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
        root.setX(px < 0 ? (sw - w) / 2 : px);
        root.setY(py < 0 ? (sh - h) / 2 : py);
        root.setAlpha(alpha / 100f);
        if (wv.getUrl() != null) bar.setText(wv.getUrl());
        refreshTabs();
    }

    void rebuild() {
        px = root.getX();
        py = root.getY();
        isMin = false;
        isMax = false;
        isMini = false;
        ((ViewGroup) root.getParent()).removeView(root);
        build();
    }

    TextView pb(String s, String tag) {
        TextView t = new TextView(a);
        t.setText(s);
        t.setTextColor(Color.WHITE);
        t.setTextSize(13 * us);
        t.setGravity(Gravity.CENTER);
        t.setPadding(dp(10), dp(8), dp(10), dp(8));
        t.setBackground(rr(0xFF2F3036, 10));
        t.setTag(tag);
        t.setOnClickListener(this);
        return t;
    }

    void row1(String s, String tag) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.topMargin = dp(6);
        panel.addView(pb(s, tag), lp);
    }

    void row2(String label, String val, String m, String p) {
        LinearLayout r = new LinearLayout(a);
        r.setGravity(Gravity.CENTER_VERTICAL);
        TextView l = new TextView(a);
        l.setText(label);
        l.setTextColor(Color.WHITE);
        l.setTextSize(13 * us);
        r.addView(l, new LinearLayout.LayoutParams(0, -2, 1));
        r.addView(pb("−", m));
        TextView v = new TextView(a);
        v.setText(val);
        v.setTextColor(Color.WHITE);
        v.setTextSize(13 * us);
        v.setGravity(Gravity.CENTER);
        r.addView(v, new LinearLayout.LayoutParams(dp(56), -2));
        r.addView(pb("+", p));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.topMargin = dp(6);
        panel.addView(r, lp);
    }

    void fillPanel() {
        if (mode.equals("h")) { panel.removeAllViews(); fillList("hist", "H", false); }
        else if (mode.equals("b")) { panel.removeAllViews(); fillList("bm", "B", true); }
        else if (mode.equals("l")) fillLink();
        else fillSettings();
    }

    void fillSettings() {
        panel.removeAllViews();
        row1("★ Bookmark halaman ini", "AB");
        row1("Bookmark", "Mb");
        row1("Riwayat", "Mh");
        alphaBar();
        row2("Skala UI", uis + "%", "u-", "u+");
        row2("Skala halaman", pg + "%", "p-", "p+");
        row1("Mode desktop: " + (desk ? "ON" : "OFF"), "desk");
        row1("JavaScript: " + (js ? "ON" : "OFF"), "js");
        row2("Kecepatan video", (Math.round(spd * 100) / 100f) + "x", "s-", "s+");
        row1("Skip iklan otomatis: " + (skip ? "ON" : "OFF"), "skip");
        row1("Blokir iklan: " + (adb ? "ON" : "OFF"), "adb");
        row1("Cari di halaman", "find");
        row1("Jadikan halaman ini beranda", "home");
        row1("Hapus cache", "cache");
        row1("Hapus cookie", "cookie");
        row1("Hapus riwayat", "hist");
    }

    void tag(String t) {
        if (tabTag(t) || histTag(t) || linkTag(t)) return;
        boolean rb = false, rl = false;
        if (t.equals("u-")) { uis = Math.max(50, uis - 10); rb = true; }
        else if (t.equals("u+")) { uis = Math.min(150, uis + 10); rb = true; }
        else if (t.equals("p-")) { pg = Math.max(30, pg - 10); rl = true; }
        else if (t.equals("p+")) { pg = Math.min(200, pg + 10); rl = true; }
        else if (t.equals("desk")) { desk = !desk; rl = true; }
        else if (t.equals("js")) { js = !js; rl = true; }
        else if (t.equals("s-")) { spd = Math.max(0.5f, Math.round((spd - 0.25f) * 4) / 4f); vars(); }
        else if (t.equals("s+")) { spd = Math.min(2f, Math.round((spd + 0.25f) * 4) / 4f); vars(); }
        else if (t.equals("skip")) { skip = !skip; vars(); }
        else if (t.equals("adb")) { adb = !adb; rl = true; }
        else if (t.equals("find")) {
            findRow.setVisibility(View.VISIBLE);
            pOpen = false;
            sv.setVisibility(View.GONE);
            findBar.requestFocus();
        }
        else if (t.equals("home") && wv.getUrl() != null) home = wv.getUrl();
        else if (t.equals("cache")) wv.clearCache(true);
        else if (t.equals("cookie")) CookieManager.getInstance().removeAllCookies(null);
        else if (t.equals("hist")) { wv.clearHistory(); sp.edit().remove("hist").apply(); }
        sp.edit().putInt("ui", uis).putInt("pg", pg).putBoolean("desk", desk)
            .putBoolean("js", js).putFloat("spd", spd).putBoolean("adb", adb).putBoolean("skip", skip).putString("home", home).apply();
        if (rb) { rebuild(); return; }
        if (rl) { applySettings(); wv.reload(); }
        fillPanel();
    }

    void frame(int fw, int fh) {
        if (fr == null) {
            fr = new View(a);
            GradientDrawable g = new GradientDrawable();
            g.setColor(0x228AB4F8);
            g.setStroke(dp(2), 0xFF8AB4F8);
            g.setCornerRadius(dp(14));
            fr.setBackground(g);
            fr.setVisibility(View.GONE);
            a.addContentView(fr, new FrameLayout.LayoutParams(fw, fh, Gravity.TOP | Gravity.LEFT));
        }
        if (fr.getVisibility() != View.VISIBLE) {
            fr.bringToFront();
            fr.setVisibility(View.VISIBLE);
        }
        fr.setX(root.getX());
        fr.setY(root.getY());
        FrameLayout.LayoutParams p = (FrameLayout.LayoutParams) fr.getLayoutParams();
        p.width = fw;
        p.height = fh;
        fr.setLayoutParams(p);
    }

    TextView chip(String s, String tag, int color) {
        TextView c = new TextView(a);
        c.setText(s);
        c.setTextSize(12 * us);
        c.setTextColor(color);
        c.setGravity(Gravity.CENTER);
        c.setTag(tag);
        c.setOnClickListener(this);
        return c;
    }

    void refreshTabs() {
        if (tabRow == null) return;
        saveTabs();
        tabRow.removeAllViews();
        for (int i = 0; i < tabs.size(); i++) {
            WebView t = tabs.get(i);
            String s = t.getTitle();
            if (s == null || s.length() == 0) s = "Tab " + (i + 1);
            if (s.length() > 14) s = s.substring(0, 14) + "…";
            if (priv.contains(t)) s = "🕶 " + s;
            LinearLayout w1 = new LinearLayout(a);
            w1.setBackground(rr(t == wv ? 0xFF3C4A66 : 0xFF2A2B31, 8));
            TextView c = chip(s, "t" + i, t == wv ? Color.WHITE : 0xFF9AA0A6);
            c.setPadding(dp(10), 0, dp(4), 0);
            w1.addView(c, new LinearLayout.LayoutParams(-2, dp(28)));
            w1.addView(chip("✕", "x" + i, 0xFF9AA0A6), new LinearLayout.LayoutParams(dp(26), dp(28)));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, -2);
            lp.setMargins(dp(3), dp(3), 0, dp(3));
            tabRow.addView(w1, lp);
        }
        TextView p = chip("+", "+", Color.WHITE);
        p.setTextSize(18 * us);
        tabRow.addView(p, new LinearLayout.LayoutParams(dp(36), dp(28)));
        tabRow.addView(chip("🕶", "+p", Color.WHITE), new LinearLayout.LayoutParams(dp(36), dp(28)));
    }

    void show(WebView n) {
        if (n != wv) {
            area.removeView(wv);
            wv = n;
            area.addView(n, 0, new FrameLayout.LayoutParams(-1, -1));
        }
        bar.setText(n.getUrl() == null ? "" : n.getUrl());
        title.setText(n.getTitle() == null ? "Tab baru" : n.getTitle());
        prog.setVisibility(View.GONE);
        refreshTabs();
    }

    java.util.ArrayList<String[]> load(String k) {
        java.util.ArrayList<String[]> r = new java.util.ArrayList<String[]>();
        String x = sp.getString(k, "");
        if (x.length() == 0) return r;
        for (String ln : x.split("\n")) {
            String[] p = ln.split("\u0001", 2);
            if (p.length == 2) r.add(p);
        }
        return r;
    }

    void save(String k, java.util.ArrayList<String[]> l) {
        StringBuilder b = new StringBuilder();
        for (String[] e : l) b.append(e[0]).append('\u0001').append(e[1]).append('\n');
        sp.edit().putString(k, b.toString()).apply();
    }

    String clean(String x) {
        return x == null ? "" : x.replace('\n', ' ').replace('\u0001', ' ');
    }

    void addHist(String t, String u) {
        if (u == null || !u.startsWith("http")) return;
        java.util.ArrayList<String[]> l = load("hist");
        if (!l.isEmpty() && l.get(0)[1].equals(u)) l.get(0)[0] = clean(t);
        else l.add(0, new String[] { clean(t), u });
        while (l.size() > 100) l.remove(l.size() - 1);
        save("hist", l);
    }

    void fillList(String k, String pre, boolean del) {
        java.util.ArrayList<String[]> l = load(k);
        row1("◀ Pengaturan", "Ms");
        if (k.equals("hist")) row1("Hapus semua riwayat", "CH");
        if (l.isEmpty()) {
            TextView e = new TextView(a);
            e.setText("Kosong");
            e.setTextColor(0xFF9AA0A6);
            e.setTextSize(13 * us);
            e.setPadding(dp(4), dp(10), 0, 0);
            panel.addView(e);
        }
        for (int i = 0; i < l.size(); i++) {
            String[] e = l.get(i);
            String nm = e[0].length() > 0 ? e[0] : e[1];
            if (nm.length() > 40) nm = nm.substring(0, 40) + "…";
            LinearLayout r = new LinearLayout(a);
            r.setGravity(Gravity.CENTER_VERTICAL);
            TextView t = pb(nm, pre + i);
            t.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
            r.addView(t, new LinearLayout.LayoutParams(0, -2, 1));
            if (del) {
                LinearLayout.LayoutParams xl = new LinearLayout.LayoutParams(-2, -2);
                xl.leftMargin = dp(4);
                r.addView(pb("✕", "D" + i), xl);
            }
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
            lp.topMargin = dp(6);
            panel.addView(r, lp);
        }
    }

    boolean histTag(String t) {
        try {
            if (t.equals("Mh")) { mode = "h"; fillPanel(); return true; }
            if (t.equals("Mb")) { mode = "b"; fillPanel(); return true; }
            if (t.equals("Ms")) { mode = "s"; fillPanel(); return true; }
            if (t.equals("CH")) { sp.edit().remove("hist").apply(); fillPanel(); return true; }
            if (t.equals("AB")) {
                String u = wv.getUrl();
                if (u != null) {
                    java.util.ArrayList<String[]> l = load("bm");
                    for (int i = l.size() - 1; i >= 0; i--) if (l.get(i)[1].equals(u)) l.remove(i);
                    l.add(0, new String[] { clean(wv.getTitle()), u });
                    save("bm", l);
                }
                mode = "b";
                fillPanel();
                return true;
            }
            if (t.startsWith("H") || t.startsWith("B")) {
                java.util.ArrayList<String[]> l = load(t.startsWith("H") ? "hist" : "bm");
                wv.loadUrl(l.get(Integer.parseInt(t.substring(1)))[1]);
                pOpen = false;
                sv.setVisibility(View.GONE);
                return true;
            }
            if (t.startsWith("D")) {
                java.util.ArrayList<String[]> l = load("bm");
                l.remove(Integer.parseInt(t.substring(1)));
                save("bm", l);
                fillPanel();
                return true;
            }
        } catch (Exception e) { log("hist error " + e); return true; }
        return false;
    }

    void toast(String x) {
        android.widget.Toast.makeText(a, x, android.widget.Toast.LENGTH_SHORT).show();
    }

    void dl(String url, String ua, String cd, String mime) {
        try {
            if (url == null || !url.startsWith("http")) { toast("Jenis unduhan ini belum didukung"); return; }
            String name = android.webkit.URLUtil.guessFileName(url, cd, mime);
            android.app.DownloadManager.Request r = new android.app.DownloadManager.Request(android.net.Uri.parse(url));
            String ck = CookieManager.getInstance().getCookie(url);
            if (ck != null) r.addRequestHeader("Cookie", ck);
            if (ua != null) r.addRequestHeader("User-Agent", ua);
            if (mime != null && mime.length() > 0) r.setMimeType(mime);
            r.setTitle(name);
            r.setNotificationVisibility(android.app.DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);
            r.setDestinationInExternalPublicDir(android.os.Environment.DIRECTORY_DOWNLOADS, name);
            ((android.app.DownloadManager) a.getSystemService(Context.DOWNLOAD_SERVICE)).enqueue(r);
            toast("Mengunduh: " + name);
        } catch (Throwable t) {
            log("unduh error " + t);
            toast("Gagal unduh: " + t.getMessage());
        }
    }

    void openTab(String u, boolean pv) {
        if (tabs.size() >= 8) { toast("Maksimal 8 tab"); return; }
        nextPriv = pv;
        area.removeView(wv);
        makeWeb(u);
        area.addView(wv, 0, new FrameLayout.LayoutParams(-1, -1));
        show(wv);
    }

    void fillLink() {
        panel.removeAllViews();
        String u = lnk != null ? lnk : img;
        TextView e = new TextView(a);
        e.setText(u.length() > 60 ? u.substring(0, 60) + "…" : u);
        e.setTextColor(0xFF9AA0A6);
        e.setTextSize(12 * us);
        panel.addView(e);
        if (lnk != null) {
            row1("Buka di tab baru", "Lt");
            row1("Buka di tab privat", "Lp");
            row1("Salin link", "Lc");
            row1("Unduh link", "Ld");
        } else {
            row1("Buka gambar di tab baru", "It");
            row1("Salin URL gambar", "Ic");
            row1("Unduh gambar", "Id");
        }
        row1("Tutup", "Lx");
    }

    boolean linkTag(String t) {
        if (t.length() != 2 || (t.charAt(0) != 'L' && t.charAt(0) != 'I')) return false;
        String u = t.charAt(0) == 'L' ? lnk : img;
        char c = t.charAt(1);
        if (u != null) {
            if (c == 't') openTab(u, false);
            else if (c == 'p') openTab(u, true);
            else if (c == 'c') {
                ((android.content.ClipboardManager) a.getSystemService(Context.CLIPBOARD_SERVICE))
                    .setPrimaryClip(android.content.ClipData.newPlainText("url", u));
                toast("Tersalin");
            }
            else if (c == 'd') dl(u, null, null, null);
        }
        pOpen = false;
        mode = "s";
        sv.setVisibility(View.GONE);
        return true;
    }

    boolean tabTag(String t) {
        try {
            if (t.equals("+") || t.equals("+p")) {
                if (tabs.size() < 8) {
                    nextPriv = t.equals("+p");
                    area.removeView(wv);
                    makeWeb(nextPriv ? "https://www.google.com" : home);
                    area.addView(wv, 0, new FrameLayout.LayoutParams(-1, -1));
                    show(wv);
                }
                return true;
            }
            if (t.startsWith("t")) { show(tabs.get(Integer.parseInt(t.substring(1)))); return true; }
            if (t.startsWith("x")) {
                int i = Integer.parseInt(t.substring(1));
                if (tabs.size() == 1) { wv.loadUrl(home); return true; }
                WebView r = tabs.remove(i);
                if (r == wv) show(tabs.get(Math.min(i, tabs.size() - 1)));
                else refreshTabs();
                if (priv.remove(r)) { r.clearCache(true); r.clearHistory(); r.clearFormData(); }
                r.destroy();
                return true;
            }
        } catch (Exception e) { log("tab error " + e); return true; }
        return false;
    }

    String vp() {
        return "(function(){var m=document.querySelector('meta[name=viewport]');if(!m){m=document.createElement('meta');m.name='viewport';document.head.appendChild(m)}m.content='width=" + (128000 / pg) + "'})()";
    }

    int fitPct(WebView x) {
        int wpx = x.getWidth();
        if (wpx <= 0) return pg == 100 ? 0 : pg;
        return Math.max(10, (int) (100f * wpx / ((128000f / pg) * d)));
    }

    void refit() {
        if (wv == null || !dm.contains(wv)) return;
        final WebView x = wv;
        x.postDelayed(new Runnable() {
            public void run() {
                int p = fitPct(x);
                if (Math.abs(p - lastFit) >= 3) {
                    lastFit = p;
                    x.setInitialScale(p);
                    x.reload();
                }
            }
        }, 350);
    }

    void saveTabs() {
        StringBuilder b = new StringBuilder();
        int act = 0, n = 0;
        for (WebView t : tabs) {
            if (priv.contains(t)) continue;
            String u = t.getUrl();
            if (u == null) return;
            if (t == wv) act = n;
            b.append(u).append('\n');
            n++;
        }
        sp.edit().putString("tabs", b.toString()).putInt("tabact", act).apply();
    }

    void saveGeo() {
        sp.edit().putInt("w", w).putInt("h", h).putFloat("px", root.getX()).putFloat("py", root.getY()).apply();
    }

    void alphaBar() {
        final TextView l = new TextView(a);
        l.setText("Transparansi jendela: " + alpha + "%");
        l.setTextColor(Color.WHITE);
        l.setTextSize(13 * us);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.topMargin = dp(6);
        panel.addView(l, lp);
        android.widget.SeekBar sb = new android.widget.SeekBar(a);
        sb.setMax(70);
        sb.setProgress(alpha - 30);
        sb.setOnSeekBarChangeListener(new android.widget.SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(android.widget.SeekBar x, int p, boolean u) {
                alpha = p + 30;
                root.setAlpha(alpha / 100f);
                l.setText("Transparansi jendela: " + alpha + "%");
            }
            public void onStartTrackingTouch(android.widget.SeekBar x) {}
            public void onStopTrackingTouch(android.widget.SeekBar x) {
                sp.edit().putInt("alpha", alpha).apply();
            }
        });
        panel.addView(sb, new LinearLayout.LayoutParams(-1, -2));
    }

    void vars() {
        wv.evaluateJavascript("window.__rate=" + spd + ";window.__skip=" + skip, null);
    }

    boolean mv(View v) { return v == title || v == mdrag; }

    void toggleMini() {
        if (isMax || isMin) return;
        isMini = !isMini;
        int vis = isMini ? View.GONE : View.VISIBLE;
        headL.setVisibility(vis);
        toolsL.setVisibility(vis);
        footL.setVisibility(vis);
        tabScroll.setVisibility(vis);
        if (isMini) {
            findRow.setVisibility(View.GONE);
            sv.setVisibility(View.GONE);
            pOpen = false;
        }
        int ov = isMini ? View.VISIBLE : View.GONE;
        mbar.setVisibility(ov);
        mgrip.setVisibility(ov);
        String on = "(function(){var e=document.getElementById('movie_player')||document.querySelector('video');if(!e)return;e.classList.add('__mp');var s=document.getElementById('__mini');if(!s){s=document.createElement('style');s.id='__mini';document.head.appendChild(s)}s.textContent='.__mp{position:fixed!important;top:0!important;left:0!important;width:100vw!important;height:100vh!important;z-index:2147483647!important;background:#000!important}.__mp video{width:100vw!important;height:100vh!important;left:0!important;top:0!important;object-fit:contain!important}html,body{overflow:hidden!important}';window.dispatchEvent(new Event('resize'))})()";
        String off = "(function(){var e=document.querySelector('.__mp');if(e)e.classList.remove('__mp');var s=document.getElementById('__mini');if(s)s.remove();window.dispatchEvent(new Event('resize'))})()";
        wv.evaluateJavascript(isMini ? on : off, null);
    }

    void size(int nw, int nh) {
        FrameLayout.LayoutParams p = (FrameLayout.LayoutParams) root.getLayoutParams();
        p.width = nw;
        p.height = nh;
        root.setLayoutParams(p);
        refit();
    }

    public void onClick(View v) {
        Object t = v.getTag();
        if (t != null) { tag((String) t); return; }
        if (v == back && wv.canGoBack()) wv.goBack();
        else if (v == fwd && wv.canGoForward()) wv.goForward();
        else if (v == reload) wv.reload();
        else if (v == gear) {
            pOpen = !pOpen;
            if (pOpen) { mode = "s"; fillPanel(); }
            sv.setVisibility(pOpen ? View.VISIBLE : View.GONE);
        }
        else if (v == mini || v == mexit) toggleMini();
        else if (v == fup) wv.findNext(false);
        else if (v == fdn) wv.findNext(true);
        else if (v == fx) {
            findRow.setVisibility(View.GONE);
            wv.clearMatches();
        }
        else if (v == close) root.setVisibility(View.GONE);
        else if (v == min) {
            isMin = !isMin;
            body.setVisibility(isMin ? View.GONE : View.VISIBLE);
            size(isMin ? dp(220) : (isMax ? -1 : w), isMin ? -2 : (isMax ? -1 : h));
        } else if (v == max && !isMin) {
            isMax = !isMax;
            if (isMax) { oldX = root.getX(); oldY = root.getY(); }
            size(isMax ? -1 : w, isMax ? -1 : h);
            root.setX(isMax ? 0 : oldX);
            root.setY(isMax ? 0 : oldY);
        }
    }

    public boolean onTouch(View v, MotionEvent e) {
        if (isMax) return true;
        int act = e.getActionMasked();
        if (act == MotionEvent.ACTION_UP) saveGeo();
        if (act == MotionEvent.ACTION_DOWN) {
            dx = e.getRawX() - (mv(v) ? root.getX() : w);
            dy = e.getRawY() - (mv(v) ? root.getY() : h);
        } else if (act == MotionEvent.ACTION_MOVE) {
            if (mv(v)) {
                root.setX(Math.max(0, Math.min(sw - dp(80), e.getRawX() - dx)));
                root.setY(Math.max(0, Math.min(sh - dp(32), e.getRawY() - dy)));
            } else {
                w = Math.max(dp(240), Math.min(sw, (int) (e.getRawX() - dx)));
                h = Math.max(dp(160), Math.min(sh, (int) (e.getRawY() - dy)));
                frame(w, h);
            }
        } else if (act == MotionEvent.ACTION_UP && (v == grip || v == mgrip)) {
            if (fr != null) fr.setVisibility(View.GONE);
            size(w, h);
        }
        return true;
    }

    public boolean onEditorAction(TextView t, int id, KeyEvent k) {
        if (t == findBar) {
            wv.findAllAsync(findBar.getText().toString());
            ((InputMethodManager) a.getSystemService(Context.INPUT_METHOD_SERVICE)).hideSoftInputFromWindow(findBar.getWindowToken(), 0);
            return true;
        }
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
