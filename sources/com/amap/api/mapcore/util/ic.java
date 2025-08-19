package com.amap.api.mapcore.util;

import android.content.Context;
import android.text.TextUtils;

/* compiled from: MobileUpdateStrategy.java */
/* loaded from: classes.dex */
public final class ic extends Cif {
    private Context b;
    private boolean d;
    private int e;
    private int f;
    private String a = "iKey";
    private int g = 0;

    public ic(Context context, boolean z, int i, int i2, String str, int i3) {
        a(context, z, i, i2, str, i3);
    }

    private void a(Context context, boolean z, int i, int i2, String str, int i3) {
        this.b = context;
        this.d = z;
        this.e = i;
        this.f = i2;
        this.a = str;
        this.g = i3;
    }

    @Override // com.amap.api.mapcore.util.Cif
    protected final boolean c() {
        if (ez.n(this.b) == 1) {
            return true;
        }
        if (!this.d) {
            return false;
        }
        String strA = gb.a(this.b, this.a);
        if (TextUtils.isEmpty(strA)) {
            return true;
        }
        String[] strArrSplit = strA.split("\\|");
        if (strArrSplit != null && strArrSplit.length >= 2) {
            return !fi.a(System.currentTimeMillis(), "yyyyMMdd").equals(strArrSplit[0]) || Integer.parseInt(strArrSplit[1]) < this.f;
        }
        gb.b(this.b, this.a);
        return true;
    }

    @Override // com.amap.api.mapcore.util.Cif
    public final int a() {
        int i;
        int i2 = Integer.MAX_VALUE;
        if ((ez.n(this.b) != 1 && (i = this.e) > 0) || ((i = this.g) > 0 && i < Integer.MAX_VALUE)) {
            i2 = i;
        }
        return this.c != null ? Math.max(i2, this.c.a()) : i2;
    }

    @Override // com.amap.api.mapcore.util.Cif
    public final void a_(int i) {
        if (ez.n(this.b) == 1) {
            return;
        }
        String strA = fi.a(System.currentTimeMillis(), "yyyyMMdd");
        String strA2 = gb.a(this.b, this.a);
        if (!TextUtils.isEmpty(strA2)) {
            String[] strArrSplit = strA2.split("\\|");
            if (strArrSplit == null || strArrSplit.length < 2) {
                gb.b(this.b, this.a);
            } else if (strA.equals(strArrSplit[0])) {
                i += Integer.parseInt(strArrSplit[1]);
            }
        }
        gb.a(this.b, this.a, strA + "|" + i);
    }
}
