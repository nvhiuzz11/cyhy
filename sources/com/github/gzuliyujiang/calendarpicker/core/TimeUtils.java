package com.github.gzuliyujiang.calendarpicker.core;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/* loaded from: classes.dex */
public class TimeUtils {
    private static final Map<String, SimpleDateFormat> dateMap = new HashMap();

    private static void ensureDateFormatMap(String format) {
        Map<String, SimpleDateFormat> map = dateMap;
        if (map.containsKey(format)) {
            return;
        }
        try {
            map.put(format, new SimpleDateFormat(format, Locale.getDefault()));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static Date date(String dateText, String format) throws Exception {
        SimpleDateFormat simpleDateFormat;
        ensureDateFormatMap(format);
        Map<String, SimpleDateFormat> map = dateMap;
        if (!map.containsKey(format) || (simpleDateFormat = map.get(format)) == null) {
            return null;
        }
        return simpleDateFormat.parse(dateText);
    }

    public static String dateText(long date, String format) {
        SimpleDateFormat simpleDateFormat;
        ensureDateFormatMap(format);
        Map<String, SimpleDateFormat> map = dateMap;
        return (!map.containsKey(format) || (simpleDateFormat = map.get(format)) == null) ? "" : simpleDateFormat.format(new Date(date));
    }
}
