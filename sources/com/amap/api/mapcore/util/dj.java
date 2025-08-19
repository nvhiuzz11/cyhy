package com.amap.api.mapcore.util;

/* compiled from: ThreadUtil.java */
/* loaded from: classes.dex */
public class dj {
    private static volatile dj b;
    private ii a;

    public static dj a() {
        if (b == null) {
            synchronized (dj.class) {
                if (b == null) {
                    b = new dj();
                }
            }
        }
        return b;
    }

    public static void b() {
        if (b != null) {
            try {
                if (b.a != null) {
                    b.a.c();
                }
            } catch (Throwable th) {
                th.printStackTrace();
            }
            b.a = null;
            b = null;
        }
    }

    private dj() {
        this.a = null;
        this.a = dk.a("AMapThreadUtil");
    }

    public final void a(ij ijVar) {
        try {
            this.a.a(ijVar);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void b(ij ijVar) {
        if (ijVar != null) {
            try {
                ijVar.cancelTask();
            } catch (Throwable th) {
                th.printStackTrace();
            }
        }
    }
}
