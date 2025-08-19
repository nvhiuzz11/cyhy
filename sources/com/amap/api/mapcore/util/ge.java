package com.amap.api.mapcore.util;

import android.content.Context;
import android.os.Build;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;

/* compiled from: ErrorLogManager.java */
/* loaded from: classes.dex */
public class ge {
    private static WeakReference<hl> a = null;
    private static boolean b = true;
    private static WeakReference<Cif> c = null;
    private static WeakReference<Cif> d = null;
    private static String[] e = new String[10];
    private static int f = 0;
    private static boolean g = false;
    private static int h;
    private static fh i;

    /* compiled from: ErrorLogManager.java */
    public interface a {
        void a(int i);
    }

    private static boolean a(fh fhVar) {
        return fhVar != null && fhVar.f();
    }

    private static void a(Context context, fh fhVar, int i2, String str, String str2) {
        String str3;
        String strA = hs.a();
        String strA2 = hs.a(context, fhVar);
        ev.a(context);
        String strA3 = hs.a(strA2, strA, i2, str, str2);
        if (strA3 == null || "".equals(strA3)) {
            return;
        }
        String strC = fd.c(str2);
        if (i2 == 1) {
            str3 = gb.b;
        } else if (i2 == 2) {
            str3 = gb.d;
        } else if (i2 != 0) {
            return;
        } else {
            str3 = gb.c;
        }
        String str4 = str3;
        hl hlVarA = hs.a(a);
        hs.a(context, hlVarA, str4, 1000, 4096000, "1");
        if (hlVarA.e == null) {
            hlVarA.e = new gs(new gt(new gv(new gw())));
        }
        try {
            hm.a(strC, fi.a(strA3.replaceAll("\n", "<br/>")), hlVarA);
        } catch (Throwable unused) {
        }
    }

    static void a(Context context) {
        String strA;
        fh fhVar;
        List<fh> listA = gb.a();
        if (listA == null || listA.size() == 0 || (strA = a(listA)) == null || "".equals(strA) || (fhVar = i) == null) {
            return;
        }
        a(context, fhVar, 2, "ANR", strA);
    }

    public static void a(Context context, fh fhVar, String str, int i2, String str2, String str3) {
        if (str2 == null || "".equals(str2)) {
            return;
        }
        StringBuilder sb = new StringBuilder();
        if (str2 != null) {
            sb.append("class:").append(str2);
        }
        if (str3 != null) {
            sb.append(" method:").append(str3).append("$<br/>");
        }
        sb.append(str);
        a(context, fhVar, i2, str2, sb.toString());
    }

    public static void a(Context context, Throwable th, int i2, String str, String str2) {
        String strA = fi.a(th);
        fh fhVarA = a(strA);
        if (a(fhVarA)) {
            String strReplaceAll = strA.replaceAll("\n", "<br/>");
            String string = th.toString();
            if (string == null || "".equals(string)) {
                return;
            }
            StringBuilder sb = new StringBuilder();
            if (str != null) {
                sb.append("class:").append(str);
            }
            if (str2 != null) {
                sb.append(" method:").append(str2).append("$<br/>");
            }
            sb.append(strReplaceAll);
            a(context, fhVarA, i2, string, sb.toString());
        }
    }

    static void a(fh fhVar, Context context, String str, String str2) {
        if (!a(fhVar) || str == null || "".equals(str)) {
            return;
        }
        a(context, fhVar, 1, str, str2);
    }

    public static void a(final Context context, final fh fhVar, final String str, final hl hlVar, final String str2) {
        try {
            ii.a().a(new ij() { // from class: com.amap.api.mapcore.util.ge.1
                @Override // com.amap.api.mapcore.util.ij
                public final void runTask() {
                    String strA = ge.a(context, fhVar, str, str2);
                    if (hlVar.e == null) {
                        hlVar.e = new gs(new gt(new gv(new gw())));
                    }
                    try {
                        hm.a(fd.c(strA), fi.a(strA), hlVar);
                    } catch (Throwable unused) {
                    }
                }
            });
        } catch (Throwable unused) {
        }
    }

    static void b(Context context) {
        id idVar = new id(b);
        b = false;
        a(context, idVar, gb.c);
    }

    static void c(Context context) {
        WeakReference<Cif> weakReference = c;
        if (weakReference == null || weakReference.get() == null) {
            c = new WeakReference<>(new ie(context, 3600000, "hKey", new ig(context, false)));
        }
        a(context, c.get(), gb.d);
    }

    static void d(Context context) {
        WeakReference<Cif> weakReference = d;
        if (weakReference == null || weakReference.get() == null) {
            d = new WeakReference<>(new ie(context, 3600000, "gKey", new ig(context, false)));
        }
        a(context, d.get(), gb.b);
    }

    private static void a(final Context context, final Cif cif, final String str) {
        ii.a().a(new ij() { // from class: com.amap.api.mapcore.util.ge.2
            @Override // com.amap.api.mapcore.util.ij
            public final void runTask() {
                try {
                    synchronized (ge.class) {
                        hl hlVarA = hs.a(ge.a);
                        hs.a(context, hlVarA, str, 1000, 4096000, "1");
                        hlVarA.f = cif;
                        if (hlVarA.g == null) {
                            hlVarA.g = new hw(new hv(context, new ia(), new gt(new gv(new gw())), "QImtleSI6IiVzIiwicGxhdGZvcm0iOiJhbmRyb2lkIiwiZGl1IjoiJXMiLCJhZGl1IjoiJXMiLCJwa2ciOiIlcyIsIm1vZGVsIjoiJXMiLCJhcHBuYW1lIjoiJXMiLCJhcHB2ZXJzaW9uIjoiJXMiLCJzeXN2ZXJzaW9uIjoiJXMi", ev.f(context), ez.s(context), ez.r(context), ev.c(context), Build.MODEL, ev.b(context), ev.d(context), Build.VERSION.RELEASE));
                        }
                        hlVarA.h = 3600000;
                        hm.a(hlVarA);
                    }
                } catch (Throwable th) {
                    gd.c(th, "lg", "pul");
                }
            }
        });
    }

    public static void a(final Context context, final hl hlVar, final a aVar) {
        try {
            ii.a().a(new ij() { // from class: com.amap.api.mapcore.util.ge.3
                @Override // com.amap.api.mapcore.util.ij
                public final void runTask() {
                    try {
                        synchronized (ge.class) {
                            if (hlVar.g == null) {
                                hlVar.g = new hw(new hv(context, new ia(), new gt(new gv(new gw())), "QImtleSI6IiVzIiwicGxhdGZvcm0iOiJhbmRyb2lkIiwiZGl1IjoiJXMiLCJhZGl1IjoiJXMiLCJwa2ciOiIlcyIsIm1vZGVsIjoiJXMiLCJhcHBuYW1lIjoiJXMiLCJhcHB2ZXJzaW9uIjoiJXMiLCJzeXN2ZXJzaW9uIjoiJXMi", ev.f(context), ez.s(context), ez.r(context), ev.c(context), Build.MODEL, ev.b(context), ev.d(context), Build.VERSION.RELEASE));
                            }
                            int iA = hm.a(hlVar);
                            a aVar2 = aVar;
                            if (aVar2 != null) {
                                aVar2.a(iA);
                            }
                        }
                    } catch (Throwable th) {
                        gd.c(th, "lg", "pul");
                    }
                }
            });
        } catch (Throwable unused) {
        }
    }

    private static fh a(String str) {
        List<fh> listA = gb.a();
        if (listA == null) {
            listA = new ArrayList();
        }
        if (str != null && !"".equals(str)) {
            for (fh fhVar : listA) {
                if (gb.a(fhVar.g(), str)) {
                    return fhVar;
                }
            }
            if (str.contains("com.amap.api.col")) {
                try {
                    return fi.a();
                } catch (eu e2) {
                    e2.printStackTrace();
                }
            }
            if (str.contains("com.amap.co") || str.contains("com.amap.opensdk.co") || str.contains("com.amap.location")) {
                try {
                    fh fhVarB = fi.b();
                    fhVarB.a(true);
                    return fhVarB;
                } catch (eu e3) {
                    e3.printStackTrace();
                }
            }
        }
        return null;
    }

    /* JADX WARN: Removed duplicated region for block: B:89:0x00fa  */
    /* JADX WARN: Removed duplicated region for block: B:91:0x00ff A[RETURN] */
    /* JADX WARN: Unsupported multi-entry loop pattern (BACK_EDGE: B:52:0x00b0 -> B:104:0x00f6). Please report as a decompilation issue!!! */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    private static java.lang.String a(java.util.List<com.amap.api.mapcore.util.fh> r11) {
        /*
            Method dump skipped, instructions count: 256
            To view this dump change 'Code comments level' option to 'DEBUG'
        */
        throw new UnsupportedOperationException("Method not decompiled: com.amap.api.mapcore.util.ge.a(java.util.List):java.lang.String");
    }

    private static String b() {
        StringBuilder sb = new StringBuilder();
        try {
            for (int i2 = f; i2 < 10 && i2 <= 9; i2++) {
                sb.append(e[i2]);
            }
            for (int i3 = 0; i3 < f; i3++) {
                sb.append(e[i3]);
            }
        } catch (Throwable th) {
            gd.c(th, "alg", "gLI");
        }
        return sb.toString();
    }

    static /* synthetic */ String a(Context context, fh fhVar, String str, String str2) {
        String strA = hs.a();
        String strA2 = hs.a(context, fhVar);
        ev.a(context);
        return hs.a(strA2, strA, str, str2);
    }
}
