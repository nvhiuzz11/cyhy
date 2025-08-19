package com.amap.api.mapcore.util;

import android.content.Context;
import com.tencent.connect.common.Constants;
import java.lang.ref.WeakReference;

/* compiled from: MarkInfoManager.java */
/* loaded from: classes.dex */
public class hn {
    static WeakReference<hl> a;

    public static void a(final String str, final Context context) {
        gd.d().submit(new Runnable() { // from class: com.amap.api.mapcore.util.hn.1
            @Override // java.lang.Runnable
            public final void run() {
                synchronized (hn.class) {
                    try {
                        String strA = fd.a(fi.a(str));
                        hl hlVarA = hs.a(hn.a);
                        hs.a(context, hlVarA, gb.j, 50, 102400, Constants.VIA_REPORT_TYPE_SHARE_TO_QQ);
                        if (hlVarA.e == null) {
                            hlVarA.e = new gt(new gw(new gv()));
                        }
                        hm.a(strA, fi.a(" \"timestamp\":\"" + fi.a(System.currentTimeMillis(), "yyyyMMdd HH:mm:ss") + "\",\"details\":" + str), hlVarA);
                    } finally {
                    }
                }
            }
        });
    }
}
