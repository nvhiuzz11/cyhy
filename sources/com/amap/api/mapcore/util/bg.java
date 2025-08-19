package com.amap.api.mapcore.util;

import android.content.Context;
import com.amap.api.mapcore.util.bm;
import com.amap.api.mapcore.util.fe;
import com.amap.api.mapcore.util.hd;
import com.amap.api.maps.AMapException;
import com.amap.api.maps.MapsInitializer;
import com.lzy.okgo.model.HttpHeaders;
import java.io.File;
import java.io.IOException;
import java.util.Map;

/* compiled from: NetFileFetch.java */
/* loaded from: classes.dex */
public final class bg implements hd.a {
    bh a;
    long d;
    bb f;
    a h;
    private Context i;
    private bm j;
    private String k;
    private hk l;
    private bc m;
    long b = 0;
    long c = 0;
    boolean e = true;
    long g = 0;
    private boolean n = false;

    /* compiled from: NetFileFetch.java */
    public interface a {
        void c();
    }

    public bg(bh bhVar, String str, Context context, bm bmVar) throws NumberFormatException, IOException {
        this.a = null;
        this.f = bb.a(context.getApplicationContext());
        this.a = bhVar;
        this.i = context;
        this.k = str;
        this.j = bmVar;
        d();
    }

    private void c() throws IOException {
        bn bnVar = new bn(this.k);
        bnVar.setConnectionTimeout(30000);
        bnVar.setSoTimeout(30000);
        this.l = new hk(bnVar, this.b, this.c, MapsInitializer.getProtocol() == 2);
        this.m = new bc(this.a.b() + File.separator + this.a.c(), this.b);
    }

    private void d() throws NumberFormatException {
        File file = new File(this.a.b() + this.a.c());
        if (file.exists()) {
            this.e = false;
            this.b = file.length();
            try {
                long jG = g();
                this.d = jG;
                this.c = jG;
                return;
            } catch (IOException unused) {
                bm bmVar = this.j;
                if (bmVar != null) {
                    bmVar.a(bm.a.file_io_exception);
                    return;
                }
                return;
            }
        }
        this.b = 0L;
        this.c = 0L;
    }

    public final void a() throws NumberFormatException {
        try {
            if (dl.d(this.i)) {
                f();
                if (ex.a != 1) {
                    bm bmVar = this.j;
                    if (bmVar != null) {
                        bmVar.a(bm.a.amap_exception);
                        return;
                    }
                    return;
                }
                if (!e()) {
                    this.e = true;
                }
                if (this.e) {
                    long jG = g();
                    this.d = jG;
                    if (jG != -1 && jG != -2) {
                        this.c = jG;
                    }
                    this.b = 0L;
                }
                bm bmVar2 = this.j;
                if (bmVar2 != null) {
                    bmVar2.m();
                }
                if (this.b >= this.c) {
                    onFinish();
                    return;
                } else {
                    c();
                    this.l.a(this);
                    return;
                }
            }
            bm bmVar3 = this.j;
            if (bmVar3 != null) {
                bmVar3.a(bm.a.network_exception);
            }
        } catch (AMapException e) {
            gd.c(e, "SiteFileFetch", "download");
            bm bmVar4 = this.j;
            if (bmVar4 != null) {
                bmVar4.a(bm.a.amap_exception);
            }
        } catch (IOException unused) {
            bm bmVar5 = this.j;
            if (bmVar5 != null) {
                bmVar5.a(bm.a.file_io_exception);
            }
        }
    }

    private boolean e() {
        return new File(new StringBuilder().append(this.a.b()).append(File.separator).append(this.a.c()).toString()).length() >= 10;
    }

    private void f() throws AMapException {
        if (ex.a != 1) {
            for (int i = 0; i < 3; i++) {
                try {
                } catch (Throwable th) {
                    gd.c(th, "SiteFileFetch", "authOffLineDownLoad");
                    th.printStackTrace();
                }
                if (ex.a(this.i, dl.a())) {
                    return;
                }
            }
        }
    }

    /* compiled from: NetFileFetch.java */
    private static class b extends cp {
        private final String a;

        @Override // com.amap.api.mapcore.util.hi
        public final Map<String, String> getRequestHead() {
            return null;
        }

        @Override // com.amap.api.mapcore.util.hi
        public final boolean isSupportIPV6() {
            return false;
        }

        public b(String str) {
            this.a = str;
        }

        @Override // com.amap.api.mapcore.util.hi
        public final String getURL() {
            return this.a;
        }

        @Override // com.amap.api.mapcore.util.hi
        public final String getIPV6URL() {
            return getURL();
        }
    }

    private long g() throws NumberFormatException, IOException {
        if (fe.a(this.i, dl.a()).a != fe.c.SuccessCode) {
            return -1L;
        }
        String strA = this.a.a();
        Map<String, String> mapE = null;
        try {
            hh.b();
            mapE = hh.e(new b(strA), MapsInitializer.getProtocol() == 2);
        } catch (eu e) {
            e.printStackTrace();
        }
        int i = -1;
        if (mapE != null) {
            for (String str : mapE.keySet()) {
                if (HttpHeaders.HEAD_KEY_CONTENT_LENGTH.equalsIgnoreCase(str)) {
                    i = Integer.parseInt(mapE.get(str));
                }
            }
        }
        return i;
    }

    private void h() {
        long jCurrentTimeMillis = System.currentTimeMillis();
        if (this.a == null || jCurrentTimeMillis - this.g <= 500) {
            return;
        }
        i();
        this.g = jCurrentTimeMillis;
        a(this.b);
    }

    private void i() {
        this.f.a(this.a.e(), this.a.d(), this.d, this.b, this.c);
    }

    private void a(long j) {
        bm bmVar;
        long j2 = this.d;
        if (j2 <= 0 || (bmVar = this.j) == null) {
            return;
        }
        bmVar.a(j2, j);
        this.g = System.currentTimeMillis();
    }

    public final void b() {
        hk hkVar = this.l;
        if (hkVar != null) {
            hkVar.a();
        }
    }

    @Override // com.amap.api.mapcore.util.hd.a
    public final void onStop() {
        if (this.n) {
            return;
        }
        bm bmVar = this.j;
        if (bmVar != null) {
            bmVar.o();
        }
        i();
    }

    @Override // com.amap.api.mapcore.util.hd.a
    public final void onFinish() throws IOException {
        h();
        bm bmVar = this.j;
        if (bmVar != null) {
            bmVar.n();
        }
        bc bcVar = this.m;
        if (bcVar != null) {
            bcVar.a();
        }
        a aVar = this.h;
        if (aVar != null) {
            aVar.c();
        }
    }

    @Override // com.amap.api.mapcore.util.hd.a
    public final void onException(Throwable th) throws IOException {
        bc bcVar;
        this.n = true;
        b();
        bm bmVar = this.j;
        if (bmVar != null) {
            bmVar.a(bm.a.network_exception);
        }
        if ((th instanceof IOException) || (bcVar = this.m) == null) {
            return;
        }
        bcVar.a();
    }

    @Override // com.amap.api.mapcore.util.hd.a
    public final void onDownload(byte[] bArr, long j) {
        try {
            this.m.a(bArr);
            this.b = j;
            h();
        } catch (IOException e) {
            e.printStackTrace();
            gd.c(e, "fileAccessI", "fileAccessI.write(byte[] data)");
            bm bmVar = this.j;
            if (bmVar != null) {
                bmVar.a(bm.a.file_io_exception);
            }
            hk hkVar = this.l;
            if (hkVar != null) {
                hkVar.a();
            }
        }
    }

    public final void a(a aVar) {
        this.h = aVar;
    }
}
