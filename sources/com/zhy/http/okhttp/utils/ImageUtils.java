package com.zhy.http.okhttp.utils;

import android.graphics.BitmapFactory;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import java.io.InputStream;
import java.lang.reflect.Field;

/* loaded from: classes2.dex */
public class ImageUtils {
    public static ImageSize getImageSize(InputStream inputStream) {
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inJustDecodeBounds = true;
        BitmapFactory.decodeStream(inputStream, null, options);
        return new ImageSize(options.outWidth, options.outHeight);
    }

    public static class ImageSize {
        int height;
        int width;

        public ImageSize() {
        }

        public ImageSize(int i, int i2) {
            this.width = i;
            this.height = i2;
        }

        public String toString() {
            return "ImageSize{width=" + this.width + ", height=" + this.height + '}';
        }
    }

    public static int calculateInSampleSize(ImageSize imageSize, ImageSize imageSize2) {
        int i = imageSize.width;
        int i2 = imageSize.height;
        int i3 = imageSize2.width;
        int i4 = imageSize2.height;
        if (i <= i3 || i2 <= i4) {
            return 1;
        }
        return Math.max(Math.round(i / i3), Math.round(i2 / i4));
    }

    public static ImageSize getImageViewSize(View view) {
        ImageSize imageSize = new ImageSize();
        imageSize.width = getExpectWidth(view);
        imageSize.height = getExpectHeight(view);
        return imageSize;
    }

    private static int getExpectHeight(View view) throws IllegalAccessException, NoSuchFieldException, IllegalArgumentException {
        int imageViewFieldValue = 0;
        if (view == null) {
            return 0;
        }
        ViewGroup.LayoutParams layoutParams = view.getLayoutParams();
        if (layoutParams != null && layoutParams.height != -2) {
            imageViewFieldValue = view.getWidth();
        }
        if (imageViewFieldValue <= 0 && layoutParams != null) {
            imageViewFieldValue = layoutParams.height;
        }
        if (imageViewFieldValue <= 0) {
            imageViewFieldValue = getImageViewFieldValue(view, "mMaxHeight");
        }
        return imageViewFieldValue <= 0 ? view.getContext().getResources().getDisplayMetrics().heightPixels : imageViewFieldValue;
    }

    private static int getExpectWidth(View view) throws IllegalAccessException, NoSuchFieldException, IllegalArgumentException {
        int imageViewFieldValue = 0;
        if (view == null) {
            return 0;
        }
        ViewGroup.LayoutParams layoutParams = view.getLayoutParams();
        if (layoutParams != null && layoutParams.width != -2) {
            imageViewFieldValue = view.getWidth();
        }
        if (imageViewFieldValue <= 0 && layoutParams != null) {
            imageViewFieldValue = layoutParams.width;
        }
        if (imageViewFieldValue <= 0) {
            imageViewFieldValue = getImageViewFieldValue(view, "mMaxWidth");
        }
        return imageViewFieldValue <= 0 ? view.getContext().getResources().getDisplayMetrics().widthPixels : imageViewFieldValue;
    }

    private static int getImageViewFieldValue(Object obj, String str) throws IllegalAccessException, NoSuchFieldException, IllegalArgumentException {
        try {
            Field declaredField = ImageView.class.getDeclaredField(str);
            declaredField.setAccessible(true);
            int i = declaredField.getInt(obj);
            if (i <= 0 || i >= Integer.MAX_VALUE) {
                return 0;
            }
            return i;
        } catch (Exception unused) {
            return 0;
        }
    }
}
