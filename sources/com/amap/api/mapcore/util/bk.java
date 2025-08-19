package com.amap.api.mapcore.util;

import android.content.Context;
import com.amap.api.mapcore.util.ew;
import com.amap.api.maps.AMapException;
import java.util.Map;
import org.json.JSONObject;

/* compiled from: AbstractProtocalHandler.java */
/* loaded from: classes.dex */
public abstract class bk<T, V> {
    protected T a;
    protected int b = 3;
    protected Context c;

    protected abstract V a(JSONObject jSONObject) throws AMapException;

    protected abstract String a();

    protected abstract JSONObject a(ew.a aVar);

    protected abstract Map<String, String> b();

    public bk(Context context, T t) {
        a(context, t);
    }

    private void a(Context context, T t) {
        this.c = context;
        this.a = t;
    }

    public final V c() throws AMapException {
        if (this.a != null) {
            return d();
        }
        return null;
    }

    private V d() throws AMapException {
        int i;
        String str;
        AMapException aMapException;
        int i2 = 0;
        V vA = null;
        ew.a aVarA = null;
        while (i2 < this.b) {
            try {
                aVarA = ew.a(this.c, dl.a(), a(), b());
                vA = a(a(aVarA));
                i2 = this.b;
            } finally {
                if (i2 < i) {
                    continue;
                }
            }
        }
        return vA;
    }
}
