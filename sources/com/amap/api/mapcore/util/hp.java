package com.amap.api.mapcore.util;

import android.content.Context;
import android.os.Build;
import android.text.TextUtils;
import com.tencent.connect.common.Constants;
import java.lang.ref.WeakReference;

/* compiled from: OfflineLocManager.java */
/* loaded from: classes.dex */
public class hp {
    static int a = 1000;
    static boolean b = false;
    static int c = 20;
    static int d = 0;
    private static WeakReference<hl> e = null;
    private static int f = 10;

    @Deprecated
    public static synchronized void a(int i, boolean z) {
        a = i;
        b = z;
    }

    /* compiled from: OfflineLocManager.java */
    static class a extends ij {
        private int a;
        private Context b;
        private ho c;

        a(Context context, int i) {
            this.b = context;
            this.a = i;
        }

        a(Context context, ho hoVar) {
            this(context, 1);
            this.c = hoVar;
        }

        @Override // com.amap.api.mapcore.util.ij
        public final void runTask() {
            int i = this.a;
            if (i == 1) {
                try {
                    synchronized (hp.class) {
                        String string = Long.toString(System.currentTimeMillis());
                        hl hlVarA = hs.a(hp.e);
                        hs.a(this.b, hlVarA, gb.i, hp.a, 2097152, Constants.VIA_SHARE_TYPE_INFO);
                        if (hlVarA.e == null) {
                            hlVarA.e = new gt(new gv(new gw(new gv())));
                        }
                        hm.a(string, this.c.a(), hlVarA);
                    }
                    return;
                } catch (Throwable th) {
                    gd.c(th, "ofm", "aple");
                    return;
                }
            }
            if (i == 2) {
                try {
                    hl hlVarA2 = hs.a(hp.e);
                    hs.a(this.b, hlVarA2, gb.i, hp.a, 2097152, Constants.VIA_SHARE_TYPE_INFO);
                    hlVarA2.h = 14400000;
                    if (hlVarA2.g == null) {
                        hlVarA2.g = new hw(new hv(this.b, new ia(), new gt(new gv(new gw())), new String(fx.a(10)), ev.f(this.b), ez.s(this.b), ez.k(this.b), ez.h(this.b), ez.a(), Build.MANUFACTURER, Build.DEVICE, ez.v(this.b), ev.c(this.b), Build.MODEL, ev.d(this.b), ev.b(this.b), ez.g(this.b), ez.a(this.b), String.valueOf(Build.VERSION.SDK_INT)));
                    }
                    if (TextUtils.isEmpty(hlVarA2.i)) {
                        hlVarA2.i = "fKey";
                    }
                    hlVarA2.f = new ie(this.b, hlVarA2.h, hlVarA2.i, new ic(this.b, hp.b, hp.f * 1024, hp.c * 1024, "offLocKey", hp.d * 1024));
                    hm.a(hlVarA2);
                } catch (Throwable th2) {
                    gd.c(th2, "ofm", "uold");
                }
            }
        }
    }

    public static synchronized void a(ho hoVar, Context context) {
        ii.a().a(new a(context, hoVar));
    }

    public static void a(Context context) {
        ii.a().a(new a(context, 2));
    }
}
