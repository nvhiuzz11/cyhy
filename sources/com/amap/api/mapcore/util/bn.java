package com.amap.api.mapcore.util;

import com.lzy.okgo.model.HttpHeaders;
import java.util.Hashtable;
import java.util.Map;

/* compiled from: OfflineDownloadRequest.java */
/* loaded from: classes.dex */
public final class bn extends cp {
    private String a;

    @Override // com.amap.api.mapcore.util.cp, com.amap.api.mapcore.util.hi
    public final Map<String, String> getParams() {
        return null;
    }

    @Override // com.amap.api.mapcore.util.hi
    public final boolean isSupportIPV6() {
        return false;
    }

    public bn(String str) {
        this.a = str;
    }

    @Override // com.amap.api.mapcore.util.hi
    public final Map<String, String> getRequestHead() {
        Hashtable hashtable = new Hashtable(32);
        hashtable.put(HttpHeaders.HEAD_KEY_USER_AGENT, "MAC=channel:amapapi");
        return hashtable;
    }

    @Override // com.amap.api.mapcore.util.hi
    public final String getURL() {
        return this.a;
    }

    @Override // com.amap.api.mapcore.util.hi
    public final String getIPV6URL() {
        return getURL();
    }
}
