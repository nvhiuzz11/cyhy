package com.amap.api.mapcore.util;

import com.lzy.okgo.model.Progress;

/* compiled from: DTInfo.java */
@gi(a = "update_item")
/* loaded from: classes.dex */
public class az {

    @gj(a = "localPath", b = 6)
    protected String h;

    @gj(a = "mCompleteCode", b = 2)
    protected int j;

    @gj(a = "mState", b = 2)
    public int l;

    @gj(a = "title", b = 6)
    protected String a = null;

    @gj(a = "url", b = 6)
    protected String b = null;

    @gj(a = "mAdcode", b = 6)
    protected String c = null;

    @gj(a = Progress.FILE_NAME, b = 6)
    protected String d = null;

    @gj(a = "version", b = 6)
    protected String e = "";

    @gj(a = "lLocalLength", b = 5)
    protected long f = 0;

    @gj(a = "lRemoteLength", b = 5)
    protected long g = 0;

    @gj(a = "isProvince", b = 2)
    protected int i = 0;

    @gj(a = "mCityCode", b = 6)
    protected String k = "";

    @gj(a = "mPinyin", b = 6)
    public String m = "";

    public final String c() {
        return this.a;
    }

    public final String d() {
        return this.e;
    }

    public final String e() {
        return this.c;
    }

    public final void c(String str) {
        this.c = str;
    }

    public final String f() {
        return this.b;
    }

    public final int g() {
        return this.j;
    }

    public final void d(String str) {
        this.k = str;
    }

    public final String h() {
        return this.m;
    }

    public static String e(String str) {
        return "mAdcode='" + str + "'";
    }

    public static String f(String str) {
        return "mPinyin='" + str + "'";
    }
}
