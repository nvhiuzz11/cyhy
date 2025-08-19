package com.amap.api.mapcore.util;

import android.content.Context;
import android.os.Build;
import com.hyll.Utils.FileUtils;
import java.io.ByteArrayOutputStream;

/* compiled from: StatisticsHeaderDataStrategy.java */
/* loaded from: classes.dex */
public final class hx extends hz {
    public static int a = 13;
    public static int b = 6;
    private Context e;

    public hx(Context context, hz hzVar) {
        super(hzVar);
        this.e = context;
    }

    @Override // com.amap.api.mapcore.util.hz
    protected final byte[] a(byte[] bArr) {
        byte[] bArrA = a(this.e);
        byte[] bArr2 = new byte[bArrA.length + bArr.length];
        System.arraycopy(bArrA, 0, bArr2, 0, bArrA.length);
        System.arraycopy(bArr, 0, bArr2, bArrA.length, bArr.length);
        return bArr2;
    }

    private static byte[] a(Context context) {
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        byte[] byteArray = new byte[0];
        try {
            try {
                fi.a(byteArrayOutputStream, "1.2." + a + FileUtils.FILE_EXTENSION_SEPARATOR + b);
                fi.a(byteArrayOutputStream, "Android");
                fi.a(byteArrayOutputStream, ez.s(context));
                fi.a(byteArrayOutputStream, ez.k(context));
                fi.a(byteArrayOutputStream, ez.h(context));
                fi.a(byteArrayOutputStream, Build.MANUFACTURER);
                fi.a(byteArrayOutputStream, Build.MODEL);
                fi.a(byteArrayOutputStream, Build.DEVICE);
                fi.a(byteArrayOutputStream, ez.v(context));
                fi.a(byteArrayOutputStream, ev.c(context));
                fi.a(byteArrayOutputStream, ev.d(context));
                fi.a(byteArrayOutputStream, ev.f(context));
                byteArrayOutputStream.write(new byte[]{0});
                byteArray = byteArrayOutputStream.toByteArray();
                byteArrayOutputStream.close();
            } catch (Throwable th) {
                th.printStackTrace();
            }
        } catch (Throwable th2) {
            try {
                gd.c(th2, "sm", "gh");
                byteArrayOutputStream.close();
            } catch (Throwable th3) {
                try {
                    byteArrayOutputStream.close();
                } catch (Throwable th4) {
                    th4.printStackTrace();
                }
                throw th3;
            }
        }
        return byteArray;
    }
}
