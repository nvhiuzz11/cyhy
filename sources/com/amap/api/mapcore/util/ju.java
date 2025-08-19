package com.amap.api.mapcore.util;

import com.lzy.okgo.OkGo;
import java.util.ArrayList;
import java.util.HashMap;

/* compiled from: CellAgeEstimator.java */
/* loaded from: classes.dex */
public final class ju {
    private HashMap<String, jv> a = new HashMap<>();
    private long b = 0;

    public final long a(jv jvVar) {
        if (jvVar == null) {
            return 0L;
        }
        HashMap<String, jv> map = this.a;
        String strB = jvVar.b();
        jv jvVar2 = map.get(strB);
        if (jvVar2 == null) {
            jvVar.n = ix.b();
            map.put(strB, jvVar);
            return 0L;
        }
        if (jvVar2.a() != jvVar.a()) {
            jvVar.n = ix.b();
            map.put(strB, jvVar);
            return 0L;
        }
        jvVar.n = jvVar2.n;
        map.put(strB, jvVar);
        return (ix.b() - jvVar2.n) / 1000;
    }

    public final void a() {
        this.a.clear();
        this.b = 0L;
    }

    public final void a(ArrayList<? extends jv> arrayList) {
        if (arrayList != null) {
            long jB = ix.b();
            long j = this.b;
            if (j <= 0 || jB - j >= OkGo.DEFAULT_MILLISECONDS) {
                HashMap<String, jv> map = this.a;
                int size = arrayList.size();
                for (int i = 0; i < size; i++) {
                    jv jvVar = arrayList.get(i);
                    jv jvVar2 = map.get(jvVar.b());
                    if (jvVar2 != null) {
                        if (jvVar2.a() == jvVar.a()) {
                            jvVar.n = jvVar2.n;
                        } else {
                            jvVar.n = jB;
                        }
                    }
                }
                map.clear();
                int size2 = arrayList.size();
                for (int i2 = 0; i2 < size2; i2++) {
                    jv jvVar3 = arrayList.get(i2);
                    map.put(jvVar3.b(), jvVar3);
                }
                this.b = jB;
            }
        }
    }
}
