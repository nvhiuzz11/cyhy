package com.amap.api.mapcore.util;

import android.content.Context;
import com.tencent.connect.common.Constants;
import java.util.HashMap;
import java.util.Map;

/* compiled from: CustomStyleTextureRequest.java */
/* loaded from: classes.dex */
public final class ch extends en<String, a> {

    /* compiled from: CustomStyleTextureRequest.java */
    public static class a {
        public byte[] a;
        public int b = -1;
    }

    @Override // com.amap.api.mapcore.util.en
    protected final /* bridge */ /* synthetic */ a a(String str) throws em {
        return null;
    }

    @Override // com.amap.api.mapcore.util.en
    protected final String c() {
        return null;
    }

    @Override // com.amap.api.mapcore.util.hi
    public final boolean isSupportIPV6() {
        return true;
    }

    @Override // com.amap.api.mapcore.util.en
    protected final /* synthetic */ a a(byte[] bArr) throws em {
        return b(bArr);
    }

    public final void b(String str) {
        this.h = str;
    }

    public ch(Context context, String str) {
        super(context, str);
        this.h = "/map/styles";
    }

    private static a b(byte[] bArr) throws em {
        a aVar = new a();
        aVar.a = bArr;
        return aVar;
    }

    @Override // com.amap.api.mapcore.util.cp, com.amap.api.mapcore.util.hi
    public final Map<String, String> getParams() {
        HashMap map = new HashMap(16);
        map.put("key", ev.f(this.g));
        map.put("output", "bin");
        String strA = ey.a();
        String strA2 = ey.a(this.g, strA, fi.b(map));
        map.put(Constants.TS, strA);
        map.put("scode", strA2);
        return map;
    }

    @Override // com.amap.api.mapcore.util.hi
    public final String getURL() {
        return this.h;
    }

    @Override // com.amap.api.mapcore.util.hi
    public final String getIPV6URL() {
        return dl.a(getURL());
    }
}
