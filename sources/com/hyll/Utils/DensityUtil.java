package com.hyll.Utils;

import android.R;
import android.app.Activity;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.util.DisplayMetrics;
import android.view.Display;
import android.view.WindowManager;
import com.hyll.Activity.MainActivity;
import com.hyll.Controller.ConfigActivity;
import java.lang.reflect.InvocationTargetException;

/* loaded from: classes2.dex */
public class DensityUtil {
    public static int dip2px(Context context, float f) {
        return (int) (f * context.getResources().getDisplayMetrics().density);
    }

    public static int px2dip(Context context, float f) {
        return (int) (f / context.getResources().getDisplayMetrics().density);
    }

    public static int px2sp(Context context, float f) {
        return (int) ((f / context.getResources().getDisplayMetrics().density) + 0.5f);
    }

    public static float density(Context context) {
        return context.getResources().getDisplayMetrics().density;
    }

    public static int getRgb(String str) throws NumberFormatException {
        if (str.equals("clear")) {
            return 0;
        }
        if (str.length() == 8) {
            return getArgb(str);
        }
        if (str.length() != 6) {
            str = ErrorCode.SUCCESS;
        }
        int i = Integer.parseInt(str, 16);
        return Color.rgb((16711680 & i) >> 16, (65280 & i) >> 8, i & 255);
    }

    public static int getArgb(String str) throws NumberFormatException {
        if (str.equals("clear")) {
            return 0;
        }
        if (str.length() == 6) {
            return getRgb(str);
        }
        if (str.length() != 8) {
            str = "0";
        }
        try {
            long j = Long.parseLong(str, 16);
            return Color.argb((int) (((-16777216) & j) >> 24), (int) ((16711680 & j) >> 16), (int) ((65280 & j) >> 8), (int) (j & 255));
        } catch (Exception e) {
            e.printStackTrace();
            return 0;
        }
    }

    public static Bitmap getLayerBitmap(TreeNode treeNode) {
        return drawableToBitamp(getLayer(treeNode));
    }

    public static Bitmap drawableToBitamp(Drawable drawable) {
        int intrinsicWidth = drawable.getIntrinsicWidth();
        int intrinsicHeight = drawable.getIntrinsicHeight();
        Bitmap bitmapCreateBitmap = Bitmap.createBitmap(intrinsicWidth, intrinsicHeight, drawable.getOpacity() != -1 ? Bitmap.Config.ARGB_8888 : Bitmap.Config.RGB_565);
        Canvas canvas = new Canvas(bitmapCreateBitmap);
        drawable.setBounds(0, 0, intrinsicWidth, intrinsicHeight);
        drawable.draw(canvas);
        return bitmapCreateBitmap;
    }

    public static GradientDrawable getLayer(TreeNode treeNode) throws NumberFormatException {
        int i = treeNode.getInt("borderWidth");
        int iDip2px = dip2px(ConfigActivity.topActivity(), treeNode.getInt("radius"));
        int argb = getArgb(treeNode.get("borderColor"));
        int argb2 = getArgb(treeNode.get("backgroundColor"));
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setColor(argb2);
        gradientDrawable.setCornerRadius(iDip2px);
        gradientDrawable.setStroke(i, argb);
        return gradientDrawable;
    }

    public static GradientDrawable getLayerPress(TreeNode treeNode) throws NumberFormatException {
        int i = treeNode.getInt("borderWidth");
        int iDip2px = dip2px(ConfigActivity.topActivity(), treeNode.getInt("radius"));
        int argb = getArgb(treeNode.get("focusBorderColor"));
        int argb2 = getArgb(treeNode.get("focusBackgroundColor"));
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setColor(argb2);
        gradientDrawable.setCornerRadius(iDip2px);
        gradientDrawable.setStroke(i, argb);
        return gradientDrawable;
    }

    public static StateListDrawable getLayerCheck(TreeNode treeNode) {
        StateListDrawable stateListDrawable = new StateListDrawable();
        Drawable drawable = ImageLoader.getDrawable(MainActivity._mainAct, treeNode.get("style.uncheck"));
        Drawable drawable2 = ImageLoader.getDrawable(MainActivity._mainAct, treeNode.get("style.check"));
        stateListDrawable.addState(new int[]{-16842908, -16842913, -16842912, -16842919}, drawable);
        stateListDrawable.addState(new int[]{R.attr.state_checked}, drawable2);
        stateListDrawable.addState(new int[]{R.attr.state_pressed}, drawable2);
        return stateListDrawable;
    }

    public static StateListDrawable getLayerStatus(TreeNode treeNode) throws NumberFormatException {
        StateListDrawable stateListDrawable = new StateListDrawable();
        GradientDrawable layer = getLayer(treeNode);
        GradientDrawable layerPress = getLayerPress(treeNode);
        stateListDrawable.addState(new int[]{-16842908, -16842913, -16842919}, layer);
        stateListDrawable.addState(new int[]{R.attr.state_focused}, layerPress);
        stateListDrawable.addState(new int[]{R.attr.state_pressed}, layerPress);
        return stateListDrawable;
    }

    public static String subZeroAndDot(String str) {
        return str.indexOf(FileUtils.FILE_EXTENSION_SEPARATOR) > 0 ? str.replaceAll("0+?$", "").replaceAll("[.]$", "") : str;
    }

    public static int getDpi(Context context) throws IllegalAccessException, IllegalArgumentException, InvocationTargetException {
        Display defaultDisplay = ((WindowManager) context.getSystemService("window")).getDefaultDisplay();
        DisplayMetrics displayMetrics = new DisplayMetrics();
        try {
            Class.forName("android.view.Display").getMethod("getRealMetrics", DisplayMetrics.class).invoke(defaultDisplay, displayMetrics);
            return displayMetrics.heightPixels;
        } catch (Exception e) {
            e.printStackTrace();
            return 0;
        }
    }

    public static int getBottomStatusHeight(Context context) {
        return getDpi(context) - getScreenHeight(context);
    }

    public static int getTitleHeight(Activity activity) {
        return activity.getWindow().findViewById(R.id.content).getTop();
    }

    public static int getStatusHeight(Context context) throws IllegalAccessException, InstantiationException, ClassNotFoundException, NumberFormatException {
        try {
            Class<?> cls = Class.forName("com.android.internal.R$dimen");
            return context.getResources().getDimensionPixelSize(Integer.parseInt(cls.getField("status_bar_height").get(cls.newInstance()).toString()));
        } catch (Exception e) {
            e.printStackTrace();
            return -1;
        }
    }

    public static int getScreenHeight(Context context) {
        WindowManager windowManager = (WindowManager) context.getSystemService("window");
        DisplayMetrics displayMetrics = new DisplayMetrics();
        windowManager.getDefaultDisplay().getMetrics(displayMetrics);
        return displayMetrics.heightPixels;
    }
}
