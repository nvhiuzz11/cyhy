package com.hyll.Cmd;

import android.content.pm.PackageManager;
import android.content.res.Resources;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.util.Log;
import androidx.exifinterface.media.ExifInterface;
import com.hyll.Activity.MainActivity;
import com.hyll.Cmd.IAction;
import com.hyll.Controller.ConfigActivity;
import com.hyll.Controller.ConfigController;
import com.hyll.Controller.ControllerHelper;
import com.hyll.Controller.UnLockController;
import com.hyll.Utils.Callback;
import com.hyll.Utils.ErrorCode;
import com.hyll.Utils.Lang;
import com.hyll.Utils.LoadXmlAssets;
import com.hyll.Utils.Server;
import com.hyll.Utils.ToastUtil;
import com.hyll.Utils.TreeJson;
import com.hyll.Utils.TreeNode;
import com.hyll.Utils.Utils;
import com.hyll.Utils.UtilsApp;
import com.hyll.Utils.UtilsField;
import com.hyll.export.UtilsVar;

/* loaded from: classes2.dex */
public class ActionControler extends SendJson implements IAction, IAction.Delegate {
    static Callback.Alert alertCallback = new Callback.Alert() { // from class: com.hyll.Cmd.ActionControler.1
        @Override // com.hyll.Utils.Callback.Alert
        public void execute(int i) {
        }
    };
    protected TreeNode _cfg;
    protected ConfigController _ctrl;
    protected int _slot;
    protected int _slot2;
    private String _wndkey = "";
    public Handler hnil = new Handler(Looper.getMainLooper()) { // from class: com.hyll.Cmd.ActionControler.5
        @Override // android.os.Handler
        public void handleMessage(Message message) {
        }
    };
    public Handler hCall = new Handler(Looper.getMainLooper()) { // from class: com.hyll.Cmd.ActionControler.6
        @Override // android.os.Handler
        public void handleMessage(Message message) {
            if (ActionControler.this.recv == null) {
                ActionControler.this.recv = new TreeNode();
            } else {
                ActionControler.this.recv.clear();
            }
            try {
                if (message.arg1 == 0) {
                    CmdRequest cmdRequest = (CmdRequest) message.obj;
                    cmdRequest._trecv = ActionControler.this.recv;
                    if (cmdRequest._rsp.length() <= 0 || !TreeJson.parse(ActionControler.this.recv, cmdRequest._rsp)) {
                        return;
                    }
                    if (ActionControler.this.recv.get("sys_head.ret_code").equals(ErrorCode.SUCCESS) || ActionControler.this.recv.get("sys_head.status").equals(ExifInterface.LATITUDE_SOUTH)) {
                        UtilsVar.saveWndLoad(ActionControler.this._wndkey);
                        TreeNode treeNodeNode = ActionControler.this.recv.node("body");
                        if (treeNodeNode.get("forms.ver").isEmpty()) {
                            return;
                        }
                        LoadXmlAssets.saveFile(treeNodeNode.node("forms"));
                        UtilsVar.saveWndLoadVer(ActionControler.this._wndkey, treeNodeNode.get("forms.ver"));
                        if (ActionControler.this._ctrl != null) {
                            ActionControler.this._ctrl.viewDidLoad();
                        }
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    };

    @Override // com.hyll.Cmd.IAction.Delegate
    public void beginExecute(int i, TreeNode treeNode) {
    }

    @Override // com.hyll.Cmd.IAction.Delegate
    public void endExecute(int i, TreeNode treeNode) {
    }

    @Override // com.hyll.Cmd.IAction.Delegate
    public void exceptinExecute(int i, TreeNode treeNode) {
    }

    @Override // com.hyll.Cmd.IAction
    public void finish(TreeNode treeNode, TreeNode treeNode2) {
    }

    @Override // com.hyll.Cmd.IAction.Delegate
    public void finishExecute(int i, TreeNode treeNode) {
    }

    @Override // com.hyll.Cmd.SendJson, com.hyll.Cmd.ICommand, com.hyll.Cmd.IAction
    public String type() {
        return "fldcmp";
    }

    @Override // com.hyll.Cmd.IAction
    public int execute(TreeNode treeNode, final TreeNode treeNode2, TreeNode treeNode3, int i, final int i2) throws PackageManager.NameNotFoundException {
        String str;
        String str2 = treeNode2.get("packet");
        String str3 = treeNode2.get("controller");
        String str4 = treeNode2.get("title");
        this._cfg = treeNode2;
        this._slot = i;
        this._vid = i2;
        if (!str4.isEmpty()) {
            str4 = Lang.get(str4);
        }
        if (!str4.isEmpty()) {
            UtilsApp.gsTrans().set("controller_title", str4);
        }
        TreeNode treeNodeCurdev = UtilsField.curdev();
        if (str2.isEmpty()) {
            if (str3.equals("FormWebController")) {
                if (!treeNode2.get("field").isEmpty()) {
                    UtilsApp.gsSwap().set("web.loadurl", treeNode3.get(treeNode2.get("field")));
                } else if (treeNode2.get(UnLockController.MODE).equals("cyb")) {
                    if (UtilsField.lphone().length() == 11) {
                        if (treeNodeCurdev == null || treeNodeCurdev.get("lloc.lat").equals("0")) {
                            str = treeNode2.get("uri") + "&platformCode=" + UtilsField.lphone();
                        } else {
                            str = treeNode2.get("uri") + "&platformCode=" + UtilsField.lphone() + "&latitude=" + treeNodeCurdev.get("lloc.lat") + "&longitude=" + treeNodeCurdev.get("lloc.lng");
                        }
                        UtilsApp.gsSwap().set("web.loadurl", str);
                    } else {
                        CmdHelper.callAction("actions.manager.login.bindphone", -1, treeNode2.get("session_trans"));
                        return 0;
                    }
                } else if (!treeNode2.get("uri").isEmpty()) {
                    UtilsApp.gsSwap().set("web.loadurl", treeNode2.get("uri"));
                }
                if (!treeNode3.get("title").isEmpty()) {
                    UtilsApp.gsSwap().set("web.title", treeNode2.get("title"));
                }
            } else if ((str3.equals("GeoFenceController") || str3.equals("HistoryController") || str3.equals("TrackController")) && treeNodeCurdev != null) {
                long j = treeNodeCurdev.getLong("expire_date");
                long jCurrentTimeMillis = System.currentTimeMillis() / 1000;
                String str5 = Lang.get("lang.auth.alert.expired.message");
                if (j > 0 && j < jCurrentTimeMillis) {
                    MainActivity._mainAct.showTips(Lang.get("lang.auth.alert.expired.title"), str5, this.hnil, 20000);
                    return 0;
                }
                long j2 = treeNodeCurdev.getLong("auth_end");
                if (j2 > 0 && j2 < jCurrentTimeMillis) {
                    MainActivity._mainAct.showTips(Lang.get("lang.auth.alert.expired.title"), str5, this.hnil, 20000);
                    return 0;
                }
            }
            MainActivity.runUiThread(new Runnable() { // from class: com.hyll.Cmd.ActionControler.2
                @Override // java.lang.Runnable
                public void run() throws Resources.NotFoundException {
                    ControllerHelper.startControler(treeNode2, i2, true);
                }
            });
        } else if (Utils.isInstallApp(ConfigActivity.topActivity(), str2)) {
            Utils.openApp(ConfigActivity.topActivity(), str2, treeNode2.get("data"));
        } else if (!str3.isEmpty()) {
            if (!treeNode2.get("exception").isEmpty()) {
                ToastUtil.makeText(treeNode2.get("exception"), 17);
            } else {
                if (str3.equals("FormWebController")) {
                    UtilsApp.gsSwap().set("web.loadurl", treeNode2.get("url"));
                }
                MainActivity.runUiThread(new Runnable() { // from class: com.hyll.Cmd.ActionControler.3
                    @Override // java.lang.Runnable
                    public void run() throws Resources.NotFoundException {
                        ControllerHelper.startControler(treeNode2, i2, true);
                    }
                });
            }
        }
        CmdHelper.sendMessage(i, 0, null);
        new Thread(new Runnable() { // from class: com.hyll.Cmd.ActionControler.4
            @Override // java.lang.Runnable
            public void run() {
                ActionControler actionControler = ActionControler.this;
                actionControler.send("", actionControler._cfg, ActionControler.this._cfg, 0, 0, ActionControler.this._vid);
            }
        }).start();
        return 0;
    }

    @Override // com.hyll.Cmd.ICommand
    public int send(String str, TreeNode treeNode, TreeNode treeNode2, int i, int i2, int i3) {
        CmdRequest cmdRequest = new CmdRequest();
        TreeNode treeNodeCurdev = UtilsField.curdev();
        String str2 = treeNode.get("widget");
        this._mode = i;
        this._cfg = treeNode;
        this._slot = i2;
        TreeNode treeNode3 = new TreeNode();
        int iLastIndexOf = str2.lastIndexOf(46);
        int i4 = iLastIndexOf < 0 ? 0 : iLastIndexOf + 1;
        if (treeNodeCurdev != null) {
            treeNode3.set("tid", treeNodeCurdev.get("tid"));
            treeNode3.set("dtype", treeNodeCurdev.get("dtype"));
            treeNode3.set("rtype", treeNodeCurdev.get("rtype"));
            Log.e("zwm", "ActionController get dtype" + treeNodeCurdev.get("dtype"));
        }
        String strSubstring = str2.substring(i4);
        String str3 = strSubstring + "_" + treeNode3.get("dtype") + treeNode3.get("rtype");
        this._wndkey = str3;
        if (UtilsVar.checkWndLoad(str3)) {
            treeNode3.set("widget", strSubstring);
            treeNode3.set("path", str2);
            treeNode3.set("ver", UtilsVar.getWndLoadVer(this._wndkey));
            if (this._call != null) {
                this._call.beginExecute(0, treeNode3);
            }
            cmdRequest._keys = new TreeNode();
            cmdRequest._cfg = new TreeNode();
            if (treeNode != null) {
                cmdRequest._cfg.copy(treeNode);
            }
            cmdRequest._keys.copy(treeNode3);
            cmdRequest._expire = System.currentTimeMillis() + cmdRequest._timeout;
            cmdRequest._slot = i2;
            cmdRequest._mode = i;
            cmdRequest._trcd = "108210";
            cmdRequest._h = this.hCall;
            cmdRequest._hb = null;
            cmdRequest._hbs = null;
            this._req = cmdRequest;
            cmdRequest._ip = "119.23.228.82";
            cmdRequest._domain = "s1.zxy268.com";
            cmdRequest._domain2 = "s2.zxy268.com";
            cmdRequest._domain3 = "s1.htrack.cn";
            cmdRequest._port = 3050;
            cmdRequest._timeout = Server.getTimeout();
            cmdRequest._expire = System.currentTimeMillis() + cmdRequest._timeout;
            cmdRequest._req = CmdBuilder.getTcp("108210", treeNode3);
            ConnTcp.putRequest(this._req);
        }
        return 0;
    }
}
