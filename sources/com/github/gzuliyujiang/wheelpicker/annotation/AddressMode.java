package com.github.gzuliyujiang.wheelpicker.annotation;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

@Retention(RetentionPolicy.SOURCE)
/* loaded from: classes.dex */
public @interface AddressMode {
    public static final int CITY_COUNTY = 2;
    public static final int PROVINCE_CITY = 1;
    public static final int PROVINCE_CITY_COUNTY = 0;
}
