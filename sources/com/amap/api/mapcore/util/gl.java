package com.amap.api.mapcore.util;

import android.content.Context;
import java.util.HashMap;
import java.util.Map;

/* compiled from: DexSoManager.java */
/* loaded from: classes.dex */
public final class gl {
    private fh a;
    private volatile int b = -1;

    /* compiled from: DexSoManager.java */
    static class a {
        public static Map<String, gl> a = new HashMap();
    }

    public static gl a(fh fhVar) {
        if (a.a.get(fhVar.a()) == null) {
            a.a.put(fhVar.a(), new gl(fhVar));
        }
        return a.a.get(fhVar.a());
    }

    private gl(fh fhVar) {
        this.a = fhVar;
    }

    public final void a(Context context, boolean z, boolean z2) {
        gp.a(context, this.a, "sckey", String.valueOf(z));
        if (z) {
            gp.a(context, this.a, "scisf", String.valueOf(z2));
        }
    }

    public final boolean a(Context context) {
        try {
            return Boolean.parseBoolean(gp.a(context, this.a, "sckey"));
        } catch (Throwable unused) {
            return false;
        }
    }

    public final boolean b(Context context) {
        try {
            return Boolean.parseBoolean(gp.a(context, this.a, "scisf"));
        } catch (Throwable unused) {
            return true;
        }
    }
}
