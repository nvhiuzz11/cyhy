package com.amap.api.mapcore.util;

import android.content.Context;
import android.text.TextUtils;
import com.amap.api.mapcore.util.fh;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/* compiled from: SDKSPUtil.java */
/* loaded from: classes.dex */
public final class il {
    private fh a;

    public il(String str) {
        this.a = null;
        try {
            this.a = new fh.a(str, "1.0", "1.0.0").a(new String[]{"info"}).a();
        } catch (eu unused) {
        }
    }

    public final void a(Context context, fh fhVar) {
        if (fhVar == null) {
            return;
        }
        ArrayList arrayList = new ArrayList();
        arrayList.add(fhVar);
        String string = a(arrayList).toString();
        if (TextUtils.isEmpty(string)) {
            return;
        }
        gp.a(context, this.a, "rbck", string);
    }

    public final List<fh> a(Context context) {
        try {
            return a(new JSONArray(gp.a(context, this.a, "rbck")));
        } catch (JSONException unused) {
            return new ArrayList();
        }
    }

    private static JSONArray a(List<fh> list) {
        if (list.size() == 0) {
            return new JSONArray();
        }
        JSONArray jSONArray = new JSONArray();
        Iterator<fh> it = list.iterator();
        while (it.hasNext()) {
            jSONArray.put(a(it.next()));
        }
        return jSONArray;
    }

    private static JSONObject a(fh fhVar) throws JSONException {
        JSONObject jSONObject = new JSONObject();
        try {
            jSONObject.put("a", fhVar.a());
            jSONObject.put("b", fhVar.b());
            jSONObject.put("c", fhVar.c());
            JSONArray jSONArray = new JSONArray();
            for (int i = 0; fhVar.g() != null && i < fhVar.g().length; i++) {
                jSONArray.put(fhVar.g()[i]);
            }
            jSONObject.put("d", jSONArray);
        } catch (JSONException e) {
            e.printStackTrace();
        }
        return jSONObject;
    }

    private static fh a(JSONObject jSONObject) {
        if (jSONObject == null) {
            return null;
        }
        try {
            String strOptString = jSONObject.optString("a");
            String strOptString2 = jSONObject.optString("b");
            String strOptString3 = jSONObject.optString("c");
            ArrayList arrayList = new ArrayList();
            JSONArray jSONArrayOptJSONArray = jSONObject.optJSONArray("d");
            for (int i = 0; i < jSONArrayOptJSONArray.length(); i++) {
                arrayList.add(jSONArrayOptJSONArray.getString(i));
            }
            return new fh.a(strOptString, strOptString2, strOptString).a(strOptString3).a((String[]) arrayList.toArray(new String[0])).a();
        } catch (Throwable unused) {
            return null;
        }
    }

    private static List<fh> a(JSONArray jSONArray) {
        if (jSONArray.length() == 0) {
            return new ArrayList();
        }
        ArrayList arrayList = new ArrayList();
        for (int i = 0; i < jSONArray.length(); i++) {
            fh fhVarA = null;
            try {
                fhVarA = a(jSONArray.getJSONObject(i));
            } catch (JSONException unused) {
            }
            if (fhVarA != null) {
                arrayList.add(fhVarA);
            }
        }
        return arrayList;
    }
}
