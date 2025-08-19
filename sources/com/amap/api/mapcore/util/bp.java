package com.amap.api.mapcore.util;

/* compiled from: AbstractCityStateImp.java */
/* loaded from: classes.dex */
public abstract class bp implements bt {
    protected int a;
    protected al b;

    public bp(int i, al alVar) {
        this.a = i;
        this.b = alVar;
    }

    public final int b() {
        return this.a;
    }

    public final boolean a(bp bpVar) {
        return bpVar.b() == b();
    }

    public final void b(bp bpVar) {
        new StringBuilder().append(b()).append(" ==> ").append(bpVar.b()).append("   ").append(getClass()).append("==>").append(bpVar.getClass());
    }

    public void c() {
        new StringBuilder("Wrong call start()  State: ").append(b()).append("  ").append(getClass());
    }

    public void d() {
        new StringBuilder("Wrong call continueDownload()  State: ").append(b()).append("  ").append(getClass());
    }

    public void e() {
        new StringBuilder("Wrong call pause()  State: ").append(b()).append("  ").append(getClass());
    }

    public void a() {
        new StringBuilder("Wrong call delete()  State: ").append(b()).append("  ").append(getClass());
    }

    public void a(int i) {
        new StringBuilder("Wrong call fail()  State: ").append(b()).append("  ").append(getClass());
    }

    public void f() {
        new StringBuilder("Wrong call hasNew()  State: ").append(b()).append("  ").append(getClass());
    }

    public void g() {
        new StringBuilder("Wrong call complete()  State: ").append(b()).append("  ").append(getClass());
    }
}
