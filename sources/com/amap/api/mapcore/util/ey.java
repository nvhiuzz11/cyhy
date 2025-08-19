package com.amap.api.mapcore.util;

import android.content.Context;
import android.os.Build;
import android.text.TextUtils;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.security.PublicKey;
import java.security.cert.CertificateException;
import java.security.spec.InvalidKeySpecException;
import javax.crypto.BadPaddingException;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.NoSuchPaddingException;

/* compiled from: ClientInfo.java */
/* loaded from: classes.dex */
public final class ey {
    public static String a(Context context, String str, String str2) {
        try {
            return fd.b(ev.e(context) + ":" + str.substring(0, str.length() - 3) + ":" + str2);
        } catch (Throwable th) {
            ga.a(th, "CI", "Sco");
            return null;
        }
    }

    public static String a() {
        try {
            String strValueOf = String.valueOf(System.currentTimeMillis());
            String str = ev.a() ? "1" : "0";
            int length = strValueOf.length();
            return strValueOf.substring(0, length - 2) + str + strValueOf.substring(length - 1);
        } catch (Throwable th) {
            ga.a(th, "CI", "TS");
            return null;
        }
    }

    public static String a(Context context) {
        try {
            a aVar = new a((byte) 0);
            aVar.d = ev.c(context);
            aVar.i = ev.d(context);
            return a(aVar);
        } catch (Throwable th) {
            ga.a(th, "CI", "IX");
            return null;
        }
    }

    public static byte[] a(byte[] bArr) throws BadPaddingException, InvalidKeySpecException, NoSuchPaddingException, IllegalBlockSizeException, NoSuchAlgorithmException, IOException, InvalidKeyException, CertificateException, NullPointerException {
        return fa.a(bArr);
    }

    public static byte[] a(Context context, boolean z, boolean z2) {
        try {
            return b(b(context, z, z2));
        } catch (Throwable th) {
            ga.a(th, "CI", "gz");
            return null;
        }
    }

    public static String b(Context context) {
        return c(context);
    }

    private static String c(Context context) {
        try {
            return a(b(context, false, false));
        } catch (Throwable th) {
            ga.a(th, "CI", "gCXi");
            return null;
        }
    }

    private static byte[] b(byte[] bArr) throws BadPaddingException, InvalidKeySpecException, NoSuchPaddingException, IllegalBlockSizeException, NoSuchAlgorithmException, IOException, InvalidKeyException, CertificateException, NullPointerException {
        PublicKey publicKeyD = fi.d();
        if (bArr.length > 117) {
            byte[] bArr2 = new byte[117];
            System.arraycopy(bArr, 0, bArr2, 0, 117);
            byte[] bArrA = fa.a(bArr2, publicKeyD);
            byte[] bArr3 = new byte[(bArr.length + 128) - 117];
            System.arraycopy(bArrA, 0, bArr3, 0, 128);
            System.arraycopy(bArr, 117, bArr3, 128, bArr.length - 117);
            return bArr3;
        }
        return fa.a(bArr, publicKeyD);
    }

    private static String a(a aVar) {
        return fa.b(b(aVar));
    }

    private static byte[] b(a aVar) {
        ByteArrayOutputStream byteArrayOutputStream;
        try {
            byteArrayOutputStream = new ByteArrayOutputStream();
        } catch (Throwable th) {
            th = th;
            byteArrayOutputStream = null;
        }
        try {
            a(byteArrayOutputStream, aVar.a);
            a(byteArrayOutputStream, aVar.b);
            a(byteArrayOutputStream, aVar.c);
            a(byteArrayOutputStream, aVar.d);
            a(byteArrayOutputStream, aVar.e);
            a(byteArrayOutputStream, aVar.f);
            a(byteArrayOutputStream, aVar.g);
            a(byteArrayOutputStream, aVar.h);
            a(byteArrayOutputStream, aVar.i);
            a(byteArrayOutputStream, aVar.j);
            a(byteArrayOutputStream, aVar.k);
            a(byteArrayOutputStream, aVar.l);
            a(byteArrayOutputStream, aVar.m);
            a(byteArrayOutputStream, aVar.n);
            a(byteArrayOutputStream, aVar.o);
            a(byteArrayOutputStream, aVar.p);
            a(byteArrayOutputStream, aVar.q);
            a(byteArrayOutputStream, aVar.r);
            a(byteArrayOutputStream, aVar.s);
            a(byteArrayOutputStream, aVar.t);
            a(byteArrayOutputStream, aVar.u);
            a(byteArrayOutputStream, aVar.v);
            a(byteArrayOutputStream, aVar.w);
            a(byteArrayOutputStream, aVar.x);
            a(byteArrayOutputStream, aVar.y);
            a(byteArrayOutputStream, aVar.z);
            byte[] bArrB = b(fi.b(byteArrayOutputStream.toByteArray()));
            try {
                byteArrayOutputStream.close();
            } catch (Throwable th2) {
                th2.printStackTrace();
            }
            return bArrB;
        } catch (Throwable th3) {
            th = th3;
            try {
                ga.a(th, "CI", "gzx");
                return null;
            } finally {
                if (byteArrayOutputStream != null) {
                    try {
                        byteArrayOutputStream.close();
                    } catch (Throwable th4) {
                        th4.printStackTrace();
                    }
                }
            }
        }
    }

    private static void a(ByteArrayOutputStream byteArrayOutputStream, String str) {
        if (!TextUtils.isEmpty(str)) {
            fi.a(byteArrayOutputStream, str.getBytes().length > 255 ? (byte) -1 : (byte) str.getBytes().length, fi.a(str));
        } else {
            fi.a(byteArrayOutputStream, (byte) 0, new byte[0]);
        }
    }

    private static a b(Context context, boolean z, boolean z2) {
        a aVar = new a((byte) 0);
        aVar.a = ez.s(context);
        aVar.b = ez.k(context);
        String strH = ez.h(context);
        if (strH == null) {
            strH = "";
        }
        aVar.c = strH;
        aVar.d = ev.c(context);
        aVar.e = Build.MODEL;
        aVar.f = Build.MANUFACTURER;
        aVar.g = Build.DEVICE;
        aVar.h = ev.b(context);
        aVar.i = ev.d(context);
        aVar.j = String.valueOf(Build.VERSION.SDK_INT);
        aVar.k = ez.v(context);
        aVar.l = ez.p(context);
        aVar.m = new StringBuilder().append(ez.n(context)).toString();
        aVar.n = new StringBuilder().append(ez.m(context)).toString();
        aVar.o = ez.x(context);
        aVar.p = ez.l(context);
        aVar.q = "";
        aVar.r = "";
        if (z) {
            aVar.s = "";
            aVar.t = "";
        } else {
            String[] strArrD = ez.d();
            aVar.s = strArrD[0];
            aVar.t = strArrD[1];
        }
        aVar.w = ez.a();
        String strA = ez.a(context);
        if (!TextUtils.isEmpty(strA)) {
            aVar.x = strA;
        } else {
            aVar.x = "";
        }
        aVar.y = "aid=" + ez.j(context);
        if ((z2 && fx.d) || fx.e) {
            String strG = ez.g(context);
            if (!TextUtils.isEmpty(strG)) {
                aVar.y += "|oaid=" + strG;
            }
        }
        String strA2 = ez.a(context, ",");
        if (!TextUtils.isEmpty(strA2)) {
            aVar.y += "|multiImeis=" + strA2;
        }
        String strU = ez.u(context);
        if (!TextUtils.isEmpty(strU)) {
            aVar.y += "|meid=" + strU;
        }
        aVar.y += "|serial=" + ez.i(context);
        String strB = ez.b();
        if (!TextUtils.isEmpty(strB)) {
            aVar.y += "|adiuExtras=" + strB;
        }
        aVar.y += "|storage=" + ez.e() + "|ram=" + ez.w(context) + "|arch=" + ez.f();
        String strB2 = fz.a().b();
        if (!TextUtils.isEmpty(strB2)) {
            aVar.z = strB2;
        } else {
            aVar.z = "";
        }
        return aVar;
    }

    /* compiled from: ClientInfo.java */
    private static class a {
        String a;
        String b;
        String c;
        String d;
        String e;
        String f;
        String g;
        String h;
        String i;
        String j;
        String k;
        String l;
        String m;
        String n;
        String o;
        String p;
        String q;
        String r;
        String s;
        String t;
        String u;
        String v;
        String w;
        String x;
        String y;
        String z;

        private a() {
        }

        /* synthetic */ a(byte b) {
            this();
        }
    }
}
