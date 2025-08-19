package com.allure.thirdlogin.util;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import java.io.ByteArrayOutputStream;

/* loaded from: classes.dex */
public class BitmapUtils {
    /* JADX WARN: Removed duplicated region for block: B:34:0x0033 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public static java.io.File saveBitmapFile(android.graphics.Bitmap r4, java.lang.String r5) throws java.lang.Throwable {
        /*
            r0 = 0
            java.io.FileOutputStream r1 = new java.io.FileOutputStream     // Catch: java.lang.Throwable -> L1d java.lang.Exception -> L1f
            r1.<init>(r5)     // Catch: java.lang.Throwable -> L1d java.lang.Exception -> L1f
            android.graphics.Bitmap$CompressFormat r2 = android.graphics.Bitmap.CompressFormat.PNG     // Catch: java.lang.Exception -> L1b java.lang.Throwable -> L2f
            r3 = 100
            r4.compress(r2, r3, r1)     // Catch: java.lang.Exception -> L1b java.lang.Throwable -> L2f
            r1.close()     // Catch: java.io.IOException -> L11
            goto L15
        L11:
            r4 = move-exception
            r4.printStackTrace()
        L15:
            java.io.File r4 = new java.io.File
            r4.<init>(r5)
            return r4
        L1b:
            r4 = move-exception
            goto L21
        L1d:
            r4 = move-exception
            goto L31
        L1f:
            r4 = move-exception
            r1 = r0
        L21:
            r4.printStackTrace()     // Catch: java.lang.Throwable -> L2f
            if (r1 == 0) goto L2e
            r1.close()     // Catch: java.io.IOException -> L2a
            goto L2e
        L2a:
            r4 = move-exception
            r4.printStackTrace()
        L2e:
            return r0
        L2f:
            r4 = move-exception
            r0 = r1
        L31:
            if (r0 == 0) goto L3b
            r0.close()     // Catch: java.io.IOException -> L37
            goto L3b
        L37:
            r5 = move-exception
            r5.printStackTrace()
        L3b:
            throw r4
        */
        throw new UnsupportedOperationException("Method not decompiled: com.allure.thirdlogin.util.BitmapUtils.saveBitmapFile(android.graphics.Bitmap, java.lang.String):java.io.File");
    }

    /* JADX WARN: Removed duplicated region for block: B:37:0x0042 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public static byte[] bitmap2Bytes(android.graphics.Bitmap r5) throws java.lang.Throwable {
        /*
            java.lang.String r0 = "BitmapUtils"
            r1 = 0
            if (r5 == 0) goto L46
            boolean r2 = r5.isRecycled()
            if (r2 != 0) goto L46
            java.io.ByteArrayOutputStream r2 = new java.io.ByteArrayOutputStream     // Catch: java.lang.Throwable -> L2f java.lang.Exception -> L31
            r2.<init>()     // Catch: java.lang.Throwable -> L2f java.lang.Exception -> L31
            android.graphics.Bitmap$CompressFormat r3 = android.graphics.Bitmap.CompressFormat.JPEG     // Catch: java.lang.Throwable -> L2a java.lang.Exception -> L2d
            r4 = 100
            r5.compress(r3, r4, r2)     // Catch: java.lang.Throwable -> L2a java.lang.Exception -> L2d
            byte[] r5 = r2.toByteArray()     // Catch: java.lang.Throwable -> L2a java.lang.Exception -> L2d
            if (r5 != 0) goto L22
            java.lang.String r5 = "bitmap2Bytes byteArrayOutputStream toByteArray=null"
            com.allure.thirdlogin.util.LogUtils.e(r0, r5)     // Catch: java.lang.Throwable -> L2a java.lang.Exception -> L2d
        L22:
            byte[] r5 = r2.toByteArray()     // Catch: java.lang.Throwable -> L2a java.lang.Exception -> L2d
            r2.close()     // Catch: java.io.IOException -> L29
        L29:
            return r5
        L2a:
            r5 = move-exception
            r1 = r2
            goto L40
        L2d:
            r5 = move-exception
            goto L33
        L2f:
            r5 = move-exception
            goto L40
        L31:
            r5 = move-exception
            r2 = r1
        L33:
            java.lang.String r5 = r5.toString()     // Catch: java.lang.Throwable -> L2a
            com.allure.thirdlogin.util.LogUtils.e(r0, r5)     // Catch: java.lang.Throwable -> L2a
            if (r2 == 0) goto L3f
            r2.close()     // Catch: java.io.IOException -> L3f
        L3f:
            return r1
        L40:
            if (r1 == 0) goto L45
            r1.close()     // Catch: java.io.IOException -> L45
        L45:
            throw r5
        L46:
            java.lang.String r5 = "bitmap2Bytes bitmap == null or bitmap.isRecycled()"
            com.allure.thirdlogin.util.LogUtils.e(r0, r5)
            return r1
        */
        throw new UnsupportedOperationException("Method not decompiled: com.allure.thirdlogin.util.BitmapUtils.bitmap2Bytes(android.graphics.Bitmap):byte[]");
    }

    public static byte[] compressBitmap(byte[] bArr, int i) {
        if (bArr == null || bArr.length <= i) {
            return bArr;
        }
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        boolean z = false;
        Bitmap bitmapDecodeByteArray = BitmapFactory.decodeByteArray(bArr, 0, bArr.length);
        int i2 = 1;
        while (!z && i2 <= 10) {
            bitmapDecodeByteArray.compress(Bitmap.CompressFormat.JPEG, (int) (Math.pow(0.8d, i2) * 100.0d), byteArrayOutputStream);
            if (byteArrayOutputStream.size() < i) {
                z = true;
            } else {
                byteArrayOutputStream.reset();
                i2++;
            }
        }
        byte[] byteArray = byteArrayOutputStream.toByteArray();
        if (!bitmapDecodeByteArray.isRecycled()) {
            bitmapDecodeByteArray.recycle();
        }
        if (byteArray.length > i) {
            LogUtils.e("BitmapUtils", "compressBitmap cannot compress to " + i + ", after compress size=" + byteArray.length);
        }
        return byteArray;
    }
}
