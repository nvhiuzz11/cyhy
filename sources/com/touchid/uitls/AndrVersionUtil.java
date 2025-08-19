package com.touchid.uitls;

import android.os.Build;

/* loaded from: classes2.dex */
public class AndrVersionUtil {
    public static boolean isAboveAndrP() {
        return Build.VERSION.SDK_INT >= 28;
    }

    public static boolean isAboveAndrM() {
        return Build.VERSION.SDK_INT >= 23;
    }
}
