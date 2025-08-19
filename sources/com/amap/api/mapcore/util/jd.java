package com.amap.api.mapcore.util;

import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import com.autonavi.amap.mapcore.Inner_3dMap_location;

/* compiled from: MapLocationManagerResultHandler.java */
/* loaded from: classes.dex */
public final class jd extends Handler {
    jb a;

    public jd(Looper looper, jb jbVar) {
        super(looper);
        this.a = jbVar;
    }

    public jd(jb jbVar) {
        this.a = jbVar;
    }

    @Override // android.os.Handler
    public final void handleMessage(Message message) {
        if (message.what != 1) {
            return;
        }
        try {
            jb jbVar = this.a;
            if (jbVar != null) {
                jbVar.a((Inner_3dMap_location) message.obj);
            }
        } catch (Throwable th) {
            it.a(th, "ClientResultHandler", "RESULT_LOCATION_FINISH");
        }
    }
}
