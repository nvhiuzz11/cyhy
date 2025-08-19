package com.amap.api.mapcore.util;

import com.amap.api.mapcore.util.ih;
import java.util.concurrent.BlockingQueue;

/* compiled from: ThreadUtilPoolFactory.java */
/* loaded from: classes.dex */
public final class dk {
    public static ii a(String str) {
        return ii.a(new ih.a().a(str).b());
    }

    public static ii a(int i, BlockingQueue<Runnable> blockingQueue, String str) {
        return ii.a(new ih.a().a().a(i).a(blockingQueue).a(str).b());
    }
}
