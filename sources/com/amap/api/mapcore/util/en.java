package com.amap.api.mapcore.util;

import android.content.Context;
import com.amap.api.maps.AMapException;
import com.lzy.okgo.model.HttpHeaders;
import java.util.Hashtable;
import java.util.Locale;
import java.util.Map;
import org.json.JSONException;

/* compiled from: AbstractBasicHandler.java */
/* loaded from: classes.dex */
public abstract class en<T, V> extends cp {
    protected T a;
    protected Context g;
    protected String h;
    protected int b = 1;
    protected boolean i = false;

    protected V a(hj hjVar) throws em {
        return null;
    }

    protected abstract V a(String str) throws em;

    protected abstract String c();

    public en(Context context, T t) {
        a(context, t);
    }

    private void a(Context context, T t) {
        this.g = context;
        this.a = t;
        this.b = 1;
        setSoTimeout(30000);
        setConnectionTimeout(30000);
    }

    protected V a(byte[] bArr) throws JSONException, em {
        String str;
        try {
            str = new String(bArr, "utf-8");
        } catch (Exception e) {
            e.printStackTrace();
            str = null;
        }
        if (str == null || "".equals(str)) {
            return null;
        }
        ep.a(str);
        return a(str);
    }

    public final V d() throws em {
        if (this.a == null) {
            return null;
        }
        try {
            return e();
        } catch (em e) {
            dl.a(e);
            throw e;
        }
    }

    private V e() throws InterruptedException, em {
        V vB = null;
        int i = 0;
        while (i < this.b) {
            try {
                setProxy(fg.a(this.g));
                if (this.i) {
                    vB = b(makeHttpRequestNeedHeader());
                } else {
                    vB = b(makeHttpRequest());
                }
                i = this.b;
            } catch (em e) {
                i++;
                if (i >= this.b) {
                    throw new em(e.a());
                }
            } catch (eu e2) {
                i++;
                if (i < this.b) {
                    try {
                        Thread.sleep(1000L);
                    } catch (InterruptedException unused) {
                        if (AMapException.ERROR_CONNECTION.equals(e2.getMessage()) || AMapException.ERROR_SOCKET.equals(e2.getMessage()) || AMapException.ERROR_UNKNOW_SERVICE.equals(e2.getMessage())) {
                            throw new em("http或socket连接失败 - ConnectionException");
                        }
                        throw new em(e2.a());
                    }
                } else {
                    if (AMapException.ERROR_CONNECTION.equals(e2.getMessage()) || AMapException.ERROR_SOCKET.equals(e2.getMessage()) || AMapException.ERROR_UNKNOWN.equals(e2.a()) || AMapException.ERROR_UNKNOW_SERVICE.equals(e2.getMessage())) {
                        throw new em("http或socket连接失败 - ConnectionException");
                    }
                    throw new em(e2.a());
                }
            }
        }
        return vB;
    }

    private V b(byte[] bArr) throws em {
        return a(bArr);
    }

    private V b(hj hjVar) throws em {
        return a(hjVar);
    }

    @Override // com.amap.api.mapcore.util.hi
    public Map<String, String> getRequestHead() {
        fh fhVarA = dl.a();
        String strB = fhVarA != null ? fhVarA.b() : null;
        Hashtable hashtable = new Hashtable(16);
        hashtable.put(HttpHeaders.HEAD_KEY_USER_AGENT, l.c);
        hashtable.put(HttpHeaders.HEAD_KEY_ACCEPT_ENCODING, "gzip");
        hashtable.put("platinfo", String.format(Locale.US, "platform=Android&sdkversion=%s&product=%s", strB, "3dmap"));
        hashtable.put("X-INFO", ey.b(this.g));
        hashtable.put("key", ev.f(this.g));
        hashtable.put("logversion", "2.1");
        return hashtable;
    }
}
