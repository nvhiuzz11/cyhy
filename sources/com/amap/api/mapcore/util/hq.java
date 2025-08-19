package com.amap.api.mapcore.util;

import android.content.Context;
import android.text.TextUtils;
import com.amap.api.maps.AMapException;
import java.io.ByteArrayOutputStream;

/* compiled from: StatisticsEntity.java */
/* loaded from: classes.dex */
public final class hq {
    private Context a;
    private String b;
    private String c;
    private String d;
    private String e;

    private static byte[] a(int i) {
        return new byte[]{(byte) ((i >> 24) & 255), (byte) ((i >> 16) & 255), (byte) ((i >> 8) & 255), (byte) (i & 255)};
    }

    public hq(Context context, String str, String str2, String str3) throws eu {
        if (TextUtils.isEmpty(str3) || str3.length() > 256) {
            throw new eu(AMapException.ERROR_INVALID_PARAMETER);
        }
        this.a = context.getApplicationContext();
        this.c = str;
        this.d = str2;
        this.b = str3;
    }

    public final void a(String str) throws eu {
        if (TextUtils.isEmpty(str) || str.length() > 65536) {
            throw new eu(AMapException.ERROR_INVALID_PARAMETER);
        }
        this.e = str;
    }

    private byte[] b(String str) {
        byte[] bArrA;
        if (!TextUtils.isEmpty(str) && (bArrA = fi.a(this.e)) != null) {
            return fi.a(bArrA.length);
        }
        return new byte[]{0, 0};
    }

    public final byte[] a() {
        ByteArrayOutputStream byteArrayOutputStream;
        int iCurrentTimeMillis = 0;
        byte[] byteArray = new byte[0];
        ByteArrayOutputStream byteArrayOutputStream2 = null;
        try {
            try {
                byteArrayOutputStream = new ByteArrayOutputStream();
            } catch (Throwable th) {
                th = th;
            }
        } catch (Throwable th2) {
            th2.printStackTrace();
        }
        try {
            fi.a(byteArrayOutputStream, this.c);
            fi.a(byteArrayOutputStream, this.d);
            fi.a(byteArrayOutputStream, this.b);
            fi.a(byteArrayOutputStream, String.valueOf(ez.n(this.a)));
            try {
                iCurrentTimeMillis = (int) (System.currentTimeMillis() / 1000);
            } catch (Throwable unused) {
            }
            byteArrayOutputStream.write(a(iCurrentTimeMillis));
            byteArrayOutputStream.write(b(this.e));
            byteArrayOutputStream.write(fi.a(this.e));
            byteArray = byteArrayOutputStream.toByteArray();
            byteArrayOutputStream.close();
        } catch (Throwable th3) {
            th = th3;
            byteArrayOutputStream2 = byteArrayOutputStream;
            try {
                gd.c(th, "se", "tds");
                if (byteArrayOutputStream2 != null) {
                    byteArrayOutputStream2.close();
                }
                return byteArray;
            } catch (Throwable th4) {
                if (byteArrayOutputStream2 != null) {
                    try {
                        byteArrayOutputStream2.close();
                    } catch (Throwable th5) {
                        th5.printStackTrace();
                    }
                }
                throw th4;
            }
        }
        return byteArray;
    }
}
