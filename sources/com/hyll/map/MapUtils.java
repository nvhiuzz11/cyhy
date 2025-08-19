package com.hyll.map;

import android.content.res.Resources;
import android.os.Parcel;
import android.view.View;
import com.hyll.Cmd.SendAction;
import com.hyll.Data.DataHelper;
import com.hyll.Utils.Distribute;
import com.hyll.Utils.MyApplication;
import com.hyll.Utils.TreeNode;
import com.hyll.Utils.UtilsApp;
import com.hyll.Utils.UtilsField;
import java.util.Iterator;
import java.util.TreeMap;

/* loaded from: classes2.dex */
public class MapUtils {
    private static IMap _map = null;
    private static String _maptype = "undefine";
    public static final double a = 6378245.0d;
    private static MyApplication app = null;
    public static final double ee = 0.006693421622965943d;
    private static MapUtils instance = null;
    public static final double pi = 3.141592653589793d;
    public static final double x_pi = 52.35987755982988d;
    public static TreeMap<String, mapCreator> _creators = new TreeMap<>();
    private static double EARTH_RADIUS = 6378.137d;

    public interface mapCreator {
        IMap newObject();
    }

    private static double getRadian(double d) {
        return (d * 3.141592653589793d) / 180.0d;
    }

    public static boolean outOfChina(double d, double d2) {
        return d2 < 72.004d || d2 > 137.8347d || d < 0.8293d || d > 55.8271d;
    }

    public static void regMap(String str, mapCreator mapcreator) {
        _creators.put(str, mapcreator);
    }

    public static String maptype() throws Resources.NotFoundException {
        String str;
        String language = Distribute.getLanguage();
        String str2 = DataHelper.getcfg("config.setting.maptype", "1");
        String str3 = "google";
        if (str2.equals("2")) {
            str = "apple";
        } else if (str2.equals("3")) {
            str = "google";
        } else {
            str = str2.equals("5") ? "huawei" : "gaode";
        }
        if (language.equals("cn") || !str.equals("gaode")) {
            str3 = str;
        } else if (_creators.get("huawei") != null) {
            str3 = "huawei";
        }
        if (_creators.get(str3) != null) {
            return str3;
        }
        if (_creators.isEmpty()) {
            return "";
        }
        Iterator<String> it = _creators.keySet().iterator();
        return it.hasNext() ? it.next() : str3;
    }

    public static IMap getMapView(TreeNode treeNode, String str, View view) throws Resources.NotFoundException {
        String language = Distribute.getLanguage();
        if (str.isEmpty()) {
            str = maptype();
        }
        _maptype = str;
        if (_creators.get(str) == null && language.equals("cn")) {
            str = "gaode";
        }
        if (_creators.get(str) == null) {
            if (_creators.isEmpty()) {
                return null;
            }
            Iterator<String> it = _creators.keySet().iterator();
            if (!it.hasNext()) {
                return null;
            }
            IMap iMapNewObject = _creators.get(it.next()).newObject();
            iMapNewObject.init(treeNode, view);
            return iMapNewObject;
        }
        IMap iMapNewObject2 = _creators.get(str).newObject();
        iMapNewObject2.init(treeNode, view);
        return iMapNewObject2;
    }

    private static void clean() {
        IMap iMap = _map;
        if (iMap != null) {
            iMap.release();
            _map = null;
        }
    }

    public static void getLocalAddress(String str) {
        TreeNode device = UtilsField.getDevice(str);
        long jCurrentTimeMillis = System.currentTimeMillis() / 1000;
        if (device == null || jCurrentTimeMillis - device.getLong("geotime") <= 3) {
            return;
        }
        TreeNode treeNodeNode = device.node("lloc");
        String str2 = DataHelper.getcfg("config.devcfg.mod_1D", "0");
        long j = treeNodeNode.getLong("sdt");
        long j2 = jCurrentTimeMillis - treeNodeNode.getLong("sdt");
        if (j > 999999999) {
            j2 = jCurrentTimeMillis - (j / 1000);
        }
        if (j2 > 600 && str2.equals("1")) {
            String str3 = treeNodeNode.get("mcc");
            String str4 = treeNodeNode.get("mnc");
            String str5 = treeNodeNode.get("lac");
            String str6 = treeNodeNode.get("cellid");
            if (!str3.isEmpty() && !str4.isEmpty() && !str5.isEmpty() && !str6.isEmpty()) {
                if (str5.equals(device.get("lac")) && str6.equals(device.get("cellid")) && !device.get("lloc.addr").isEmpty()) {
                    return;
                }
                device.set("geotime", jCurrentTimeMillis + "");
                UtilsApp.gsSwap().set("geo.mcc", str3);
                UtilsApp.gsSwap().set("geo.mnc", str4);
                UtilsApp.gsSwap().set("geo.lac", str5);
                UtilsApp.gsSwap().set("geo.cellid", str6);
                UtilsApp.gsSwap().set("geo.csq", treeNodeNode.get("csq"));
                SendAction.queryAddrLbs();
                return;
            }
        }
        String str7 = device.get("alat");
        String str8 = device.get("alng");
        String str9 = device.get("lloc.lat");
        String str10 = device.get("lloc.lng");
        if (str7.equals(str9) && str8.equals(str10) && !device.get("lloc.addr").isEmpty()) {
            return;
        }
        device.set("geotime", jCurrentTimeMillis + "");
        UtilsApp.gsSwap().set("geo.lat", device.get("lloc.lat"));
        UtilsApp.gsSwap().set("geo.lng", device.get("lloc.lng"));
        UtilsApp.gsSwap().set("geo.tid", str);
        SendAction.queryAddr();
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

    public static double[] transform2Mars(double d, double d2) {
        double[] dArr = new double[2];
        if (outOfChina(d, d2)) {
            dArr[0] = d;
            dArr[1] = d2;
            return dArr;
        }
        double d3 = d2 - 105.0d;
        double d4 = d - 35.0d;
        double dTransformLat = transformLat(d3, d4);
        double dTransformLon = transformLon(d3, d4);
        double d5 = (d / 180.0d) * 3.141592653589793d;
        double dSin = Math.sin(d5);
        double d6 = 1.0d - ((0.006693421622965943d * dSin) * dSin);
        double dSqrt = Math.sqrt(d6);
        double dCos = (dTransformLon * 180.0d) / (((6378245.0d / dSqrt) * Math.cos(d5)) * 3.141592653589793d);
        dArr[0] = d + ((dTransformLat * 180.0d) / ((6335552.717000426d / (d6 * dSqrt)) * 3.141592653589793d));
        dArr[1] = d2 + dCos;
        return dArr;
    }

    public static double[] bdMars(double d, double d2) {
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
        return bd_encrypt(d3, dCos);
    }

    static double[] bd_encrypt(double d, double d2) {
        double dSqrt = Math.sqrt((d2 * d2) + (d * d)) + (Math.sin(d * 52.35987755982988d) * 2.0E-5d);
        double dAtan2 = Math.atan2(d, d2) + (Math.cos(d2 * 52.35987755982988d) * 3.0E-6d);
        return new double[]{(dSqrt * Math.sin(dAtan2)) + 0.006d, (Math.cos(dAtan2) * dSqrt) + 0.0065d};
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

    public static double getDistance(double d, double d2, double d3, double d4) {
        double radian = getRadian(d);
        double radian2 = getRadian(d3);
        return Math.asin(Math.sqrt(Math.pow(Math.sin((radian - radian2) / 2.0d), 2.0d) + (Math.cos(radian) * Math.cos(radian2) * Math.pow(Math.sin((getRadian(d2) - getRadian(d4)) / 2.0d), 2.0d)))) * 2.0d * EARTH_RADIUS * 1000.0d;
    }

    public static MapUtils getInstance() {
        if (instance == null) {
            instance = new MapUtils();
        }
        return instance;
    }

    public static final class LatLng {
        public final double latitude;
        public final double longitude;

        public final int describeContents() {
            return 0;
        }

        public LatLng(double d, double d2) {
            this(d, d2, true);
        }

        public LatLng(double d, double d2, boolean z) {
            if (!z) {
                this.latitude = d;
                this.longitude = d2;
                return;
            }
            if (-180.0d <= d2 && d2 < 180.0d) {
                this.longitude = d2;
            } else {
                this.longitude = ((((d2 - 180.0d) % 360.0d) + 360.0d) % 360.0d) - 180.0d;
            }
            this.latitude = Math.max(-90.0d, Math.min(90.0d, d));
        }

        /* renamed from: clone, reason: merged with bridge method [inline-methods] */
        public final LatLng m108clone() {
            return new LatLng(this.latitude, this.longitude);
        }

        public final int hashCode() {
            long jDoubleToLongBits = Double.doubleToLongBits(this.latitude);
            int i = ((int) (jDoubleToLongBits ^ (jDoubleToLongBits >>> 32))) + 31;
            long jDoubleToLongBits2 = Double.doubleToLongBits(this.longitude);
            return (i * 31) + ((int) ((jDoubleToLongBits2 >>> 32) ^ jDoubleToLongBits2));
        }

        public final boolean equals(Object obj) {
            if (this == obj) {
                return true;
            }
            if (!(obj instanceof LatLng)) {
                return false;
            }
            LatLng latLng = (LatLng) obj;
            return Double.doubleToLongBits(this.latitude) == Double.doubleToLongBits(latLng.latitude) && Double.doubleToLongBits(this.longitude) == Double.doubleToLongBits(latLng.longitude);
        }

        public final String toString() {
            return "lat/lng: (" + this.latitude + "," + this.longitude + ")";
        }

        public final void writeToParcel(Parcel parcel, int i) {
            parcel.writeDouble(this.longitude);
            parcel.writeDouble(this.latitude);
        }
    }
}
