package com.amap.api.mapcore.util;

import android.content.Context;
import android.text.TextUtils;
import java.io.IOException;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.security.cert.CertificateException;
import java.security.spec.InvalidKeySpecException;
import javax.crypto.BadPaddingException;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.NoSuchPaddingException;

/* compiled from: HeaderAddStrategy.java */
/* loaded from: classes.dex */
public final class hv extends hz {
    private Context a;
    private String b;
    private gu e;
    private Object[] f;

    public hv(Context context, hz hzVar, gu guVar, String str, Object... objArr) {
        super(hzVar);
        this.a = context;
        this.b = str;
        this.e = guVar;
        this.f = objArr;
    }

    @Override // com.amap.api.mapcore.util.hz
    protected final byte[] a(byte[] bArr) throws BadPaddingException, NoSuchPaddingException, InvalidKeySpecException, IllegalBlockSizeException, NoSuchAlgorithmException, IOException, InvalidKeyException, CertificateException {
        String strA = fi.a(bArr);
        if (TextUtils.isEmpty(strA)) {
            return null;
        }
        String strA2 = fi.a(this.e.b(fi.a(b())));
        StringBuilder sb = new StringBuilder();
        sb.append("{\"pinfo\":\"").append(strA2).append("\",\"els\":[");
        sb.append(strA);
        sb.append("]}");
        return fi.a(sb.toString());
    }

    private String b() {
        try {
            return String.format(fi.c(this.b), this.f);
        } catch (Throwable th) {
            th.printStackTrace();
            gd.c(th, "ofm", "gpj");
            return "";
        }
    }
}
