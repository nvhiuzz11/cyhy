package com.amap.api.mapcore.util;

/* compiled from: ADDNumEncryptProcessor.java */
/* loaded from: classes.dex */
public final class gs extends gu {
    gs() {
    }

    public gs(gu guVar) {
        super(guVar);
    }

    @Override // com.amap.api.mapcore.util.gu
    protected final byte[] a(byte[] bArr) {
        StringBuilder sb = new StringBuilder();
        sb.append(fi.a(bArr)).append("||1");
        return fi.a(sb.toString());
    }
}
