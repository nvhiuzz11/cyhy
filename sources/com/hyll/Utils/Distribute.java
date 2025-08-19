package com.hyll.Utils;

import android.content.Context;
import android.content.pm.PackageManager;
import android.content.res.Resources;
import android.os.Build;
import android.os.LocaleList;
import android.util.DisplayMetrics;
import android.view.Display;
import android.view.WindowManager;
import com.amap.api.maps.AMap;
import com.hyll.Data.DataHelper;
import com.hyll.cyhy2.R;
import java.util.Locale;

/* loaded from: classes2.dex */
public class Distribute {
    public static String getUpdateUrl() {
        return "";
    }

    public static String getDistribute() {
        String strDistribute = MyApplication.getInstance().distribute();
        return !strDistribute.isEmpty() ? strDistribute : Utils.getMetaValue(MyApplication.getInstance(), "app_distribute");
    }

    public static String distribute() {
        return MyApplication.getInstance().distribute();
    }

    public static String getImageUrl() {
        return "http://" + Server.getDomain() + "/app";
    }

    public static String getUrl() {
        return "https://" + Server.getDomain();
    }

    public static String getAppName() {
        return getAppName(MyApplication.getInstance());
    }

    public static String getAppName(Context context) {
        try {
            return context.getResources().getString(context.getPackageManager().getPackageInfo(context.getPackageName(), 0).applicationInfo.labelRes);
        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
            return "";
        }
    }

    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Type inference failed for: r4v0, types: [android.content.Context] */
    /* JADX WARN: Type inference failed for: r4v1, types: [android.content.Context] */
    /* JADX WARN: Type inference failed for: r4v15 */
    /* JADX WARN: Type inference failed for: r4v17 */
    /* JADX WARN: Type inference failed for: r4v18 */
    /* JADX WARN: Type inference failed for: r4v4, types: [java.util.Locale] */
    /* JADX WARN: Type inference failed for: r4v8, types: [java.util.Locale] */
    /* JADX WARN: Type inference failed for: r4v9, types: [java.util.Locale] */
    protected static String getLangCode(Context context) throws Resources.NotFoundException {
        String string = context.getResources().getString(R.string.llang);
        try {
            if (Build.VERSION.SDK_INT >= 24) {
                context = LocaleList.getDefault().get(0);
            } else {
                context = Locale.getDefault();
            }
        } catch (Exception unused) {
            if (Build.VERSION.SDK_INT >= 24) {
                context = context.getResources().getConfiguration().getLocales().get(0);
            } else {
                context = context.getResources().getConfiguration().locale;
            }
        }
        if (string.equals(AMap.ENGLISH)) {
            return context.getLanguage();
        }
        return context.getLanguage().length() >= 2 ? string.substring(0, 2) : AMap.ENGLISH;
    }

    public static String getLanguage() throws Resources.NotFoundException {
        String langCode = DataHelper.getcfg("config.setting.lang", "");
        if (langCode.isEmpty() || langCode.equals("00") || langCode.equals("0")) {
            langCode = getLangCode(MyApplication.getInstance());
            if (langCode.equals("cn")) {
                langCode = UtilsApp.gsAppCfg().get("application.sys.language");
                if (langCode.isEmpty()) {
                    return "cn";
                }
            }
        }
        return langCode;
    }

    public static String getAppVersion() {
        try {
            return MyApplication.getInstance().getPackageManager().getPackageInfo(MyApplication.getInstance().getPackageName(), 0).versionName;
        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
            return "";
        }
    }

    public boolean isFoldableDevice(Context context) {
        Display defaultDisplay = ((WindowManager) context.getSystemService("window")).getDefaultDisplay();
        DisplayMetrics displayMetrics = new DisplayMetrics();
        defaultDisplay.getMetrics(displayMetrics);
        return (displayMetrics.widthPixels == 0 || displayMetrics.heightPixels == 0 || (defaultDisplay.getWidth() <= defaultDisplay.getHeight() && defaultDisplay.getHeight() <= displayMetrics.widthPixels)) ? false : true;
    }

    public static boolean isMeiZu() {
        return "meizu".equalsIgnoreCase(Build.MANUFACTURER);
    }

    public static boolean isSamsum() {
        return "samsung".equalsIgnoreCase(Build.MANUFACTURER);
    }

    public static boolean isXiaomi() {
        String str = Build.MANUFACTURER;
        return "xiaomi".equalsIgnoreCase(str) || "redmi".equalsIgnoreCase(str);
    }

    public static boolean isHuawei() {
        String str = Build.MANUFACTURER;
        return "huawei".equalsIgnoreCase(str) || "honor".equalsIgnoreCase(str);
    }

    public static boolean isOPPO() {
        return "oppo".equalsIgnoreCase(Build.MANUFACTURER);
    }

    public static boolean isVivo() {
        return "vivo".equalsIgnoreCase(Build.MANUFACTURER);
    }

    public static boolean isJBS() {
        String strDistribute = distribute();
        return strDistribute.equals("jbs") || strDistribute.equals("ltx") || strDistribute.equals("jihe");
    }
}
