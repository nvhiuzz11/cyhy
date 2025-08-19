package com.amap.api.mapcore.util;

import com.lzy.okgo.model.HttpHeaders;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.util.Arrays;
import java.util.Hashtable;
import java.util.Locale;
import java.util.Map;

/* compiled from: BaseTileRequest.java */
/* loaded from: classes.dex */
public abstract class ct extends cp {
    @Override // com.amap.api.mapcore.util.cp, com.amap.api.mapcore.util.hi
    public Map<String, String> getParams() {
        return null;
    }

    public ct() {
        setProxy(fg.a(p.a));
        setConnectionTimeout(5000);
        setSoTimeout(50000);
    }

    @Override // com.amap.api.mapcore.util.hi
    public Map<String, String> getRequestHead() {
        Hashtable hashtable = new Hashtable(16);
        hashtable.put(HttpHeaders.HEAD_KEY_USER_AGENT, l.c);
        hashtable.put(HttpHeaders.HEAD_KEY_ACCEPT_ENCODING, "gzip");
        hashtable.put("platinfo", String.format(Locale.US, "platform=Android&sdkversion=%s&product=%s", "8.1.0", "3dmap"));
        hashtable.put("x-INFO", ey.a(p.a));
        hashtable.put("key", ev.f(p.a));
        hashtable.put("logversion", "2.1");
        return hashtable;
    }

    protected static String a(String str) {
        String strB = b(str);
        StringBuffer stringBuffer = new StringBuffer();
        stringBuffer.append(str);
        String strA = ey.a();
        stringBuffer.append("&ts=".concat(String.valueOf(strA)));
        stringBuffer.append("&scode=" + ey.a(p.a, strA, strB));
        return stringBuffer.toString();
    }

    private static String b(String str) {
        String[] strArrSplit = str.split(com.alipay.sdk.m.s.a.n);
        Arrays.sort(strArrSplit);
        StringBuffer stringBuffer = new StringBuffer();
        for (String str2 : strArrSplit) {
            stringBuffer.append(c(str2));
            stringBuffer.append(com.alipay.sdk.m.s.a.n);
        }
        String string = stringBuffer.toString();
        return string.length() > 1 ? (String) string.subSequence(0, string.length() - 1) : str;
    }

    private static String c(String str) {
        if (str == null) {
            return str;
        }
        try {
            return URLDecoder.decode(str, "utf-8");
        } catch (UnsupportedEncodingException e) {
            gd.c(e, "AbstractProtocalHandler", "strReEncoder");
            return "";
        } catch (Exception e2) {
            gd.c(e2, "AbstractProtocalHandler", "strReEncoderException");
            return "";
        }
    }

    @Override // com.amap.api.mapcore.util.hi
    public String getIPV6URL() {
        String url = getURL();
        return (url == null || !url.contains("http://restsdk.amap.com/v4/gridmap?")) ? url : dl.a(url);
    }

    @Override // com.amap.api.mapcore.util.hi
    public boolean isSupportIPV6() {
        String url = getURL();
        return url != null && url.contains("http://restsdk.amap.com/v4/gridmap?");
    }
}
