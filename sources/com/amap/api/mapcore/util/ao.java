package com.amap.api.mapcore.util;

import android.content.Context;
import com.amap.api.mapcore.util.ew;
import com.amap.api.maps.AMapException;
import java.util.Hashtable;
import java.util.Map;
import org.json.JSONObject;

/* compiled from: OfflineInitHandlerAbstract.java */
/* loaded from: classes.dex */
public final class ao extends bk<String, an> {
    @Override // com.amap.api.mapcore.util.bk
    protected final /* synthetic */ an a(JSONObject jSONObject) throws AMapException {
        return b(jSONObject);
    }

    public ao(Context context, String str) {
        super(context, str);
    }

    @Override // com.amap.api.mapcore.util.bk
    protected final JSONObject a(ew.a aVar) {
        if (aVar == null || aVar.f == null) {
            return null;
        }
        return aVar.f.optJSONObject("016");
    }

    @Override // com.amap.api.mapcore.util.bk
    protected final String a() {
        return "016";
    }

    @Override // com.amap.api.mapcore.util.bk
    protected final Map<String, String> b() {
        Hashtable hashtable = new Hashtable(16);
        hashtable.put("mapver", this.a);
        return hashtable;
    }

    private static an b(JSONObject jSONObject) throws AMapException {
        an anVar = new an();
        try {
            String strOptString = jSONObject.optString("update", "");
            if (strOptString.equals("0")) {
                anVar.a(false);
            } else if (strOptString.equals("1")) {
                anVar.a(true);
            }
            anVar.a(jSONObject.optString("version", ""));
        } catch (Throwable th) {
            gd.c(th, "OfflineInitHandlerAbstract", "loadData parseJson");
        }
        return anVar;
    }
}
