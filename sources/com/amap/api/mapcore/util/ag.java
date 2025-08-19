package com.amap.api.mapcore.util;

import android.content.Context;
import com.amap.api.mapcore.util.af;

/* compiled from: ScaleRotateGestureDetector.java */
/* loaded from: classes.dex */
public final class ag extends af {

    /* compiled from: ScaleRotateGestureDetector.java */
    public static abstract class a implements af.a {
        public abstract boolean a(ag agVar);

        public abstract boolean b(ag agVar);

        public abstract void c(ag agVar);

        @Override // com.amap.api.mapcore.util.af.a
        public final boolean a(af afVar) {
            return a((ag) afVar);
        }

        @Override // com.amap.api.mapcore.util.af.a
        public final boolean b(af afVar) {
            return b((ag) afVar);
        }

        @Override // com.amap.api.mapcore.util.af.a
        public final void c(af afVar) {
            c((ag) afVar);
        }
    }

    public ag(Context context, a aVar) {
        super(context, aVar);
    }

    public final float j() {
        return (float) (((Math.atan2(g(), f()) - Math.atan2(e(), d())) * 180.0d) / 3.141592653589793d);
    }
}
