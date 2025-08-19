package com.hyll.map;

import android.content.res.AssetManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.util.Log;
import com.hyll.Activity.MainActivity;
import com.hyll.Utils.DensityUtil;
import com.hyll.Utils.Distribute;
import com.hyll.Utils.MyApplication;
import com.hyll.Utils.TreeNode;
import com.hyll.Utils.UtilsApp;
import com.hyll.Utils.UtilsField;
import com.hyll.Utils.UtilsFile;
import com.hyll.export.UtilsDialog;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Map;
import java.util.TreeMap;

/* loaded from: classes2.dex */
public class MapImage {
    static final int map_sacl = 10;
    static final int width_def = 30;
    public static Map<String, Drawable> _draw = new TreeMap();
    public static Map<String, Bitmap> _bitmap = new TreeMap();
    public static Map<String, Bitmap> _maps = new TreeMap();
    public static String _skinColor = "";
    public static String _skin = "";
    private static ILoader _loader = new AssetsLoader();
    static Handler h1 = new Handler(Looper.getMainLooper()) { // from class: com.hyll.map.MapImage.1
        @Override // android.os.Handler
        public void handleMessage(Message message) {
            MainActivity._mainAct.finish();
        }
    };

    static abstract class ILoader {
        abstract Bitmap getBitmap(String str, boolean z);

        ILoader() {
        }

        Drawable getDrawable(String str, boolean z) {
            Bitmap bitmap = getBitmap(str, z);
            if (bitmap != null) {
                return new BitmapDrawable(MyApplication.getInstance().getResources(), bitmap);
            }
            return null;
        }
    }

    static class ExFileLoader extends ILoader {
        ExFileLoader() {
        }

        @Override // com.hyll.map.MapImage.ILoader
        public Bitmap getBitmap(String str, boolean z) throws IOException {
            Bitmap bitmapDecodeStream;
            if (str.isEmpty()) {
                str = "images/transparent.png";
            }
            if (z) {
                bitmapDecodeStream = MapImage._bitmap.get(str);
                if (bitmapDecodeStream != null) {
                    return Bitmap.createBitmap(bitmapDecodeStream);
                }
            } else {
                bitmapDecodeStream = null;
            }
            try {
                FileInputStream fileInputStream = new FileInputStream(MapImage.getFilePath(str));
                bitmapDecodeStream = BitmapFactory.decodeStream(fileInputStream);
                fileInputStream.close();
                return bitmapDecodeStream;
            } catch (IOException e) {
                Log.e("lzhAssetsUtil", str);
                e.printStackTrace();
                return bitmapDecodeStream;
            } catch (OutOfMemoryError e2) {
                Log.e("lzhAssetsUtil", str);
                e2.printStackTrace();
                UtilsDialog.showAlert("lang.sys.alert.outofmemory", MapImage.h1);
                return bitmapDecodeStream;
            }
        }
    }

    static class AssetsLoader extends ExFileLoader {
        AssetsLoader() {
        }

        @Override // com.hyll.map.MapImage.ExFileLoader, com.hyll.map.MapImage.ILoader
        public Bitmap getBitmap(String str, boolean z) throws IOException {
            Bitmap bitmap;
            String strSubstring;
            AssetManager assets = MyApplication.getInstance().getResources().getAssets();
            if (str.isEmpty()) {
                str = "images/transparent.png";
            }
            if (z) {
                bitmap = MapImage._bitmap.get(str);
                if (bitmap != null) {
                    return Bitmap.createBitmap(bitmap);
                }
            } else {
                bitmap = null;
            }
            if (str.startsWith("$")) {
                if (MapImage._skinColor.isEmpty() || MapImage._skinColor.equals("0") || !UtilsApp.gsAppCfg().has("widget.skin.colors." + MapImage._skinColor)) {
                    strSubstring = str.replace("/skin/", "/0/").substring(1);
                } else {
                    strSubstring = str.replace("/skin/", "/" + MapImage._skinColor + "/").substring(1);
                }
            } else if (!str.startsWith("#")) {
                strSubstring = str;
            } else if (MapImage._skinColor.isEmpty() || MapImage._skinColor.equals("0") || !UtilsApp.gsAppCfg().has("widget.skin.colors." + MapImage._skinColor)) {
                strSubstring = str.replace("/skin/", "/0/").substring(1);
            } else {
                String str2 = "skin/" + str.replace("/skin/", "/" + MapImage._skinColor + "/").substring(1);
                bitmap = super.getBitmap(str2, z);
                strSubstring = str2;
            }
            if (bitmap != null) {
                return bitmap;
            }
            try {
                InputStream inputStreamOpen = assets.open(strSubstring);
                bitmap = BitmapFactory.decodeStream(inputStreamOpen);
                inputStreamOpen.close();
                return bitmap;
            } catch (IOException unused) {
                Log.e("lzhAssetsUtil", str);
                return bitmap;
            } catch (OutOfMemoryError e) {
                Log.e("lzhAssetsUtil", e.getStackTrace().toString());
                UtilsDialog.showAlert("lang.sys.alert.outofmemory", MapImage.h1);
                return bitmap;
            }
        }
    }

    public static void setSkinColor(String str) {
        _skinColor = str;
        _bitmap.clear();
        _draw.clear();
    }

    public static void setSkin(String str) {
        _skin = str;
        _bitmap.clear();
        _draw.clear();
    }

    public static void clear() {
        _draw.clear();
        _bitmap.clear();
        _maps.clear();
    }

    public String getImage() throws NumberFormatException {
        String str;
        String str2;
        int i;
        TreeNode treeNodeCurdev = UtilsField.curdev();
        String str3 = "1";
        if (treeNodeCurdev != null) {
            str2 = treeNodeCurdev.get("dicon");
            str = treeNodeCurdev.get("lloc.devst");
        } else {
            str = "0";
            str2 = "1";
        }
        if (!str2.isEmpty() && !str2.equals("0")) {
            str3 = str2;
        }
        try {
            i = Integer.parseInt(str3);
        } catch (Exception unused) {
            i = 1;
        }
        return UtilsApp.gsAppCfg().get("widget.map.config.car.image") + i + "_" + str + ".png";
    }

    public static synchronized Bitmap getMapHistory(TreeNode treeNode, TreeNode treeNode2) {
        int iDip2px;
        MyApplication myApplication = MyApplication.getInstance();
        String str = treeNode.get("widget.map.config.car.image");
        int i = treeNode.getInt("widget.map.config.size.width");
        int i2 = treeNode.getInt("widget.map.config.size.height");
        String str2 = treeNode2.get("dicon");
        if (str2.isEmpty() || str2.equals("0")) {
            str2 = "1";
        }
        String str3 = str2 + "_1";
        String str4 = "map_" + str3;
        String str5 = str + str3 + ".png";
        if (_maps.get(str4) != null) {
            return _maps.get(str4);
        }
        if (i == 0 || i2 == 0) {
            iDip2px = DensityUtil.dip2px(myApplication, 30.0f);
        } else {
            iDip2px = DensityUtil.dip2px(myApplication, i);
        }
        Bitmap bitmap = _loader.getBitmap(str5, false);
        if (bitmap != null && (bitmap = scaleBitmap(bitmap, iDip2px, iDip2px)) != null) {
            _maps.put(str4, bitmap);
        }
        return bitmap;
    }

    public static synchronized Bitmap getMapTrack(TreeNode treeNode, TreeNode treeNode2) {
        String str;
        int iDip2px;
        Bitmap bitmap;
        MyApplication myApplication = MyApplication.getInstance();
        String devImg = UtilsField.getDevImg(treeNode2);
        String str2 = treeNode.get("widget.map.config.car.image");
        int i = treeNode.getInt("widget.map.config.size.width");
        int i2 = treeNode.getInt("widget.map.config.size.height");
        String veclColor = "map_" + devImg;
        if (!str2.isEmpty()) {
            str = str2 + devImg + ".png";
        } else {
            veclColor = UtilsField.getVeclColor(treeNode2);
            str = treeNode.get("widget.map.config.car." + veclColor);
        }
        if (_maps.get(veclColor) != null) {
            return _maps.get(veclColor);
        }
        if (i == 0 || i2 == 0) {
            iDip2px = DensityUtil.dip2px(myApplication, 30.0f);
        } else {
            iDip2px = DensityUtil.dip2px(myApplication, i);
        }
        Bitmap bitmap2 = _loader.getBitmap(str, false);
        if (bitmap2 != null) {
            bitmap = scaleBitmap(bitmap2, iDip2px, iDip2px);
            if (bitmap != null) {
                _maps.put(veclColor, bitmap);
            }
        } else {
            bitmap = _loader.getBitmap("images/transparent.png", false);
        }
        return bitmap;
    }

    public static synchronized Bitmap getMapTrip(TreeNode treeNode, TreeNode treeNode2, String str) {
        int iDip2px;
        MyApplication myApplication = MyApplication.getInstance();
        UtilsField.getDevImg(treeNode2);
        String str2 = treeNode.get("widget.map.config.trip." + str);
        int i = treeNode.getInt("widget.map.config.size.width");
        String str3 = "trip_" + str;
        if (_maps.get(str3) != null) {
            return _maps.get(str3);
        }
        if (i == 0) {
            iDip2px = DensityUtil.dip2px(myApplication, 30.0f);
        } else {
            iDip2px = (int) (DensityUtil.dip2px(myApplication, i) * 1.5f);
        }
        Bitmap bitmap = _loader.getBitmap(str2, false);
        if (bitmap != null && (bitmap = scaleBitmap(bitmap, iDip2px, iDip2px)) != null) {
            _maps.put(str3, bitmap);
        }
        return bitmap;
    }

    public static synchronized Drawable getIconCar(TreeNode treeNode, TreeNode treeNode2) {
        BitmapDrawable bitmapDrawable = null;
        MyApplication myApplication = MyApplication.getInstance();
        String veclColor = UtilsField.getVeclColor(treeNode2);
        String str = treeNode.get("widget.root.caricon." + veclColor);
        String str2 = "car_" + veclColor;
        if (_draw.get(str2) != null) {
            return _draw.get(str2);
        }
        Bitmap bitmap = _loader.getBitmap(str, false);
        if (bitmap != null) {
            bitmapDrawable = new BitmapDrawable(myApplication.getResources(), bitmap);
            _draw.put(str2, bitmapDrawable);
        }
        return bitmapDrawable;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static String getFilePath(String str) {
        return UtilsFile.getPath(Distribute.distribute()) + str;
    }

    private static Bitmap scaleBitmap(Bitmap bitmap, int i, int i2) {
        if (bitmap == null) {
            return null;
        }
        int height = bitmap.getHeight();
        int width = bitmap.getWidth();
        Matrix matrix = new Matrix();
        matrix.postScale(i / width, i2 / height);
        Bitmap bitmapCreateBitmap = Bitmap.createBitmap(bitmap, 0, 0, width, height, matrix, false);
        if (!bitmap.isRecycled()) {
            bitmap.recycle();
        }
        return bitmapCreateBitmap;
    }
}
