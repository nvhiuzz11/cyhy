package com.hyll.Utils;

import android.content.Context;
import android.content.res.AssetManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.util.Base64;
import android.util.Log;
import com.hyll.Activity.MainActivity;
import com.hyll.export.UtilsDialog;
import java.io.ByteArrayOutputStream;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Map;
import java.util.TreeMap;

/* loaded from: classes2.dex */
public class ImageLoader {
    static final int map_sacl = 10;
    static final int width_def = 20;
    public static Map<String, Drawable> _draw = new TreeMap();
    public static Map<String, Bitmap> _bitmap = new TreeMap();
    public static Map<String, Bitmap> _maps = new TreeMap();
    public static String _skinColor = "";
    public static String _skin = "";
    private static ILoader _loader = new AssetsLoader();
    static Handler h1 = new Handler(Looper.getMainLooper()) { // from class: com.hyll.Utils.ImageLoader.1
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

        @Override // com.hyll.Utils.ImageLoader.ILoader
        public Bitmap getBitmap(String str, boolean z) throws IOException {
            Bitmap bitmapDecodeStream;
            if (str.isEmpty()) {
                str = "images/transparent.png";
            }
            if (z) {
                bitmapDecodeStream = ImageLoader._bitmap.get(str);
                if (bitmapDecodeStream != null) {
                    return Bitmap.createBitmap(bitmapDecodeStream);
                }
            } else {
                bitmapDecodeStream = null;
            }
            try {
                FileInputStream fileInputStream = new FileInputStream(ImageLoader.getFilePath(str));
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
                UtilsDialog.showAlert("lang.sys.alert.outofmemory", ImageLoader.h1);
                return bitmapDecodeStream;
            }
        }
    }

    static class AssetsLoader extends ExFileLoader {
        AssetsLoader() {
        }

        @Override // com.hyll.Utils.ImageLoader.ExFileLoader, com.hyll.Utils.ImageLoader.ILoader
        public Bitmap getBitmap(String str, boolean z) throws IOException {
            Bitmap bitmap;
            String strSubstring;
            AssetManager assets = MyApplication.getInstance().getResources().getAssets();
            if (str.isEmpty()) {
                str = "images/transparent.png";
            }
            if (z) {
                bitmap = ImageLoader._bitmap.get(str);
                if (bitmap != null) {
                    return Bitmap.createBitmap(bitmap);
                }
            } else {
                bitmap = null;
            }
            if (str.startsWith("$")) {
                if (ImageLoader._skinColor.isEmpty() || ImageLoader._skinColor.equals("0") || !UtilsApp.gsAppCfg().has("widget.skin.colors." + ImageLoader._skinColor)) {
                    strSubstring = str.replace("/skin/", "/0/").substring(1);
                } else {
                    strSubstring = str.replace("/skin/", "/" + ImageLoader._skinColor + "/").substring(1);
                }
            } else if (!str.startsWith("#")) {
                strSubstring = str;
            } else if (ImageLoader._skinColor.isEmpty() || ImageLoader._skinColor.equals("0") || !UtilsApp.gsAppCfg().has("widget.skin.colors." + ImageLoader._skinColor)) {
                strSubstring = str.replace("/skin/", "/0/").substring(1);
            } else {
                String str2 = "skin/" + str.replace("/skin/", "/" + ImageLoader._skinColor + "/").substring(1);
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
                UtilsDialog.showAlert("lang.sys.alert.outofmemory", ImageLoader.h1);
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

    public static synchronized Bitmap getMapHistory(TreeNode treeNode) {
        int iDip2px;
        int iDip2px2;
        MyApplication myApplication = MyApplication.getInstance();
        String str = UtilsApp.gsAppCfg.get("widget.map.config.trip.image");
        int i = UtilsApp.gsAppCfg.getInt("widget.map.config.size.width");
        int i2 = UtilsApp.gsAppCfg.getInt("widget.map.config.size.height");
        if (str.isEmpty()) {
            str = treeNode.get("widget.map.config.trip.image");
            i = treeNode.getInt("widget.map.config.size.width");
            i2 = treeNode.getInt("widget.map.config.size.height");
        }
        if (_maps.get("history") != null) {
            return _maps.get("history");
        }
        if (i == 0 || i2 == 0) {
            iDip2px = DensityUtil.dip2px(myApplication, 20.0f);
            iDip2px2 = (iDip2px * 128) / 58;
        } else {
            iDip2px = DensityUtil.dip2px(myApplication, i);
            iDip2px2 = DensityUtil.dip2px(myApplication, i2);
        }
        Bitmap bitmap = _loader.getBitmap(str, false);
        if (bitmap != null && (bitmap = scaleBitmap(bitmap, iDip2px, iDip2px2)) != null) {
            _maps.put("history", bitmap);
        }
        return bitmap;
    }

    public static synchronized Bitmap getMapTrack(TreeNode treeNode, TreeNode treeNode2) {
        int i;
        int i2;
        int iDip2px;
        int iDip2px2;
        MyApplication myApplication = MyApplication.getInstance();
        String veclColor = UtilsField.getVeclColor(treeNode2);
        String str = UtilsApp.gsAppCfg.get("widget.map.config.car." + veclColor);
        if (str.isEmpty()) {
            str = treeNode.get("widget.map.config.car." + veclColor);
            i = treeNode.getInt("widget.map.config.size.width");
            i2 = treeNode.getInt("widget.map.config.size.height");
        } else {
            i = UtilsApp.gsAppCfg.getInt("widget.map.config.size.width");
            i2 = UtilsApp.gsAppCfg.getInt("widget.map.config.size.height");
        }
        String str2 = "map_" + veclColor;
        if (_maps.get(str2) != null) {
            return _maps.get(str2);
        }
        if (i == 0 || i2 == 0) {
            iDip2px = DensityUtil.dip2px(myApplication, 20.0f);
            iDip2px2 = (iDip2px * 128) / 58;
        } else {
            iDip2px = DensityUtil.dip2px(myApplication, i);
            iDip2px2 = DensityUtil.dip2px(myApplication, i2);
        }
        Bitmap bitmap = _loader.getBitmap(str, false);
        if (bitmap != null && (bitmap = scaleBitmap(bitmap, iDip2px, iDip2px2)) != null) {
            _maps.put(str2, bitmap);
        }
        return bitmap;
    }

    public static synchronized Bitmap getMapTrip(TreeNode treeNode, String str) {
        int iDip2px;
        MyApplication myApplication = MyApplication.getInstance();
        String str2 = UtilsApp.gsAppCfg.get("widget.map.config.trip." + str);
        int i = UtilsApp.gsAppCfg.getInt("widget.map.config.size.width");
        if (str2.isEmpty()) {
            str2 = treeNode.get("widget.map.config.trip." + str);
            i = treeNode.getInt("widget.map.config.size.width");
        }
        String str3 = "trip_" + str;
        if (_maps.get(str3) != null) {
            return _maps.get(str3);
        }
        if (i == 0) {
            iDip2px = DensityUtil.dip2px(myApplication, 20.0f);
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
        String str = UtilsApp.gsAppCfg.get("widget.root.caricon." + veclColor);
        if (str.isEmpty()) {
            str = treeNode.get("widget.root.caricon." + veclColor);
        }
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

    /* JADX WARN: Removed duplicated region for block: B:13:0x0047 A[Catch: all -> 0x0054, TRY_LEAVE, TryCatch #0 {, blocks: (B:4:0x0003, B:7:0x0032, B:8:0x003b, B:13:0x0047, B:11:0x0040), top: B:22:0x0003 }] */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public static synchronized android.graphics.drawable.Drawable getLocalFile(java.lang.String r6) {
        /*
            java.lang.Class<com.hyll.Utils.ImageLoader> r0 = com.hyll.Utils.ImageLoader.class
            monitor-enter(r0)
            com.hyll.Utils.MyApplication r1 = com.hyll.Utils.MyApplication.getInstance()     // Catch: java.lang.Throwable -> L54
            java.io.File r2 = new java.io.File     // Catch: java.lang.Throwable -> L54
            com.hyll.Activity.MainActivity r3 = com.hyll.Activity.MainActivity._mainAct     // Catch: java.lang.Throwable -> L54
            java.io.File r3 = r3.getFilesDir()     // Catch: java.lang.Throwable -> L54
            java.lang.StringBuilder r4 = new java.lang.StringBuilder     // Catch: java.lang.Throwable -> L54
            r4.<init>()     // Catch: java.lang.Throwable -> L54
            java.lang.String r5 = "/"
            java.lang.StringBuilder r4 = r4.append(r5)     // Catch: java.lang.Throwable -> L54
            java.lang.StringBuilder r4 = r4.append(r6)     // Catch: java.lang.Throwable -> L54
            java.lang.String r5 = ".png"
            java.lang.StringBuilder r4 = r4.append(r5)     // Catch: java.lang.Throwable -> L54
            java.lang.String r4 = r4.toString()     // Catch: java.lang.Throwable -> L54
            r2.<init>(r3, r4)     // Catch: java.lang.Throwable -> L54
            boolean r3 = r2.exists()     // Catch: java.lang.Throwable -> L54
            r4 = 0
            if (r3 == 0) goto L52
            java.io.FileInputStream r3 = new java.io.FileInputStream     // Catch: java.io.IOException -> L3f java.lang.Throwable -> L54
            r3.<init>(r2)     // Catch: java.io.IOException -> L3f java.lang.Throwable -> L54
            android.graphics.Bitmap r2 = android.graphics.BitmapFactory.decodeStream(r3)     // Catch: java.io.IOException -> L3f java.lang.Throwable -> L54
            r3.close()     // Catch: java.io.IOException -> L40 java.lang.Throwable -> L54
            goto L45
        L3f:
            r2 = r4
        L40:
            java.lang.String r3 = "lzhAssetsUtil"
            android.util.Log.e(r3, r6)     // Catch: java.lang.Throwable -> L54
        L45:
            if (r2 == 0) goto L50
            android.graphics.drawable.BitmapDrawable r4 = new android.graphics.drawable.BitmapDrawable     // Catch: java.lang.Throwable -> L54
            android.content.res.Resources r6 = r1.getResources()     // Catch: java.lang.Throwable -> L54
            r4.<init>(r6, r2)     // Catch: java.lang.Throwable -> L54
        L50:
            monitor-exit(r0)
            return r4
        L52:
            monitor-exit(r0)
            return r4
        L54:
            r6 = move-exception
            monitor-exit(r0)
            throw r6
        */
        throw new UnsupportedOperationException("Method not decompiled: com.hyll.Utils.ImageLoader.getLocalFile(java.lang.String):android.graphics.drawable.Drawable");
    }

    public static synchronized Drawable getDrawable(Context context, TreeNode treeNode) {
        MyApplication.getInstance();
        if (!treeNode.get("").isEmpty()) {
            return _loader.getDrawable(treeNode.get(""), true);
        }
        if (treeNode.get("layer.mode").isEmpty()) {
            return null;
        }
        return DensityUtil.getLayer(treeNode.node("layer"));
    }

    public static synchronized Drawable getDrawable(Context context, String str) {
        return _loader.getDrawable(str, true);
    }

    public static synchronized Drawable getDrawable(Context context, String str, boolean z) {
        return _loader.getDrawable(str, z);
    }

    public static synchronized Bitmap getBitmap(Context context, String str) {
        return _loader.getBitmap(str, true);
    }

    public static Bitmap getBitmap(Context context, String str, boolean z) {
        if (str.isEmpty()) {
            return _loader.getBitmap("images/transparent.png", z);
        }
        return _loader.getBitmap(str, z);
    }

    public static synchronized Drawable getBackground(Context context, String str) {
        return _loader.getDrawable(str, true);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static String getFilePath(String str) {
        return UtilsFile.getPath(Distribute.distribute()) + str;
    }

    public static Bitmap rotateBitmap(Bitmap bitmap, int i) {
        if (i == 0 || bitmap == null) {
            return bitmap;
        }
        Matrix matrix = new Matrix();
        matrix.setRotate(i, bitmap.getWidth() / 2, bitmap.getHeight() / 2);
        Bitmap bitmapCreateBitmap = Bitmap.createBitmap(bitmap, 0, 0, bitmap.getWidth(), bitmap.getHeight(), matrix, true);
        if (bitmap != null) {
            bitmap.recycle();
        }
        return bitmapCreateBitmap;
    }

    public static Bitmap scaleBitmap(Bitmap bitmap, int i, int i2) {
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

    /* JADX WARN: Not initialized variable reg: 1, insn: 0x0038: MOVE (r0 I:??[OBJECT, ARRAY]) = (r1 I:??[OBJECT, ARRAY]), block:B:20:0x0038 */
    public static String bitmapToBase64(Bitmap bitmap) throws Throwable {
        ByteArrayOutputStream byteArrayOutputStream;
        ByteArrayOutputStream byteArrayOutputStream2;
        String strEncodeToString;
        ByteArrayOutputStream byteArrayOutputStream3 = null;
        try {
            if (bitmap != null) {
                try {
                    byteArrayOutputStream2 = new ByteArrayOutputStream();
                } catch (IOException e) {
                    e = e;
                    byteArrayOutputStream2 = null;
                } catch (Throwable th) {
                    th = th;
                    if (byteArrayOutputStream3 != null) {
                        try {
                            byteArrayOutputStream3.flush();
                            byteArrayOutputStream3.close();
                        } catch (IOException e2) {
                            e2.printStackTrace();
                        }
                    }
                    throw th;
                }
                try {
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 50, byteArrayOutputStream2);
                    byteArrayOutputStream2.flush();
                    byteArrayOutputStream2.close();
                    strEncodeToString = Base64.encodeToString(byteArrayOutputStream2.toByteArray(), 2);
                    byteArrayOutputStream3 = byteArrayOutputStream2;
                } catch (IOException e3) {
                    e = e3;
                    e.printStackTrace();
                    if (byteArrayOutputStream2 == null) {
                        return null;
                    }
                    try {
                        byteArrayOutputStream2.flush();
                        byteArrayOutputStream2.close();
                        return null;
                    } catch (IOException e4) {
                        e4.printStackTrace();
                        return null;
                    }
                }
            } else {
                strEncodeToString = null;
            }
            if (byteArrayOutputStream3 != null) {
                try {
                    byteArrayOutputStream3.flush();
                    byteArrayOutputStream3.close();
                } catch (IOException e5) {
                    e5.printStackTrace();
                }
            }
            return strEncodeToString;
        } catch (Throwable th2) {
            th = th2;
            byteArrayOutputStream3 = byteArrayOutputStream;
        }
    }
}
