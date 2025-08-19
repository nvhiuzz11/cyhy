package com.amap.api.mapcore.util;

import android.content.Context;
import android.os.Message;
import android.text.TextUtils;
import android.util.Pair;
import com.amap.api.mapcore.util.ew;
import com.amap.api.mapcore.util.k;
import com.amap.api.maps.MapsInitializer;
import com.autonavi.amap.mapcore.AMapEngineUtils;
import com.autonavi.base.amap.api.mapcore.IAMapDelegate;
import com.autonavi.base.amap.mapcore.tools.GLFileUtil;
import java.lang.ref.WeakReference;
import java.util.Map;
import org.json.JSONObject;

/* compiled from: AuthTask.java */
/* loaded from: classes.dex */
public final class j extends Thread {
    WeakReference<IAMapDelegate> a;
    private Context b;

    public j(Context context, IAMapDelegate iAMapDelegate) {
        this.a = null;
        this.b = context;
        this.a = new WeakReference<>(iAMapDelegate);
    }

    @Override // java.lang.Thread, java.lang.Runnable
    public final void run() {
        JSONObject jSONObjectOptJSONObject;
        WeakReference<IAMapDelegate> weakReference;
        WeakReference<IAMapDelegate> weakReference2;
        JSONObject jSONObjectOptJSONObject2;
        JSONObject jSONObjectOptJSONObject3;
        fh fhVarA;
        JSONObject jSONObjectOptJSONObject4;
        try {
            if (MapsInitializer.getNetWorkEnable()) {
                fb.a().a(this.b);
                StringBuilder sb = new StringBuilder();
                sb.append("14S");
                sb.append(com.alipay.sdk.m.u.i.b);
                sb.append("11K");
                sb.append(com.alipay.sdk.m.u.i.b);
                sb.append("001");
                sb.append(com.alipay.sdk.m.u.i.b);
                sb.append("14M");
                sb.append(com.alipay.sdk.m.u.i.b);
                sb.append("14L");
                sb.append(com.alipay.sdk.m.u.i.b);
                sb.append("16V");
                sb.append(com.alipay.sdk.m.u.i.b);
                sb.append("14Z");
                sb.append(com.alipay.sdk.m.u.i.b);
                sb.append("154");
                sb.append(com.alipay.sdk.m.u.i.b);
                sb.append("156");
                sb.append(com.alipay.sdk.m.u.i.b);
                sb.append("15C");
                sb.append(com.alipay.sdk.m.u.i.b);
                sb.append("16G");
                sb.append(com.alipay.sdk.m.u.i.b);
                sb.append("17W");
                sb.append(com.alipay.sdk.m.u.i.b);
                sb.append("17E");
                try {
                    WeakReference<IAMapDelegate> weakReference3 = this.a;
                    if (weakReference3 != null && weakReference3.get() != null) {
                        IAMapDelegate iAMapDelegate = this.a.get();
                        if (iAMapDelegate.getAMapExtraInterfaceManager() != null) {
                            String strG = iAMapDelegate.getAMapExtraInterfaceManager().g();
                            if (!TextUtils.isEmpty(strG)) {
                                if (strG.indexOf(com.alipay.sdk.m.u.i.b) == 0) {
                                    sb.append(strG);
                                } else {
                                    sb.append(com.alipay.sdk.m.u.i.b);
                                    sb.append(strG);
                                }
                            }
                        }
                    }
                } catch (Throwable unused) {
                }
                Pair<JSONObject, ew.a.C0033a> pairA = a(sb);
                boolean z = true;
                if (pairA != null && pairA.first != null && (jSONObjectOptJSONObject4 = ((JSONObject) pairA.first).optJSONObject("154")) != null && ew.a(jSONObjectOptJSONObject4.getString("able"), true)) {
                    String strOptString = jSONObjectOptJSONObject4.optString("mc");
                    String strOptString2 = jSONObjectOptJSONObject4.optString("si");
                    if (!TextUtils.isEmpty(strOptString)) {
                        db.a(this.b, "approval_number", "mc", (Object) strOptString);
                    }
                    if (!TextUtils.isEmpty(strOptString2)) {
                        db.a(this.b, "approval_number", "si", (Object) strOptString2);
                    }
                }
                if (pairA != null && pairA.second != null && (fhVarA = dl.a()) != null) {
                    fhVarA.a(((ew.a.C0033a) pairA.second).a);
                }
                if (pairA != null) {
                    a((ew.a.C0033a) pairA.second);
                }
                if (pairA != null) {
                    try {
                        if (pairA.first != null && (jSONObjectOptJSONObject = ((JSONObject) pairA.first).optJSONObject("14M")) != null && jSONObjectOptJSONObject.has("able") && ew.a(jSONObjectOptJSONObject.getString("able"), true)) {
                            if (System.currentTimeMillis() - db.a(this.b, "Map3DCache", "time", (Long) 0L).longValue() > (jSONObjectOptJSONObject.has("time") ? Math.max(60, jSONObjectOptJSONObject.getInt("time")) : 2592000) * 1000 && (weakReference = this.a) != null && weakReference.get() != null) {
                                this.a.get().clearTileCache();
                            }
                        }
                    } catch (Throwable th) {
                        th.printStackTrace();
                    }
                }
                if (pairA != null && pairA.first != null) {
                    try {
                        JSONObject jSONObjectOptJSONObject5 = ((JSONObject) pairA.first).optJSONObject("14L");
                        if (jSONObjectOptJSONObject5 != null && jSONObjectOptJSONObject5.has("able")) {
                            boolean zA = ew.a(jSONObjectOptJSONObject5.getString("able"), false);
                            WeakReference<IAMapDelegate> weakReference4 = this.a;
                            if (weakReference4 != null && weakReference4.get() != null) {
                                IAMapDelegate iAMapDelegate2 = this.a.get();
                                if (zA) {
                                    z = false;
                                }
                                iAMapDelegate2.setHideLogoEnble(z);
                            }
                        }
                    } catch (Throwable th2) {
                        th2.printStackTrace();
                    }
                }
                if (pairA != null && pairA.first != null && (jSONObjectOptJSONObject3 = ((JSONObject) pairA.first).optJSONObject("156")) != null) {
                    cz.a(ew.a(jSONObjectOptJSONObject3.optString("able"), false));
                }
                if (pairA != null && pairA.first != null) {
                    a(this.b, dl.a(), (JSONObject) pairA.first);
                }
                if (pairA != null && pairA.first != null && (jSONObjectOptJSONObject2 = ((JSONObject) pairA.first).optJSONObject("15C")) != null) {
                    final boolean zA2 = ew.a(jSONObjectOptJSONObject2.optString("able"), false);
                    final String strOptString3 = jSONObjectOptJSONObject2.optString("logo_day_url");
                    final String strOptString4 = jSONObjectOptJSONObject2.optString("logo_day_md5");
                    final String strOptString5 = jSONObjectOptJSONObject2.optString("logo_night_url");
                    final String strOptString6 = jSONObjectOptJSONObject2.optString("logo_night_md5");
                    final String strOptString7 = jSONObjectOptJSONObject2.optString("logo_day_ipv6_url");
                    final String strOptString8 = jSONObjectOptJSONObject2.optString("logo_night_ipv6_url");
                    dj.a().a(new ij() { // from class: com.amap.api.mapcore.util.j.1
                        @Override // com.amap.api.mapcore.util.ij
                        public final void runTask() {
                            if (!TextUtils.isEmpty(strOptString4) && !TextUtils.isEmpty(strOptString3)) {
                                boolean z2 = zA2;
                                String str = AMapEngineUtils.LOGO_CUSTOM_ICON_DAY_NAME;
                                String str2 = strOptString3;
                                String str3 = strOptString4;
                                String str4 = strOptString7;
                                if (z2) {
                                    k.d dVar = new k.d(str2, str3, str4, str);
                                    dVar.a("amap_web_logo", "md5_day");
                                    Context context = j.this.b;
                                    dl.a();
                                    new k(context, dVar).a();
                                }
                                if (j.this.a != null && j.this.a.get() != null) {
                                    j.this.a.get().changeLogoIconStyle(str, z2, 0);
                                }
                            }
                            if (TextUtils.isEmpty(strOptString6) || TextUtils.isEmpty(strOptString5)) {
                                return;
                            }
                            boolean z3 = zA2;
                            String str5 = AMapEngineUtils.LOGO_CUSTOM_ICON_NIGHT_NAME;
                            String str6 = strOptString5;
                            String str7 = strOptString6;
                            String str8 = strOptString8;
                            if (z3) {
                                k.d dVar2 = new k.d(str6, str7, str8, str5);
                                dVar2.a("amap_web_logo", "md5_night");
                                Context context2 = j.this.b;
                                dl.a();
                                new k(context2, dVar2).a();
                            }
                            if (j.this.a == null || j.this.a.get() == null) {
                                return;
                            }
                            j.this.a.get().changeLogoIconStyle(str5, z3, 1);
                        }
                    });
                }
                if (pairA != null) {
                    try {
                        if (pairA.first != null && (weakReference2 = this.a) != null && weakReference2.get() != null) {
                            IAMapDelegate iAMapDelegate3 = this.a.get();
                            if (iAMapDelegate3.getAMapExtraInterfaceManager() != null) {
                                com.autonavi.extra.b aMapExtraInterfaceManager = iAMapDelegate3.getAMapExtraInterfaceManager();
                                Object obj = pairA.first;
                                aMapExtraInterfaceManager.h();
                            }
                        }
                    } catch (Throwable unused2) {
                    }
                }
                if (pairA != null && pairA.first != null) {
                    b((JSONObject) pairA.first);
                }
                if (pairA != null && pairA.first != null) {
                    c((JSONObject) pairA.first);
                }
                if (pairA != null && pairA.first != null) {
                    a((JSONObject) pairA.first);
                }
                gd.a(this.b, dl.a());
                interrupt();
                WeakReference<IAMapDelegate> weakReference5 = this.a;
                if (weakReference5 == null || weakReference5.get() == null) {
                    return;
                }
                this.a.get().setRunLowFrame(false);
            }
        } catch (Throwable th3) {
            interrupt();
            gd.c(th3, "AMapDelegateImpGLSurfaceView", "mVerfy");
            th3.printStackTrace();
            dn.b(dm.e, "auth exception " + th3.getMessage());
        }
    }

    private static void a(JSONObject jSONObject) {
        if (jSONObject == null) {
            return;
        }
        try {
            dn.a(jSONObject.optJSONObject("17E"));
        } catch (Throwable unused) {
        }
    }

    private static void b(JSONObject jSONObject) {
        if (jSONObject == null) {
            return;
        }
        try {
            JSONObject jSONObjectOptJSONObject = jSONObject.optJSONObject("16G");
            boolean zA = ew.a(jSONObjectOptJSONObject.optString("able", ""), false);
            boolean zA2 = ew.a(jSONObjectOptJSONObject.optString("removeCache", ""), false);
            boolean zA3 = ew.a(jSONObjectOptJSONObject.optString("uploadInfo", ""), false);
            dc.a(zA);
            dc.b(zA2);
            dc.c(zA3);
        } catch (Throwable unused) {
        }
    }

    private static void a(Context context, fh fhVar, JSONObject jSONObject) {
        if (jSONObject == null) {
            return;
        }
        try {
            JSONObject jSONObjectOptJSONObject = jSONObject.optJSONObject("16V");
            boolean zA = ew.a(jSONObjectOptJSONObject.optString("di", ""), false);
            String strOptString = jSONObjectOptJSONObject.optString("dis", "");
            boolean zA2 = ew.a(jSONObjectOptJSONObject.optString("able", ""), false);
            boolean zA3 = ew.a(jSONObjectOptJSONObject.optString("isFilter", ""), true);
            if (!zA || fi.f(strOptString)) {
                gl.a(fhVar).a(context, zA2, zA3);
            }
        } catch (Throwable unused) {
        }
    }

    private void c(JSONObject jSONObject) {
        if (jSONObject == null) {
            return;
        }
        try {
            db.a(this.b, "amap_param", "overlay_use_old_type", Boolean.valueOf(ew.a(jSONObject.optJSONObject("17W").optString("able", ""), false) ? false : true));
        } catch (Throwable unused) {
        }
    }

    private void a(ew.a.C0033a c0033a) {
        if (c0033a != null) {
            try {
                dh.a(this.b, "maploc", "ue", Boolean.valueOf(c0033a.a));
                JSONObject jSONObject = c0033a.c;
                int iOptInt = jSONObject.optInt("fn", 1000);
                int iOptInt2 = jSONObject.optInt("mpn", 0);
                if (iOptInt2 > 500) {
                    iOptInt2 = 500;
                }
                if (iOptInt2 < 30) {
                    iOptInt2 = 30;
                }
                hp.a(iOptInt, ew.a(jSONObject.optString("igu"), false));
                dh.a(this.b, "maploc", "opn", Integer.valueOf(iOptInt2));
            } catch (Throwable th) {
                gd.c(th, "AuthUtil", "loadConfigDataUploadException");
            }
        }
    }

    @Override // java.lang.Thread
    public final void interrupt() {
        super.interrupt();
    }

    private Pair<JSONObject, ew.a.C0033a> a(StringBuilder sb) {
        String string;
        JSONObject jSONObject;
        ew.a.C0033a c0033a;
        WeakReference<IAMapDelegate> weakReference;
        try {
            long jLongValue = db.a(this.b, "cloud_config_pull", "cloud_config_pull_timestamp", (Long) 0L).longValue();
            long jCurrentTimeMillis = System.currentTimeMillis();
            if (Math.abs(jCurrentTimeMillis - jLongValue) >= 86400000) {
                string = sb.toString();
                string.replaceAll(";;", com.alipay.sdk.m.u.i.b);
                db.a(this.b, "cloud_config_pull", "cloud_config_pull_timestamp", (Object) new Long(jCurrentTimeMillis));
            } else {
                string = "";
            }
            ew.a aVarA = ew.a(this.b, dl.a(), string, (Map<String, String>) null);
            if (ew.a != 1 && string != "" && aVarA != null && (weakReference = this.a) != null && weakReference.get() != null) {
                Message messageObtainMessage = this.a.get().getMainHandler().obtainMessage();
                messageObtainMessage.what = 2;
                if (aVarA.c != null) {
                    messageObtainMessage.obj = aVarA.c;
                }
                this.a.get().getMainHandler().sendMessage(messageObtainMessage);
            }
            String str = GLFileUtil.getCacheDir(this.b).getAbsolutePath() + "/authCustomConfigName";
            if (!TextUtils.isEmpty(string) && aVarA != null && aVarA.f != null) {
                jSONObject = aVarA.f;
                GLFileUtil.writeDatasToFile(str, aVarA.f.toString().getBytes());
            } else {
                jSONObject = new JSONObject(new String(GLFileUtil.readFileContents(str)));
            }
            String str2 = GLFileUtil.getCacheDir(this.b).getAbsolutePath() + "/authLogConfigName";
            if (!TextUtils.isEmpty(string) && aVarA != null && aVarA.g != null) {
                JSONObject jSONObject2 = new JSONObject();
                jSONObject2.put("IsExceptionUpdate", aVarA.g.a);
                jSONObject2.put("mOfflineLoc", aVarA.g.c);
                GLFileUtil.writeDatasToFile(str2, jSONObject2.toString().getBytes());
                c0033a = aVarA.g;
            } else {
                byte[] fileContents = GLFileUtil.readFileContents(str2);
                ew.a.C0033a c0033a2 = new ew.a.C0033a();
                JSONObject jSONObject3 = new JSONObject(new String(fileContents));
                c0033a2.a = jSONObject3.getBoolean("IsExceptionUpdate");
                if (jSONObject3.has("mOfflineLoc")) {
                    c0033a2.c = jSONObject3.getJSONObject("mOfflineLoc");
                }
                c0033a = c0033a2;
            }
            return new Pair<>(jSONObject, c0033a);
        } catch (Throwable unused) {
            return null;
        }
    }
}
