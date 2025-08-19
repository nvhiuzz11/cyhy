package com.amap.api.mapcore.util;

/* compiled from: NormalStratege.java */
/* loaded from: classes.dex */
public final class dp implements Cdo {
    @Override // com.amap.api.mapcore.util.Cdo
    public final void a(int i, String str, String str2) {
        if (i == 0) {
            ft.a(dl.a()).a(fs.a(str, str2));
        } else {
            ft.a(dl.a()).a(fs.b(str, str2));
        }
    }

    @Override // com.amap.api.mapcore.util.Cdo
    public final void a() {
        try {
            ft.a(dl.a()).a();
        } catch (Throwable unused) {
        }
    }
}
