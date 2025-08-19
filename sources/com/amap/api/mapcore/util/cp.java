package com.amap.api.mapcore.util;

import com.amap.api.mapcore.util.fe;
import com.amap.api.mapcore.util.hi;
import com.amap.api.maps.MapsInitializer;
import java.util.Map;

/* compiled from: AbstractAMapRequest.java */
/* loaded from: classes.dex */
public abstract class cp extends hi {
    protected boolean isPostFlag = true;

    @Override // com.amap.api.mapcore.util.hi
    public Map<String, String> getParams() {
        return null;
    }

    protected hj makeHttpRequestNeedHeader() throws eu {
        if (p.a != null && fe.a(p.a, dl.a()).a != fe.c.SuccessCode) {
            return null;
        }
        setHttpProtocol(MapsInitializer.getProtocol() == 1 ? hi.c.HTTP : hi.c.HTTPS);
        hh.c();
        if (this.isPostFlag) {
            return hh.b(this);
        }
        return hh.f(this);
    }

    protected byte[] makeHttpRequest() throws eu {
        hj hjVarMakeHttpRequestNeedHeader = makeHttpRequestNeedHeader();
        if (hjVarMakeHttpRequestNeedHeader != null) {
            return hjVarMakeHttpRequestNeedHeader.a;
        }
        return null;
    }

    public byte[] makeHttpRequestWithInterrupted() throws eu {
        setDegradeAbility(hi.a.INTERRUPT_IO);
        return makeHttpRequest();
    }
}
