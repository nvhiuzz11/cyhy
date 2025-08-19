package com.amap.api.mapcore.util;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.net.ConnectivityManager;
import android.net.wifi.WifiManager;
import android.text.TextUtils;
import com.autonavi.amap.mapcore.Inner_3dMap_location;
import com.autonavi.amap.mapcore.Inner_3dMap_locationOption;
import com.tencent.connect.common.Constants;

/* compiled from: MapNetLocation.java */
/* loaded from: classes.dex */
public final class jg {
    Context a;
    private in e;
    private jw f;
    private ip h;
    private ConnectivityManager i;
    private ir j;
    private Inner_3dMap_locationOption l;
    private a g = null;
    boolean b = false;
    private StringBuilder k = new StringBuilder();
    String c = null;
    private je m = null;
    long d = 0;
    private final String n = "\"status\":\"0\"";
    private final String o = "</body></html>";

    /* compiled from: MapNetLocation.java */
    private class a extends BroadcastReceiver {
        private a() {
        }

        /* synthetic */ a(jg jgVar, byte b) {
            this();
        }

        @Override // android.content.BroadcastReceiver
        public final void onReceive(Context context, Intent intent) {
            if (context == null || intent == null) {
                return;
            }
            try {
                String action = intent.getAction();
                if (TextUtils.isEmpty(action)) {
                    return;
                }
                if (action.equals("android.net.wifi.SCAN_RESULTS")) {
                    if (jg.this.e != null) {
                        jg.this.e.c();
                    }
                } else {
                    if (!action.equals("android.net.wifi.WIFI_STATE_CHANGED") || jg.this.e == null) {
                        return;
                    }
                    jg.this.e.d();
                }
            } catch (Throwable th) {
                it.a(th, "MapNetLocation", "onReceive");
            }
        }
    }

    public jg(Context context) {
        this.a = null;
        this.e = null;
        this.f = null;
        this.h = null;
        this.i = null;
        this.j = null;
        this.l = null;
        try {
            Context applicationContext = context.getApplicationContext();
            this.a = applicationContext;
            ix.b(applicationContext);
            a(this.a);
            this.l = new Inner_3dMap_locationOption();
            if (this.e == null) {
                in inVar = new in(this.a, (WifiManager) ix.a(this.a, "wifi"));
                this.e = inVar;
                inVar.a(this.b);
            }
            if (this.f == null) {
                this.f = new jw(this.a);
            }
            if (this.h == null) {
                ew.a(this.a);
                this.h = ip.a(this.a);
            }
            if (this.i == null) {
                this.i = (ConnectivityManager) ix.a(this.a, "connectivity");
            }
            this.j = new ir();
            c();
        } catch (Throwable th) {
            it.a(th, "MapNetLocation", "<init>");
        }
    }

    private static je a(je jeVar) {
        return ja.a().a(jeVar);
    }

    private void a(Context context) {
        try {
            if (context.checkCallingOrSelfPermission(fi.c("EYW5kcm9pZC5wZXJtaXNzaW9uLldSSVRFX1NFQ1VSRV9TRVRUSU5HUw==")) == 0) {
                this.b = true;
            }
        } catch (Throwable unused) {
        }
    }

    private boolean a(long j) {
        if (ix.b() - j < 800) {
            if ((ji.a(this.m) ? ix.a() - this.m.getTime() : 0L) <= 10000) {
                return true;
            }
        }
        return false;
    }

    private void c() {
        try {
            byte b = 0;
            if (this.g == null) {
                this.g = new a(this, b);
            }
            IntentFilter intentFilter = new IntentFilter();
            intentFilter.addAction("android.net.wifi.WIFI_STATE_CHANGED");
            intentFilter.addAction("android.net.wifi.SCAN_RESULTS");
            this.a.registerReceiver(this.g, intentFilter);
            this.e.b(false);
            this.f.b();
        } catch (Throwable th) {
            it.a(th, "MapNetLocation", "initBroadcastListener");
        }
    }

    private je d() throws Exception {
        StringBuilder sb;
        String str;
        String str2 = "";
        je jeVar = new je("");
        in inVar = this.e;
        if (inVar != null && inVar.g()) {
            jeVar.setErrorCode(15);
            return jeVar;
        }
        try {
            if (this.j == null) {
                this.j = new ir();
            }
            this.j.a(this.a, this.l.isNeedAddress(), this.l.isOffset(), this.f, this.e, this.i, this.c);
            jh jhVar = new jh();
            byte[] bArr = null;
            try {
                try {
                    hj hjVarA = this.h.a(this.h.a(this.a, this.j.a(), it.a(), it.b()));
                    if (hjVarA != null) {
                        bArr = hjVarA.a;
                        str2 = hjVarA.c;
                    }
                    if (bArr == null || bArr.length == 0) {
                        jeVar.setErrorCode(4);
                        this.k.append("please check the network");
                        if (!TextUtils.isEmpty(str2)) {
                            this.k.append(" #csid:".concat(String.valueOf(str2)));
                        }
                        jeVar.setLocationDetail(this.k.toString());
                        return jeVar;
                    }
                    String str3 = new String(bArr, "UTF-8");
                    if (str3.contains("\"status\":\"0\"")) {
                        return jhVar.a(str3, this.a, hjVarA);
                    }
                    if (str3.contains("</body></html>")) {
                        jeVar.setErrorCode(5);
                        in inVar2 = this.e;
                        if (inVar2 == null || !inVar2.a(this.i)) {
                            sb = this.k;
                            str = "request may be intercepted";
                        } else {
                            sb = this.k;
                            str = "make sure you are logged in to the network";
                        }
                        sb.append(str);
                        if (!TextUtils.isEmpty(str2)) {
                            this.k.append(" #csid:".concat(String.valueOf(str2)));
                        }
                        jeVar.setLocationDetail(this.k.toString());
                        return jeVar;
                    }
                    byte[] bArrA = io.a(bArr);
                    if (bArrA == null) {
                        jeVar.setErrorCode(5);
                        this.k.append("decrypt response data error");
                        if (!TextUtils.isEmpty(str2)) {
                            this.k.append(" #csid:".concat(String.valueOf(str2)));
                        }
                        jeVar.setLocationDetail(this.k.toString());
                        return jeVar;
                    }
                    je jeVarA = jhVar.a(bArrA);
                    this.c = jeVarA.a();
                    if (jeVarA.getErrorCode() != 0) {
                        if (!TextUtils.isEmpty(str2)) {
                            jeVarA.setLocationDetail(jeVarA.getLocationDetail() + " #csid:" + str2);
                        }
                        return jeVarA;
                    }
                    if (!ji.a(jeVarA)) {
                        String strB = jeVarA.b();
                        jeVarA.setErrorCode(6);
                        StringBuilder sb2 = this.k;
                        StringBuilder sbAppend = new StringBuilder("location faile retype:").append(jeVarA.d()).append(" rdesc:");
                        if (strB == null) {
                            strB = "null";
                        }
                        sb2.append(sbAppend.append(strB).toString());
                        if (!TextUtils.isEmpty(str2)) {
                            this.k.append(" #csid:".concat(String.valueOf(str2)));
                        }
                        jeVarA.setLocationDetail(this.k.toString());
                        return jeVarA;
                    }
                    jeVarA.e();
                    if (jeVarA.getErrorCode() == 0 && jeVarA.getLocationType() == 0) {
                        if ("-5".equals(jeVarA.d()) || "1".equals(jeVarA.d()) || "2".equals(jeVarA.d()) || Constants.VIA_REPORT_TYPE_MAKE_FRIEND.equals(jeVarA.d()) || Constants.VIA_REPORT_TYPE_CHAT_AIO.equals(jeVarA.d()) || "-1".equals(jeVarA.d())) {
                            jeVarA.setLocationType(5);
                        } else {
                            jeVarA.setLocationType(6);
                        }
                        this.k.append(jeVarA.d());
                        if (!TextUtils.isEmpty(str2)) {
                            this.k.append(" #csid:".concat(String.valueOf(str2)));
                        }
                        jeVarA.setLocationDetail(this.k.toString());
                    }
                    return jeVarA;
                } catch (Throwable th) {
                    it.a(th, "MapNetLocation", "getApsLoc req");
                    jeVar.setErrorCode(4);
                    this.k.append("please check the network");
                    jeVar.setLocationDetail(this.k.toString());
                    return jeVar;
                }
            } catch (Throwable th2) {
                it.a(th2, "MapNetLocation", "getApsLoc buildV4Dot2");
                jeVar.setErrorCode(3);
                this.k.append("buildV4Dot2 error " + th2.getMessage());
                jeVar.setLocationDetail(this.k.toString());
                return jeVar;
            }
        } catch (Throwable th3) {
            it.a(th3, "MapNetLocation", "getApsLoc");
            this.k.append("get parames error:" + th3.getMessage());
            jeVar.setErrorCode(3);
            jeVar.setLocationDetail(this.k.toString());
            return jeVar;
        }
    }

    public final Inner_3dMap_location a() {
        if (this.k.length() > 0) {
            StringBuilder sb = this.k;
            sb.delete(0, sb.length());
        }
        if (a(this.d) && ji.a(this.m)) {
            return this.m;
        }
        this.d = ix.b();
        if (this.a == null) {
            this.k.append("context is null");
            Inner_3dMap_location inner_3dMap_location = new Inner_3dMap_location("");
            inner_3dMap_location.setErrorCode(1);
            inner_3dMap_location.setLocationDetail(this.k.toString());
            return inner_3dMap_location;
        }
        try {
            this.f.b();
        } catch (Throwable th) {
            it.a(th, "MapNetLocation", "getLocation getCgiListParam");
        }
        try {
            this.e.b(true);
        } catch (Throwable th2) {
            it.a(th2, "MapNetLocation", "getLocation getScanResultsParam");
        }
        try {
            je jeVarD = d();
            this.m = jeVarD;
            this.m = a(jeVarD);
        } catch (Throwable th3) {
            it.a(th3, "MapNetLocation", "getLocation getScanResultsParam");
        }
        return this.m;
    }

    public final void a(Inner_3dMap_locationOption inner_3dMap_locationOption) {
        this.l = inner_3dMap_locationOption;
        if (inner_3dMap_locationOption == null) {
            this.l = new Inner_3dMap_locationOption();
        }
        try {
            in inVar = this.e;
            this.l.isWifiActiveScan();
            inVar.c(this.l.isWifiScan());
        } catch (Throwable unused) {
        }
        try {
            this.h.a(this.l.getHttpTimeOut(), this.l.getLocationProtocol().equals(Inner_3dMap_locationOption.Inner_3dMap_Enum_LocationProtocol.HTTPS));
        } catch (Throwable unused2) {
        }
    }

    public final void b() {
        a aVar;
        this.b = false;
        this.c = null;
        try {
            Context context = this.a;
            if (context != null && (aVar = this.g) != null) {
                context.unregisterReceiver(aVar);
            }
            jw jwVar = this.f;
            if (jwVar != null) {
                jwVar.h();
            }
            in inVar = this.e;
            if (inVar != null) {
                inVar.h();
            }
            this.g = null;
        } catch (Throwable unused) {
            this.g = null;
        }
    }
}
