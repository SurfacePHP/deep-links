package dev.surfacephp.plugins.deeplinks;

import android.app.*;
import android.content.*;
import android.content.pm.PackageManager;
import android.content.pm.verify.domain.DomainVerificationManager;
import android.content.pm.verify.domain.DomainVerificationUserState;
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
        private boolean accepts(Uri uri) {
            if (uri == null || uri.toString().length() > 8192) return false;
            if (getPackageName().equals(uri.getScheme())) return "open".equals(uri.getEncodedAuthority());
            if (!"https".equals(uri.getScheme()) || uri.getEncodedPath() == null
                    || !uri.getEncodedPath().startsWith("/open/")) return false;
            try {
                Bundle meta = getPackageManager().getActivityInfo(getComponentName(), PackageManager.GET_META_DATA).metaData;
                String host = meta == null ? null : meta.getString("dev.surfacephp.appLinks.host");
                if (host == null || !host.equals(uri.getEncodedAuthority())) return false;
                // An explicit intent can reach us even if association failed.
                // Respect both the verifier and the user's link handling switch.
                DomainVerificationManager manager = getSystemService(DomainVerificationManager.class);
                if (manager == null) return false;
                DomainVerificationUserState state = manager.getDomainVerificationUserState(getPackageName());
                return state != null && state.isLinkHandlingAllowed()
                        && Integer.valueOf(DomainVerificationUserState.DOMAIN_STATE_VERIFIED)
                            .equals(state.getHostToStateMap().get(host));
            } catch (PackageManager.NameNotFoundException | RuntimeException unavailable) {
                return false;
            }
        }

        @Override protected void onCreate(Bundle saved) {
            super.onCreate(saved);
            Uri uri = getIntent().getData();
            if (saved == null && Intent.ACTION_VIEW.equals(getIntent().getAction()) && accepts(uri)) {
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
