package com.amap.api.mapcore.util;

import android.content.Context;
import android.util.Log;
import com.amap.api.maps.model.LatLng;
import com.amap.api.maps.model.MarkerOptions;
import com.amap.api.maps.model.PolygonOptions;
import com.amap.api.maps.model.PolylineOptions;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.json.JSONObject;

/* compiled from: LinkLogManager.java */
/* loaded from: classes.dex */
public final class dn {
    private static Map<String, Cdo> a = new ConcurrentHashMap();
    private static String b = "";

    public static void a(Context context) {
        if (context == null) {
            return;
        }
        try {
            b();
            ft.a(dl.a()).a(context.getApplicationContext());
        } catch (Throwable unused) {
        }
    }

    private static void b() {
        try {
            a.put("overlay", new dq());
            a.put("normal", new dp());
        } catch (Throwable unused) {
        }
    }

    public static void a(String str, String str2) {
        a(0, "normal", b, str, str2);
    }

    public static void b(String str, String str2) {
        a(1, "normal", b, str, str2);
    }

    private static void c(String str, String str2) {
        a(1, "overlay", b, str, str2);
    }

    private static void a(int i, String str, String str2, String str3, String str4) {
        Map<String, Cdo> map;
        Cdo cdo;
        try {
            String str5 = str3 + str4;
            if (dm.b) {
                a(i, str2, str5);
            }
            if (!dm.a || (map = a) == null || (cdo = map.get(str)) == null) {
                return;
            }
            cdo.a(i, str2, str5);
        } catch (Throwable unused) {
        }
    }

    public static void a(JSONObject jSONObject) {
        if (jSONObject == null) {
            return;
        }
        try {
            boolean zA = ew.a(jSONObject.optString("able", ""), false);
            boolean zA2 = ew.a(jSONObject.optString("mobile", ""), false);
            boolean zA3 = ew.a(jSONObject.optString("debugupload", ""), false);
            boolean zA4 = ew.a(jSONObject.optString("debugwrite", ""), false);
            boolean zA5 = ew.a(jSONObject.optString("forcedUpload", ""), false);
            dm.a = zA;
            boolean zA6 = ew.a(jSONObject.optString("di", ""), false);
            String strOptString = jSONObject.optString("dis", "");
            if (!zA6 || fi.f(strOptString)) {
                ft.a(dl.a()).a(zA, zA2, zA4, zA3, Arrays.asList(jSONObject.optString("filter", "").split(com.alipay.sdk.m.s.a.n)));
                if (zA5) {
                    ft.a(dl.a()).a(zA5);
                }
            }
        } catch (Throwable unused) {
        }
    }

    public static void a() {
        try {
            if (dm.a) {
                Iterator<Map.Entry<String, Cdo>> it = a.entrySet().iterator();
                while (it.hasNext()) {
                    it.next().getValue().a();
                }
            }
        } catch (Throwable unused) {
        }
    }

    private static void a(int i, String str, String str2) {
        if (i == 0) {
            Log.i("linklog", str + " " + str2);
        } else {
            Log.e("linklog", str + " " + str2);
        }
    }

    public static void a(String str, String str2, MarkerOptions markerOptions) {
        if (markerOptions != null) {
            c(str, str2 + " " + markerOptions.getPosition() + " " + markerOptions.getIcons());
        } else {
            c(str, str2);
        }
    }

    public static void a(String str, String str2, List<MarkerOptions> list) {
        if (list != null) {
            Iterator<MarkerOptions> it = list.iterator();
            while (it.hasNext()) {
                a(str, str2, it.next());
            }
        }
    }

    public static void a(String str, String str2, PolylineOptions polylineOptions) {
        if (polylineOptions != null) {
            StringBuilder sb = new StringBuilder();
            List<LatLng> points = polylineOptions.getPoints();
            if (points != null) {
                sb.append("points size =").append(points.size());
            }
            sb.append(";width=").append(polylineOptions.getWidth());
            sb.append(";color=").append(polylineOptions.getColor());
            sb.append(";visible=").append(polylineOptions.isVisible());
            c(str, str2 + " " + sb.toString());
            return;
        }
        c(str, str2);
    }

    public static void a(String str, String str2, PolygonOptions polygonOptions) {
        if (polygonOptions != null) {
            StringBuilder sb = new StringBuilder();
            List<LatLng> points = polygonOptions.getPoints();
            if (points != null) {
                sb.append("points size =").append(points.size());
            }
            sb.append(";width=").append(polygonOptions.getStrokeWidth());
            sb.append(";fillColor=").append(polygonOptions.getFillColor());
            sb.append(";strokeColor=").append(polygonOptions.getStrokeColor());
            sb.append(";visible=").append(polygonOptions.isVisible());
            c(str, str2 + " " + sb.toString());
            return;
        }
        c(str, str2);
    }
}
