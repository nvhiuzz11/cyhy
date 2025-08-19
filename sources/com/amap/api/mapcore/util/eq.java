package com.amap.api.mapcore.util;

import android.content.Context;
import android.os.Handler;
import com.amap.api.maps.model.LatLng;
import com.amap.api.trace.TraceLocation;
import java.util.ArrayList;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/* compiled from: TraceHandlerAbstract.java */
/* loaded from: classes.dex */
public final class eq extends eo<List<TraceLocation>, List<LatLng>> implements Runnable {
    private List<TraceLocation> j;
    private Handler k;
    private int l;
    private int m;
    private String n;

    @Override // com.amap.api.mapcore.util.hi
    public final boolean isSupportIPV6() {
        return true;
    }

    @Override // com.amap.api.mapcore.util.eo, com.amap.api.mapcore.util.en
    protected final /* synthetic */ Object a(String str) throws em {
        return b(str);
    }

    public eq(Context context, Handler handler, List<TraceLocation> list, String str, int i, int i2) {
        super(context, list);
        this.j = list;
        this.k = handler;
        this.m = i;
        this.l = i2;
        this.n = str;
    }

    @Override // com.amap.api.mapcore.util.eo, com.amap.api.mapcore.util.en
    protected final String c() throws JSONException {
        long time;
        JSONArray jSONArray = new JSONArray();
        long j = 0;
        for (int i = 0; i < this.j.size(); i++) {
            TraceLocation traceLocation = this.j.get(i);
            JSONObject jSONObject = new JSONObject();
            try {
                jSONObject.put("x", traceLocation.getLongitude());
                jSONObject.put("y", traceLocation.getLatitude());
                jSONObject.put("ag", (int) traceLocation.getBearing());
                time = traceLocation.getTime();
            } catch (JSONException e) {
                e.printStackTrace();
            }
            if (i == 0) {
                if (time == 0) {
                    time = (System.currentTimeMillis() - 10000) / 1000;
                }
                jSONObject.put("tm", time / 1000);
            } else {
                if (time != 0) {
                    long j2 = time - j;
                    if (j2 < 1000) {
                        jSONObject.put("tm", 1);
                    } else {
                        jSONObject.put("tm", j2 / 1000);
                    }
                } else {
                    jSONObject.put("tm", 1);
                }
                jSONArray.put(jSONObject);
            }
            j = time;
            jSONObject.put("sp", (int) traceLocation.getSpeed());
            jSONArray.put(jSONObject);
        }
        this.h = getURL() + com.alipay.sdk.m.s.a.n + jSONArray.toString();
        return jSONArray.toString();
    }

    private static List<LatLng> b(String str) throws em {
        JSONObject jSONObject;
        JSONArray jSONArrayOptJSONArray;
        ArrayList arrayList = new ArrayList();
        try {
            jSONObject = new JSONObject(str);
        } catch (JSONException e) {
            e.printStackTrace();
        } catch (Throwable th) {
            th.printStackTrace();
        }
        if (jSONObject.has("data") && (jSONArrayOptJSONArray = jSONObject.optJSONObject("data").optJSONArray("points")) != null && jSONArrayOptJSONArray.length() != 0) {
            for (int i = 0; i < jSONArrayOptJSONArray.length(); i++) {
                JSONObject jSONObjectOptJSONObject = jSONArrayOptJSONArray.optJSONObject(i);
                arrayList.add(new LatLng(Double.parseDouble(jSONObjectOptJSONObject.optString("y")), Double.parseDouble(jSONObjectOptJSONObject.optString("x"))));
            }
            return arrayList;
        }
        return arrayList;
    }

    @Override // java.lang.Runnable
    public final void run() {
        new ArrayList();
        try {
            try {
                es.a().a(this.n, this.l, d());
                es.a().a(this.n).a(this.k);
            } catch (em e) {
                es.a();
                es.a(this.k, this.m, e.a());
            }
        } catch (Throwable th) {
            th.printStackTrace();
        }
    }

    @Override // com.amap.api.mapcore.util.hi
    public final String getURL() {
        String str = "key=" + ev.f(this.g);
        String strA = ey.a();
        return "http://restsdk.amap.com/v4/grasproad/driving?" + str + "&ts=".concat(String.valueOf(strA)) + "&scode=".concat(String.valueOf(ey.a(this.g, strA, str)));
    }

    @Override // com.amap.api.mapcore.util.hi
    public final String getIPV6URL() {
        return dl.a(getURL());
    }
}
