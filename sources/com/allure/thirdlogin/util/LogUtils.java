package com.allure.thirdlogin.util;

import android.util.Log;

/* loaded from: classes.dex */
public class LogUtils {
    public static final String TAG = "loginSdk";

    public static void i(String str) {
        Log.i(TAG, str);
    }

    public static void e(String str) {
        Log.e(TAG, str);
    }

    public static void d(String str) {
        Log.d(TAG, str);
    }

    public static void v(String str) {
        Log.v(TAG, str);
    }

    public static void w(String str) {
        Log.w(TAG, str);
    }

    public static void i(String str, String str2) {
        Log.i(TAG, "[" + str + "]" + str2);
    }

    public static void e(String str, String str2) {
        Log.e(TAG, "[" + str + "]" + str2);
    }

    public static void d(String str, String str2) {
        Log.d(TAG, "[" + str + "]" + str2);
    }

    public static void v(String str, String str2) {
        Log.v(TAG, "[" + str + "]" + str2);
    }

    public static void w(String str, String str2) {
        Log.w(TAG, "[" + str + "]" + str2);
    }
}
