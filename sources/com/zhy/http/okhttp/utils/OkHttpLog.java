package com.zhy.http.okhttp.utils;

import android.util.Log;

/* loaded from: classes2.dex */
public class OkHttpLog {
    private static boolean debug = false;

    public static void e(String str) {
        if (debug) {
            Log.e("OkHttp", str);
        }
    }
}
