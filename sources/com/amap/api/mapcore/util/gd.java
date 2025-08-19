package com.amap.api.mapcore.util;

import android.content.Context;
import android.os.Looper;
import java.lang.Thread;
import java.lang.ref.WeakReference;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/* compiled from: SDKLogHandler.java */
/* loaded from: classes.dex */
public final class gd extends ga implements Thread.UncaughtExceptionHandler {
    private static ExecutorService e;
    private static WeakReference<Context> g;
    private Context d;
    private static Set<Integer> f = Collections.synchronizedSet(new HashSet());
    private static final ThreadFactory h = new ThreadFactory() { // from class: com.amap.api.mapcore.util.gd.2
        private final AtomicInteger a = new AtomicInteger(1);

        @Override // java.util.concurrent.ThreadFactory
        public final Thread newThread(Runnable runnable) {
            return new Thread(runnable, "pama#" + this.a.getAndIncrement()) { // from class: com.amap.api.mapcore.util.gd.2.1
                @Override // java.lang.Thread, java.lang.Runnable
                public final void run() {
                    try {
                        super.run();
                    } catch (Throwable unused) {
                    }
                }
            };
        }
    };

    public static void a(Context context) {
        if (context == null) {
            return;
        }
        try {
            g = new WeakReference<>(context.getApplicationContext());
        } catch (Throwable unused) {
        }
    }

    public static synchronized gd a(Context context, fh fhVar) throws eu {
        try {
            if (fhVar == null) {
                throw new eu("sdk info is null");
            }
            if (fhVar.a() == null || "".equals(fhVar.a())) {
                throw new eu("sdk name is invalid");
            }
            try {
            } catch (Throwable th) {
                th.printStackTrace();
            }
            if (!f.add(Integer.valueOf(fhVar.hashCode()))) {
                return (gd) ga.a;
            }
            if (ga.a == null) {
                ga.a = new gd(context);
            } else {
                ga.a.c = false;
            }
            ga.a.a(fhVar, ga.a.c);
            return (gd) ga.a;
        } catch (Throwable th2) {
            throw th2;
        }
    }

    public static synchronized void b() {
        try {
            ExecutorService executorService = e;
            if (executorService != null) {
                executorService.shutdown();
            }
            gy.a();
        } catch (Throwable th) {
            th.printStackTrace();
        }
        try {
            if (ga.a != null && Thread.getDefaultUncaughtExceptionHandler() == ga.a && ga.a.b != null) {
                Thread.setDefaultUncaughtExceptionHandler(ga.a.b);
            }
            ga.a = null;
        } catch (Throwable th2) {
            th2.printStackTrace();
        }
    }

    @Override // com.amap.api.mapcore.util.ga
    protected final void a(fh fhVar, String str, String str2) {
        ge.a(fhVar, this.d, str2, str);
    }

    @Override // com.amap.api.mapcore.util.ga
    protected final void a(Throwable th, int i, String str, String str2) {
        ge.a(this.d, th, i, str, str2);
    }

    public static void a(Context context, fh fhVar, String str, String str2, String str3) {
        ge.a(context, fhVar, str, 0, str2, str3);
    }

    public static void b(Context context, fh fhVar, String str, String str2, String str3) {
        ge.a(context, fhVar, str, 1, str2, str3);
    }

    @Override // com.amap.api.mapcore.util.ga
    protected final void a() {
        gb.a(this.d);
    }

    @Override // java.lang.Thread.UncaughtExceptionHandler
    public final void uncaughtException(Thread thread, Throwable th) {
        if (th == null) {
            return;
        }
        a(th, 0, null, null);
        if (this.b != null) {
            try {
                Thread.setDefaultUncaughtExceptionHandler(this.b);
            } catch (Throwable unused) {
            }
            this.b.uncaughtException(thread, th);
        }
    }

    @Override // com.amap.api.mapcore.util.ga
    protected final void a(final fh fhVar, final boolean z) {
        try {
            ii.a().a(new ij() { // from class: com.amap.api.mapcore.util.gd.1
                @Override // com.amap.api.mapcore.util.ij
                public final void runTask() {
                    try {
                        synchronized (Looper.getMainLooper()) {
                            gb.a(fhVar);
                        }
                        if (z) {
                            ge.a(gd.this.d);
                        }
                    } catch (Throwable th) {
                        th.printStackTrace();
                    }
                }
            });
        } catch (RejectedExecutionException unused) {
        } catch (Throwable th) {
            th.printStackTrace();
        }
    }

    public final void b(Throwable th, String str, String str2) {
        try {
            a(th, 1, str, str2);
        } catch (Throwable th2) {
            th2.printStackTrace();
        }
    }

    private gd(Context context) {
        this.d = context;
        try {
            this.b = Thread.getDefaultUncaughtExceptionHandler();
            if (this.b == null) {
                Thread.setDefaultUncaughtExceptionHandler(this);
                this.c = true;
                return;
            }
            String string = this.b.toString();
            if (!string.startsWith("com.amap.apis.utils.core.dynamiccore") && (string.indexOf("com.amap.api") != -1 || string.indexOf("com.loc") != -1)) {
                this.c = false;
            } else {
                Thread.setDefaultUncaughtExceptionHandler(this);
                this.c = true;
            }
        } catch (Throwable th) {
            th.printStackTrace();
        }
    }

    public static void c() {
        WeakReference<Context> weakReference = g;
        if (weakReference != null && weakReference.get() != null) {
            gb.a(g.get());
        } else if (ga.a != null) {
            ga.a.a();
        }
    }

    public static void c(Throwable th, String str, String str2) {
        try {
            if (ga.a != null) {
                ga.a.a(th, 1, str, str2);
            }
        } catch (Throwable unused) {
        }
    }

    public static void a(fh fhVar, String str, String str2, String str3, String str4, String str5) {
        try {
            if (ga.a != null) {
                StringBuilder sb = new StringBuilder("path:");
                sb.append(str).append(",type:").append(str2).append(",gsid:").append(str3).append(",csid:").append(str4).append(",code:").append(str5);
                ga.a.a(fhVar, sb.toString(), "networkError");
            }
        } catch (Throwable unused) {
        }
    }

    public static void b(fh fhVar, String str, String str2) {
        try {
            if (ga.a != null) {
                ga.a.a(fhVar, str, str2);
            }
        } catch (Throwable unused) {
        }
    }

    public static void a(fh fhVar, String str, eu euVar) {
        a(fhVar, str, euVar.c(), euVar.d(), euVar.e(), euVar.b());
    }

    @Deprecated
    public static synchronized ExecutorService d() {
        try {
            ExecutorService executorService = e;
            if (executorService == null || executorService.isShutdown()) {
                e = new ThreadPoolExecutor(1, 1, 0L, TimeUnit.MILLISECONDS, new LinkedBlockingQueue(256), h);
            }
        } catch (Throwable unused) {
        }
        return e;
    }

    public static synchronized gd e() {
        return (gd) ga.a;
    }
}
