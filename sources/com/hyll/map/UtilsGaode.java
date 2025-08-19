package com.hyll.map;

import com.amap.api.maps.model.LatLng;

/* loaded from: classes2.dex */
public class UtilsGaode {
    private static double EARTH_RADIUS = 6378.137d;
    public static final double a = 6378245.0d;
    public static final double ee = 0.006693421622965943d;
    public static final double pi = 3.141592653589793d;
    public static final double x_pi = 52.35987755982988d;

    private static double getRadian(double d) {
        return (d * 3.141592653589793d) / 180.0d;
    }

    public static boolean outOfChina(double d, double d2) {
        return d2 < 72.004d || d2 > 137.8347d || d < 0.8293d || d > 55.8271d;
    }

    public static double transformLat(double d, double d2) {
        double d3 = d * 2.0d;
        double dSqrt = (-100.0d) + d3 + (d2 * 3.0d) + (d2 * 0.2d * d2) + (0.1d * d * d2) + (Math.sqrt(Math.abs(d)) * 0.2d) + ((((Math.sin((6.0d * d) * 3.141592653589793d) * 20.0d) + (Math.sin(d3 * 3.141592653589793d) * 20.0d)) * 2.0d) / 3.0d);
        double d4 = d2 * 3.141592653589793d;
        return dSqrt + ((((Math.sin(d4) * 20.0d) + (Math.sin((d2 / 3.0d) * 3.141592653589793d) * 40.0d)) * 2.0d) / 3.0d) + ((((Math.sin((d2 / 12.0d) * 3.141592653589793d) * 160.0d) + (Math.sin(d4 / 30.0d) * 320.0d)) * 2.0d) / 3.0d);
    }

    public static double transformLon(double d, double d2) {
        double d3 = d * 0.1d;
        return d + 300.0d + (d2 * 2.0d) + (d3 * d) + (d3 * d2) + (Math.sqrt(Math.abs(d)) * 0.1d) + ((((Math.sin((6.0d * d) * 3.141592653589793d) * 20.0d) + (Math.sin((d * 2.0d) * 3.141592653589793d) * 20.0d)) * 2.0d) / 3.0d) + ((((Math.sin(d * 3.141592653589793d) * 20.0d) + (Math.sin((d / 3.0d) * 3.141592653589793d) * 40.0d)) * 2.0d) / 3.0d) + ((((Math.sin((d / 12.0d) * 3.141592653589793d) * 150.0d) + (Math.sin((d / 30.0d) * 3.141592653589793d) * 300.0d)) * 2.0d) / 3.0d);
    }

    public static void transform2Mars(double d, double d2, double d3, double d4) {
        if (outOfChina(d, d2)) {
            return;
        }
        double d5 = d2 - 105.0d;
        double d6 = d - 35.0d;
        transformLat(d5, d6);
        transformLon(d5, d6);
        double d7 = (d / 180.0d) * 3.141592653589793d;
        double dSin = Math.sin(d7);
        Math.sqrt(1.0d - ((0.006693421622965943d * dSin) * dSin));
        Math.cos(d7);
    }

    public static LatLng gdMars(double d, double d2) {
        double d3;
        double dCos;
        if (outOfChina(d, d2)) {
            d3 = d;
            dCos = d2;
        } else {
            double d4 = d2 - 105.0d;
            double d5 = d - 35.0d;
            double dTransformLat = transformLat(d4, d5);
            double dTransformLon = transformLon(d4, d5);
            double d6 = (d / 180.0d) * 3.141592653589793d;
            double dSin = Math.sin(d6);
            double d7 = 1.0d - ((0.006693421622965943d * dSin) * dSin);
            double dSqrt = Math.sqrt(d7);
            d3 = d + ((dTransformLat * 180.0d) / ((6335552.717000426d / (d7 * dSqrt)) * 3.141592653589793d));
            dCos = d2 + ((dTransformLon * 180.0d) / (((6378245.0d / dSqrt) * Math.cos(d6)) * 3.141592653589793d));
        }
        return new LatLng(d3, dCos);
    }

    public static LatLng gdGPS(double d, double d2) {
        double d3;
        double d4;
        if (outOfChina(d, d2)) {
            d3 = d;
            d4 = d2;
        } else {
            double d5 = d2 - 105.0d;
            double d6 = d - 35.0d;
            double dTransformLat = transformLat(d5, d6);
            double dTransformLon = transformLon(d5, d6);
            double d7 = (d / 180.0d) * 3.141592653589793d;
            double dSin = Math.sin(d7);
            double d8 = 1.0d - ((0.006693421622965943d * dSin) * dSin);
            double dSqrt = Math.sqrt(d8);
            double dCos = (dTransformLon * 180.0d) / (((6378245.0d / dSqrt) * Math.cos(d7)) * 3.141592653589793d);
            d3 = (d * 2.0d) - (d + ((dTransformLat * 180.0d) / ((6335552.717000426d / (d8 * dSqrt)) * 3.141592653589793d)));
            d4 = (2.0d * d2) - (d2 + dCos);
        }
        return new LatLng(d3, d4);
    }

    public static double getDistance(double d, double d2, double d3, double d4) {
        double radian = getRadian(d);
        double radian2 = getRadian(d3);
        return Math.asin(Math.sqrt(Math.pow(Math.sin((radian - radian2) / 2.0d), 2.0d) + (Math.cos(radian) * Math.cos(radian2) * Math.pow(Math.sin((getRadian(d2) - getRadian(d4)) / 2.0d), 2.0d)))) * 2.0d * EARTH_RADIUS * 1000.0d;
    }
}
