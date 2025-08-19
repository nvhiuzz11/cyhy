package com.amap.api.mapcore.util;

/* compiled from: DTFileInfo.java */
@gi(a = "update_item_file")
/* loaded from: classes.dex */
class ay {

    @gj(a = "mAdcode", b = 6)
    private String a;

    @gj(a = "file", b = 6)
    private String b;

    public ay() {
        this.a = "";
        this.b = "";
    }

    public ay(String str, String str2) {
        this.a = str;
        this.b = str2;
    }

    public final String a() {
        return this.b;
    }

    public static String a(String str) {
        return "mAdcode='" + str + "'";
    }
}
