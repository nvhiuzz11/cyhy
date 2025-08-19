package com.amap.api.mapcore.util;

import android.content.Context;

/* compiled from: OfflineLocEntity.java */
/* loaded from: classes.dex */
public final class ho {
    private Context a;
    private fh b;
    private String c;

    public ho(Context context, fh fhVar, String str) {
        this.a = context.getApplicationContext();
        this.b = fhVar;
        this.c = str;
    }

    final byte[] a() {
        return fi.a(a(this.a, this.b, this.c));
    }

    private static String a(Context context, fh fhVar, String str) {
        StringBuilder sb = new StringBuilder();
        try {
            sb.append("\"sdkversion\":\"").append(fhVar.c()).append("\",\"product\":\"").append(fhVar.a()).append("\",\"nt\":\"").append(ez.d(context)).append("\",\"details\":").append(str);
        } catch (Throwable th) {
            th.printStackTrace();
        }
        return sb.toString();
    }
}
