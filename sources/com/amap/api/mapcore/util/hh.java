package com.amap.api.mapcore.util;

import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.os.SystemClock;
import com.amap.api.mapcore.util.hi;
import com.amap.api.mapcore.util.ih;
import com.amap.api.maps.AMapException;
import java.util.Map;

/* compiled from: NetManger.java */
/* loaded from: classes.dex */
public final class hh extends hb {
    private static hh f;
    private ii g;
    private Handler h;

    public static hh b() {
        return a(true);
    }

    public static hh c() {
        return a(false);
    }

    private static synchronized hh a(boolean z) {
        try {
            hh hhVar = f;
            if (hhVar == null) {
                f = new hh(z);
            } else if (z && hhVar.g == null) {
                hhVar.g = ii.a(new ih.a().a("amap-netmanger-threadpool-%d").b());
            }
        } catch (Throwable th) {
            th.printStackTrace();
        }
        return f;
    }

    private hh(boolean z) {
        if (z) {
            try {
                this.g = ii.a(new ih.a().a("amap-netmanger-threadpool-%d").b());
            } catch (Throwable th) {
                gd.c(th, "NetManger", "NetManger1");
                th.printStackTrace();
                return;
            }
        }
        if (Looper.myLooper() == null) {
            this.h = new a(Looper.getMainLooper(), (byte) 0);
        } else {
            this.h = new a();
        }
    }

    @Override // com.amap.api.mapcore.util.hb
    @Deprecated
    public final byte[] a(hi hiVar) throws eu {
        try {
            hj hjVarA = a(hiVar, false);
            if (hjVarA != null) {
                return hjVarA.a;
            }
            return null;
        } catch (eu e) {
            throw e;
        } catch (Throwable th) {
            th.printStackTrace();
            gd.e().b(th, "NetManager", "makeSyncPostRequest");
            throw new eu(AMapException.ERROR_UNKNOWN);
        }
    }

    @Deprecated
    public static Map<String, String> e(hi hiVar, boolean z) throws eu {
        e(hiVar);
        hiVar.setHttpProtocol(z ? hi.c.HTTPS : hi.c.HTTP);
        Map<String, String> mapA = null;
        long jElapsedRealtime = 0;
        boolean z2 = false;
        if (c(hiVar)) {
            boolean zD = d(hiVar);
            try {
                jElapsedRealtime = SystemClock.elapsedRealtime();
                mapA = a(hiVar, b(hiVar, zD), d(hiVar, zD));
            } catch (eu e) {
                if (!zD) {
                    throw e;
                }
                z2 = true;
            }
        }
        if (mapA != null) {
            return mapA;
        }
        try {
            return a(hiVar, c(hiVar, z2), a(hiVar, jElapsedRealtime));
        } catch (eu e2) {
            throw e2;
        }
    }

    private static Map<String, String> a(hi hiVar, hi.b bVar, int i) throws eu {
        try {
            e(hiVar);
            hiVar.setDegradeType(bVar);
            hiVar.setReal_max_timeout(i);
            return new hf().a(hiVar);
        } catch (eu e) {
            throw e;
        } catch (Throwable th) {
            th.printStackTrace();
            throw new eu(AMapException.ERROR_UNKNOWN);
        }
    }

    @Deprecated
    private static hj f(hi hiVar, boolean z) throws eu {
        e(hiVar);
        hiVar.setHttpProtocol(z ? hi.c.HTTPS : hi.c.HTTP);
        hj hjVarB = null;
        long jElapsedRealtime = 0;
        boolean z2 = false;
        if (c(hiVar)) {
            boolean zD = d(hiVar);
            try {
                jElapsedRealtime = SystemClock.elapsedRealtime();
                hjVarB = b(hiVar, b(hiVar, zD), d(hiVar, zD));
            } catch (eu e) {
                if ((e.f() == 21 && hiVar.getDegradeAbility() == hi.a.INTERRUPT_IO) || !zD) {
                    throw e;
                }
                z2 = true;
            }
        }
        if (hjVarB != null && hjVarB.a != null && hjVarB.a.length > 0) {
            return hjVarB;
        }
        try {
            return b(hiVar, c(hiVar, z2), a(hiVar, jElapsedRealtime));
        } catch (eu e2) {
            throw e2;
        }
    }

    public static hj f(hi hiVar) throws eu {
        return f(hiVar, hiVar.isHttps());
    }

    private static hj b(hi hiVar, hi.b bVar, int i) throws eu {
        try {
            e(hiVar);
            hiVar.setDegradeType(bVar);
            hiVar.setReal_max_timeout(i);
            return new hf().b(hiVar);
        } catch (eu e) {
            throw e;
        } catch (Throwable th) {
            th.printStackTrace();
            throw new eu(AMapException.ERROR_UNKNOWN);
        }
    }

    /* compiled from: NetManger.java */
    static class a extends Handler {
        /* synthetic */ a(Looper looper, byte b) {
            this(looper);
        }

        private a(Looper looper) {
            super(looper);
        }

        public a() {
        }

        @Override // android.os.Handler
        public final void handleMessage(Message message) {
            try {
                int i = message.what;
                if (i == 0) {
                    Object obj = message.obj;
                } else {
                    if (i != 1) {
                        return;
                    }
                    Object obj2 = message.obj;
                }
            } catch (Throwable th) {
                th.printStackTrace();
            }
        }
    }
}
