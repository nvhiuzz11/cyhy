package com.amap.api.mapcore.util;

import android.content.Context;
import android.os.Handler;
import android.text.TextUtils;
import com.amap.api.mapcore.util.ge;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import okhttp3.HttpUrl;

/* compiled from: AMapLogManager.java */
/* loaded from: classes.dex */
public final class ft {
    private Context a;
    private fh b;
    private boolean c = true;
    private boolean d = false;
    private boolean e = true;
    private boolean f = false;
    private List<String> g = new ArrayList();
    private fv h = new fv((byte) 0);
    private fv i = new fv();
    private ge.a j = new ge.a() { // from class: com.amap.api.mapcore.util.ft.1
        @Override // com.amap.api.mapcore.util.ge.a
        public final void a(int i) {
            if (i > 0 && ft.a(ft.this) != null) {
                ((fu) ft.this.c().f).a(i);
                ft.a(ft.this, "error", String.valueOf(((fu) ft.this.c().f).b()));
                ft.a(ft.this).postDelayed(new Runnable() { // from class: com.amap.api.mapcore.util.ft.1.1
                    @Override // java.lang.Runnable
                    public final void run() {
                        ft.this.c(false);
                    }
                }, 660000L);
            }
        }
    };
    private ge.a k = new ge.a() { // from class: com.amap.api.mapcore.util.ft.2
        @Override // com.amap.api.mapcore.util.ge.a
        public final void a(int i) {
            if (i <= 0) {
                return;
            }
            ((fu) ft.this.e().f).a(i);
            ft.a(ft.this, "info", String.valueOf(((fu) ft.this.e().f).b()));
            if (ft.a(ft.this) == null) {
                return;
            }
            ft.a(ft.this).postDelayed(new Runnable() { // from class: com.amap.api.mapcore.util.ft.2.1
                @Override // java.lang.Runnable
                public final void run() {
                    ft.this.d(false);
                }
            }, 660000L);
        }
    };
    private Handler l = null;
    private hl m = null;
    private hl n = null;

    /* compiled from: AMapLogManager.java */
    static class a {
        public static Map<String, ft> a = new HashMap();
    }

    public static ft a(fh fhVar) {
        if (fhVar == null || TextUtils.isEmpty(fhVar.a())) {
            return null;
        }
        if (a.a.get(fhVar.a()) == null) {
            a.a.put(fhVar.a(), new ft(fhVar));
        }
        return a.a.get(fhVar.a());
    }

    private ft(fh fhVar) {
        this.b = fhVar;
    }

    public final void a(Context context) {
        this.a = context.getApplicationContext();
    }

    public final void a(boolean z, boolean z2, boolean z3, boolean z4, List<String> list) {
        this.c = z;
        this.d = z2;
        this.e = z3;
        this.f = z4;
        this.g = list;
        d();
        f();
    }

    public final void a(boolean z) {
        if (b()) {
            b(z);
        }
    }

    public final void a(fs fsVar) {
        if (b() && this.c && fs.a(fsVar)) {
            boolean z = true;
            if (fsVar != null) {
                List<String> list = this.g;
                if (list == null || list.size() == 0) {
                    z = false;
                } else {
                    for (int i = 0; i < this.g.size(); i++) {
                        if (!TextUtils.isEmpty(this.g.get(i)) && fsVar.b().contains(this.g.get(i))) {
                            break;
                        }
                    }
                    z = false;
                }
            }
            if (z) {
                return;
            }
            if (this.e || fsVar.a() != fs.a) {
                fv fvVarB = b(fsVar.a());
                if (fvVarB.a(fsVar.b())) {
                    String strA = fs.a(fvVarB.a());
                    if (this.a == null || TextUtils.isEmpty(strA) || HttpUrl.PATH_SEGMENT_ENCODE_SET_URI.equals(strA)) {
                        return;
                    }
                    ge.a(this.a, this.b, fsVar.c(), c(fsVar.a()), strA);
                    b(false);
                    fvVarB.b();
                }
                fvVarB.a(fsVar);
            }
        }
    }

    public final void a() {
        if (b()) {
            a(fs.b);
            a(fs.a);
        }
    }

    private void a(int i) {
        Context context;
        fv fvVarB = b(i);
        String strA = fs.a(fvVarB.a());
        if (TextUtils.isEmpty(strA) || HttpUrl.PATH_SEGMENT_ENCODE_SET_URI.equals(strA) || (context = this.a) == null) {
            return;
        }
        ge.a(context, this.b, fs.a(i), c(i), strA);
        fvVarB.b();
    }

    private boolean b() {
        return this.a != null;
    }

    private fv b(int i) {
        if (i == fs.b) {
            return this.i;
        }
        return this.h;
    }

    private void b(boolean z) {
        c(z);
        d(z);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void c(boolean z) {
        hl hlVarC = c(fs.b);
        if (z) {
            ((fu) hlVarC.f).a(z);
        }
        Context context = this.a;
        if (context == null) {
            return;
        }
        ge.a(context, hlVarC, this.j);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void d(boolean z) {
        hl hlVarC = c(fs.a);
        if (z) {
            ((fu) hlVarC.f).a(z);
        }
        Context context = this.a;
        if (context == null) {
            return;
        }
        ge.a(context, hlVarC, this.k);
    }

    private hl c(int i) {
        if (i == fs.b) {
            if (this.n == null) {
                this.n = c();
            }
            return this.n;
        }
        if (this.m == null) {
            this.m = e();
        }
        return this.m;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public hl c() {
        hl hlVar = this.n;
        if (hlVar != null) {
            return hlVar;
        }
        d();
        return this.n;
    }

    private hl d() {
        if (this.a == null) {
            return null;
        }
        hl hlVar = new hl();
        this.n = hlVar;
        hlVar.a = h();
        this.n.b = 512000000L;
        this.n.d = 12500;
        this.n.c = "1";
        this.n.h = -1;
        this.n.i = "elkey";
        long jA = a("error");
        this.n.f = new fu(true, new ig(this.a, this.d), jA, 10000000);
        this.n.g = null;
        return this.n;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public hl e() {
        hl hlVar = this.m;
        if (hlVar != null) {
            return hlVar;
        }
        f();
        return this.m;
    }

    private long a(String str) {
        try {
            return Long.parseLong(fw.a(this.b).a(this.a, "", "", new SimpleDateFormat("yyyyMMdd").format(new Date()) + str));
        } catch (Throwable unused) {
            return 0L;
        }
    }

    private hl f() {
        if (this.a == null) {
            return null;
        }
        hl hlVar = new hl();
        this.m = hlVar;
        hlVar.a = g();
        this.m.b = 512000000L;
        this.m.d = 12500;
        this.m.c = "1";
        this.m.h = -1;
        this.m.i = "inlkey";
        long jA = a("info");
        this.m.f = new fu(this.f, new ig(this.a, this.d), jA, 30000000);
        this.m.g = null;
        return this.m;
    }

    private String g() {
        Context context = this.a;
        if (context == null) {
            return null;
        }
        return a(context, "CAF9B6B99962BF5C2264824231D7A40C", this.b);
    }

    private String h() {
        Context context = this.a;
        if (context == null) {
            return null;
        }
        return a(context, "CB5E100E5A9A3E7F6D1FD97512215282", this.b);
    }

    /* JADX WARN: Removed duplicated region for block: B:10:0x0019  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    private static java.lang.String a(android.content.Context r2, java.lang.String r3, com.amap.api.mapcore.util.fh r4) {
        /*
            r0 = 0
            if (r2 != 0) goto L4
            return r0
        L4:
            if (r4 == 0) goto L19
            java.lang.String r1 = r4.a()     // Catch: java.lang.Throwable -> L4a
            boolean r1 = android.text.TextUtils.isEmpty(r1)     // Catch: java.lang.Throwable -> L4a
            if (r1 != 0) goto L19
            java.lang.String r4 = r4.a()     // Catch: java.lang.Throwable -> L4a
            java.lang.String r4 = com.amap.api.mapcore.util.fd.b(r4)     // Catch: java.lang.Throwable -> L4a
            goto L1b
        L19:
            java.lang.String r4 = "a"
        L1b:
            java.lang.StringBuilder r1 = new java.lang.StringBuilder     // Catch: java.lang.Throwable -> L4a
            r1.<init>()     // Catch: java.lang.Throwable -> L4a
            java.io.File r2 = r2.getFilesDir()     // Catch: java.lang.Throwable -> L4a
            java.lang.String r2 = r2.getAbsolutePath()     // Catch: java.lang.Throwable -> L4a
            r1.append(r2)     // Catch: java.lang.Throwable -> L4a
            java.lang.String r2 = java.io.File.separator     // Catch: java.lang.Throwable -> L4a
            r1.append(r2)     // Catch: java.lang.Throwable -> L4a
            java.lang.String r2 = "EBDEC84EF205FEA2DF0719DEB822869E"
            r1.append(r2)     // Catch: java.lang.Throwable -> L4a
            java.lang.String r2 = java.io.File.separator     // Catch: java.lang.Throwable -> L4a
            r1.append(r2)     // Catch: java.lang.Throwable -> L4a
            r1.append(r3)     // Catch: java.lang.Throwable -> L4a
            java.lang.String r2 = java.io.File.separator     // Catch: java.lang.Throwable -> L4a
            r1.append(r2)     // Catch: java.lang.Throwable -> L4a
            r1.append(r4)     // Catch: java.lang.Throwable -> L4a
            java.lang.String r2 = r1.toString()     // Catch: java.lang.Throwable -> L4a
            return r2
        L4a:
            return r0
        */
        throw new UnsupportedOperationException("Method not decompiled: com.amap.api.mapcore.util.ft.a(android.content.Context, java.lang.String, com.amap.api.mapcore.util.fh):java.lang.String");
    }

    static /* synthetic */ Handler a(ft ftVar) {
        Context context = ftVar.a;
        if (context == null || context == null) {
            return null;
        }
        if (ftVar.l == null) {
            ftVar.l = new Handler(ftVar.a.getMainLooper());
        }
        return ftVar.l;
    }

    static /* synthetic */ void a(ft ftVar, String str, String str2) {
        try {
            fw.a(ftVar.b).a(ftVar.a, "", "", new SimpleDateFormat("yyyyMMdd").format(new Date()) + str, str2);
        } catch (Throwable unused) {
        }
    }
}
