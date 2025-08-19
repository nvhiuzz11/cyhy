package com.amap.api.mapcore.util;

import android.content.Context;

/* compiled from: AdiuManager.java */
/* loaded from: classes.dex */
public class fk {
    private static fk a;
    private final Context b;
    private final String c = fr.a(fi.c("RYW1hcF9kZXZpY2VfYWRpdQ"));

    private fk(Context context) {
        this.b = context.getApplicationContext();
    }

    public static fk a(Context context) {
        if (a == null) {
            synchronized (fk.class) {
                if (a == null) {
                    a = new fk(context);
                }
            }
        }
        return a;
    }

    public final synchronized void a() {
        try {
            if (ez.c() == null) {
                ez.a(fo.a());
            }
        } catch (Throwable unused) {
        }
    }

    public final void a(String str) {
        fl.a(this.b).a(this.c);
        fl.a(this.b).b(str);
    }
}
