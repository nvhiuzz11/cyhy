package com.amap.api.mapcore.util;

import android.content.Context;
import android.text.TextUtils;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.lang.ref.WeakReference;
import java.util.List;
import java.util.Random;

/* compiled from: StatisticsManager.java */
/* loaded from: classes.dex */
public class hr {
    static boolean a = false;
    static int b = 20;
    private static int c = 20;
    private static WeakReference<hl> d;
    private static int e;

    /* compiled from: StatisticsManager.java */
    static class a extends ij {
        static int a = 1;
        static int b = 2;
        static int c = 3;
        private Context d;
        private hq e;
        private int g;
        private List<hq> h;

        a(Context context, int i) {
            this.d = context;
            this.g = i;
        }

        a(Context context, int i, List<hq> list) {
            this(context, i);
            this.h = list;
        }

        a(Context context, int i, hq hqVar) {
            this(context, i);
            this.e = hqVar;
        }

        @Override // com.amap.api.mapcore.util.ij
        public final void runTask() {
            hq hqVar;
            Throwable th;
            ByteArrayOutputStream byteArrayOutputStream;
            int i = this.g;
            if (i == 1) {
                try {
                    if (this.d != null && this.e != null) {
                        synchronized (hr.class) {
                            Context context = this.d;
                            if (context != null && (hqVar = this.e) != null) {
                                hr.a(context, hqVar.a());
                                return;
                            }
                            return;
                        }
                    }
                    return;
                } catch (Throwable th2) {
                    gd.c(th2, "stm", "as");
                    return;
                }
            }
            if (i != 2) {
                if (i == 3) {
                    try {
                        if (this.d == null) {
                            return;
                        }
                        hl hlVarA = hs.a(hr.d);
                        hs.a(this.d, hlVarA, gb.h, 1000, 307200, "2");
                        if (hlVarA.g == null) {
                            hlVarA.g = new ht(new hx(this.d, new hu(new hy(new ia()))));
                        }
                        hlVarA.h = 3600000;
                        if (TextUtils.isEmpty(hlVarA.i)) {
                            hlVarA.i = "cKey";
                        }
                        if (hlVarA.f == null) {
                            hlVarA.f = new ie(this.d, hlVarA.h, hlVarA.i, new ib(hlVarA.a, new ic(this.d, hr.a, hr.c * 1024, hr.b * 1024, "staticUpdate", hr.e * 1024)));
                        }
                        hm.a(hlVarA);
                        return;
                    } catch (Throwable th3) {
                        gd.c(th3, "stm", "usd");
                        return;
                    }
                }
                return;
            }
            try {
                synchronized (hr.class) {
                    if (this.h != null && this.d != null) {
                        ByteArrayOutputStream byteArrayOutputStream2 = null;
                        byte[] byteArray = new byte[0];
                        try {
                            byteArrayOutputStream = new ByteArrayOutputStream();
                        } catch (Throwable th4) {
                            th = th4;
                        }
                        try {
                            for (hq hqVar2 : this.h) {
                                if (hqVar2 != null) {
                                    byteArrayOutputStream.write(hqVar2.a());
                                }
                            }
                            byteArray = byteArrayOutputStream.toByteArray();
                        } catch (Throwable th5) {
                            th = th5;
                            byteArrayOutputStream2 = byteArrayOutputStream;
                            try {
                                gd.c(th, "stm", "aStB");
                                if (byteArrayOutputStream2 != null) {
                                    try {
                                        byteArrayOutputStream2.close();
                                    } catch (Throwable th6) {
                                        th = th6;
                                        th.printStackTrace();
                                        hr.a(this.d, byteArray);
                                    }
                                }
                                hr.a(this.d, byteArray);
                            } finally {
                            }
                        }
                        try {
                            byteArrayOutputStream.close();
                        } catch (Throwable th7) {
                            th = th7;
                            th.printStackTrace();
                            hr.a(this.d, byteArray);
                        }
                        hr.a(this.d, byteArray);
                    }
                }
            } catch (Throwable th8) {
                gd.c(th8, "stm", "apb");
            }
        }
    }

    public static synchronized void a(hq hqVar, Context context) {
        ii.a().a(new a(context, a.a, hqVar));
    }

    public static synchronized void a(List<hq> list, Context context) {
        if (list != null) {
            try {
                if (list.size() != 0) {
                    ii.a().a(new a(context, a.b, list));
                }
            } catch (Throwable unused) {
            }
        }
    }

    public static void a(Context context) {
        ii.a().a(new a(context, a.c));
    }

    static /* synthetic */ void a(Context context, byte[] bArr) throws IOException {
        hl hlVarA = hs.a(d);
        hs.a(context, hlVarA, gb.h, 1000, 307200, "2");
        if (hlVarA.e == null) {
            hlVarA.e = new gr();
        }
        try {
            hm.a(Integer.toString(new Random().nextInt(100)) + Long.toString(System.nanoTime()), bArr, hlVarA);
        } catch (Throwable th) {
            gd.c(th, "stm", "wts");
        }
    }
}
