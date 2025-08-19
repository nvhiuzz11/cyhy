package com.amap.api.mapcore.util;

import android.content.Context;
import android.text.TextUtils;

/* compiled from: TimeUpdateStrategy.java */
/* loaded from: classes.dex */
public final class ie extends Cif {
    protected int a;
    protected long b;
    private String d;
    private Context e;

    public ie(Context context, int i, String str, Cif cif) {
        super(cif);
        this.a = i;
        this.d = str;
        this.e = context;
    }

    @Override // com.amap.api.mapcore.util.Cif
    protected final boolean c() {
        if (this.b == 0) {
            String strA = gb.a(this.e, this.d);
            this.b = TextUtils.isEmpty(strA) ? 0L : Long.parseLong(strA);
        }
        return System.currentTimeMillis() - this.b >= ((long) this.a);
    }

    @Override // com.amap.api.mapcore.util.Cif
    public final void a_(boolean z) {
        super.a_(z);
        if (z) {
            String str = this.d;
            long jCurrentTimeMillis = System.currentTimeMillis();
            this.b = jCurrentTimeMillis;
            gb.a(this.e, str, String.valueOf(jCurrentTimeMillis));
        }
    }
}
