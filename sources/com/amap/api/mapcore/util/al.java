package com.amap.api.mapcore.util;

import android.content.Context;
import android.os.Parcel;
import android.os.Parcelable;
import android.text.TextUtils;
import com.amap.api.mapcore.util.bd;
import com.amap.api.mapcore.util.bm;
import com.amap.api.maps.offlinemap.OfflineMapCity;
import com.hyll.Utils.FileUtils;
import java.io.File;
import java.io.IOException;

/* compiled from: CityObject.java */
/* loaded from: classes.dex */
public final class al extends OfflineMapCity implements au, bl {
    public static final Parcelable.Creator<al> CREATOR = new Parcelable.Creator<al>() { // from class: com.amap.api.mapcore.util.al.2
        @Override // android.os.Parcelable.Creator
        public final /* synthetic */ al createFromParcel(Parcel parcel) {
            return a(parcel);
        }

        @Override // android.os.Parcelable.Creator
        public final /* synthetic */ al[] newArray(int i) {
            return a(i);
        }

        private static al a(Parcel parcel) {
            return new al(parcel);
        }

        private static al[] a(int i) {
            return new al[i];
        }
    };
    public final bp a;
    public final bp b;
    public final bp c;
    public final bp d;
    public final bp e;
    public final bp f;
    public final bp g;
    public final bp h;
    public final bp i;
    public final bp j;
    public final bp k;
    bp l;
    Context m;
    boolean n;
    private String o;
    private String p;
    private long q;

    @Override // com.amap.api.maps.offlinemap.OfflineMapCity, com.amap.api.maps.offlinemap.City, android.os.Parcelable
    public final int describeContents() {
        return 0;
    }

    public final void a(String str) {
        this.p = str;
    }

    public final String a() {
        return this.p;
    }

    @Override // com.amap.api.mapcore.util.au
    public final String b() {
        return getUrl();
    }

    public al(Context context, OfflineMapCity offlineMapCity) {
        this(context, offlineMapCity.getState());
        setCity(offlineMapCity.getCity());
        setUrl(offlineMapCity.getUrl());
        setState(offlineMapCity.getState());
        setCompleteCode(offlineMapCity.getcompleteCode());
        setAdcode(offlineMapCity.getAdcode());
        setVersion(offlineMapCity.getVersion());
        setSize(offlineMapCity.getSize());
        setCode(offlineMapCity.getCode());
        setJianpin(offlineMapCity.getJianpin());
        setPinyin(offlineMapCity.getPinyin());
        s();
    }

    private al(Context context, int i) {
        this.a = new br(this);
        this.b = new by(this);
        this.c = new bu(this);
        this.d = new bw(this);
        this.e = new bx(this);
        this.f = new bq(this);
        this.g = new bv(this);
        this.h = new bs(-1, this);
        this.i = new bs(101, this);
        this.j = new bs(102, this);
        this.k = new bs(103, this);
        this.o = null;
        this.p = "";
        this.n = false;
        this.q = 0L;
        this.m = context;
        a(i);
    }

    public final void a(int i) {
        if (i == -1) {
            this.l = this.h;
        } else if (i == 0) {
            this.l = this.c;
        } else if (i == 1) {
            this.l = this.e;
        } else if (i == 2) {
            this.l = this.b;
        } else if (i == 3) {
            this.l = this.d;
        } else if (i == 4) {
            this.l = this.f;
        } else if (i == 6) {
            this.l = this.a;
        } else if (i == 7) {
            this.l = this.g;
        } else {
            switch (i) {
                case 101:
                    this.l = this.i;
                    break;
                case 102:
                    this.l = this.j;
                    break;
                case 103:
                    this.l = this.k;
                    break;
                default:
                    if (i < 0) {
                        this.l = this.h;
                        break;
                    }
                    break;
            }
        }
        setState(i);
    }

    public final void a(bp bpVar) {
        this.l = bpVar;
        setState(bpVar.b());
    }

    public final bp c() {
        return this.l;
    }

    public final void d() {
        am amVarA = am.a(this.m);
        if (amVarA != null) {
            amVarA.c(this);
        }
    }

    public final void e() {
        am amVarA = am.a(this.m);
        if (amVarA != null) {
            amVarA.e(this);
            d();
        }
    }

    public final void f() {
        new StringBuilder("CityOperation current State==>").append(c().b());
        if (this.l.equals(this.d)) {
            this.l.d();
            return;
        }
        if (this.l.equals(this.c)) {
            this.l.e();
            return;
        }
        if (this.l.equals(this.g) || this.l.equals(this.h)) {
            z();
            this.n = true;
        } else if (this.l.equals(this.j) || this.l.equals(this.i) || this.l.a(this.k)) {
            this.l.c();
        } else {
            c().h();
        }
    }

    public final void g() {
        this.l.e();
    }

    public final void h() {
        this.l.a(this.k.b());
    }

    public final void i() {
        this.l.a();
        if (this.n) {
            this.l.h();
        }
        this.n = false;
    }

    public final void j() {
        this.l.equals(this.f);
        this.l.f();
    }

    private void z() {
        am amVarA = am.a(this.m);
        if (amVarA != null) {
            amVarA.a(this);
        }
    }

    public final void k() {
        am amVarA = am.a(this.m);
        if (amVarA != null) {
            amVarA.b(this);
        }
    }

    public final void l() {
        am amVarA = am.a(this.m);
        if (amVarA != null) {
            amVarA.d(this);
        }
    }

    @Override // com.amap.api.mapcore.util.bm
    public final void m() {
        this.q = 0L;
        this.l.equals(this.b);
        this.l.c();
    }

    @Override // com.amap.api.mapcore.util.bm
    public final void a(long j, long j2) {
        int i = (int) ((j2 * 100) / j);
        if (i != getcompleteCode()) {
            setCompleteCode(i);
            d();
        }
    }

    @Override // com.amap.api.mapcore.util.bm
    public final void n() {
        this.l.equals(this.c);
        this.l.g();
    }

    /* compiled from: CityObject.java */
    /* renamed from: com.amap.api.mapcore.util.al$3, reason: invalid class name */
    static /* synthetic */ class AnonymousClass3 {
        static final /* synthetic */ int[] a;

        static {
            int[] iArr = new int[bm.a.values().length];
            a = iArr;
            try {
                iArr[bm.a.amap_exception.ordinal()] = 1;
            } catch (NoSuchFieldError unused) {
            }
            try {
                a[bm.a.file_io_exception.ordinal()] = 2;
            } catch (NoSuchFieldError unused2) {
            }
            try {
                a[bm.a.network_exception.ordinal()] = 3;
            } catch (NoSuchFieldError unused3) {
            }
        }
    }

    @Override // com.amap.api.mapcore.util.bm
    public final void a(bm.a aVar) {
        int iB;
        int i = AnonymousClass3.a[aVar.ordinal()];
        if (i == 1) {
            iB = this.j.b();
        } else if (i == 2) {
            iB = this.k.b();
        } else {
            iB = i != 3 ? 6 : this.i.b();
        }
        if (this.l.equals(this.c) || this.l.equals(this.b)) {
            this.l.a(iB);
        }
    }

    @Override // com.amap.api.mapcore.util.bm
    public final void o() {
        e();
    }

    @Override // com.amap.api.mapcore.util.be
    public final void p() {
        this.q = 0L;
        setCompleteCode(0);
        this.l.equals(this.e);
        this.l.c();
    }

    @Override // com.amap.api.mapcore.util.be
    public final void q() {
        this.l.equals(this.e);
        this.l.a(this.h.b());
    }

    @Override // com.amap.api.mapcore.util.be
    public final void a(long j) {
        long jCurrentTimeMillis = System.currentTimeMillis();
        if (jCurrentTimeMillis - this.q > 500) {
            int i = (int) j;
            if (i > getcompleteCode()) {
                setCompleteCode(i);
                d();
            }
            this.q = jCurrentTimeMillis;
        }
    }

    @Override // com.amap.api.mapcore.util.be
    public final void b(String str) throws IOException {
        this.l.equals(this.e);
        this.p = str;
        String strA = A();
        String strB = B();
        if (TextUtils.isEmpty(strA) || TextUtils.isEmpty(strB)) {
            q();
            return;
        }
        File file = new File(strB + "/");
        File file2 = new File(dl.a(this.m) + File.separator + "map/");
        File file3 = new File(dl.a(this.m));
        if (file3.exists() || file3.mkdir()) {
            if (file2.exists() || file2.mkdir()) {
                a(file, file2, strA);
            }
        }
    }

    @Override // com.amap.api.mapcore.util.be
    public final void r() {
        e();
    }

    protected final void s() {
        String str = am.a;
        String strB = bj.b(getUrl());
        if (strB != null) {
            this.o = str + strB + ".zip.tmp";
        } else {
            this.o = str + getPinyin() + ".zip.tmp";
        }
    }

    private String A() {
        if (TextUtils.isEmpty(this.o)) {
            return null;
        }
        String str = this.o;
        return str.substring(0, str.lastIndexOf(FileUtils.FILE_EXTENSION_SEPARATOR));
    }

    private String B() {
        if (TextUtils.isEmpty(this.o)) {
            return null;
        }
        String strA = A();
        return strA.substring(0, strA.lastIndexOf(46));
    }

    private void a(final File file, File file2, final String str) throws IOException {
        new bd().a(file, file2, -1L, bj.a(file), new bd.a() { // from class: com.amap.api.mapcore.util.al.1
            @Override // com.amap.api.mapcore.util.bd.a
            public final void a(float f) {
                int i = (int) ((f * 0.39d) + 60.0d);
                if (i - al.this.getcompleteCode() <= 0 || System.currentTimeMillis() - al.this.q <= 1000) {
                    return;
                }
                al.this.setCompleteCode(i);
                al.this.q = System.currentTimeMillis();
            }

            @Override // com.amap.api.mapcore.util.bd.a
            public final void a() {
                try {
                    if (new File(str).delete()) {
                        bj.b(file);
                        al.this.setCompleteCode(100);
                        al.this.l.g();
                    }
                } catch (Exception unused) {
                    al.this.l.a(al.this.k.b());
                }
            }

            @Override // com.amap.api.mapcore.util.bd.a
            public final void b() {
                al.this.l.a(al.this.k.b());
            }
        });
    }

    private boolean C() {
        bj.a();
        getSize();
        getcompleteCode();
        getSize();
        return false;
    }

    public final aw t() {
        setState(this.l.b());
        aw awVar = new aw(this, this.m);
        awVar.a(a());
        new StringBuilder("vMapFileNames: ").append(a());
        return awVar;
    }

    @Override // com.amap.api.maps.offlinemap.OfflineMapCity, com.amap.api.maps.offlinemap.City, android.os.Parcelable
    public final void writeToParcel(Parcel parcel, int i) {
        super.writeToParcel(parcel, i);
        parcel.writeString(this.p);
    }

    public al(Parcel parcel) {
        super(parcel);
        this.a = new br(this);
        this.b = new by(this);
        this.c = new bu(this);
        this.d = new bw(this);
        this.e = new bx(this);
        this.f = new bq(this);
        this.g = new bv(this);
        this.h = new bs(-1, this);
        this.i = new bs(101, this);
        this.j = new bs(102, this);
        this.k = new bs(103, this);
        this.o = null;
        this.p = "";
        this.n = false;
        this.q = 0L;
        this.p = parcel.readString();
    }

    @Override // com.amap.api.mapcore.util.bl
    public final boolean u() {
        return C();
    }

    @Override // com.amap.api.mapcore.util.bl
    public final String v() {
        StringBuffer stringBuffer = new StringBuffer();
        String strB = bj.b(getUrl());
        if (strB != null) {
            stringBuffer.append(strB);
        } else {
            stringBuffer.append(getPinyin());
        }
        stringBuffer.append(".zip");
        return stringBuffer.toString();
    }

    @Override // com.amap.api.mapcore.util.bl
    public final String w() {
        return getAdcode();
    }

    @Override // com.amap.api.mapcore.util.bf
    public final String x() {
        return A();
    }

    @Override // com.amap.api.mapcore.util.bf
    public final String y() {
        return B();
    }

    public final bp b(int i) {
        switch (i) {
            case 101:
                return this.i;
            case 102:
                return this.j;
            case 103:
                return this.k;
            default:
                return this.h;
        }
    }
}
