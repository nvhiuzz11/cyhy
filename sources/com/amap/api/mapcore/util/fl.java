package com.amap.api.mapcore.util;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.provider.Settings;
import android.text.TextUtils;
import java.lang.ref.WeakReference;
import java.util.List;

/* compiled from: AdiuStorageModel.java */
/* loaded from: classes.dex */
public final class fl {
    public static final String a = fi.c("SU2hhcmVkUHJlZmVyZW5jZUFkaXU");
    private static fl f;
    private List<String> b;
    private String c;
    private final Context d;
    private final Handler e;

    public static fl a(Context context) {
        if (f == null) {
            synchronized (fl.class) {
                if (f == null) {
                    f = new fl(context);
                }
            }
        }
        return f;
    }

    private fl(Context context) {
        this.d = context.getApplicationContext();
        if (Looper.myLooper() == null) {
            this.e = new a(Looper.getMainLooper(), this);
        } else {
            this.e = new a(this);
        }
    }

    public final void a(String str) {
        this.c = str;
    }

    public final void b(String str) {
        List<String> list = this.b;
        if (list != null) {
            list.clear();
            this.b.add(str);
        }
        a(str, 273);
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Type inference failed for: r0v13, types: [com.amap.api.mapcore.util.fl$1] */
    public synchronized void a(final String str, final int i) {
        if (Looper.myLooper() == Looper.getMainLooper()) {
            new Thread() { // from class: com.amap.api.mapcore.util.fl.1
                @Override // java.lang.Thread, java.lang.Runnable
                public final void run() {
                    String strB = fr.b(str);
                    if (TextUtils.isEmpty(strB)) {
                        return;
                    }
                    if ((i & 1) > 0) {
                        try {
                            if (Build.VERSION.SDK_INT >= 23) {
                                Settings.System.putString(fl.this.d.getContentResolver(), fl.this.c, strB);
                            } else {
                                Settings.System.putString(fl.this.d.getContentResolver(), fl.this.c, strB);
                            }
                        } catch (Exception unused) {
                        }
                    }
                    if ((i & 16) > 0) {
                        fn.a(fl.this.d, fl.this.c, strB);
                    }
                    if ((i & 256) > 0) {
                        SharedPreferences.Editor editorEdit = fl.this.d.getSharedPreferences(fl.a, 0).edit();
                        editorEdit.putString(fl.this.c, strB);
                        if (Build.VERSION.SDK_INT >= 9) {
                            editorEdit.apply();
                        } else {
                            editorEdit.commit();
                        }
                    }
                }
            }.start();
            return;
        }
        String strB = fr.b(str);
        if (!TextUtils.isEmpty(strB)) {
            if ((i & 1) > 0) {
                try {
                    if (Build.VERSION.SDK_INT >= 23) {
                        Settings.System.putString(this.d.getContentResolver(), this.c, strB);
                    } else {
                        Settings.System.putString(this.d.getContentResolver(), this.c, strB);
                    }
                } catch (Exception unused) {
                }
            }
            if ((i & 16) > 0) {
                fn.a(this.d, this.c, strB);
            }
            if ((i & 256) > 0) {
                SharedPreferences.Editor editorEdit = this.d.getSharedPreferences(a, 0).edit();
                editorEdit.putString(this.c, strB);
                if (Build.VERSION.SDK_INT >= 9) {
                    editorEdit.apply();
                    return;
                }
                editorEdit.commit();
            }
        }
    }

    /* compiled from: AdiuStorageModel.java */
    private static final class a extends Handler {
        private final WeakReference<fl> a;

        a(fl flVar) {
            this.a = new WeakReference<>(flVar);
        }

        a(Looper looper, fl flVar) {
            super(looper);
            this.a = new WeakReference<>(flVar);
        }

        @Override // android.os.Handler
        public final void handleMessage(Message message) {
            fl flVar = this.a.get();
            if (flVar == null || message == null || message.obj == null) {
                return;
            }
            flVar.a((String) message.obj, message.what);
        }
    }
}
