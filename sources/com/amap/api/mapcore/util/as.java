package com.amap.api.mapcore.util;

import android.content.Context;
import android.text.TextUtils;
import java.io.File;
import java.io.IOException;

/* compiled from: OfflineMapRemoveTask.java */
/* loaded from: classes.dex */
public final class as {
    private Context a;

    public as(Context context) {
        this.a = context;
    }

    public final void a(al alVar) {
        b(alVar);
    }

    private boolean b(al alVar) {
        if (alVar != null) {
            String pinyin = alVar.getPinyin();
            boolean zA = a(pinyin, this.a, "vmap/");
            if (pinyin.equals("quanguogaiyaotu")) {
                pinyin = "quanguo";
            }
            boolean z = true;
            boolean z2 = a(pinyin, this.a, "map/") || zA;
            if (!b(bj.b(alVar.getUrl()), this.a, "map/") && !z2) {
                z = false;
            }
            if (z) {
                alVar.i();
                return z;
            }
            alVar.h();
        }
        return false;
    }

    private static boolean a(String str, Context context, String str2) {
        if (TextUtils.isEmpty(str)) {
            return false;
        }
        String strB = dl.b(context);
        try {
            File file = new File(strB + str2 + str + ".dat");
            if (file.exists()) {
                if (!bj.b(file)) {
                    return false;
                }
            }
            try {
                bj.a(strB + str2);
                bj.b(str, context);
                return true;
            } catch (IOException e) {
                e.printStackTrace();
                return false;
            } catch (Exception e2) {
                e2.printStackTrace();
                return false;
            }
        } catch (IOException e3) {
            e3.printStackTrace();
            return false;
        } catch (Exception e4) {
            e4.printStackTrace();
            return false;
        }
    }

    private static boolean b(String str, Context context, String str2) {
        if (TextUtils.isEmpty(str)) {
            return false;
        }
        String strA = dl.a(context);
        try {
            File file = new File(strA + str2 + str);
            if (file.exists()) {
                if (!bj.b(file)) {
                    return false;
                }
            }
            try {
                bj.a(strA + str2);
                bj.b(str, context);
                return true;
            } catch (IOException e) {
                e.printStackTrace();
                return false;
            } catch (Exception e2) {
                e2.printStackTrace();
                return false;
            }
        } catch (IOException e3) {
            e3.printStackTrace();
            return false;
        } catch (Exception e4) {
            e4.printStackTrace();
            return false;
        }
    }
}
