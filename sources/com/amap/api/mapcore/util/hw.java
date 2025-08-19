package com.amap.api.mapcore.util;

/* compiled from: LogJsonDataStrategy.java */
/* loaded from: classes.dex */
public final class hw extends hz {
    private StringBuilder a;
    private boolean b;

    public hw() {
        this.a = new StringBuilder();
        this.b = true;
    }

    public hw(hz hzVar) {
        super(hzVar);
        this.a = new StringBuilder();
        this.b = true;
    }

    @Override // com.amap.api.mapcore.util.hz
    protected final byte[] a(byte[] bArr) {
        byte[] bArrA = fi.a(this.a.toString());
        this.d = bArrA;
        this.b = true;
        StringBuilder sb = this.a;
        sb.delete(0, sb.length());
        return bArrA;
    }

    @Override // com.amap.api.mapcore.util.hz
    public final void b(byte[] bArr) {
        String strA = fi.a(bArr);
        if (this.b) {
            this.b = false;
        } else {
            this.a.append(",");
        }
        this.a.append("{\"log\":\"").append(strA).append("\"}");
    }
}
