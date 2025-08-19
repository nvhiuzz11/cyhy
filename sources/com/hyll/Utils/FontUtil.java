package com.hyll.Utils;

import android.content.Context;
import android.graphics.Typeface;
import java.util.Map;
import java.util.TreeMap;

/* loaded from: classes2.dex */
public class FontUtil {
    private static Map<String, Typeface> _fonts = new TreeMap();

    public static Typeface getFont(Context context, String str) {
        Typeface typefaceCreateFromAsset = _fonts.get(str);
        if (typefaceCreateFromAsset != null) {
            return typefaceCreateFromAsset;
        }
        try {
            typefaceCreateFromAsset = Typeface.createFromAsset(context.getAssets(), str);
            _fonts.put(str, typefaceCreateFromAsset);
            return typefaceCreateFromAsset;
        } catch (RuntimeException unused) {
            return typefaceCreateFromAsset;
        }
    }
}
