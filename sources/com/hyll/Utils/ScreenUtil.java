package com.hyll.Utils;

import android.app.Activity;
import android.content.Context;
import android.content.res.Resources;
import android.graphics.Point;
import android.graphics.Rect;
import android.os.Build;
import android.provider.Settings;
import android.text.TextUtils;
import android.util.DisplayMetrics;
import android.util.Log;
import android.util.TypedValue;
import android.view.Display;
import android.view.DisplayCutout;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.WindowInsets;
import android.view.WindowManager;
import com.hyll.Activity.MainActivity;
import com.hyll.Controller.ConfigActivity;
import java.lang.reflect.Method;
import java.util.List;

/* loaded from: classes2.dex */
public class ScreenUtil {
    private static final int LANDSCAPE = 1;
    private static final int PORTRAIT = 0;
    public static final int VIVO_FILLET = 8;
    public static final int VIVO_NOTCH = 32;
    private static boolean hasExecuteNotch = false;
    private static boolean isNotch = false;
    private static volatile Point[] mRealSizes = new Point[2];
    private static int notchHeight;
    public static int screnHeight;
    public static int screnWidth;
    private static int statusBarHeight;

    public static boolean showFullScreen() {
        return true;
    }

    public static boolean hasNotchAtXiaoMi() {
        return getInt("ro.miui.notch") == 1;
    }

    public static int getInt(String str) throws ClassNotFoundException {
        if (!Build.MANUFACTURER.equalsIgnoreCase("Xiaomi")) {
            return 0;
        }
        try {
            Class<?> clsLoadClass = MyApplication.getInstance().getClassLoader().loadClass("android.os.SystemProperties");
            return ((Integer) clsLoadClass.getMethod("getInt", String.class, Integer.TYPE).invoke(clsLoadClass, new String(str), new Integer(0))).intValue();
        } catch (Exception e) {
            e.printStackTrace();
            return 0;
        }
    }

    public static boolean hasNotchAtHuawei() throws ClassNotFoundException {
        if (!Utils.isHuaweiDevice()) {
            return false;
        }
        try {
            Class<?> clsLoadClass = MyApplication.getInstance().getClassLoader().loadClass("com.huawei.android.util.HwNotchSizeUtil");
            return ((Boolean) clsLoadClass.getMethod("hasNotchInScreen", new Class[0]).invoke(clsLoadClass, new Object[0])).booleanValue();
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public static boolean hasNotchAtOPPO() {
        return MyApplication.getInstance().getPackageManager().hasSystemFeature("com.oppo.feature.screen.heteromorphism");
    }

    public static boolean hasNotchAtVivo() throws ClassNotFoundException {
        if (!Build.MANUFACTURER.contains("vivo")) {
            return false;
        }
        try {
            Class<?> clsLoadClass = MyApplication.getInstance().getClassLoader().loadClass("android.util.FtFeature");
            return ((Boolean) clsLoadClass.getMethod("isFeatureSupport", Integer.TYPE).invoke(clsLoadClass, 32)).booleanValue();
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    private static boolean hasNotchSamsung() {
        if (Build.MANUFACTURER.equalsIgnoreCase("samsung")) {
            try {
                Resources resources = MyApplication.getInstance().getResources();
                int identifier = resources.getIdentifier("config_mainBuiltInDisplayCutout", "string", "android");
                String string = identifier > 0 ? resources.getString(identifier) : null;
                if (string != null) {
                    return !TextUtils.isEmpty(string);
                }
                return false;
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return false;
    }

    private static boolean isOtherBrandHasNotch(Activity activity) {
        WindowInsets rootWindowInsets;
        DisplayCutout displayCutout;
        List<Rect> boundingRects;
        if (activity == null || activity.getWindow() == null) {
            return false;
        }
        return Build.VERSION.SDK_INT >= 23 && (rootWindowInsets = activity.getWindow().getDecorView().getRootWindowInsets()) != null && Build.VERSION.SDK_INT >= 28 && (displayCutout = rootWindowInsets.getDisplayCutout()) != null && (boundingRects = displayCutout.getBoundingRects()) != null && boundingRects.size() > 0;
    }

    public static boolean hasNotch(Activity activity) {
        if (!hasExecuteNotch) {
            if (hasNotchAtXiaoMi() || hasNotchAtHuawei() || hasNotchAtOPPO() || hasNotchAtVivo() || hasNotchSamsung() || isOtherBrandHasNotch(activity)) {
                isNotch = true;
            } else {
                isNotch = false;
            }
            hasExecuteNotch = true;
        }
        return isNotch;
    }

    public static int getNotchHeight(Activity activity) {
        WindowInsets rootWindowInsets;
        DisplayCutout displayCutout;
        List<Rect> boundingRects;
        String lowerCase = Build.MANUFACTURER.toLowerCase();
        if (!hasNotch(activity)) {
            return 0;
        }
        if (lowerCase.equalsIgnoreCase("xiaomi")) {
            notchHeight = getSysStatusBarHeight();
        } else if (lowerCase.equalsIgnoreCase("huawei") || lowerCase.equalsIgnoreCase("honour")) {
            notchHeight = getNotchSizeAtHuaWei();
        } else if (lowerCase.equalsIgnoreCase("vivo")) {
            notchHeight = (int) TypedValue.applyDimension(1, 32.0f, MyApplication.getInstance().getResources().getDisplayMetrics());
        } else if (lowerCase.equalsIgnoreCase("oppo")) {
            notchHeight = 80;
        } else if (Build.MANUFACTURER.equalsIgnoreCase("smartisan")) {
            notchHeight = 82;
        } else if (activity != null && activity.getWindow() != null) {
            View decorView = activity.getWindow().getDecorView();
            if (Build.VERSION.SDK_INT >= 23 && (rootWindowInsets = decorView.getRootWindowInsets()) != null && Build.VERSION.SDK_INT >= 28 && (displayCutout = rootWindowInsets.getDisplayCutout()) != null && (boundingRects = displayCutout.getBoundingRects()) != null && boundingRects.size() > 1 && boundingRects.get(0) != null) {
                int i = boundingRects.get(0).bottom;
                notchHeight = i;
                return i;
            }
        }
        return notchHeight;
    }

    public static int getStatusBarHeight(Activity activity) {
        if (statusBarHeight == 0) {
            statusBarHeight = Math.max(getSysStatusBarHeight(), getNotchHeight(activity));
        }
        return statusBarHeight;
    }

    public static int getSysStatusBarHeight() {
        Resources resources = MyApplication.getInstance().getResources();
        int identifier = resources.getIdentifier("status_bar_height", "dimen", "android");
        int dimensionPixelSize = identifier > 0 ? resources.getDimensionPixelSize(identifier) : 0;
        if (dimensionPixelSize == 0) {
            return 48;
        }
        return dimensionPixelSize;
    }

    public static int getNotchSizeAtHuaWei() throws ClassNotFoundException {
        try {
            Class<?> clsLoadClass = MyApplication.getInstance().getClassLoader().loadClass("com.huawei.android.util.HwNotchSizeUtil");
            return ((int[]) clsLoadClass.getMethod("getNotchSize", new Class[0]).invoke(clsLoadClass, new Object[0]))[1];
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
            return 0;
        } catch (NoSuchMethodException e2) {
            e2.printStackTrace();
            return 0;
        } catch (Exception e3) {
            e3.printStackTrace();
            return 0;
        }
    }

    public static int getScreenRealHeight(Context context) {
        WindowManager windowManager;
        getPingMu1(context);
        getPingMu2();
        getPingMu3();
        getPingMu4();
        if (Build.VERSION.SDK_INT < 17) {
            return getScreenHeight(context);
        }
        if (mRealSizes[0] == null) {
            if (context != null) {
                windowManager = (WindowManager) context.getSystemService("window");
            } else {
                windowManager = (WindowManager) ConfigActivity._mainAct.getSystemService("window");
            }
            if (windowManager == null) {
                return getScreenHeight(context);
            }
            Display defaultDisplay = windowManager.getDefaultDisplay();
            Point point = new Point();
            defaultDisplay.getRealSize(point);
            mRealSizes[0] = point;
        }
        return Math.max(mRealSizes[0].y, screnHeight);
    }

    public static int getScreenHeight(Context context) {
        if (context != null) {
            return Math.max(context.getResources().getDisplayMetrics().heightPixels, screnHeight);
        }
        return 0;
    }

    public static String getPingMu4() {
        Point point = new Point();
        MainActivity._mainAct.getWindowManager().getDefaultDisplay().getRealSize(point);
        int i = point.x;
        int i2 = point.y;
        if (i > screnWidth) {
            screnWidth = i;
        }
        if (i2 > screnHeight) {
            screnHeight = i2;
        }
        Log.e("screen_height mu4", i + " - " + i2);
        return "x = " + i + ",y = " + i2;
    }

    public static String getPingMu3() {
        Rect rect = new Rect();
        MainActivity._mainAct.getWindowManager().getDefaultDisplay().getRectSize(rect);
        int i = rect.left;
        int i2 = rect.top;
        int i3 = rect.right;
        int i4 = rect.bottom;
        if (i3 > screnWidth) {
            screnWidth = i3;
        }
        if (i4 > screnHeight) {
            screnHeight = i4;
        }
        Log.e("screen_height mu3", i3 + " - " + i4);
        return "left = " + i + ",top = " + i2 + ",right = " + i3 + ",bottom = " + i4;
    }

    public static String getPingMu2() {
        Display defaultDisplay = MainActivity._mainAct.getWindowManager().getDefaultDisplay();
        Point point = new Point();
        defaultDisplay.getSize(point);
        int i = point.x;
        int i2 = point.y;
        Log.e("screen_height mu2", i + " - " + i2);
        if (i > screnWidth) {
            screnWidth = i;
        }
        if (i2 > screnHeight) {
            screnHeight = i2;
        }
        return i + " * " + i2;
    }

    public static float getPingMu1(Context context) {
        int i = context.getResources().getDisplayMetrics().densityDpi;
        float f = context.getResources().getDisplayMetrics().scaledDensity;
        float f2 = context.getResources().getDisplayMetrics().density;
        float f3 = context.getResources().getDisplayMetrics().xdpi;
        float f4 = context.getResources().getDisplayMetrics().ydpi;
        int i2 = context.getResources().getDisplayMetrics().widthPixels;
        int i3 = context.getResources().getDisplayMetrics().heightPixels;
        if (i2 > screnWidth) {
            screnWidth = i2;
        }
        if (i3 > screnHeight) {
            screnHeight = i3;
        }
        Log.e("screen_height mu1", i2 + " - " + i3);
        return 0.0f;
    }

    private static boolean checkDeviceHasNavigationBar(Context context) throws ClassNotFoundException {
        Resources resources = context.getResources();
        int identifier = resources.getIdentifier("config_showNavigationBar", "bool", "android");
        boolean z = false;
        boolean z2 = identifier > 0 ? resources.getBoolean(identifier) : false;
        try {
            Class<?> cls = Class.forName("android.os.SystemProperties");
            String str = (String) cls.getMethod("get", String.class).invoke(cls, "qemu.hw.mainkeys");
            if (!"1".equals(str)) {
                z = "0".equals(str) ? true : z2;
            }
            return z;
        } catch (Exception unused) {
            return z2;
        }
    }

    public static boolean isNavigationBarShowing(Context context) throws Resources.NotFoundException, NoSuchMethodException, SecurityException {
        if (checkDeviceHasNavigationBar(context)) {
            if (Distribute.isHuawei()) {
                if (Settings.Global.getInt(context.getContentResolver(), getDeviceInfo(), 0) == 0) {
                    return true;
                }
            } else if (!Distribute.isSamsum()) {
                Display defaultDisplay = ((WindowManager) context.getSystemService("window")).getDefaultDisplay();
                Point point = new Point();
                defaultDisplay.getRealSize(point);
                DisplayMetrics displayMetrics = new DisplayMetrics();
                defaultDisplay.getMetrics(displayMetrics);
                if (displayMetrics.heightPixels + getNavigationBarHeight(context) <= point.y) {
                    return true;
                }
            } else {
                Resources resources = context.getResources();
                int identifier = resources.getIdentifier("config_showNavigationBar", "bool", "android");
                if (identifier != 0) {
                    boolean z = resources.getBoolean(identifier);
                    String navBarOverride = getNavBarOverride();
                    if ("1".equals(navBarOverride)) {
                        return false;
                    }
                    if ("0".equals(navBarOverride)) {
                        return true;
                    }
                    return z;
                }
                return !ViewConfiguration.get(context).hasPermanentMenuKey();
            }
        }
        return false;
    }

    private static String getNavBarOverride() throws NoSuchMethodException, SecurityException {
        if (Build.VERSION.SDK_INT < 19) {
            return null;
        }
        try {
            Method declaredMethod = Class.forName("android.os.SystemProperties").getDeclaredMethod("get", String.class);
            declaredMethod.setAccessible(true);
            return (String) declaredMethod.invoke(null, "qemu.hw.mainkeys");
        } catch (Exception unused) {
            return null;
        }
    }

    public static String getDeviceInfo() {
        String str = Build.BRAND;
        return (TextUtils.isEmpty(str) || str.equalsIgnoreCase("HUAWEI")) ? "navigationbar_is_min" : str.equalsIgnoreCase("XIAOMI") ? "force_fsg_nav_bar" : (str.equalsIgnoreCase("VIVO") || str.equalsIgnoreCase("OPPO")) ? "navigation_gesture_on" : "navigationbar_is_min";
    }

    public static int getNavHeight(Context context) {
        Resources resources = context.getResources();
        int identifier = resources.getIdentifier("navigation_bar_height", "dimen", "android");
        if (identifier <= 0 || !isNavigationBarShowing(context)) {
            return 0;
        }
        return resources.getDimensionPixelSize(identifier);
    }

    public static int getNavigationBarHeight(Context context) {
        int identifier = context.getResources().getIdentifier("navigation_bar_height", "dimen", "android");
        if (identifier > 0) {
            return context.getResources().getDimensionPixelSize(identifier);
        }
        return 0;
    }

    public static int getStatusBarHeight(Context context) {
        int identifier = context.getApplicationContext().getResources().getIdentifier("status_bar_height", "dimen", "android");
        if (identifier > 0) {
            return context.getApplicationContext().getResources().getDimensionPixelSize(identifier);
        }
        return 0;
    }
}
