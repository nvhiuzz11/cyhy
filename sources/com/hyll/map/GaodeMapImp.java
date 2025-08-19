package com.hyll.map;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.Point;
import android.graphics.Typeface;
import android.location.Location;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.view.View;
import androidx.core.view.ViewCompat;
import com.amap.api.maps.AMap;
import com.amap.api.maps.CameraUpdate;
import com.amap.api.maps.CameraUpdateFactory;
import com.amap.api.maps.MapView;
import com.amap.api.maps.MapsInitializer;
import com.amap.api.maps.Projection;
import com.amap.api.maps.model.BitmapDescriptorFactory;
import com.amap.api.maps.model.CameraPosition;
import com.amap.api.maps.model.Circle;
import com.amap.api.maps.model.CircleOptions;
import com.amap.api.maps.model.LatLng;
import com.amap.api.maps.model.Marker;
import com.amap.api.maps.model.MarkerOptions;
import com.amap.api.maps.model.MyLocationStyle;
import com.amap.api.maps.model.Polyline;
import com.amap.api.maps.model.PolylineOptions;
import com.amap.api.maps.model.Text;
import com.amap.api.maps.model.TextOptions;
import com.baidu.speech.asr.SpeechConstant;
import com.hyll.Controller.ConfigActivity;
import com.hyll.Utils.DensityUtil;
import com.hyll.Utils.ImageLoader;
import com.hyll.Utils.Lang;
import com.hyll.Utils.MyApplication;
import com.hyll.Utils.TreeNode;
import com.hyll.Utils.UtilsApp;
import com.hyll.Utils.UtilsField;
import com.hyll.Utils.UtilsMapPath;
import com.hyll.ViewCreator.ViewHelper;
import com.hyll.export.UtilsDialog;
import com.hyll.map.IMap;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.Map;
import java.util.TreeMap;

/* loaded from: classes2.dex */
public class GaodeMapImp extends IMap implements AMap.OnMarkerClickListener, AMap.OnCameraChangeListener, AMap.OnMapClickListener {
    public static Handler h1 = new Handler(Looper.getMainLooper()) { // from class: com.hyll.map.GaodeMapImp.2
        @Override // android.os.Handler
        public void handleMessage(Message message) {
            if (message.arg1 != -1 && UtilsField.getMapType().equals("google")) {
                TreeNode treeNodeNode = UtilsField.curdev().node("lloc");
                Intent intent = new Intent("android.intent.action.VIEW", Uri.parse("geo:0,0?q=" + treeNodeNode.getDouble("lat") + "," + treeNodeNode.getDouble("lng") + "( Location vehicle)"));
                intent.setFlags(67108864);
                ConfigActivity.topActivity().startActivity(intent);
            }
        }
    };
    public static Handler h2 = new Handler(Looper.getMainLooper()) { // from class: com.hyll.map.GaodeMapImp.3
        @Override // android.os.Handler
        public void handleMessage(Message message) {
            if (message.arg1 != -1 && UtilsField.getMapType().equals("google")) {
                TreeNode treeNodeNode = UtilsField.curdev().node("lloc");
                Intent intent = new Intent("android.intent.action.VIEW", Uri.parse("geo:0,0?q=" + treeNodeNode.getDouble("lat") + "," + treeNodeNode.getDouble("lng") + "( Location vehicle)"));
                intent.setFlags(67108864);
                ConfigActivity.topActivity().startActivity(intent);
            }
        }
    };
    AMap _amap;
    Circle _circle;
    Marker _curMark;
    private int _hcount;
    private Marker _hmark;
    MapView _layout;
    private int _maxspd;
    private IMap.OnGetPoiResult _poiResultCall;
    int _rotate;
    Marker _route;
    private IMap.OnSuggestion _suggestCall;
    LatLng centerLatLng;
    String flow_lat;
    LatLng flow_latlng;
    String flow_lng;
    Polyline flow_plpc;
    String lssk;
    private Marker marker2;
    MyLocationStyle myLocationStyle;
    MapView _mapview = null;
    boolean _lphone = false;
    private Map<String, Marker> mMarks = new TreeMap();
    private Map<String, Text> mTexts = new TreeMap();
    String _flowdir = "";
    private int _page = 0;

    @Override // com.hyll.map.IMap
    public void claerNearInfo() {
    }

    void initNavi() {
    }

    @Override // com.amap.api.maps.AMap.OnCameraChangeListener
    public void onCameraChange(CameraPosition cameraPosition) {
    }

    @Override // com.hyll.map.IMap
    public void release() {
    }

    @Override // com.hyll.map.IMap
    public void init(TreeNode treeNode, View view) {
        this._widget = treeNode;
        MapView mapView = (MapView) view;
        this._mapview = mapView;
        this._layout = mapView;
        updatePrivacy();
        if (UtilsApp.gsAppCfg().get("widget.map.config.car.rotate").equals("0")) {
            this._rotate = 0;
        } else {
            this._rotate = !this._widget.get("widget.map.config.car.rotate").equals("0") ? 1 : 0;
        }
    }

    @Override // com.hyll.map.IMap
    public void updatePrivacy() {
        MapsInitializer.updatePrivacyShow(MyApplication.getInstance(), true, true);
        MapsInitializer.updatePrivacyAgree(MyApplication.getInstance(), true);
    }

    @Override // com.hyll.map.IMap
    public void onCreate(Bundle bundle) {
        MapView mapView = this._mapview;
        if (mapView != null) {
            mapView.onCreate(bundle);
        }
        AMap map = this._mapview.getMap();
        this._amap = map;
        if (map == null) {
            return;
        }
        map.setOnMarkerClickListener(this);
        MyLocationStyle myLocationStyle = new MyLocationStyle();
        this.myLocationStyle = myLocationStyle;
        myLocationStyle.interval(10000L);
        this.myLocationStyle.myLocationType(1);
        this.myLocationStyle.showMyLocation(true);
        this._amap.setMyLocationStyle(this.myLocationStyle);
        this._amap.setMyLocationEnabled(false);
        this._amap.setOnMyLocationChangeListener(new AMap.OnMyLocationChangeListener() { // from class: com.hyll.map.GaodeMapImp.1
            @Override // com.amap.api.maps.AMap.OnMyLocationChangeListener
            public void onMyLocationChange(Location location) {
                IMap._location = 1;
                IMap._plat = location.getLatitude();
                IMap._plng = location.getLongitude();
                if (Math.abs(IMap._plat) <= 0.001d || Math.abs(IMap._plng) <= 0.001d) {
                    return;
                }
                GaodeMapImp.this._lphone = false;
                TreeNode treeNodeCurdev = UtilsField.curdev();
                if (treeNodeCurdev != null) {
                    treeNodeCurdev.set("lloc.pcdis", String.format("%.2f", Double.valueOf(MapUtils.getDistance(treeNodeCurdev.getDouble("lloc.lat"), treeNodeCurdev.getDouble("lloc.lng"), IMap._plat, IMap._plng) / 1000.0d)));
                }
            }
        });
        this._amap.setOnCameraChangeListener(this);
        this._amap.setOnMapClickListener(this);
        if (this._curMode != 11) {
            setMode(this._curMode);
        }
    }

    @Override // com.hyll.map.IMap
    public void onSaveInstanceState(Bundle bundle) {
        MapView mapView = this._mapview;
        if (mapView != null) {
            mapView.onSaveInstanceState(bundle);
        }
    }

    @Override // com.hyll.map.IMap
    public void onDestroy() {
        MapView mapView = this._mapview;
        if (mapView != null) {
            mapView.onDestroy();
        }
    }

    @Override // com.hyll.map.IMap
    public void onResume() {
        if (this._mapview != null) {
            AMap aMap = this._amap;
            if (aMap != null) {
                aMap.setMyLocationEnabled(false);
            }
            this._mapview.onResume();
        }
    }

    @Override // com.hyll.map.IMap
    public void onPause() {
        if (this._mapview != null) {
            AMap aMap = this._amap;
            if (aMap != null) {
                aMap.setMyLocationEnabled(false);
            }
            this._mapview.onPause();
        }
    }

    @Override // com.hyll.map.IMap
    public View getMap() {
        return this._mapview;
    }

    @Override // com.hyll.map.IMap
    public void setMode(int i) {
        this._curMode = i;
        if (this._layout == null || this._amap == null) {
            return;
        }
        clear();
        if (i == 1) {
            initTrack();
            return;
        }
        if (i == 2) {
            initHistory();
        } else if (i == 5) {
            initGeoFence();
        } else {
            if (i != 6) {
                return;
            }
            initFlow();
        }
    }

    @Override // com.hyll.map.IMap
    public void setLocation(double d, double d2) {
        if (this._layout == null || this._amap == null) {
            return;
        }
        LatLng latLngGdMars = UtilsGaode.gdMars(d, d2);
        this._amap.addMarker(new MarkerOptions().anchor(0.5f, 0.5f).position(latLngGdMars));
        this._amap.animateCamera(CameraUpdateFactory.changeLatLng(latLngGdMars));
        this._amap.animateCamera(CameraUpdateFactory.zoomTo(15.0f));
    }

    public void clear() {
        AMap aMap;
        if (this._layout == null || (aMap = this._amap) == null) {
            return;
        }
        aMap.clear();
        this.mMarks.clear();
        this.mTexts.clear();
    }

    public void setCamera(LatLng latLng, float f) {
        CameraUpdate cameraUpdateChangeLatLng;
        if (Math.abs(latLng.latitude) < 1.0E-4d && Math.abs(latLng.longitude) < 0.001d && !UtilsApp.gsAppCfg().get("widget.map.def.lat").isEmpty()) {
            latLng = new LatLng(UtilsApp.gsAppCfg().getFloat("widget.map.def.lat"), UtilsApp.gsAppCfg().getFloat("widget.map.def.lng"));
        }
        if (f > 0.1d) {
            cameraUpdateChangeLatLng = CameraUpdateFactory.newLatLngZoom(latLng, f);
        } else {
            cameraUpdateChangeLatLng = CameraUpdateFactory.changeLatLng(latLng);
        }
        this._amap.animateCamera(cameraUpdateChangeLatLng);
    }

    public void setCamera(LatLng latLng) {
        if (Math.abs(latLng.latitude) < 1.0E-4d && Math.abs(latLng.longitude) < 0.001d && !UtilsApp.gsAppCfg().get("widget.map.def.lat").isEmpty()) {
            latLng = new LatLng(UtilsApp.gsAppCfg().getFloat("widget.map.def.lat"), UtilsApp.gsAppCfg().getFloat("widget.map.def.lng"));
        }
        this._amap.animateCamera(CameraUpdateFactory.changeLatLng(latLng));
    }

    private void setCamera(double d, double d2) {
        LatLng latLng = new LatLng(d, d2);
        if (Math.abs(latLng.latitude) < 1.0E-4d && Math.abs(latLng.longitude) < 0.001d && !UtilsApp.gsAppCfg().get("widget.map.def.lat").isEmpty()) {
            latLng = new LatLng(UtilsApp.gsAppCfg().getFloat("widget.map.def.lat"), UtilsApp.gsAppCfg().getFloat("widget.map.def.lng"));
        }
        setCamera(latLng);
    }

    void initHistory() {
        PolylineOptions polylineOptionsColor;
        TreeNode treeNodeCurdev = UtilsField.curdev();
        if (this._layout == null || this._amap == null) {
            return;
        }
        clear();
        TreeNode treeNodePath = UtilsMapPath.path();
        int size = treeNodePath.size();
        if (size < 2) {
            if (treeNodeCurdev != null) {
                LatLng latLng = new LatLng(treeNodeCurdev.getDouble("lloc.lat"), treeNodeCurdev.getDouble("lloc.lng"));
                MarkerOptions markerOptions = new MarkerOptions();
                markerOptions.icon(BitmapDescriptorFactory.fromBitmap(ImageLoader.getMapHistory(this._widget)));
                markerOptions.position(latLng);
                markerOptions.draggable(false);
                if (this._rotate > 0) {
                    markerOptions.anchor(0.5f, 0.5f);
                }
                Marker markerAddMarker = this._amap.addMarker(markerOptions);
                this._hmark = markerAddMarker;
                markerAddMarker.setZIndex(markerAddMarker.getZIndex() + 100.0f);
                setCamera(latLng, 14.0f);
                return;
            }
            return;
        }
        if (size > 10000) {
            size = 10000;
        }
        this._hcount = size;
        this._maxspd = 0;
        String str = this._widget.get("widget.map.config.trip.color");
        if (str.isEmpty()) {
            polylineOptionsColor = new PolylineOptions().width(10.0f).color(Color.rgb(255, 34, 0));
        } else {
            polylineOptionsColor = new PolylineOptions().width(10.0f).color(DensityUtil.getRgb(str));
        }
        Iterator<String> it = treeNodePath.enumerator(-1).iterator();
        TreeNode treeNode = null;
        TreeNode treeNodeNode = null;
        for (int i = 0; i < size && it.hasNext(); i++) {
            treeNodeNode = treeNodePath.node(it.next());
            int i2 = treeNodeNode.getInt("s");
            double d = treeNodeNode.getDouble("mt");
            double d2 = treeNodeNode.getDouble("mg");
            if (this._maxspd < i2) {
                this._maxspd = i2;
            }
            if (treeNode == null) {
                treeNode = treeNodeNode;
            }
            polylineOptionsColor.add(new LatLng(d, d2));
        }
        this._amap.addPolyline(polylineOptionsColor);
        double d3 = treeNode.getDouble("mt");
        double d4 = treeNode.getDouble("mg");
        float f = ((float) treeNode.getDouble("d")) + 90.0f;
        LatLng latLng2 = new LatLng(d3, d4);
        MarkerOptions markerOptions2 = new MarkerOptions();
        markerOptions2.icon(BitmapDescriptorFactory.fromBitmap(ImageLoader.getMapTrip(this._widget, "begin")));
        markerOptions2.position(latLng2);
        markerOptions2.draggable(false);
        this._amap.addMarker(markerOptions2);
        MarkerOptions markerOptions3 = new MarkerOptions();
        markerOptions3.icon(BitmapDescriptorFactory.fromBitmap(ImageLoader.getMapHistory(this._widget)));
        markerOptions3.position(latLng2);
        markerOptions3.draggable(false);
        if (this._rotate > 0) {
            markerOptions3.anchor(0.5f, 0.5f);
        }
        Marker markerAddMarker2 = this._amap.addMarker(markerOptions3);
        this._hmark = markerAddMarker2;
        if (this._rotate > 0) {
            markerAddMarker2.setRotateAngle(f);
        }
        Marker marker = this._hmark;
        marker.setZIndex(marker.getZIndex() + 100.0f);
        setCamera(latLng2, 14.0f);
        LatLng latLng3 = new LatLng(treeNodeNode.getDouble("mt"), treeNodeNode.getDouble("mg"));
        MarkerOptions markerOptions4 = new MarkerOptions();
        markerOptions4.icon(BitmapDescriptorFactory.fromBitmap(ImageLoader.getMapTrip(this._widget, "end")));
        markerOptions4.position(latLng3);
        markerOptions4.draggable(false);
        this._amap.addMarker(markerOptions4);
    }

    @Override // com.hyll.map.IMap
    public void onPlay() {
        if (this._hmark == null) {
            initHistory();
        }
        onPlayMove();
    }

    protected void onPlayMove() {
        UtilsMapPath.next();
        double dMlat = UtilsMapPath.mlat();
        double dMlng = UtilsMapPath.mlng();
        float fRotate = ((float) UtilsMapPath.rotate()) + 90.0f;
        LatLng latLng = new LatLng(dMlat, dMlng);
        Marker marker = this._hmark;
        if (marker != null) {
            if (this._rotate > 0) {
                marker.setRotateAngle(-fRotate);
            }
            this._hmark.setPosition(latLng);
            if (UtilsMapPath.setCenter() == 0) {
                if (UtilsMapPath.pos() <= 5) {
                    setCamera(latLng, 14.0f);
                } else {
                    setCamera(latLng);
                }
            }
        }
    }

    public void initTrack() {
        TreeNode treeNodeDevices = UtilsField.devices();
        String strTid = UtilsField.tid();
        if (this._layout == null || this._amap == null) {
            return;
        }
        try {
            clear();
            this.lssk = UtilsField.ssk();
            LatLng latLng = null;
            if (treeNodeDevices != null) {
                Iterator<String> it = treeNodeDevices.enumerator(-1).iterator();
                while (it.hasNext()) {
                    TreeNode treeNodeNode = treeNodeDevices.node(it.next());
                    TreeNode treeNodeNode2 = treeNodeNode.node("lloc");
                    double d = treeNodeNode2.getDouble("lat");
                    double d2 = treeNodeNode2.getDouble("lng");
                    LatLng latLngGdMars = UtilsGaode.gdMars(d, d2);
                    String str = treeNodeNode.get("tid");
                    String str2 = treeNodeNode.get("dev_name");
                    if (Math.abs(d) < 1.0E-4d) {
                        Math.abs(d2);
                    }
                    Text textAddText = this._amap.addText(new TextOptions().position(latLngGdMars).text(str2).fontColor(ViewCompat.MEASURED_STATE_MASK).fontSize(26).align(4, 8).zIndex(1.0f).typeface(Typeface.DEFAULT_BOLD));
                    MarkerOptions markerOptions = new MarkerOptions();
                    markerOptions.position(latLngGdMars);
                    markerOptions.title(str2);
                    markerOptions.snippet(str);
                    markerOptions.draggable(false);
                    markerOptions.icon(BitmapDescriptorFactory.fromBitmap(ImageLoader.getMapTrack(this._widget, treeNodeNode)));
                    Marker markerAddMarker = this._amap.addMarker(markerOptions);
                    if (this._rotate > 0) {
                        markerAddMarker.setRotateAngle(-treeNodeNode2.getInt("dir"));
                        if (textAddText != null) {
                            textAddText.setRotate(-treeNodeNode2.getInt("dir"));
                        }
                    }
                    markerAddMarker.setZIndex(textAddText.getZIndex() + 100.0f);
                    this.mMarks.put(str, markerAddMarker);
                    this.mTexts.put(str, textAddText);
                    if (str.compareTo(strTid) == 0) {
                        latLng = latLngGdMars;
                    }
                }
            }
            if (latLng != null) {
                if (UtilsApp.gsSwap().get("map.search.key").isEmpty()) {
                    setCamera(latLng, 15.0f);
                } else {
                    UtilsApp.gsSwap().set("map.search.key", "");
                }
            }
        } catch (NullPointerException | Exception unused) {
        }
    }

    @Override // com.hyll.map.IMap
    public void updateLocation() {
        Iterator<String> it;
        LatLng latLng;
        double d;
        String str = "lbslng";
        String str2 = "lbslat";
        String strTid = UtilsField.tid();
        if (!UtilsField.ssk().equals(this.lssk)) {
            initTrack();
            return;
        }
        if (this._layout == null || this._amap == null) {
            return;
        }
        TreeNode treeNodeDevices = UtilsField.devices();
        LatLng latLng2 = null;
        if (treeNodeDevices != null) {
            try {
                Iterator<String> it2 = treeNodeDevices.enumerator(-1).iterator();
                while (it2.hasNext()) {
                    TreeNode treeNodeNode = treeNodeDevices.node(it2.next());
                    TreeNode treeNodeNode2 = treeNodeNode.node("lloc");
                    double d2 = treeNodeNode2.getDouble("lat");
                    double d3 = treeNodeNode2.getDouble("lng");
                    LatLng latLngGdMars = UtilsGaode.gdMars(d2, d3);
                    String str3 = treeNodeNode.get("tid");
                    String tName = UtilsField.getTName(treeNodeNode);
                    if (lbsEnable(treeNodeNode) && treeNodeNode2.getDouble(str2) > 0.0d && treeNodeNode2.getDouble(str) > 0.0d) {
                        d2 = treeNodeNode2.getDouble(str2);
                        d3 = treeNodeNode2.getDouble(str);
                        latLngGdMars = UtilsGaode.gdMars(d2, d3);
                    }
                    String str4 = str;
                    String str5 = str2;
                    TreeNode treeNode = treeNodeDevices;
                    LatLng latLng3 = latLng2;
                    if (this.mMarks.get(str3) != null) {
                        Marker marker = this.mMarks.get(str3);
                        it = it2;
                        Text text = this.mTexts.get(str3);
                        marker.setPosition(latLngGdMars);
                        text.setPosition(latLngGdMars);
                        LatLng latLng4 = latLngGdMars;
                        marker.setIcon(BitmapDescriptorFactory.fromBitmap(ImageLoader.getMapTrack(this._widget, treeNodeNode)));
                        marker.setTitle(tName);
                        marker.setSnippet(str3);
                        if (this._rotate > 0) {
                            treeNodeNode2.get("dir");
                            d = d3;
                            if (!this._flowdir.equals(treeNodeNode.get("lloc.dir"))) {
                                marker.setRotateAngle(-treeNodeNode2.getInt("dir"));
                                this._flowdir = treeNodeNode.get("lloc.dir");
                                if (text != null) {
                                    text.setRotate(-treeNodeNode2.getInt("dir"));
                                }
                            }
                        } else {
                            d = d3;
                        }
                        text.setText(tName);
                        if (str3.equals(strTid)) {
                            getLocalAddress(str3, d2 + "", d + "");
                            latLng = latLng4;
                            latLng2 = latLng;
                        }
                        latLng2 = latLng3;
                    } else {
                        it = it2;
                        LatLng latLng5 = latLngGdMars;
                        if (Math.abs(d2) < 1.0E-4d) {
                            Math.abs(d3);
                        }
                        latLng = latLng5;
                        double d4 = d3;
                        Text textAddText = this._amap.addText(new TextOptions().position(latLng).text(tName).fontColor(ViewCompat.MEASURED_STATE_MASK).fontSize(26).align(4, 8).zIndex(1.0f).typeface(Typeface.DEFAULT_BOLD));
                        MarkerOptions markerOptions = new MarkerOptions();
                        markerOptions.position(latLng);
                        markerOptions.title(tName).snippet(str3);
                        markerOptions.draggable(false);
                        markerOptions.icon(BitmapDescriptorFactory.fromBitmap(ImageLoader.getMapTrack(this._widget, treeNodeNode)));
                        Marker markerAddMarker = this._amap.addMarker(markerOptions);
                        if (this._rotate > 0) {
                            treeNodeNode2.get("dir");
                            if (!this._flowdir.equals(treeNodeNode.get("lloc.dir"))) {
                                markerAddMarker.setRotateAngle(-treeNodeNode2.getInt("dir"));
                                this._flowdir = treeNodeNode.get("lloc.dir");
                                if (textAddText != null) {
                                    textAddText.setRotate(-treeNodeNode2.getInt("dir"));
                                }
                            }
                        }
                        markerAddMarker.setZIndex(textAddText.getZIndex() + 100.0f);
                        this.mMarks.put(str3, markerAddMarker);
                        this.mTexts.put(str3, textAddText);
                        if (str3.equals(strTid)) {
                            getLocalAddress(str3, d2 + "", d4 + "");
                            setCamera(d2, d4);
                            latLng2 = latLng;
                        }
                        latLng2 = latLng3;
                    }
                    str = str4;
                    str2 = str5;
                    treeNodeDevices = treeNode;
                    it2 = it;
                }
            } catch (Exception unused) {
                return;
            }
        }
        if (latLng2 != null) {
            setCamera(latLng2);
        }
    }

    public void initFlow() {
        clear();
        TreeNode treeNodeCurdev = UtilsField.curdev();
        if (this._layout == null || this._amap == null || treeNodeCurdev == null) {
            return;
        }
        TreeNode treeNodeNode = treeNodeCurdev.node("lloc");
        this.flow_lat = treeNodeNode.get("lat");
        this.flow_lng = treeNodeNode.get("lng");
        this.flow_latlng = UtilsGaode.gdMars(treeNodeNode.getDouble("lat"), treeNodeNode.getDouble("lng"));
        MarkerOptions markerOptions = new MarkerOptions();
        markerOptions.position(this.flow_latlng);
        markerOptions.draggable(false);
        markerOptions.icon(BitmapDescriptorFactory.fromBitmap(ImageLoader.getMapTrip(this._widget, "begin")));
        Marker markerAddMarker = this._amap.addMarker(markerOptions);
        this.mMarks.put("begin", markerAddMarker);
        MarkerOptions markerOptions2 = new MarkerOptions();
        markerOptions2.position(this.flow_latlng);
        markerOptions2.draggable(false);
        markerOptions2.icon(BitmapDescriptorFactory.fromBitmap(ImageLoader.getMapTrack(this._widget, treeNodeCurdev)));
        Marker markerAddMarker2 = this._amap.addMarker(markerOptions2);
        if (this._rotate > 0) {
            markerAddMarker2.setRotateAngle(-treeNodeNode.getInt("dir"));
        }
        markerAddMarker2.setZIndex(markerAddMarker.getZIndex() + 100.0f);
        this.mMarks.put(SpeechConstant.DEV, markerAddMarker2);
        this.mMarks.put(treeNodeCurdev.get("tid"), markerAddMarker2);
        setCamera(this.flow_latlng, 13.0f);
    }

    @Override // com.hyll.map.IMap
    public void updateFlow() {
        TreeNode treeNodeCurdev = UtilsField.curdev();
        if (this._layout == null || this._amap == null || treeNodeCurdev == null) {
            return;
        }
        TreeNode treeNodeNode = treeNodeCurdev.node("lloc");
        String str = treeNodeCurdev.get("tid");
        if (treeNodeNode.get("lat").equals(this.flow_lat) && treeNodeNode.get("lng").equals(this.flow_lng)) {
            return;
        }
        this.flow_lat = treeNodeNode.get("lat");
        this.flow_lng = treeNodeNode.get("lng");
        double d = treeNodeNode.getDouble("lat");
        double d2 = treeNodeNode.getDouble("lng");
        LatLng latLngGdMars = UtilsGaode.gdMars(d, d2);
        PolylineOptions polylineOptionsColor = new PolylineOptions().width(10.0f).color(Color.rgb(255, 34, 0));
        polylineOptionsColor.add(this.flow_latlng);
        polylineOptionsColor.add(latLngGdMars);
        this._amap.addPolyline(polylineOptionsColor);
        Marker marker = this.mMarks.get(SpeechConstant.DEV);
        if (marker != null) {
            if (this._rotate > 0 && !this._flowdir.equals(treeNodeCurdev.get("lloc.dir"))) {
                marker.setRotateAngle(-((float) treeNodeCurdev.getDouble("lloc.dir")));
                this._flowdir = treeNodeCurdev.get("lloc.dir");
            }
            marker.setPosition(latLngGdMars);
        }
        this.flow_latlng = latLngGdMars;
        if (this.flow_plpc != null) {
            ArrayList arrayList = new ArrayList();
            arrayList.add(new LatLng(_plat, _plng));
            arrayList.add(this.flow_latlng);
            this.flow_plpc.setPoints(arrayList);
        }
        getLocalAddress(str, d + "", d2 + "");
        setCamera(latLngGdMars);
    }

    public void initGeoFence() {
        clear();
        TreeNode treeNodeDevices = UtilsField.devices();
        String strTid = UtilsField.tid();
        if (this._layout == null || this._amap == null) {
            return;
        }
        LatLng latLng = null;
        if (treeNodeDevices != null) {
            Iterator<String> it = treeNodeDevices.enumerator(-1).iterator();
            while (it.hasNext()) {
                TreeNode treeNodeNode = treeNodeDevices.node(it.next());
                TreeNode treeNodeNode2 = treeNodeNode.node("lloc");
                LatLng latLngGdMars = UtilsGaode.gdMars(treeNodeNode2.getDouble("lat"), treeNodeNode2.getDouble("lng"));
                String str = treeNodeNode.get("tid");
                String str2 = treeNodeNode.get("dev_name");
                Text textAddText = this._amap.addText(new TextOptions().position(latLngGdMars).text(str2).fontColor(ViewCompat.MEASURED_STATE_MASK).fontSize(26).align(4, 8).zIndex(1.0f).typeface(Typeface.DEFAULT_BOLD));
                if (this._rotate > 0) {
                    textAddText.setRotate(-treeNodeNode2.getInt("dir"));
                }
                this.mTexts.put(str, textAddText);
                MarkerOptions markerOptions = new MarkerOptions();
                markerOptions.position(latLngGdMars);
                markerOptions.title(str2);
                markerOptions.snippet(str);
                markerOptions.draggable(false);
                markerOptions.icon(BitmapDescriptorFactory.fromBitmap(ImageLoader.getMapTrack(this._widget, treeNodeNode)));
                Marker markerAddMarker = this._amap.addMarker(markerOptions);
                if (this._rotate > 0 && !this._flowdir.equals(treeNodeNode.get("lloc.dir"))) {
                    markerAddMarker.setRotateAngle(-treeNodeNode2.getInt("dir"));
                    this._flowdir = treeNodeNode.get("lloc.dir");
                }
                this.mMarks.put(str, markerAddMarker);
                if (str.compareTo(strTid) == 0 || latLng == null) {
                    latLng = latLngGdMars;
                }
            }
        }
    }

    @Override // com.hyll.map.IMap
    public void onGeoFence(int i) {
        if (this._layout == null || this._amap == null || this._curMode != 5) {
            return;
        }
        Circle circle = this._circle;
        if (circle != null) {
            circle.remove();
            this._circle = null;
        }
        UtilsField.tid();
        TreeNode treeNodeCurdev = UtilsField.curdev();
        if (i == 2) {
            this.centerLatLng = UtilsGaode.gdMars(UtilsApp.gsSwap().getFloat("geo.circle.lat"), UtilsApp.gsSwap().getFloat("geo.circle.lng"));
        } else if (i == 0 || this.centerLatLng == null) {
            double d = UtilsApp.gsSwap().getFloat("geo.circle.lat");
            double d2 = UtilsApp.gsSwap().getFloat("geo.circle.lng");
            if (Math.abs(d) > 1.0d && Math.abs(d2) > 2.0d) {
                this.centerLatLng = UtilsGaode.gdMars(d, d2);
            } else if (treeNodeCurdev != null) {
                this.centerLatLng = UtilsGaode.gdMars(treeNodeCurdev.getDouble("lloc.lat"), treeNodeCurdev.getDouble("lloc.lng"));
            }
        }
        String str = UtilsApp.gsSwap().get("geo.circle.reset");
        double d3 = UtilsApp.gsSwap().getDouble("geo.circle.radius");
        if (str.equals("1")) {
            UtilsApp.gsSwap().set("geo.circle.reset", "0");
            if (d3 > 40000.0d || d3 > 30000.0d) {
                setCamera(this.centerLatLng, 8.0f);
            } else if (d3 > 12000.0d) {
                setCamera(this.centerLatLng, 9.0f);
            } else if (d3 > 100000.0d) {
                setCamera(this.centerLatLng, 10.0f);
            } else {
                setCamera(this.centerLatLng, 11.0f);
            }
        }
        updateGeoFenceCross();
    }

    void updateGeoFenceCross() {
        if (this._layout == null || this._amap == null || this._curMode != 5) {
            return;
        }
        Point point = new Point();
        Point point2 = new Point();
        Point point3 = new Point();
        Point point4 = new Point();
        Point point5 = new Point();
        clear();
        initGeoFence();
        Projection projection = this._mapview.getMap().getProjection();
        LatLng latLngGdGPS = UtilsGaode.gdGPS(this.centerLatLng.latitude, this.centerLatLng.longitude);
        UtilsApp.gsSwap().set("geo.circle.lat", String.format("%.6f", Double.valueOf(latLngGdGPS.latitude)));
        UtilsApp.gsSwap().set("geo.circle.lng", String.format("%.6f", Double.valueOf(latLngGdGPS.longitude)));
        point.x = (int) (ConfigActivity._width * 0.05d);
        point.y = (int) (ConfigActivity.appheight() * 0.5d);
        point2.x = (int) (ConfigActivity._width * 0.95d);
        point2.y = (int) (ConfigActivity.appheight() * 0.5d);
        point3.x = (int) (ConfigActivity._width * 0.5d);
        point3.y = (int) ((ConfigActivity.appheight() * 0.5d) - (ConfigActivity._width * 0.4d));
        point4.x = (int) (ConfigActivity._width * 0.5d);
        point4.y = (int) ((ConfigActivity.appheight() * 0.5d) + (ConfigActivity._width * 0.4d));
        point5.x = (int) (ConfigActivity._width * 0.5d);
        point5.y = (int) (ConfigActivity.appheight() * 0.45d);
        ArrayList arrayList = new ArrayList();
        LatLng latLngFromScreenLocation = projection.fromScreenLocation(point);
        LatLng latLngFromScreenLocation2 = projection.fromScreenLocation(point2);
        LatLng latLngFromScreenLocation3 = projection.fromScreenLocation(point3);
        LatLng latLngFromScreenLocation4 = projection.fromScreenLocation(point4);
        LatLng latLng = this._amap.getCameraPosition().target;
        double d = (latLngFromScreenLocation4.latitude - latLngFromScreenLocation3.latitude) / 2.0d;
        double d2 = latLngFromScreenLocation2.longitude;
        double d3 = latLngFromScreenLocation.longitude;
        LatLng latLng2 = new LatLng(latLng.latitude - d, latLng.longitude);
        LatLng latLng3 = new LatLng(latLng.latitude, latLng.longitude - d);
        LatLng latLng4 = new LatLng(latLng.latitude + d, latLng.longitude);
        LatLng latLng5 = new LatLng(latLng.latitude, latLng.longitude + d);
        arrayList.add(latLng2);
        arrayList.add(latLng4);
        arrayList.add(latLng);
        arrayList.add(latLng3);
        arrayList.add(latLng5);
        this._amap.addPolyline(new PolylineOptions().addAll(arrayList).width(DensityUtil.dip2px(this._layout.getContext(), this._widget.getInt("widget.map.config.geofence.cross.width"))).color(DensityUtil.getArgb(this._widget.get("widget.map.config.geofence.cross.color"))));
        this._amap.addCircle(new CircleOptions().center(latLng).radius(UtilsApp.gsSwap().getInt("geo.circle.radius")).fillColor(DensityUtil.getArgb(this._widget.get("widget.map.config.geofence.circle.fill.color"))).strokeColor(DensityUtil.getArgb(this._widget.get("widget.map.config.geofence.circle.stroke.color"))).strokeWidth(DensityUtil.dip2px(this._layout.getContext(), this._widget.getInt("widget.map.config.geofence.circle.width"))));
    }

    @Override // com.hyll.map.IMap
    public void onPhone(boolean z) {
        if (this._layout == null || this._amap == null) {
            return;
        }
        if (Math.abs(_plat) > 0.001d && Math.abs(_plng) > 0.001d) {
            setCamera(_plat, _plng);
        }
        this.myLocationStyle.showMyLocation(true);
        this.myLocationStyle.myLocationType(1);
        this._amap.setMyLocationStyle(this.myLocationStyle);
        this._amap.setMyLocationEnabled(true);
        this._lphone = true;
    }

    @Override // com.hyll.map.IMap
    public void onCar() {
        Marker marker;
        String strTid = UtilsField.tid();
        if (this._layout == null || this._amap == null || (marker = this.mMarks.get(strTid)) == null) {
            return;
        }
        setCamera(marker.getPosition());
    }

    @Override // com.hyll.map.IMap
    public void onTrack(boolean z) {
        Marker marker;
        String strTid = UtilsField.tid();
        if (this._layout == null || this._amap == null || (marker = this.mMarks.get(strTid)) == null) {
            return;
        }
        this._curMark = marker;
        marker.showInfoWindow();
    }

    @Override // com.hyll.map.IMap
    public void setSatellite(boolean z) {
        AMap aMap;
        if (this._layout == null || (aMap = this._amap) == null) {
            return;
        }
        if (z) {
            aMap.setMapType(2);
        } else {
            aMap.setMapType(1);
        }
    }

    @Override // com.hyll.map.IMap
    public void setTraffic(boolean z) {
        AMap aMap;
        if (this._layout == null || (aMap = this._amap) == null) {
            return;
        }
        aMap.setTrafficEnabled(z);
    }

    @Override // com.hyll.map.IMap
    public void getLocalAddress(String str, String str2, String str3) {
        MapUtils.getLocalAddress(str);
    }

    @Override // com.amap.api.maps.AMap.OnMarkerClickListener
    public boolean onMarkerClick(Marker marker) {
        if (this._curMode == 1 || this._curMode == 1) {
            if (marker.getObject() != null) {
                Marker marker2 = this._route;
                if (marker2 != null) {
                    marker2.hideInfoWindow();
                }
                this._route = marker;
                marker.showInfoWindow();
            } else {
                Marker marker3 = this._curMark;
                if (marker3 != null && this.mMarks.get(marker3.getSnippet()) != null) {
                    this._curMark.hideInfoWindow();
                }
                this._curMark = marker;
                if (this._mapevt != null) {
                    TreeNode treeNode = new TreeNode();
                    treeNode.set("tid", marker.getSnippet());
                    this._mapevt.OnMarkClick(treeNode);
                }
                return true;
            }
        }
        if (this._mapevt == null) {
            return false;
        }
        TreeNode treeNode2 = new TreeNode();
        treeNode2.set("tid", marker.getSnippet());
        this._mapevt.OnMarkClick(treeNode2);
        return false;
    }

    @Override // com.amap.api.maps.AMap.OnCameraChangeListener
    public void onCameraChangeFinish(CameraPosition cameraPosition) {
        if (this._curMode == 5) {
            this.centerLatLng = cameraPosition.target;
            onGeoFence(1);
        }
    }

    @Override // com.amap.api.maps.AMap.OnMapClickListener
    public void onMapClick(LatLng latLng) {
        Map<String, Marker> map;
        try {
            if (this._mapevt != null) {
                this._mapevt.OnMapClick(null);
            }
            if (this._curMode == 1 || this._curMode == 1) {
                Marker marker = this._curMark;
                if (marker != null && (map = this.mMarks) != null && map.get(marker.getSnippet()) != null) {
                    this._curMark.hideInfoWindow();
                    this._curMark = null;
                } else {
                    this._curMark = null;
                }
            }
        } catch (NullPointerException unused) {
        }
        clearNav();
    }

    public void clearNav() {
        if (UtilsField.runtime().get("user.mode").equals("1")) {
            UtilsField.runtime().set("user.mode", "0");
            ViewHelper.updateField(this._vid, UtilsApp.gsTxnRecv());
        }
    }

    @Override // com.hyll.map.IMap
    public void onNaviClick() {
        if (isOPen(ConfigActivity.topActivity())) {
            if (UtilsField.getMapType().equals("google")) {
                UtilsDialog.showConfirm("lang.alert.nav_call", h1, h3);
                return;
            } else {
                UtilsDialog.showConfirm2(Lang.node("lang.alert.nav_call"), "lang.alert.nav_mode", h1, h2, h3, (Handler) null);
                return;
            }
        }
        showMissingPermissionDialog();
    }
}
