package com.amap.api.mapcore.util;

import android.content.Context;
import com.amap.api.mapcore.util.hi;
import com.amap.api.maps.AMap;
import com.baidu.speech.utils.auth.HttpClientUtil;
import com.lzy.okgo.model.HttpHeaders;
import com.tencent.connect.common.Constants;
import java.util.HashMap;
import java.util.Locale;

/* compiled from: LocNetManager.java */
/* loaded from: classes.dex */
public final class ip {
    private static ip b;
    hb a;
    private Context c;
    private int d = it.i;
    private boolean e = false;
    private int f = 0;

    private ip(Context context) {
        this.a = null;
        this.c = null;
        try {
            fb.a().a(context);
        } catch (Throwable unused) {
        }
        this.c = context;
        this.a = hb.a();
    }

    public static ip a(Context context) {
        if (b == null) {
            b = new ip(context);
        }
        return b;
    }

    public final hj a(iq iqVar) throws Throwable {
        if (this.e) {
            iqVar.setHttpProtocol(hi.c.HTTPS);
        }
        return hb.b(iqVar);
    }

    public final iq a(Context context, byte[] bArr, String str, String str2) {
        String str3;
        try {
            HashMap map = new HashMap(16);
            iq iqVar = new iq(context, it.c());
            try {
                map.put(HttpHeaders.HEAD_KEY_CONTENT_TYPE, HttpClientUtil.APPLICATION_OCTET_STREAM);
                map.put(HttpHeaders.HEAD_KEY_ACCEPT_ENCODING, "gzip");
                map.put("gzipped", "1");
                map.put(HttpHeaders.HEAD_KEY_CONNECTION, "Keep-Alive");
                map.put(HttpHeaders.HEAD_KEY_USER_AGENT, "AMAP_Location_SDK_Android 5.3.1");
                map.put("KEY", ev.f(context));
                map.put("enginever", it.a);
                String strA = ey.a();
                String strA2 = ey.a(context, strA, "key=" + ev.f(context));
                map.put(Constants.TS, strA);
                map.put("scode", strA2);
                if (Double.valueOf(it.a).doubleValue() >= 5.3d) {
                    map.put("aps_s_src", "openapi");
                }
                map.put("encr", "1");
                iqVar.b(map);
                iqVar.j();
                iqVar.a(String.format(Locale.US, "platform=Android&sdkversion=%s&product=%s&loc_channel=%s", "5.3.1", "loc", 3));
                iqVar.i();
                iqVar.b(str);
                iqVar.c(str2);
                iqVar.a(ix.a(bArr));
                iqVar.setProxy(fg.a(context));
                HashMap map2 = new HashMap(16);
                map2.put("output", "bin");
                map2.put("policy", "3103");
                int i = this.f;
                if (i == 0) {
                    map2.remove(AMap.CUSTOM);
                } else {
                    if (i != 1) {
                        str3 = i == 2 ? "language:en" : "language:cn";
                        map2.remove(AMap.CUSTOM);
                    }
                    map2.put(AMap.CUSTOM, str3);
                }
                iqVar.a(map2);
                iqVar.setConnectionTimeout(this.d);
                iqVar.setSoTimeout(this.d);
                if (!this.e) {
                    return iqVar;
                }
                iqVar.setHttpProtocol(hi.c.HTTPS);
                return iqVar;
            } catch (Throwable unused) {
                return iqVar;
            }
        } catch (Throwable unused2) {
            return null;
        }
    }

    public final void a(long j, boolean z) {
        try {
            this.e = z;
            this.d = Long.valueOf(j).intValue();
            this.f = 0;
        } catch (Throwable th) {
            it.a(th, "LocNetManager", "setOption");
        }
    }
}
