package com.amap.api.mapcore.util;

import android.content.Context;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;
import android.os.Looper;
import com.autonavi.amap.mapcore.Inner_3dMap_location;
import com.tencent.connect.common.Constants;

/* compiled from: MapGpsLocation.java */
/* loaded from: classes.dex */
public final class iy {
    Context a;
    LocationManager b;
    Object g;
    boolean i;
    volatile long c = 0;
    volatile boolean d = false;
    boolean e = false;
    volatile Inner_3dMap_location f = null;
    boolean h = false;
    LocationListener j = new LocationListener() { // from class: com.amap.api.mapcore.util.iy.1
        @Override // android.location.LocationListener
        public final void onLocationChanged(Location location) {
            if (location == null) {
                return;
            }
            try {
                Inner_3dMap_location inner_3dMap_location = new Inner_3dMap_location(location);
                inner_3dMap_location.setProvider("gps");
                inner_3dMap_location.setLocationType(1);
                Bundle extras = location.getExtras();
                inner_3dMap_location.setSatellites(extras != null ? extras.getInt("satellites") : 0);
                inner_3dMap_location.setTime(iu.a(inner_3dMap_location.getTime(), System.currentTimeMillis()));
                iy.this.f = inner_3dMap_location;
                iy.this.c = ix.b();
                iy.this.d = true;
            } catch (Throwable th) {
                it.a(th, "MAPGPSLocation", "onLocationChanged");
            }
        }

        @Override // android.location.LocationListener
        public final void onProviderDisabled(String str) {
            try {
                if ("gps".equals(str)) {
                    iy.this.d = false;
                }
            } catch (Throwable th) {
                it.a(th, "MAPGPSLocation", "onProviderDisabled");
            }
        }

        @Override // android.location.LocationListener
        public final void onProviderEnabled(String str) {
        }

        @Override // android.location.LocationListener
        public final void onStatusChanged(String str, int i, Bundle bundle) {
        }
    };

    public iy(Context context) {
        this.g = null;
        this.i = false;
        if (context == null) {
            return;
        }
        this.a = context;
        e();
        try {
            if (this.g == null && !this.i) {
                this.g = this.h ? Class.forName("com.amap.api.maps.CoordinateConverter").getConstructor(Context.class).newInstance(context) : Class.forName("com.amap.api.maps2d.CoordinateConverter").getConstructor(new Class[0]).newInstance(new Object[0]);
                if (context == null) {
                    this.i = true;
                }
            }
        } catch (Throwable unused) {
        }
        if (this.b == null) {
            this.b = (LocationManager) this.a.getSystemService("location");
        }
    }

    private void e() {
        try {
            if (Class.forName("com.amap.api.maps.CoordinateConverter") != null) {
                this.h = true;
            }
        } catch (Throwable unused) {
        }
    }

    private void f() {
        try {
            Looper looperMyLooper = Looper.myLooper();
            if (looperMyLooper == null) {
                looperMyLooper = this.a.getMainLooper();
            }
            Looper looper = looperMyLooper;
            try {
                this.b.sendExtraCommand("gps", "force_xtra_injection", new Bundle());
            } catch (Throwable unused) {
            }
            this.b.requestLocationUpdates("gps", 800L, 0.0f, this.j, looper);
        } catch (SecurityException unused2) {
        } catch (Throwable th) {
            it.a(th, "MAPGPSLocation", "requestLocationUpdates");
        }
    }

    private void g() {
        this.d = false;
        this.c = 0L;
        this.f = null;
    }

    public final void a() {
        if (this.e) {
            return;
        }
        f();
        this.e = true;
    }

    public final void b() {
        LocationListener locationListener;
        this.e = false;
        g();
        LocationManager locationManager = this.b;
        if (locationManager == null || (locationListener = this.j) == null) {
            return;
        }
        locationManager.removeUpdates(locationListener);
    }

    public final boolean c() {
        if (!this.d) {
            return false;
        }
        if (ix.b() - this.c <= 10000) {
            return true;
        }
        this.f = null;
        return false;
    }

    public final Inner_3dMap_location d() {
        Object objA;
        Object objNewInstance;
        if (this.f == null) {
            return null;
        }
        Inner_3dMap_location inner_3dMap_locationM52clone = this.f.m52clone();
        if (inner_3dMap_locationM52clone != null && inner_3dMap_locationM52clone.getErrorCode() == 0) {
            try {
                if (this.g != null) {
                    if (it.a(inner_3dMap_locationM52clone.getLatitude(), inner_3dMap_locationM52clone.getLongitude())) {
                        Object[] objArr = {"GPS"};
                        Class[] clsArr = {String.class};
                        if (this.h) {
                            objA = iv.a("com.amap.api.maps.CoordinateConverter$CoordType", "valueOf", objArr, (Class<?>[]) clsArr);
                            objNewInstance = Class.forName("com.amap.api.maps.model.LatLng").getConstructor(Double.TYPE, Double.TYPE).newInstance(Double.valueOf(inner_3dMap_locationM52clone.getLatitude()), Double.valueOf(inner_3dMap_locationM52clone.getLongitude()));
                        } else {
                            objA = iv.a("com.amap.api.maps2d.CoordinateConverter$CoordType", "valueOf", objArr, (Class<?>[]) clsArr);
                            objNewInstance = Class.forName("com.amap.api.maps2d.model.LatLng").getConstructor(Double.TYPE, Double.TYPE).newInstance(Double.valueOf(inner_3dMap_locationM52clone.getLatitude()), Double.valueOf(inner_3dMap_locationM52clone.getLongitude()));
                        }
                        iv.a(this.g, "coord", objNewInstance);
                        iv.a(this.g, Constants.FROM, objA);
                        Object objA2 = iv.a(this.g, "convert", new Object[0]);
                        double dDoubleValue = ((Double) objA2.getClass().getDeclaredField("latitude").get(objA2)).doubleValue();
                        double dDoubleValue2 = ((Double) objA2.getClass().getDeclaredField("longitude").get(objA2)).doubleValue();
                        inner_3dMap_locationM52clone.setLatitude(dDoubleValue);
                        inner_3dMap_locationM52clone.setLongitude(dDoubleValue2);
                    }
                } else if (this.i && it.a(inner_3dMap_locationM52clone.getLatitude(), inner_3dMap_locationM52clone.getLongitude())) {
                    double[] dArrA = com.autonavi.util.a.a(inner_3dMap_locationM52clone.getLongitude(), inner_3dMap_locationM52clone.getLatitude());
                    inner_3dMap_locationM52clone.setLatitude(dArrA[1]);
                    inner_3dMap_locationM52clone.setLongitude(dArrA[0]);
                }
            } catch (Throwable unused) {
            }
        }
        return inner_3dMap_locationM52clone;
    }
}
