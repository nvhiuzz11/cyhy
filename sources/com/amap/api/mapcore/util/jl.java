package com.amap.api.mapcore.util;

import java.util.ArrayList;
import java.util.List;

/* compiled from: RssiManager.java */
/* loaded from: classes.dex */
public final class jl {

    /* compiled from: RssiManager.java */
    public static class a implements jj {
        private int a;
        private int b;
        private int c;

        a(int i, int i2, int i3) {
            this.a = i;
            this.b = i2;
            this.c = i3;
        }

        @Override // com.amap.api.mapcore.util.jj
        public final long a() {
            return jl.a(this.a, this.b);
        }

        @Override // com.amap.api.mapcore.util.jj
        public final int b() {
            return this.c;
        }
    }

    public static long a(int i, int i2) {
        return (i2 & 4294967295L) | ((i & 4294967295L) << 32);
    }

    public static synchronized void a(List<jn> list) {
        a aVar;
        if (list != null) {
            if (!list.isEmpty()) {
                ArrayList arrayList = new ArrayList(list.size());
                for (jn jnVar : list) {
                    if (jnVar instanceof jp) {
                        jp jpVar = (jp) jnVar;
                        aVar = new a(jpVar.j, jpVar.k, jpVar.c);
                    } else if (jnVar instanceof jq) {
                        jq jqVar = (jq) jnVar;
                        aVar = new a(jqVar.j, jqVar.k, jqVar.c);
                    } else if (jnVar instanceof jr) {
                        jr jrVar = (jr) jnVar;
                        aVar = new a(jrVar.j, jrVar.k, jrVar.c);
                    } else if (jnVar instanceof jo) {
                        jo joVar = (jo) jnVar;
                        aVar = new a(joVar.k, joVar.l, joVar.c);
                    }
                    arrayList.add(aVar);
                }
                jk.a().a(arrayList);
            }
        }
    }
}
