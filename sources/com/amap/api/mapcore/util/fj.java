package com.amap.api.mapcore.util;

import java.util.HashMap;
import java.util.Map;

/* compiled from: AuthRequest.java */
@Deprecated
/* loaded from: classes.dex */
final class fj extends hi {
    private String b;
    private Map<String, String> a = new HashMap();
    private Map<String, String> g = new HashMap();

    fj() {
    }

    final void a(Map<String, String> map) {
        this.a.clear();
        this.a.putAll(map);
    }

    final void a(String str) {
        this.b = str;
    }

    final void b(Map<String, String> map) {
        this.g.clear();
        this.g.putAll(map);
    }

    @Override // com.amap.api.mapcore.util.hi
    public final String getURL() {
        return this.b;
    }

    @Override // com.amap.api.mapcore.util.hi
    public final Map<String, String> getRequestHead() {
        return this.a;
    }

    @Override // com.amap.api.mapcore.util.hi
    public final Map<String, String> getParams() {
        return this.g;
    }
}
