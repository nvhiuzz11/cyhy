package com.amap.api.mapcore.util;

import android.app.ActivityManager;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.ServiceConnection;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkInfo;
import android.net.NetworkRequest;
import android.net.Uri;
import android.net.wifi.WifiManager;
import android.os.Build;
import android.os.Environment;
import android.os.Looper;
import android.os.StatFs;
import android.os.storage.StorageManager;
import android.provider.Settings;
import android.support.v4.media.session.PlaybackStateCompat;
import android.telephony.TelephonyManager;
import android.text.TextUtils;
import android.util.DisplayMetrics;
import android.util.Xml;
import android.view.WindowManager;
import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.Closeable;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileReader;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.lang.reflect.Array;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.net.NetworkInterface;
import java.net.SocketException;
import java.security.MessageDigest;
import java.util.Collections;
import java.util.Map;
import java.util.UUID;
import org.xmlpull.v1.XmlPullParser;

/* compiled from: DeviceInfo.java */
/* loaded from: classes.dex */
public final class ez {
    private static String A = "";
    private static String B = "";
    private static boolean C = false;
    private static boolean D = false;
    private static String E = "";
    private static boolean F = false;
    private static boolean G = false;
    private static long H = 0;
    private static int I = 0;
    private static String J = null;
    private static String K = "";
    private static boolean L = true;
    private static boolean M = false;
    private static String N = "";
    private static boolean O = false;
    private static int P = -1;
    private static boolean Q = false;
    private static int R = -1;
    private static boolean S = false;
    private static volatile b T = null;
    static String a = "";
    static String b = "";
    static volatile boolean c = true;
    public static boolean d = false;
    static String e = "";
    static boolean f = false;
    public static a g = null;
    static int h = -1;
    static String i = "";
    static String j = "";
    private static String k = null;
    private static boolean l = false;
    private static volatile boolean m = false;
    private static String n = "";
    private static boolean o = false;
    private static boolean p = false;
    private static boolean q = false;
    private static String r = "";
    private static String s = "";
    private static boolean t = false;
    private static boolean u = false;
    private static String v = "";
    private static boolean w = false;
    private static String x = "";
    private static boolean y = false;
    private static String z = "";

    /* compiled from: DeviceInfo.java */
    public interface a {
        hi a(byte[] bArr, Map<String, String> map);

        String a();

        String a(Context context, String str);

        String a(String str, String str2, String str3, String str4);

        Map<String, String> b();
    }

    static /* synthetic */ boolean h() {
        p = true;
        return true;
    }

    public static String a() {
        return k;
    }

    public static String b() {
        try {
            if (!TextUtils.isEmpty(e)) {
                return e;
            }
            a aVar = g;
            return aVar == null ? "" : aVar.a();
        } catch (Throwable unused) {
            return "";
        }
    }

    public static void a(a aVar) {
        if (g == null) {
            g = aVar;
        }
    }

    public static a c() {
        return g;
    }

    public static String a(final Context context) {
        if (!TextUtils.isEmpty(b)) {
            return b;
        }
        if (context == null) {
            return "";
        }
        String strO = O(context);
        b = strO;
        if (!TextUtils.isEmpty(strO)) {
            return b;
        }
        if (c() == null || m) {
            return "";
        }
        m = true;
        ii.a().a(new ij() { // from class: com.amap.api.mapcore.util.ez.1
            @Override // com.amap.api.mapcore.util.ij
            public final void runTask() {
                try {
                    Map<String, String> mapB = ez.g.b();
                    String strA = ez.g.a(ez.h(context), "", "", ez.v(context));
                    if (TextUtils.isEmpty(strA)) {
                        return;
                    }
                    hb.a();
                    String strA2 = ez.g.a(context, new String(hb.b(ez.g.a(strA.getBytes(), mapB)).a));
                    if (TextUtils.isEmpty(strA2)) {
                        return;
                    }
                    ez.b = strA2;
                } catch (Throwable unused) {
                }
            }
        });
        return "";
    }

    public static String b(Context context) {
        try {
            return J(context);
        } catch (Throwable th) {
            th.printStackTrace();
            return "";
        }
    }

    public static String c(Context context) {
        if (Build.VERSION.SDK_INT >= 29) {
            return "";
        }
        try {
            String strV = v(context);
            if (strV != null && strV.length() >= 5) {
                return strV.substring(3, 5);
            }
            return "";
        } catch (Throwable th) {
            th.printStackTrace();
            return "";
        }
    }

    public static int d(Context context) {
        try {
            return M(context);
        } catch (Throwable th) {
            th.printStackTrace();
            return -1;
        }
    }

    public static int e(Context context) {
        try {
            return K(context);
        } catch (Throwable th) {
            th.printStackTrace();
            return -1;
        }
    }

    public static String f(Context context) {
        try {
            return I(context);
        } catch (Throwable th) {
            th.printStackTrace();
            return "";
        }
    }

    private static String z(Context context) {
        try {
            String strB = gq.b(context, "Alvin2", "UTDID2", "");
            return TextUtils.isEmpty(strB) ? gq.b(context, "Alvin2", "UTDID", "") : strB;
        } catch (Throwable unused) {
            return "";
        }
    }

    private static String A(Context context) {
        FileInputStream fileInputStream = null;
        try {
            if (fi.a(context, "android.permission.READ_EXTERNAL_STORAGE") && "mounted".equals(Environment.getExternalStorageState())) {
                File file = new File(Environment.getExternalStorageDirectory().getAbsolutePath() + "/.UTSystemConfig/Global/Alvin2.xml");
                XmlPullParser xmlPullParserNewPullParser = Xml.newPullParser();
                FileInputStream fileInputStream2 = new FileInputStream(file);
                try {
                    xmlPullParserNewPullParser.setInput(fileInputStream2, "utf-8");
                    boolean z2 = false;
                    for (int eventType = xmlPullParserNewPullParser.getEventType(); 1 != eventType; eventType = xmlPullParserNewPullParser.next()) {
                        if (eventType != 2) {
                            if (eventType == 3) {
                                z2 = false;
                            } else if (eventType == 4 && z2) {
                                String text = xmlPullParserNewPullParser.getText();
                                try {
                                    fileInputStream2.close();
                                } catch (Throwable unused) {
                                }
                                return text;
                            }
                        } else if (xmlPullParserNewPullParser.getAttributeCount() > 0) {
                            int attributeCount = xmlPullParserNewPullParser.getAttributeCount();
                            for (int i2 = 0; i2 < attributeCount; i2++) {
                                String attributeValue = xmlPullParserNewPullParser.getAttributeValue(i2);
                                if ("UTDID2".equals(attributeValue) || "UTDID".equals(attributeValue)) {
                                    z2 = true;
                                }
                            }
                        }
                    }
                    fileInputStream = fileInputStream2;
                } catch (Throwable unused2) {
                    fileInputStream = fileInputStream2;
                    if (fileInputStream == null) {
                        return "";
                    }
                    fileInputStream.close();
                    return "";
                }
            }
            if (fileInputStream == null) {
                return "";
            }
        } catch (Throwable unused3) {
        }
        try {
            fileInputStream.close();
            return "";
        } catch (Throwable unused4) {
            return "";
        }
    }

    /* compiled from: DeviceInfo.java */
    static class c implements ServiceConnection {
        private static String a;
        private Context b;
        private int c;

        @Override // android.content.ServiceConnection
        public final void onServiceDisconnected(ComponentName componentName) {
        }

        c(Context context, int i) {
            this.b = context;
            this.c = i;
        }

        /* JADX WARN: Removed duplicated region for block: B:15:0x0050 A[Catch: all -> 0x0064, TRY_LEAVE, TryCatch #0 {all -> 0x0064, blocks: (B:3:0x0008, B:15:0x0050, B:10:0x0017, B:11:0x003a, B:12:0x0044), top: B:25:0x0008 }] */
        @Override // android.content.ServiceConnection
        /*
            Code decompiled incorrectly, please refer to instructions dump.
            To view partially-correct code enable 'Show inconsistent code' option in preferences
        */
        public final void onServiceConnected(android.content.ComponentName r6, android.os.IBinder r7) {
            /*
                r5 = this;
                android.os.Parcel r6 = android.os.Parcel.obtain()
                android.os.Parcel r0 = android.os.Parcel.obtain()
                int r1 = r5.c     // Catch: java.lang.Throwable -> L64
                r2 = 2
                r3 = 0
                r4 = 1
                if (r1 == r2) goto L44
                r2 = 4
                if (r1 == r2) goto L3a
                r2 = 5
                if (r1 == r2) goto L17
                r1 = r3
                goto L4e
            L17:
                java.lang.String r1 = "KY29tLmhleXRhcC5vcGVuaWQuSU9wZW5JRA"
                java.lang.String r1 = com.amap.api.mapcore.util.fi.c(r1)     // Catch: java.lang.Throwable -> L64
                r6.writeInterfaceToken(r1)     // Catch: java.lang.Throwable -> L64
                android.content.Context r1 = r5.b     // Catch: java.lang.Throwable -> L64
                java.lang.String r1 = r1.getPackageName()     // Catch: java.lang.Throwable -> L64
                r6.writeString(r1)     // Catch: java.lang.Throwable -> L64
                java.lang.String r1 = r5.a()     // Catch: java.lang.Throwable -> L64
                r6.writeString(r1)     // Catch: java.lang.Throwable -> L64
                java.lang.String r1 = "IT1VJRA"
                java.lang.String r1 = com.amap.api.mapcore.util.fi.c(r1)     // Catch: java.lang.Throwable -> L64
                r6.writeString(r1)     // Catch: java.lang.Throwable -> L64
                goto L4d
            L3a:
                java.lang.String r1 = "UY29tLnNhbXN1bmcuYW5kcm9pZC5kZXZpY2VpZHNlcnZpY2UuSURldmljZUlkU2VydmljZQ"
                java.lang.String r1 = com.amap.api.mapcore.util.fi.c(r1)     // Catch: java.lang.Throwable -> L64
                r6.writeInterfaceToken(r1)     // Catch: java.lang.Throwable -> L64
                goto L4d
            L44:
                java.lang.String r1 = "UY29tLnVvZGlzLm9wZW5kZXZpY2UuYWlkbC5PcGVuRGV2aWNlSWRlbnRpZmllclNlcnZpY2U"
                java.lang.String r1 = com.amap.api.mapcore.util.fi.c(r1)     // Catch: java.lang.Throwable -> L64
                r6.writeInterfaceToken(r1)     // Catch: java.lang.Throwable -> L64
            L4d:
                r1 = r4
            L4e:
                if (r1 == 0) goto L5d
                r7.transact(r4, r6, r0, r3)     // Catch: java.lang.Throwable -> L64
                r0.readException()     // Catch: java.lang.Throwable -> L64
                java.lang.String r7 = r0.readString()     // Catch: java.lang.Throwable -> L64
                com.amap.api.mapcore.util.ez.a(r7)     // Catch: java.lang.Throwable -> L64
            L5d:
                r0.recycle()
                r6.recycle()
                return
            L64:
                r7 = move-exception
                java.lang.String r1 = "oac"
                int r2 = r5.c     // Catch: java.lang.Throwable -> L77
                java.lang.String r2 = java.lang.String.valueOf(r2)     // Catch: java.lang.Throwable -> L77
                com.amap.api.mapcore.util.ga.a(r7, r1, r2)     // Catch: java.lang.Throwable -> L77
                r0.recycle()
                r6.recycle()
                return
            L77:
                r7 = move-exception
                r0.recycle()
                r6.recycle()
                throw r7
            */
            throw new UnsupportedOperationException("Method not decompiled: com.amap.api.mapcore.util.ez.c.onServiceConnected(android.content.ComponentName, android.os.IBinder):void");
        }

        private String a() {
            try {
                if (!TextUtils.isEmpty(a)) {
                    return a;
                }
                byte[] bArrDigest = MessageDigest.getInstance(fi.c("IU0hBMQ")).digest(this.b.getPackageManager().getPackageInfo(this.b.getPackageName(), 64).signatures[0].toByteArray());
                StringBuffer stringBuffer = new StringBuffer();
                for (byte b : bArrDigest) {
                    stringBuffer.append(Integer.toHexString((b & 255) | 256).substring(1, 3));
                }
                String string = stringBuffer.toString();
                if (!TextUtils.isEmpty(string)) {
                    a = string;
                }
                return string;
            } catch (Throwable unused) {
                return "";
            }
        }
    }

    private static String a(Context context, int i2) {
        try {
            Intent intent = new Intent();
            if (i2 == 2) {
                intent.setAction(fi.c("WY29tLnVvZGlzLm9wZW5kZXZpY2UuT1BFTklEU19TRVJWSUNF"));
                intent.setPackage(fi.c("UY29tLmh1YXdlaS5od2lk"));
            } else if (i2 == 4) {
                intent.setClassName(fi.c("WY29tLnNhbXN1bmcuYW5kcm9pZC5kZXZpY2VpZHNlcnZpY2U"), fi.c("QY29tLnNhbXN1bmcuYW5kcm9pZC5kZXZpY2VpZHNlcnZpY2UuRGV2aWNlSWRTZXJ2aWNl"));
            } else if (i2 == 5) {
                intent.setClassName(fi.c("YY29tLmhleXRhcC5vcGVuaWQ"), fi.c("SY29tLmhleXRhcC5vcGVuaWQuSWRlbnRpZnlTZXJ2aWNl"));
                intent.setAction(fi.c("EYWN0aW9uLmNvbS5oZXl0YXAub3BlbmlkLk9QRU5fSURfU0VSVklDRQ"));
            } else {
                o = true;
                return n;
            }
            c cVar = new c(context, i2);
            if (context.bindService(intent, cVar, 1)) {
                int i3 = 0;
                while (i3 < 100 && TextUtils.isEmpty(n)) {
                    i3++;
                    Thread.sleep(15L);
                }
                context.unbindService(cVar);
            }
            return n;
        } catch (Throwable th) {
            ga.a(th, "oa", String.valueOf(i2));
            o = true;
            return n;
        }
    }

    private static String B(Context context) {
        try {
            Class<?> cls = Class.forName(fi.c("WY29tLmFuZHJvaWQuaWQuaW1wbC5JZFByb3ZpZGVySW1wbA"));
            Object objInvoke = cls.getMethod(fi.c("MZ2V0T0FJRA"), Context.class).invoke(cls.newInstance(), context);
            if (objInvoke != null) {
                String str = (String) objInvoke;
                n = str;
                return str;
            }
        } catch (Throwable th) {
            ga.a(th, "oa", "xm");
            o = true;
        }
        return n;
    }

    private static String C(Context context) {
        try {
            Cursor cursorQuery = context.getContentResolver().query(Uri.parse(fi.c("QY29udGVudDovL2NvbS52aXZvLnZtcy5JZFByb3ZpZGVyL0lkZW50aWZpZXJJZC9PQUlE")), null, null, null, null);
            if (cursorQuery != null) {
                while (cursorQuery.moveToNext()) {
                    int columnCount = cursorQuery.getColumnCount();
                    int i2 = 0;
                    while (true) {
                        if (i2 >= columnCount) {
                            break;
                        }
                        if (fi.c("IdmFsdWU").equals(cursorQuery.getColumnName(i2))) {
                            n = cursorQuery.getString(i2);
                            break;
                        }
                        i2++;
                    }
                }
                cursorQuery.close();
            }
        } catch (Throwable th) {
            o = true;
            ga.a(th, "oa", "vivo");
        }
        return n;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static String D(Context context) {
        if (fi.c("IeGlhb21p").equalsIgnoreCase(Build.MANUFACTURER)) {
            return B(context);
        }
        if (fi.c("Idml2bw").equalsIgnoreCase(Build.MANUFACTURER)) {
            return C(context);
        }
        if (fi.c("IaHVhd2Vp").equalsIgnoreCase(Build.MANUFACTURER)) {
            return a(context, 2);
        }
        if (fi.c("Mc2Ftc3VuZw").equalsIgnoreCase(Build.MANUFACTURER)) {
            return a(context, 4);
        }
        if (fi.c("IT1BQTw").equalsIgnoreCase(Build.MANUFACTURER) || fi.c("MT25lUGx1cw").equalsIgnoreCase(Build.MANUFACTURER)) {
            return a(context, 5);
        }
        o = true;
        return n;
    }

    public static String g(final Context context) {
        if (o) {
            return "";
        }
        if (!TextUtils.isEmpty(n)) {
            return n;
        }
        if (p) {
            return n;
        }
        if (Looper.getMainLooper() == Looper.myLooper()) {
            ii.a().a(new ij() { // from class: com.amap.api.mapcore.util.ez.2
                @Override // com.amap.api.mapcore.util.ij
                public final void runTask() {
                    ez.D(context);
                    ez.h();
                }
            });
            return n;
        }
        p = true;
        return D(context);
    }

    public static String h(Context context) {
        String str;
        if (q) {
            String str2 = a;
            return str2 == null ? "" : str2;
        }
        try {
            str = a;
        } catch (Throwable unused) {
        }
        if (str != null && !"".equals(str)) {
            return a;
        }
        if (c(context, fi.c("WYW5kcm9pZC5wZXJtaXNzaW9uLldSSVRFX1NFVFRJTkdT"))) {
            a = Settings.System.getString(context.getContentResolver(), "mqBRboGZkQPcAkyk");
        }
        if (!TextUtils.isEmpty(a)) {
            q = true;
            return a;
        }
        try {
            String strZ = z(context);
            a = strZ;
            if (!TextUtils.isEmpty(strZ)) {
                q = true;
                return a;
            }
        } catch (Throwable unused2) {
        }
        try {
            a = A(context);
            q = true;
        } catch (Throwable unused3) {
        }
        String str3 = a;
        return str3 == null ? "" : str3;
    }

    public static String i(Context context) {
        if (Build.VERSION.SDK_INT >= 29) {
            return "";
        }
        if (!TextUtils.isEmpty(s)) {
            return s;
        }
        if (t) {
            return s;
        }
        if (!c(context, fi.c("WYW5kcm9pZC5wZXJtaXNzaW9uLlJFQURfUEhPTkVfU1RBVEU="))) {
            return "";
        }
        if (Build.VERSION.SDK_INT >= 26) {
            String str = (String) fi.a(Build.class, "MZ2V0U2VyaWFs", (Class<?>[]) new Class[0]).invoke(Build.class, new Object[0]);
            t = true;
            return str;
        }
        if (Build.VERSION.SDK_INT >= 9) {
            s = Build.SERIAL;
            t = true;
        }
        String str2 = s;
        return str2 == null ? "" : str2;
    }

    public static String j(Context context) {
        if (!TextUtils.isEmpty(r)) {
            return r;
        }
        if (u) {
            return r;
        }
        try {
            String string = Settings.Secure.getString(context.getContentResolver(), fi.c(new String(fx.a(13))));
            r = string;
            u = true;
            return string == null ? "" : string;
        } catch (Throwable unused) {
            return r;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static boolean c(Context context, String str) {
        return context != null && context.checkCallingOrSelfPermission(str) == 0;
    }

    public static String k(Context context) {
        if (Build.VERSION.SDK_INT < 30 || context.getApplicationInfo().targetSdkVersion < 30) {
            try {
                String str = v;
                if (str != null && !"".equals(str)) {
                    return v;
                }
                if (w) {
                    return v;
                }
                if (!c(context, fi.c("WYW5kcm9pZC5wZXJtaXNzaW9uLkFDQ0VTU19XSUZJX1NUQVRF"))) {
                    return v;
                }
                WifiManager wifiManager = (WifiManager) context.getSystemService("wifi");
                if (wifiManager == null) {
                    return "";
                }
                v = wifiManager.getConnectionInfo().getMacAddress();
                if (fi.c("YMDI6MDA6MDA6MDA6MDA6MDA").equals(v) || fi.c("YMDA6MDA6MDA6MDA6MDA6MDA").equals(v)) {
                    v = E(context);
                }
                w = true;
            } catch (Throwable unused) {
            }
        }
        return v;
    }

    private static String E(Context context) throws SocketException {
        try {
            for (NetworkInterface networkInterface : Collections.list(NetworkInterface.getNetworkInterfaces())) {
                if (networkInterface.getName().equalsIgnoreCase("wlan0")) {
                    byte[] hardwareAddress = null;
                    if (Build.VERSION.SDK_INT >= 9 && (Build.VERSION.SDK_INT < 30 || context.getApplicationInfo().targetSdkVersion < 30)) {
                        hardwareAddress = networkInterface.getHardwareAddress();
                    }
                    if (hardwareAddress == null) {
                        return "";
                    }
                    StringBuilder sb = new StringBuilder();
                    for (byte b2 : hardwareAddress) {
                        String upperCase = Integer.toHexString(b2 & 255).toUpperCase();
                        if (upperCase.length() == 1) {
                            sb.append("0");
                        }
                        sb.append(upperCase).append(":");
                    }
                    if (sb.length() > 0) {
                        sb.deleteCharAt(sb.length() - 1);
                    }
                    return sb.toString();
                }
            }
        } catch (Exception unused) {
        }
        return "";
    }

    static String[] d() {
        return new String[]{"", ""};
    }

    static String l(Context context) {
        TelephonyManager telephonyManagerN;
        if (y) {
            return x;
        }
        try {
            S(context);
            telephonyManagerN = N(context);
        } catch (Throwable unused) {
        }
        if (telephonyManagerN == null) {
            return x;
        }
        String networkOperator = telephonyManagerN.getNetworkOperator();
        if (!TextUtils.isEmpty(networkOperator) && networkOperator.length() >= 3) {
            x = networkOperator.substring(3);
            y = true;
            return x;
        }
        y = true;
        return x;
    }

    public static int m(Context context) {
        try {
            return M(context);
        } catch (Throwable unused) {
            return -1;
        }
    }

    public static int n(Context context) {
        try {
            return K(context);
        } catch (Throwable unused) {
            return -1;
        }
    }

    private static NetworkInfo F(Context context) {
        ConnectivityManager connectivityManagerL;
        if (c(context, fi.c("AYW5kcm9pZC5wZXJtaXNzaW9uLkFDQ0VTU19ORVRXT1JLX1NUQVRF")) && (connectivityManagerL = L(context)) != null) {
            return connectivityManagerL.getActiveNetworkInfo();
        }
        return null;
    }

    static String o(Context context) {
        try {
            NetworkInfo networkInfoF = F(context);
            if (networkInfoF == null) {
                return null;
            }
            return networkInfoF.getExtraInfo();
        } catch (Throwable unused) {
            return null;
        }
    }

    static String p(Context context) {
        String str;
        try {
            str = z;
        } catch (Throwable unused) {
        }
        if (str != null && !"".equals(str)) {
            return z;
        }
        DisplayMetrics displayMetrics = new DisplayMetrics();
        WindowManager windowManager = (WindowManager) context.getSystemService("window");
        if (windowManager == null) {
            return "";
        }
        windowManager.getDefaultDisplay().getMetrics(displayMetrics);
        int i2 = displayMetrics.widthPixels;
        int i3 = displayMetrics.heightPixels;
        z = (i3 > i2 ? new StringBuilder().append(i2).append("*").append(i3) : new StringBuilder().append(i3).append("*").append(i2)).toString();
        return z;
    }

    public static String a(Context context, String str) {
        if (Build.VERSION.SDK_INT >= 29) {
            return "";
        }
        try {
            if (Build.VERSION.SDK_INT < 21) {
                return "";
            }
            if (!TextUtils.isEmpty(i)) {
                return i;
            }
            if (D) {
                return i;
            }
            TelephonyManager telephonyManagerN = N(context);
            if (h == -1) {
                Method methodA = fi.a(TelephonyManager.class, "UZ2V0UGhvbmVDb3VudA=", (Class<?>[]) new Class[0]);
                if (methodA != null) {
                    try {
                        h = ((Integer) methodA.invoke(telephonyManagerN, new Object[0])).intValue();
                    } catch (Throwable unused) {
                    }
                } else {
                    h = 0;
                }
            }
            Method methodA2 = fi.a(TelephonyManager.class, "MZ2V0SW1laQ=", (Class<?>[]) new Class[]{Integer.TYPE});
            if (methodA2 == null) {
                h = 0;
                D = true;
                return "";
            }
            StringBuilder sb = new StringBuilder();
            for (int i2 = 0; i2 < h; i2++) {
                try {
                    sb.append((String) methodA2.invoke(telephonyManagerN, Integer.valueOf(i2))).append(str);
                } catch (Throwable unused2) {
                }
            }
            String string = sb.toString();
            if (string.length() == 0) {
                h = 0;
                D = true;
                return "";
            }
            String strSubstring = string.substring(0, string.length() - 1);
            i = strSubstring;
            D = true;
            return strSubstring;
        } catch (Throwable unused3) {
            return "";
        }
    }

    public static String r(Context context) {
        try {
            String strS = s(context);
            try {
                if (TextUtils.isEmpty(strS)) {
                    strS = a(context);
                }
                if (TextUtils.isEmpty(strS)) {
                    strS = h(context);
                }
                if (TextUtils.isEmpty(strS)) {
                    strS = g(context);
                }
                if (TextUtils.isEmpty(strS)) {
                    strS = j(context);
                }
                return TextUtils.isEmpty(strS) ? G(context) : strS;
            } catch (Throwable unused) {
                return strS;
            }
        } catch (Throwable unused2) {
            return "";
        }
    }

    private static String G(Context context) {
        if (!TextUtils.isEmpty(E)) {
            return E;
        }
        try {
            String strB = gq.b(context, "open_common", "a1", "");
            if (TextUtils.isEmpty(strB)) {
                E = "amap" + UUID.randomUUID().toString().replace("_", "").toLowerCase();
                SharedPreferences.Editor editorA = gq.a(context, "open_common");
                gq.a(editorA, "a1", fi.b(E));
                gq.a(editorA);
            } else {
                E = fi.c(strB);
            }
        } catch (Throwable unused) {
        }
        return E;
    }

    public static String s(Context context) {
        if (Build.VERSION.SDK_INT >= 29) {
            return "";
        }
        String str = A;
        if (str != null && !"".equals(str)) {
            return A;
        }
        if (F) {
            return A;
        }
        if (!c(context, fi.c("WYW5kcm9pZC5wZXJtaXNzaW9uLlJFQURfUEhPTkVfU1RBVEU="))) {
            return A;
        }
        TelephonyManager telephonyManagerN = N(context);
        if (telephonyManagerN == null) {
            return "";
        }
        Method methodA = fi.a(telephonyManagerN.getClass(), "QZ2V0RGV2aWNlSWQ", (Class<?>[]) new Class[0]);
        if (Build.VERSION.SDK_INT >= 26) {
            methodA = fi.a(telephonyManagerN.getClass(), "QZ2V0SW1laQ==", (Class<?>[]) new Class[0]);
        }
        if (methodA != null) {
            A = (String) methodA.invoke(telephonyManagerN, new Object[0]);
        }
        if (A == null) {
            A = "";
        }
        F = true;
        return A;
    }

    public static String t(Context context) {
        return s(context) + "#" + a(context) + "#" + r(context);
    }

    public static String u(Context context) {
        String str;
        if (Build.VERSION.SDK_INT >= 29) {
            return "";
        }
        try {
            str = B;
        } catch (Throwable unused) {
        }
        if (str != null && !"".equals(str)) {
            return B;
        }
        if (!c(context, fi.c("WYW5kcm9pZC5wZXJtaXNzaW9uLlJFQURfUEhPTkVfU1RBVEU="))) {
            return B;
        }
        TelephonyManager telephonyManagerN = N(context);
        if (telephonyManagerN == null) {
            return "";
        }
        if (G) {
            return B;
        }
        if (Build.VERSION.SDK_INT >= 26) {
            Method methodA = fi.a(telephonyManagerN.getClass(), "QZ2V0TWVpZA==", (Class<?>[]) new Class[0]);
            if (methodA != null) {
                B = (String) methodA.invoke(telephonyManagerN, new Object[0]);
            }
            if (B == null) {
                B = "";
            }
            G = true;
        }
        return B;
    }

    public static String v(Context context) {
        try {
            return I(context);
        } catch (Throwable unused) {
            return "";
        }
    }

    public static long e() {
        long blockCount;
        long blockCount2;
        long j2 = H;
        if (j2 != 0) {
            return j2;
        }
        try {
            StatFs statFs = new StatFs(Environment.getRootDirectory().getAbsolutePath());
            StatFs statFs2 = new StatFs(Environment.getExternalStorageDirectory().getAbsolutePath());
            if (Build.VERSION.SDK_INT >= 18) {
                blockCount = (statFs.getBlockCountLong() * statFs.getBlockSizeLong()) / PlaybackStateCompat.ACTION_SET_CAPTIONING_ENABLED;
                blockCount2 = (statFs2.getBlockCountLong() * statFs2.getBlockSizeLong()) / PlaybackStateCompat.ACTION_SET_CAPTIONING_ENABLED;
            } else {
                blockCount = (statFs.getBlockCount() * statFs.getBlockSize()) / PlaybackStateCompat.ACTION_SET_CAPTIONING_ENABLED;
                blockCount2 = (statFs2.getBlockCount() * statFs2.getBlockSize()) / PlaybackStateCompat.ACTION_SET_CAPTIONING_ENABLED;
            }
            H = blockCount + blockCount2;
        } catch (Throwable unused) {
        }
        return H;
    }

    public static int w(Context context) throws IOException {
        BufferedReader bufferedReader;
        int i2 = I;
        if (i2 != 0) {
            return i2;
        }
        int iIntValue = 0;
        if (Build.VERSION.SDK_INT >= 16) {
            ActivityManager activityManager = (ActivityManager) context.getSystemService("activity");
            if (activityManager == null) {
                return 0;
            }
            ActivityManager.MemoryInfo memoryInfo = new ActivityManager.MemoryInfo();
            activityManager.getMemoryInfo(memoryInfo);
            iIntValue = (int) (memoryInfo.totalMem / 1024);
        } else {
            BufferedReader bufferedReader2 = null;
            try {
                try {
                    bufferedReader = new BufferedReader(new FileReader(new File("/proc/meminfo")));
                } catch (Throwable unused) {
                }
            } catch (IOException unused2) {
            }
            try {
                iIntValue = Integer.valueOf(bufferedReader.readLine().split("\\s+")[1]).intValue();
                bufferedReader.close();
            } catch (Throwable unused3) {
                bufferedReader2 = bufferedReader;
                if (bufferedReader2 != null) {
                    bufferedReader2.close();
                }
                int i3 = iIntValue / 1024;
                I = i3;
                return i3;
            }
        }
        int i32 = iIntValue / 1024;
        I = i32;
        return i32;
    }

    public static String f() {
        if (!TextUtils.isEmpty(J)) {
            return J;
        }
        String property = System.getProperty("os.arch");
        J = property;
        return property;
    }

    static String x(Context context) {
        try {
            return J(context);
        } catch (Throwable unused) {
            return "";
        }
    }

    private static boolean H(Context context) {
        int simState;
        TelephonyManager telephonyManagerN = N(context);
        return (telephonyManagerN == null || (simState = telephonyManagerN.getSimState()) == 0 || simState == 1) ? false : true;
    }

    private static String I(Context context) throws IllegalAccessException, InvocationTargetException {
        if (Build.VERSION.SDK_INT >= 29) {
            return "";
        }
        boolean zH = H(context);
        if (L != zH) {
            if (zH) {
                K = "";
                M = false;
            }
            L = zH;
        }
        String str = K;
        if (str != null && !"".equals(str)) {
            return K;
        }
        if (M) {
            return K;
        }
        if (!L) {
            return "";
        }
        if (!c(context, fi.c("WYW5kcm9pZC5wZXJtaXNzaW9uLlJFQURfUEhPTkVfU1RBVEU="))) {
            return K;
        }
        TelephonyManager telephonyManagerN = N(context);
        if (telephonyManagerN == null) {
            return "";
        }
        Method methodA = fi.a(telephonyManagerN.getClass(), "UZ2V0U3Vic2NyaWJlcklk", (Class<?>[]) new Class[0]);
        if (methodA != null) {
            K = (String) methodA.invoke(telephonyManagerN, new Object[0]);
        }
        if (K == null) {
            K = "";
        }
        M = true;
        return K;
    }

    private static String J(Context context) {
        if (O) {
            return N;
        }
        S(context);
        if (!c(context, fi.c("WYW5kcm9pZC5wZXJtaXNzaW9uLlJFQURfUEhPTkVfU1RBVEU="))) {
            return N;
        }
        TelephonyManager telephonyManagerN = N(context);
        if (telephonyManagerN == null) {
            return N;
        }
        String simOperatorName = telephonyManagerN.getSimOperatorName();
        N = simOperatorName;
        if (TextUtils.isEmpty(simOperatorName)) {
            N = telephonyManagerN.getNetworkOperatorName();
        }
        O = true;
        return N;
    }

    private static int K(Context context) {
        if (Q) {
            return P;
        }
        S(context);
        if (context == null || !c(context, fi.c("AYW5kcm9pZC5wZXJtaXNzaW9uLkFDQ0VTU19ORVRXT1JLX1NUQVRF"))) {
            return P;
        }
        ConnectivityManager connectivityManagerL = L(context);
        if (connectivityManagerL == null) {
            return P;
        }
        NetworkInfo activeNetworkInfo = connectivityManagerL.getActiveNetworkInfo();
        if (activeNetworkInfo == null) {
            Q = true;
            return P;
        }
        int type = activeNetworkInfo.getType();
        P = type;
        Q = true;
        return type;
    }

    private static ConnectivityManager L(Context context) {
        return (ConnectivityManager) context.getSystemService("connectivity");
    }

    private static int M(Context context) {
        if (S) {
            return R;
        }
        S(context);
        if (!c(context, fi.c("WYW5kcm9pZC5wZXJtaXNzaW9uLlJFQURfUEhPTkVfU1RBVEU="))) {
            return R;
        }
        TelephonyManager telephonyManagerN = N(context);
        if (telephonyManagerN == null) {
            return R;
        }
        int networkType = telephonyManagerN.getNetworkType();
        R = networkType;
        S = true;
        return networkType;
    }

    private static TelephonyManager N(Context context) {
        return (TelephonyManager) context.getSystemService("phone");
    }

    private static String O(Context context) {
        if (!c) {
            return "";
        }
        String strP = null;
        try {
            strP = P(context);
        } catch (Throwable unused) {
        }
        if (TextUtils.isEmpty(strP)) {
            c = false;
            return "";
        }
        try {
            byte[] bytes = fi.c("MAAAAAAAAAAAAAAAAAAAAAA").getBytes("UTF-8");
            return new String(fa.a(fi.c("HYW1hcGFkaXVhbWFwYWRpdWFtYXBhZGl1YW1hcGFkaXU").getBytes("UTF-8"), fa.b(strP), bytes), "UTF-8");
        } catch (Throwable unused2) {
            c = false;
            return "";
        }
    }

    private static String P(Context context) {
        String strQ;
        try {
            strQ = Q(context);
        } catch (Throwable unused) {
            strQ = "";
        }
        return !TextUtils.isEmpty(strQ) ? strQ : context == null ? "" : context.getSharedPreferences(fi.c("SU2hhcmVkUHJlZmVyZW5jZUFkaXU"), 0).getString(fd.b(fi.c("RYW1hcF9kZXZpY2VfYWRpdQ")), "");
    }

    private static String Q(Context context) {
        RandomAccessFile randomAccessFile;
        ByteArrayOutputStream byteArrayOutputStream;
        String str;
        String[] strArrSplit;
        String strB = fd.b(fi.c("LYW1hcF9kZXZpY2VfYWRpdQ"));
        String strR = R(context);
        if (TextUtils.isEmpty(strR)) {
            return "";
        }
        File file = new File(strR + File.separator + fi.c("KYmFja3Vwcw"), fi.c("MLmFkaXU"));
        if (file.exists() && file.canRead()) {
            if (file.length() == 0) {
                file.delete();
                return "";
            }
            ByteArrayOutputStream byteArrayOutputStream2 = null;
            try {
                randomAccessFile = new RandomAccessFile(file, "r");
                try {
                    byte[] bArr = new byte[1024];
                    byteArrayOutputStream = new ByteArrayOutputStream();
                    while (true) {
                        try {
                            int i2 = randomAccessFile.read(bArr);
                            if (i2 == -1) {
                                break;
                            }
                            byteArrayOutputStream.write(bArr, 0, i2);
                        } catch (Throwable unused) {
                            byteArrayOutputStream2 = byteArrayOutputStream;
                            a(byteArrayOutputStream2);
                            a(randomAccessFile);
                            return "";
                        }
                    }
                    str = new String(byteArrayOutputStream.toByteArray(), "UTF-8");
                } catch (Throwable unused2) {
                }
            } catch (Throwable unused3) {
                randomAccessFile = null;
            }
            if (!TextUtils.isEmpty(str) && str.contains(fi.c("SIw")) && (strArrSplit = str.split(fi.c("SIw"))) != null && strArrSplit.length == 2 && TextUtils.equals(strB, strArrSplit[0])) {
                String str2 = strArrSplit[1];
                a(byteArrayOutputStream);
                a(randomAccessFile);
                return str2;
            }
            a(byteArrayOutputStream);
            a(randomAccessFile);
        }
        return "";
    }

    private static void a(Closeable closeable) {
        if (closeable != null) {
            try {
                closeable.close();
            } catch (Throwable unused) {
            }
        }
    }

    private static String R(Context context) {
        if (Build.VERSION.SDK_INT < 9) {
            return null;
        }
        try {
            StorageManager storageManager = (StorageManager) context.getSystemService("storage");
            Class<?> cls = Class.forName(fi.c("SYW5kcm9pZC5vcy5zdG9yYWdlLlN0b3JhZ2VWb2x1bWU"));
            Method method = storageManager.getClass().getMethod(fi.c("MZ2V0Vm9sdW1lTGlzdA"), new Class[0]);
            Method method2 = cls.getMethod(fi.c("FZ2V0UGF0aA"), new Class[0]);
            Method method3 = cls.getMethod(fi.c("DaXNSZW1vdmFibGU"), new Class[0]);
            Object objInvoke = method.invoke(storageManager, new Object[0]);
            int length = Array.getLength(objInvoke);
            for (int i2 = 0; i2 < length; i2++) {
                Object obj = Array.get(objInvoke, i2);
                String str = (String) method2.invoke(obj, new Object[0]);
                if (!((Boolean) method3.invoke(obj, new Object[0])).booleanValue()) {
                    return str;
                }
            }
        } catch (Throwable unused) {
        }
        return null;
    }

    public static void g() {
        P = -1;
        Q = false;
        R = -1;
        S = false;
        N = "";
        O = false;
        x = "";
        y = false;
    }

    /* compiled from: DeviceInfo.java */
    public static class b {
        private static Context a;
        private static BroadcastReceiver b;
        private static ConnectivityManager c;
        private static NetworkRequest d;
        private static ConnectivityManager.NetworkCallback e;

        public final void a(Context context) {
            if (Build.VERSION.SDK_INT >= 24) {
                if (ez.c(context, fi.c("AYW5kcm9pZC5wZXJtaXNzaW9uLkFDQ0VTU19ORVRXT1JLX1NUQVRF")) && context != null && c == null) {
                    ConnectivityManager connectivityManager = (ConnectivityManager) context.getSystemService("connectivity");
                    c = connectivityManager;
                    if (connectivityManager != null) {
                        d = new NetworkRequest.Builder().addCapability(0).addCapability(1).build();
                        ConnectivityManager.NetworkCallback networkCallback = new ConnectivityManager.NetworkCallback() { // from class: com.amap.api.mapcore.util.ez.b.2
                            @Override // android.net.ConnectivityManager.NetworkCallback
                            public final void onLost(Network network) {
                                super.onLost(network);
                                ez.g();
                            }

                            @Override // android.net.ConnectivityManager.NetworkCallback
                            public final void onAvailable(Network network) {
                                super.onAvailable(network);
                                ez.g();
                            }
                        };
                        e = networkCallback;
                        c.registerNetworkCallback(d, networkCallback);
                        a = context;
                        return;
                    }
                    return;
                }
                return;
            }
            if (context == null || b != null) {
                return;
            }
            b = new BroadcastReceiver() { // from class: com.amap.api.mapcore.util.ez.b.1
                @Override // android.content.BroadcastReceiver
                public final void onReceive(Context context2, Intent intent) {
                    if (fi.c("WYW5kcm9pZC5uZXQuY29ubi5DT05ORUNUSVZJVFlfQ0hBTkdF").equals(intent.getAction())) {
                        ez.g();
                    }
                }
            };
            IntentFilter intentFilter = new IntentFilter();
            intentFilter.addAction(fi.c("WYW5kcm9pZC5uZXQuY29ubi5DT05ORUNUSVZJVFlfQ0hBTkdF"));
            context.registerReceiver(b, intentFilter);
        }
    }

    private static synchronized b S(Context context) {
        if (T == null) {
            if (context == null) {
                return null;
            }
            b bVar = new b();
            T = bVar;
            bVar.a(context.getApplicationContext());
        }
        return T;
    }

    public static String q(Context context) {
        ConnectivityManager connectivityManagerL;
        NetworkInfo activeNetworkInfo;
        try {
            return (!c(context, fi.c("AYW5kcm9pZC5wZXJtaXNzaW9uLkFDQ0VTU19ORVRXT1JLX1NUQVRF")) || (connectivityManagerL = L(context)) == null || (activeNetworkInfo = connectivityManagerL.getActiveNetworkInfo()) == null) ? "" : activeNetworkInfo.getTypeName();
        } catch (Throwable unused) {
            return "";
        }
    }
}
