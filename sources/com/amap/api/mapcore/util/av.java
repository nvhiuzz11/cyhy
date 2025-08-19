package com.amap.api.mapcore.util;

import android.content.Context;
import java.util.LinkedHashMap;
import java.util.Map;

/* compiled from: TaskManager.java */
/* loaded from: classes.dex */
public final class av {
    private static av a;
    private ii b;
    private LinkedHashMap<String, ij> c = new LinkedHashMap<>();
    private boolean d = true;

    public static av a() {
        return c();
    }

    private static synchronized av c() {
        try {
            av avVar = a;
            if (avVar == null) {
                a = new av();
            } else if (avVar.b == null) {
                avVar.b = ii.b();
            }
        } catch (Throwable th) {
            th.printStackTrace();
        }
        return a;
    }

    private av() {
        try {
            this.b = ii.b();
        } catch (Throwable th) {
            th.printStackTrace();
        }
    }

    private void d() {
        synchronized (this.c) {
            if (this.c.size() <= 0) {
                return;
            }
            for (Map.Entry<String, ij> entry : this.c.entrySet()) {
                entry.getKey();
                ((ar) entry.getValue()).a();
            }
            this.c.clear();
        }
    }

    public final void a(au auVar) {
        synchronized (this.c) {
            ar arVar = (ar) this.c.get(auVar.b());
            if (arVar == null) {
                return;
            }
            arVar.a();
            this.c.remove(auVar.b());
        }
    }

    public final void a(au auVar, Context context) throws eu {
        if (!this.c.containsKey(auVar.b())) {
            ar arVar = new ar((bl) auVar, context.getApplicationContext(), (byte) 0);
            synchronized (this.c) {
                this.c.put(auVar.b(), arVar);
            }
        }
        this.b.a(this.c.get(auVar.b()));
    }

    public final void b() {
        d();
        this.b.c();
        this.b = null;
        e();
    }

    private static void e() {
        a = null;
    }

    public final void b(au auVar) {
        ar arVar = (ar) this.c.get(auVar.b());
        if (arVar != null) {
            synchronized (this.c) {
                arVar.b();
                this.c.remove(auVar.b());
            }
        }
    }
}
