package com.hyll.Utils;

import com.amap.api.mapcore.util.gb;
import com.hyll.map.MapUtils;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

/* loaded from: classes2.dex */
public class UtilsMapPath {
    static final int PLAY_DIV_NUM = 10;
    public static TreeNode _path = new TreeNode();
    private static int _lstPos = 0;
    public static int _divPos = 0;
    public static int _div = 10;
    public static int _speed = 0;
    public static int _tdt = 0;
    public static double _mileage = 0.0d;
    public static double _lat = 0.0d;
    public static double _lng = 0.0d;
    public static double _mlat = 0.0d;
    public static double _mlng = 0.0d;
    public static double _cmlat = 0.0d;
    public static double _cmlng = 0.0d;
    public static double _rotate = 0.0d;
    public static double _rotate2 = 0.0d;
    public static int _setCenter = 0;
    public static int _running = 0;
    public static List<String> _lst = new ArrayList();

    public static TreeNode path() {
        return _path;
    }

    public static void setPath(TreeNode treeNode) {
        TreeNode treeNode2 = treeNode;
        _div = 10;
        Set<String> setEnumerator = treeNode2.enumerator(-14);
        _path.clear();
        _lst.clear();
        _div = 5;
        _rotate = 0.0d;
        int i = 0;
        _divPos = 0;
        _lstPos = 0;
        _path.setType(18);
        double d = 0.0d;
        double d2 = 0.0d;
        double distance = 0.0d;
        boolean z = true;
        for (String str : setEnumerator) {
            TreeNode treeNodeNode = treeNode2.node(str);
            if (z) {
                d = treeNodeNode.getDouble("t");
                d2 = treeNodeNode.getDouble(gb.f);
                if (Math.abs(d) >= 1.0E-6d || Math.abs(d2) >= 1.0E-6d) {
                    TreeNode treeNodeNode2 = _path.node(str);
                    treeNodeNode2.copy(treeNodeNode);
                    _lst.add(str);
                    toMars(d, d2);
                    treeNodeNode2.set("mt", _cmlat + "");
                    treeNodeNode2.set("mg", _cmlng + "");
                    treeNodeNode2.set("mi", "0");
                    i = 0;
                    z = false;
                    distance = 0.0d;
                } else {
                    i = 0;
                }
            } else {
                boolean z2 = z;
                double d3 = treeNodeNode.getDouble("t");
                double d4 = treeNodeNode.getDouble(gb.f);
                if ((Math.abs(d3) >= 1.0E-5d || Math.abs(d4) >= 1.0E-5d) && (Math.abs(d - d3) >= 1.0E-6d || Math.abs(d4 - d2) >= 1.0E-5d)) {
                    TreeNode treeNodeNode3 = _path.node(str);
                    treeNodeNode3.copy(treeNodeNode);
                    _lst.add(str);
                    distance += MapUtils.getDistance(d, d2, d3, d4);
                    toMars(d3, d4);
                    treeNodeNode3.set("mt", _cmlat + "");
                    treeNodeNode3.set("mg", _cmlng + "");
                    treeNodeNode3.set("mi", String.format("%.2f", Double.valueOf(distance)));
                    treeNode2 = treeNode;
                    i = 0;
                    d2 = d4;
                    d = d3;
                    z = z2;
                } else {
                    z = z2;
                    i = 0;
                }
            }
        }
        int i2 = i;
        Iterator<String> it = _path.enumerator(-14).iterator();
        _lstPos = i2;
        _divPos = i2;
        if (it.hasNext()) {
            TreeNode treeNodeNode4 = _path.node(it.next());
            _lat = treeNodeNode4.getDouble("t");
            _lng = treeNodeNode4.getDouble(gb.f);
            _rotate = treeNodeNode4.getFloat("d");
            toMars(_lat, _lng);
            _mlat = _cmlat;
            _mlng = _cmlng;
            return;
        }
        _lat = 0.0d;
        _lng = 0.0d;
        _rotate = 0.0d;
        _mlat = 0.0d;
        _mlng = 0.0d;
    }

    public static void setPos(int i) {
        if (i < _path.size()) {
            _lstPos = i;
            _divPos = 0;
        } else {
            _lstPos = _path.size() - 1;
            _divPos = 0;
        }
    }

    public static int pos() {
        return _lstPos;
    }

    public static void setRunning(int i) {
        _running = i;
    }

    public static int running() {
        return _running;
    }

    public static int maxPos() {
        return _lst.size();
    }

    public static void setSpeed(int i) {
        int i2 = _div + i;
        _div = i2;
        if (i2 < 2) {
            _div = 2;
        }
        if (_div > 18) {
            _div = 18;
        }
    }

    public static double pathLat(int i) {
        if (i < _lst.size()) {
            return _path.node(_lst.get(i)).getDouble("t");
        }
        return 0.0d;
    }

    public static double pathLng(int i) {
        if (i < _lst.size()) {
            return _path.node(_lst.get(i)).getDouble(gb.f);
        }
        return 0.0d;
    }

    public static double pathMLat(int i) {
        if (i < _lst.size()) {
            return _path.node(_lst.get(i)).getDouble("mt");
        }
        return 0.0d;
    }

    public static double pathMLng(int i) {
        if (i < _lst.size()) {
            return _path.node(_lst.get(i)).getDouble("mg");
        }
        return 0.0d;
    }

    public static double pathRotate(int i) {
        if (i < _lst.size()) {
            return _path.node(_lst.get(i)).getDouble("d");
        }
        return 0.0d;
    }

    public static double getAngle(double d, double d2, double d3, double d4) {
        return (Math.atan2(d4 - d2, d3 - d) * 180.0d) / 3.141592653589793d;
    }

    public static void up() {
        int i = _div - 1;
        _div = i;
        if (i < 1) {
            _div = 1;
        }
    }

    public static void down() {
        int i = _div + 1;
        _div = i;
        if (i > 10) {
            _div = 10;
        }
    }

    public static int next() {
        if (_lst.isEmpty()) {
            _lat = 0.0d;
            _lng = 0.0d;
            _rotate = 0.0d;
            return 0;
        }
        int i = _divPos + 1;
        _divPos = i;
        if (i >= _div) {
            _lstPos++;
            _divPos = 0;
            _setCenter++;
        }
        while (_lstPos + 1 < _lst.size()) {
            TreeNode treeNodeNode = _path.node(_lst.get(_lstPos));
            TreeNode treeNodeNode2 = _path.node(_lst.get(_lstPos + 1));
            double d = treeNodeNode.getDouble("t");
            double d2 = treeNodeNode.getDouble(gb.f);
            double d3 = treeNodeNode2.getDouble("t");
            double d4 = treeNodeNode2.getDouble(gb.f);
            _rotate = getAngle(d, d2, d3, d4);
            if (Math.abs(d - d3) < 1.0E-6d && Math.abs(d4 - d2) < 1.0E-6d) {
                _lstPos++;
            } else {
                int i2 = _divPos;
                int i3 = _div;
                _lat = d + (((d3 - d) * i2) / i3);
                _lng = d2 + (((d4 - d2) * i2) / i3);
                _speed = treeNodeNode.getInt("s");
                _tdt = treeNodeNode.getInt("u");
                try {
                    _mileage = treeNodeNode.getDouble("mi");
                } catch (NumberFormatException unused) {
                    _mileage = 0.0d;
                }
                toMars(_lat, _lng);
                _mlat = _cmlat;
                _mlng = _cmlng;
                break;
            }
        }
        if (_lstPos + 1 >= _lst.size()) {
            return -1;
        }
        if (_setCenter > 3) {
            _setCenter = 0;
        }
        return _setCenter == 0 ? 1 : 0;
    }

    public static int setCenter() {
        return _setCenter;
    }

    public static double lat() {
        return _lat;
    }

    public static double lng() {
        return _lng;
    }

    public static double mlat() {
        return _mlat;
    }

    public static int speed() {
        return _speed;
    }

    public static double mileage() {
        return _mileage;
    }

    public static int tdt() {
        return _tdt;
    }

    public static double mlng() {
        return _mlng;
    }

    public static double rotate() {
        return _rotate - 90.0d;
    }

    static void toMars(double d, double d2) {
        if (MapUtils.outOfChina(d, d2)) {
            _cmlat = d;
            _cmlng = d2;
            return;
        }
        double d3 = d2 - 105.0d;
        double d4 = d - 35.0d;
        double dTransformLat = MapUtils.transformLat(d3, d4);
        double dTransformLon = MapUtils.transformLon(d3, d4);
        double d5 = (d / 180.0d) * 3.141592653589793d;
        double dSin = Math.sin(d5);
        double d6 = 1.0d - ((0.006693421622965943d * dSin) * dSin);
        double dSqrt = Math.sqrt(d6);
        double dCos = (dTransformLon * 180.0d) / (((6378245.0d / dSqrt) * Math.cos(d5)) * 3.141592653589793d);
        _cmlat = d + ((dTransformLat * 180.0d) / ((6335552.717000426d / (d6 * dSqrt)) * 3.141592653589793d));
        _cmlng = d2 + dCos;
    }
}
