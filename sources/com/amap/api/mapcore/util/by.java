package com.amap.api.mapcore.util;

/* compiled from: WaitingStateAbstractAbstract.java */
/* loaded from: classes.dex */
public final class by extends bo {
    public by(al alVar) {
        super(2, alVar);
    }

    @Override // com.amap.api.mapcore.util.bt
    public final void h() {
        this.b.k();
        this.b.d();
    }

    @Override // com.amap.api.mapcore.util.bp
    public final void c() {
        b(this.b.c);
        this.b.a(this.b.c);
        this.b.c().h();
    }

    @Override // com.amap.api.mapcore.util.bp
    public final void e() {
        b(this.b.d);
        this.b.a(this.b.d);
        this.b.c().h();
    }

    @Override // com.amap.api.mapcore.util.bp
    public final void a(int i) {
        b(this.b.b(i));
        this.b.a(this.b.b(i));
        this.b.c().h();
    }
}
