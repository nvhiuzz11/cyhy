package com.amap.api.mapcore.util;

import android.content.Context;
import com.lzy.okgo.model.HttpHeaders;
import com.tencent.connect.common.Constants;
import java.util.Hashtable;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/* compiled from: CustomStyleRequest.java */
/* loaded from: classes.dex */
public final class cf extends en<String, a> {
    private String j;
    private String k;
    private String l;
    private final String m;
    private boolean n;
    private String o;

    /* compiled from: CustomStyleRequest.java */
    public static class a {
        public byte[] a;
        public int b = -1;
        public String c = null;
        public boolean d = false;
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

    public cf(Context context, String str) {
        super(context, str);
        this.k = "1.0";
        this.l = "0";
        this.m = "lastModified";
        this.n = false;
        this.o = null;
        this.h = "/map/styles";
        this.i = true;
    }

    public cf(Context context, String str, boolean z) {
        super(context, str);
        this.k = "1.0";
        this.l = "0";
        this.m = "lastModified";
        this.o = null;
        this.n = z;
        if (z) {
            this.h = "/sdk/map/styles";
            this.isPostFlag = false;
        } else {
            this.h = "/map/styles";
        }
        this.i = true;
    }

    public final void b(String str) {
        this.o = str;
    }

    /* JADX INFO: Access modifiers changed from: private */
    @Override // com.amap.api.mapcore.util.en
    /* renamed from: b, reason: merged with bridge method [inline-methods] */
    public a a(hj hjVar) throws em {
        List<String> list;
        if (hjVar == null) {
            return null;
        }
        a aVarA = a(hjVar.a);
        aVarA.d = aVarA.a != null;
        if (hjVar.b == null || !hjVar.b.containsKey("lastModified") || (list = hjVar.b.get("lastModified")) == null || list.size() <= 0) {
            return aVarA;
        }
        aVarA.c = list.get(0);
        return aVarA;
    }

    /* JADX INFO: Access modifiers changed from: private */
    @Override // com.amap.api.mapcore.util.en
    /* renamed from: b, reason: merged with bridge method [inline-methods] */
    public a a(byte[] bArr) throws em {
        a aVar = new a();
        aVar.a = bArr;
        if (this.n && bArr != null) {
            if (bArr.length == 0) {
                aVar.a = null;
            } else if (aVar.a.length <= 1024) {
                try {
                    if (new String(bArr, "utf-8").contains("errcode")) {
                        aVar.a = null;
                    }
                } catch (Exception e) {
                    gd.c(e, "CustomStyleRequest", "loadData");
                }
            }
        }
        return aVar;
    }

    @Override // com.amap.api.mapcore.util.en, com.amap.api.mapcore.util.hi
    public final Map<String, String> getRequestHead() {
        fh fhVarA = dl.a();
        String strB = fhVarA != null ? fhVarA.b() : null;
        Hashtable hashtable = new Hashtable(16);
        hashtable.put(HttpHeaders.HEAD_KEY_USER_AGENT, l.c);
        hashtable.put(HttpHeaders.HEAD_KEY_ACCEPT_ENCODING, "gzip");
        hashtable.put("platinfo", String.format(Locale.US, "platform=Android&sdkversion=%s&product=%s", strB, "3dmap"));
        hashtable.put("x-INFO", ey.a(this.g));
        hashtable.put("key", ev.f(this.g));
        hashtable.put("logversion", "2.1");
        return hashtable;
    }

    @Override // com.amap.api.mapcore.util.cp, com.amap.api.mapcore.util.hi
    public final Map<String, String> getParams() {
        Hashtable hashtable = new Hashtable(16);
        hashtable.put("key", ev.f(this.g));
        if (!this.n) {
            hashtable.put("output", "bin");
        } else {
            hashtable.put("sdkType", this.o);
        }
        hashtable.put("styleid", this.j);
        hashtable.put("protocol", this.k);
        hashtable.put("ispublic", "1");
        hashtable.put("lastModified", this.l);
        String strA = ey.a();
        String strA2 = ey.a(this.g, strA, fi.b(hashtable));
        hashtable.put(Constants.TS, strA);
        hashtable.put("scode", strA2);
        return hashtable;
    }

    @Override // com.amap.api.mapcore.util.hi
    public final String getURL() {
        return "http://restsdk.amap.com/v4" + this.h;
    }

    @Override // com.amap.api.mapcore.util.hi
    public final String getIPV6URL() {
        return dl.a(getURL());
    }

    public final void c(String str) {
        this.j = str;
    }

    public final void d(String str) {
        this.l = str;
    }
}
