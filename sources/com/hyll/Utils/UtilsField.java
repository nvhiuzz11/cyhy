package com.hyll.Utils;

import android.content.Context;
import android.os.Handler;
import android.os.Message;
import android.util.Log;
import androidx.collection.ArraySet;
import androidx.exifinterface.media.ExifInterface;
import com.hyll.Activity.MainActivity;
import com.hyll.Cmd.SendAction;
import com.hyll.Controller.ConfigActivity;
import com.hyll.Controller.ConfigController;
import com.hyll.Controller.ControllerHelper;
import com.hyll.Controller.UnLockController;
import com.hyll.Data.DataHelper;
import com.hyll.Formatter.FormatterTripTime;
import com.hyll.ble.BLESend;
import com.hyll.ble.BluetoothControl;
import com.hyll.cyhy2.R;
import com.hyll.export.NetStateChangeReceiver;
import com.hyll.export.UtilsVar;
import com.hyll.map.IMap;
import com.hyll.map.MapUtils;
import com.tencent.connect.common.Constants;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.ConcurrentModificationException;
import java.util.Iterator;
import java.util.Set;
import kotlinx.coroutines.DebugKt;
import org.altbeacon.beacon.BeaconManager;
import org.altbeacon.beacon.logging.LogManager;

/* loaded from: classes2.dex */
public class UtilsField {
    public static final char ACC_BIT = 1;
    public static final char AIR_BIT = ' ';
    public static final char BRK_BIT = 4;
    public static final char BRK_HAN = '\b';
    public static final char DBL_BIT = 4;
    public static final char DBR_BIT = 4;
    public static final char DFR_BIT = 128;
    public static final char DOR_BIT = '@';
    public static final char ENG_BIT = 2;
    public static final char FLS_BIT = 1;
    public static final char FUL_BIT = 2;
    public static final char GAC_BIT = 16;
    public static final char GAO_BIT = '\b';
    public static final char GP1_BIT = 16;
    public static final char GP2_BIT = ' ';
    public static final char GS1_BIT = '@';
    public static final char GS2_BIT = 128;
    public static final char LIG_BIT = 2;
    public static final char OSP_BIT = ' ';
    public static final int PASWD_MODE_NUMBER = 2;
    public static final int PASWD_MODE_PATTERN = 1;
    public static final char PWR_BIT = 1;
    public static final char RAM_BIT = 2;
    public static final char SOS_BIT = 4;
    public static final char TOW_BIT = '\b';
    public static final char TRK_BIT = 1;
    public static final char TSL_DOR_LB = 16;
    public static final char TSL_DOR_LF = '@';
    public static final char TSL_DOR_RB = '\b';
    public static final char TSL_DOR_RF = ' ';
    public static final int TST_ALERT1 = 4;
    public static final char TST_ALM_ACC = 16;
    public static final char TST_ALM_BAT = ' ';
    public static final char TST_ALM_BAT1 = '\b';
    public static final char TST_ALM_DOR = '\b';
    public static final char TST_ALM_FEN = 2;
    public static final char TST_ALM_FUL_OFF = 16;
    public static final char TST_ALM_SIM = ' ';
    public static final char TST_ALM_SPD = 1;
    public static final char TST_ALM_TOW = 4;
    public static final char TST_ALM_TPMS = '@';
    public static final char TST_ALM_VIB = 4;
    public static final char TST_BRK_FOT = 2;
    public static final char TST_BRK_HAN = 1;
    public static final char TST_CHARGE_0 = 2;
    public static final char TST_CHARGE_1 = 1;
    public static final char TST_DOR_FRN = ' ';
    public static final char TST_DOR_LB = 2;
    public static final char TST_DOR_LF = '\b';
    public static final char TST_DOR_RB = 1;
    public static final char TST_DOR_RF = 4;
    public static final char TST_DOR_TRK = 16;
    public static final int TST_GPS = 3;
    public static final char TST_GPS_CLS = '\b';
    public static final char TST_GPS_LOC = 2;
    public static final char TST_GPS_OPN = 4;
    public static final char TST_GPS_SIG1 = 16;
    public static final char TST_GPS_SIG2 = ' ';
    public static final char TST_GSM_SIG1 = '@';
    public static final char TST_GSM_SIG2 = 128;
    public static final char TST_KEY_IN = 128;
    public static final char TST_LIG_BIG = '@';
    public static final char TST_LIG_SML = 128;
    public static final char TST_LIG_TRL = '@';
    public static final char TST_LIG_TRR = 128;
    public static final char TST_SLIENT = 2;
    public static final int TST_STATUS0 = 0;
    public static final int TST_STATUS1 = 1;
    public static final int TST_STATUS2 = 2;
    public static final int TST_STATUS3 = 5;
    public static final int TST_STATUS4 = 6;
    public static final char TST_USED = 1;
    public static final char TST_VCL_ACC = '\b';
    public static final char TST_VCL_AIR = 4;
    public static final char TST_VCL_ANT = 128;
    public static final char TST_VCL_AUTOBOX = 1;
    public static final char TST_VCL_ENG = 16;
    public static final char TST_VCL_LOK = ' ';
    public static final char TST_VCL_OIL = 1;
    public static final char TST_VCL_ON1 = ' ';
    public static final char TST_VCL_REMOTE_START = 2;
    public static final char TST_VCL_REP = '@';
    public static final char TST_WND_LB = 2;
    public static final char TST_WND_LF = '\b';
    public static final char TST_WND_RB = 1;
    public static final char TST_WND_RF = 4;
    public static final char TST_WND_TOP = 16;
    public static final int UPDATE_STATUS = 2;
    public static final int UPDATE_TID = 1;
    public static final String gsAcct = "acct.file";
    public static final String gsCfg = "cfg.file";
    public static String gsCodeSuccessed = "000000";
    public static final String gsDevice = "dev.file";
    public static String gsFieldRet = null;
    public static final String gsRun = "run.file";
    public static final String gsRun_Ori = "run_ori.file";
    public static final String gsState = "state.file";
    public static long gsTxnSequence = ((long) Math.random()) % 100000;
    public static TreeNode _curdev = null;
    public static long gsLogin = 0;
    public static int gsLoad = 0;
    public static int gsBtOff = 0;
    public static int gsBackbround = 0;
    public static long gsCodeBack = 0;
    public static int appStatus = -1;
    static int gsTimeZone = 0;
    static TreeNode lstab = null;
    static String imie = "";

    public static void setAppSetting(String str) {
    }

    public static void checkAppStatus() {
        if (appStatus == -1) {
            loadFieldData();
        }
    }

    public static void loadFieldData() {
        LogManager.e("UtilsField", "checkAppStatus", new Object[0]);
        appStatus = 1;
        UtilsVar.load();
        UtilsBt.load();
        load();
        UtilsApp.gsRuntime().set("sys_field_load", "1");
    }

    public static void onSaveInstanceState() {
        save();
    }

    public static void onRestoreInstanceState() {
        loadFieldData();
    }

    public static void clear() {
        try {
            LogManager.e("UtilsField", "clear reset", new Object[0]);
            UtilsApp.gsRuntime().clear();
            UtilsApp.getDevices().clear();
            UtilsApp.getState().clear();
            UtilsApp.getCfg().clear();
            DbUtil.getInstance().setString("sys_cfg.run_ori.file", "{}");
            DbUtil.getInstance().setString("sys_cfg.run.file", "{}");
            DbUtil.getInstance().setString("sys_cfg.dev.file", "{}");
            DbUtil.getInstance().setString("sys_cfg.cfg.file", "{}");
            DbUtil.getInstance().setString("sys_cfg.state.file", "{}");
            DbUtil.getInstance().setPattern("");
            UtilsApp.gsRuntime().set("sys_field_load", "1");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static boolean save(final TreeNode treeNode, final String str) {
        MyApplication.postUpdate(new Runnable() { // from class: com.hyll.Utils.UtilsField.1
            @Override // java.lang.Runnable
            public void run() {
                try {
                    DbUtil.getInstance().setString("sys_cfg." + str, treeNode.toJson());
                } catch (NullPointerException e) {
                    e.printStackTrace();
                } catch (Exception e2) {
                    e2.printStackTrace();
                }
            }
        });
        return true;
    }

    public static void setUsrChild(TreeNode treeNode, TreeNode treeNode2, int i) {
        String str = treeNode.get("iid");
        if (str.isEmpty()) {
            return;
        }
        Iterator<String> it = treeNode2.enumerator(-1).iterator();
        boolean z = false;
        while (it.hasNext()) {
            TreeNode treeNodeNode = treeNode2.node(it.next());
            Iterator<String> it2 = it;
            if (!treeNodeNode.get("depend").equals(str) || treeNodeNode.get("iid").isEmpty() || treeNodeNode.get("iid").equals("0")) {
                it = it2;
            } else {
                TreeNode treeNodeNode2 = treeNode.node("items").node(treeNodeNode.get("iid"));
                treeNodeNode2.set("deep", i + "");
                treeNodeNode2.copy(treeNodeNode);
                treeNodeNode2.set("uinfo", treeNodeNode2.get("iname") + "(" + treeNodeNode2.get("sum") + "/" + treeNodeNode2.get("tot") + ")");
                if (treeNodeNode2.get("roleid").length() > 3) {
                    treeNodeNode2.set("uicon", treeNodeNode2.get("roleid").substring(0, 3));
                }
                setUsrChild(treeNodeNode2, treeNode2, i + 1);
                it = it2;
                z = true;
            }
        }
        if (i == 1) {
            treeNode.set("is_expend", "1");
            treeNode.set("uinfo", treeNode.get("iname") + "(" + treeNode.get("sum") + "/" + treeNode.get("tot") + ")");
        } else if (z) {
            treeNode.set("is_expend", "0");
        } else {
            treeNode.erase("is_expend");
        }
    }

    public static boolean saveacct() {
        MyApplication.postUpdate(new Runnable() { // from class: com.hyll.Utils.UtilsField.2
            @Override // java.lang.Runnable
            public void run() {
                UtilsField.save(UtilsApp.getAcct(), UtilsField.gsAcct);
            }
        });
        return true;
    }

    public static boolean save() {
        MyApplication.postUpdate(new Runnable() { // from class: com.hyll.Utils.UtilsField.3
            @Override // java.lang.Runnable
            public void run() {
                UtilsField.save(UtilsApp.getState(), UtilsField.gsState);
            }
        });
        return true;
    }

    public static boolean saveConfig() {
        MyApplication.postUpdate(new Runnable() { // from class: com.hyll.Utils.UtilsField.4
            @Override // java.lang.Runnable
            public void run() {
                UtilsField.save(UtilsApp.getCfg(), UtilsField.gsCfg);
            }
        });
        return true;
    }

    public static boolean saveDevs(final TreeNode treeNode) {
        MyApplication.postUpdate(new Runnable() { // from class: com.hyll.Utils.UtilsField.5
            @Override // java.lang.Runnable
            public void run() {
                TreeNode treeNode2 = treeNode;
                if (treeNode2 != null) {
                    UtilsField.save(treeNode2, UtilsField.gsDevice);
                } else {
                    UtilsField.save(UtilsField.devices(), UtilsField.gsDevice);
                }
            }
        });
        return true;
    }

    public static boolean saveDevs() {
        return saveDevs(devices());
    }

    public static boolean saveLogin() {
        MyApplication.postUpdate(new Runnable() { // from class: com.hyll.Utils.UtilsField.6
            @Override // java.lang.Runnable
            public void run() {
                TreeNode treeNodeGsRuntime = UtilsApp.gsRuntime();
                treeNodeGsRuntime.set("sys_field_load", "1");
                UtilsField.save(treeNodeGsRuntime, UtilsField.gsRun);
            }
        });
        return true;
    }

    public static boolean setRuntime(TreeNode treeNode) {
        TreeNode treeNodeGsRuntime = UtilsApp.gsRuntime();
        TreeNode cfg = UtilsApp.getCfg();
        treeNodeGsRuntime.set("sys_field_load", "1");
        if (treeNode != null) {
            treeNodeGsRuntime.replace(treeNode);
            init();
        }
        if (!save(treeNodeGsRuntime, gsRun_Ori)) {
            return false;
        }
        cfg.set("curuid", treeNodeGsRuntime.get("uid"));
        cfg.set("curiid", treeNodeGsRuntime.get("iid"));
        cfg.set("curiname", treeNodeGsRuntime.get("uname"));
        saveConfig();
        SpUtil.getInstance().setLogin(treeNodeGsRuntime);
        return true;
    }

    public static boolean saveRuntime() {
        return save(UtilsApp.gsRuntime(), gsRun);
    }

    public static boolean saveall() {
        return save();
    }

    public static boolean loadConfig() {
        try {
            TreeJson.parse(UtilsApp.getCfg(), DbUtil.getInstance().getString("sys_cfg.cfg.file"));
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public static boolean loadRuntime() {
        try {
            TreeJson.parse(UtilsApp.gsRuntime(), DbUtil.getInstance().getString("sys_cfg.run_ori.file"));
            TreeJson.parse(UtilsApp.gsRuntime(), DbUtil.getInstance().getString("sys_cfg.run.file"));
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public static boolean loadDevs() {
        try {
            TreeJson.parse(UtilsApp.getDevices(), DbUtil.getInstance().getString("sys_cfg.dev.file"));
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public static void load() {
        try {
            TreeJson.parse(UtilsApp.getCfg(), DbUtil.getInstance().getString("sys_cfg.cfg.file"));
        } catch (Exception e) {
            e.printStackTrace();
        }
        try {
            TreeJson.parse(devices(), DbUtil.getInstance().getString("sys_cfg.dev.file"));
        } catch (Exception e2) {
            e2.printStackTrace();
        }
        try {
            TreeJson.parse(UtilsApp.getState(), DbUtil.getInstance().getString("sys_cfg.state.file"));
        } catch (Exception e3) {
            e3.printStackTrace();
        }
        try {
            TreeJson.parse(UtilsApp.gsRuntime(), DbUtil.getInstance().getString("sys_cfg.run_ori.file"));
            TreeJson.parse(UtilsApp.gsRuntime(), DbUtil.getInstance().getString("sys_cfg.run.file"));
        } catch (Exception e4) {
            e4.printStackTrace();
        }
        try {
            TreeJson.parse(UtilsApp.getAcct(), DbUtil.getInstance().getString("sys_cfg.acct.file"));
        } catch (Exception e5) {
            e5.printStackTrace();
        }
        UtilsApp.gsRuntime().set("sys_field_load", "1");
        if (!uid().isEmpty() && curdev() == null) {
            setDefaultTid();
        }
        gsLoad = 1;
    }

    public static void regUpdate(ConfigController configController) {
        ControllerHelper.regUpdate(configController);
    }

    public static void unregUpdate(ConfigController configController) {
        ControllerHelper.unregUpdate(configController);
    }

    public static void sendUpdate(int i, TreeNode treeNode) {
        ControllerHelper.sendUpdate(i, treeNode);
    }

    public static void init() {
        if (UtilsApp.gsRuntime().get("app_cfg").isEmpty()) {
            TreeNode treeNodeGsRuntime = UtilsApp.gsRuntime();
            try {
                MyApplication.getInstance().getResources().getConfiguration().locale.getLanguage();
                DataHelper.set(UtilsApp.gsAppCfg().node("data.struct.config.setting.ctrlmode"), treeNodeGsRuntime, "0");
                DataHelper.set(UtilsApp.gsAppCfg().node("data.struct.config.setting.btvirbate"), treeNodeGsRuntime, "1");
                DataHelper.set(UtilsApp.gsAppCfg().node("data.struct.config.setting.btpkerate"), treeNodeGsRuntime, "100");
                DataHelper.set(UtilsApp.gsAppCfg().node("data.struct.config.setting.bleshakerate"), treeNodeGsRuntime, "100");
                DataHelper.set(UtilsApp.gsAppCfg().node("data.struct.config.setting.btble"), treeNodeGsRuntime, UtilsApp.gsAppCfg.get("application.config.btble", "1"));
                DataHelper.set(UtilsApp.gsAppCfg().node("data.struct.config.setting.btpke"), treeNodeGsRuntime, UtilsApp.gsAppCfg.get("application.config.btpke", "0"));
                DataHelper.set(UtilsApp.gsAppCfg().node("data.struct.config.setting.bleshake"), treeNodeGsRuntime, "0");
                DataHelper.set(UtilsApp.gsAppCfg().node("data.struct.config.setting.sound"), treeNodeGsRuntime, UtilsApp.gsAppCfg.get("application.config.sound", "1"));
                DataHelper.set(UtilsApp.gsAppCfg().node("data.struct.config.setting.sucnoti"), treeNodeGsRuntime, UtilsApp.gsAppCfg.get("application.config.sucnoti", "1"));
                DataHelper.set(UtilsApp.gsAppCfg().node("data.struct.config.setting.virbate"), treeNodeGsRuntime, UtilsApp.gsAppCfg.get("application.config.virbate", "1"));
                DataHelper.set(UtilsApp.gsAppCfg().node("data.struct.config.setting.pushnotify"), treeNodeGsRuntime, UtilsApp.gsAppCfg.get("application.config.pushnotify", "1"));
                DataHelper.set(UtilsApp.gsAppCfg().node("data.struct.config.setting.oprconfirm"), treeNodeGsRuntime, UtilsApp.gsAppCfg.get("application.config.oprconfirm", "0"));
                DataHelper.set(UtilsApp.gsAppCfg().node("data.struct.config.setting.pushsound"), treeNodeGsRuntime, UtilsApp.gsAppCfg.get("application.config.pushsound", "0"));
                DataHelper.set(UtilsApp.gsAppCfg().node("data.struct.config.setting.blebgforce"), treeNodeGsRuntime, UtilsApp.gsAppCfg.get("application.config.blebgforce", "0"));
                UtilsApp.gsRuntime().set("app_cfg", "1");
            } catch (Exception unused) {
            }
        }
    }

    public static int timezone() {
        if (gsTimeZone <= 0) {
            gsTimeZone = Calendar.getInstance().getTimeZone().getRawOffset();
        }
        return gsTimeZone;
    }

    public static TreeNode runtime() {
        TreeNode treeNodeGsRuntime = UtilsApp.gsRuntime();
        if ((treeNodeGsRuntime.get("uid").isEmpty() || treeNodeGsRuntime.get("ssk").isEmpty()) && !loadRuntime()) {
            MyApplication.getInstance().reStartApp();
        }
        return treeNodeGsRuntime;
    }

    public static TreeNode config() {
        TreeNode cfg = UtilsApp.getCfg();
        if (cfg.size() == 0 && !loadConfig()) {
            MyApplication.getInstance().reStartApp();
        }
        return cfg;
    }

    public static TreeNode devices() {
        TreeNode devices = UtilsApp.getDevices();
        if (devices.size() != 0 || login() < 0) {
            return devices;
        }
        if (!loadDevs()) {
            MyApplication.getInstance().reStartApp();
            return devices;
        }
        return UtilsApp.getDevices();
    }

    public static TreeNode modules() {
        return modules(tid());
    }

    public static TreeNode modules(String str) {
        TreeNode device = getDevice(str);
        if (device == null) {
            return UtilsApp.gsSwap().node("modules");
        }
        return device.node("modules");
    }

    public static TreeNode mapcurdev() {
        return getDevice(tid());
    }

    public static TreeNode curdev() {
        TreeNode device = getDevice(tid());
        if (device != null) {
            return device;
        }
        setDefaultTid();
        return getDevice(tid());
    }

    public static void setMac(String str) {
        TreeNode treeNodeCurdev = curdev();
        if (treeNodeCurdev == null) {
            return;
        }
        treeNodeCurdev.set("btmac", str);
        save();
    }

    public static String getMac() {
        TreeNode treeNodeCurdev = curdev();
        return treeNodeCurdev == null ? "" : treeNodeCurdev.get("btmac");
    }

    public static TreeNode role() {
        return UtilsApp.gsRuntime().node("role");
    }

    public static TreeNode getDevice(String str) {
        TreeNode treeNodeDevices = devices();
        if (!str.isEmpty() && treeNodeDevices != null) {
            try {
                Iterator<String> it = treeNodeDevices.enumerator(-1).iterator();
                while (it.hasNext()) {
                    TreeNode treeNodeNode = treeNodeDevices.node(it.next());
                    if (getTid(treeNodeNode).equals(str)) {
                        treeNodeNode.set("sys_dev", "1");
                        return treeNodeNode;
                    }
                }
            } catch (NullPointerException unused) {
            }
        }
        return null;
    }

    public static void checkDefaultTid() {
        if (curdev() == null) {
            Message message = new Message();
            message.arg2 = 4097;
            MyApplication.postMessage(message);
        }
    }

    public static void setDefaultTid() {
        String strTid = tid();
        TreeNode treeNodeDevices = devices();
        _curdev = null;
        if (treeNodeDevices != null) {
            Set<String> setEnumerator = treeNodeDevices.enumerator(-1);
            if (setEnumerator.size() == 0) {
                return;
            }
            Iterator<String> it = setEnumerator.iterator();
            boolean z = false;
            while (true) {
                if (!it.hasNext()) {
                    break;
                }
                String next = it.next();
                TreeNode treeNodeNode = treeNodeDevices.node(next);
                if (!treeNodeNode.get("tid").isEmpty()) {
                    if (strTid.isEmpty()) {
                        _curdev = treeNodeNode;
                        break;
                    }
                    TreeNode treeNodeNode2 = treeNodeDevices.node(next);
                    _curdev = treeNodeNode2;
                    if (getTid(treeNodeNode2).equals(strTid)) {
                        break;
                    } else {
                        _curdev = null;
                    }
                } else {
                    treeNodeDevices.erase(next);
                    z = true;
                }
            }
            if (z) {
                saveDevs();
            }
            if (_curdev == null) {
                UtilsApp.getCfg().set("tid", "");
                UtilsApp.getCfg().set("tname", "");
                SpUtil.getInstance().setSelDev(null);
                if (uid().isEmpty()) {
                    SendAction.login();
                }
            } else {
                if (bleMode()) {
                    UtilsApp.getCfg().set("tid", getTid(_curdev));
                    UtilsApp.getCfg().set("tname", getTName(_curdev));
                    UtilsApp.getCfg().set("mac", _curdev.get("mac"));
                    SpUtil.getInstance().setSelDev(_curdev);
                } else {
                    UtilsApp.getCfg().set("tid", getTid(_curdev));
                    UtilsApp.getCfg().set("tname", getTName(_curdev));
                    SpUtil.getInstance().setSelDev(_curdev);
                }
                if (getDevType(_curdev).startsWith("OFAS") && treeNodeDevices.size() > 1) {
                    String strTid2 = tid();
                    Iterator<String> it2 = treeNodeDevices.enumerator(-1).iterator();
                    while (true) {
                        if (!it2.hasNext()) {
                            break;
                        }
                        TreeNode treeNodeNode3 = treeNodeDevices.node(it2.next());
                        if (!treeNodeNode3.get("tid").isEmpty() && !strTid2.equals(getTName(treeNodeNode3))) {
                            _curdev = treeNodeNode3;
                            UtilsApp.getCfg().set("tid", getTid(_curdev));
                            UtilsApp.getCfg().set("tname", getTName(_curdev));
                            SpUtil.getInstance().setSelDev(_curdev);
                            break;
                        }
                    }
                }
                if (_curdev.get("tid").length() > 5) {
                    _curdev.set("dev_isd", "ISD-" + _curdev.get("tid").substring(_curdev.get("tid").length() - 5));
                }
            }
            saveConfig();
        }
    }

    public static void addModules(TreeNode treeNode) {
        TreeNode treeNodeCurdev = curdev();
        if (treeNodeCurdev == null) {
            return;
        }
        TreeNode treeNodeNode = treeNodeCurdev.node("modules");
        String str = treeNode.get("module_id");
        if (str.isEmpty()) {
            return;
        }
        treeNodeNode.node(str).copy(treeNode);
        saveDevs();
    }

    public static void removeModules(TreeNode treeNode) {
        TreeNode treeNodeCurdev = curdev();
        if (treeNodeCurdev == null) {
            return;
        }
        TreeNode treeNodeNode = treeNodeCurdev.node("modules");
        String str = treeNode.get("module_id");
        if (str.isEmpty() || !treeNodeNode.has(str)) {
            return;
        }
        treeNodeNode.erase(str);
        saveDevs();
    }

    public static void updateModules(String str, TreeNode treeNode) {
        ArrayList arrayList = new ArrayList();
        if (str.isEmpty()) {
            str = tid();
        }
        TreeNode device = getDevice(str);
        if (treeNode == null || device == null) {
            return;
        }
        TreeNode treeNodeNode = device.node("modules");
        Iterator<String> it = treeNode.enumerator(-14).iterator();
        while (it.hasNext()) {
            TreeNode treeNodeNode2 = treeNode.node(it.next());
            String str2 = treeNodeNode2.get("module_id");
            if (!str2.isEmpty()) {
                treeNodeNode.node(str2).copy(treeNodeNode2);
                arrayList.add(str2);
            }
        }
        for (String str3 : treeNodeNode.enumerator(-14)) {
            if (!arrayList.contains(str3)) {
                treeNodeNode.erase(str3);
            }
        }
        saveDevs();
    }

    public static void updateExpire(TreeNode treeNode) {
        TreeNode treeNodeDevices = devices();
        if (treeNodeDevices == null || treeNode == null) {
            return;
        }
        Iterator<String> it = treeNode.enumerator(-14).iterator();
        while (it.hasNext()) {
            TreeNode treeNodeNode = treeNode.node(it.next());
            String str = treeNodeNode.get("tid");
            Iterator<String> it2 = treeNodeDevices.enumerator(-14).iterator();
            while (true) {
                if (it2.hasNext()) {
                    TreeNode treeNodeNode2 = treeNodeDevices.node(it2.next());
                    if (treeNodeNode2.get("tid").equals(str)) {
                        treeNodeNode2.set("expire_date", treeNodeNode.get("expire_date"));
                        break;
                    }
                }
            }
        }
        saveDevs();
    }

    public static synchronized void copyDevs(TreeNode treeNode, TreeNode treeNode2) {
        if (treeNode == null || treeNode2 == null) {
            return;
        }
        Iterator<String> it = treeNode2.enumerator(-14).iterator();
        while (it.hasNext()) {
            TreeNode treeNodeNode = treeNode2.node(it.next());
            String tid = getTid(treeNodeNode);
            if (!tid.isEmpty()) {
                treeNode.node(tid).copy(treeNodeNode);
            }
        }
    }

    public static synchronized void removeDevs(TreeNode treeNode) {
        TreeNode treeNodeDevices = devices();
        if (treeNodeDevices != null && treeNode != null) {
            String str = treeNode.get("tid");
            if (str.isEmpty()) {
                return;
            }
            if (str.equals(tid()) && treeNodeDevices.size() == 1) {
                treeNodeDevices.erase(str);
                UtilsApp.getCfg().set("tid", "");
                UtilsApp.getCfg().set("tname", "");
                SpUtil.getInstance().setSelDev(null);
                saveDevs(treeNodeDevices);
                saveConfig();
                _curdev = null;
                BluetoothControl.disconnect();
                BLESend.setConnect(false);
            } else {
                treeNodeDevices.erase(str);
                setDefaultTid();
                saveDevs();
            }
        }
    }

    public static synchronized void addDev(TreeNode treeNode) {
        TreeNode treeNodeDevices = devices();
        if (treeNodeDevices != null && treeNode != null) {
            String str = treeNode.get("tid");
            if (str.isEmpty()) {
                return;
            }
            treeNodeDevices.node(str).copy(treeNode);
            saveDevs();
        }
    }

    public static synchronized void addDevs(TreeNode treeNode) {
        TreeNode treeNodeDevices = devices();
        if (treeNodeDevices != null && treeNode != null) {
            String str = treeNode.get("tid");
            if (str.isEmpty()) {
                return;
            }
            treeNodeDevices.node(str).copy(treeNode);
            saveDevs();
        }
    }

    public static void updateDevCalc() {
        TreeNode treeNodeNode = config().node("devsinf");
        TreeNode treeNodeDevices = devices();
        Iterator<String> it = treeNodeDevices.enumerator(-1).iterator();
        String strIid = iid();
        int i = 0;
        int i2 = 0;
        int i3 = 0;
        int i4 = 0;
        int i5 = 0;
        int i6 = 0;
        int i7 = 0;
        while (it.hasNext()) {
            TreeNode treeNodeNode2 = treeNodeDevices.node(it.next());
            if (treeNodeNode2.get("inst_id").equals(strIid)) {
                i7++;
            }
            i++;
            int i8 = treeNodeNode2.getInt("dev_status");
            if (i8 == 2) {
                i2++;
            } else if (i8 == 4) {
                i5++;
            } else if (i8 != 5) {
                i4++;
            } else {
                i3++;
            }
            if (treeNodeNode2.getFloat("battery") < 11.0f) {
                i6++;
            }
        }
        treeNodeNode.set("devcnt", i + "");
        treeNodeNode.set("rent", i2 + "");
        treeNodeNode.set("assign", i3 + "");
        treeNodeNode.set("idle", i4 + "");
        treeNodeNode.set("fault", i5 + "");
        treeNodeNode.set("lowbat", i6 + "");
        treeNodeNode.set("stock", i7 + "");
    }

    public static synchronized void updateDevST(TreeNode treeNode) {
        TreeNode treeNodeDevices = devices();
        new ArraySet();
        if (treeNodeDevices == null) {
            return;
        }
        Iterator<String> it = treeNode.enumerator(-14).iterator();
        while (it.hasNext()) {
            TreeNode treeNodeNode = treeNode.node(it.next());
            String tid = getTid(treeNodeNode);
            if (!tid.isEmpty() && treeNodeDevices.has(tid)) {
                TreeNode treeNodeNode2 = treeNodeDevices.node(tid).node("lloc");
                if (treeNodeNode2.get("bdt").isEmpty() || ((treeNodeNode2.getLong("bdt") / 1000) + 10) - treeNodeNode.getLong("sdt") <= 0) {
                    if (!tid.equals(tid()) || !BLESend.isValid()) {
                        Log.e("bsdt1", treeNode.get("tid") + ((treeNodeNode2.getLong("bdt") / 1000) - treeNodeNode.getLong("sdt")) + "aaasa");
                        treeNodeNode2.copy(treeNodeNode);
                        parseVstStatus(treeNodeNode2);
                    }
                }
            }
        }
    }

    public static synchronized void updateDevs(TreeNode treeNode) {
        TreeNode treeNodeDevices = devices();
        new TreeNode();
        ArraySet arraySet = new ArraySet();
        int size = treeNodeDevices.size();
        if (treeNode != null && treeNode.size() == 0) {
            TreeNode devices = UtilsApp.getDevices();
            devices.clear();
            save(devices, gsDevice);
            MainActivity._mainAct.updMain();
            return;
        }
        Iterator<String> it = treeNode.enumerator(-14).iterator();
        while (it.hasNext()) {
            TreeNode treeNodeNode = treeNode.node(it.next());
            String tid = getTid(treeNodeNode);
            if (!tid.isEmpty()) {
                TreeNode treeNodeNode2 = treeNodeDevices.node(tid);
                if (treeNodeNode2.has("modules") && !treeNodeNode.has("modules")) {
                    treeNodeNode.node("modules").replace(treeNodeNode2.node("modules"));
                }
                treeNodeNode2.copy(treeNodeNode);
                arraySet.add(tid);
            }
        }
        for (String str : treeNodeDevices.enumerator(-14)) {
            if (!arraySet.contains(str)) {
                treeNodeDevices.node(str).clear();
            }
        }
        String strTid = tid();
        if (strTid.isEmpty() || size == 0) {
            setDefaultTid();
        } else {
            updateSelDev(strTid);
        }
        treeNodeDevices.setType(34);
        saveDevs();
        updateDevCalc();
    }

    public static synchronized void updateDevList(TreeNode treeNode) {
        TreeNode treeNode2 = new TreeNode();
        TreeNode treeNodeDevices = devices();
        new TreeNode();
        tid();
        if (treeNodeDevices != null && treeNode != null) {
            treeNode2.replace(treeNodeDevices);
            treeNodeDevices.clear();
            treeNodeDevices.setType(34);
            Iterator<String> it = treeNode.enumerator(-14).iterator();
            while (it.hasNext()) {
                TreeNode treeNodeNode = treeNode.node(it.next());
                String tid = getTid(treeNodeNode);
                if (!tid.isEmpty()) {
                    TreeNode treeNodeNode2 = treeNodeDevices.node(tid);
                    treeNodeNode2.copy(treeNodeNode);
                    treeNodeNode2.set("sys_dev", "0");
                    TreeNode treeNodeNodeOri = treeNodeNode2.nodeOri("lloc");
                    treeNodeNodeOri.set("tid", getTid(treeNodeNode2));
                    treeNodeNode2.set("sys_dev", "1");
                    TreeNode treeNodeNode3 = treeNodeNode2.node("lloc");
                    treeNodeNode3.replace(treeNodeNodeOri);
                    parseStatus(treeNodeNode3);
                }
            }
            saveDevs();
            updateDevCalc();
        }
    }

    public static void updateSelDev(TreeNode treeNode) {
        if (treeNode == null) {
            setDefaultTid();
            return;
        }
        _curdev = treeNode;
        if (!treeNode.get("tid").equals(tid())) {
            LogManager.e("action", "bt updateSelDev", new Object[0]);
            BluetoothControl.disconnect();
            setBtOnline(tid(), false);
            MyApplication.getInstance().reinitBle();
        }
        UtilsApp.getCfg().set("tid", getTid(_curdev));
        UtilsApp.getCfg().set("tname", getTName(_curdev));
        SpUtil.getInstance().setSelDev(_curdev);
        saveConfig();
        updateOnline(treeNode.node("lloc"));
        sendUpdate(1, null);
    }

    public static void updateSelMac(String str) {
        updateSelDev(getDevice(str));
    }

    public static void updateSelDev(String str) {
        updateSelDev(getDevice(str));
    }

    public static synchronized void updateDevStatus(TreeNode treeNode) {
        String tid = getTid(treeNode);
        TreeNode device = getDevice(tid);
        if (device != null && !tid.isEmpty()) {
            TreeNode treeNodeNode = device.node("lloc");
            treeNodeNode.copy(treeNode);
            sendUpdate(2, treeNodeNode);
        }
    }

    public static float mainTabHeight(Context context, TreeNode treeNode) {
        if (treeNode == null) {
            treeNode = lstab;
            if (treeNode == null) {
                treeNode = UtilsApp.gsAppCfg().node("widget.root.tabbar");
            }
        } else {
            lstab = treeNode;
        }
        float f = treeNode.getInt("width");
        float f2 = treeNode.getInt("height");
        if (f == 0.0f) {
            float f3 = treeNode.getInt("tabheight");
            if (treeNode.has("ptabheight")) {
                return (MainActivity._width / 750.0f) * treeNode.getInt("ptabheight");
            }
            if (f3 == 0.0f) {
                if (treeNode.get("tabheight").equals("0")) {
                    return 0.0f;
                }
                return context.getResources().getDimension(R.dimen.fragment_title_head) + 2.0f;
            }
            return DensityUtil.dip2px(context, f3) + 2;
        }
        float f4 = (MainActivity._width / f) * f2;
        return treeNode.get("align").equals("top") ? f4 + MainActivity._sttop : f4;
    }

    /* JADX WARN: Removed duplicated region for block: B:54:0x010e  */
    /* JADX WARN: Removed duplicated region for block: B:55:0x0142  */
    /* JADX WARN: Removed duplicated region for block: B:58:0x014b  */
    /* JADX WARN: Removed duplicated region for block: B:59:0x0152  */
    /* JADX WARN: Removed duplicated region for block: B:83:0x01c2  */
    /* JADX WARN: Removed duplicated region for block: B:86:0x01fa  */
    /* JADX WARN: Removed duplicated region for block: B:87:0x01fc  */
    /* JADX WARN: Removed duplicated region for block: B:91:0x0207  */
    /* JADX WARN: Removed duplicated region for block: B:94:0x0279  */
    /* JADX WARN: Removed duplicated region for block: B:95:0x027d  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public static void parseAir(java.lang.String r19) {
        /*
            Method dump skipped, instructions count: 676
            To view this dump change 'Code comments level' option to 'DEBUG'
        */
        throw new UnsupportedOperationException("Method not decompiled: com.hyll.Utils.UtilsField.parseAir(java.lang.String):void");
    }

    public static String getDevImg(TreeNode treeNode) throws NumberFormatException {
        int i;
        if (treeNode.get("lloc.devst").isEmpty()) {
            updateOnline(treeNode.node("lloc"));
        }
        String str = treeNode.get("dicon");
        String str2 = treeNode.get("lloc.devst");
        if (str.isEmpty() || str.equals("0")) {
            str = "1";
        }
        try {
            i = Integer.parseInt(str);
        } catch (Exception unused) {
            i = 1;
        }
        if (str2.equals(Constants.VIA_SHARE_TYPE_MINI_PROGRAM)) {
            str2 = "0";
        }
        return (i <= 25 ? i : 1) + "_" + str2;
    }

    public static String getVeclColor(TreeNode treeNode) {
        if (treeNode.get("lloc.devst").isEmpty()) {
            updateOnline(treeNode.node("lloc"));
        }
        int i = treeNode.getInt("lloc.devst");
        String str = "gray";
        if (i != 0) {
            if (i == 1) {
                str = "green";
            } else if (i == 2) {
                str = "blue";
            }
        }
        return ((i == 1 || i == 2) && IMap.lbsEnable(treeNode)) ? "orange" : str;
    }

    public static void parseTDStatus(TreeNode treeNode) {
        String str = treeNode.get("st");
        if (str.isEmpty()) {
            return;
        }
        char[] cArrDecodeHex = Hex.decodeHex(str.toCharArray());
        char c = cArrDecodeHex[3];
        if ((c & 1) > 0) {
            if (UtilsApp.gsAppCfg().get("application.settings.device.eng.volt").isEmpty() || getStVolt(treeNode) >= UtilsApp.gsAppCfg().getFloat("application.settings.device.eng.volt")) {
                treeNode.set("eng", "1");
                treeNode.set("acc", "1");
            } else {
                treeNode.set("eng", "0");
                treeNode.set("acc", "0");
            }
        } else {
            treeNode.set("eng", "0");
            treeNode.set("acc", "0");
        }
        treeNode.set("bat_charge", (c & 128) > 0 ? "1" : "0");
        treeNode.set("brkst", (c & 4) > 0 ? "1" : "0");
        int i = c & ' ';
        treeNode.set("airst", i > 0 ? "1" : "0");
        int i2 = c & '@';
        treeNode.set("dorst", i2 > 0 ? "1" : "0");
        treeNode.set("dor_lf", i2 > 0 ? "1" : "0");
        treeNode.set("dor_lb", (c & 16) > 0 ? "1" : "0");
        treeNode.set("dor_rf", i > 0 ? "1" : "0");
        treeNode.set("dor_rb", (c & '\b') > 0 ? "1" : "0");
        treeNode.set("wnd_lf", "0");
        treeNode.set("wnd_lb", "0");
        treeNode.set("wnd_rf", "0");
        treeNode.set("wnd_rb", "0");
        treeNode.set("key_trust", (cArrDecodeHex[2] & '@') > 0 ? "1" : "0");
        char c2 = cArrDecodeHex[1];
        treeNode.set("gpsst", (((c2 & 16) > 0 ? 1 : 0) + ((c2 & ' ') > 0 ? 2 : 0) + 1) + "");
        treeNode.set("gsmst", (((c2 & '@') > 0 ? 1 : 0) + ((c2 & 128) > 0 ? 2 : 0) + 1) + "");
        char c3 = cArrDecodeHex[0];
        treeNode.set("trunk", (c3 & 1) > 0 ? "1" : "0");
        treeNode.set("lig_big", (c3 & 2) > 0 ? "1" : "0");
        treeNode.set("vcl_slient", (c3 & 4) > 0 ? "1" : "0");
        int i3 = (c3 >> 4) & 15;
        treeNode.set("anti", i3 + "");
        if (i3 == 2) {
            treeNode.set("lockst", "1");
            treeNode.set("vcl_ant", "1");
        } else {
            treeNode.set("lockst", "0");
            treeNode.set("vcl_ant", "0");
        }
        formatState(treeNode);
    }

    public static void parseStatus(TreeNode treeNode) {
        treeNode.get("st");
        TreeNode device = getDevice(treeNode.get("tid"));
        if (device != null) {
            device.get("dtype").length();
            if (treeNode.get("vst").isEmpty()) {
                return;
            }
            parseVstStatus(treeNode);
        }
    }

    public static void updateOnline(TreeNode treeNode) {
        TreeNode device = getDevice(treeNode.get("tid"));
        if (device == null) {
            return;
        }
        String str = device.get("dtype");
        long jCurrentTimeMillis = System.currentTimeMillis() / 1000;
        treeNode.set("fmvolt", getStVoltStr(treeNode));
        treeNode.set("fmtmp", getStTempStr(treeNode));
        if (str.startsWith("OF")) {
            treeNode.set("gsmol", "0");
        } else if (getStGsmOnline(treeNode) > 0) {
            treeNode.set("gsmol", "1");
        } else {
            treeNode.set("gsmol", "0");
            treeNode.set("gsmst", "0");
        }
        if (getStGpsOnline(treeNode) > 0) {
            treeNode.set("gpsol", "1");
        } else {
            treeNode.set("gpsol", "0");
        }
        if (!treeNode.get("gsmol").equals("1") || (treeNode.getLong("sdt") <= 0 && treeNode.getLong("tdt") <= 0)) {
            if (treeNode.getLong("sdt") > 0 || treeNode.getLong("tdt") > 0) {
                treeNode.set("devst", "0");
                long j = treeNode.getLong("sdt");
                if (j <= 0) {
                    j = treeNode.getLong("tdt");
                }
                long jCurrentTimeMillis2 = (System.currentTimeMillis() - j) / 1000;
                if (jCurrentTimeMillis2 < DateTime.secOfHour) {
                    treeNode.set("devst_info", (jCurrentTimeMillis2 / 60) + Lang.get("lang.common.unit.minute"));
                } else if (jCurrentTimeMillis2 < DateTime.secOfDay) {
                    treeNode.set("devst_info", ((jCurrentTimeMillis2 / 60) / 60) + Lang.get("lang.common.unit.houe"));
                } else {
                    long j2 = ((jCurrentTimeMillis2 / 60) / 60) / 24;
                    if (j2 < 730) {
                        treeNode.set("devst_info", j2 + Lang.get("lang.common.unit.day"));
                    }
                }
            } else {
                treeNode.set("devst", Constants.VIA_SHARE_TYPE_MINI_PROGRAM);
                treeNode.set("devst_info", "");
            }
        } else if (device != null && device.getLong("expire_date") < jCurrentTimeMillis && device.getLong("expire_date") > 0) {
            treeNode.set("devst", "5");
        } else if (treeNode.get("info_alert").equals("1")) {
            treeNode.set("devst", Constants.VIA_TO_TYPE_QZONE);
        } else if (treeNode.get("eng").equals("1")) {
            treeNode.set("devst", "2");
            if (treeNode.getInt("speed") > 0) {
                treeNode.set("devst_info", treeNode.get("speed") + Lang.get("lang.common.unit.hkm"));
            }
        } else {
            treeNode.set("devst", "1");
            treeNode.set("devst_info", "");
        }
        if (!treeNode.get("carst").isEmpty()) {
            String str2 = treeNode.get("carst");
            if (!treeNode.get("devst").equals("0")) {
                if (str2.equals("1")) {
                    treeNode.set("devst", "asd1");
                } else if (str2.equals("2")) {
                    treeNode.set("devst", "asd2");
                } else if (str2.equals("3")) {
                    treeNode.set("devst", "asd3");
                } else if (str2.equals(Constants.VIA_TO_TYPE_QZONE)) {
                    treeNode.set("devst", "asd4");
                } else if (str2.equals("5")) {
                    treeNode.set("devst", "asd5");
                }
            }
        }
        setBTSt(treeNode);
        getStVolt(treeNode);
    }

    public static void parseVstStatus(TreeNode treeNode) {
        String str;
        String str2;
        String str3;
        String str4 = treeNode.get("vst");
        treeNode.get("tpms_num");
        if (str4.isEmpty() || str4.length() < 16) {
            updateOnline(treeNode);
            return;
        }
        TreeNode device = getDevice(treeNode.get("tid"));
        if (device != null) {
            String str5 = device.get("dtype");
            if (str5.length() < 5) {
                str5 = "00000";
            }
            int i = treeNode.getInt("power");
            if (i > 90) {
                treeNode.set("power_lev", "100");
            } else if (i > 80) {
                treeNode.set("power_lev", "90");
            } else if (i > 70) {
                treeNode.set("power_lev", "80");
            } else if (i > 60) {
                treeNode.set("power_lev", "70");
            } else if (i > 50) {
                treeNode.set("power_lev", "60");
            } else if (i > 40) {
                treeNode.set("power_lev", "50");
            } else if (i > 30) {
                treeNode.set("power_lev", "40");
            } else if (i > 20) {
                treeNode.set("power_lev", "30");
            } else if (i > 10) {
                treeNode.set("power_lev", "20");
            } else if (i > 0) {
                treeNode.set("power_lev", Constants.VIA_REPORT_TYPE_SHARE_TO_QQ);
            } else {
                treeNode.set("power_lev", "0");
            }
            if (str5.substring(0, 2).equals("CY") || str5.substring(2, 4).equals("CY")) {
                parseVstStatusCy(treeNode);
                return;
            }
            if (treeNode.get("start_timeout").isEmpty()) {
                treeNode.set("start_timeout", "0");
            }
            if (treeNode.getInt("obd.fcount") > 0 && treeNode.node("obd.fault").size() > 0) {
                treeNode.set("obd.fengine", "1");
            } else {
                treeNode.set("obd.fengine", "0");
            }
            if (treeNode.getInt("tpms_num") == 4 && treeNode.get("tpms_fld").length() == 24) {
                char[] cArrDecodeHex = Hex.decodeHex(treeNode.get("tpms_fld").toCharArray());
                if (cArrDecodeHex[0] != 255) {
                    treeNode.set("tpms_rb_p", (cArrDecodeHex[0] / '\n') + "");
                }
                if (cArrDecodeHex[1] != 255) {
                    treeNode.set("tpms_rb_v", (cArrDecodeHex[1] / '\n') + "");
                }
                if (cArrDecodeHex[2] != 255) {
                    treeNode.set("tpms_rb_t", (cArrDecodeHex[2] / 1) + "");
                }
                if (cArrDecodeHex[3] != 255) {
                    treeNode.set("tpms_lb_p", (cArrDecodeHex[3] / '\n') + "");
                }
                if (cArrDecodeHex[4] != 255) {
                    treeNode.set("tpms_lb_v", (cArrDecodeHex[4] / '\n') + "");
                }
                if (cArrDecodeHex[5] != 255) {
                    treeNode.set("tpms_lb_t", (cArrDecodeHex[5] / 1) + "");
                }
                if (cArrDecodeHex[6] != 255) {
                    treeNode.set("tpms_rf_p", (cArrDecodeHex[6] / '\n') + "");
                }
                if (cArrDecodeHex[7] != 255) {
                    treeNode.set("tpms_rf_v", (cArrDecodeHex[7] / '\n') + "");
                }
                if (cArrDecodeHex[8] != 255) {
                    treeNode.set("tpms_rf_t", (cArrDecodeHex[8] / 1) + "");
                }
                if (cArrDecodeHex[9] != 255) {
                    treeNode.set("tpms_lf_p", (cArrDecodeHex[9] / '\n') + "");
                }
                if (cArrDecodeHex[10] != 255) {
                    treeNode.set("tpms_lf_v", (cArrDecodeHex[10] / '\n') + "");
                }
                if (cArrDecodeHex[11] != 255) {
                    treeNode.set("tpms_lf_t", (cArrDecodeHex[11] / 1) + "");
                }
            }
            char[] cArrDecodeHex2 = Hex.decodeHex(str4.toCharArray());
            if (DataHelper.getcfg("role.devrole.303623").equals("0")) {
                char c = cArrDecodeHex2[0];
                treeNode.set("dor_lf", (c & '\b') > 0 ? "1" : "0");
                treeNode.set("dor_lb", (c & 2) > 0 ? "1" : "0");
                treeNode.set("dor_rf", (c & 4) > 0 ? "1" : "0");
                treeNode.set("dor_rb", (c & 1) > 0 ? "1" : "0");
                treeNode.set("trunk", (c & 16) > 0 ? "1" : "0");
                treeNode.set("dor_frn", (c & ' ') > 0 ? "1" : "0");
                treeNode.set("lig_big", (c & '@') > 0 ? "1" : "0");
                treeNode.set("lig_sml", (c & 128) > 0 ? "1" : "0");
                if ((c & 15) > 0) {
                    treeNode.set("dorst", "1");
                } else {
                    treeNode.set("dorst", "0");
                }
                char c2 = cArrDecodeHex2[1];
                if ((c2 & 15) > 0) {
                    treeNode.set("wndst", "1");
                } else {
                    treeNode.set("wndst", "0");
                }
                treeNode.set("wnd_lf", (c2 & '\b') > 0 ? "1" : "0");
                treeNode.set("wnd_lb", (c2 & 2) > 0 ? "1" : "0");
                treeNode.set("wnd_rf", (c2 & 4) > 0 ? "1" : "0");
                treeNode.set("wnd_rb", (c2 & 1) > 0 ? "1" : "0");
                treeNode.set("wnd_top", (c2 & 16) > 0 ? "1" : "0");
                treeNode.set("on1", (c2 & ' ') > 0 ? "1" : "0");
                treeNode.set("key_in", (c2 & 128) > 0 ? "1" : "0");
            } else {
                char c3 = cArrDecodeHex2[0];
                treeNode.set("dor_rf", (c3 & '\b') > 0 ? "1" : "0");
                treeNode.set("dor_rb", (c3 & 1) > 0 ? "1" : "0");
                treeNode.set("dor_lf", (c3 & 4) > 0 ? "1" : "0");
                treeNode.set("dor_lb", (c3 & 2) > 0 ? "1" : "0");
                treeNode.set("trunk", (c3 & 16) > 0 ? "1" : "0");
                treeNode.set("dor_frn", (c3 & ' ') > 0 ? "1" : "0");
                treeNode.set("lig_big", (c3 & '@') > 0 ? "1" : "0");
                treeNode.set("lig_sml", (c3 & 128) > 0 ? "1" : "0");
                if ((c3 & 15) > 0) {
                    treeNode.set("dorst", "1");
                } else {
                    treeNode.set("dorst", "0");
                }
                char c4 = cArrDecodeHex2[1];
                if ((c4 & 15) > 0) {
                    treeNode.set("wndst", "1");
                } else {
                    treeNode.set("wndst", "0");
                }
                treeNode.set("wnd_rf", (c4 & '\b') > 0 ? "1" : "0");
                treeNode.set("wnd_rb", (c4 & 1) > 0 ? "1" : "0");
                treeNode.set("wnd_lf", (c4 & 4) > 0 ? "1" : "0");
                treeNode.set("wnd_lb", (c4 & 2) > 0 ? "1" : "0");
                treeNode.set("wnd_top", (c4 & 16) > 0 ? "1" : "0");
                treeNode.set("on1", (c4 & ' ') > 0 ? "1" : "0");
                treeNode.set("key_in", (c4 & 128) > 0 ? "1" : "0");
            }
            char c5 = cArrDecodeHex2[2];
            int i2 = c5 & 1;
            treeNode.set("brk_han", i2 > 0 ? "1" : "0");
            treeNode.set("oil", i2 > 0 ? "1" : "0");
            int i3 = c5 & 2;
            treeNode.set("brk_fot", i3 > 0 ? "1" : "0");
            treeNode.set("vcl_slient", i3 > 0 ? "1" : "0");
            treeNode.set("vcl_air", (c5 & 4) > 0 ? "1" : "0");
            int i4 = c5 & '\b';
            treeNode.set("acc", i4 > 0 ? "1" : "0");
            int i5 = c5 & ' ';
            treeNode.set("lockst", i5 > 0 ? "1" : "0");
            treeNode.set("vcl_rep", (c5 & '@') > 0 ? "1" : "0");
            int i6 = c5 & 128;
            treeNode.set("vcl_ant", i6 > 0 ? "1" : "0");
            treeNode.set("key_trust", i6 > 0 ? "1" : "0");
            if (str5.startsWith("AS") || str5.startsWith("OFAS")) {
                int i7 = i4 > 0 ? 1 : 0;
                if ((c5 & 16) > 0) {
                    i7 += 2;
                }
                if (i5 > 0) {
                    i7 += 4;
                }
                treeNode.set("carst", i7 + "");
            }
            int i8 = c5 & 16;
            if (i8 > 0) {
                if (UtilsApp.gsAppCfg().get("application.settings.device.eng.volt").isEmpty() || getStVolt(treeNode) >= UtilsApp.gsAppCfg().getFloat("application.settings.device.eng.volt")) {
                    treeNode.set("eng", "1");
                } else {
                    treeNode.set("eng", "0");
                }
            } else {
                treeNode.set("eng", "0");
            }
            if (treeNode.get("vcl_air").equals("1") && treeNode.get("eng").equals("0")) {
                treeNode.set("vcl_air", "0");
            }
            if (treeNode.get("tid").length() == 8 && treeNode.get("tid").substring(0, 3).equals("600")) {
                treeNode.set("vcl_air", "1");
            }
            Log.i("lzhvst", treeNode.get("tid") + " st:" + str4 + " eng : " + (i8 > 0 ? "1" : "0"));
            if (treeNode.get("tid").equals("62210076")) {
                str4.equals("000020B000000000");
            }
            device.set("privacy", DataHelper.getcfg(device, "config.devcfg.privacy"));
            char c6 = cArrDecodeHex2[5];
            treeNode.set("bat_charge", (c6 & 1) > 0 ? "1" : "0");
            treeNode.set("bat_chg_0", (c6 & 2) > 0 ? "1" : "0");
            char c7 = cArrDecodeHex2[3];
            treeNode.set("gps_loc", (c7 & 2) > 0 ? "1" : "0");
            treeNode.set("gps_opn", (c7 & 4) > 0 ? "1" : "0");
            treeNode.set("gps_cls", (c7 & '\b') > 0 ? "1" : "0");
            treeNode.set("gpsst", (((c7 & 16) > 0 ? 1 : 0) + ((c7 & ' ') > 0 ? 2 : 0) + 1) + "");
            treeNode.set("gsmst", (((c7 & '@') > 0 ? 1 : 0) + ((c7 & 128) > 0 ? 2 : 0) + 1) + "");
            char c8 = cArrDecodeHex2[4];
            treeNode.set("alm_bat", (c8 & ' ') > 0 ? "1" : "0");
            treeNode.set("alm_tmps", (c8 & '@') > 0 ? "1" : "0");
            char c9 = cArrDecodeHex2[6];
            treeNode.set(DebugKt.DEBUG_PROPERTY_VALUE_AUTO, (c9 & 1) > 0 ? "1" : "0");
            if (!((c9 & 255) > 0)) {
                device.set("has_alert", "0");
                device.set("info_alert", "0");
            } else {
                device.set("has_alert", "1");
            }
            formatState(treeNode);
            if (ConfigActivity.topActivity() != null && treeNode.get("vcl_rep").equals("1") && !UtilsApp.gsAppCfg().get("application.alert.vcl_rep").equals("0")) {
                ConfigActivity.topActivity().showTips(Lang.get("lang.device.tooltip.repair"), (Handler) null, 3000);
            }
            long jCurrentTimeMillis = System.currentTimeMillis() / 1000;
            if (treeNode.get("gsmol").equals("1")) {
                if (treeNode.get("eng").equals("1")) {
                    if (treeNode.getInt("rdt") > 0) {
                        long j = (int) (jCurrentTimeMillis - treeNode.getInt("rdt"));
                        treeNode.set("runtime", String.format("%02d:%02d", Integer.valueOf((int) (j / 60)), Long.valueOf(j % 60)));
                    } else {
                        treeNode.set("runtime", "00:00");
                    }
                    treeNode.set("idletime", "00:00");
                } else {
                    if (treeNode.getInt("idt") > 0) {
                        long j2 = (int) (jCurrentTimeMillis - treeNode.getInt("idt"));
                        treeNode.set("idletime", String.format("%02d:%02d", Integer.valueOf((int) (j2 / 60)), Long.valueOf(j2 % 60)));
                    } else {
                        treeNode.set("idletime", "00:00");
                    }
                    treeNode.set("runtime", "00:00");
                }
            } else if (!str5.startsWith("OF")) {
                treeNode.set("idletime", "00:00");
                treeNode.set("runtime", "00:00");
                treeNode.set("gsmst", "0");
            }
            updateOnline(treeNode);
            TreeNode treeNodeCurdev = curdev();
            if (treeNode.get("gsmol").equals("1") || treeNodeCurdev.get("btol").equals("1")) {
                treeNode.set("stol", "1");
            } else {
                treeNode.set("stol", "0");
            }
            String str6 = ("电压:" + treeNode.get("fmvolt") + ExifInterface.GPS_MEASUREMENT_INTERRUPTED) + ",状态:";
            if (treeNode.get("alm_bat").equals("1")) {
                str = str6 + "主电断开";
            } else {
                str = str6 + "主电连接";
            }
            if (!UtilsApp.gsAppCfg().get("application.track.skip_devst").equals("1")) {
                if (treeNode.get("eng").equals("1")) {
                    str2 = str + ",ACC开";
                } else {
                    str2 = str + ",ACC关";
                }
                if (treeNode.get("oil").equals("1")) {
                    str3 = str2 + ",油路断开";
                } else {
                    str3 = str2 + ",油路正常";
                }
                if (treeNode.get("lockst").equals("1")) {
                    str = str3 + ",设防";
                } else {
                    str = str3 + ",撤防";
                }
            }
            treeNode.set("detl", str);
        }
    }

    public static void formatState(TreeNode treeNode) {
        String str;
        long jCurrentTimeMillis = System.currentTimeMillis() / 1000;
        if (treeNode.get("gsmol").equals("1")) {
            if (treeNode.get("eng").equals("1")) {
                if (treeNode.getInt("rdt") > 0) {
                    str = "(" + Lang.get("lang.device.dict.devst.eng2") + FormatterTripTime.format(treeNode.getLong("sdt") - treeNode.getLong("rdt")) + ")";
                } else {
                    str = "(" + Lang.get("lang.device.dict.devst.eng4") + ")";
                }
            } else if (treeNode.getInt("idt") > 0) {
                str = ("(" + Lang.get("lang.device.dict.devst.eng1")) + FormatterTripTime.format(treeNode.getLong("sdt") - treeNode.getLong("idt")) + ")";
            } else {
                str = "" + Lang.get("lang.device.dict.devst.eng1");
            }
        } else if (jCurrentTimeMillis - treeNode.getLong("sdt") > 0 && treeNode.getLong("sdt") > 100000000) {
            str = ("(" + Lang.get("lang.device.dict.devst.eng0")) + FormatterTripTime.format(jCurrentTimeMillis - treeNode.getLong("sdt")) + ")";
        } else {
            str = "" + Lang.get("lang.device.dict.devst.eng5");
        }
        String str2 = (str + " " + Lang.get("lang.device.dict.devst.lock" + treeNode.get("lockst"))) + " " + Lang.get("lang.device.dict.devst.dor" + treeNode.get("dorst"));
        if (!treeNode.get("gsmst").equals("0")) {
            str2 = str2 + " " + Lang.get("lang.device.dict.devst.gsmst" + treeNode.get("gsmst"));
        }
        treeNode.set("state", str2);
    }

    public static void parseVstStatusCy(TreeNode treeNode) {
        String str = treeNode.get("vst");
        treeNode.get("tpms_num");
        if (str.isEmpty() || str.length() < 16) {
            return;
        }
        char[] cArrDecodeHex = Hex.decodeHex(str.toCharArray());
        if (str.equals("0000000000000000")) {
            return;
        }
        char c = cArrDecodeHex[0];
        treeNode.set("dor_rb", (c & '\b') > 0 ? "1" : "0");
        treeNode.set("dor_lb", (c & 2) > 0 ? "1" : "0");
        treeNode.set("dor_rf", (c & 4) > 0 ? "1" : "0");
        treeNode.set("dor_lf", (c & 1) > 0 ? "1" : "0");
        treeNode.set("trunk", (c & 16) > 0 ? "1" : "0");
        treeNode.set("dor_frn", (c & ' ') > 0 ? "1" : "0");
        treeNode.set("lig_big", (c & '@') > 0 ? "1" : "0");
        treeNode.set("lig_sml", (c & 128) > 0 ? "1" : "0");
        if ((c & 15) > 0) {
            treeNode.set("dorst", "1");
        } else {
            treeNode.set("dorst", "0");
        }
        char c2 = cArrDecodeHex[1];
        if ((c2 & 31) > 0) {
            treeNode.set("wndst", "1");
        } else {
            treeNode.set("wndst", "0");
        }
        treeNode.set("wnd_rb", (c2 & '\b') > 0 ? "1" : "0");
        treeNode.set("wnd_lb", (c2 & 2) > 0 ? "1" : "0");
        treeNode.set("wnd_rf", (c2 & 4) > 0 ? "1" : "0");
        treeNode.set("wnd_lf", (c2 & 1) > 0 ? "1" : "0");
        treeNode.set("wnd_top", (c2 & 16) > 0 ? "1" : "0");
        treeNode.set("lig_trl", (c2 & '@') > 0 ? "1" : "0");
        treeNode.set("lig_trr", (c2 & 128) > 0 ? "1" : "0");
        char c3 = cArrDecodeHex[2];
        treeNode.set("brk_han", (c3 & 1) > 0 ? "1" : "0");
        treeNode.set("brk_fot", (c3 & 2) > 0 ? "1" : "0");
        treeNode.set("vcl_air", (c3 & 4) > 0 ? "1" : "0");
        treeNode.set("acc", (c3 & '\b') > 0 ? "1" : "0");
        int i = c3 & 16;
        treeNode.set("eng", i > 0 ? "1" : "0");
        treeNode.set("lockst", (c3 & ' ') > 0 ? "0" : "1");
        treeNode.set("vcl_rep", (c3 & '@') > 0 ? "1" : "0");
        if (treeNode.get("vcl_air").equals("1") && treeNode.get("eng").equals("0")) {
            treeNode.set("vcl_air", "0");
        }
        Log.i("lzhvst", treeNode.get("tid") + str + "eng : " + (i > 0 ? "1" : "0"));
        char c4 = cArrDecodeHex[3];
        treeNode.set("gps_loc", (c4 & 2) > 0 ? "1" : "0");
        treeNode.set("gps_opn", (c4 & 4) > 0 ? "1" : "0");
        treeNode.set("gps_cls", (c4 & '\b') > 0 ? "1" : "0");
        treeNode.set("gpsst", (((c4 & 16) > 0 ? 2 : (c4 & ' ') + 0 > 0 ? 1 : 0) + 1) + "");
        treeNode.set("gsmst", (((c4 & '@') > 0 ? 2 : 0) + ((c4 & 128) > 0 ? 1 : 0) + 1) + "");
        char c5 = cArrDecodeHex[4];
        treeNode.set("alm_spd", (c5 & 1) > 0 ? "1" : "0");
        treeNode.set("alm_fen", (c5 & 2) > 0 ? "1" : "0");
        treeNode.set("alm_vib", (c5 & 4) > 0 ? "1" : "0");
        treeNode.set("alm_dor", (c5 & '\b') > 0 ? "1" : "0");
        treeNode.set("alm_acc", (c5 & 16) > 0 ? "1" : "0");
        treeNode.set("alm_bat", (c5 & ' ') > 0 ? "1" : "0");
        treeNode.set("alm_tmps", (c5 & '@') > 0 ? "1" : "0");
        char c6 = cArrDecodeHex[5];
        treeNode.set("bat_charge", (c6 & 1) > 0 ? "1" : "0");
        treeNode.set("bat_chg_0", (c6 & 2) > 0 ? "1" : "0");
        if (ConfigActivity.topActivity() != null && treeNode.get("vcl_rep").equals("1")) {
            ConfigActivity.topActivity().showTips(Lang.get("lang.device.tooltip.repair"), (Handler) null, 3000);
        }
        updateOnline(treeNode);
    }

    public static void updateBtSt() {
        TreeNode treeNodeCurdev = curdev();
        if (treeNodeCurdev == null) {
            return;
        }
        treeNodeCurdev.node("lloc");
        setBTSt(treeNodeCurdev);
        sendUpdate(0, null);
    }

    public static void setBTSt(TreeNode treeNode) {
        TreeNode treeNodeCurdev = curdev();
        if (treeNodeCurdev == null || treeNodeCurdev.get("btol_exp").equals("1")) {
            return;
        }
        String str = treeNodeCurdev.get("btol");
        if (treeNodeCurdev.get("btsup").isEmpty()) {
            if (BluetoothControl.bleCfg() == null) {
                treeNodeCurdev.set("btsup", "0");
            } else {
                treeNodeCurdev.set("btsup", "1");
            }
        }
        if (BluetoothControl.isConnected()) {
            if (BLESend.isValid()) {
                treeNodeCurdev.set("btol", "1");
            } else {
                treeNodeCurdev.set("btol", "2");
            }
        } else {
            treeNodeCurdev.set("btol", "0");
        }
        if (str.equals(treeNodeCurdev.get("btol"))) {
            return;
        }
        treeNodeCurdev.set("btsdt", System.currentTimeMillis() + "");
    }

    public static void setBTSt(String str) {
        TreeNode treeNodeCurdev = curdev();
        if (treeNodeCurdev == null) {
            return;
        }
        String str2 = treeNodeCurdev.get("btol");
        if (treeNodeCurdev.get("btsup").isEmpty()) {
            if (BluetoothControl.bleCfg() == null) {
                treeNodeCurdev.set("btsup", "0");
            } else {
                treeNodeCurdev.set("btsup", "1");
            }
        }
        treeNodeCurdev.set("btol", str);
        treeNodeCurdev.set("btol_exp", "1");
        if (!str2.equals(treeNodeCurdev.get("btol"))) {
            treeNodeCurdev.set("btsdt", System.currentTimeMillis() + "");
        }
        sendUpdate(0, null);
    }

    public static int virbate() {
        return DataHelper.getcfg("config.setting.virbate", "1").equals("1") ? 1 : 0;
    }

    public static int pushNoify() {
        return UtilsApp.getCfg().getInt("pushnotify");
    }

    public static int pushSound() {
        return UtilsApp.getCfg().getInt("pushsound");
    }

    public static int oprConfirm() {
        return DataHelper.getcfg("config.setting.oprconfirm", "1").equals("1") ? 1 : 0;
    }

    public static int alert() {
        return UtilsApp.getCfg().getInt("alert");
    }

    public static int sound() {
        return DataHelper.getcfg("config.setting.sound", "1").equals("1") ? 1 : 0;
    }

    public static boolean btpke() {
        return DataHelper.getcfg("config.setting.btpke", "0").equals("1");
    }

    public static boolean btShake() {
        return DataHelper.getcfg("config.setting.bleshake", "0").equals("1");
    }

    public static boolean bleEnable() {
        return DataHelper.getcfg("config.setting.btble", "1").equals("1");
    }

    public static boolean bleBgForce() {
        return DataHelper.getcfg("config.setting.blebgforce", "0").equals("1");
    }

    public static boolean isBlePke() {
        return btpke() && bleEnable();
    }

    public static boolean isShake() {
        return btShake() && bleEnable();
    }

    public static boolean btConnVirbate() {
        return DataHelper.getcfg("config.setting.btvirbate", "1").equals("1");
    }

    public static String getAppSetting() {
        return runtime().get("app_cfg");
    }

    public static String getMapType() {
        return MapUtils.maptype();
    }

    public static boolean supportBtBle() {
        return BluetoothControl.bleCfg() != null || bleMode();
    }

    public static String ibeaconLayout() {
        TreeNode treeNodeBleCfg = BluetoothControl.bleCfg();
        return treeNodeBleCfg == null ? "" : treeNodeBleCfg.get("ibeacon.layer");
    }

    public static boolean bleForeground() {
        return UtilsApp.gsAppCfg().getInt("application.btble.foreground") > 0;
    }

    public static String getPushId() {
        return UtilsApp.gsRuntime().has("push") ? UtilsApp.gsRuntime().get("push.pushid") : "";
    }

    public static TreeNode getPushInfo() {
        return UtilsApp.gsRuntime().node("push");
    }

    public static void setPushInfo(TreeNode treeNode) {
        TreeNode treeNodeNode = UtilsApp.gsRuntime().node("push");
        treeNodeNode.clear();
        treeNodeNode.copy(treeNode);
    }

    public static String getPushReg() {
        return UtilsApp.gsRuntime().get("push.userid");
    }

    public static void setPushReg() {
        UtilsApp.gsRuntime().set("push.userid", uid());
    }

    public static int login() {
        if (!uid().isEmpty() && !ssk().isEmpty()) {
            return (gsLogin != 1 && System.currentTimeMillis() - gsLogin > BeaconManager.DEFAULT_BACKGROUND_BETWEEN_SCAN_PERIOD) ? 0 : 1;
        }
        gsLogin = 0L;
        return -1;
    }

    public static boolean background() {
        return MyApplication.isBackground();
    }

    public static boolean buttonSwap() {
        return UtilsApp.gsAppCfg().get("application.sys.confirm_swap").equals("1");
    }

    public static void setBtOffline(int i) {
        gsBtOff = i;
        Log.e("zwm lzh", "set ofl " + i);
    }

    public static boolean bleMode() {
        TreeNode treeNodeGsAppCfg = UtilsApp.gsAppCfg();
        if (gsBtOff > 0 || UtilsApp.gsRuntime().get("ofble").equals("1")) {
            return true;
        }
        UtilsApp.checkAppStatus();
        if (!treeNodeGsAppCfg.get("application.sys.login").equals("0")) {
            return false;
        }
        if (uid().isEmpty()) {
            setRuntime(UtilsApp.gsAppCfg().node("application.enum"));
        }
        return true;
    }

    public static boolean bleCtrl() {
        if (gsBtOff > 0) {
            return true;
        }
        TreeNode device = getDevice(tid());
        if (device == null) {
            return false;
        }
        String devType = getDevType(device);
        return devType.startsWith("OF") || devType.startsWith("AT");
    }

    public static void setLogin(int i) {
        if (i > 0) {
            gsLogin = 1L;
            UtilsApp.gsRuntime().set("runtime.login", "1");
        } else {
            gsLogin = -1L;
        }
    }

    public static void setLogin2(int i) {
        if (i > 0) {
            gsLogin = 1L;
            UtilsApp.gsRuntime().set("runtime.login", "1");
        } else if (i < 0) {
            gsLogin = -1L;
        } else if (login() > 0) {
            gsLogin = System.currentTimeMillis();
            UtilsApp.gsRuntime().set("runtime.login", gsLogin + "");
        } else {
            gsLogin = -1L;
        }
    }

    public static int sequence(int i) {
        long j = gsTxnSequence;
        long j2 = 1 + j;
        gsTxnSequence = j2;
        int i2 = (int) j;
        if (j2 > 999999) {
            gsTxnSequence = ((long) Math.random()) % 10000;
        }
        return i2;
    }

    public static String ssn() {
        String str = DateTime.format(System.currentTimeMillis(), "ymdhis", 0);
        long j = gsTxnSequence;
        gsTxnSequence = 1 + j;
        String str2 = String.format("%s%s%04d", uid(), str, Long.valueOf(j));
        if (gsTxnSequence > 999999) {
            gsTxnSequence = ((long) Math.random()) % 10000;
        }
        return str2;
    }

    public static String ssk() {
        return SpUtil.getInstance().getLogin("ssk", UtilsApp.gsRuntime().get("ssk"));
    }

    public static String uid() {
        return SpUtil.getInstance().getLogin("uid", UtilsApp.gsRuntime().get("uid"));
    }

    public static String iid() {
        return SpUtil.getInstance().getLogin("iid", UtilsApp.gsRuntime().get("iid"));
    }

    public static String lname() {
        return SpUtil.getInstance().getLogin("lname", UtilsApp.gsRuntime().get("lname"));
    }

    public static String lphone() {
        return SpUtil.getInstance().getLogin("lphone", UtilsApp.gsRuntime().get("lphone"));
    }

    public static String roleid() {
        return SpUtil.getInstance().getLogin("roleid", UtilsApp.gsRuntime().get("roleid"));
    }

    public static String uname() {
        TreeNode treeNodeRuntime = runtime();
        if (treeNodeRuntime.has("uname")) {
            return treeNodeRuntime.get("uname");
        }
        return treeNodeRuntime.get("lname");
    }

    public static String bphone() {
        return UtilsVar.getString("lphone");
    }

    public static String tname() {
        String str = UtilsApp.getCfg().get("tname");
        return str.isEmpty() ? UtilsApp.getCfg().get("tid") : str;
    }

    public static String mac() {
        TreeNode treeNodeCurdev = curdev();
        return treeNodeCurdev == null ? "" : treeNodeCurdev.get("mac");
    }

    public static String timie() {
        TreeNode treeNodeCurdev = curdev();
        if (treeNodeCurdev == null) {
            return "";
        }
        if (!treeNodeCurdev.get("imei").isEmpty()) {
            return treeNodeCurdev.get("imei");
        }
        return treeNodeCurdev.get("imie");
    }

    public static String getImie(Context context) {
        return "";
    }

    public static String imie() {
        String str = imie;
        if (str == null || str.isEmpty()) {
            imie = getImie(MyApplication.getInstance().getApplicationContext());
            runtime().set("imie", imie);
        }
        return imie;
    }

    public static String tid() {
        String str = "";
        if (devices().size() == 0) {
            return "";
        }
        try {
            str = UtilsApp.getCfg().get("tid");
        } catch (ConcurrentModificationException | Exception unused) {
        }
        return SpUtil.getInstance().getLogin("tid", str);
    }

    public static String btname() {
        String strTid = tid();
        TreeNode treeNodeCurdev = curdev();
        if (treeNodeCurdev == null) {
            return "";
        }
        String str = treeNodeCurdev.get("module.01.serial");
        if (str.length() == 10) {
            strTid = "Na-" + str.substring(2, 10);
        }
        if (strTid.isEmpty()) {
            strTid = tid();
        }
        return strTid.length() < 4 ? "" : strTid;
    }

    public static String txnkey() {
        if (bleMode()) {
            return UtilsApp.gsRuntime().get("txnkey");
        }
        return UtilsApp.gsRuntime().get("txnkey");
    }

    public static String btkey() {
        if (bleMode()) {
            return BluetoothControl.getMask();
        }
        return btkey(tid());
    }

    public static String btkey(String str) {
        if (str == null || str.isEmpty()) {
            str = tid();
        }
        TreeNode device = getDevice(str);
        return device != null ? device.get("btkey") : "";
    }

    public static int locCheckMode() {
        return !pattern().isEmpty() ? 1 : 0;
    }

    public static String pattern() {
        return DbUtil.getInstance().getPattern();
    }

    public static void setPattern(String str) {
        DbUtil.getInstance().setPattern(str);
    }

    public static String locknumber() {
        return UtilsVar.getString("lpaswd.locknumber");
    }

    public static void setLocknumber(String str) {
        UtilsVar.setString("lpaswd.locknumber", str);
        UtilsVar.setString("lpaswd.mode", "2");
    }

    public static int getCmdMode(TreeNode treeNode) {
        String str = treeNode.get(UnLockController.MODE);
        if (treeNode.has("i_s_mode")) {
            return treeNode.getInt("i_s_mode");
        }
        if (str.equals("slient")) {
            return 1;
        }
        return str.equals("toast") ? 2 : 0;
    }

    public static boolean getShowLoading(TreeNode treeNode) {
        return treeNode.getInt("loading") > 0;
    }

    public static boolean getHideNav(TreeNode treeNode) {
        return treeNode.getInt("hideNav") > 0;
    }

    public static boolean getLoadData(TreeNode treeNode) {
        return treeNode.getInt("getField") > 0;
    }

    public static boolean getUpdateData(TreeNode treeNode) {
        return treeNode.getInt("updateField") > 0;
    }

    public static boolean getUpdateDev(TreeNode treeNode) {
        return treeNode.getInt("updateDev") > 0;
    }

    public static String getType(TreeNode treeNode) {
        return treeNode.get("type");
    }

    public static String getTid(TreeNode treeNode) {
        if (treeNode != null) {
            return treeNode.get("tid");
        }
        return tid();
    }

    public static String getMode(TreeNode treeNode) {
        return treeNode.get(UnLockController.MODE);
    }

    public static int getStAcc(TreeNode treeNode) {
        return (treeNode.get("acc").equals("1") || treeNode.get("eng").equals("1")) ? 1 : 0;
    }

    public static int getStGpsOnline(TreeNode treeNode) {
        return (getStGsmOnline(treeNode) <= 0 || treeNode.getInt("gpsol") != 1) ? 0 : 1;
    }

    public static int getStGsmOnline(TreeNode treeNode) {
        String str = treeNode.get("gsmol");
        if (!str.equals("1")) {
            return (!str.equals("0") && Math.abs((System.currentTimeMillis() / 1000) - treeNode.getLong("sdt")) < 600) ? 1 : 0;
        }
        if (!NetStateChangeReceiver.hasNetwork()) {
            return 0;
        }
        if (treeNode.getInt("gsmst") > 0) {
            return treeNode.getInt("gsmst");
        }
        return 1;
    }

    public static void setBtOnline(String str, boolean z) {
        if (str == null || str.isEmpty()) {
            str = tid();
        }
        TreeNode device = getDevice(str);
        if (device != null) {
            if (z) {
                if (BLESend.isValid()) {
                    device.set("btol", "1");
                } else {
                    device.set("btol", "2");
                }
            } else {
                device.set("btol", "0");
            }
            sendUpdate(2, null);
        }
    }

    public static int getBtOnline(TreeNode treeNode) {
        if (treeNode == null) {
            treeNode = curdev();
        }
        return (treeNode == null || !treeNode.get("btol").equals("1")) ? 0 : 1;
    }

    public static String getStTempStr(TreeNode treeNode) {
        return String.format("%.0f", Float.valueOf(getStTemp(treeNode)));
    }

    public static String getStVoltStr(TreeNode treeNode) {
        return String.format("%.1f", Float.valueOf(getStVolt(treeNode)));
    }

    public static float getStTemp(TreeNode treeNode) {
        float f = treeNode.getFloat("temp");
        if (f < -50.0f) {
            f = -50.0f;
        }
        if (f > 110.0f) {
            return 110.0f;
        }
        return f;
    }

    public static float getStVolt(TreeNode treeNode) {
        float f = treeNode.getFloat("volt") / 10.0f;
        if (f < 0.0f) {
            f = 0.0f;
        }
        if (f > 250.0f) {
            f = 250.0f;
        }
        treeNode.set("voltlow", "0");
        double d = f;
        if (d > 12.0d) {
            treeNode.set("voltst", "5");
        } else if (d > 11.6d) {
            treeNode.set("voltst", Constants.VIA_TO_TYPE_QZONE);
        } else if (d > 11.2d) {
            treeNode.set("voltst", "3");
        } else if (d > 10.8d) {
            treeNode.set("voltst", "2");
            treeNode.set("voltlow", "1");
        } else if (f > 0.0f) {
            treeNode.set("voltst", "1");
            treeNode.set("voltlow", "1");
        } else {
            treeNode.set("voltst", "0");
            treeNode.set("voltlow", "1");
        }
        if (f >= 29.2f) {
            treeNode.set("volt_lev", "3");
        } else if (f >= 25.0f) {
            treeNode.set("volt_lev", "2");
        } else {
            treeNode.set("volt_lev", "1");
        }
        return f;
    }

    public static boolean hasTpms(TreeNode treeNode) {
        return treeNode.has("tpms_tp");
    }

    public static String getTpmsInfo(TreeNode treeNode, int i) {
        return (getTpmsKap(treeNode, i) + Lang.get("lang.common.unit.kap")) + getTpmsTemp(treeNode, i) + Lang.get("lang.common.unit.temp2");
    }

    public static float getTpmsKap(TreeNode treeNode, int i) {
        if (i < 4) {
            return Hex.decodeHex(treeNode.get("tpms_tp").toCharArray())[i] / 10.0f;
        }
        return 0.0f;
    }

    public static float getTpmsTemp(TreeNode treeNode, int i) {
        if (i < 4) {
            return Hex.decodeHex(treeNode.get("tpms_te").toCharArray())[i];
        }
        return 0.0f;
    }

    public static float getTpmsVolt(TreeNode treeNode, int i) {
        if (i < 4) {
            return Hex.decodeHex(treeNode.get("tpms_vo").toCharArray())[i];
        }
        return 0.0f;
    }

    public static String getTName(TreeNode treeNode) {
        if (treeNode == null) {
            return "";
        }
        String str = treeNode.get("tname");
        if (str.isEmpty()) {
            str = treeNode.get("dev_name");
            if (str.isEmpty()) {
                return treeNode.get("tid");
            }
        }
        return str;
    }

    public static String getDevRole(TreeNode treeNode) {
        if (treeNode == null) {
            treeNode = curdev();
        }
        if (treeNode == null) {
            return "UN001";
        }
        if (!treeNode.get("rtype").isEmpty()) {
            return treeNode.get("rtype");
        }
        String devType = getDevType(treeNode);
        return devType.isEmpty() ? "UN001" : devType;
    }

    public static String getDevType(TreeNode treeNode) {
        if (treeNode == null) {
            treeNode = curdev();
        }
        if (treeNode == null) {
            return "UN001";
        }
        String str = treeNode.get("dev_type");
        return str.isEmpty() ? treeNode.get("dtype") : str;
    }

    public static boolean getSucceed(TreeNode treeNode, int i) {
        return treeNode == null ? i == 0 : treeNode.get("sys_head.ret_code").compareTo(gsCodeSuccessed) == 0;
    }

    public static void setRetCode(TreeNode treeNode, String str) {
        treeNode.set("sys_head.ret_code", str);
        if (treeNode.get("sys_head.ret_msg").isEmpty()) {
            treeNode.set("sys_head.ret_msg", Lang.getMsg(str));
        }
    }

    public static void setRetCode(TreeNode treeNode, String str, String str2) {
        treeNode.set("sys_head.ret_code", str);
        treeNode.set("sys_head.ret_msg", str2);
    }

    public static String getRetCode(TreeNode treeNode) {
        return treeNode.get("sys_head.ret_code");
    }

    public static String getRetMsg(TreeNode treeNode) {
        return treeNode.get("sys_head.ret_msg");
    }

    public static int getReset(TreeNode treeNode) {
        return treeNode.getInt(UnLockController.MODE_RESET) > 0 ? 1 : 0;
    }

    public static int getTextAlignment(TreeNode treeNode) {
        String str = treeNode.get("align");
        if (str.equals("center")) {
            return 17;
        }
        return str.equals("right") ? 21 : 19;
    }

    public static int getTextAlignment(TreeNode treeNode, int i) {
        String str = treeNode.get("align");
        if (str.equals("center")) {
            return 17;
        }
        if (str.equals("right")) {
            return 5;
        }
        if (str.equals("left")) {
            return 3;
        }
        return i;
    }

    public static synchronized void resetDevs(TreeNode treeNode) {
        TreeNode treeNodeDevices = devices();
        TreeNode treeNode2 = new TreeNode();
        new ArraySet();
        treeNodeDevices.clear();
        Iterator<String> it = treeNode.enumerator(-14).iterator();
        while (it.hasNext()) {
            TreeNode treeNodeNode = treeNode.node(it.next());
            String tid = getTid(treeNodeNode);
            if (!tid.isEmpty()) {
                TreeNode treeNodeNode2 = treeNodeDevices.node(tid);
                treeNode2.clear();
                treeNode2.replace(treeNodeNode2.node("lloc"));
                treeNodeNode2.set("sys_dev", "1");
                treeNodeNode2.copy(treeNodeNode);
                treeNodeNode2.node("lloc").copy(treeNode2);
            }
        }
        saveDevs(treeNodeDevices);
        updateDevCalc();
    }
}
