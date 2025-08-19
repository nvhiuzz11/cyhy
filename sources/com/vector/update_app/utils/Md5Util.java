package com.vector.update_app.utils;

/* loaded from: classes2.dex */
public class Md5Util {
    /* JADX WARN: Removed duplicated region for block: B:31:0x0046 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public static java.lang.String getFileMD5(java.io.File r9) throws java.lang.Throwable {
        /*
            boolean r0 = r9.exists()
            java.lang.String r1 = ""
            if (r0 != 0) goto L9
            return r1
        L9:
            r0 = 0
            java.io.FileInputStream r2 = new java.io.FileInputStream     // Catch: java.lang.Throwable -> L3c java.io.IOException -> L3e java.security.NoSuchAlgorithmException -> L40
            r2.<init>(r9)     // Catch: java.lang.Throwable -> L3c java.io.IOException -> L3e java.security.NoSuchAlgorithmException -> L40
            java.nio.channels.FileChannel r3 = r2.getChannel()     // Catch: java.lang.Throwable -> L34 java.io.IOException -> L37 java.security.NoSuchAlgorithmException -> L39
            java.nio.channels.FileChannel$MapMode r4 = java.nio.channels.FileChannel.MapMode.READ_ONLY     // Catch: java.lang.Throwable -> L34 java.io.IOException -> L37 java.security.NoSuchAlgorithmException -> L39
            r5 = 0
            long r7 = r9.length()     // Catch: java.lang.Throwable -> L34 java.io.IOException -> L37 java.security.NoSuchAlgorithmException -> L39
            java.nio.MappedByteBuffer r9 = r3.map(r4, r5, r7)     // Catch: java.lang.Throwable -> L34 java.io.IOException -> L37 java.security.NoSuchAlgorithmException -> L39
            java.lang.String r0 = "MD5"
            java.security.MessageDigest r0 = java.security.MessageDigest.getInstance(r0)     // Catch: java.lang.Throwable -> L34 java.io.IOException -> L37 java.security.NoSuchAlgorithmException -> L39
            r0.update(r9)     // Catch: java.lang.Throwable -> L34 java.io.IOException -> L37 java.security.NoSuchAlgorithmException -> L39
            byte[] r9 = r0.digest()     // Catch: java.lang.Throwable -> L34 java.io.IOException -> L37 java.security.NoSuchAlgorithmException -> L39
            java.lang.String r9 = bytes2Hex(r9)     // Catch: java.lang.Throwable -> L34 java.io.IOException -> L37 java.security.NoSuchAlgorithmException -> L39
            r2.close()     // Catch: java.io.IOException -> L33
        L33:
            return r9
        L34:
            r9 = move-exception
            r0 = r2
            goto L4a
        L37:
            r9 = move-exception
            goto L3a
        L39:
            r9 = move-exception
        L3a:
            r0 = r2
            goto L41
        L3c:
            r9 = move-exception
            goto L4a
        L3e:
            r9 = move-exception
            goto L41
        L40:
            r9 = move-exception
        L41:
            r9.printStackTrace()     // Catch: java.lang.Throwable -> L3c
            if (r0 == 0) goto L49
            r0.close()     // Catch: java.io.IOException -> L49
        L49:
            return r1
        L4a:
            if (r0 == 0) goto L4f
            r0.close()     // Catch: java.io.IOException -> L4f
        L4f:
            throw r9
        */
        throw new UnsupportedOperationException("Method not decompiled: com.vector.update_app.utils.Md5Util.getFileMD5(java.io.File):java.lang.String");
    }

    public static String bytes2Hex(byte[] bArr) {
        char[] cArr = new char[bArr.length << 1];
        char[] cArr2 = {'0', '1', '2', '3', '4', '5', '6', '7', '8', '9', 'A', 'B', 'C', 'D', 'E', 'F'};
        int i = 0;
        for (byte b : bArr) {
            int i2 = i + 1;
            cArr[i] = cArr2[(b >>> 4) & 15];
            i = i2 + 1;
            cArr[i2] = cArr2[b & 15];
        }
        return new String(cArr);
    }
}
