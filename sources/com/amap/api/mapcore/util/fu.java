package com.amap.api.mapcore.util;

/* compiled from: AMapRecallLogUpdateStrategy.java */
/* loaded from: classes.dex */
public final class fu extends Cif {
    private static int g = 10000000;
    protected int a;
    protected long b;
    private boolean d;
    private boolean e;
    private int f;
    private long h;

    @Override // com.amap.api.mapcore.util.Cif
    public final int a() {
        return 320000;
    }

    public fu(boolean z, Cif cif, long j, int i) {
        super(cif);
        this.e = false;
        this.d = z;
        this.a = 600000;
        this.h = j;
        this.f = i;
    }

    public final void a(boolean z) {
        this.e = z;
    }

    public final void a(int i) {
        if (i <= 0) {
            return;
        }
        this.h += i;
    }

    public final long b() {
        return this.h;
    }

    @Override // com.amap.api.mapcore.util.Cif
    protected final boolean c() {
        if (this.e && this.h <= this.f) {
            return true;
        }
        if (!this.d || this.h >= this.f) {
            return false;
        }
        long jCurrentTimeMillis = System.currentTimeMillis();
        if (jCurrentTimeMillis - this.b < this.a) {
            return false;
        }
        this.b = jCurrentTimeMillis;
        return true;
    }
}
