package com.amap.api.mapcore.util;

/* compiled from: UpdateStrategy.java */
/* renamed from: com.amap.api.mapcore.util.if, reason: invalid class name */
/* loaded from: classes.dex */
public abstract class Cif {
    Cif c;

    protected abstract boolean c();

    public Cif() {
    }

    public Cif(Cif cif) {
        this.c = cif;
    }

    public void a_(boolean z) {
        Cif cif = this.c;
        if (cif != null) {
            cif.a_(z);
        }
    }

    public int a() {
        Cif cif = this.c;
        return Math.min(Integer.MAX_VALUE, cif != null ? cif.a() : Integer.MAX_VALUE);
    }

    public void a_(int i) {
        Cif cif = this.c;
        if (cif != null) {
            cif.a_(i);
        }
    }

    public final boolean d() {
        Cif cif = this.c;
        if (cif != null ? cif.d() : true) {
            return c();
        }
        return false;
    }
}
