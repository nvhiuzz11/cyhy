package com.amap.api.mapcore.util;

import android.content.Context;

/* compiled from: WiFiUplateStrategy.java */
/* loaded from: classes.dex */
public final class ig extends Cif {
    private Context a;
    private boolean b;

    public ig(Context context, boolean z) {
        this.a = context;
        this.b = z;
    }

    @Override // com.amap.api.mapcore.util.Cif
    protected final boolean c() {
        return ez.n(this.a) == 1 || this.b;
    }
}
