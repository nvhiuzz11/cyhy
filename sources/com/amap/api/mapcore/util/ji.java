package com.amap.api.mapcore.util;

import com.amap.api.mapcore.util.fh;
import com.autonavi.amap.mapcore.Inner_3dMap_location;
import com.tencent.connect.common.Constants;

/* compiled from: Util.java */
/* loaded from: classes.dex */
public final class ji {
    private static final String[] b = {"com.amap.api.maps", "com.amap.api.mapcore", "com.autonavi.amap.mapcore", "com.amap.api.3dmap.admic", "com.amap.api.trace", "com.amap.api.trace.core"};
    private static final String[] c = {"com.amap.api.mapcore2d", "com.amap.api.maps2d"};
    private static final String[] d = {"com.amap.trace"};
    static fh a = null;

    public static fh a() throws eu {
        Class<?> cls;
        Class<?> cls2;
        fh.a aVarA;
        fh fhVar = a;
        if (fhVar != null) {
            return fhVar;
        }
        try {
            cls = Class.forName("com.amap.api.maps.MapsInitializer");
        } catch (Throwable unused) {
            cls = null;
        }
        try {
            if (cls != null) {
                String str = (String) iv.a(cls, "getVersion", (Object[]) null, (Class<?>[]) null);
                aVarA = new fh.a("3dmap", str, "AMAP_SDK_Android_Map_".concat(String.valueOf(str))).a(b);
            } else {
                cls = Class.forName("com.amap.api.maps2d.MapsInitializer");
                String str2 = (String) iv.a(cls, "getVersion", (Object[]) null, (Class<?>[]) null);
                aVarA = new fh.a("2dmap", str2, "AMAP_SDK_Android_2DMap_".concat(String.valueOf(str2))).a(c);
            }
            a = aVarA.a();
        } catch (Throwable unused2) {
        }
        if (cls == null) {
            try {
                cls2 = Class.forName("com.amap.trace.AMapTraceClient");
            } catch (Throwable unused3) {
                cls2 = null;
            }
            if (cls2 != null) {
                try {
                    String str3 = (String) iv.a(cls2, "getVersion", (Object[]) null, (Class<?>[]) null);
                    a = new fh.a("trace", str3, "AMAP_TRACE_Android_".concat(String.valueOf(str3))).a(d).a();
                } catch (Throwable unused4) {
                }
            }
        }
        return a;
    }

    public static boolean a(je jeVar) {
        if (jeVar == null || jeVar.d().equals(Constants.VIA_SHARE_TYPE_PUBLISHVIDEO) || jeVar.d().equals("5") || jeVar.d().equals(Constants.VIA_SHARE_TYPE_INFO)) {
            return false;
        }
        return a((Inner_3dMap_location) jeVar);
    }

    public static boolean a(Inner_3dMap_location inner_3dMap_location) {
        double longitude = inner_3dMap_location.getLongitude();
        double latitude = inner_3dMap_location.getLatitude();
        return !(longitude == 0.0d && latitude == 0.0d) && longitude <= 180.0d && latitude <= 90.0d && longitude >= -180.0d && latitude >= -90.0d;
    }
}
