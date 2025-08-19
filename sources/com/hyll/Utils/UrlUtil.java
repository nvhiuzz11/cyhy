package com.hyll.Utils;

import com.alipay.sdk.m.s.a;
import java.util.HashMap;
import java.util.Map;

/* loaded from: classes2.dex */
public class UrlUtil {

    public static class UrlEntity {
        public String baseUrl;
        public Map<String, String> params;
    }

    public static UrlEntity parse(String str) {
        UrlEntity urlEntity = new UrlEntity();
        if (str == null) {
            return urlEntity;
        }
        String strTrim = str.trim();
        if (strTrim.equals("")) {
            return urlEntity;
        }
        String[] strArrSplit = strTrim.split("\\?");
        urlEntity.baseUrl = strArrSplit[0];
        if (strArrSplit.length == 1) {
            return urlEntity;
        }
        String[] strArrSplit2 = strArrSplit[1].split(a.n);
        urlEntity.params = new HashMap();
        for (String str2 : strArrSplit2) {
            String[] strArrSplit3 = str2.split("=");
            if (strArrSplit3.length == 2) {
                urlEntity.params.put(strArrSplit3[0], strArrSplit3[1]);
            }
        }
        return urlEntity;
    }
}
