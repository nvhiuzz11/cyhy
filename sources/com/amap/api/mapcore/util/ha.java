package com.amap.api.mapcore.util;

import com.amap.api.mapcore.util.hi;
import java.util.Map;

/* compiled from: ADIURequest.java */
/* loaded from: classes.dex */
public final class ha extends hi {
    private byte[] a;
    private Map<String, String> b;

    @Override // com.amap.api.mapcore.util.hi
    public final Map<String, String> getRequestHead() {
        return null;
    }

    @Override // com.amap.api.mapcore.util.hi
    public final String getURL() {
        return "https://adiu.amap.com/ws/device/adius";
    }

    public ha(byte[] bArr, Map<String, String> map) {
        this.a = bArr;
        this.b = map;
        setDegradeAbility(hi.a.SINGLE);
        setHttpProtocol(hi.c.HTTPS);
    }

    @Override // com.amap.api.mapcore.util.hi
    public final Map<String, String> getParams() {
        return this.b;
    }

    @Override // com.amap.api.mapcore.util.hi
    public final byte[] getEntityBytes() {
        return this.a;
    }
}
