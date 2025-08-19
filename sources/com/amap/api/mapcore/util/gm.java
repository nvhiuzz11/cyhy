package com.amap.api.mapcore.util;

import android.content.Context;
import com.amap.api.mapcore.util.fh;
import com.amap.api.mapcore.util.go;
import java.util.List;

/* compiled from: MsgProcessorDelegate.java */
/* loaded from: classes.dex */
public final class gm {
    private Context a;
    private fh b;
    private boolean c = true;
    private String d = "40C27E38DCAD404B5465362914090908";
    private il e = new il(this.d);

    public final void a(Context context, boolean z, String str, String str2, String str3, String[] strArr) {
        try {
            fh fhVarA = new fh.a(str, str2, str).a(strArr).a(str3).a();
            if (context == null) {
                return;
            }
            Context applicationContext = context.getApplicationContext();
            this.a = applicationContext;
            this.b = fhVarA;
            this.c = z;
            this.e.a(applicationContext, fhVarA);
        } catch (eu unused) {
        }
    }

    public final void a(String str, String str2) {
        List<fh> listA = this.e.a(this.a);
        go goVar = go.a.a;
        go.a(this.a, str, str2, listA, this.c, this.b);
    }
}
