package com.amap.api.mapcore.util;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

/* compiled from: ByteJoinDataStrategy.java */
/* loaded from: classes.dex */
public final class ht extends hz {
    ByteArrayOutputStream a;

    public ht() {
        this.a = new ByteArrayOutputStream();
    }

    public ht(hz hzVar) {
        super(hzVar);
        this.a = new ByteArrayOutputStream();
    }

    @Override // com.amap.api.mapcore.util.hz
    protected final byte[] a(byte[] bArr) throws IOException {
        byte[] byteArray = this.a.toByteArray();
        try {
            this.a.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
        this.a = new ByteArrayOutputStream();
        return byteArray;
    }

    @Override // com.amap.api.mapcore.util.hz
    public final void b(byte[] bArr) {
        try {
            this.a.write(bArr);
        } catch (Throwable th) {
            th.printStackTrace();
        }
    }
}
