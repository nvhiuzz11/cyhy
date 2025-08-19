package com.hyll.Cmd;

import android.content.Intent;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import com.hyll.Activity.MainActivity;
import com.hyll.Utils.DateTime;
import com.hyll.Utils.Lang;
import com.hyll.Utils.MyApplication;
import com.hyll.Utils.TreeNode;
import com.hyll.Utils.UtilsApp;
import com.hyll.Utils.UtilsField;
import com.hyll.Utils.UtilsTips;
import com.hyll.ble.BLESend;
import com.hyll.export.UtilsDialog;
import com.hyll.export.UtilsVar;

/* loaded from: classes2.dex */
public class CmdTransfer {
    static ActionUpdateUI gsActionUpdateUI = new ActionUpdateUI();
    static ActionUpdateLang gsActionUpdateLang = new ActionUpdateLang();
    static String _upduri = "";
    static Handler h2 = new Handler(Looper.getMainLooper()) { // from class: com.hyll.Cmd.CmdTransfer.1
        @Override // android.os.Handler
        public void handleMessage(Message message) {
            Intent intent = new Intent();
            intent.setAction("android.intent.action.VIEW");
            intent.setData(Uri.parse(CmdTransfer._upduri));
            MyApplication myApplication = MyApplication.getInstance();
            if (intent.resolveActivity(myApplication.getPackageManager()) != null) {
                intent.resolveActivity(myApplication.getPackageManager());
                MainActivity._mainAct.startActivity(Intent.createChooser(intent, "请选择浏览器"));
            }
        }
    };

    public static void checkNotify(TreeNode treeNode) {
        treeNode.get("sys_head.code");
        if (treeNode.has("app") && treeNode.has("app.blecmd")) {
            if (treeNode.get("app.blecmd.enable").equals("1")) {
                if (UtilsField.curdev() == null || !UtilsField.tid().equals(treeNode.get("body.tid"))) {
                    return;
                }
                if (BLESend.isValid()) {
                    SendAction.queryOfflineCmd(true);
                    return;
                } else {
                    MainActivity.topActivity().showTips(Lang.get("lang.sys.code.EC0190"), (Handler) null, 5000);
                    return;
                }
            }
            ActionBleCmdOff.offlineCmd(treeNode.node("app.blecmd"));
        }
    }

    public static void checkResp(TreeNode treeNode) {
        String str;
        if (treeNode == null) {
            return;
        }
        if (treeNode.has("app.actions") && treeNode.has("app.actions.action")) {
            if (UtilsApp.gsAppCfg.has(treeNode.get("app.actions"))) {
                CmdHelper.viewAction(-1, null, treeNode.node("app.actions"), null, "");
            }
        }
        if (treeNode.has("app.blecmd")) {
            if (treeNode.get("app.blecmd.enable").equals("1")) {
                if (UtilsField.curdev() != null && UtilsField.tid().equals(treeNode.get("body.tid"))) {
                    if (BLESend.isValid()) {
                        SendAction.queryOfflineCmd(true);
                    } else {
                        MainActivity.topActivity().showTips(Lang.get("lang.sys.code.EC0190"), (Handler) null, 5000);
                    }
                }
            } else {
                ActionBleCmdOff.offlineCmd(treeNode.node("app.blecmd"));
            }
        }
        if (treeNode.get("app.updpay").equals("1")) {
            UtilsApp.gsAppCfg().node("payinfo").replace(treeNode.node("app.pay"));
            UtilsApp.gsAppCfg().node("paytips").replace(treeNode.node("app.paytips"));
        }
        if (treeNode.get("app.upddevcfg").equals("1")) {
            TreeNode treeNodeNode = treeNode.node("devcfg");
            TreeNode device = UtilsField.getDevice(treeNodeNode.get("tid"));
            if (device != null && treeNodeNode != null) {
                device.copy(treeNodeNode);
                UtilsField.saveConfig();
            }
        }
        if (treeNode.get("app.tips").equals("1")) {
            TreeNode treeNodeNode2 = treeNode.node("app.tips");
            String str2 = treeNodeNode2.get("title");
            String str3 = treeNodeNode2.get("msg");
            str = treeNodeNode2.get("icon");
            str.hashCode();
            switch (str) {
                case "suc":
                    str = "images/cmd_suc.png";
                    break;
                case "info":
                    str = "images/cmd_info.png";
                    break;
                case "warn":
                    str = "images/cmd_warn.png";
                    break;
            }
            if (str3.isEmpty()) {
                return;
            }
            UtilsTips.showTips(str2, str3, str);
        }
    }

    static void checkAction(TreeNode treeNode) {
        if (treeNode.has("notify")) {
            TreeNode treeNodeNode = treeNode.node("notify");
            if (treeNodeNode.has("updappcfg") && treeNodeNode.get("updappcfg.update").equals("1")) {
                gsActionUpdateUI.execute(UtilsApp.gsSwap(), treeNode, treeNodeNode.node("updappcfg"), 0, 0);
            }
            if (treeNodeNode.has("updapplang") && treeNodeNode.get("updapplang.update").equals("1")) {
                gsActionUpdateLang.execute(UtilsApp.gsSwap(), treeNode, treeNodeNode.node("updapplang"), 0, 0);
            }
            if (treeNodeNode.has("updapp") && treeNodeNode.get("updapp.update").equals("1") && !treeNodeNode.get("updapp.uri").isEmpty()) {
                String str = treeNodeNode.get("updapp.upd_force");
                String str2 = DateTime.format("YMd");
                if (str.equals("D") && UtilsVar.getString("sys.updapp_chk").equals(str2)) {
                    return;
                }
                IAction action = CmdHelper.getAction("updchk");
                if (action != null) {
                    action.execute(UtilsApp.gsSwap(), treeNode, treeNodeNode.node("updapp"), 0, 0);
                    return;
                }
                String str3 = treeNodeNode.get("updapp.pageuri");
                _upduri = str3;
                if (str3.isEmpty()) {
                    return;
                }
                UtilsDialog.showConfirm(null, Lang.get("lang.usr.update.title"), Lang.get("lang.usr.update.message"), Lang.get("lang.usr.update.button2"), Lang.get("lang.usr.update.button1"), null, h2);
            }
        }
    }
}
