package com.hyll.cyhy2.wxapi;

import com.hyll.Cmd.ActionMapNavi;
import com.hyll.Cmd.ActionMngCheckUpdate;
import com.hyll.Controller.ControllerHelper;
import com.hyll.Data.IData;
import com.hyll.Formatter.IFormatter;
import com.hyll.Utils.MyApplication;
import com.hyll.cyhy2.BuildConfig;
import com.hyll.map.GaodeMapImp;
import com.hyll.map.IMap;
import com.hyll.map.MapInitHelper;
import com.hyll.map.MapUtils;
import java.util.Map;
import java.util.TreeMap;

/* loaded from: classes2.dex */
public class AppApplication extends MyApplication {
    public static void initData(Map<String, IData> map) {
    }

    public static void initFormatter(Map<String, IFormatter> map) {
    }

    @Override // com.hyll.Utils.MyApplication
    public String distribute() {
        return "cyhy2";
    }

    @Override // com.hyll.Utils.MyApplication
    public void initViewCreateor(Map<String, Class> map) {
    }

    @Override // com.hyll.Utils.MyApplication
    public String packName() {
        return BuildConfig.APPLICATION_ID;
    }

    @Override // com.hyll.Utils.MyApplication
    public String wxappid() {
        return "wx4bec66fab77dc058";
    }

    public AppApplication() {
        MapUtils.regMap("gaode", new MapUtils.mapCreator() { // from class: com.hyll.cyhy2.wxapi.AppApplication.1
            @Override // com.hyll.map.MapUtils.mapCreator
            public IMap newObject() {
                return new GaodeMapImp();
            }
        });
    }

    @Override // com.hyll.Utils.MyApplication
    public void initAction(TreeMap<String, Class> treeMap) {
        treeMap.put("navi", ActionMapNavi.class);
        treeMap.put("updchk", ActionMngCheckUpdate.class);
    }

    @Override // com.hyll.Utils.MyApplication
    public void initController(TreeMap<String, ControllerHelper.CfgCreator> treeMap) {
        MapInitHelper.initController(treeMap);
    }
}
