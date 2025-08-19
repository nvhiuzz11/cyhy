package com.amap.api.mapcore.util;

import java.lang.Thread;

/* compiled from: BasicLogHandler.java */
/* loaded from: classes.dex */
public class ga {
    protected static ga a;
    protected Thread.UncaughtExceptionHandler b;
    protected boolean c = true;

    protected void a() {
    }

    protected void a(fh fhVar, String str, String str2) {
    }

    protected void a(fh fhVar, boolean z) {
    }

    protected void a(Throwable th, int i, String str, String str2) {
    }

    public static void a(Throwable th, String str, String str2) {
        ga gaVar = a;
        if (gaVar != null) {
            gaVar.a(th, 1, str, str2);
        }
    }
}
