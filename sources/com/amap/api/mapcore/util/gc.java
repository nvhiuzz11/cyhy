package com.amap.api.mapcore.util;

import com.amap.api.mapcore.util.hi;
import com.lzy.okgo.model.HttpHeaders;
import java.util.HashMap;
import java.util.Map;

/* compiled from: LogUpdateRequest.java */
/* loaded from: classes.dex */
public final class gc extends fc {
    private byte[] a;
    private String b;

    @Override // com.amap.api.mapcore.util.hi
    public final Map<String, String> getParams() {
        return null;
    }

    @Override // com.amap.api.mapcore.util.hi
    public final boolean isHostToIP() {
        return false;
    }

    public gc(byte[] bArr, String str) {
        this.b = "1";
        this.a = (byte[]) bArr.clone();
        this.b = str;
        setDegradeAbility(hi.a.SINGLE);
        setHttpProtocol(hi.c.HTTP);
    }

    @Override // com.amap.api.mapcore.util.hi
    public final Map<String, String> getRequestHead() {
        HashMap map = new HashMap();
        map.put(HttpHeaders.HEAD_KEY_CONTENT_TYPE, "application/zip");
        map.put(HttpHeaders.HEAD_KEY_CONTENT_LENGTH, String.valueOf(this.a.length));
        return map;
    }

    @Override // com.amap.api.mapcore.util.hi
    public final String getURL() {
        String strC = fi.c(fx.b);
        byte[] bArrA = fi.a(fx.a);
        byte[] bArr = new byte[bArrA.length + 50];
        System.arraycopy(this.a, 0, bArr, 0, 50);
        System.arraycopy(bArrA, 0, bArr, 50, bArrA.length);
        return String.format(strC, "1", this.b, "1", "open", fd.a(bArr));
    }

    @Override // com.amap.api.mapcore.util.hi
    public final byte[] getEntityBytes() {
        return this.a;
    }
}
