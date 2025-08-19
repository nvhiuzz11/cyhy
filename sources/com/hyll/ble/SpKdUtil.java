package com.hyll.ble;

import android.content.Context;
import android.content.SharedPreferences;

/* loaded from: classes2.dex */
public class SpKdUtil {
    private static final String FILE_NAME = "sp_sdk_device";
    private static volatile SpKdUtil instance;
    private SharedPreferences.Editor editor;
    private SharedPreferences sp;

    public SpKdUtil(Context context, String str) {
        SharedPreferences sharedPreferences = context.getSharedPreferences(str, 4);
        this.sp = sharedPreferences;
        this.editor = sharedPreferences.edit();
    }

    public static SpKdUtil getInstance(Context context) {
        if (instance == null) {
            synchronized (SpKdUtil.class) {
                if (context != null) {
                    if (context.getApplicationContext() != null) {
                        instance = new SpKdUtil(context.getApplicationContext(), FILE_NAME);
                    }
                }
                instance = new SpKdUtil(context, FILE_NAME);
            }
        }
        return instance;
    }

    public String getCurrentMac() {
        return this.sp.getString("sdk_current_mac", "");
    }

    public void setCurrentMac(String str) {
        this.editor.putString("sdk_current_mac", str);
        this.editor.commit();
    }

    public String getAuthSecretKey() {
        return this.sp.getString("sdk_auth_secret_key", "");
    }

    public void setAuthSecretKey(String str) {
        this.editor.putString("sdk_auth_secret_key", str);
        this.editor.commit();
    }
}
