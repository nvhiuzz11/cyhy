package com.amap.api.mapcore.util;

import android.content.Context;
import android.text.TextUtils;
import com.amap.api.mapcore.util.fe;
import com.amap.api.mapcore.util.hd;
import java.io.File;
import java.io.RandomAccessFile;
import java.util.Map;

/* compiled from: AuthTaskDownload.java */
/* loaded from: classes.dex */
public final class k implements hd.a {
    a a;
    private final Context b;
    private RandomAccessFile c;
    private hk d;
    private String e;

    @Override // com.amap.api.mapcore.util.hd.a
    public final void onStop() {
    }

    public k(Context context, a aVar) {
        this.b = context.getApplicationContext();
        this.a = aVar;
        this.d = new hk(new b(aVar));
        this.e = aVar.c();
    }

    public final void a() {
        hk hkVar;
        if (p.a == null || fe.a(p.a, dl.a()).a == fe.c.SuccessCode) {
            try {
                if (!b() || (hkVar = this.d) == null) {
                    return;
                }
                hkVar.a(this);
            } catch (Throwable th) {
                gd.c(th, "AuthTaskDownload", "startDownload()");
            }
        }
    }

    private boolean b() {
        c cVarE = this.a.e();
        return (cVarE != null && cVarE.c() && db.a(this.b, cVarE.a(), cVarE.b(), "").equalsIgnoreCase(this.a.b())) ? false : true;
    }

    @Override // com.amap.api.mapcore.util.hd.a
    public final void onDownload(byte[] bArr, long j) {
        try {
            if (this.c == null) {
                File file = new File(this.e);
                File parentFile = file.getParentFile();
                if (!parentFile.exists()) {
                    parentFile.mkdirs();
                }
                this.c = new RandomAccessFile(file, "rw");
            }
            this.c.seek(j);
            this.c.write(bArr);
        } catch (Throwable th) {
            gd.c(th, "AuthTaskDownload", "onDownload()");
        }
    }

    @Override // com.amap.api.mapcore.util.hd.a
    public final void onFinish() {
        RandomAccessFile randomAccessFile;
        try {
            randomAccessFile = this.c;
        } catch (Throwable th) {
            gd.c(th, "AuthTaskDownload", "onFinish()");
        }
        if (randomAccessFile == null) {
            return;
        }
        try {
            randomAccessFile.close();
        } catch (Throwable th2) {
            gd.c(th2, "AuthTaskDownload", "onFinish3");
        }
        String strB = this.a.b();
        String strA = fd.a(this.e);
        if (strA != null && strB.equalsIgnoreCase(strA)) {
            String strD = this.a.d();
            try {
                bd bdVar = new bd();
                File file = new File(this.e);
                bdVar.a(file, new File(strD), -1L, bj.a(file), null);
                c cVarE = this.a.e();
                if (cVarE != null && cVarE.c()) {
                    db.a(this.b, cVarE.a(), cVarE.b(), (Object) strA);
                }
                new File(this.e).delete();
                return;
            } catch (Throwable th3) {
                gd.c(th3, "AuthTaskDownload", "onFinish1");
                return;
            }
        }
        try {
            new File(this.e).delete();
            return;
        } catch (Throwable th4) {
            gd.c(th4, "AuthTaskDownload", "onFinish");
            return;
        }
        gd.c(th, "AuthTaskDownload", "onFinish()");
    }

    @Override // com.amap.api.mapcore.util.hd.a
    public final void onException(Throwable th) {
        try {
            RandomAccessFile randomAccessFile = this.c;
            if (randomAccessFile == null) {
                return;
            }
            randomAccessFile.close();
        } catch (Throwable th2) {
            gd.c(th2, "AuthTaskDownload", "onException()");
        }
    }

    /* compiled from: AuthTaskDownload.java */
    static class c {
        protected String a;
        protected String b;

        public c(String str, String str2) {
            this.a = str;
            this.b = str2;
        }

        public final String a() {
            return this.a;
        }

        public final String b() {
            return this.b;
        }

        public final boolean c() {
            return (TextUtils.isEmpty(this.a) || TextUtils.isEmpty(this.b)) ? false : true;
        }
    }

    /* compiled from: AuthTaskDownload.java */
    static class a {
        protected String a;
        protected String b;
        protected String c;
        protected String d;
        protected String e;
        protected c f;

        public a(String str, String str2, String str3, String str4) {
            this.a = str;
            this.b = str2;
            this.c = str3;
            this.d = str4 + ".tmp";
            this.e = str4;
        }

        public final String a() {
            return this.a;
        }

        public final String b() {
            return this.b;
        }

        public final String c() {
            return this.d;
        }

        public final String d() {
            return this.e;
        }

        public final void a(c cVar) {
            this.f = cVar;
        }

        public final c e() {
            return this.f;
        }
    }

    /* compiled from: AuthTaskDownload.java */
    static class d extends a {
        public d(String str, String str2, String str3, String str4) {
            super(str, str2, str3, str4);
        }

        public final void a(String str, String str2) {
            a(new c(str, str2));
        }
    }

    /* compiled from: AuthTaskDownload.java */
    static class b extends cp {
        private final a a;

        @Override // com.amap.api.mapcore.util.cp, com.amap.api.mapcore.util.hi
        public final Map<String, String> getParams() {
            return null;
        }

        @Override // com.amap.api.mapcore.util.hi
        public final Map<String, String> getRequestHead() {
            return null;
        }

        @Override // com.amap.api.mapcore.util.hi
        public final boolean isSupportIPV6() {
            return false;
        }

        b(a aVar) {
            this.a = aVar;
        }

        @Override // com.amap.api.mapcore.util.hi
        public final String getURL() {
            a aVar = this.a;
            if (aVar != null) {
                return aVar.a();
            }
            return null;
        }

        @Override // com.amap.api.mapcore.util.hi
        public final String getIPV6URL() {
            return getURL();
        }
    }
}
