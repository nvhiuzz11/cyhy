package com.amap.api.mapcore.util;

/* compiled from: DTDownloadInfo.java */
@gi(a = "update_item_download_info")
/* loaded from: classes.dex */
class ax {

    @gj(a = "mAdcode", b = 6)
    private String a;

    @gj(a = "fileLength", b = 5)
    private long b;

    @gj(a = "splitter", b = 2)
    private int c;

    @gj(a = "startPos", b = 5)
    private long d;

    @gj(a = "endPos", b = 5)
    private long e;

    public ax() {
        this.a = "";
        this.b = 0L;
        this.c = 0;
        this.d = 0L;
        this.e = 0L;
    }

    public ax(String str, long j, int i, long j2, long j3) {
        this.a = str;
        this.b = j;
        this.c = i;
        this.d = j2;
        this.e = j3;
    }

    public static String a(String str) {
        return "mAdcode='" + str + "'";
    }
}
