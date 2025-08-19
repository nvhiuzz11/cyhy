package com.amap.api.mapcore.util;

import android.os.SystemClock;
import android.text.TextUtils;
import com.amap.api.mapcore.util.hb;
import com.amap.api.mapcore.util.hi;
import com.amap.api.maps.AMapException;
import com.baidu.speech.utils.AsrError;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.InterruptedIOException;
import java.io.OutputStream;
import java.lang.ref.SoftReference;
import java.net.ConnectException;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.Proxy;
import java.net.SocketException;
import java.net.SocketTimeoutException;
import java.net.URL;
import java.net.URLEncoder;
import java.net.UnknownHostException;
import java.text.DecimalFormat;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.Vector;
import java.util.concurrent.atomic.AtomicInteger;
import javax.net.ssl.HostnameVerifier;
import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLException;
import javax.net.ssl.SSLHandshakeException;
import javax.net.ssl.SSLKeyException;
import javax.net.ssl.SSLPeerUnverifiedException;
import javax.net.ssl.SSLProtocolException;
import javax.net.ssl.SSLSession;
import org.apache.http.conn.ConnectTimeoutException;

/* compiled from: HttpUrlUtil.java */
/* loaded from: classes.dex */
public final class hf {
    private static SoftReference<SSLContext> k;
    private static SoftReference<hg> t;
    private boolean a;
    private SSLContext b;
    private Proxy c;
    private String g;
    private hb.a h;
    private d i;
    private boolean l;
    private String m;
    private String n;
    private volatile boolean d = false;
    private long e = -1;
    private long f = 0;
    private String j = "";
    private boolean o = false;
    private boolean p = false;
    private String q = "";
    private String r = "";
    private String s = "";
    private f u = new f();

    public static void b() {
    }

    private void d(hi hiVar) throws eu {
        this.i = new d((byte) 0);
        this.p = hiVar.isIPV6Request();
        this.c = hiVar.getProxy();
        this.h = hiVar.getUrlConnectionImpl();
        this.l = hiVar.isBinary();
        this.j = hiVar.parseSdkNameFromRequest();
        this.a = fb.a().a(hiVar.isHttps());
        String strB = hiVar.getDegradeType().b() ? hiVar.b() : hiVar.a();
        this.m = strB;
        this.m = he.a(strB, this.j);
        this.n = hiVar.getIPDNSName();
        if ("loc".equals(this.j)) {
            String strA = hiVar.a();
            String strB2 = hiVar.b();
            if (!TextUtils.isEmpty(strA)) {
                try {
                    this.r = new URL(strA).getHost();
                } catch (Exception unused) {
                }
            }
            if (TextUtils.isEmpty(strB2)) {
                return;
            }
            try {
                if (!TextUtils.isEmpty(this.n)) {
                    this.q = this.n;
                } else {
                    this.q = new URL(strB2).getHost();
                }
            } catch (Exception unused2) {
            }
        }
    }

    hf() {
        ew.d();
        try {
            this.g = UUID.randomUUID().toString().replaceAll("-", "").toLowerCase();
        } catch (Throwable th) {
            ga.a(th, "ht", "ic");
        }
    }

    final void a() {
        this.d = true;
    }

    final void a(long j) {
        this.f = j;
    }

    final void b(long j) {
        this.e = j;
    }

    private static String a(String str, Map<String, String> map) {
        if (TextUtils.isEmpty(str)) {
            return str;
        }
        if (hb.e != null) {
            if (map != null) {
                map.putAll(hb.e);
            } else {
                map = hb.e;
            }
        }
        if (map == null || map.size() <= 0) {
            return str;
        }
        int iIndexOf = str.indexOf("?");
        if (iIndexOf >= 0) {
            HashMap map2 = new HashMap();
            String strSubstring = str.substring(iIndexOf);
            for (Map.Entry<String, String> entry : map.entrySet()) {
                String key = entry.getKey();
                String value = entry.getValue();
                if (value == null) {
                    value = "";
                }
                if (!strSubstring.matches(".*[\\?\\&]" + URLEncoder.encode(key) + "=.*")) {
                    map2.put(key, value);
                }
            }
            map = map2;
        }
        if (map.size() == 0) {
            return str;
        }
        String strA = a(map);
        StringBuffer stringBuffer = new StringBuffer();
        stringBuffer.append(str);
        if (iIndexOf >= 0) {
            if (!str.endsWith("?") && !str.endsWith(com.alipay.sdk.m.s.a.n)) {
                stringBuffer.append(com.alipay.sdk.m.s.a.n);
            }
        } else {
            stringBuffer.append("?");
        }
        if (strA != null) {
            stringBuffer.append(strA);
        }
        return stringBuffer.toString();
    }

    /* JADX WARN: Not initialized variable reg: 12, insn: 0x0648: IF  (r12 I:??[int, boolean, OBJECT, ARRAY, byte, short, char]) == (0 ??[int, boolean, OBJECT, ARRAY, byte, short, char])  -> B:521:0x0653, block:B:516:0x0648 */
    /* JADX WARN: Not initialized variable reg: 7, insn: 0x0653: IF  (r7 I:??[int, boolean, OBJECT, ARRAY, byte, short, char]) == (0 ??[int, boolean, OBJECT, ARRAY, byte, short, char])  -> B:526:0x065e, block:B:521:0x0653 */
    /* JADX WARN: Not initialized variable reg: 8, insn: 0x0637: IF  (r8 I:??[int, boolean, OBJECT, ARRAY, byte, short, char]) == (0 ??[int, boolean, OBJECT, ARRAY, byte, short, char])  -> B:516:0x0648, block:B:509:0x0637 */
    /* JADX WARN: Removed duplicated region for block: B:100:0x0140  */
    /* JADX WARN: Removed duplicated region for block: B:104:0x0146  */
    /* JADX WARN: Removed duplicated region for block: B:107:0x014a A[Catch: all -> 0x00ce, eu -> 0x00d1, IOException -> 0x00d4, InterruptedIOException -> 0x00d7, SocketTimeoutException -> 0x00da, SocketException -> 0x00dd, UnknownHostException -> 0x00e0, MalformedURLException -> 0x00e3, ConnectTimeoutException -> 0x00e6, SSLException -> 0x00e9, ConnectException -> 0x00ec, TRY_ENTER, TRY_LEAVE, TryCatch #52 {eu -> 0x00d1, ConnectException -> 0x00ec, MalformedURLException -> 0x00e3, SocketException -> 0x00dd, SocketTimeoutException -> 0x00da, InterruptedIOException -> 0x00d7, UnknownHostException -> 0x00e0, SSLException -> 0x00e9, ConnectTimeoutException -> 0x00e6, IOException -> 0x00d4, all -> 0x00ce, blocks: (B:38:0x00be, B:107:0x014a), top: B:623:0x00be }] */
    /* JADX WARN: Removed duplicated region for block: B:120:0x019a A[Catch: all -> 0x02be, eu -> 0x02c8, IOException -> 0x02d2, InterruptedIOException -> 0x02dc, SocketTimeoutException -> 0x02e6, SocketException -> 0x02f0, UnknownHostException -> 0x02fa, MalformedURLException -> 0x0304, ConnectTimeoutException -> 0x030e, SSLException -> 0x0318, ConnectException -> 0x0322, TRY_ENTER, TRY_LEAVE, TryCatch #57 {eu -> 0x02c8, ConnectException -> 0x0322, MalformedURLException -> 0x0304, SocketException -> 0x02f0, SocketTimeoutException -> 0x02e6, ConnectTimeoutException -> 0x030e, InterruptedIOException -> 0x02dc, UnknownHostException -> 0x02fa, SSLException -> 0x0318, IOException -> 0x02d2, all -> 0x02be, blocks: (B:96:0x0132, B:120:0x019a), top: B:613:0x0132 }] */
    /* JADX WARN: Removed duplicated region for block: B:528:0x0626 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:533:0x0549 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:535:0x044a A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:539:0x0554 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:541:0x0455 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:549:0x048e A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:551:0x038f A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:553:0x0590 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:555:0x0499 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:557:0x039a A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:559:0x059b A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:561:0x03cd A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:563:0x04d2 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:565:0x05d7 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:567:0x03d8 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:569:0x04dd A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:571:0x05e2 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:573:0x0408 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:575:0x050d A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:577:0x0413 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:579:0x0518 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:581:0x061b A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:585:0x04fc A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:587:0x03f7 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:589:0x0538 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:591:0x0439 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:595:0x060a A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:599:0x03bc A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:601:0x047d A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:603:0x037e A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:605:0x057f A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:607:0x05c6 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:609:0x04c1 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:625:0x00ad A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:95:0x0131  */
    /* JADX WARN: Removed duplicated region for block: B:99:0x013e  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    final void a(com.amap.api.mapcore.util.hi r19, com.amap.api.mapcore.util.hd.a r20) {
        /*
            Method dump skipped, instructions count: 1636
            To view this dump change 'Code comments level' option to 'DEBUG'
        */
        throw new UnsupportedOperationException("Method not decompiled: com.amap.api.mapcore.util.hf.a(com.amap.api.mapcore.util.hi, com.amap.api.mapcore.util.hd$a):void");
    }

    final Map<String, String> a(hi hiVar) throws eu {
        String headerFieldKey;
        HttpURLConnection httpURLConnection = null;
        try {
            try {
                d(hiVar);
                this.m = a(this.m, hiVar.getParams());
                HttpURLConnection httpURLConnection2 = a(hiVar, false, false).a;
                try {
                    this.u.b = SystemClock.elapsedRealtime();
                    httpURLConnection2.connect();
                    this.u.a();
                    int responseCode = httpURLConnection2.getResponseCode();
                    if (responseCode >= 400) {
                        this.u.b(responseCode);
                        this.u.a(10);
                        eu euVar = new eu("http读取header失败");
                        euVar.a(responseCode);
                        throw euVar;
                    }
                    HashMap map = new HashMap();
                    for (int i = 0; i < 50 && (headerFieldKey = httpURLConnection2.getHeaderFieldKey(i)) != null; i++) {
                        map.put(headerFieldKey.toLowerCase(), httpURLConnection2.getHeaderField(headerFieldKey));
                    }
                    this.u.a((hj) null);
                    if (httpURLConnection2 != null) {
                        try {
                            httpURLConnection2.disconnect();
                        } catch (Throwable th) {
                            ga.a(th, "hth", "mgr");
                        }
                    }
                    this.u.d();
                    return map;
                } catch (eu e2) {
                    e = e2;
                    this.u.a(e.g());
                    throw e;
                } catch (ConnectException e3) {
                    e = e3;
                    this.u.b(a(e));
                    this.u.a(6);
                    throw new eu(AMapException.ERROR_CONNECTION);
                } catch (MalformedURLException unused) {
                    this.u.a(8);
                    throw new eu(AMapException.ERROR_URL);
                } catch (SocketTimeoutException e4) {
                    e = e4;
                    this.u.b(a(e));
                    this.u.a(2);
                    throw new eu(AMapException.ERROR_SOCKE_TIME_OUT);
                } catch (UnknownHostException unused2) {
                    this.u.a(9);
                    throw new eu(AMapException.ERROR_UNKNOW_HOST);
                } catch (SSLException e5) {
                    e = e5;
                    e.printStackTrace();
                    this.u.b(a(e));
                    this.u.a(4);
                    throw new eu(AMapException.ERROR_IO);
                } catch (ConnectTimeoutException e6) {
                    e = e6;
                    e.printStackTrace();
                    this.u.b(a(e));
                    this.u.a(2);
                    throw new eu(AMapException.ERROR_IO);
                } catch (InterruptedIOException unused3) {
                    this.u.b(7101);
                    this.u.a(7);
                    throw new eu(AMapException.ERROR_UNKNOWN);
                } catch (SocketException e7) {
                    e = e7;
                    this.u.b(a(e));
                    this.u.a(6);
                    throw new eu(AMapException.ERROR_SOCKET);
                } catch (IOException unused4) {
                    this.u.a(7);
                    throw new eu(AMapException.ERROR_IO);
                } catch (Throwable th2) {
                    th = th2;
                    this.u.a(9);
                    th.printStackTrace();
                    throw new eu(AMapException.ERROR_UNKNOWN);
                }
            } catch (eu e8) {
                e = e8;
            } catch (ConnectException e9) {
                e = e9;
            } catch (MalformedURLException unused5) {
            } catch (SocketException e10) {
                e = e10;
            } catch (SocketTimeoutException e11) {
                e = e11;
            } catch (InterruptedIOException unused6) {
            } catch (UnknownHostException unused7) {
            } catch (SSLException e12) {
                e = e12;
            } catch (ConnectTimeoutException e13) {
                e = e13;
            } catch (IOException unused8) {
            } catch (Throwable th3) {
                th = th3;
            }
        } catch (Throwable th4) {
            if (0 != 0) {
                try {
                    httpURLConnection.disconnect();
                } catch (Throwable th5) {
                    ga.a(th5, "hth", "mgr");
                }
            }
            this.u.d();
            throw th4;
        }
    }

    final hj b(hi hiVar) throws eu {
        HttpURLConnection httpURLConnection = null;
        try {
            try {
                try {
                    try {
                        try {
                            try {
                                try {
                                    try {
                                        d(hiVar);
                                        String strA = a(this.m, hiVar.getParams());
                                        this.m = strA;
                                        hj hjVarB = he.b(strA, this.j);
                                        if (hjVarB == null) {
                                            b bVarA = a(hiVar, false, true);
                                            httpURLConnection = bVarA.a;
                                            this.u.b = SystemClock.elapsedRealtime();
                                            httpURLConnection.connect();
                                            this.u.a();
                                            hj hjVarA = a(bVarA, hiVar.isIgnoreGZip());
                                            this.u.a(hjVarA);
                                            if (httpURLConnection != null) {
                                                try {
                                                    httpURLConnection.disconnect();
                                                } catch (Throwable th) {
                                                    ga.a(th, "ht", "mgr");
                                                }
                                            }
                                            this.u.d();
                                            return hjVarA;
                                        }
                                        this.u.d();
                                        return hjVarB;
                                    } catch (InterruptedIOException unused) {
                                        this.u.b(7101);
                                        this.u.a(7);
                                        throw new eu(AMapException.ERROR_UNKNOWN);
                                    } catch (IOException unused2) {
                                        this.u.a(7);
                                        throw new eu(AMapException.ERROR_IO);
                                    }
                                } catch (SocketTimeoutException e2) {
                                    this.u.b(a(e2));
                                    this.u.a(2);
                                    throw new eu(AMapException.ERROR_SOCKE_TIME_OUT);
                                } catch (ConnectTimeoutException e3) {
                                    e3.printStackTrace();
                                    this.u.b(a(e3));
                                    this.u.a(2);
                                    throw new eu(AMapException.ERROR_IO);
                                }
                            } catch (MalformedURLException unused3) {
                                this.u.a(8);
                                throw new eu(AMapException.ERROR_URL);
                            } catch (UnknownHostException unused4) {
                                this.u.a(9);
                                throw new eu(AMapException.ERROR_UNKNOW_HOST);
                            }
                        } catch (SSLException e4) {
                            e4.printStackTrace();
                            this.u.b(a(e4));
                            this.u.a(4);
                            throw new eu(AMapException.ERROR_IO);
                        } catch (Throwable th2) {
                            th2.printStackTrace();
                            this.u.a(9);
                            throw new eu(AMapException.ERROR_UNKNOWN);
                        }
                    } catch (ConnectException e5) {
                        this.u.b(a(e5));
                        this.u.a(6);
                        throw new eu(AMapException.ERROR_CONNECTION);
                    }
                } catch (eu e6) {
                    if (!e6.i() && e6.g() != 10) {
                        this.u.a(e6.f());
                    }
                    throw e6;
                }
            } catch (SocketException e7) {
                this.u.b(a(e7));
                this.u.a(6);
                throw new eu(AMapException.ERROR_SOCKET);
            }
        } catch (Throwable th3) {
            if (httpURLConnection != null) {
                try {
                    httpURLConnection.disconnect();
                } catch (Throwable th4) {
                    ga.a(th4, "ht", "mgr");
                }
            }
            this.u.d();
            throw th3;
        }
    }

    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Type inference failed for: r7v0, types: [java.net.HttpURLConnection] */
    /* JADX WARN: Type inference failed for: r7v15 */
    /* JADX WARN: Type inference failed for: r7v17 */
    final hj c(hi hiVar) throws eu {
        OutputStream outputStream;
        DataOutputStream dataOutputStream;
        DataOutputStream dataOutputStream2 = 0;
        dataOutputStream2 = 0;
        try {
            try {
                d(hiVar);
                hj hjVarB = he.b(this.m, this.j);
                if (hjVarB == null) {
                    b bVarA = a(hiVar, true, true);
                    HttpURLConnection httpURLConnection = bVarA.a;
                    try {
                        this.u.b = SystemClock.elapsedRealtime();
                        httpURLConnection.connect();
                        this.u.a();
                        byte[] entityBytes = hiVar.getEntityBytes();
                        if (entityBytes == null || entityBytes.length == 0) {
                            Map<String, String> params = hiVar.getParams();
                            if (hb.e != null) {
                                if (params != null) {
                                    params.putAll(hb.e);
                                } else {
                                    params = hb.e;
                                }
                            }
                            String strA = a(params);
                            if (!TextUtils.isEmpty(strA)) {
                                entityBytes = fi.a(strA);
                            }
                        }
                        if (entityBytes != null && entityBytes.length > 0) {
                            try {
                                this.u.b = SystemClock.elapsedRealtime();
                                outputStream = httpURLConnection.getOutputStream();
                                try {
                                    dataOutputStream = new DataOutputStream(outputStream);
                                } catch (Throwable th) {
                                    th = th;
                                }
                            } catch (Throwable th2) {
                                th = th2;
                                outputStream = null;
                            }
                            try {
                                dataOutputStream.write(entityBytes);
                                dataOutputStream.close();
                                if (outputStream != null) {
                                    outputStream.close();
                                }
                                this.u.b();
                            } catch (Throwable th3) {
                                th = th3;
                                dataOutputStream2 = dataOutputStream;
                                if (dataOutputStream2 != 0) {
                                    dataOutputStream2.close();
                                }
                                if (outputStream != null) {
                                    outputStream.close();
                                }
                                this.u.b();
                                throw th;
                            }
                        }
                        hj hjVarA = a(bVarA, hiVar.isIgnoreGZip());
                        this.u.a(hjVarA);
                        if (httpURLConnection != null) {
                            try {
                                httpURLConnection.disconnect();
                            } catch (Throwable th4) {
                                ga.a(th4, "ht", "mPt");
                            }
                        }
                        this.u.d();
                        return hjVarA;
                    } catch (eu e2) {
                        e = e2;
                        if (!e.i() && e.g() != 10) {
                            this.u.a(e.g());
                        }
                        ga.a(e, "ht", "mPt");
                        throw e;
                    } catch (InterruptedIOException unused) {
                        this.u.b(7101);
                        this.u.a(7);
                        throw new eu(AMapException.ERROR_UNKNOWN);
                    } catch (ConnectException e3) {
                        e = e3;
                        e.printStackTrace();
                        this.u.b(a(e));
                        this.u.a(6);
                        throw new eu(AMapException.ERROR_CONNECTION);
                    } catch (MalformedURLException e4) {
                        e = e4;
                        e.printStackTrace();
                        this.u.a(8);
                        throw new eu(AMapException.ERROR_URL);
                    } catch (SocketException e5) {
                        e = e5;
                        e.printStackTrace();
                        this.u.b(a(e));
                        this.u.a(6);
                        throw new eu(AMapException.ERROR_SOCKET);
                    } catch (SocketTimeoutException e6) {
                        e = e6;
                        e.printStackTrace();
                        this.u.b(a(e));
                        this.u.a(2);
                        throw new eu(AMapException.ERROR_SOCKE_TIME_OUT);
                    } catch (UnknownHostException e7) {
                        e = e7;
                        e.printStackTrace();
                        this.u.a(5);
                        throw new eu(AMapException.ERROR_UNKNOW_HOST);
                    } catch (SSLException e8) {
                        e = e8;
                        e.printStackTrace();
                        this.u.b(a(e));
                        this.u.a(4);
                        throw new eu(AMapException.ERROR_IO);
                    } catch (ConnectTimeoutException e9) {
                        e = e9;
                        e.printStackTrace();
                        this.u.b(a(e));
                        this.u.a(2);
                        throw new eu(AMapException.ERROR_IO);
                    } catch (IOException e10) {
                        e = e10;
                        e.printStackTrace();
                        this.u.a(7);
                        throw new eu(AMapException.ERROR_IO);
                    } catch (Throwable th5) {
                        th = th5;
                        ga.a(th, "ht", "mPt");
                        this.u.a(9);
                        throw new eu(AMapException.ERROR_UNKNOWN);
                    }
                }
                this.u.d();
                return hjVarB;
            } catch (eu e11) {
                e = e11;
            } catch (ConnectException e12) {
                e = e12;
            } catch (MalformedURLException e13) {
                e = e13;
            } catch (SocketException e14) {
                e = e14;
            } catch (SocketTimeoutException e15) {
                e = e15;
            } catch (ConnectTimeoutException e16) {
                e = e16;
            } catch (InterruptedIOException unused2) {
            } catch (UnknownHostException e17) {
                e = e17;
            } catch (SSLException e18) {
                e = e18;
            } catch (IOException e19) {
                e = e19;
            } catch (Throwable th6) {
                th = th6;
            }
        } catch (Throwable th7) {
            if (0 != 0) {
                try {
                    dataOutputStream2.disconnect();
                } catch (Throwable th8) {
                    ga.a(th8, "ht", "mPt");
                }
            }
            this.u.d();
            throw th7;
        }
    }

    /* compiled from: HttpUrlUtil.java */
    public static class b {
        public HttpURLConnection a;
        public int b = this.b;
        public int b = this.b;

        public b(HttpURLConnection httpURLConnection) {
            this.a = httpURLConnection;
        }
    }

    private hg c() {
        try {
            SoftReference<hg> softReference = t;
            if (softReference == null || softReference.get() == null) {
                t = new SoftReference<>(new hg(ew.c, this.b));
            }
            hg hgVar = k != null ? t.get() : null;
            return hgVar == null ? new hg(ew.c, this.b) : hgVar;
        } catch (Throwable th) {
            gd.c(th, "ht", "gsf");
            return null;
        }
    }

    /* JADX WARN: Removed duplicated region for block: B:125:0x026f  */
    /* JADX WARN: Removed duplicated region for block: B:133:0x029f  */
    /* JADX WARN: Removed duplicated region for block: B:134:0x02ae  */
    /* JADX WARN: Removed duplicated region for block: B:141:0x0204 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:143:0x00d3 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:19:0x0062  */
    /* JADX WARN: Removed duplicated region for block: B:43:0x00d0  */
    /* JADX WARN: Removed duplicated region for block: B:77:0x014a A[Catch: all -> 0x01b9, TryCatch #2 {all -> 0x01b9, blocks: (B:45:0x00d3, B:48:0x00eb, B:50:0x00ee, B:52:0x00f2, B:54:0x00f8, B:58:0x0101, B:61:0x010d, B:63:0x0110, B:65:0x0116, B:75:0x0144, B:77:0x014a, B:79:0x0154, B:81:0x0167, B:83:0x018f, B:85:0x01b0, B:86:0x01b3, B:66:0x012e, B:68:0x0132, B:70:0x0135, B:72:0x013b, B:73:0x0140), top: B:143:0x00d3 }] */
    /* JADX WARN: Removed duplicated region for block: B:89:0x01bd  */
    /* JADX WARN: Removed duplicated region for block: B:92:0x01eb  */
    /* JADX WARN: Removed duplicated region for block: B:93:0x01f0  */
    /* JADX WARN: Removed duplicated region for block: B:95:0x01f3  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    private com.amap.api.mapcore.util.hf.b a(com.amap.api.mapcore.util.hi r17, boolean r18, boolean r19) throws com.amap.api.mapcore.util.eu, java.io.IOException {
        /*
            Method dump skipped, instructions count: 700
            To view this dump change 'Code comments level' option to 'DEBUG'
        */
        throw new UnsupportedOperationException("Method not decompiled: com.amap.api.mapcore.util.hf.a(com.amap.api.mapcore.util.hi, boolean, boolean):com.amap.api.mapcore.util.hf$b");
    }

    private static String a(HttpURLConnection httpURLConnection) {
        List<String> list;
        if (httpURLConnection == null) {
            return "";
        }
        try {
            Map<String, List<String>> headerFields = httpURLConnection.getHeaderFields();
            if (headerFields != null && (list = headerFields.get("gsid")) != null && list.size() > 0) {
                return list.get(0);
            }
        } catch (Throwable unused) {
        }
        return "";
    }

    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Removed duplicated region for block: B:104:0x0178 A[Catch: all -> 0x01cd, IOException -> 0x01d3, SocketTimeoutException -> 0x0201, ConnectTimeoutException -> 0x0206, TRY_ENTER, TryCatch #20 {SocketTimeoutException -> 0x0201, ConnectTimeoutException -> 0x0206, IOException -> 0x01d3, all -> 0x01cd, blocks: (B:3:0x0009, B:5:0x001d, B:7:0x0027, B:9:0x002d, B:10:0x0034, B:43:0x00a6, B:104:0x0178, B:105:0x01cc), top: B:166:0x0009 }] */
    /* JADX WARN: Removed duplicated region for block: B:157:0x0226 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:161:0x0231 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:167:0x0210 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:171:0x021b A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:183:? A[SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:40:0x00a1 A[PHI: r4
      0x00a1: PHI (r4v10 java.lang.String) = (r4v0 java.lang.String), (r4v26 java.lang.String), (r4v26 java.lang.String) binds: [B:4:0x001b, B:152:0x00a1, B:12:0x0044] A[DONT_GENERATE, DONT_INLINE]] */
    /* JADX WARN: Removed duplicated region for block: B:43:0x00a6 A[Catch: all -> 0x01cd, IOException -> 0x01d3, SocketTimeoutException -> 0x0201, ConnectTimeoutException -> 0x0206, TRY_ENTER, TRY_LEAVE, TryCatch #20 {SocketTimeoutException -> 0x0201, ConnectTimeoutException -> 0x0206, IOException -> 0x01d3, all -> 0x01cd, blocks: (B:3:0x0009, B:5:0x001d, B:7:0x0027, B:9:0x002d, B:10:0x0034, B:43:0x00a6, B:104:0x0178, B:105:0x01cc), top: B:166:0x0009 }] */
    /* JADX WARN: Type inference failed for: r6v1 */
    /* JADX WARN: Type inference failed for: r6v19 */
    /* JADX WARN: Type inference failed for: r6v2 */
    /* JADX WARN: Type inference failed for: r6v4 */
    /* JADX WARN: Type inference failed for: r6v5 */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    private com.amap.api.mapcore.util.hj a(com.amap.api.mapcore.util.hf.b r17, boolean r18) throws java.lang.Throwable {
        /*
            Method dump skipped, instructions count: 571
            To view this dump change 'Code comments level' option to 'DEBUG'
        */
        throw new UnsupportedOperationException("Method not decompiled: com.amap.api.mapcore.util.hf.a(com.amap.api.mapcore.util.hf$b, boolean):com.amap.api.mapcore.util.hj");
    }

    private static String b(Map<String, List<String>> map) {
        try {
            List<String> list = map.get("sc");
            if (list == null || list.size() <= 0) {
                return "";
            }
            String str = list.get(0);
            if (TextUtils.isEmpty(str)) {
                return "";
            }
            if (str.contains("#")) {
                String[] strArrSplit = str.split("#");
                if (strArrSplit.length <= 1) {
                    return "";
                }
                str = strArrSplit[0];
            }
            return str;
        } catch (Throwable unused) {
            return "";
        }
    }

    /* JADX WARN: Removed duplicated region for block: B:17:0x003c  */
    /* JADX WARN: Removed duplicated region for block: B:19:0x003f A[RETURN] */
    /* JADX WARN: Removed duplicated region for block: B:20:0x0040  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    private boolean a(java.util.Map<java.lang.String, java.util.List<java.lang.String>> r7, boolean r8) {
        /*
            r6 = this;
            java.lang.String r0 = "#"
            java.lang.String r1 = "lct"
            r2 = 1
            r3 = 0
            java.lang.String r4 = "sc"
            java.lang.Object r4 = r7.get(r4)     // Catch: java.lang.Throwable -> L72
            java.util.List r4 = (java.util.List) r4     // Catch: java.lang.Throwable -> L72
            if (r4 == 0) goto L3c
            int r5 = r4.size()     // Catch: java.lang.Throwable -> L72
            if (r5 <= 0) goto L3c
            java.lang.Object r4 = r4.get(r3)     // Catch: java.lang.Throwable -> L72
            java.lang.String r4 = (java.lang.String) r4     // Catch: java.lang.Throwable -> L72
            boolean r5 = android.text.TextUtils.isEmpty(r4)     // Catch: java.lang.Throwable -> L72
            if (r5 != 0) goto L3c
            boolean r5 = r4.contains(r0)     // Catch: java.lang.Throwable -> L72
            if (r5 != 0) goto L2a
        L28:
            r0 = r2
            goto L3d
        L2a:
            java.lang.String[] r0 = r4.split(r0)     // Catch: java.lang.Throwable -> L72
            int r4 = r0.length     // Catch: java.lang.Throwable -> L72
            if (r4 <= r2) goto L3c
            java.lang.String r4 = "1"
            r0 = r0[r2]     // Catch: java.lang.Throwable -> L72
            boolean r0 = r4.equals(r0)     // Catch: java.lang.Throwable -> L72
            if (r0 == 0) goto L3c
            goto L28
        L3c:
            r0 = r3
        L3d:
            if (r0 != 0) goto L40
            return r3
        L40:
            if (r8 == 0) goto L73
            boolean r8 = r7.containsKey(r1)     // Catch: java.lang.Throwable -> L72
            if (r8 == 0) goto L72
            java.lang.Object r7 = r7.get(r1)     // Catch: java.lang.Throwable -> L72
            java.util.List r7 = (java.util.List) r7     // Catch: java.lang.Throwable -> L72
            if (r7 == 0) goto L72
            int r8 = r7.size()     // Catch: java.lang.Throwable -> L72
            if (r8 <= 0) goto L72
            java.lang.Object r7 = r7.get(r3)     // Catch: java.lang.Throwable -> L72
            java.lang.String r7 = (java.lang.String) r7     // Catch: java.lang.Throwable -> L72
            boolean r8 = android.text.TextUtils.isEmpty(r7)     // Catch: java.lang.Throwable -> L72
            if (r8 != 0) goto L72
            java.lang.Long r7 = java.lang.Long.valueOf(r7)     // Catch: java.lang.Throwable -> L72
            long r7 = r7.longValue()     // Catch: java.lang.Throwable -> L72
            java.lang.String r0 = r6.j     // Catch: java.lang.Throwable -> L72
            boolean r7 = com.amap.api.mapcore.util.ew.a(r0, r7)     // Catch: java.lang.Throwable -> L72
            r2 = r7
            goto L73
        L72:
            r2 = r3
        L73:
            return r2
        */
        throw new UnsupportedOperationException("Method not decompiled: com.amap.api.mapcore.util.hf.a(java.util.Map, boolean):boolean");
    }

    private void a(Map<String, String> map, HttpURLConnection httpURLConnection, boolean z) {
        String str;
        c cVarF;
        if (map != null) {
            try {
                for (String str2 : map.keySet()) {
                    httpURLConnection.addRequestProperty(str2, map.get(str2));
                }
            } catch (Throwable th) {
                ga.a(th, "ht", "adh");
                return;
            }
        }
        if (hb.d != null) {
            for (String str3 : hb.d.keySet()) {
                httpURLConnection.addRequestProperty(str3, hb.d.get(str3));
            }
        }
        if (z && !this.m.contains("/v3/iasdkauth") && !TextUtils.isEmpty(this.j) && ew.a(this.j)) {
            this.o = true;
            httpURLConnection.addRequestProperty("lct", String.valueOf(ew.c(this.j)));
        }
        httpURLConnection.addRequestProperty("csid", this.g);
        if (a(this.u.c.e)) {
            f fVar = this.u;
            if (TextUtils.isEmpty(fVar.c.c)) {
                str = "";
            } else {
                String strB = fa.b(gx.a(fVar.c.c.getBytes(), "YXBtX25ldHdvcmtf".getBytes()));
                new StringBuilder("上报本次请求serverIp:").append(fVar.c.c).append("加密后：").append(strB);
                str = strB;
            }
            if (!TextUtils.isEmpty(str)) {
                httpURLConnection.addRequestProperty("sip", str);
            }
            if (ew.j && (cVarF = ew.f()) != null) {
                httpURLConnection.addRequestProperty("nls", cVarF.b());
                this.u.e = cVarF;
            }
            a aVarE = ew.e();
            if (aVarE != null) {
                httpURLConnection.addRequestProperty("nlf", aVarE.b());
                this.u.d = aVarE;
            }
        }
    }

    /* compiled from: HttpUrlUtil.java */
    private static class e implements HostnameVerifier {
        private String a;
        private String b;

        private e() {
        }

        /* synthetic */ e(byte b) {
            this();
        }

        public final void a(String str) {
            String[] strArrSplit;
            if (!TextUtils.isEmpty(this.a) && str.contains(":") && (strArrSplit = str.split(":")) != null && strArrSplit.length > 0) {
                this.a = strArrSplit[0];
            } else {
                this.a = str;
            }
        }

        public final void b(String str) {
            this.b = str;
        }

        public final String a() {
            return this.b;
        }

        @Override // javax.net.ssl.HostnameVerifier
        public final boolean verify(String str, SSLSession sSLSession) {
            HostnameVerifier defaultHostnameVerifier = HttpsURLConnection.getDefaultHostnameVerifier();
            if (!TextUtils.isEmpty(this.a)) {
                return this.a.equals(str);
            }
            if (!TextUtils.isEmpty(this.b)) {
                return defaultHostnameVerifier.verify(this.b, sSLSession);
            }
            return defaultHostnameVerifier.verify(str, sSLSession);
        }
    }

    /* compiled from: HttpUrlUtil.java */
    private static class d {
        private Vector<e> a;
        private volatile e b;

        private d() {
            this.a = new Vector<>();
            this.b = new e((byte) 0);
        }

        /* synthetic */ d(byte b) {
            this();
        }

        public final e a(String str) {
            if (TextUtils.isEmpty(str)) {
                return this.b;
            }
            byte b = 0;
            for (int i = 0; i < this.a.size(); i++) {
                e eVar = this.a.get(i);
                if (eVar != null && eVar.a().equals(str)) {
                    return eVar;
                }
            }
            e eVar2 = new e(b);
            eVar2.b(str);
            this.a.add(eVar2);
            return eVar2;
        }
    }

    static String a(Map<String, String> map) {
        if (map == null) {
            return null;
        }
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, String> entry : map.entrySet()) {
            String key = entry.getKey();
            String value = entry.getValue();
            if (value == null) {
                value = "";
            }
            if (sb.length() > 0) {
                sb.append(com.alipay.sdk.m.s.a.n);
            }
            sb.append(URLEncoder.encode(key));
            sb.append("=");
            sb.append(URLEncoder.encode(value));
        }
        return sb.toString();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean a(String str) {
        if (this.l) {
            return true;
        }
        return (!TextUtils.isEmpty(this.n) && (this.n.contains("rest") || this.n.contains("apilocate"))) || b(str);
    }

    private static boolean b(String str) {
        return str.contains("rest") || str.contains("apilocate");
    }

    private static int a(Exception exc) {
        if (exc instanceof SSLHandshakeException) {
            return 4101;
        }
        if (exc instanceof SSLKeyException) {
            return 4102;
        }
        if (exc instanceof SSLProtocolException) {
            return 4103;
        }
        if (exc instanceof SSLPeerUnverifiedException) {
            return 4104;
        }
        if (exc instanceof ConnectException) {
            return 6101;
        }
        if (exc instanceof SocketException) {
            return 6102;
        }
        if (exc instanceof ConnectTimeoutException) {
            return AsrError.ERROR_NETWORK_NOT_GRANTED;
        }
        if (exc instanceof SocketTimeoutException) {
            return AsrError.ERROR_NETWORK_FAIL_AGENT_READ_UP;
        }
        return 0;
    }

    /* compiled from: HttpUrlUtil.java */
    class f {
        long a = 0;
        long b = 0;
        c c = new c();
        a d;
        c e;
        String f;
        URL g;

        f() {
        }

        public final void a(hi hiVar, URL url) {
            this.g = url;
            this.c.d = url.getPath();
            this.c.e = url.getHost();
            if (!TextUtils.isEmpty(hf.this.n) && hiVar.getDegradeType().b()) {
                c cVar = this.c;
                cVar.c = cVar.e.replace("[", "").replace("]", "");
                this.c.e = hf.this.n;
            }
            if (hiVar.getDegradeType().b()) {
                hiVar.setNon_degrade_final_Host(this.c.e);
            }
            if (hiVar.getDegradeType().d()) {
                this.f = hiVar.getNon_degrade_final_Host();
            }
        }

        public final void a() {
            this.c.h = SystemClock.elapsedRealtime() - this.b;
        }

        public final void b() {
            this.c.i = SystemClock.elapsedRealtime() - this.b;
        }

        public final void c() {
            this.c.j = SystemClock.elapsedRealtime() - this.b;
        }

        public final void a(hj hjVar) {
            c cVarClone;
            try {
                this.c.f = SystemClock.elapsedRealtime() - this.a;
                if (hjVar != null) {
                    hjVar.f = this.c.b.c();
                }
                if (this.c.b.b() && this.c.f > 10000) {
                    ew.a(false, this.c.e);
                }
                if (this.c.b.d()) {
                    ew.a(false, this.f);
                }
                boolean zA = hf.this.a(this.c.e);
                if (zA) {
                    ew.c(this.c);
                    ew.a(true, this.d);
                    if (this.c.f > ew.e && (cVarClone = this.c.clone()) != null) {
                        cVarClone.m = 1;
                        ew.b(cVarClone);
                        new StringBuilder("!!!finish&error-").append(cVarClone.toString());
                        hf.b();
                    }
                }
                ew.a(this.g.toString(), this.c.b.c(), false, zA);
                new StringBuilder("!!!finish-").append(this.c.toString());
                hf.b();
            } catch (Throwable unused) {
            }
        }

        public final void a(int i) {
            "----errorcode-----".concat(String.valueOf(i));
            hf.b();
            try {
                this.c.f = SystemClock.elapsedRealtime() - this.a;
                this.c.m = i;
                if (this.c.b.e()) {
                    ew.a(false, this.c.e);
                }
                boolean zA = hf.this.a(this.c.e);
                if (zA) {
                    if (hf.this.p && !TextUtils.isEmpty(hf.this.n) && this.c.b.b()) {
                        ew.c();
                    }
                    if (this.c.b.c()) {
                        ew.a(this.c.b.c(), this.c.e);
                    }
                    ew.c(this.e);
                    ew.a(false, this.d);
                    ew.b(this.c);
                }
                ew.a(this.g.toString(), this.c.b.c(), true, zA);
                new StringBuilder("!!!error-").append(this.c.toString());
                hf.b();
            } catch (Throwable unused) {
            }
        }

        public final void b(int i) {
            this.c.n = i;
        }

        public final void a(long j) {
            this.c.l = new DecimalFormat("0.00").format(j / 1024.0f);
        }

        public final void d() {
            c cVarClone = this.c.clone();
            if (this.c.f > ew.e) {
                cVarClone.m = 1;
            }
            ew.a(cVarClone);
        }
    }

    /* compiled from: HttpUrlUtil.java */
    public static class c implements Cloneable {
        public String a = "";
        public hi.b b = hi.b.FIRST_NONDEGRADE;
        public String c = "";
        public String d = "";
        public String e = "";
        public long f = 0;
        public long g = 0;
        public long h = 0;
        public long i = 0;
        public long j = 0;
        public String k = "-";
        public String l = "-";
        public int m = 0;
        public int n = 0;

        /* JADX INFO: Access modifiers changed from: protected */
        /* renamed from: a, reason: merged with bridge method [inline-methods] */
        public final c clone() {
            try {
                return (c) super.clone();
            } catch (CloneNotSupportedException unused) {
                return null;
            }
        }

        protected final String b() {
            String str;
            String str2 = !TextUtils.isEmpty(this.c) ? this.c + "#" : "-#";
            if (!TextUtils.isEmpty(this.d)) {
                str = str2 + this.d + "#";
            } else {
                str = str2 + "-#";
            }
            String str3 = (((str + this.b.a() + "#") + this.h + "#") + this.j + "#") + this.f;
            String strB = fa.b(gx.a(str3.getBytes(), "YXBtX25ldHdvcmtf".getBytes()));
            new StringBuilder("上报耗时数据").append(str3).append("加密后：").append(strB);
            hf.b();
            return strB;
        }

        public final String toString() {
            return "RequestInfo{csid='" + this.a + "', degradeType=" + this.b + ", serverIp='" + this.c + "', path='" + this.d + "', hostname='" + this.e + "', totalTime=" + this.f + ", DNSTime=" + this.g + ", connectionTime=" + this.h + ", writeTime=" + this.i + ", readTime=" + this.j + ", serverTime='" + this.k + "', datasize='" + this.l + "', errorcode=" + this.m + ", errorcodeSub=" + this.n + '}';
        }
    }

    /* compiled from: HttpUrlUtil.java */
    public static class a implements Cloneable, Comparable {
        public int a;
        public String b;
        public String c;
        public String d;
        public String e;
        public int f;
        public int g;
        public int h;
        public long i;
        public volatile AtomicInteger j = new AtomicInteger(1);

        public a(c cVar) {
            this.b = cVar.c;
            this.c = cVar.e;
            this.e = cVar.d;
            this.f = cVar.m;
            this.g = cVar.n;
            this.h = cVar.b.a();
            this.d = cVar.a;
            this.i = cVar.f;
            if (this.f == 10) {
                this.a = 0;
            }
        }

        /* renamed from: a, reason: merged with bridge method [inline-methods] */
        public final a clone() {
            try {
                return (a) super.clone();
            } catch (CloneNotSupportedException unused) {
                return null;
            }
        }

        @Override // java.lang.Comparable
        public final int compareTo(Object obj) {
            return this.a - ((a) obj).a;
        }

        public final String b() {
            String str;
            String str2;
            String str3;
            String str4;
            try {
                String str5 = this.f + "#";
                if (!TextUtils.isEmpty(this.e)) {
                    str = str5 + this.e + "#";
                } else {
                    str = str5 + "-#";
                }
                String str6 = (str + this.h + "#") + this.j + "#";
                if (!TextUtils.isEmpty(this.b)) {
                    str2 = str6 + this.b + "#";
                } else {
                    str2 = str6 + "-#";
                }
                if (this.f == 1) {
                    str3 = str2 + this.d + "#";
                } else {
                    str3 = str2 + "-#";
                }
                if (this.f == 1) {
                    str4 = str3 + this.i + "#";
                } else {
                    str4 = str3 + "-#";
                }
                String str7 = (str4 + this.c + "#") + this.g;
                String strB = fa.b(gx.a(str7.getBytes(), "YXBtX25ldHdvcmtf".getBytes()));
                new StringBuilder("上报异常数据").append(str7).append("加密后：").append(strB);
                hf.b();
                return strB;
            } catch (Exception unused) {
                return null;
            }
        }
    }
}
