package com.tencent.open.b;

import android.content.Context;
import android.os.Build;
import android.os.Environment;
import android.text.TextUtils;
import android.util.DisplayMetrics;
import android.view.WindowManager;
import java.util.Locale;
import kotlin.text.Typography;

/* compiled from: ProGuard */
/* loaded from: classes2.dex */
public class d {
    private static String a;
    private static String b;

    public static String a() {
        return "";
    }

    public static String b(Context context) {
        return "";
    }

    public static String c(Context context) {
        return "";
    }

    public static String d(Context context) {
        return "";
    }

    public static String a(Context context) {
        if (!TextUtils.isEmpty(a)) {
            return a;
        }
        if (context == null) {
            return "";
        }
        a = "";
        WindowManager windowManager = (WindowManager) context.getSystemService("window");
        if (windowManager != null) {
            a = windowManager.getDefaultDisplay().getWidth() + "x" + windowManager.getDefaultDisplay().getHeight();
        }
        return a;
    }

    public static String b() {
        return Locale.getDefault().getLanguage();
    }

    public static String e(Context context) {
        try {
            if (b == null) {
                WindowManager windowManager = (WindowManager) context.getSystemService("window");
                DisplayMetrics displayMetrics = new DisplayMetrics();
                windowManager.getDefaultDisplay().getMetrics(displayMetrics);
                StringBuilder sb = new StringBuilder();
                sb.append("imei=").append(b(context)).append(Typography.amp);
                sb.append("model=").append(com.tencent.open.utils.f.a().b(com.tencent.open.utils.g.a())).append(Typography.amp);
                sb.append("os=").append(Build.VERSION.RELEASE).append(Typography.amp);
                sb.append("apilevel=").append(Build.VERSION.SDK_INT).append(Typography.amp);
                String strB = a.b(context);
                if (strB == null) {
                    strB = "";
                }
                sb.append("network=").append(strB).append(Typography.amp);
                sb.append("sdcard=").append(Environment.getExternalStorageState().equals("mounted") ? 1 : 0).append(Typography.amp);
                sb.append("display=").append(displayMetrics.widthPixels).append('*').append(displayMetrics.heightPixels).append(Typography.amp);
                sb.append("manu=").append(Build.MANUFACTURER).append(com.alipay.sdk.m.s.a.n);
                sb.append("wifi=").append(a.e(context));
                b = sb.toString();
            }
            return b;
        } catch (Exception unused) {
            return null;
        }
    }
}
