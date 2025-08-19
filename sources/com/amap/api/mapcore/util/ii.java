package com.amap.api.mapcore.util;

import com.amap.api.mapcore.util.ih;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/* compiled from: ThreadPool.java */
/* loaded from: classes.dex */
public final class ii extends ik {
    private static ii c = new ii(new ih.a().a("amap-global-threadPool").b());

    public static ii a() {
        return c;
    }

    public static ii a(ih ihVar) {
        return new ii(ihVar);
    }

    private ii(ih ihVar) {
        try {
            this.a = new ThreadPoolExecutor(ihVar.a(), ihVar.b(), ihVar.d(), TimeUnit.SECONDS, ihVar.c(), ihVar);
            this.a.allowCoreThreadTimeOut(true);
        } catch (Throwable th) {
            gd.c(th, "TPool", "ThreadPool");
            th.printStackTrace();
        }
    }

    @Deprecated
    public static synchronized ii b() {
        if (c == null) {
            c = new ii(new ih.a().b());
        }
        return c;
    }
}
