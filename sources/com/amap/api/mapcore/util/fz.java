package com.amap.api.mapcore.util;

import android.os.Build;
import android.text.TextUtils;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.Arrays;
import java.util.Iterator;
import java.util.Properties;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/* compiled from: RomIdentifier.java */
/* loaded from: classes.dex */
public final class fz {
    private static volatile fy a;
    private static Properties b = b();

    private fz() {
    }

    public static fy a() {
        if (a == null) {
            synchronized (fz.class) {
                if (a == null) {
                    try {
                        fy fyVarA = a(Build.MANUFACTURER);
                        if ("".equals(fyVarA.a())) {
                            Iterator it = Arrays.asList(fy.MIUI.a(), fy.Flyme.a(), fy.EMUI.a(), fy.ColorOS.a(), fy.FuntouchOS.a(), fy.SmartisanOS.a(), fy.AmigoOS.a(), fy.Sense.a(), fy.LG.a(), fy.Google.a(), fy.NubiaUI.a()).iterator();
                            while (true) {
                                if (it.hasNext()) {
                                    fy fyVarA2 = a((String) it.next());
                                    if (!"".equals(fyVarA2.a())) {
                                        fyVarA = fyVarA2;
                                        break;
                                    }
                                } else {
                                    fyVarA = fy.Other;
                                    break;
                                }
                            }
                        }
                        a = fyVarA;
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }
        }
        return a;
    }

    private static fy a(String str) {
        if (str == null || str.length() <= 0) {
            return fy.Other;
        }
        if (str.equals(fy.MIUI.a())) {
            fy fyVar = fy.MIUI;
            if (a(fyVar)) {
                return fyVar;
            }
        } else if (str.equals(fy.Flyme.a())) {
            fy fyVar2 = fy.Flyme;
            if (b(fyVar2)) {
                return fyVar2;
            }
        } else if (str.equals(fy.EMUI.a())) {
            fy fyVar3 = fy.EMUI;
            if (c(fyVar3)) {
                return fyVar3;
            }
        } else if (str.equals(fy.ColorOS.a())) {
            fy fyVar4 = fy.ColorOS;
            if (d(fyVar4)) {
                return fyVar4;
            }
        } else if (str.equals(fy.FuntouchOS.a())) {
            fy fyVar5 = fy.FuntouchOS;
            if (e(fyVar5)) {
                return fyVar5;
            }
        } else if (str.equals(fy.SmartisanOS.a())) {
            fy fyVar6 = fy.SmartisanOS;
            if (f(fyVar6)) {
                return fyVar6;
            }
        } else if (str.equals(fy.AmigoOS.a())) {
            fy fyVar7 = fy.AmigoOS;
            if (g(fyVar7)) {
                return fyVar7;
            }
        } else if (str.equals(fy.EUI.a())) {
            fy fyVar8 = fy.EUI;
            if (h(fyVar8)) {
                return fyVar8;
            }
        } else if (str.equals(fy.Sense.a())) {
            fy fyVar9 = fy.Sense;
            if (i(fyVar9)) {
                return fyVar9;
            }
        } else if (str.equals(fy.LG.a())) {
            fy fyVar10 = fy.LG;
            if (j(fyVar10)) {
                return fyVar10;
            }
        } else if (str.equals(fy.Google.a())) {
            fy fyVar11 = fy.Google;
            if (k(fyVar11)) {
                return fyVar11;
            }
        } else if (str.equals(fy.NubiaUI.a())) {
            fy fyVar12 = fy.NubiaUI;
            if (l(fyVar12)) {
                return fyVar12;
            }
        }
        return fy.Other;
    }

    private static void a(fy fyVar, String str) {
        Matcher matcher = Pattern.compile("([\\d.]+)[^\\d]*").matcher(str);
        if (matcher.find()) {
            try {
                String strGroup = matcher.group(1);
                fyVar.a(strGroup);
                fyVar.a(Integer.parseInt(strGroup.split("\\.")[0]));
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private static String b(String str) {
        String property = b.getProperty("[" + str + "]", null);
        if (TextUtils.isEmpty(property)) {
            return c(str);
        }
        return property.replace("[", "").replace("]", "");
    }

    private static String c(String str) throws Throwable {
        BufferedReader bufferedReader;
        BufferedReader bufferedReader2 = null;
        try {
            bufferedReader = new BufferedReader(new InputStreamReader(Runtime.getRuntime().exec("getprop ".concat(String.valueOf(str))).getInputStream()), 1024);
        } catch (IOException unused) {
            bufferedReader = null;
        } catch (Throwable th) {
            th = th;
        }
        try {
            String line = bufferedReader.readLine();
            bufferedReader.close();
            try {
                bufferedReader.close();
            } catch (IOException unused2) {
            }
            return line;
        } catch (IOException unused3) {
            if (bufferedReader != null) {
                try {
                    bufferedReader.close();
                } catch (IOException unused4) {
                }
            }
            return null;
        } catch (Throwable th2) {
            th = th2;
            bufferedReader2 = bufferedReader;
            if (bufferedReader2 != null) {
                try {
                    bufferedReader2.close();
                } catch (IOException unused5) {
                }
            }
            throw th;
        }
    }

    private static Properties b() throws IOException {
        Properties properties = new Properties();
        try {
            properties.load(Runtime.getRuntime().exec("getprop").getInputStream());
        } catch (Exception e) {
            e.printStackTrace();
        }
        return properties;
    }

    private static boolean a(fy fyVar) {
        if (TextUtils.isEmpty(b("ro.miui.ui.version.name"))) {
            return false;
        }
        String strB = b("ro.build.version.incremental");
        a(fyVar, strB);
        fyVar.b(strB);
        return true;
    }

    private static boolean b(fy fyVar) {
        String strB = b("ro.flyme.published");
        String strB2 = b("ro.meizu.setupwizard.flyme");
        if (TextUtils.isEmpty(strB) && TextUtils.isEmpty(strB2)) {
            return false;
        }
        String strB3 = b("ro.build.display.id");
        a(fyVar, strB3);
        fyVar.b(strB3);
        return true;
    }

    private static boolean c(fy fyVar) {
        String strB = b(com.alipay.sdk.m.c.a.a);
        if (TextUtils.isEmpty(strB)) {
            return false;
        }
        a(fyVar, strB);
        fyVar.b(strB);
        return true;
    }

    private static boolean d(fy fyVar) {
        String strB = b("ro.build.version.opporom");
        if (TextUtils.isEmpty(strB)) {
            return false;
        }
        a(fyVar, strB);
        fyVar.b(strB);
        return true;
    }

    private static boolean e(fy fyVar) {
        String strB = b("ro.vivo.os.build.display.id");
        if (TextUtils.isEmpty(strB)) {
            return false;
        }
        a(fyVar, strB);
        fyVar.b(strB);
        return true;
    }

    private static boolean f(fy fyVar) {
        String strB = b("ro.smartisan.version");
        if (TextUtils.isEmpty(strB)) {
            return false;
        }
        a(fyVar, strB);
        fyVar.b(strB);
        return true;
    }

    private static boolean g(fy fyVar) {
        String strB = b("ro.build.display.id");
        if (TextUtils.isEmpty(strB) || !strB.matches("amigo([\\d.]+)[a-zA-Z]*")) {
            return false;
        }
        a(fyVar, strB);
        fyVar.b(strB);
        return true;
    }

    private static boolean h(fy fyVar) {
        String strB = b("ro.letv.release.version");
        if (TextUtils.isEmpty(strB)) {
            return false;
        }
        a(fyVar, strB);
        fyVar.b(strB);
        return true;
    }

    private static boolean i(fy fyVar) {
        String strB = b("ro.build.sense.version");
        if (TextUtils.isEmpty(strB)) {
            return false;
        }
        a(fyVar, strB);
        fyVar.b(strB);
        return true;
    }

    private static boolean j(fy fyVar) {
        String strB = b("sys.lge.lgmdm_version");
        if (TextUtils.isEmpty(strB)) {
            return false;
        }
        a(fyVar, strB);
        fyVar.b(strB);
        return true;
    }

    private static boolean k(fy fyVar) {
        if (!"android-google".equals(b("ro.com.google.clientidbase"))) {
            return false;
        }
        String strB = b("ro.build.version.release");
        fyVar.a(Build.VERSION.SDK_INT);
        fyVar.b(strB);
        return true;
    }

    private static boolean l(fy fyVar) {
        String strB = b("ro.build.nubia.rom.code");
        if (TextUtils.isEmpty(strB)) {
            return false;
        }
        a(fyVar, strB);
        fyVar.b(strB);
        return true;
    }
}
