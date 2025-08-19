package com.amap.api.mapcore.util;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import com.amap.api.maps.AMapException;
import com.amap.api.maps.offlinemap.OfflineMapCity;
import com.amap.api.maps.offlinemap.OfflineMapProvince;
import java.io.File;
import java.util.Iterator;
import java.util.List;
import java.util.Vector;
import org.json.JSONException;

/* compiled from: OfflineDownloadManager.java */
/* loaded from: classes.dex */
public class am {
    public static String a = "";
    public static boolean b = false;
    public static String d = "";
    private static volatile am k;
    public aq f;
    as g;
    private Context i;
    private a l;
    private av m;
    private bb n;
    private boolean j = true;
    List<al> c = new Vector();
    private ii o = null;
    private ii p = null;
    private ii q = null;
    b e = null;
    ap h = null;
    private boolean r = true;

    /* compiled from: OfflineDownloadManager.java */
    public interface a {
        void a();

        void a(al alVar);

        void b(al alVar);

        void c(al alVar);
    }

    static /* synthetic */ boolean f(am amVar) {
        amVar.j = false;
        return false;
    }

    private am(Context context) {
        this.i = context;
    }

    public static am a(Context context) {
        if (k == null) {
            synchronized (am.class) {
                if (k == null && !b) {
                    k = new am(context.getApplicationContext());
                }
            }
        }
        return k;
    }

    public final void a() {
        this.n = bb.a(this.i.getApplicationContext());
        g();
        this.e = new b(this.i.getMainLooper());
        this.f = new aq(this.i);
        this.m = av.a();
        j(dl.c(this.i));
        try {
            h();
        } catch (Throwable th) {
            th.printStackTrace();
        }
        synchronized (this.c) {
            Iterator<OfflineMapProvince> it = this.f.a().iterator();
            while (it.hasNext()) {
                Iterator<OfflineMapCity> it2 = it.next().getCityList().iterator();
                while (it2.hasNext()) {
                    OfflineMapCity next = it2.next();
                    if (next != null) {
                        this.c.add(new al(this.i, next));
                    }
                }
            }
        }
        ap apVar = new ap(this.i);
        this.h = apVar;
        apVar.start();
    }

    private void g() {
        try {
            aw awVarA = this.n.a("000001");
            if (awVarA != null) {
                this.n.c("000001");
                awVarA.c("100000");
                this.n.a(awVarA);
            }
        } catch (Throwable th) {
            gd.c(th, "OfflineDownloadManager", "changeBadCase");
        }
    }

    private void h() {
        String strC;
        if ("".equals(dl.c(this.i))) {
            return;
        }
        File file = new File(dl.c(this.i) + "offlinemapv4.png");
        if (!file.exists()) {
            strC = bj.a(this.i, "offlinemapv4.png");
        } else {
            strC = bj.c(file);
        }
        if (strC != null) {
            try {
                g(strC);
            } catch (JSONException e) {
                if (file.exists()) {
                    file.delete();
                }
                gd.c(e, "MapDownloadManager", "paseJson io");
                e.printStackTrace();
            }
        }
    }

    private void g(String str) throws JSONException {
        aq aqVar;
        List<OfflineMapProvince> listA = bj.a(str, this.i.getApplicationContext());
        if (listA == null || listA.size() == 0 || (aqVar = this.f) == null) {
            return;
        }
        aqVar.a(listA);
    }

    private void i() {
        Iterator<aw> it = this.n.a().iterator();
        while (it.hasNext()) {
            aw next = it.next();
            if (next != null && next.c() != null && next.e().length() > 0) {
                if (next.l != 4 && next.l != 7 && next.l >= 0) {
                    next.l = 3;
                }
                al alVarH = h(next.c());
                if (alVarH != null) {
                    String strD = next.d();
                    if (strD != null && b(d, strD)) {
                        alVarH.a(7);
                    } else {
                        alVarH.a(next.l);
                        alVarH.setCompleteCode(next.g());
                    }
                    if (next.d().length() > 0) {
                        alVarH.setVersion(next.d());
                    }
                    List<String> listB = this.n.b(next.e());
                    StringBuffer stringBuffer = new StringBuffer();
                    Iterator<String> it2 = listB.iterator();
                    while (it2.hasNext()) {
                        stringBuffer.append(it2.next());
                        stringBuffer.append(com.alipay.sdk.m.u.i.b);
                    }
                    alVarH.a(stringBuffer.toString());
                    aq aqVar = this.f;
                    if (aqVar != null) {
                        aqVar.a(alVarH);
                    }
                }
            }
        }
    }

    public final void b() {
        i();
        a aVar = this.l;
        if (aVar != null) {
            try {
                aVar.a();
            } catch (Throwable th) {
                gd.c(th, "OfflineDownloadManager", "verifyCallBack");
            }
        }
    }

    public final void a(final String str) {
        try {
            if (str == null) {
                a aVar = this.l;
                if (aVar != null) {
                    aVar.b(null);
                    return;
                }
                return;
            }
            if (this.o == null) {
                this.o = dk.a("AMapOfflineCheckUpdate");
            }
            this.o.a(new ij() { // from class: com.amap.api.mapcore.util.am.1
                @Override // com.amap.api.mapcore.util.ij
                public final void runTask() {
                    al alVarH = am.this.h(str);
                    if (alVarH != null) {
                        try {
                            if (!alVarH.c().equals(alVarH.c) && !alVarH.c().equals(alVarH.e)) {
                                String pinyin = alVarH.getPinyin();
                                if (pinyin.length() > 0) {
                                    String strD = am.this.n.d(pinyin);
                                    if (strD == null) {
                                        strD = alVarH.getVersion();
                                    }
                                    if (am.d.length() > 0 && strD != null && am.b(am.d, strD)) {
                                        alVarH.j();
                                    }
                                }
                            }
                            if (am.this.l != null) {
                                synchronized (am.this) {
                                    try {
                                        am.this.l.b(alVarH);
                                    } finally {
                                        return;
                                    }
                                }
                                return;
                            }
                            return;
                        } catch (Exception unused) {
                            if (am.this.l != null) {
                                synchronized (am.this) {
                                    try {
                                        am.this.l.b(alVarH);
                                    } finally {
                                        return;
                                    }
                                    return;
                                }
                            }
                            return;
                        } catch (Throwable th) {
                            if (am.this.l != null) {
                                synchronized (am.this) {
                                    try {
                                        am.this.l.b(alVarH);
                                    } finally {
                                        throw th;
                                    }
                                }
                            }
                            throw th;
                        }
                    }
                    am.this.j();
                    an anVarC = new ao(am.this.i, am.d).c();
                    if (am.this.l != null) {
                        if (anVarC == null) {
                            if (am.this.l != null) {
                                synchronized (am.this) {
                                    try {
                                        am.this.l.b(alVarH);
                                    } finally {
                                        return;
                                    }
                                }
                                return;
                            }
                            return;
                        }
                        if (anVarC.a()) {
                            am.this.c();
                        }
                    }
                    if (am.this.l != null) {
                        synchronized (am.this) {
                            try {
                                am.this.l.b(alVarH);
                            } finally {
                            }
                        }
                    }
                }
            });
        } catch (Throwable th) {
            gd.c(th, "OfflineDownloadManager", "checkUpdate");
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void j() throws AMapException {
        if (!dl.d(this.i)) {
            throw new AMapException(AMapException.ERROR_CONNECTION);
        }
    }

    protected final void c() throws AMapException {
        if (this.f == null) {
            return;
        }
        at atVar = new at(this.i, "");
        atVar.a(this.i);
        List<OfflineMapProvince> listC = atVar.c();
        if (this.c != null) {
            this.f.a(listC);
        }
        List<al> list = this.c;
        if (list != null) {
            synchronized (list) {
                Iterator<OfflineMapProvince> it = this.f.a().iterator();
                while (it.hasNext()) {
                    Iterator<OfflineMapCity> it2 = it.next().getCityList().iterator();
                    while (it2.hasNext()) {
                        OfflineMapCity next = it2.next();
                        for (al alVar : this.c) {
                            if (next.getPinyin().equals(alVar.getPinyin())) {
                                String version = alVar.getVersion();
                                if (alVar.getState() == 4 && d.length() > 0 && b(d, version)) {
                                    alVar.j();
                                    alVar.setUrl(next.getUrl());
                                    alVar.s();
                                } else {
                                    alVar.setCity(next.getCity());
                                    alVar.setUrl(next.getUrl());
                                    alVar.s();
                                    alVar.setAdcode(next.getAdcode());
                                    alVar.setVersion(next.getVersion());
                                    alVar.setSize(next.getSize());
                                    alVar.setCode(next.getCode());
                                    alVar.setJianpin(next.getJianpin());
                                    alVar.setPinyin(next.getPinyin());
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static boolean b(String str, String str2) {
        for (int i = 0; i < str2.length(); i++) {
            try {
                if (str.charAt(i) > str2.charAt(i)) {
                    return true;
                }
                if (str.charAt(i) < str2.charAt(i)) {
                    return false;
                }
            } catch (Throwable unused) {
            }
        }
        return false;
    }

    public final boolean b(String str) {
        return h(str) != null;
    }

    public final void c(String str) {
        al alVarH = h(str);
        if (alVarH == null) {
            a aVar = this.l;
            if (aVar != null) {
                try {
                    aVar.c(alVarH);
                    return;
                } catch (Throwable th) {
                    gd.c(th, "OfflineDownloadManager", "remove");
                    return;
                }
            }
            return;
        }
        d(alVarH);
        a(alVarH, true);
    }

    public final void a(al alVar) {
        a(alVar, false);
    }

    private void a(final al alVar, final boolean z) {
        if (this.g == null) {
            this.g = new as(this.i);
        }
        if (this.p == null) {
            this.p = dk.a("AMapOfflineRemove");
        }
        try {
            this.p.a(new ij() { // from class: com.amap.api.mapcore.util.am.2
                @Override // com.amap.api.mapcore.util.ij
                public final void runTask() {
                    try {
                        if (alVar.c().equals(alVar.a)) {
                            if (am.this.l != null) {
                                am.this.l.c(alVar);
                                return;
                            }
                            return;
                        }
                        if (alVar.getState() != 7 && alVar.getState() != -1) {
                            am.this.g.a(alVar);
                            if (am.this.l != null) {
                                am.this.l.c(alVar);
                                return;
                            }
                            return;
                        }
                        am.this.g.a(alVar);
                        if (!z || am.this.l == null) {
                            return;
                        }
                        am.this.l.c(alVar);
                    } catch (Throwable th) {
                        gd.c(th, "requestDelete", "removeExcecRunnable");
                    }
                }
            });
        } catch (Throwable th) {
            gd.c(th, "requestDelete", "removeExcecRunnable");
        }
    }

    public final void b(al alVar) {
        try {
            av avVar = this.m;
            if (avVar != null) {
                avVar.a(alVar, this.i);
            }
        } catch (eu e) {
            e.printStackTrace();
        }
    }

    public final void c(al alVar) {
        aq aqVar = this.f;
        if (aqVar != null) {
            aqVar.a(alVar);
        }
        b bVar = this.e;
        if (bVar != null) {
            Message messageObtainMessage = bVar.obtainMessage();
            messageObtainMessage.obj = alVar;
            this.e.sendMessage(messageObtainMessage);
        }
    }

    public final void d() {
        synchronized (this.c) {
            for (al alVar : this.c) {
                if (alVar.c().equals(alVar.c) || alVar.c().equals(alVar.b)) {
                    d(alVar);
                    alVar.g();
                }
            }
        }
    }

    public final void e() {
        synchronized (this.c) {
            Iterator<al> it = this.c.iterator();
            while (true) {
                if (!it.hasNext()) {
                    break;
                }
                al next = it.next();
                if (next.c().equals(next.c)) {
                    next.g();
                    break;
                }
            }
        }
    }

    public final void f() {
        ii iiVar = this.o;
        if (iiVar != null) {
            iiVar.c();
        }
        ii iiVar2 = this.q;
        if (iiVar2 != null) {
            iiVar2.c();
        }
        ap apVar = this.h;
        if (apVar != null) {
            if (apVar.isAlive()) {
                this.h.interrupt();
            }
            this.h = null;
        }
        b bVar = this.e;
        if (bVar != null) {
            bVar.removeCallbacksAndMessages(null);
            this.e = null;
        }
        av avVar = this.m;
        if (avVar != null) {
            avVar.b();
        }
        aq aqVar = this.f;
        if (aqVar != null) {
            aqVar.g();
        }
        k();
        this.j = true;
        l();
    }

    private static void k() {
        k = null;
        b = true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public al h(String str) {
        if (str == null || str.length() <= 0) {
            return null;
        }
        synchronized (this.c) {
            for (al alVar : this.c) {
                if (str.equals(alVar.getCity()) || str.equals(alVar.getPinyin())) {
                    return alVar;
                }
            }
            return null;
        }
    }

    private al i(String str) {
        if (str == null || str.length() <= 0) {
            return null;
        }
        synchronized (this.c) {
            for (al alVar : this.c) {
                if (str.equals(alVar.getCode())) {
                    return alVar;
                }
            }
            return null;
        }
    }

    public final void d(String str) throws AMapException {
        al alVarH = h(str);
        if (str == null || str.length() <= 0 || alVarH == null) {
            throw new AMapException(AMapException.ERROR_INVALID_PARAMETER);
        }
        f(alVarH);
    }

    public final void e(String str) throws AMapException {
        al alVarI = i(str);
        if (alVarI != null) {
            f(alVarI);
            return;
        }
        throw new AMapException(AMapException.ERROR_INVALID_PARAMETER);
    }

    private void f(final al alVar) throws AMapException {
        j();
        if (alVar == null) {
            throw new AMapException(AMapException.ERROR_INVALID_PARAMETER);
        }
        if (this.q == null) {
            this.q = dk.a("AMapOfflineDownload");
        }
        try {
            this.q.a(new ij() { // from class: com.amap.api.mapcore.util.am.3
                @Override // com.amap.api.mapcore.util.ij
                public final void runTask() {
                    try {
                        if (am.this.j) {
                            am.this.j();
                            an anVarC = new ao(am.this.i, am.d).c();
                            if (anVarC != null) {
                                am.f(am.this);
                                if (anVarC.a()) {
                                    am.this.c();
                                }
                            }
                        }
                        alVar.setVersion(am.d);
                        alVar.f();
                    } catch (AMapException e) {
                        e.printStackTrace();
                    } catch (Throwable th) {
                        gd.c(th, "OfflineDownloadManager", "startDownloadRunnable");
                    }
                }
            });
        } catch (Throwable th) {
            gd.c(th, "startDownload", "downloadExcecRunnable");
        }
    }

    public final void d(al alVar) {
        av avVar = this.m;
        if (avVar != null) {
            avVar.a(alVar);
        }
    }

    public final void e(al alVar) {
        av avVar = this.m;
        if (avVar != null) {
            avVar.b(alVar);
        }
    }

    public final void a(a aVar) {
        this.l = aVar;
    }

    private void l() {
        synchronized (this) {
            this.l = null;
        }
    }

    /* compiled from: OfflineDownloadManager.java */
    class b extends Handler {
        public b(Looper looper) {
            super(looper);
        }

        @Override // android.os.Handler
        public final void handleMessage(Message message) {
            try {
                message.getData();
                Object obj = message.obj;
                if (obj instanceof al) {
                    al alVar = (al) obj;
                    new StringBuilder("OfflineMapHandler handleMessage CitObj  name: ").append(alVar.getCity()).append(" complete: ").append(alVar.getcompleteCode()).append(" status: ").append(alVar.getState());
                    if (am.this.l != null) {
                        am.this.l.a(alVar);
                    }
                }
            } catch (Throwable th) {
                th.printStackTrace();
            }
        }
    }

    public final String f(String str) {
        al alVarH;
        return (str == null || (alVarH = h(str)) == null) ? "" : alVarH.getAdcode();
    }

    private static void j(String str) {
        a = str;
    }
}
