package com.hyll.Cmd;

import android.content.res.Resources;
import com.alipay.sdk.m.m.a;
import com.hyll.Controller.ConfigActivity;
import com.hyll.Utils.DateTime;
import com.hyll.Utils.DbUtil;
import com.hyll.Utils.Distribute;
import com.hyll.Utils.HardwareUtils;
import com.hyll.Utils.Lang;
import com.hyll.Utils.MacUtil;
import com.hyll.Utils.MyApplication;
import com.hyll.Utils.MyDatabaseHelper;
import com.hyll.Utils.NumberUtils;
import com.hyll.Utils.SpUtil;
import com.hyll.Utils.TreeNode;
import com.hyll.Utils.UtilsApp;
import com.hyll.Utils.UtilsField;
import com.hyll.export.UtilsVar;
import com.lzy.okgo.cookie.SerializableCookie;
import org.w3c.dom.Element;

/* loaded from: classes2.dex */
public class CmdBuilder {
    public static Element _doc;
    public static int _retry;
    public static int _sequence;
    private static SpUtil _sp;
    public static TreeNode _tree;

    public static String getSms(String str, TreeNode treeNode) {
        return "";
    }

    public CmdBuilder(MyApplication myApplication) {
        _sp = SpUtil.getInstance();
    }

    public static String getHttp(String str, TreeNode treeNode) {
        TreeNode treeNode2 = new TreeNode();
        String str2 = DateTime.format("Ymd");
        String str3 = DateTime.format("his");
        String str4 = UtilsField.uid() + str3 + NumberUtils.format(_sequence % a.B, 4);
        treeNode2.clear();
        TreeNode treeNodeNode = treeNode2.node("sys_head");
        TreeNode treeNodeNode2 = treeNode2.node("app_head");
        TreeNode treeNodeNode3 = treeNode2.node("body");
        treeNodeNode.set("ver", "1.0");
        treeNodeNode.set("code", str);
        treeNodeNode.set("consumer_ssn", str4);
        treeNodeNode.set("trans_date", str2);
        treeNodeNode.set("trans_time", str3);
        treeNodeNode.set("chnl", "mobile");
        treeNodeNode.set("build_make", HardwareUtils.getBuildManufacturer());
        treeNodeNode.set("build_model", HardwareUtils.getBuildModel());
        treeNodeNode.set("build_release", HardwareUtils.getBuildRelease());
        treeNodeNode.set("distribute", Distribute.getDistribute());
        treeNodeNode.set("version", Distribute.getAppVersion());
        treeNodeNode2.set("lang", Distribute.getLanguage());
        treeNodeNode2.set("ssk", UtilsField.ssk());
        treeNodeNode2.set("tid", UtilsField.tid());
        treeNodeNode2.set("uid", UtilsField.uid());
        if (treeNode != null) {
            treeNodeNode3.replace(treeNode);
        }
        String json = treeNode2.toJson();
        String upperCase = MacUtil.hmac_sha1(UtilsField.txnkey(), json).toUpperCase();
        if (upperCase.length() == 40) {
            return json + upperCase;
        }
        return json + "FFFFFFFF";
    }

    public static String getTcp(String str, TreeNode treeNode) throws Resources.NotFoundException {
        String str2;
        String json;
        String upperCase;
        MyDatabaseHelper database = DbUtil.getDatabase();
        TreeNode treeNode2 = new TreeNode();
        TreeNode treeNodeCurdev = UtilsField.curdev();
        UtilsApp.gsAppCfg();
        String str3 = DateTime.format("Ymd");
        String str4 = DateTime.format("his");
        String strSsn = UtilsField.ssn();
        treeNode2.clear();
        TreeNode treeNodeNode = treeNode2.node("sys_head");
        TreeNode treeNodeNode2 = treeNode2.node("app_head");
        TreeNode treeNodeNode3 = treeNode2.node("body");
        treeNodeNode.set("ver", "1.0");
        treeNodeNode.set("code", str);
        treeNodeNode.set("consumer_ssn", strSsn);
        treeNodeNode.set("trans_date", str3);
        treeNodeNode.set("trans_time", str4);
        treeNodeNode.set("chnl", "android");
        treeNodeNode.set("build_make", HardwareUtils.getBuildManufacturer());
        treeNodeNode.set("build_model", HardwareUtils.getBuildModel());
        treeNodeNode.set("build_release", HardwareUtils.getBuildRelease());
        treeNodeNode.set("distribute", Distribute.getDistribute());
        treeNodeNode.set("aver", Distribute.getAppVersion());
        treeNodeNode.set("caver", database.getValue("sys.appuiver"));
        treeNodeNode.set("skin", UtilsVar.cfgSkin());
        treeNodeNode.set("csver", database.getValue("sys.appskinver"));
        treeNodeNode.set("lver", Lang.get("lang.version"));
        if (str.length() >= 6 && (str.startsWith("10001") || str.equals("100021") || str.startsWith("1020") || str.startsWith("1090"))) {
            String language = Lang.get("lang.sys.language.code");
            if (language.isEmpty()) {
                language = Distribute.getLanguage();
            }
            treeNodeNode2.set("lang", language);
            treeNodeNode2.set("ssk", UtilsField.ssk());
            treeNodeNode2.set("tid", UtilsField.tid());
            treeNodeNode2.set("uid", UtilsField.uid());
            treeNodeNode2.set("timezone", DateTime.timezone() + "");
            treeNodeNode2.set("ssk", "");
            treeNodeNode2.set("uid", "");
            if (treeNode != null) {
                treeNodeNode3.replace(treeNode);
            }
            json = treeNode2.toJson();
            upperCase = MacUtil.hmac_sha1("", json).toUpperCase();
        } else if (str.equals("880001")) {
            treeNodeNode2.set("lang", Distribute.getLanguage());
            treeNodeNode2.set("ssk", UtilsField.ssk());
            treeNodeNode2.set("tid", UtilsField.tid());
            treeNodeNode2.set("uid", UtilsField.uid());
            treeNodeNode2.set("timezone", DateTime.timezone() + "");
            treeNodeNode2.set("appcfg", UtilsApp.gsRuntime().get("config.appver"));
            treeNodeNode2.set("skin", UtilsApp.gsRuntime().get("config.skin"));
            if (treeNode != null) {
                treeNodeNode3.replace(treeNode);
            }
            json = treeNode2.toJson();
            upperCase = MacUtil.hmac_sha1("", json).toUpperCase();
        } else {
            if (!UtilsField.bleMode() && (UtilsField.ssk().isEmpty() || UtilsField.uid().isEmpty())) {
                UtilsField.load();
                if (UtilsField.ssk().isEmpty() || UtilsField.uid().isEmpty()) {
                    if (UtilsField.login() > 0) {
                        ConfigActivity.topActivity().checkLogin(false);
                    }
                    return "";
                }
            }
            treeNodeNode2.set("lang", Distribute.getLanguage());
            treeNodeNode2.set("ssk", UtilsField.ssk());
            if (!treeNode.has("tid")) {
                treeNode.set("tid", UtilsField.tid());
            }
            treeNodeNode2.set("uid", UtilsField.uid());
            treeNodeNode2.set("timezone", DateTime.timezone() + "");
            if (treeNodeCurdev != null) {
                if (str.length() >= 6) {
                    str2 = "appcfg";
                    if (str.substring(0, 3).equals("303") && treeNodeCurdev.get("srvauth").equals("1") && treeNodeCurdev.get("authkey").length() > 12 && !treeNodeCurdev.get(SerializableCookie.DOMAIN).isEmpty() && !treeNodeCurdev.get("ip").isEmpty() && treeNodeCurdev.getInt("portcmd") > 0) {
                        treeNodeNode2.set("ssk", treeNodeCurdev.get("authkey"));
                    }
                } else {
                    str2 = "appcfg";
                }
                treeNodeNode2.set("devcfg", treeNodeCurdev.get("cfgver"));
            } else {
                str2 = "appcfg";
            }
            treeNodeNode2.set(str2, UtilsApp.gsRuntime().get("config.appver"));
            treeNodeNode2.set("skin", UtilsApp.gsRuntime().get("config.skin"));
            if (treeNode != null) {
                treeNodeNode3.replace(treeNode);
            }
            json = treeNode2.toJson();
            upperCase = MacUtil.hmac_sha1(UtilsField.txnkey(), json).toUpperCase();
        }
        if (upperCase.length() == 40) {
            return json + upperCase.substring(0, 8);
        }
        return json + "FFFFFFFF";
    }
}
