package com.amap.api.mapcore.util;

import android.content.Context;
import android.content.SharedPreferences;
import android.text.TextUtils;
import java.util.HashMap;

/* compiled from: SPConfig.java */
/* loaded from: classes.dex */
public final class gp {
    private static HashMap<String, String> a = new HashMap<>();

    public static void a(Context context, fh fhVar, String str, String str2) {
        if (fhVar == null || TextUtils.isEmpty(fhVar.a())) {
            return;
        }
        String str3 = str + fhVar.a();
        a.put(fhVar.a() + str, str2);
        if (context == null || TextUtils.isEmpty(str3) || TextUtils.isEmpty("d7afbc6a38848a6801f6e449f3ec8e53") || TextUtils.isEmpty(str2)) {
            return;
        }
        String strG = fi.g(et.a(fi.a(str2)));
        SharedPreferences.Editor editorEdit = context.getSharedPreferences("d7afbc6a38848a6801f6e449f3ec8e53", 0).edit();
        editorEdit.putString(str3, strG);
        editorEdit.commit();
    }

    public static String a(Context context, fh fhVar, String str) {
        if (fhVar == null || TextUtils.isEmpty(fhVar.a())) {
            return null;
        }
        String str2 = a.get(fhVar.a() + str);
        if (!TextUtils.isEmpty(str2)) {
            return str2;
        }
        String str3 = str + fhVar.a();
        return (context == null || TextUtils.isEmpty(str3)) ? "" : fi.a(et.b(fi.e(context.getSharedPreferences("d7afbc6a38848a6801f6e449f3ec8e53", 0).getString(str3, ""))));
    }
}
