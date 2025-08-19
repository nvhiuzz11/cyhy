package com.amap.api.mapcore.util;

import java.io.File;

/* compiled from: FileNumUpdateStrategy.java */
/* loaded from: classes.dex */
public final class ib extends Cif {
    private int a;
    private String b;

    public ib(String str, Cif cif) {
        super(cif);
        this.a = 30;
        this.b = str;
    }

    @Override // com.amap.api.mapcore.util.Cif
    protected final boolean c() {
        return a(this.b) >= this.a;
    }

    private static int a(String str) {
        try {
            File file = new File(str);
            if (file.exists()) {
                return file.list().length;
            }
            return 0;
        } catch (Throwable th) {
            gd.c(th, "fus", "gfn");
            return 0;
        }
    }
}
