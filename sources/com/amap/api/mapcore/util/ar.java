package com.amap.api.mapcore.util;

import android.content.Context;
import android.os.Bundle;
import com.amap.api.mapcore.util.bg;
import com.amap.api.mapcore.util.bm;
import java.io.IOException;

/* compiled from: OfflineMapDownloadTask.java */
/* loaded from: classes.dex */
public final class ar extends ij implements bg.a {
    private bg a;
    private bi b;
    private bl c;
    private Context d;
    private Bundle e;
    private boolean g;

    private ar(bl blVar, Context context) {
        this.e = new Bundle();
        this.g = false;
        this.c = blVar;
        this.d = context;
    }

    public ar(bl blVar, Context context, byte b) {
        this(blVar, context);
    }

    @Override // com.amap.api.mapcore.util.ij
    public final void runTask() {
        if (this.c.u()) {
            this.c.a(bm.a.file_io_exception);
            return;
        }
        try {
            e();
        } catch (Throwable th) {
            th.printStackTrace();
        }
    }

    public final void a() {
        this.g = true;
        bg bgVar = this.a;
        if (bgVar != null) {
            bgVar.b();
        } else {
            cancelTask();
        }
        bi biVar = this.b;
        if (biVar != null) {
            biVar.a();
        }
    }

    private String d() {
        return dl.c(this.d);
    }

    private void e() throws NumberFormatException, IOException {
        bg bgVar = new bg(new bh(this.c.getUrl(), d(), this.c.v(), this.c.w()), this.c.getUrl(), this.d, this.c);
        this.a = bgVar;
        bgVar.a(this);
        bl blVar = this.c;
        this.b = new bi(blVar, blVar);
        if (this.g) {
            return;
        }
        this.a.a();
    }

    public final void b() {
        Bundle bundle = this.e;
        if (bundle != null) {
            bundle.clear();
            this.e = null;
        }
    }

    @Override // com.amap.api.mapcore.util.bg.a
    public final void c() {
        bi biVar = this.b;
        if (biVar != null) {
            biVar.b();
        }
    }
}
