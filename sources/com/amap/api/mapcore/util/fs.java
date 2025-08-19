package com.amap.api.mapcore.util;

import android.text.TextUtils;
import java.util.Iterator;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONObject;

/* compiled from: AMapLogEntity.java */
/* loaded from: classes.dex */
public final class fs {
    public static int a = 1;
    public static int b = 2;
    private String c;
    private int d;
    private long e = System.currentTimeMillis();
    private String f;

    private fs(int i, String str, String str2) {
        this.c = str2;
        this.d = i;
        this.f = str;
    }

    public static fs a(String str, String str2) {
        return new fs(a, str, str2);
    }

    public static fs b(String str, String str2) {
        return new fs(b, str, str2);
    }

    public final int a() {
        return this.d;
    }

    public final String b() {
        new JSONObject();
        return this.c;
    }

    private String d() {
        return this.f;
    }

    public final String c() {
        return a(this.d);
    }

    public static String a(int i) {
        return i == b ? "error" : "info";
    }

    public static boolean a(fs fsVar) {
        return (fsVar == null || TextUtils.isEmpty(fsVar.b())) ? false : true;
    }

    private static String b(fs fsVar) {
        JSONObject jSONObject = new JSONObject();
        try {
            jSONObject.put("info", fsVar.b());
            jSONObject.put("session", fsVar.d());
            jSONObject.put(com.alipay.sdk.m.t.a.k, fsVar.e);
            return jSONObject.toString();
        } catch (Throwable unused) {
            return "";
        }
    }

    public static String a(List<fs> list) {
        if (list != null) {
            try {
                if (list.size() != 0) {
                    JSONArray jSONArray = new JSONArray();
                    Iterator<fs> it = list.iterator();
                    while (it.hasNext()) {
                        String strB = b(it.next());
                        if (!TextUtils.isEmpty(strB)) {
                            jSONArray.put(strB);
                        }
                    }
                    return jSONArray.toString();
                }
            } catch (Throwable unused) {
            }
        }
        return "";
    }
}
