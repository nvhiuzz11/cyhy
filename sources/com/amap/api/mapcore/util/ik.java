package com.amap.api.mapcore.util;

import com.amap.api.mapcore.util.ij;
import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Future;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/* compiled from: BasePool.java */
/* loaded from: classes.dex */
public abstract class ik {
    protected ThreadPoolExecutor a;
    private ConcurrentHashMap<ij, Future<?>> c = new ConcurrentHashMap<>();
    protected ij.a b = new ij.a() { // from class: com.amap.api.mapcore.util.ik.1
        @Override // com.amap.api.mapcore.util.ij.a
        public final void a(ij ijVar) {
            ik.this.a(ijVar, false);
        }

        @Override // com.amap.api.mapcore.util.ij.a
        public final void b(ij ijVar) {
            ik.this.a(ijVar, true);
        }
    };

    private synchronized boolean b(ij ijVar) {
        boolean zContainsKey;
        try {
            zContainsKey = this.c.containsKey(ijVar);
        } catch (Throwable th) {
            gd.c(th, "TPool", "contain");
            th.printStackTrace();
            zContainsKey = false;
        }
        return zContainsKey;
    }

    private synchronized void a(ij ijVar, Future<?> future) {
        try {
            this.c.put(ijVar, future);
        } catch (Throwable th) {
            gd.c(th, "TPool", "addQueue");
            th.printStackTrace();
        }
    }

    protected final synchronized void a(ij ijVar, boolean z) {
        try {
            Future<?> futureRemove = this.c.remove(ijVar);
            if (z && futureRemove != null) {
                futureRemove.cancel(true);
            }
        } catch (Throwable th) {
            gd.c(th, "TPool", "removeQueue");
            th.printStackTrace();
        }
    }

    public final void a(ij ijVar) {
        ThreadPoolExecutor threadPoolExecutor;
        if (b(ijVar) || (threadPoolExecutor = this.a) == null || threadPoolExecutor.isShutdown()) {
            return;
        }
        ijVar.f = this.b;
        try {
            Future<?> futureSubmit = this.a.submit(ijVar);
            if (futureSubmit == null) {
                return;
            }
            a(ijVar, futureSubmit);
        } catch (RejectedExecutionException e) {
            gd.c(e, "TPool", "addTask");
        }
    }

    public final void a(long j, TimeUnit timeUnit) throws InterruptedException {
        try {
            ThreadPoolExecutor threadPoolExecutor = this.a;
            if (threadPoolExecutor != null) {
                threadPoolExecutor.awaitTermination(j, timeUnit);
            }
        } catch (InterruptedException unused) {
        }
    }

    public final void c() {
        try {
            Iterator<Map.Entry<ij, Future<?>>> it = this.c.entrySet().iterator();
            while (it.hasNext()) {
                Future<?> future = this.c.get(it.next().getKey());
                if (future != null) {
                    try {
                        future.cancel(true);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }
            this.c.clear();
        } catch (Throwable th) {
            gd.c(th, "TPool", "destroy");
            th.printStackTrace();
        }
        ThreadPoolExecutor threadPoolExecutor = this.a;
        if (threadPoolExecutor != null) {
            threadPoolExecutor.shutdown();
        }
    }
}
