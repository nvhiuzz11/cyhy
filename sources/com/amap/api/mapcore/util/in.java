package com.amap.api.mapcore.util;

import android.content.ContentResolver;
import android.content.Context;
import android.net.ConnectivityManager;
import android.net.wifi.ScanResult;
import android.net.wifi.WifiInfo;
import android.net.wifi.WifiManager;
import android.os.Build;
import android.os.SystemClock;
import android.text.TextUtils;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.TreeMap;

/* compiled from: WifiManagerWrapper.java */
/* loaded from: classes.dex */
public final class in {
    static long d;
    static long e;
    static long f;
    public static long g;
    static long h;
    public static HashMap<String, Long> s = new HashMap<>(36);
    public static long t = 0;
    static int u = 0;
    public static long w = 0;
    WifiManager a;
    Context i;
    ArrayList<ScanResult> b = new ArrayList<>();
    ArrayList<js> c = new ArrayList<>();
    boolean j = false;
    StringBuilder k = null;
    boolean l = true;
    boolean m = true;
    boolean n = true;
    private volatile WifiInfo y = null;
    String o = null;
    TreeMap<Integer, ScanResult> p = null;
    public boolean q = true;
    public boolean r = false;
    ConnectivityManager v = null;
    private long z = 30000;
    volatile boolean x = false;

    public in(Context context, WifiManager wifiManager) {
        this.a = wifiManager;
        this.i = context;
    }

    private static boolean a(int i) {
        int iCalculateSignalLevel = 20;
        try {
            iCalculateSignalLevel = WifiManager.calculateSignalLevel(i, 20);
        } catch (ArithmeticException e2) {
            it.a(e2, "Aps", "wifiSigFine");
        }
        return iCalculateSignalLevel > 0;
    }

    public static boolean a(WifiInfo wifiInfo) {
        return (wifiInfo == null || TextUtils.isEmpty(wifiInfo.getSSID()) || !ix.a(wifiInfo.getBSSID())) ? false : true;
    }

    private void d(boolean z) {
        String strValueOf;
        ArrayList<ScanResult> arrayList = this.b;
        if (arrayList == null || arrayList.isEmpty()) {
            return;
        }
        if (ix.b() - g > 3600000) {
            b();
        }
        if (this.p == null) {
            this.p = new TreeMap<>(Collections.reverseOrder());
        }
        this.p.clear();
        if (this.r && z) {
            try {
                this.c.clear();
            } catch (Throwable unused) {
            }
        }
        int size = this.b.size();
        for (int i = 0; i < size; i++) {
            ScanResult scanResult = this.b.get(i);
            if (ix.a(scanResult != null ? scanResult.BSSID : "") && (size <= 20 || a(scanResult.level))) {
                if (this.r && z) {
                    try {
                        js jsVar = new js(false);
                        jsVar.b = scanResult.SSID;
                        jsVar.d = scanResult.frequency;
                        jsVar.e = scanResult.timestamp;
                        jsVar.a = js.a(scanResult.BSSID);
                        jsVar.c = (short) scanResult.level;
                        if (Build.VERSION.SDK_INT >= 17) {
                            jsVar.g = (short) ((SystemClock.elapsedRealtime() - (scanResult.timestamp / 1000)) / 1000);
                            if (jsVar.g < 0) {
                                jsVar.g = (short) 0;
                            }
                        }
                        jsVar.f = System.currentTimeMillis();
                        this.c.add(jsVar);
                    } catch (Throwable unused2) {
                    }
                }
                if (!TextUtils.isEmpty(scanResult.SSID)) {
                    strValueOf = "<unknown ssid>".equals(scanResult.SSID) ? "unkwn" : String.valueOf(i);
                    this.p.put(Integer.valueOf((scanResult.level * 25) + i), scanResult);
                }
                scanResult.SSID = strValueOf;
                this.p.put(Integer.valueOf((scanResult.level * 25) + i), scanResult);
            }
        }
        this.b.clear();
        Iterator<ScanResult> it = this.p.values().iterator();
        while (it.hasNext()) {
            this.b.add(it.next());
        }
        this.p.clear();
    }

    private void e(boolean z) {
        this.l = z;
        this.m = true;
        this.n = true;
        this.z = 30000L;
    }

    public static String i() {
        return String.valueOf(ix.b() - g);
    }

    private List<ScanResult> j() {
        long jB;
        WifiManager wifiManager = this.a;
        if (wifiManager != null) {
            try {
                List<ScanResult> scanResults = wifiManager.getScanResults();
                if (Build.VERSION.SDK_INT >= 17) {
                    HashMap<String, Long> map = new HashMap<>(36);
                    if (scanResults != null) {
                        for (ScanResult scanResult : scanResults) {
                            map.put(scanResult.BSSID, Long.valueOf(scanResult.timestamp));
                        }
                    }
                    if (s.isEmpty() || !s.equals(map)) {
                        s = map;
                        jB = ix.b();
                    }
                    this.o = null;
                    return scanResults;
                }
                jB = ix.b();
                t = jB;
                this.o = null;
                return scanResults;
            } catch (SecurityException e2) {
                this.o = e2.getMessage();
            } catch (Throwable th) {
                this.o = null;
                it.a(th, "WifiManagerWrapper", "getScanResults");
            }
        }
        return null;
    }

    private WifiInfo k() {
        try {
            WifiManager wifiManager = this.a;
            if (wifiManager != null) {
                return wifiManager.getConnectionInfo();
            }
            return null;
        } catch (Throwable th) {
            it.a(th, "WifiManagerWrapper", "getConnectionInfo");
            return null;
        }
    }

    private int l() {
        WifiManager wifiManager = this.a;
        if (wifiManager != null) {
            return wifiManager.getWifiState();
        }
        return 4;
    }

    private boolean m() {
        long jB = ix.b() - d;
        if (jB < 4900) {
            return false;
        }
        if (n() && jB < 9900) {
            return false;
        }
        if (u > 1) {
            long jB2 = this.z;
            if (jB2 == 30000) {
                jB2 = is.b() != -1 ? is.b() : 30000L;
            }
            if (Build.VERSION.SDK_INT >= 28 && jB < jB2) {
                return false;
            }
        }
        if (this.a == null) {
            return false;
        }
        d = ix.b();
        int i = u;
        if (i < 2) {
            u = i + 1;
        }
        return this.a.startScan();
    }

    private boolean n() {
        if (this.v == null) {
            this.v = (ConnectivityManager) ix.a(this.i, "connectivity");
        }
        return a(this.v);
    }

    private boolean o() {
        if (this.a == null) {
            return false;
        }
        return ix.c(this.i);
    }

    private void p() {
        if (t()) {
            long jB = ix.b();
            if (jB - e >= 10000) {
                this.b.clear();
                h = g;
            }
            q();
            if (jB - e >= 10000) {
                for (int i = 20; i > 0 && g == h; i--) {
                    try {
                        Thread.sleep(150L);
                    } catch (Throwable unused) {
                    }
                }
            }
        }
    }

    private void q() {
        if (t()) {
            try {
                if (m()) {
                    f = ix.b();
                }
            } catch (Throwable th) {
                it.a(th, "WifiManager", "wifiScan");
            }
        }
    }

    private void r() {
        if (h != g) {
            List<ScanResult> listJ = null;
            try {
                listJ = j();
            } catch (Throwable th) {
                it.a(th, "WifiManager", "updateScanResult");
            }
            h = g;
            if (listJ == null) {
                this.b.clear();
            } else {
                this.b.clear();
                this.b.addAll(listJ);
            }
        }
    }

    private void s() {
        int iL;
        try {
            if (this.a == null) {
                return;
            }
            try {
                iL = l();
            } catch (Throwable th) {
                it.a(th, "WifiManager", "onReceive part");
                iL = 4;
            }
            if (this.b == null) {
                this.b = new ArrayList<>();
            }
            if (iL == 0 || iL == 1 || iL == 4) {
                b();
            }
        } catch (Throwable unused) {
        }
    }

    private boolean t() {
        boolean zO = o();
        this.q = zO;
        if (zO && this.l) {
            if (f == 0) {
                return true;
            }
            if (ix.b() - f >= 4900 && ix.b() - g >= 1500) {
                ix.b();
                return true;
            }
        }
        return false;
    }

    public final ArrayList<ScanResult> a() {
        if (this.b == null) {
            return null;
        }
        ArrayList<ScanResult> arrayList = new ArrayList<>();
        if (!this.b.isEmpty()) {
            arrayList.addAll(this.b);
        }
        return arrayList;
    }

    public final void a(boolean z) {
        Context context = this.i;
        if (!is.a() || !this.n || this.a == null || context == null || !z || ix.c() <= 17) {
            return;
        }
        ContentResolver contentResolver = context.getContentResolver();
        try {
            if (((Integer) iv.a("android.provider.Settings$Global", "getInt", new Object[]{contentResolver, "wifi_scan_always_enabled"}, (Class<?>[]) new Class[]{ContentResolver.class, String.class})).intValue() == 0) {
                iv.a("android.provider.Settings$Global", "putInt", new Object[]{contentResolver, "wifi_scan_always_enabled", 1}, (Class<?>[]) new Class[]{ContentResolver.class, String.class, Integer.TYPE});
            }
        } catch (Throwable th) {
            it.a(th, "WifiManagerWrapper", "enableWifiAlwaysScan");
        }
    }

    public final boolean a(ConnectivityManager connectivityManager) {
        WifiManager wifiManager = this.a;
        if (wifiManager == null) {
            return false;
        }
        try {
            if (ix.a(connectivityManager.getActiveNetworkInfo()) == 1) {
                return a(wifiManager.getConnectionInfo());
            }
            return false;
        } catch (Throwable th) {
            it.a(th, "WifiManagerWrapper", "wifiAccess");
            return false;
        }
    }

    public final void b() {
        this.y = null;
        this.b.clear();
    }

    public final void b(boolean z) {
        if (z) {
            p();
        } else {
            q();
        }
        boolean z2 = false;
        if (this.x) {
            this.x = false;
            s();
        }
        r();
        if (ix.b() - g > 20000) {
            this.b.clear();
        }
        e = ix.b();
        if (this.b.isEmpty()) {
            g = ix.b();
            List<ScanResult> listJ = j();
            if (listJ != null) {
                this.b.addAll(listJ);
                z2 = true;
            }
        }
        d(z2);
    }

    public final void c() {
        if (this.a != null && ix.b() - g > 4900) {
            g = ix.b();
        }
    }

    public final void c(boolean z) {
        e(z);
    }

    public final void d() {
        if (this.a == null) {
            return;
        }
        this.x = true;
    }

    public final boolean e() {
        return this.q;
    }

    public final WifiInfo f() {
        this.y = k();
        return this.y;
    }

    public final boolean g() {
        return this.j;
    }

    public final void h() {
        b();
        this.b.clear();
    }
}
