import android.app.Activity;
import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;
import java.io.FileWriter;
import java.lang.reflect.Field;
import java.util.Map;

public class Brw implements Runnable {
    static WebView wv;
    static String pkg = "";
    final String url;

    Brw(String u) { url = u; }

    public static void start(Context c, String u) {
        pkg = c.getPackageName();
        new Handler(Looper.getMainLooper()).post(new Brw(u));
    }

    static Activity activity() throws Exception {
        Class<?> at = Class.forName("android.app.ActivityThread");
        Object th = at.getMethod("currentActivityThread").invoke(null);
        Field f = at.getDeclaredField("mActivities");
        f.setAccessible(true);
        for (Object r : ((Map<?, ?>) f.get(th)).values()) {
            Field af = r.getClass().getDeclaredField("activity");
            af.setAccessible(true);
            Activity a = (Activity) af.get(r);
            if (a != null && !a.isFinishing()) return a;
        }
        return null;
    }

    public void run() {
        try {
            if (wv != null) {
                boolean show = wv.getVisibility() != View.VISIBLE;
                wv.setVisibility(show ? View.VISIBLE : View.GONE);
                log(show ? "tampil" : "sembunyi");
                return;
            }
            Activity a = activity();
            if (a == null) { log("activity tidak ada"); return; }
            wv = new WebView(a);
            wv.getSettings().setJavaScriptEnabled(true);
            wv.getSettings().setDomStorageEnabled(true);
            wv.setWebViewClient(new WebViewClient());
            int w = a.getResources().getDisplayMetrics().widthPixels;
            int h = a.getResources().getDisplayMetrics().heightPixels;
            a.addContentView(wv, new FrameLayout.LayoutParams(w * 7 / 10, h * 7 / 10, Gravity.CENTER));
            wv.loadUrl(url);
            log("webview ditempel ke " + a.getClass().getName());
        } catch (Throwable t) {
            log("error " + t);
        }
    }

    static void log(String s) {
        Log.i("brw", "java: " + s);
        try {
            FileWriter w = new FileWriter("/data/data/" + pkg + "/brw.log", true);
            w.write("java: " + s + "\n");
            w.close();
        } catch (Throwable t) {}
    }
}
