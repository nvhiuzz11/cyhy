package com.amap.api.mapcore.util;

import com.amap.api.mapcore.util.gy;
import java.io.File;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import org.json.JSONObject;

/* compiled from: LogEngine.java */
/* loaded from: classes.dex */
public final class hm {
    public static void a(String str, byte[] bArr, hl hlVar) throws Throwable {
        gy gyVarA;
        OutputStream outputStreamA = null;
        try {
            if (a(hlVar.a, str)) {
                return;
            }
            File file = new File(hlVar.a);
            if (!file.exists()) {
                file.mkdirs();
            }
            gyVarA = gy.a(file, hlVar.b);
            try {
                gyVarA.a(hlVar.d);
                byte[] bArrB = hlVar.e.b(bArr);
                gy.a aVarB = gyVarA.b(str);
                outputStreamA = aVarB.a();
                outputStreamA.write(bArrB);
                aVarB.b();
                gyVarA.c();
                if (outputStreamA != null) {
                    try {
                        outputStreamA.close();
                    } catch (Throwable th) {
                        th.printStackTrace();
                    }
                }
                if (gyVarA != null) {
                    try {
                        gyVarA.close();
                    } catch (Throwable th2) {
                        th2.printStackTrace();
                    }
                }
            } catch (Throwable th3) {
                th = th3;
                if (outputStreamA != null) {
                    try {
                        outputStreamA.close();
                    } catch (Throwable th4) {
                        th4.printStackTrace();
                    }
                }
                if (gyVarA != null) {
                    try {
                        gyVarA.close();
                        throw th;
                    } catch (Throwable th5) {
                        th5.printStackTrace();
                        throw th;
                    }
                }
                throw th;
            }
        } catch (Throwable th6) {
            th = th6;
            gyVarA = null;
        }
    }

    public static int a(hl hlVar) {
        gy gyVar = null;
        try {
            try {
                if (hlVar.f.d()) {
                    hlVar.f.a_(true);
                    gy gyVarA = gy.a(new File(hlVar.a), hlVar.b);
                    try {
                        ArrayList arrayList = new ArrayList();
                        byte[] bArrA = a(gyVarA, hlVar, arrayList);
                        if (bArrA != null && bArrA.length != 0) {
                            gc gcVar = new gc(bArrA, hlVar.c);
                            hb.a();
                            JSONObject jSONObject = new JSONObject(new String(hb.b(gcVar).a));
                            if (jSONObject.has("code") && jSONObject.getInt("code") == 1) {
                                if (hlVar.f != null && bArrA != null) {
                                    hlVar.f.a_(bArrA.length);
                                }
                                if (hlVar.f.a() < Integer.MAX_VALUE) {
                                    a(gyVarA, arrayList);
                                } else {
                                    try {
                                        gyVarA.d();
                                    } catch (Throwable th) {
                                        gd.c(th, "ofm", "dlo");
                                    }
                                }
                                return bArrA.length;
                            }
                            gyVar = gyVarA;
                        }
                        if (gyVarA != null) {
                            try {
                                gyVarA.close();
                            } catch (Throwable th2) {
                                th2.printStackTrace();
                            }
                        }
                        return -1;
                    } catch (Throwable th3) {
                        th = th3;
                        gyVar = gyVarA;
                        try {
                            gd.c(th, "leg", "uts");
                            if (gyVar != null) {
                                gyVar.close();
                            }
                            return -1;
                        } catch (Throwable th4) {
                            if (gyVar != null) {
                                try {
                                    gyVar.close();
                                } catch (Throwable th5) {
                                    th5.printStackTrace();
                                }
                            }
                            throw th4;
                        }
                    }
                }
            } catch (Throwable th6) {
                th = th6;
            }
            if (gyVar != null) {
                gyVar.close();
            }
        } catch (Throwable th7) {
            th7.printStackTrace();
        }
        return -1;
    }

    private static byte[] a(gy gyVar, hl hlVar, List<String> list) {
        try {
            File fileB = gyVar.b();
            if (fileB != null && fileB.exists()) {
                int length = 0;
                for (String str : fileB.list()) {
                    if (str.contains(".0")) {
                        String str2 = str.split("\\.")[0];
                        byte[] bArrA = hs.a(gyVar, str2);
                        length += bArrA.length;
                        list.add(str2);
                        if (length > hlVar.f.a()) {
                            break;
                        }
                        hlVar.g.b(bArrA);
                    }
                }
                if (length <= 0) {
                    return null;
                }
                return hlVar.g.a();
            }
        } catch (Throwable th) {
            gd.c(th, "leg", "gCo");
        }
        return new byte[0];
    }

    private static void a(gy gyVar, List<String> list) {
        if (gyVar != null) {
            try {
                Iterator<String> it = list.iterator();
                while (it.hasNext()) {
                    gyVar.c(it.next());
                }
                gyVar.close();
            } catch (Throwable th) {
                gd.c(th, "ofm", "dlo");
            }
        }
    }

    private static boolean a(String str, String str2) {
        try {
            return new File(str, str2 + ".0").exists();
        } catch (Throwable th) {
            gd.c(th, "leg", "fet");
            return false;
        }
    }
}
