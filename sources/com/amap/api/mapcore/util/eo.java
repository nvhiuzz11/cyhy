package com.amap.api.mapcore.util;

import android.content.Context;
import com.lzy.okgo.model.HttpHeaders;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/* compiled from: AbstractBasicLbsRestHandler.java */
/* loaded from: classes.dex */
public abstract class eo<T, V> extends en<T, V> {
    @Override // com.amap.api.mapcore.util.en
    protected abstract V a(String str) throws em;

    @Override // com.amap.api.mapcore.util.en
    protected abstract String c();

    @Override // com.amap.api.mapcore.util.cp, com.amap.api.mapcore.util.hi
    public Map<String, String> getParams() {
        return null;
    }

    public eo(Context context, T t) {
        super(context, t);
    }

    @Override // com.amap.api.mapcore.util.hi
    public byte[] getEntityBytes() {
        try {
            return c().getBytes("utf-8");
        } catch (Throwable th) {
            th.printStackTrace();
            return null;
        }
    }

    @Override // com.amap.api.mapcore.util.en, com.amap.api.mapcore.util.hi
    public Map<String, String> getRequestHead() {
        HashMap map = new HashMap(16);
        map.put(HttpHeaders.HEAD_KEY_CONTENT_TYPE, " application/json");
        map.put(HttpHeaders.HEAD_KEY_ACCEPT_ENCODING, "gzip");
        map.put(HttpHeaders.HEAD_KEY_USER_AGENT, "AMAP SDK Android Trace 8.1.0");
        map.put("x-INFO", ey.b(this.g));
        map.put("platinfo", String.format(Locale.US, "platform=Android&sdkversion=%s&product=%s", "8.1.0", "trace"));
        map.put("logversion", "2.1");
        return map;
    }
}
