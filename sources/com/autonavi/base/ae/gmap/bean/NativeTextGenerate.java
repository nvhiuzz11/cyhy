package com.autonavi.base.ae.gmap.bean;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.text.Layout;
import android.text.StaticLayout;
import android.text.TextPaint;
import com.amap.api.mapcore.util.dl;
import com.amap.api.mapcore.util.p;
import com.amap.api.maps.model.BitmapDescriptor;
import com.amap.api.maps.model.BitmapDescriptorFactory;
import com.autonavi.amap.mapcore.AMapEngineUtils;
import com.autonavi.base.amap.mapcore.FileUtil;

/* loaded from: classes.dex */
public class NativeTextGenerate {
    private static volatile NativeTextGenerate instance;
    private TextPaint text_paint;
    private float density = 1.0f;
    private final int kTextLayoutLeftToRight = 0;
    private final int kTextLayoutUpToDown = 1;
    private final int kTextAlignmentCenter = 0;
    private final int kTextAlignmentLeft = 1;
    private final int kTextAlignmentRight = 2;

    public static NativeTextGenerate getInstance() {
        if (instance == null) {
            synchronized (NativeTextGenerate.class) {
                if (instance == null) {
                    instance = new NativeTextGenerate();
                }
            }
        }
        return instance;
    }

    private NativeTextGenerate() {
        this.text_paint = null;
        this.text_paint = new TextPaint();
    }

    public void setDensity(float f) {
        this.density = f;
    }

    private StaticLayout setPaintStyle(TextGenerateTextBitmap textGenerateTextBitmap, TextGenerateTextStyle textGenerateTextStyle, TextGeneratePOIStyleDesc textGeneratePOIStyleDesc) {
        if (textGenerateTextBitmap == null || textGenerateTextStyle == null || textGeneratePOIStyleDesc == null) {
            return null;
        }
        float f = textGeneratePOIStyleDesc.fontSize * this.density;
        this.text_paint.setColor(textGeneratePOIStyleDesc.fontColor);
        this.text_paint.setTextSize(f);
        this.text_paint.setStyle(Paint.Style.FILL);
        this.text_paint.setAntiAlias(true);
        this.text_paint.setFilterBitmap(true);
        this.text_paint.setTypeface(textGeneratePOIStyleDesc.boldFont == 1 ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
        int i = textGenerateTextStyle.textAlignment;
        if (i == 0) {
            this.text_paint.setTextAlign(Paint.Align.CENTER);
        } else if (i == 2) {
            this.text_paint.setTextAlign(Paint.Align.RIGHT);
        } else {
            this.text_paint.setTextAlign(Paint.Align.LEFT);
        }
        int length = textGenerateTextBitmap.text.length();
        int i2 = textGenerateTextStyle.singleLineCharaterLimit;
        if (length > textGenerateTextStyle.singleLineCharaterLimit || length % textGenerateTextStyle.singleLineCharaterLimit != 0) {
            int i3 = (length / textGenerateTextStyle.singleLineCharaterLimit) + 1;
            i2 = (length / i3) + (length % i3 <= 0 ? 0 : 1);
        }
        return new StaticLayout(textGenerateTextBitmap.text, this.text_paint, (int) (f * i2), Layout.Alignment.ALIGN_NORMAL, 1.0f, 0.0f, false);
    }

    void calculateTextBoundSize(TextGenerateTextBitmap textGenerateTextBitmap, TextGenerateTextStyle textGenerateTextStyle, TextGeneratePOIStyleDesc textGeneratePOIStyleDesc) {
        if (textGenerateTextBitmap == null || textGenerateTextStyle == null || textGeneratePOIStyleDesc == null) {
            return;
        }
        StaticLayout paintStyle = setPaintStyle(textGenerateTextBitmap, textGenerateTextStyle, textGeneratePOIStyleDesc);
        float fMeasureText = this.text_paint.measureText(textGenerateTextBitmap.text);
        Paint.FontMetrics fontMetrics = this.text_paint.getFontMetrics();
        textGenerateTextBitmap.width = fMeasureText;
        textGenerateTextBitmap.height = fontMetrics.descent - fontMetrics.ascent;
        textGenerateTextBitmap.width = paintStyle.getWidth();
        textGenerateTextBitmap.height = paintStyle.getHeight();
    }

    void generateTextBitmap(TextGenerateTextBitmap textGenerateTextBitmap, TextGenerateTextStyle textGenerateTextStyle, TextGeneratePOIStyleDesc textGeneratePOIStyleDesc) {
        if (textGenerateTextBitmap == null || textGenerateTextStyle == null || textGeneratePOIStyleDesc == null) {
            return;
        }
        setPaintStyle(textGenerateTextBitmap, textGenerateTextStyle, textGeneratePOIStyleDesc);
        StaticLayout paintStyle = setPaintStyle(textGenerateTextBitmap, textGenerateTextStyle, textGeneratePOIStyleDesc);
        Bitmap bitmapCreateBitmap = Bitmap.createBitmap((int) textGenerateTextBitmap.width, (int) textGenerateTextBitmap.height, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmapCreateBitmap);
        if (textGenerateTextStyle.textAlignment == 0) {
            canvas.translate(((float) textGenerateTextBitmap.width) / 2.0f, 0.0f);
        } else if (textGenerateTextStyle.textAlignment == 2) {
            canvas.translate((float) textGenerateTextBitmap.width, 0.0f);
        }
        paintStyle.draw(canvas);
        this.text_paint.setStyle(Paint.Style.STROKE);
        this.text_paint.setStrokeWidth(1.0f);
        this.text_paint.setColor(textGeneratePOIStyleDesc.fontBorderColor);
        paintStyle.draw(canvas);
        textGenerateTextBitmap.imageData = BitmapDescriptorFactory.fromBitmap(bitmapCreateBitmap);
    }

    BitmapDescriptor getIconBitmap(String str) {
        if (str == null) {
            return null;
        }
        try {
            byte[] bArrUncompress = FileUtil.uncompress(FileUtil.readFileContentsFromAssetsByPreName(p.a, AMapEngineUtils.MAP_MAP_ASSETS_NAME, str + "_"));
            if (bArrUncompress != null) {
                return BitmapDescriptorFactory.fromBitmap(BitmapFactory.decodeByteArray(bArrUncompress, 0, bArrUncompress.length));
            }
        } catch (Throwable th) {
            dl.a(th);
        }
        return null;
    }

    byte[] getMapStyleJsonData() {
        try {
            return FileUtil.uncompress(FileUtil.readFileContentsFromAssets(p.a, "map_custom/terrain/terrainStyle.data"));
        } catch (Throwable th) {
            dl.a(th);
            return null;
        }
    }

    class TextGenerateTextBitmap {
        double height;
        BitmapDescriptor imageData;
        String text;
        double width;

        TextGenerateTextBitmap() {
        }
    }

    class TextGenerateTextStyle {
        int singleLineCharaterLimit = 7;
        int textAlignment = 0;
        int layoutDirection = 0;

        TextGenerateTextStyle() {
        }
    }

    class TextGeneratePOIStyleDesc {
        int fontSize = 0;
        int fontColor = 0;
        int fontBorderColor = 0;
        int fontBgColor = 0;
        int boldFont = 0;

        TextGeneratePOIStyleDesc() {
        }
    }
}
