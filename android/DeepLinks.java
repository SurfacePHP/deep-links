package dev.surfacephp.plugins.deeplinks;

import android.app.*;
import android.content.*;
import android.net.Uri;
import android.os.*;
import dev.surfacephp.app.SurfacePlugin;
import java.util.function.Consumer;
import org.json.*;

public final class DeepLinks implements SurfacePlugin {
    static JSONObject result(Object value, String error) {
        try {
            return new JSONObject().put("ok", error == null)
                .put(error == null ? "value" : "error", error != null ? error : value == null ? JSONObject.NULL : value);
        } catch (JSONException impossible) { throw new AssertionError(impossible); }
    }

    private static final java.util.ArrayDeque<String> links = new java.util.ArrayDeque<>();

    public static final class Entry extends Activity {
        @Override protected void onCreate(Bundle saved) {
            super.onCreate(saved);
            Uri uri = getIntent().getData();
            if (saved == null && Intent.ACTION_VIEW.equals(getIntent().getAction()) && uri != null
                    && getPackageName().equals(uri.getScheme()) && "open".equals(uri.getEncodedAuthority())
                    && uri.toString().length() <= 8192) {
                if (links.size() == 16) links.removeFirst();
                links.addLast(uri.toString());
                Intent launch = getPackageManager().getLaunchIntentForPackage(getPackageName());
                if (launch != null) startActivity(launch);
            }
            finish();
        }
    }

    public void call(Activity host, String op, JSONObject args, Consumer<JSONObject> done) {
        done.accept("next".equals(op) ? result(links.pollFirst(), null) : result(null, "unknown_operation"));
    }
}
