package com.amap.api.mapcore.util;

/* compiled from: GlShaderManager.java */
/* loaded from: classes.dex */
public final class ce {
    private a a;
    private b b;
    private b c;

    /* compiled from: GlShaderManager.java */
    public static class a extends cd {
    }

    /* compiled from: GlShaderManager.java */
    public static class b extends cd {
    }

    public final synchronized void a() {
        a aVar = this.a;
        if (aVar != null) {
            aVar.a();
            this.a = null;
        }
        b bVar = this.b;
        if (bVar != null) {
            bVar.a();
            this.b = null;
        }
        b bVar2 = this.c;
        if (bVar2 != null) {
            bVar2.a();
            this.c = null;
        }
    }
}
