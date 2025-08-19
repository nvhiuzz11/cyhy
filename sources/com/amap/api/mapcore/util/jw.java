package com.amap.api.mapcore.util;

import android.content.Context;
import android.os.Build;
import android.telephony.CellIdentityCdma;
import android.telephony.CellIdentityGsm;
import android.telephony.CellIdentityLte;
import android.telephony.CellIdentityWcdma;
import android.telephony.CellInfo;
import android.telephony.CellInfoCdma;
import android.telephony.CellInfoGsm;
import android.telephony.CellInfoLte;
import android.telephony.CellInfoNr;
import android.telephony.CellInfoWcdma;
import android.telephony.CellLocation;
import android.telephony.NeighboringCellInfo;
import android.telephony.PhoneStateListener;
import android.telephony.ServiceState;
import android.telephony.SignalStrength;
import android.telephony.TelephonyManager;
import android.telephony.cdma.CdmaCellLocation;
import android.telephony.gsm.GsmCellLocation;
import android.text.TextUtils;
import com.lzy.okgo.OkGo;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

/* compiled from: CgiManager.java */
/* loaded from: classes.dex */
public final class jw {
    private static int r = 0;
    private static boolean v = false;
    TelephonyManager d;
    CellLocation f;
    private Context l;
    private ju p;
    private Object q;
    private TelephonyManager.CellInfoCallback t;
    private jt w;
    int a = 0;
    ArrayList<jv> b = new ArrayList<>();
    ArrayList<jn> c = new ArrayList<>();
    private String m = null;
    private ArrayList<jv> n = new ArrayList<>();
    private int o = -113;
    long e = 0;
    private long s = 0;
    boolean g = false;
    PhoneStateListener h = null;
    private boolean u = false;
    String i = null;
    boolean j = false;
    StringBuilder k = null;
    private boolean x = false;
    private Object y = new Object();

    /* compiled from: CgiManager.java */
    class a extends TelephonyManager.CellInfoCallback {
        a() {
        }

        @Override // android.telephony.TelephonyManager.CellInfoCallback
        public final void onCellInfo(List<CellInfo> list) {
            try {
                jw.d(jw.this);
                CellLocation cellLocationA = jw.this.a(list);
                if (cellLocationA != null) {
                    jw.this.f = cellLocationA;
                    jw.this.g = true;
                    jw.this.s();
                    jw.this.s = ix.b();
                }
                jw.this.q();
            } catch (SecurityException e) {
                jw.this.i = e.getMessage();
            } catch (Throwable th) {
                it.a(th, "Cgi", "cellInfo");
            }
        }
    }

    /* compiled from: CgiManager.java */
    class b extends PhoneStateListener {
        b() {
        }

        @Override // android.telephony.PhoneStateListener
        public final void onCellInfoChanged(List<CellInfo> list) {
            try {
                if (jw.this.w != null) {
                    jw.this.w.a();
                }
            } catch (Throwable unused) {
            }
        }

        @Override // android.telephony.PhoneStateListener
        public final void onCellLocationChanged(CellLocation cellLocation) {
            try {
                if (jw.this.a(cellLocation)) {
                    jw.this.f = cellLocation;
                    jw.this.g = true;
                    jw.this.s();
                    jw.this.s = ix.b();
                    jw.this.q();
                }
            } catch (Throwable unused) {
            }
        }

        @Override // android.telephony.PhoneStateListener
        public final void onServiceStateChanged(ServiceState serviceState) {
            try {
                int state = serviceState.getState();
                if (state == 0) {
                    jw.this.b();
                } else {
                    if (state != 1) {
                        return;
                    }
                    jw.this.i();
                }
            } catch (Throwable unused) {
            }
        }

        @Override // android.telephony.PhoneStateListener
        public final void onSignalStrengthChanged(int i) {
            int iA = -113;
            try {
                int i2 = jw.this.a;
                if (i2 == 1 || i2 == 2) {
                    iA = ix.a(i);
                }
                jw.this.b(iA);
            } catch (Throwable unused) {
            }
        }

        @Override // android.telephony.PhoneStateListener
        public final void onSignalStrengthsChanged(SignalStrength signalStrength) {
            if (signalStrength == null) {
                return;
            }
            int iA = -113;
            try {
                int i = jw.this.a;
                if (i == 1) {
                    iA = ix.a(signalStrength.getGsmSignalStrength());
                } else if (i == 2) {
                    iA = signalStrength.getCdmaDbm();
                }
                jw.this.b(iA);
                if (jw.this.w != null) {
                    jw.this.w.a();
                }
            } catch (Throwable unused) {
            }
        }
    }

    public jw(Context context) {
        this.d = null;
        this.p = null;
        this.l = context;
        if (this.d == null) {
            this.d = (TelephonyManager) ix.a(context, "phone");
        }
        k();
        this.p = new ju();
    }

    private CellLocation a(Object obj, String str, Object... objArr) {
        CellLocation cellLocation;
        if (obj == null) {
            return null;
        }
        try {
            Object objA = iv.a(obj, str, objArr);
            cellLocation = objA != null ? (CellLocation) objA : null;
        } catch (Throwable unused) {
        }
        if (b(cellLocation)) {
            return cellLocation;
        }
        return null;
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Multi-variable type inference failed */
    public synchronized CellLocation a(List<CellInfo> list) {
        CdmaCellLocation cdmaCellLocation;
        CdmaCellLocation cdmaCellLocation2;
        CdmaCellLocation cdmaCellLocation3 = null;
        if (list != null) {
            if (!list.isEmpty()) {
                jv jvVarA = null;
                for (int i = 0; i < list.size(); i++) {
                    CellInfo cellInfo = list.get(i);
                    if (cellInfo != null) {
                        try {
                            jvVarA = a(cellInfo);
                            if (jvVarA != null) {
                                break;
                            }
                        } catch (Throwable unused) {
                            continue;
                        }
                    }
                }
                if (jvVarA != null) {
                    try {
                        if (jvVarA.l == 2) {
                            cdmaCellLocation = new CdmaCellLocation();
                            try {
                                cdmaCellLocation.setCellLocationData(jvVarA.j, jvVarA.f, jvVarA.g, jvVarA.h, jvVarA.i);
                            } catch (Throwable unused2) {
                            }
                        } else {
                            GsmCellLocation gsmCellLocation = new GsmCellLocation();
                            try {
                                gsmCellLocation.setLacAndCid(jvVarA.c, jvVarA.d);
                                cdmaCellLocation2 = gsmCellLocation;
                            } catch (Throwable unused3) {
                                cdmaCellLocation3 = gsmCellLocation;
                                cdmaCellLocation = null;
                            }
                        }
                    } catch (Throwable unused4) {
                        cdmaCellLocation = cdmaCellLocation3;
                    }
                    CdmaCellLocation cdmaCellLocation4 = cdmaCellLocation3;
                    cdmaCellLocation3 = cdmaCellLocation;
                    cdmaCellLocation2 = cdmaCellLocation4;
                } else {
                    cdmaCellLocation2 = null;
                }
                return cdmaCellLocation3 == null ? cdmaCellLocation2 : cdmaCellLocation3;
            }
        }
        return null;
    }

    private static jv a(int i, boolean z, int i2, int i3, int i4, int i5, int i6) {
        jv jvVar = new jv(i, z);
        jvVar.a = i2;
        jvVar.b = i3;
        jvVar.c = i4;
        jvVar.d = i5;
        jvVar.k = i6;
        return jvVar;
    }

    private jv a(CellInfo cellInfo) {
        boolean zIsRegistered = cellInfo.isRegistered();
        if (cellInfo instanceof CellInfoCdma) {
            return a((CellInfoCdma) cellInfo, zIsRegistered);
        }
        if (cellInfo instanceof CellInfoGsm) {
            return a((CellInfoGsm) cellInfo, zIsRegistered);
        }
        if (cellInfo instanceof CellInfoWcdma) {
            return a((CellInfoWcdma) cellInfo, zIsRegistered);
        }
        if (cellInfo instanceof CellInfoLte) {
            return a((CellInfoLte) cellInfo, zIsRegistered);
        }
        if (Build.VERSION.SDK_INT < 29 || !(cellInfo instanceof CellInfoNr)) {
            return null;
        }
        return a((CellInfoNr) cellInfo, zIsRegistered);
    }

    private jv a(CellInfoCdma cellInfoCdma, boolean z) {
        int i;
        if (cellInfoCdma != null && cellInfoCdma.getCellIdentity() != null) {
            CellIdentityCdma cellIdentity = cellInfoCdma.getCellIdentity();
            if (cellIdentity.getSystemId() > 0 && cellIdentity.getNetworkId() >= 0 && cellIdentity.getBasestationId() >= 0) {
                CellIdentityCdma cellIdentity2 = cellInfoCdma.getCellIdentity();
                String[] strArrA = ix.a(this.d);
                int i2 = 0;
                try {
                    i = Integer.parseInt(strArrA[0]);
                    try {
                        i2 = Integer.parseInt(strArrA[1]);
                    } catch (Throwable unused) {
                    }
                } catch (Throwable unused2) {
                    i = 0;
                }
                jv jvVarA = a(2, z, i, i2, 0, 0, cellInfoCdma.getCellSignalStrength().getCdmaDbm());
                jvVarA.h = cellIdentity2.getSystemId();
                jvVarA.i = cellIdentity2.getNetworkId();
                jvVarA.j = cellIdentity2.getBasestationId();
                jvVarA.f = cellIdentity2.getLatitude();
                jvVarA.g = cellIdentity2.getLongitude();
                return jvVarA;
            }
        }
        return null;
    }

    private static jv a(CellInfoGsm cellInfoGsm, boolean z) {
        if (cellInfoGsm != null && cellInfoGsm.getCellIdentity() != null) {
            CellIdentityGsm cellIdentity = cellInfoGsm.getCellIdentity();
            if (c(cellIdentity.getLac()) && d(cellIdentity.getCid())) {
                jv jvVarA = a(1, z, cellIdentity.getMcc(), cellIdentity.getMnc(), cellIdentity.getLac(), cellIdentity.getCid(), cellInfoGsm.getCellSignalStrength().getDbm());
                jvVarA.p = cellInfoGsm.getCellIdentity().getBsic();
                jvVarA.q = cellInfoGsm.getCellIdentity().getArfcn();
                jvVarA.r = cellInfoGsm.getCellSignalStrength().getTimingAdvance();
                return jvVarA;
            }
        }
        return null;
    }

    private static jv a(CellInfoLte cellInfoLte, boolean z) {
        if (cellInfoLte != null && cellInfoLte.getCellIdentity() != null) {
            CellIdentityLte cellIdentity = cellInfoLte.getCellIdentity();
            if (c(cellIdentity.getTac()) && d(cellIdentity.getCi())) {
                jv jvVarA = a(3, z, cellIdentity.getMcc(), cellIdentity.getMnc(), cellIdentity.getTac(), cellIdentity.getCi(), cellInfoLte.getCellSignalStrength().getDbm());
                jvVarA.p = cellIdentity.getPci();
                jvVarA.q = cellIdentity.getEarfcn();
                jvVarA.r = cellInfoLte.getCellSignalStrength().getTimingAdvance();
                return jvVarA;
            }
        }
        return null;
    }

    /* JADX WARN: Removed duplicated region for block: B:26:0x006e  */
    /* JADX WARN: Removed duplicated region for block: B:27:0x0071  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    private static com.amap.api.mapcore.util.jv a(android.telephony.CellInfoNr r14, boolean r15) {
        /*
            if (r14 == 0) goto L87
            android.telephony.CellIdentity r0 = r14.getCellIdentity()
            if (r0 != 0) goto La
            goto L87
        La:
            android.telephony.CellIdentity r0 = r14.getCellIdentity()
            android.telephony.CellIdentityNr r0 = (android.telephony.CellIdentityNr) r0
            int r1 = r0.getTac()
            r2 = 2147483647(0x7fffffff, float:NaN)
            r3 = 0
            if (r1 != r2) goto L31
            java.lang.String r2 = android.os.Build.MANUFACTURER
            java.lang.String r4 = "HUAWEI"
            boolean r2 = r4.equals(r2)
            if (r2 == 0) goto L31
            java.lang.String r2 = "getHwTac"
            java.lang.Object[] r4 = new java.lang.Object[r3]     // Catch: java.lang.Throwable -> L2d
            int r1 = com.amap.api.mapcore.util.iv.b(r0, r2, r4)     // Catch: java.lang.Throwable -> L2d
            goto L31
        L2d:
            r2 = move-exception
            r2.printStackTrace()
        L31:
            long r4 = r0.getNci()
            java.lang.String r2 = r0.getMccString()     // Catch: java.lang.Throwable -> L48
            int r2 = java.lang.Integer.parseInt(r2)     // Catch: java.lang.Throwable -> L48
            java.lang.String r6 = r0.getMncString()     // Catch: java.lang.Throwable -> L46
            int r3 = java.lang.Integer.parseInt(r6)     // Catch: java.lang.Throwable -> L46
            goto L4d
        L46:
            r6 = move-exception
            goto L4a
        L48:
            r6 = move-exception
            r2 = r3
        L4a:
            r6.printStackTrace()
        L4d:
            r9 = r2
            r10 = r3
            android.telephony.CellSignalStrength r14 = r14.getCellSignalStrength()
            android.telephony.CellSignalStrengthNr r14 = (android.telephony.CellSignalStrengthNr) r14
            int r13 = r14.getSsRsrp()
            r7 = 5
            int r11 = r0.getTac()
            r12 = 0
            r8 = r15
            com.amap.api.mapcore.util.jv r14 = a(r7, r8, r9, r10, r11, r12, r13)
            r14.e = r4
            r15 = 16777215(0xffffff, float:2.3509886E-38)
            r2 = 65535(0xffff, float:9.1834E-41)
            if (r1 <= r15) goto L71
            r14.c = r2
            goto L7a
        L71:
            if (r1 <= r2) goto L78
            r14.c = r2
            r14.r = r1
            goto L7a
        L78:
            r14.c = r1
        L7a:
            int r15 = r0.getPci()
            r14.p = r15
            int r15 = r0.getNrarfcn()
            r14.q = r15
            return r14
        L87:
            r14 = 0
            return r14
        */
        throw new UnsupportedOperationException("Method not decompiled: com.amap.api.mapcore.util.jw.a(android.telephony.CellInfoNr, boolean):com.amap.api.mapcore.util.jv");
    }

    private static jv a(CellInfoWcdma cellInfoWcdma, boolean z) {
        if (cellInfoWcdma != null && cellInfoWcdma.getCellIdentity() != null) {
            CellIdentityWcdma cellIdentity = cellInfoWcdma.getCellIdentity();
            if (c(cellIdentity.getLac()) && d(cellIdentity.getCid())) {
                jv jvVarA = a(4, z, cellIdentity.getMcc(), cellIdentity.getMnc(), cellIdentity.getLac(), cellIdentity.getCid(), cellInfoWcdma.getCellSignalStrength().getDbm());
                jvVarA.p = cellIdentity.getPsc();
                jvVarA.q = cellInfoWcdma.getCellIdentity().getUarfcn();
                return jvVarA;
            }
        }
        return null;
    }

    private jv a(CellLocation cellLocation, String[] strArr) {
        GsmCellLocation gsmCellLocation = (GsmCellLocation) cellLocation;
        jv jvVar = new jv(1, true);
        jvVar.a = ix.d(strArr[0]);
        jvVar.b = ix.d(strArr[1]);
        jvVar.c = gsmCellLocation.getLac();
        jvVar.d = gsmCellLocation.getCid();
        jvVar.k = this.o;
        return jvVar;
    }

    private static jv a(NeighboringCellInfo neighboringCellInfo, String[] strArr) {
        try {
            jv jvVar = new jv(1, false);
            jvVar.a = Integer.parseInt(strArr[0]);
            jvVar.b = Integer.parseInt(strArr[1]);
            jvVar.c = iv.b(neighboringCellInfo, "getLac", new Object[0]);
            jvVar.d = neighboringCellInfo.getCid();
            jvVar.k = ix.a(neighboringCellInfo.getRssi());
            return jvVar;
        } catch (Throwable th) {
            it.a(th, "CgiManager", "getGsm");
            return null;
        }
    }

    public static boolean a(int i) {
        return i > 0 && i <= 15;
    }

    private static boolean a(int i, int i2) {
        return (i == -1 || i == 0 || i > 65535 || i2 == -1 || i2 == 0 || i2 == 65535 || i2 >= 268435455) ? false : true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public synchronized void b(int i) {
        ArrayList<jv> arrayList;
        if (i == -113) {
            this.o = -113;
            return;
        }
        this.o = i;
        int i2 = this.a;
        if ((i2 == 1 || i2 == 2) && (arrayList = this.b) != null && !arrayList.isEmpty()) {
            try {
                this.b.get(0).k = this.o;
            } catch (Throwable unused) {
            }
        }
    }

    private synchronized void b(CellLocation cellLocation, String[] strArr) {
        jv jvVarA;
        if (cellLocation != null) {
            if (this.d != null) {
                this.b.clear();
                if (b(cellLocation)) {
                    this.a = 1;
                    this.b.add(a(cellLocation, strArr));
                    if (Build.VERSION.SDK_INT <= 28) {
                        List<NeighboringCellInfo> list = (List) iv.a(this.d, "getNeighboringCellInfo", new Object[0]);
                        if (list != null && !list.isEmpty()) {
                            for (NeighboringCellInfo neighboringCellInfo : list) {
                                if (neighboringCellInfo != null && a(neighboringCellInfo.getLac(), neighboringCellInfo.getCid()) && (jvVarA = a(neighboringCellInfo, strArr)) != null && !this.b.contains(jvVarA)) {
                                    this.b.add(jvVarA);
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private boolean b(CellLocation cellLocation) {
        boolean zA = a(cellLocation);
        if (!zA) {
            this.a = 0;
        }
        return zA;
    }

    private int c(CellLocation cellLocation) {
        if (this.j || cellLocation == null) {
            return 0;
        }
        if (cellLocation instanceof GsmCellLocation) {
            return 1;
        }
        try {
            Class.forName("android.telephony.cdma.CdmaCellLocation");
            return 2;
        } catch (Throwable th) {
            it.a(th, "Utils", "getCellLocT");
            return 0;
        }
    }

    private void c(CellLocation cellLocation, String[] strArr) {
        boolean z;
        GsmCellLocation gsmCellLocation;
        if (cellLocation == null) {
            return;
        }
        this.b.clear();
        try {
            boolean z2 = true;
            if (this.q != null) {
                try {
                    Field declaredField = cellLocation.getClass().getDeclaredField("mGsmCellLoc");
                    if (!declaredField.isAccessible()) {
                        declaredField.setAccessible(true);
                    }
                    gsmCellLocation = (GsmCellLocation) declaredField.get(cellLocation);
                } catch (Throwable unused) {
                }
                if (gsmCellLocation == null || !b(gsmCellLocation)) {
                    z = false;
                } else {
                    b(gsmCellLocation, strArr);
                    z = true;
                }
                if (z) {
                    return;
                }
            }
            if (b(cellLocation)) {
                this.a = 2;
                jv jvVar = new jv(2, true);
                jvVar.a = Integer.parseInt(strArr[0]);
                jvVar.b = Integer.parseInt(strArr[1]);
                jvVar.h = iv.b(cellLocation, "getSystemId", new Object[0]);
                jvVar.i = iv.b(cellLocation, "getNetworkId", new Object[0]);
                jvVar.j = iv.b(cellLocation, "getBaseStationId", new Object[0]);
                jvVar.k = this.o;
                jvVar.f = iv.b(cellLocation, "getBaseStationLatitude", new Object[0]);
                jvVar.g = iv.b(cellLocation, "getBaseStationLongitude", new Object[0]);
                if (jvVar.f != jvVar.g || jvVar.f <= 0) {
                    z2 = false;
                }
                if (jvVar.f < 0 || jvVar.g < 0 || jvVar.f == Integer.MAX_VALUE || jvVar.g == Integer.MAX_VALUE || z2) {
                    jvVar.f = 0;
                    jvVar.g = 0;
                }
                if (this.b.contains(jvVar)) {
                    return;
                }
                this.b.add(jvVar);
            }
        } catch (Throwable th) {
            it.a(th, "CgiManager", "hdlCdmaLocChange");
        }
    }

    private static boolean c(int i) {
        return (i == -1 || i == 0 || i > 65535) ? false : true;
    }

    private static boolean d(int i) {
        return (i == -1 || i == 0 || i == 65535 || i >= 268435455) ? false : true;
    }

    static /* synthetic */ boolean d(jw jwVar) {
        jwVar.u = true;
        return true;
    }

    private void k() {
        Object objA;
        TelephonyManager telephonyManager = this.d;
        if (telephonyManager == null) {
            return;
        }
        try {
            this.a = c(telephonyManager.getCellLocation());
        } catch (SecurityException e) {
            this.i = e.getMessage();
        } catch (Throwable th) {
            this.i = null;
            it.a(th, "CgiManager", "CgiManager");
            this.a = 0;
        }
        try {
            int i = r;
            if (i != 1) {
                objA = ix.a(i != 2 ? this.l : this.l, "phone2");
            } else {
                objA = ix.a(this.l, "phone_msim");
            }
            this.q = objA;
        } catch (Throwable unused) {
        }
        gd.d().submit(new Runnable() { // from class: com.amap.api.mapcore.util.jw.1
            @Override // java.lang.Runnable
            public final void run() {
                synchronized (jw.this.y) {
                    if (!jw.this.x) {
                        jw.this.l();
                    }
                }
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void l() {
        int iB;
        this.h = new b();
        try {
            iB = iv.b("android.telephony.PhoneStateListener", "LISTEN_SIGNAL_STRENGTHS");
        } catch (Throwable unused) {
            iB = 0;
        }
        if (iB == 0) {
            try {
                this.d.listen(this.h, 16);
            } catch (Throwable unused2) {
            }
        } else {
            try {
                this.d.listen(this.h, iB | 16);
            } catch (Throwable unused3) {
            }
        }
    }

    private CellLocation m() {
        TelephonyManager telephonyManager = this.d;
        if (telephonyManager != null) {
            try {
                CellLocation cellLocation = telephonyManager.getCellLocation();
                this.i = null;
                if (b(cellLocation)) {
                    this.f = cellLocation;
                    return cellLocation;
                }
            } catch (SecurityException e) {
                this.i = e.getMessage();
            } catch (Throwable th) {
                this.i = null;
                it.a(th, "CgiManager", "getCellLocation");
            }
        }
        return null;
    }

    private boolean n() {
        return !this.j && ix.b() - this.e >= 10000;
    }

    private void o() {
        i();
    }

    private synchronized void p() {
        int iF = f();
        if (iF != 1) {
            if (iF == 2 && this.b.isEmpty()) {
                this.a = 0;
            }
        } else if (this.b.isEmpty()) {
            this.a = 0;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void q() {
        ArrayList<jv> arrayList = this.n;
        if (arrayList != null && arrayList.size() > 0) {
            this.a |= 4;
        }
        TelephonyManager telephonyManager = this.d;
        if (telephonyManager != null) {
            String networkOperator = telephonyManager.getNetworkOperator();
            this.m = networkOperator;
            if (TextUtils.isEmpty(networkOperator)) {
                return;
            }
            this.a |= 8;
        }
    }

    private synchronized void r() {
        if (!this.j && this.d != null) {
            if (Build.VERSION.SDK_INT >= 29 && this.l.getApplicationInfo().targetSdkVersion >= 29) {
                if (this.t == null) {
                    this.t = new a();
                }
                this.d.requestCellInfoUpdate(gd.d(), this.t);
            }
            CellLocation cellLocationT = t();
            if (!b(cellLocationT)) {
                cellLocationT = u();
            }
            if (b(cellLocationT)) {
                this.f = cellLocationT;
                this.s = ix.b();
            } else if (ix.b() - this.s > OkGo.DEFAULT_MILLISECONDS) {
                this.f = null;
                this.b.clear();
                this.n.clear();
            }
        }
        this.g = true;
        if (b(this.f)) {
            s();
        }
        try {
            if (ix.c() >= 18) {
                w();
            }
        } catch (Throwable unused) {
        }
        TelephonyManager telephonyManager = this.d;
        if (telephonyManager != null) {
            String networkOperator = telephonyManager.getNetworkOperator();
            this.m = networkOperator;
            if (!TextUtils.isEmpty(networkOperator)) {
                this.a |= 8;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public synchronized void s() {
        String[] strArrA = ix.a(this.d);
        int iC = c(this.f);
        if (iC == 1) {
            b(this.f, strArrA);
        } else {
            if (iC == 2) {
                c(this.f, strArrA);
            }
        }
    }

    private CellLocation t() {
        TelephonyManager telephonyManager = this.d;
        CellLocation cellLocationA = null;
        if (telephonyManager == null) {
            return null;
        }
        if (ix.c() >= 18) {
            try {
                cellLocationA = a(telephonyManager.getAllCellInfo());
            } catch (SecurityException e) {
                this.i = e.getMessage();
            }
        }
        if (cellLocationA != null) {
            return cellLocationA;
        }
        CellLocation cellLocationM = m();
        if (b(cellLocationM)) {
            return cellLocationM;
        }
        CellLocation cellLocationA2 = a(telephonyManager, "getCellLocationExt", 1);
        return cellLocationA2 != null ? cellLocationA2 : a(telephonyManager, "getCellLocationGemini", 1);
    }

    private CellLocation u() {
        if (!v) {
            v = true;
        }
        Object obj = this.q;
        CellLocation cellLocationA = null;
        if (obj == null) {
            return null;
        }
        try {
            Class<?> clsV = v();
            if (clsV.isInstance(obj)) {
                Object objCast = clsV.cast(obj);
                CellLocation cellLocationA2 = a(objCast, "getCellLocation", new Object[0]);
                if (cellLocationA2 != null) {
                    return cellLocationA2;
                }
                CellLocation cellLocationA3 = a(objCast, "getCellLocation", 1);
                if (cellLocationA3 != null) {
                    return cellLocationA3;
                }
                CellLocation cellLocationA4 = a(objCast, "getCellLocationGemini", 1);
                if (cellLocationA4 != null) {
                    return cellLocationA4;
                }
                cellLocationA = a(objCast, "getAllCellInfo", 1);
                if (cellLocationA != null) {
                    return cellLocationA;
                }
            }
        } catch (Throwable th) {
            it.a(th, "CgiManager", "getSim2Cgi");
        }
        return cellLocationA;
    }

    private static Class<?> v() {
        ClassLoader systemClassLoader = ClassLoader.getSystemClassLoader();
        int i = r;
        try {
            return systemClassLoader.loadClass(i != 0 ? i != 1 ? i != 2 ? null : "android.telephony.TelephonyManager2" : "android.telephony.MSimTelephonyManager" : "android.telephony.TelephonyManager");
        } catch (Throwable th) {
            it.a(th, "CgiManager", "getSim2TmClass");
            return null;
        }
    }

    /* JADX WARN: Removed duplicated region for block: B:18:0x0027  */
    /* JADX WARN: Removed duplicated region for block: B:21:0x002d  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    private void w() {
        /*
            r11 = this;
            android.telephony.TelephonyManager r0 = r11.d
            if (r0 != 0) goto L5
            return
        L5:
            java.util.ArrayList<com.amap.api.mapcore.util.jv> r1 = r11.n
            com.amap.api.mapcore.util.ju r2 = r11.p
            r3 = 0
            java.util.List r0 = r0.getAllCellInfo()     // Catch: java.lang.SecurityException -> L13
            r11.i = r3     // Catch: java.lang.SecurityException -> L11
            goto L1d
        L11:
            r3 = move-exception
            goto L17
        L13:
            r0 = move-exception
            r10 = r3
            r3 = r0
            r0 = r10
        L17:
            java.lang.String r3 = r3.getMessage()
            r11.i = r3
        L1d:
            if (r0 == 0) goto L51
            int r3 = r0.size()
            if (r3 == 0) goto L51
            if (r1 == 0) goto L2a
            r1.clear()
        L2a:
            r4 = 0
        L2b:
            if (r4 >= r3) goto L51
            java.lang.Object r5 = r0.get(r4)
            android.telephony.CellInfo r5 = (android.telephony.CellInfo) r5
            if (r5 == 0) goto L4e
            com.amap.api.mapcore.util.jv r5 = r11.a(r5)     // Catch: java.lang.Throwable -> L4e
            if (r5 != 0) goto L3c
            goto L4e
        L3c:
            r6 = 65535(0xffff, double:3.23786E-319)
            long r8 = r2.a(r5)     // Catch: java.lang.Throwable -> L4e
            long r6 = java.lang.Math.min(r6, r8)     // Catch: java.lang.Throwable -> L4e
            int r6 = (int) r6     // Catch: java.lang.Throwable -> L4e
            short r6 = (short) r6     // Catch: java.lang.Throwable -> L4e
            r5.m = r6     // Catch: java.lang.Throwable -> L4e
            r1.add(r5)     // Catch: java.lang.Throwable -> L4e
        L4e:
            int r4 = r4 + 1
            goto L2b
        L51:
            if (r1 == 0) goto L62
            int r0 = r1.size()
            if (r0 <= 0) goto L62
            int r0 = r11.a
            r0 = r0 | 4
            r11.a = r0
            r2.a(r1)
        L62:
            return
        */
        throw new UnsupportedOperationException("Method not decompiled: com.amap.api.mapcore.util.jw.w():void");
    }

    /* JADX WARN: Multi-variable type inference failed */
    public final List<jn> a() {
        jo joVar;
        jp jpVar;
        ArrayList arrayList = new ArrayList();
        List<CellInfo> allCellInfo = this.d.getAllCellInfo();
        if (Build.VERSION.SDK_INT >= 17 && allCellInfo != null) {
            for (CellInfo cellInfo : allCellInfo) {
                if (cellInfo instanceof CellInfoCdma) {
                    CellInfoCdma cellInfoCdma = (CellInfoCdma) cellInfo;
                    CellIdentityCdma cellIdentity = cellInfoCdma.getCellIdentity();
                    jo joVar2 = new jo(cellInfo.isRegistered(), true);
                    joVar2.m = cellIdentity.getLatitude();
                    joVar2.n = cellIdentity.getLongitude();
                    joVar2.j = cellIdentity.getSystemId();
                    joVar2.k = cellIdentity.getNetworkId();
                    joVar2.l = cellIdentity.getBasestationId();
                    joVar2.d = cellInfoCdma.getCellSignalStrength().getAsuLevel();
                    joVar2.c = cellInfoCdma.getCellSignalStrength().getCdmaDbm();
                    joVar = joVar2;
                } else {
                    if (cellInfo instanceof CellInfoGsm) {
                        CellInfoGsm cellInfoGsm = (CellInfoGsm) cellInfo;
                        CellIdentityGsm cellIdentity2 = cellInfoGsm.getCellIdentity();
                        jp jpVar2 = new jp(cellInfo.isRegistered(), true);
                        jpVar2.a = String.valueOf(cellIdentity2.getMcc());
                        jpVar2.b = String.valueOf(cellIdentity2.getMnc());
                        jpVar2.j = cellIdentity2.getLac();
                        jpVar2.k = cellIdentity2.getCid();
                        jpVar2.c = cellInfoGsm.getCellSignalStrength().getDbm();
                        jpVar2.d = cellInfoGsm.getCellSignalStrength().getAsuLevel();
                        jpVar = jpVar2;
                        if (Build.VERSION.SDK_INT >= 24) {
                            jpVar2.m = cellIdentity2.getArfcn();
                            jpVar2.n = cellIdentity2.getBsic();
                            jpVar = jpVar2;
                        }
                    } else if (cellInfo instanceof CellInfoLte) {
                        CellInfoLte cellInfoLte = (CellInfoLte) cellInfo;
                        CellIdentityLte cellIdentity3 = cellInfoLte.getCellIdentity();
                        jq jqVar = new jq(cellInfo.isRegistered());
                        jqVar.a = String.valueOf(cellIdentity3.getMcc());
                        jqVar.b = String.valueOf(cellIdentity3.getMnc());
                        jqVar.l = cellIdentity3.getPci();
                        jqVar.d = cellInfoLte.getCellSignalStrength().getAsuLevel();
                        jqVar.k = cellIdentity3.getCi();
                        jqVar.j = cellIdentity3.getTac();
                        jqVar.n = cellInfoLte.getCellSignalStrength().getTimingAdvance();
                        jqVar.c = cellInfoLte.getCellSignalStrength().getDbm();
                        joVar = jqVar;
                        if (Build.VERSION.SDK_INT >= 24) {
                            jqVar.m = cellIdentity3.getEarfcn();
                            joVar = jqVar;
                        }
                    } else if (Build.VERSION.SDK_INT >= 18 && (cellInfo instanceof CellInfoWcdma)) {
                        CellInfoWcdma cellInfoWcdma = (CellInfoWcdma) cellInfo;
                        CellIdentityWcdma cellIdentity4 = cellInfoWcdma.getCellIdentity();
                        jr jrVar = new jr(cellInfo.isRegistered(), true);
                        jrVar.a = String.valueOf(cellIdentity4.getMcc());
                        jrVar.b = String.valueOf(cellIdentity4.getMnc());
                        jrVar.j = cellIdentity4.getLac();
                        jrVar.k = cellIdentity4.getCid();
                        jrVar.l = cellIdentity4.getPsc();
                        jrVar.d = cellInfoWcdma.getCellSignalStrength().getAsuLevel();
                        jrVar.c = cellInfoWcdma.getCellSignalStrength().getDbm();
                        jpVar = jrVar;
                        if (Build.VERSION.SDK_INT >= 24) {
                            jrVar.m = cellIdentity4.getUarfcn();
                            jpVar = jrVar;
                        }
                    }
                    arrayList.add(jpVar);
                }
                arrayList.add(joVar);
            }
        }
        return arrayList;
    }

    final boolean a(CellLocation cellLocation) {
        String str;
        boolean z = false;
        if (cellLocation == null) {
            return false;
        }
        int iC = c(cellLocation);
        if (iC == 1) {
            try {
                GsmCellLocation gsmCellLocation = (GsmCellLocation) cellLocation;
                return a(gsmCellLocation.getLac(), gsmCellLocation.getCid());
            } catch (Throwable th) {
                th = th;
                str = "cgiUseful Cgi.I_GSM_T";
            }
        } else {
            if (iC != 2) {
                return true;
            }
            try {
                if (iv.b(cellLocation, "getSystemId", new Object[0]) > 0 && iv.b(cellLocation, "getNetworkId", new Object[0]) >= 0) {
                    if (iv.b(cellLocation, "getBaseStationId", new Object[0]) >= 0) {
                        z = true;
                    }
                }
                return z;
            } catch (Throwable th2) {
                th = th2;
                str = "cgiUseful Cgi.I_CDMA_T";
            }
        }
        it.a(th, "CgiManager", str);
        return true;
    }

    public final synchronized void b() {
        try {
            this.j = ix.a(this.l);
            if (n() || this.b.isEmpty()) {
                r();
                this.e = ix.b();
            }
            if (this.j) {
                o();
            } else {
                p();
            }
            q();
        } catch (SecurityException e) {
            this.i = e.getMessage();
        } catch (Throwable th) {
            it.a(th, "CgiManager", com.alipay.sdk.m.x.d.w);
        }
    }

    public final synchronized ArrayList<jv> c() {
        return this.b;
    }

    public final ArrayList<jv> d() {
        return this.n;
    }

    public final int e() {
        return this.a;
    }

    public final int f() {
        return this.a & 3;
    }

    public final TelephonyManager g() {
        return this.d;
    }

    public final void h() {
        PhoneStateListener phoneStateListener;
        this.p.a();
        this.s = 0L;
        synchronized (this.y) {
            this.x = true;
        }
        TelephonyManager telephonyManager = this.d;
        if (telephonyManager != null && (phoneStateListener = this.h) != null) {
            try {
                telephonyManager.listen(phoneStateListener, 0);
            } catch (Throwable th) {
                it.a(th, "CgiManager", "destroy");
            }
        }
        this.h = null;
        this.o = -113;
        this.d = null;
        this.q = null;
    }

    final synchronized void i() {
        this.i = null;
        this.f = null;
        this.a = 0;
        this.b.clear();
        this.n.clear();
    }

    public final String j() {
        return this.m;
    }
}
