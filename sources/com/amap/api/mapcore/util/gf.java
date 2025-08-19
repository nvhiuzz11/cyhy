package com.amap.api.mapcore.util;

import android.content.Context;
import com.lzy.okgo.model.HttpHeaders;
import java.net.URLEncoder;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import org.json.JSONObject;

/* compiled from: PrivacyUploadRequest.java */
/* loaded from: classes.dex */
public final class gf extends fc {
    public JSONObject a = null;
    public Context b = null;

    @Override // com.amap.api.mapcore.util.hi
    public final Map<String, String> getParams() {
        return null;
    }

    @Override // com.amap.api.mapcore.util.hi
    public final String getSDKName() {
        return "core";
    }

    @Override // com.amap.api.mapcore.util.hi
    public final byte[] getEntityBytes() {
        try {
            StringBuffer stringBuffer = new StringBuffer();
            JSONObject jSONObject = this.a;
            if (jSONObject != null) {
                Iterator<String> itKeys = jSONObject.keys();
                while (itKeys.hasNext()) {
                    String next = itKeys.next();
                    stringBuffer.append(next + "=" + URLEncoder.encode(this.a.get(next).toString(), "utf-8") + com.alipay.sdk.m.s.a.n);
                }
            }
            stringBuffer.append("output=json");
            String strF = ev.f(this.b);
            stringBuffer.append("&key=".concat(String.valueOf(strF)));
            String strA = ey.a();
            stringBuffer.append("&ts=".concat(String.valueOf(strA)));
            stringBuffer.append("&scode=" + ey.a(this.b, strA, "key=".concat(String.valueOf(strF))));
            return stringBuffer.toString().getBytes("utf-8");
        } catch (Throwable th) {
            th.printStackTrace();
            return null;
        }
    }

    @Override // com.amap.api.mapcore.util.hi
    public final Map<String, String> getRequestHead() {
        HashMap map = new HashMap();
        map.put(HttpHeaders.HEAD_KEY_CONTENT_TYPE, "application/x-www-form-urlencoded");
        map.put(HttpHeaders.HEAD_KEY_ACCEPT_ENCODING, "gzip");
        map.put(HttpHeaders.HEAD_KEY_USER_AGENT, "AMAP SDK Android core 4.2.5");
        map.put("X-INFO", ey.b(this.b));
        map.put("platinfo", String.format("platform=Android&sdkversion=%s&product=%s", "4.2.5", "core"));
        map.put("logversion", "2.1");
        return map;
    }

    @Override // com.amap.api.mapcore.util.hi
    public final String getURL() {
        return fb.a().b() ? "https://restsdk.amap.com/sdk/compliance/params" : "http://restsdk.amap.com/sdk/compliance/params";
    }
}
