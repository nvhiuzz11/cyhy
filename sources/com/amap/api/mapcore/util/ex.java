package com.amap.api.mapcore.util;

import android.content.Context;
import android.util.Log;
import com.lzy.okgo.model.HttpHeaders;
import com.tencent.connect.common.Constants;
import java.util.HashMap;
import java.util.Map;
import org.json.JSONException;
import org.json.JSONObject;

/* compiled from: AuthManager.java */
@Deprecated
/* loaded from: classes.dex */
public final class ex {
    public static int a = -1;
    public static String b = "";
    private static fh c = null;
    private static String d = "http://apiinit.amap.com/v3/log/init";
    private static String e;

    private static boolean b(Context context, fh fhVar) {
        c = fhVar;
        try {
            String str = d;
            HashMap map = new HashMap();
            map.put(HttpHeaders.HEAD_KEY_CONTENT_TYPE, "application/x-www-form-urlencoded");
            map.put(HttpHeaders.HEAD_KEY_ACCEPT_ENCODING, "gzip");
            map.put(HttpHeaders.HEAD_KEY_CONNECTION, "Keep-Alive");
            map.put(HttpHeaders.HEAD_KEY_USER_AGENT, c.d());
            map.put("X-INFO", ey.b(context));
            map.put("logversion", "2.1");
            map.put("platinfo", String.format("platform=Android&sdkversion=%s&product=%s", c.b(), c.a()));
            hb hbVarA = hb.a();
            fj fjVar = new fj();
            fjVar.setProxy(fg.a(context));
            fjVar.a(map);
            fjVar.b(a(context));
            fjVar.a(str);
            return a(hbVarA.a(fjVar));
        } catch (Throwable th) {
            ga.a(th, "Auth", "getAuth");
            return true;
        }
    }

    @Deprecated
    public static synchronized boolean a(Context context, fh fhVar) {
        return b(context, fhVar);
    }

    private static boolean a(byte[] bArr) {
        if (bArr == null) {
            return true;
        }
        try {
            JSONObject jSONObject = new JSONObject(fi.a(bArr));
            if (jSONObject.has("status")) {
                int i = jSONObject.getInt("status");
                if (i == 1) {
                    a = 1;
                } else if (i == 0) {
                    a = 0;
                }
            }
            if (jSONObject.has("info")) {
                b = jSONObject.getString("info");
            }
            if (a == 0) {
                Log.i("AuthFailure", b);
            }
            return a == 1;
        } catch (JSONException e2) {
            ga.a(e2, "Auth", "lData");
            return false;
        } catch (Throwable th) {
            ga.a(th, "Auth", "lData");
            return false;
        }
    }

    private static Map<String, String> a(Context context) {
        HashMap map = new HashMap();
        try {
            map.put("resType", "json");
            map.put("encode", "UTF-8");
            String strA = ey.a();
            map.put(Constants.TS, strA);
            map.put("key", ev.f(context));
            map.put("scode", ey.a(context, strA, fi.d("resType=json&encode=UTF-8&key=" + ev.f(context))));
        } catch (Throwable th) {
            ga.a(th, "Auth", "gParams");
        }
        return map;
    }
}
