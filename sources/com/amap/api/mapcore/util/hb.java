package com.amap.api.mapcore.util;

import android.os.SystemClock;
import android.text.TextUtils;
import com.amap.api.mapcore.util.hi;
import com.amap.api.maps.AMapException;
import java.net.URL;
import java.net.URLConnection;
import java.util.HashMap;

/* compiled from: BaseNetManager.java */
/* loaded from: classes.dex */
public class hb {
    public static int a = 0;
    public static String b = "";
    public static HashMap<String, String> c;
    public static HashMap<String, String> d;
    public static HashMap<String, String> e;
    private static hb f;

    /* compiled from: BaseNetManager.java */
    public interface a {
        URLConnection a();
    }

    public hb() {
        ew.d();
    }

    public static hb a() {
        if (f == null) {
            f = new hb();
        }
        return f;
    }

    @Deprecated
    public byte[] a(hi hiVar) throws eu {
        try {
            hj hjVarA = a(hiVar, false);
            if (hjVarA != null) {
                return hjVarA.a;
            }
            return null;
        } catch (eu e2) {
            throw e2;
        } catch (Throwable th) {
            ga.a(th, "bm", com.alipay.sdk.m.o.a.a);
            throw new eu(AMapException.ERROR_UNKNOWN);
        }
    }

    @Deprecated
    public static hj a(hi hiVar, boolean z) throws eu {
        e(hiVar);
        hiVar.setHttpProtocol(z ? hi.c.HTTPS : hi.c.HTTP);
        hj hjVarA = null;
        long jElapsedRealtime = 0;
        boolean z2 = false;
        if (c(hiVar)) {
            boolean zD = d(hiVar);
            try {
                jElapsedRealtime = SystemClock.elapsedRealtime();
                hjVarA = a(hiVar, b(hiVar, zD), d(hiVar, zD));
            } catch (eu e2) {
                if ((e2.f() == 21 && hiVar.getDegradeAbility() == hi.a.INTERRUPT_IO) || !zD) {
                    throw e2;
                }
                z2 = true;
            }
        }
        if (hjVarA != null && hjVarA.a != null && hjVarA.a.length > 0) {
            return hjVarA;
        }
        try {
            return a(hiVar, c(hiVar, z2), a(hiVar, jElapsedRealtime));
        } catch (eu e3) {
            throw e3;
        }
    }

    public static hj b(hi hiVar) throws eu {
        return a(hiVar, hiVar.isHttps());
    }

    private static hj a(hi hiVar, hi.b bVar, int i) throws eu {
        try {
            e(hiVar);
            hiVar.setDegradeType(bVar);
            hiVar.setReal_max_timeout(i);
            return new hf().c(hiVar);
        } catch (eu e2) {
            throw e2;
        } catch (Throwable th) {
            th.printStackTrace();
            throw new eu(AMapException.ERROR_UNKNOWN);
        }
    }

    protected static hi.b b(hi hiVar, boolean z) {
        if (hiVar.getDegradeAbility() == hi.a.FIX) {
            return hi.b.FIX_NONDEGRADE;
        }
        if (hiVar.getDegradeAbility() == hi.a.SINGLE) {
            return hi.b.NEVER_GRADE;
        }
        return z ? hi.b.FIRST_NONDEGRADE : hi.b.NEVER_GRADE;
    }

    protected static hi.b c(hi hiVar, boolean z) {
        return hiVar.getDegradeAbility() == hi.a.FIX ? z ? hi.b.FIX_DEGRADE_BYERROR : hi.b.FIX_DEGRADE_ONLY : z ? hi.b.DEGRADE_BYERROR : hi.b.DEGRADE_ONLY;
    }

    protected static boolean c(hi hiVar) throws eu {
        e(hiVar);
        try {
            String ipv6url = hiVar.getIPV6URL();
            if (TextUtils.isEmpty(ipv6url)) {
                return false;
            }
            String host = new URL(ipv6url).getHost();
            if (!TextUtils.isEmpty(hiVar.getIPDNSName())) {
                host = hiVar.getIPDNSName();
            }
            return ew.d(host);
        } catch (Throwable unused) {
            return true;
        }
    }

    protected static boolean d(hi hiVar) throws eu {
        e(hiVar);
        if (!c(hiVar)) {
            return true;
        }
        if (hiVar.getURL().equals(hiVar.getIPV6URL()) || hiVar.getDegradeAbility() == hi.a.SINGLE) {
            return false;
        }
        return ew.h;
    }

    protected static int d(hi hiVar, boolean z) {
        try {
            e(hiVar);
            int conntectionTimeout = hiVar.getConntectionTimeout();
            int i = ew.e;
            if (hiVar.getDegradeAbility() != hi.a.FIX) {
                if (hiVar.getDegradeAbility() != hi.a.SINGLE && conntectionTimeout >= i && z) {
                    return i;
                }
            }
            return conntectionTimeout;
        } catch (Throwable unused) {
            return 5000;
        }
    }

    protected static int a(hi hiVar, long j) {
        try {
            e(hiVar);
            long jElapsedRealtime = 0;
            if (j != 0) {
                jElapsedRealtime = SystemClock.elapsedRealtime() - j;
            }
            int conntectionTimeout = hiVar.getConntectionTimeout();
            if (hiVar.getDegradeAbility() != hi.a.FIX && hiVar.getDegradeAbility() != hi.a.SINGLE) {
                long j2 = conntectionTimeout;
                if (jElapsedRealtime < j2) {
                    long j3 = j2 - jElapsedRealtime;
                    if (j3 >= 1000) {
                        return (int) j3;
                    }
                }
                return Math.min(1000, hiVar.getConntectionTimeout());
            }
            return conntectionTimeout;
        } catch (Throwable unused) {
            return 5000;
        }
    }

    protected static void e(hi hiVar) throws eu {
        if (hiVar == null) {
            throw new eu("requeust is null");
        }
        if (hiVar.getURL() == null || "".equals(hiVar.getURL())) {
            throw new eu("request url is empty");
        }
    }
}
