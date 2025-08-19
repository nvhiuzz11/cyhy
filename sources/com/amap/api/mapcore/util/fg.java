package com.amap.api.mapcore.util;

import android.content.Context;
import android.os.Build;
import java.net.Proxy;
import java.net.ProxySelector;
import java.net.URI;
import java.util.List;

/* compiled from: ProxyUtil.java */
/* loaded from: classes.dex */
public final class fg {
    public static Proxy a(Context context) {
        Proxy proxyB;
        try {
            if (Build.VERSION.SDK_INT >= 11) {
                proxyB = a(context, new URI("http://restsdk.amap.com"));
            } else {
                proxyB = b(context);
            }
            return proxyB;
        } catch (Throwable th) {
            gd.c(th, "pu", "gp");
            return null;
        }
    }

    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Removed duplicated region for block: B:114:0x0161 A[Catch: all -> 0x015d, TRY_LEAVE, TryCatch #11 {all -> 0x015d, blocks: (B:107:0x0152, B:114:0x0161), top: B:133:0x0152 }] */
    /* JADX WARN: Removed duplicated region for block: B:126:0x00bd A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:128:0x0146 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:131:0x00d8 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:133:0x0152 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:30:0x0078 A[PHI: r11
      0x0078: PHI (r11v29 java.lang.String) = (r11v24 java.lang.String), (r11v33 java.lang.String) binds: [B:49:0x00af, B:29:0x0076] A[DONT_GENERATE, DONT_INLINE]] */
    /* JADX WARN: Removed duplicated region for block: B:31:0x007b A[PHI: r10 r11
      0x007b: PHI (r10v11 int) = (r10v10 int), (r10v13 int) binds: [B:49:0x00af, B:29:0x0076] A[DONT_GENERATE, DONT_INLINE]
      0x007b: PHI (r11v28 java.lang.String) = (r11v24 java.lang.String), (r11v33 java.lang.String) binds: [B:49:0x00af, B:29:0x0076] A[DONT_GENERATE, DONT_INLINE]] */
    /* JADX WARN: Removed duplicated region for block: B:55:0x00b8  */
    /* JADX WARN: Removed duplicated region for block: B:76:0x00f3 A[Catch: all -> 0x0176, TryCatch #9 {all -> 0x0176, blocks: (B:65:0x00ce, B:74:0x00e8, B:76:0x00f3, B:78:0x0107, B:80:0x010d, B:85:0x011b, B:88:0x0122, B:90:0x0128, B:92:0x012e, B:97:0x013c), top: B:130:0x0028 }] */
    /* JADX WARN: Removed duplicated region for block: B:99:0x0143  */
    /* JADX WARN: Type inference failed for: r0v33, types: [java.lang.String] */
    /* JADX WARN: Type inference failed for: r10v14, types: [java.util.Locale] */
    /* JADX WARN: Type inference failed for: r10v15 */
    /* JADX WARN: Type inference failed for: r10v16 */
    /* JADX WARN: Type inference failed for: r10v17 */
    /* JADX WARN: Type inference failed for: r10v18 */
    /* JADX WARN: Type inference failed for: r10v5 */
    /* JADX WARN: Type inference failed for: r10v8, types: [int] */
    /* JADX WARN: Type inference failed for: r12v2 */
    /* JADX WARN: Type inference failed for: r12v3 */
    /* JADX WARN: Type inference failed for: r12v4, types: [int] */
    /* JADX WARN: Type inference failed for: r12v5 */
    /* JADX WARN: Type inference failed for: r9v0, types: [android.content.ContentResolver, android.database.Cursor] */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    private static java.net.Proxy b(android.content.Context r19) {
        /*
            Method dump skipped, instructions count: 389
            To view this dump change 'Code comments level' option to 'DEBUG'
        */
        throw new UnsupportedOperationException("Method not decompiled: com.amap.api.mapcore.util.fg.b(android.content.Context):java.net.Proxy");
    }

    private static String a(String str) {
        return fi.c(str);
    }

    private static String a() {
        String defaultHost;
        try {
            defaultHost = android.net.Proxy.getDefaultHost();
        } catch (Throwable th) {
            gd.c(th, "pu", "gdh");
            defaultHost = null;
        }
        return defaultHost == null ? "null" : defaultHost;
    }

    private static Proxy a(Context context, URI uri) {
        Proxy proxy;
        if (c(context)) {
            try {
                List<Proxy> listSelect = ProxySelector.getDefault().select(uri);
                if (listSelect == null || listSelect.isEmpty() || (proxy = listSelect.get(0)) == null) {
                    return null;
                }
                if (proxy.type() == Proxy.Type.DIRECT) {
                    return null;
                }
                return proxy;
            } catch (Throwable th) {
                gd.c(th, "pu", "gpsc");
            }
        }
        return null;
    }

    private static boolean c(Context context) {
        return ez.n(context) == 0;
    }

    private static int b() {
        try {
            return android.net.Proxy.getDefaultPort();
        } catch (Throwable th) {
            gd.c(th, "pu", "gdp");
            return -1;
        }
    }
}
