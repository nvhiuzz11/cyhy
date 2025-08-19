package com.amap.api.mapcore.util;

import android.content.Context;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Build;
import android.os.SystemClock;
import android.text.TextUtils;
import com.amap.api.mapcore.util.hf;
import com.amap.api.mapcore.util.hi;
import com.lzy.okgo.OkGo;
import java.net.Inet4Address;
import java.net.Inet6Address;
import java.net.InetAddress;
import java.net.InterfaceAddress;
import java.net.NetworkInterface;
import java.net.URLDecoder;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.Map;
import java.util.Queue;
import java.util.Vector;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import org.json.JSONObject;

/* compiled from: AuthConfigManager.java */
/* loaded from: classes.dex */
public final class ew {
    private static volatile boolean C = false;
    public static int a = -1;
    public static String b = "";
    public static Context c = null;
    private static String k = "6";
    private static String l = "4";
    private static String m = "9";
    private static String n = "8";
    private static volatile boolean o = true;
    private static Vector<d> p = new Vector<>();
    private static Map<String, Integer> q = new HashMap();
    private static String r = null;
    private static long s = 0;
    public static volatile boolean d = false;
    private static volatile ConcurrentHashMap<String, Long> t = new ConcurrentHashMap<>(8);
    private static volatile ConcurrentHashMap<String, Long> u = new ConcurrentHashMap<>(8);
    private static volatile ConcurrentHashMap<String, c> v = new ConcurrentHashMap<>(8);
    private static boolean w = false;
    public static int e = 5000;
    public static boolean f = true;
    public static boolean g = false;
    private static int x = 3;
    public static boolean h = true;
    public static boolean i = false;
    private static int y = 3;
    public static boolean j = false;
    private static ConcurrentHashMap<String, Boolean> z = new ConcurrentHashMap<>();
    private static ConcurrentHashMap<String, Boolean> A = new ConcurrentHashMap<>();
    private static ArrayList<hf.a> B = new ArrayList<>();
    private static Queue<hf.c> D = new LinkedList();

    /* compiled from: AuthConfigManager.java */
    public static class e {
        public static boolean a = true;
        public static boolean b = false;
        public static boolean c = true;
        public static int d = 0;
        public static boolean e = false;
        public static int f;
    }

    public static void a(Context context, String str) {
        ev.a(context, str);
    }

    /* compiled from: AuthConfigManager.java */
    public static class a {

        @Deprecated
        public JSONObject a;

        @Deprecated
        public JSONObject b;
        public String c;
        public int d = -1;
        public long e = 0;
        public JSONObject f;
        public C0033a g;
        public b h;
        private boolean i;

        /* compiled from: AuthConfigManager.java */
        /* renamed from: com.amap.api.mapcore.util.ew$a$a, reason: collision with other inner class name */
        public static class C0033a {
            public boolean a;
            public boolean b;
            public JSONObject c;
        }

        /* compiled from: AuthConfigManager.java */
        public static class b {
            public boolean a;
        }
    }

    public static boolean a(String str, boolean z2) {
        try {
            if (TextUtils.isEmpty(str)) {
                return z2;
            }
            String[] strArrSplit = URLDecoder.decode(str).split("/");
            return strArrSplit[strArrSplit.length - 1].charAt(4) % 2 == 1;
        } catch (Throwable unused) {
            return z2;
        }
    }

    public static a a(Context context, fh fhVar, String str, Map<String, String> map) {
        return b(context, fhVar, str, map);
    }

    private static a b(Context context, fh fhVar, String str, Map<String, String> map) {
        return a(context, fhVar, str, map, null, null, null);
    }

    public static a a(Context context, fh fhVar, String str, String str2, String str3, String str4) {
        return a(context, fhVar, str, null, str2, str3, str4);
    }

    public static void a(Context context) {
        if (context != null) {
            c = context.getApplicationContext();
        }
    }

    /* JADX WARN: Removed duplicated region for block: B:100:0x01cf A[RETURN] */
    /* JADX WARN: Removed duplicated region for block: B:101:0x01d0  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    private static com.amap.api.mapcore.util.ew.a a(android.content.Context r23, com.amap.api.mapcore.util.fh r24, java.lang.String r25, java.util.Map<java.lang.String, java.lang.String> r26, java.lang.String r27, java.lang.String r28, java.lang.String r29) {
        /*
            Method dump skipped, instructions count: 661
            To view this dump change 'Code comments level' option to 'DEBUG'
        */
        throw new UnsupportedOperationException("Method not decompiled: com.amap.api.mapcore.util.ew.a(android.content.Context, com.amap.api.mapcore.util.fh, java.lang.String, java.util.Map, java.lang.String, java.lang.String, java.lang.String):com.amap.api.mapcore.util.ew$a");
    }

    /* JADX WARN: Removed duplicated region for block: B:100:0x0236  */
    /* JADX WARN: Removed duplicated region for block: B:123:0x02d9  */
    /* JADX WARN: Removed duplicated region for block: B:148:0x02fb A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:150:0x02e3 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:156:0x0244 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:169:? A[RETURN, SYNTHETIC] */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    private static void a(android.content.Context r20, com.amap.api.mapcore.util.fh r21, java.lang.String r22, com.amap.api.mapcore.util.ew.a r23, org.json.JSONObject r24) throws org.json.JSONException {
        /*
            Method dump skipped, instructions count: 817
            To view this dump change 'Code comments level' option to 'DEBUG'
        */
        throw new UnsupportedOperationException("Method not decompiled: com.amap.api.mapcore.util.ew.a(android.content.Context, com.amap.api.mapcore.util.fh, java.lang.String, com.amap.api.mapcore.util.ew$a, org.json.JSONObject):void");
    }

    private static void a(Context context, fh fhVar, Throwable th) {
        a(context, fhVar, th.getMessage());
    }

    public static void a(String str, boolean z2, boolean z3, boolean z4) {
        if (TextUtils.isEmpty(str) || c == null) {
            return;
        }
        HashMap map = new HashMap();
        map.put("url", str);
        map.put("downLevel", String.valueOf(z2));
        map.put("ant", ez.n(c) == 0 ? "0" : "1");
        if (z4) {
            map.put("type", z2 ? m : n);
        } else {
            map.put("type", z2 ? k : l);
        }
        map.put("status", z3 ? "0" : "1");
        String string = new JSONObject(map).toString();
        if (TextUtils.isEmpty(string)) {
            return;
        }
        try {
            hq hqVar = new hq(c, "core", "2.0", "O002");
            hqVar.a(string);
            hr.a(hqVar, c);
        } catch (eu unused) {
        }
    }

    public static void a(hf.c cVar) {
        if (cVar == null || c == null) {
            return;
        }
        HashMap map = new HashMap();
        map.put("serverip", cVar.c);
        map.put("hostname", cVar.e);
        map.put("path", cVar.d);
        map.put("csid", cVar.a);
        map.put("degrade", String.valueOf(cVar.b.a()));
        map.put("errorcode", String.valueOf(cVar.m));
        map.put("errorsubcode", String.valueOf(cVar.n));
        map.put("connecttime", String.valueOf(cVar.h));
        map.put("writetime", String.valueOf(cVar.i));
        map.put("readtime", String.valueOf(cVar.j));
        map.put("datasize", String.valueOf(cVar.l));
        map.put("totaltime", String.valueOf(cVar.f));
        String string = new JSONObject(map).toString();
        "--埋点--".concat(String.valueOf(string));
        hf.b();
        if (TextUtils.isEmpty(string)) {
            return;
        }
        try {
            hq hqVar = new hq(c, "core", "2.0", "O008");
            hqVar.a(string);
            hr.a(hqVar, c);
        } catch (eu unused) {
        }
    }

    private static void a(Context context, fh fhVar, String str) {
        HashMap map = new HashMap();
        map.put("amap_sdk_auth_fail", "1");
        map.put("amap_sdk_auth_fail_type", str);
        map.put("amap_sdk_name", fhVar.a());
        map.put("amap_sdk_version", fhVar.c());
        String string = new JSONObject(map).toString();
        if (TextUtils.isEmpty(string)) {
            return;
        }
        try {
            hq hqVar = new hq(context, "core", "2.0", "O001");
            hqVar.a(string);
            hr.a(hqVar, context);
        } catch (eu unused) {
        }
    }

    /* compiled from: AuthConfigManager.java */
    static class b extends hc {
        private String g;
        private Map<String, String> h;
        private String i;
        private String j;
        private String k;

        @Override // com.amap.api.mapcore.util.hc
        public final byte[] c() {
            return null;
        }

        @Override // com.amap.api.mapcore.util.hc
        protected final String e() {
            return "3.0";
        }

        b(Context context, fh fhVar, String str, Map<String, String> map, String str2, String str3, String str4) {
            super(context, fhVar);
            this.g = str;
            this.h = map;
            this.i = str2;
            this.j = str3;
            this.k = str4;
            setHttpProtocol(hi.c.HTTPS);
            setDegradeAbility(hi.a.FIX);
        }

        @Override // com.amap.api.mapcore.util.hi
        public final Map<String, String> getRequestHead() {
            if (TextUtils.isEmpty(this.k)) {
                return null;
            }
            HashMap map = new HashMap();
            map.put("host", this.k);
            return map;
        }

        @Override // com.amap.api.mapcore.util.hi
        public final String getURL() {
            return a("https://restsdk.amap.com/v3/iasdkauth", this.i);
        }

        @Override // com.amap.api.mapcore.util.fc, com.amap.api.mapcore.util.hi
        public final String getIPV6URL() {
            return a("https://dualstack-arestapi.amap.com/v3/iasdkauth", this.j);
        }

        private static String a(String str, String str2) {
            try {
                return !TextUtils.isEmpty(str2) ? Uri.parse(str).buildUpon().encodedAuthority(str2).build().toString() : str;
            } catch (Throwable unused) {
                return str;
            }
        }

        @Override // com.amap.api.mapcore.util.hi
        protected final String getIPDNSName() {
            if (!TextUtils.isEmpty(this.k)) {
                return this.k;
            }
            return super.getIPDNSName();
        }

        @Override // com.amap.api.mapcore.util.hc
        public final byte[] d() {
            String strR = ez.r(this.a);
            if (!TextUtils.isEmpty(strR)) {
                strR = fd.b(new StringBuilder(strR).reverse().toString());
            }
            HashMap map = new HashMap();
            map.put("authkey", TextUtils.isEmpty(this.g) ? "" : this.g);
            map.put("plattype", "android");
            map.put("product", this.b.a());
            map.put("version", this.b.b());
            map.put("output", "json");
            map.put("androidversion", new StringBuilder().append(Build.VERSION.SDK_INT).toString());
            map.put("deviceId", strR);
            map.put("manufacture", Build.MANUFACTURER);
            Map<String, String> map2 = this.h;
            if (map2 != null && !map2.isEmpty()) {
                map.putAll(this.h);
            }
            map.put("abitype", fi.a(this.a));
            map.put("ext", this.b.e());
            return fi.a(fi.a(map));
        }
    }

    public static boolean a() {
        d dVarA;
        if (c != null) {
            h();
            if (!b()) {
                return false;
            }
            if (i()) {
                return true;
            }
        }
        return o && (dVarA = a(c, "IPV6_CONFIG_NAME", "open_common")) != null && dVarA.a() < 5;
    }

    private static boolean a(InetAddress inetAddress) {
        return inetAddress.isLoopbackAddress() || inetAddress.isLinkLocalAddress() || inetAddress.isAnyLocalAddress();
    }

    private static void h() {
        try {
            Context context = c;
            if (context != null) {
                String strQ = ez.q(context);
                if (!TextUtils.isEmpty(r) && !TextUtils.isEmpty(strQ) && r.equals(strQ) && System.currentTimeMillis() - s < OkGo.DEFAULT_MILLISECONDS) {
                    return;
                }
                if (!TextUtils.isEmpty(strQ)) {
                    r = strQ;
                }
            } else if (System.currentTimeMillis() - s < 10000) {
                return;
            }
            s = System.currentTimeMillis();
            q.clear();
            Iterator it = Collections.list(NetworkInterface.getNetworkInterfaces()).iterator();
            while (it.hasNext()) {
                NetworkInterface networkInterface = (NetworkInterface) it.next();
                if (!networkInterface.getInterfaceAddresses().isEmpty()) {
                    String displayName = networkInterface.getDisplayName();
                    int i2 = 0;
                    Iterator<InterfaceAddress> it2 = networkInterface.getInterfaceAddresses().iterator();
                    while (it2.hasNext()) {
                        InetAddress address = it2.next().getAddress();
                        if (address instanceof Inet6Address) {
                            if (!a((Inet6Address) address)) {
                                i2 |= 2;
                            }
                        } else if (address instanceof Inet4Address) {
                            Inet4Address inet4Address = (Inet4Address) address;
                            if (!a(inet4Address) && !inet4Address.getHostAddress().startsWith(fi.c("FMTkyLjE2OC40My4"))) {
                                i2 |= 1;
                            }
                        }
                    }
                    if (i2 != 0) {
                        if (displayName != null && displayName.startsWith("wlan")) {
                            q.put("WIFI", Integer.valueOf(i2));
                        } else if (displayName != null && displayName.startsWith("rmnet")) {
                            q.put("MOBILE", Integer.valueOf(i2));
                        }
                    }
                }
            }
        } catch (Throwable th) {
            ga.a(th, "at", "ipstack");
        }
    }

    private static boolean i() {
        Integer num;
        Context context = c;
        if (context == null) {
            return false;
        }
        String strQ = ez.q(context);
        return (TextUtils.isEmpty(strQ) || (num = q.get(strQ.toUpperCase())) == null || num.intValue() != 2) ? false : true;
    }

    public static boolean b() {
        Integer num;
        Context context = c;
        if (context == null) {
            return false;
        }
        String strQ = ez.q(context);
        return (TextUtils.isEmpty(strQ) || (num = q.get(strQ.toUpperCase())) == null || num.intValue() < 2) ? false : true;
    }

    private static void b(Context context) {
        if (context == null) {
            return;
        }
        o = gq.a(context, "open_common", "a2", true);
    }

    private static void c(Context context) {
        if (context == null) {
            return;
        }
        f = gq.a(context, "open_common", "a13", true);
        h = gq.a(context, "open_common", "a6", true);
        g = gq.a(context, "open_common", "a7", false);
        e = gq.a(context, "open_common", "a8", 5000);
        x = gq.a(context, "open_common", "a9", 3);
        i = gq.a(context, "open_common", "a10", false);
        y = gq.a(context, "open_common", "a11", 3);
        j = gq.a(context, "open_common", "a12", false);
    }

    private static void a(Context context, String str, String str2, d dVar) {
        if (dVar == null || TextUtils.isEmpty(dVar.a)) {
            return;
        }
        String strB = dVar.b();
        if (TextUtils.isEmpty(strB) || context == null) {
            return;
        }
        SharedPreferences.Editor editorA = gq.a(context, str2);
        editorA.putString(str, strB);
        gq.a(editorA);
    }

    /* compiled from: AuthConfigManager.java */
    public static class d {
        private String a;
        private String b;
        private AtomicInteger c;

        public d(String str, String str2, int i) {
            this.a = str;
            this.b = str2;
            this.c = new AtomicInteger(i);
        }

        public final void a(String str) {
            this.b = str;
        }

        public final int a() {
            AtomicInteger atomicInteger = this.c;
            if (atomicInteger == null) {
                return 0;
            }
            return atomicInteger.get();
        }

        public final String b() {
            try {
                JSONObject jSONObject = new JSONObject();
                jSONObject.put("a", this.a);
                jSONObject.put("f", this.b);
                jSONObject.put(gb.g, this.c.get());
                return jSONObject.toString();
            } catch (Throwable unused) {
                return "";
            }
        }

        public static d b(String str) {
            if (TextUtils.isEmpty(str)) {
                return null;
            }
            try {
                JSONObject jSONObject = new JSONObject(str);
                return new d(jSONObject.optString("a"), jSONObject.optString("f"), jSONObject.optInt(gb.g));
            } catch (Throwable unused) {
                return null;
            }
        }
    }

    public static void d() {
        if (d) {
            return;
        }
        try {
            Context context = c;
            if (context == null) {
                return;
            }
            d = true;
            fb.a().a(context);
            b(context);
            c(context);
            e.a = gq.a(context, "open_common", "ucf", e.a);
            e.b = gq.a(context, "open_common", "fsv2", e.b);
            e.c = gq.a(context, "open_common", "usc", e.c);
            e.d = gq.a(context, "open_common", "umv", e.d);
            e.e = gq.a(context, "open_common", "ust", e.e);
            e.f = gq.a(context, "open_common", "ustv", e.f);
        } catch (Throwable unused) {
        }
    }

    /* compiled from: AuthConfigManager.java */
    private static class c {
        fh a;
        String b;

        private c() {
        }
    }

    public static synchronized boolean a(String str, long j2) {
        boolean z2 = false;
        if (TextUtils.isEmpty(str)) {
            return false;
        }
        if (j2 > c(str)) {
            long jLongValue = 0;
            if (u != null && u.containsKey(str)) {
                jLongValue = u.get(str).longValue();
            }
            if (SystemClock.elapsedRealtime() - jLongValue > 30000) {
                z2 = true;
            }
        }
        return z2;
    }

    public static synchronized void b(String str, boolean z2) {
        a(str, z2, (String) null, (String) null, (String) null);
    }

    public static synchronized void a(final String str, boolean z2, final String str2, final String str3, final String str4) {
        try {
            if (TextUtils.isEmpty(str)) {
                return;
            }
            if (u == null) {
                u = new ConcurrentHashMap<>(8);
            }
            u.put(str, Long.valueOf(SystemClock.elapsedRealtime()));
            if (v == null) {
                return;
            }
            if (v.containsKey(str)) {
                if (TextUtils.isEmpty(str)) {
                    return;
                }
                if (z2) {
                    he.a(true, str);
                }
                ii.a().a(new ij() { // from class: com.amap.api.mapcore.util.ew.1
                    @Override // com.amap.api.mapcore.util.ij
                    public final void runTask() {
                        c cVar = (c) ew.v.get(str);
                        if (cVar == null) {
                            return;
                        }
                        ew.a(ew.c, cVar.a, cVar.b, str2, str3, str4);
                    }
                });
            }
        } catch (Throwable th) {
            ga.a(th, "at", "lca");
        }
    }

    public static synchronized boolean a(String str) {
        try {
        } finally {
            return false;
        }
        if (TextUtils.isEmpty(str)) {
            return false;
        }
        if (v == null) {
            return false;
        }
        if (u == null) {
            u = new ConcurrentHashMap<>(8);
        }
        if (v.containsKey(str) && !u.containsKey(str)) {
            u.put(str, Long.valueOf(SystemClock.elapsedRealtime()));
            return true;
        }
        return false;
    }

    public static synchronized void b(String str) {
        if (u == null) {
            return;
        }
        if (u.containsKey(str)) {
            u.remove(str);
        }
    }

    public static synchronized long c(String str) {
        try {
            if (t == null) {
                t = new ConcurrentHashMap<>(8);
            }
            if (t.containsKey(str)) {
                return t.get(str).longValue();
            }
        } finally {
            return 0L;
        }
        return 0L;
    }

    private static synchronized void b(String str, long j2) {
        try {
            if (v != null && v.containsKey(str)) {
                if (t == null) {
                    t = new ConcurrentHashMap<>(8);
                }
                t.put(str, Long.valueOf(j2));
                Context context = c;
                if (context != null) {
                    SharedPreferences.Editor editorA = gq.a(context, "open_common");
                    gq.a(editorA, str, j2);
                    gq.a(editorA);
                }
            }
        } catch (Throwable th) {
            ga.a(th, "at", "ucut");
        }
    }

    private static void a(fh fhVar) {
        if (fhVar != null) {
            try {
                if (TextUtils.isEmpty(fhVar.a())) {
                    return;
                }
                String strC = fhVar.c();
                if (TextUtils.isEmpty(strC)) {
                    strC = fhVar.b();
                }
                if (TextUtils.isEmpty(strC)) {
                    return;
                }
                fx.a(fhVar.a(), strC);
            } catch (Throwable unused) {
            }
        }
    }

    private static void d(Context context) {
        try {
            if (w) {
                return;
            }
            fx.d = gq.a(context, "open_common", "a4", true);
            fx.e = gq.a(context, "open_common", "a5", true);
            w = true;
        } catch (Throwable unused) {
        }
    }

    public static void a(boolean z2, String str) {
        try {
            "--markHostNameFailed---hostname=".concat(String.valueOf(str));
            hf.b();
            if (f || z2) {
                if ((i || !z2) && !TextUtils.isEmpty(str)) {
                    if (!z2) {
                        if (z.get(str) != null) {
                            return;
                        }
                        z.put(str, Boolean.TRUE);
                        a(b(str, "a14"), "open_common");
                        return;
                    }
                    if (A.get(str) != null) {
                        return;
                    }
                    A.put(str, Boolean.TRUE);
                    a(b(str, "a15"), "open_common");
                }
            }
        } catch (Throwable unused) {
        }
    }

    private static void a(String str, String str2) {
        d dVarA = a(c, str, str2);
        String strA = fi.a(System.currentTimeMillis(), "yyyyMMdd");
        if (!strA.equals(dVarA.b)) {
            dVarA.a(strA);
            dVarA.c.set(0);
        }
        dVarA.c.incrementAndGet();
        a(c, str, str2, dVarA);
    }

    public static boolean d(String str) {
        d dVarA;
        try {
            if (TextUtils.isEmpty(str)) {
                return true;
            }
            if (!f) {
                return false;
            }
            if (!(z.get(str) == null)) {
                return false;
            }
            Context context = c;
            if (context == null || (dVarA = a(context, b(str, "a14"), "open_common")) == null) {
                return true;
            }
            return dVarA.a() < x;
        } catch (Throwable unused) {
            return true;
        }
    }

    public static boolean e(String str) {
        d dVarA;
        if (TextUtils.isEmpty(str) || !i) {
            return false;
        }
        if (!(A.get(str) == null)) {
            return false;
        }
        Context context = c;
        if (context == null || (dVarA = a(context, b(str, "a15"), "open_common")) == null) {
            return true;
        }
        return dVarA.a() < y;
    }

    private static String b(String str, String str2) {
        return str2 + "_" + fd.a(str.getBytes());
    }

    public static void b(hf.c cVar) {
        synchronized (B) {
            boolean z2 = false;
            for (int i2 = 0; i2 < B.size(); i2++) {
                hf.a aVar = B.get(i2);
                if (cVar.c.equals(aVar.b) && cVar.d.equals(aVar.e) && cVar.m == aVar.f) {
                    if (aVar.f == 1) {
                        aVar.i = ((aVar.j.get() * aVar.i) + cVar.f) / (aVar.j.get() + 1);
                    }
                    aVar.j.getAndIncrement();
                    z2 = true;
                }
            }
            if (!z2) {
                B.add(new hf.a(cVar));
            }
            hf.b();
        }
    }

    public static hf.a e() {
        if (C) {
            return null;
        }
        synchronized (B) {
            if (C) {
                return null;
            }
            Collections.sort(B);
            if (B.size() <= 0) {
                return null;
            }
            hf.a aVarClone = B.get(0).clone();
            C = true;
            return aVarClone;
        }
    }

    /* JADX WARN: Removed duplicated region for block: B:25:0x006e A[Catch: all -> 0x00a7, LOOP:0: B:23:0x0068->B:25:0x006e, LOOP_END, TryCatch #0 {, blocks: (B:9:0x000d, B:10:0x0013, B:12:0x0019, B:14:0x0029, B:16:0x0033, B:18:0x0039, B:20:0x003f, B:21:0x0046, B:22:0x005c, B:23:0x0068, B:25:0x006e, B:26:0x00a2, B:27:0x00a5), top: B:33:0x000d }] */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public static void a(boolean r4, com.amap.api.mapcore.util.hf.a r5) {
        /*
            boolean r0 = com.amap.api.mapcore.util.ew.C
            if (r0 == 0) goto Laa
            if (r5 != 0) goto L8
            goto Laa
        L8:
            java.util.ArrayList<com.amap.api.mapcore.util.hf$a> r0 = com.amap.api.mapcore.util.ew.B
            monitor-enter(r0)
            if (r4 == 0) goto L5c
            java.util.ArrayList<com.amap.api.mapcore.util.hf$a> r4 = com.amap.api.mapcore.util.ew.B     // Catch: java.lang.Throwable -> La7
            java.util.Iterator r4 = r4.iterator()     // Catch: java.lang.Throwable -> La7
        L13:
            boolean r1 = r4.hasNext()     // Catch: java.lang.Throwable -> La7
            if (r1 == 0) goto L5c
            java.lang.Object r1 = r4.next()     // Catch: java.lang.Throwable -> La7
            com.amap.api.mapcore.util.hf$a r1 = (com.amap.api.mapcore.util.hf.a) r1     // Catch: java.lang.Throwable -> La7
            java.lang.String r2 = r1.b     // Catch: java.lang.Throwable -> La7
            java.lang.String r3 = r5.b     // Catch: java.lang.Throwable -> La7
            boolean r2 = r2.equals(r3)     // Catch: java.lang.Throwable -> La7
            if (r2 == 0) goto L13
            java.lang.String r2 = r1.e     // Catch: java.lang.Throwable -> La7
            java.lang.String r3 = r5.e     // Catch: java.lang.Throwable -> La7
            boolean r2 = r2.equals(r3)     // Catch: java.lang.Throwable -> La7
            if (r2 == 0) goto L13
            int r2 = r1.f     // Catch: java.lang.Throwable -> La7
            int r3 = r5.f     // Catch: java.lang.Throwable -> La7
            if (r2 != r3) goto L13
            java.util.concurrent.atomic.AtomicInteger r2 = r1.j     // Catch: java.lang.Throwable -> La7
            java.util.concurrent.atomic.AtomicInteger r3 = r5.j     // Catch: java.lang.Throwable -> La7
            if (r2 != r3) goto L46
            r4.remove()     // Catch: java.lang.Throwable -> La7
            com.amap.api.mapcore.util.hf.b()     // Catch: java.lang.Throwable -> La7
            goto L13
        L46:
            java.util.concurrent.atomic.AtomicInteger r2 = r1.j     // Catch: java.lang.Throwable -> La7
            java.util.concurrent.atomic.AtomicInteger r1 = r1.j     // Catch: java.lang.Throwable -> La7
            int r1 = r1.get()     // Catch: java.lang.Throwable -> La7
            java.util.concurrent.atomic.AtomicInteger r3 = r5.j     // Catch: java.lang.Throwable -> La7
            int r3 = r3.get()     // Catch: java.lang.Throwable -> La7
            int r1 = r1 - r3
            r2.set(r1)     // Catch: java.lang.Throwable -> La7
            com.amap.api.mapcore.util.hf.b()     // Catch: java.lang.Throwable -> La7
            goto L13
        L5c:
            r4 = 0
            com.amap.api.mapcore.util.ew.C = r4     // Catch: java.lang.Throwable -> La7
            java.util.ArrayList<com.amap.api.mapcore.util.hf$a> r4 = com.amap.api.mapcore.util.ew.B     // Catch: java.lang.Throwable -> La7
            java.util.Iterator r4 = r4.iterator()     // Catch: java.lang.Throwable -> La7
            com.amap.api.mapcore.util.hf.b()     // Catch: java.lang.Throwable -> La7
        L68:
            boolean r5 = r4.hasNext()     // Catch: java.lang.Throwable -> La7
            if (r5 == 0) goto La2
            java.lang.Object r5 = r4.next()     // Catch: java.lang.Throwable -> La7
            com.amap.api.mapcore.util.hf$a r5 = (com.amap.api.mapcore.util.hf.a) r5     // Catch: java.lang.Throwable -> La7
            java.lang.StringBuilder r1 = new java.lang.StringBuilder     // Catch: java.lang.Throwable -> La7
            java.lang.String r2 = "----path="
            r1.<init>(r2)     // Catch: java.lang.Throwable -> La7
            java.lang.String r2 = r5.e     // Catch: java.lang.Throwable -> La7
            java.lang.StringBuilder r1 = r1.append(r2)     // Catch: java.lang.Throwable -> La7
            java.lang.String r2 = "-counts="
            java.lang.StringBuilder r1 = r1.append(r2)     // Catch: java.lang.Throwable -> La7
            java.util.concurrent.atomic.AtomicInteger r2 = r5.j     // Catch: java.lang.Throwable -> La7
            java.lang.StringBuilder r1 = r1.append(r2)     // Catch: java.lang.Throwable -> La7
            java.lang.String r2 = "-code="
            java.lang.StringBuilder r1 = r1.append(r2)     // Catch: java.lang.Throwable -> La7
            int r5 = r5.f     // Catch: java.lang.Throwable -> La7
            java.lang.StringBuilder r5 = r1.append(r5)     // Catch: java.lang.Throwable -> La7
            java.lang.String r1 = "----"
            r5.append(r1)     // Catch: java.lang.Throwable -> La7
            com.amap.api.mapcore.util.hf.b()     // Catch: java.lang.Throwable -> La7
            goto L68
        La2:
            com.amap.api.mapcore.util.hf.b()     // Catch: java.lang.Throwable -> La7
            monitor-exit(r0)     // Catch: java.lang.Throwable -> La7
            return
        La7:
            r4 = move-exception
            monitor-exit(r0)     // Catch: java.lang.Throwable -> La7
            throw r4
        Laa:
            return
        */
        throw new UnsupportedOperationException("Method not decompiled: com.amap.api.mapcore.util.ew.a(boolean, com.amap.api.mapcore.util.hf$a):void");
    }

    public static void c(hf.c cVar) {
        if (cVar != null && j) {
            synchronized (D) {
                D.offer(cVar);
                hf.b();
            }
        }
    }

    public static hf.c f() {
        synchronized (D) {
            hf.c cVarPoll = D.poll();
            if (cVarPoll != null) {
                return cVarPoll;
            }
            return null;
        }
    }

    public static void c() {
        try {
            d dVarA = a(c, "IPV6_CONFIG_NAME", "open_common");
            String strA = fi.a(System.currentTimeMillis(), "yyyyMMdd");
            if (!strA.equals(dVarA.b)) {
                dVarA.a(strA);
                dVarA.c.set(0);
            }
            dVarA.c.incrementAndGet();
            a(c, "IPV6_CONFIG_NAME", "open_common", dVarA);
        } catch (Throwable unused) {
        }
    }

    /* JADX WARN: Removed duplicated region for block: B:17:0x002f A[DONT_GENERATE] */
    /* JADX WARN: Removed duplicated region for block: B:19:0x0031  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    private static synchronized com.amap.api.mapcore.util.ew.d a(android.content.Context r6, java.lang.String r7, java.lang.String r8) {
        /*
            java.lang.Class<com.amap.api.mapcore.util.ew> r0 = com.amap.api.mapcore.util.ew.class
            monitor-enter(r0)
            boolean r1 = android.text.TextUtils.isEmpty(r7)     // Catch: java.lang.Throwable -> L6b
            r2 = 0
            r3 = 0
            if (r1 != 0) goto L2c
            r1 = r3
        Lc:
            java.util.Vector<com.amap.api.mapcore.util.ew$d> r4 = com.amap.api.mapcore.util.ew.p     // Catch: java.lang.Throwable -> L6b
            int r4 = r4.size()     // Catch: java.lang.Throwable -> L6b
            if (r1 >= r4) goto L2c
            java.util.Vector<com.amap.api.mapcore.util.ew$d> r4 = com.amap.api.mapcore.util.ew.p     // Catch: java.lang.Throwable -> L6b
            java.lang.Object r4 = r4.get(r1)     // Catch: java.lang.Throwable -> L6b
            com.amap.api.mapcore.util.ew$d r4 = (com.amap.api.mapcore.util.ew.d) r4     // Catch: java.lang.Throwable -> L6b
            if (r4 == 0) goto L29
            java.lang.String r5 = com.amap.api.mapcore.util.ew.d.c(r4)     // Catch: java.lang.Throwable -> L6b
            boolean r5 = r7.equals(r5)     // Catch: java.lang.Throwable -> L6b
            if (r5 == 0) goto L29
            goto L2d
        L29:
            int r1 = r1 + 1
            goto Lc
        L2c:
            r4 = r2
        L2d:
            if (r4 == 0) goto L31
            monitor-exit(r0)
            return r4
        L31:
            if (r6 != 0) goto L35
            monitor-exit(r0)
            return r2
        L35:
            java.lang.String r1 = ""
            java.lang.String r6 = com.amap.api.mapcore.util.gq.b(r6, r8, r7, r1)     // Catch: java.lang.Throwable -> L6b
            com.amap.api.mapcore.util.ew$d r6 = com.amap.api.mapcore.util.ew.d.b(r6)     // Catch: java.lang.Throwable -> L6b
            long r1 = java.lang.System.currentTimeMillis()     // Catch: java.lang.Throwable -> L6b
            java.lang.String r8 = "yyyyMMdd"
            java.lang.String r8 = com.amap.api.mapcore.util.fi.a(r1, r8)     // Catch: java.lang.Throwable -> L6b
            if (r6 != 0) goto L50
            com.amap.api.mapcore.util.ew$d r6 = new com.amap.api.mapcore.util.ew$d     // Catch: java.lang.Throwable -> L6b
            r6.<init>(r7, r8, r3)     // Catch: java.lang.Throwable -> L6b
        L50:
            java.lang.String r7 = com.amap.api.mapcore.util.ew.d.a(r6)     // Catch: java.lang.Throwable -> L6b
            boolean r7 = r8.equals(r7)     // Catch: java.lang.Throwable -> L6b
            if (r7 != 0) goto L64
            r6.a(r8)     // Catch: java.lang.Throwable -> L6b
            java.util.concurrent.atomic.AtomicInteger r7 = com.amap.api.mapcore.util.ew.d.b(r6)     // Catch: java.lang.Throwable -> L6b
            r7.set(r3)     // Catch: java.lang.Throwable -> L6b
        L64:
            java.util.Vector<com.amap.api.mapcore.util.ew$d> r7 = com.amap.api.mapcore.util.ew.p     // Catch: java.lang.Throwable -> L6b
            r7.add(r6)     // Catch: java.lang.Throwable -> L6b
            monitor-exit(r0)
            return r6
        L6b:
            r6 = move-exception
            monitor-exit(r0)
            throw r6
        */
        throw new UnsupportedOperationException("Method not decompiled: com.amap.api.mapcore.util.ew.a(android.content.Context, java.lang.String, java.lang.String):com.amap.api.mapcore.util.ew$d");
    }
}
