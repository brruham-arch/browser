import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import java.io.FileWriter;

public class Brw implements Runnable {
    static WebView wv;
    static String pkg = "";
    final Context ctx;
    final String url;

    Brw(Context c, String u) { ctx = c; url = u; }

    public static void start(Context c, String u) {
        pkg = c.getPackageName();
        new Handler(Looper.getMainLooper()).post(new Brw(c, u));
    }

    public void run() {
        try {
            wv = new WebView(ctx);
            wv.getSettings().setJavaScriptEnabled(true);
            wv.setWebViewClient(new WebViewClient() {
                public void onPageFinished(WebView v, String u) {
                    log("selesai " + u + " title=" + v.getTitle());
                }
            });
            wv.loadUrl(url);
            log("webview dibuat, load " + url);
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
