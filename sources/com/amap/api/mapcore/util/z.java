package com.amap.api.mapcore.util;

import android.graphics.Point;
import com.amap.api.maps.model.CameraPosition;
import com.amap.api.maps.model.LatLng;
import com.amap.api.maps.model.LatLngBounds;
import com.autonavi.amap.mapcore.AbstractCameraUpdateMessage;
import com.autonavi.amap.mapcore.DPoint;
import com.autonavi.amap.mapcore.VirtualEarthProjection;

/* compiled from: CameraUpdateFactoryDelegate.java */
/* loaded from: classes.dex */
public final class z {
    public static AbstractCameraUpdateMessage a() {
        y yVar = new y();
        yVar.nowType = AbstractCameraUpdateMessage.Type.zoomBy;
        yVar.amount = 1.0f;
        return yVar;
    }

    public static AbstractCameraUpdateMessage b() {
        y yVar = new y();
        yVar.nowType = AbstractCameraUpdateMessage.Type.zoomBy;
        yVar.amount = -1.0f;
        return yVar;
    }

    public static AbstractCameraUpdateMessage a(float f, float f2) {
        x xVar = new x();
        xVar.nowType = AbstractCameraUpdateMessage.Type.scrollBy;
        xVar.xPixel = f;
        xVar.yPixel = f2;
        return xVar;
    }

    public static AbstractCameraUpdateMessage a(float f) {
        w wVar = new w();
        wVar.nowType = AbstractCameraUpdateMessage.Type.newCameraPosition;
        wVar.zoom = f;
        return wVar;
    }

    public static AbstractCameraUpdateMessage b(float f) {
        return a(f, (Point) null);
    }

    public static AbstractCameraUpdateMessage a(float f, Point point) {
        y yVar = new y();
        yVar.nowType = AbstractCameraUpdateMessage.Type.zoomBy;
        yVar.amount = f;
        yVar.focus = point;
        return yVar;
    }

    public static AbstractCameraUpdateMessage a(CameraPosition cameraPosition) {
        w wVar = new w();
        wVar.nowType = AbstractCameraUpdateMessage.Type.newCameraPosition;
        if (cameraPosition != null && cameraPosition.target != null) {
            DPoint dPointLatLongToPixelsDouble = VirtualEarthProjection.latLongToPixelsDouble(cameraPosition.target.latitude, cameraPosition.target.longitude, 20);
            wVar.geoPoint = new DPoint(dPointLatLongToPixelsDouble.x, dPointLatLongToPixelsDouble.y);
            wVar.zoom = cameraPosition.zoom;
            wVar.bearing = cameraPosition.bearing;
            wVar.tilt = cameraPosition.tilt;
            wVar.cameraPosition = cameraPosition;
        }
        return wVar;
    }

    public static AbstractCameraUpdateMessage a(Point point) {
        w wVar = new w();
        wVar.nowType = AbstractCameraUpdateMessage.Type.newCameraPosition;
        wVar.geoPoint = new DPoint(point.x, point.y);
        return wVar;
    }

    public static AbstractCameraUpdateMessage c(float f) {
        w wVar = new w();
        wVar.nowType = AbstractCameraUpdateMessage.Type.newCameraPosition;
        wVar.tilt = f;
        return wVar;
    }

    public static AbstractCameraUpdateMessage d(float f) {
        w wVar = new w();
        wVar.nowType = AbstractCameraUpdateMessage.Type.newCameraPosition;
        wVar.bearing = f;
        return wVar;
    }

    public static AbstractCameraUpdateMessage b(float f, Point point) {
        w wVar = new w();
        wVar.nowType = AbstractCameraUpdateMessage.Type.newCameraPosition;
        wVar.geoPoint = new DPoint(point.x, point.y);
        wVar.bearing = f;
        return wVar;
    }

    public static AbstractCameraUpdateMessage a(LatLng latLng) {
        return a(CameraPosition.builder().target(latLng).zoom(Float.NaN).bearing(Float.NaN).tilt(Float.NaN).build());
    }

    public static AbstractCameraUpdateMessage a(LatLng latLng, float f) {
        return a(CameraPosition.builder().target(latLng).zoom(f).bearing(Float.NaN).tilt(Float.NaN).build());
    }

    public static AbstractCameraUpdateMessage a(LatLngBounds latLngBounds, int i) {
        v vVar = new v();
        vVar.nowType = AbstractCameraUpdateMessage.Type.newLatLngBounds;
        vVar.bounds = latLngBounds;
        vVar.paddingLeft = i;
        vVar.paddingRight = i;
        vVar.paddingTop = i;
        vVar.paddingBottom = i;
        return vVar;
    }

    public static AbstractCameraUpdateMessage a(LatLngBounds latLngBounds, int i, int i2, int i3) {
        v vVar = new v();
        vVar.nowType = AbstractCameraUpdateMessage.Type.newLatLngBoundsWithSize;
        vVar.bounds = latLngBounds;
        vVar.paddingLeft = i3;
        vVar.paddingRight = i3;
        vVar.paddingTop = i3;
        vVar.paddingBottom = i3;
        vVar.width = i;
        vVar.height = i2;
        return vVar;
    }

    public static AbstractCameraUpdateMessage a(LatLngBounds latLngBounds, int i, int i2, int i3, int i4) {
        v vVar = new v();
        vVar.nowType = AbstractCameraUpdateMessage.Type.newLatLngBounds;
        vVar.bounds = latLngBounds;
        vVar.paddingLeft = i;
        vVar.paddingRight = i2;
        vVar.paddingTop = i3;
        vVar.paddingBottom = i4;
        return vVar;
    }

    public static AbstractCameraUpdateMessage c() {
        return new w();
    }
}
