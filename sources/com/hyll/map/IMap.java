package com.hyll.map;

import android.content.Context;
import android.content.Intent;
import android.location.LocationManager;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.view.View;
import com.hyll.Controller.ConfigActivity;
import com.hyll.Controller.ConfigController;
import com.hyll.Data.DataHelper;
import com.hyll.Utils.MyApplication;
import com.hyll.Utils.TreeNode;
import com.hyll.Utils.Utils;
import com.hyll.Utils.UtilsField;
import com.hyll.export.UtilsDialog;
import java.util.List;

/* loaded from: classes2.dex */
public class IMap {
    public static final int MODE_FLOW = 6;
    public static final int MODE_GEO = 5;
    public static final int MODE_GPSTRACK = 1;
    public static final int MODE_HISTORY = 2;
    public static final int MODE_NEAR = 3;
    public static final int MODE_POI = 4;
    public static final int MODE_TRACK = 1;
    public static final int MODE_UNKNOWN = 11;
    public static final int MODE_WARN = 0;
    public static final int NAV_BUS = 3;
    public static final int NAV_CAR = 1;
    public static final int NAV_WALK = 2;
    public static int _location;
    public static double _plat;
    public static double _plng;
    public static Handler h1 = new Handler(Looper.getMainLooper()) { // from class: com.hyll.map.IMap.1
        @Override // android.os.Handler
        public void handleMessage(Message message) {
            if (message.arg1 == -1) {
                return;
            }
            TreeNode treeNodeNode = UtilsField.curdev().node("lloc");
            Intent intent = new Intent("android.intent.action.VIEW", Uri.parse("geo:0,0?q=" + treeNodeNode.getDouble("lat") + "," + treeNodeNode.getDouble("lng") + "( Location vehicle)"));
            intent.setFlags(67108864);
            ConfigActivity.topActivity().startActivity(intent);
        }
    };
    public static Handler h3 = new Handler(Looper.getMainLooper()) { // from class: com.hyll.map.IMap.2
        @Override // android.os.Handler
        public void handleMessage(Message message) {
            int i = message.arg1;
        }
    };
    public OnMapEvent _mapevt;
    public String _markImg;
    TreeNode _widget;
    public int _curMode = 11;
    public boolean _rotate = true;
    public int _vid = 0;
    private int LOCATION_PERMISSION_REQUEST_CODE = 100;

    public interface OnGetPoiResult {
        void mapGetPoiResult(TreeNode treeNode, int i);
    }

    public interface OnMapEvent {
        void OnGetAddress(TreeNode treeNode);

        void OnMapClick(TreeNode treeNode);

        void OnMarkClick(TreeNode treeNode);
    }

    public interface OnSuggestion {
        void mapSuggestion(List<String> list);
    }

    public static void showMissingPermissionDialog() {
    }

    public void claerNearInfo() {
    }

    public void getLocalAddress(String str, String str2, String str3) {
    }

    public View getMap() {
        return null;
    }

    public void init(ConfigController configController) {
    }

    public void init(TreeNode treeNode, View view) {
    }

    public void navCar(int i) {
    }

    public void onCar() {
    }

    public void onCreate(Bundle bundle) {
    }

    public void onDestroy() {
    }

    public void onGeoFence(int i) {
    }

    public void onPause() {
    }

    public void onPhone(boolean z) {
    }

    public void onPlay() {
    }

    public void onResume() {
    }

    public void onSaveInstanceState(Bundle bundle) {
    }

    public void onTrack(boolean z) {
    }

    public void release() {
    }

    public void requestSuggestion(String str, String str2, OnSuggestion onSuggestion) {
    }

    public void searchInCity(String str, String str2, int i, OnGetPoiResult onGetPoiResult) {
    }

    public void searchNav(String str, String str2, int i, OnGetPoiResult onGetPoiResult) {
    }

    public void setLocation(double d, double d2) {
    }

    public void setMode(int i) {
    }

    public void setSatellite(boolean z) {
    }

    public void setTraffic(boolean z) {
    }

    public void updateFlow() {
    }

    public void updateLocation() {
    }

    public void updatePrivacy() {
    }

    public void setMapEventListener(OnMapEvent onMapEvent) {
        this._mapevt = onMapEvent;
    }

    public void setMarkImage(String str) {
        this._markImg = str;
    }

    public void setRotate(boolean z) {
        this._rotate = z;
    }

    public void onNaviClick() {
        if (Utils.canLocal(true) && isOPen(ConfigActivity.topActivity())) {
            UtilsDialog.showConfirm("lang.map.alert.navi_call", h1, h3);
        } else {
            showMissingPermissionDialog();
        }
    }

    public static final boolean isOPen(Context context) {
        LocationManager locationManager = (LocationManager) context.getSystemService("location");
        return locationManager.isProviderEnabled("gps") || locationManager.isProviderEnabled("network");
    }

    static void startAppSettings() {
        Intent intent = new Intent("android.settings.APPLICATION_DETAILS_SETTINGS");
        intent.setData(Uri.parse("package:" + MyApplication.getInstance().packName()));
        ConfigActivity.topActivity().startActivityForResult(intent, 11);
    }

    public static boolean lbsEnable(TreeNode treeNode) {
        String str = DataHelper.getcfg(treeNode, "config.devcfg.mod_LBS");
        TreeNode treeNodeNode = treeNode.node("lloc");
        long jCurrentTimeMillis = System.currentTimeMillis() / 1000;
        long j = treeNodeNode.getLong("tdt");
        long j2 = treeNodeNode.getLong("lbsdt");
        if (j <= 0 || jCurrentTimeMillis - j <= 900 || j2 <= j) {
            return false;
        }
        return str.equals("1");
    }
}
