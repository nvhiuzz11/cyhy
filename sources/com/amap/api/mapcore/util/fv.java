package com.amap.api.mapcore.util;

import android.text.TextUtils;
import java.util.Vector;

/* compiled from: LogMemCacher.java */
/* loaded from: classes.dex */
public final class fv {
    private static int b = 100;
    private static int d = 10000;
    private Vector<fs> a;
    private int c;
    private int e;

    public fv() {
        this.e = 0;
        this.c = 10;
        this.a = new Vector<>();
    }

    public fv(byte b2) {
        this.c = b;
        this.e = 0;
        this.a = new Vector<>();
    }

    public final synchronized boolean a(String str) {
        if (str == null) {
            return false;
        }
        if (this.a.size() >= this.c) {
            return true;
        }
        return this.e + str.getBytes().length > d;
    }

    public final Vector<fs> a() {
        return this.a;
    }

    public final synchronized void b() {
        this.a.clear();
        this.e = 0;
    }

    public final synchronized void a(fs fsVar) {
        if (fsVar != null) {
            if (!TextUtils.isEmpty(fsVar.b())) {
                this.a.add(fsVar);
                this.e += fsVar.b().getBytes().length;
            }
        }
    }
}
