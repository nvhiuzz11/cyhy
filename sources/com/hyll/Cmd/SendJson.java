package com.hyll.Cmd;

import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.util.Log;
import androidx.exifinterface.media.ExifInterface;
import com.alipay.sdk.m.u.b;
import com.hyll.Activity.MainActivity;
import com.hyll.Cmd.IAction;
import com.hyll.Controller.ConfigActivity;
import com.hyll.Controller.ControllerHelper;
import com.hyll.Utils.ErrorCode;
import com.hyll.Utils.Lang;
import com.hyll.Utils.MediaUtil;
import com.hyll.Utils.MyApplication;
import com.hyll.Utils.Server;
import com.hyll.Utils.SpUtil;
import com.hyll.Utils.ToastUtil;
import com.hyll.Utils.TreeJson;
import com.hyll.Utils.TreeNode;
import com.hyll.Utils.UtilsApp;
import com.hyll.Utils.UtilsField;
import com.hyll.ble.BluetoothControl;
import com.hyll.export.UtilsDialog;
import com.hyll.export.UtilsVar;
import com.lzy.okgo.cookie.SerializableCookie;

/* loaded from: classes2.dex */
public abstract class SendJson implements ICommand {
    public static Handler l1 = new Handler(MyApplication.workLooper()) { // from class: com.hyll.Cmd.SendJson.8
        @Override // android.os.Handler
        public void handleMessage(Message message) {
            SendAction.resetLoignPhone();
        }
    };
    protected IAction.Delegate _call;
    TreeNode _cfg;
    int _mode;
    CmdRequest _req;
    int _slot;
    long _tcheck;
    int _vid;
    long _wait;
    Handler h;
    Runnable r;
    int startwait = 0;
    boolean _blesend = false;
    TreeNode recv = new TreeNode();
    public Handler hCall = new Handler(MyApplication.workLooper()) { // from class: com.hyll.Cmd.SendJson.4
        @Override // android.os.Handler
        public void handleMessage(Message message) {
            TreeNode treeNodeCurdev;
            if (SendJson.this.recv == null) {
                SendJson.this.recv = new TreeNode();
            } else {
                SendJson.this.recv.clear();
            }
            try {
            } catch (Exception e) {
                e.printStackTrace();
                CmdHelper.sendMessage(SendJson.this._slot, -1, null);
            }
            if (SendJson.this._req._bleparm == null || !SendJson.this._req._bleparm.equals("suc")) {
                if (message.arg1 == 0) {
                    CmdRequest cmdRequest = (CmdRequest) message.obj;
                    SendJson.this._req = cmdRequest;
                    SendJson.this._req._trecv = SendJson.this.recv;
                    if (cmdRequest._rsp.length() > 0) {
                        SendJson.this.onResponse(cmdRequest);
                    }
                } else if (message.arg1 > 0) {
                    if (SendJson.this.startwait == 1 && (treeNodeCurdev = UtilsField.curdev()) != null) {
                        treeNodeCurdev.set("start_wait", "0");
                    }
                    SendJson.this.recv.clear();
                    String str = (String) message.obj;
                    if (str.equals(ErrorCode.EX_NETWORK_CLIENT)) {
                        if (SendJson.this._cfg.get("skip").isEmpty()) {
                            UtilsField.setRetCode(SendJson.this.recv, (String) message.obj);
                            CmdHelper.sendMessage(SendJson.this._slot, 0, SendJson.this.recv);
                        }
                    } else if (str.equals(ErrorCode.EX_NETWORK_READ_TIMEOUT) || str.equals(ErrorCode.EX_NETWORK_READ_FAILED)) {
                        UtilsDialog.hideWaiting();
                    } else if (SendJson.this._cfg.get("skip").isEmpty()) {
                        UtilsField.setRetCode(SendJson.this.recv, (String) message.obj);
                        CmdHelper.sendMessage(SendJson.this._slot, 0, SendJson.this.recv);
                    }
                } else {
                    SendJson.this.recv.clear();
                    String str2 = (String) message.obj;
                    if (str2.equals(ErrorCode.EX_NETWORK_READ_TIMEOUT) || str2.equals(ErrorCode.EX_NETWORK_READ_FAILED)) {
                        UtilsDialog.hideWaiting();
                    } else {
                        SendJson.this.recv.clear();
                        UtilsField.setRetCode(SendJson.this.recv, (String) message.obj);
                        CmdHelper.sendMessage(SendJson.this._slot, 0, SendJson.this.recv);
                    }
                }
                if (SendJson.this.h != null && SendJson.this.r != null) {
                    SendJson.this.h.removeCallbacks(SendJson.this.r);
                    SendJson.this.r = null;
                }
                SendJson.this._wait = -1L;
            }
        }
    };
    public Handler hExpire = new Handler(MyApplication.workLooper()) { // from class: com.hyll.Cmd.SendJson.5
        @Override // android.os.Handler
        public void handleMessage(Message message) {
            CmdHelper.callAction("actions.usr.payonline", -1, "");
        }
    };
    public Handler hLogin = new Handler(MyApplication.workLooper()) { // from class: com.hyll.Cmd.SendJson.6
        @Override // android.os.Handler
        public void handleMessage(Message message) {
            SendAction.login();
        }
    };
    public Handler hAlert = new Handler(MyApplication.workLooper()) { // from class: com.hyll.Cmd.SendJson.7
        @Override // android.os.Handler
        public void handleMessage(Message message) {
            CmdHelper.sendMessage(SendJson.this._slot, -1, null);
        }
    };
    public Handler h1 = new Handler(MyApplication.workLooper()) { // from class: com.hyll.Cmd.SendJson.9
        @Override // android.os.Handler
        public void handleMessage(Message message) {
            if (message.arg1 == -1) {
                CmdHelper.sendMessage(SendJson.this._slot, -1, null);
                return;
            }
            TreeNode treeNode = new TreeNode();
            treeNode.copy(SendJson.this._req._keys);
            treeNode.set("force_retry", "1");
            SendJson.this._req._req = CmdBuilder.getTcp(SendJson.this._req._trcd, treeNode);
            ConnTcp.putRequest(SendJson.this._req, SendJson.this);
        }
    };
    public Handler h2 = new Handler(MyApplication.workLooper()) { // from class: com.hyll.Cmd.SendJson.10
        @Override // android.os.Handler
        public void handleMessage(Message message) {
            CmdHelper.delSlot(SendJson.this._slot);
            UtilsDialog.hideWaiting();
        }
    };
    public Handler b1 = new Handler(MyApplication.workLooper()) { // from class: com.hyll.Cmd.SendJson.11
        @Override // android.os.Handler
        public void handleMessage(Message message) {
            if (message.arg1 == -1) {
                CmdHelper.sendMessage(SendJson.this._slot, -1, null);
                return;
            }
            BluetoothControl.checkBlePermission();
            BluetoothControl.enableBLE(MyApplication.getInstance().getApplicationContext());
            UtilsDialog.hideWaiting();
        }
    };

    @Override // com.hyll.Cmd.ICommand, com.hyll.Cmd.IAction
    public String type() {
        return "cmdjson";
    }

    public void delayQueryStatus() {
        new Handler(Looper.getMainLooper()).postDelayed(new Runnable() { // from class: com.hyll.Cmd.SendJson.1
            @Override // java.lang.Runnable
            public void run() {
                SendAction.queryDevStForce();
            }
        }, b.a);
    }

    public void onResponse(CmdRequest cmdRequest) {
        TreeNode treeNode = this.recv;
        if (treeNode == null) {
            this.recv = new TreeNode();
        } else {
            treeNode.clear();
        }
        this._req._trecv = this.recv;
        Log.e("SendJson predo", System.currentTimeMillis() + " " + cmdRequest._trcd);
        if (TreeJson.parse(this._req._trecv, cmdRequest._rsp)) {
            Log.e("SendJson sendupd", System.currentTimeMillis() + " " + cmdRequest._trcd);
            onResponseUpd(cmdRequest);
        } else {
            this.recv.clear();
            UtilsField.setRetCode(this.recv, ErrorCode.EX_INVALID_RESPONSE);
            CmdHelper.sendMessage(this._slot, 0, this.recv);
        }
    }

    public void onResponseUpd(final CmdRequest cmdRequest) {
        String str;
        TreeNode treeNodeCurdev;
        this.recv = this._req._trecv;
        Log.e("SendJson do", System.currentTimeMillis() + " " + cmdRequest._trcd);
        this.recv.set("req_rsp", "1");
        String str2 = this.recv.get("sys_head.ret_code");
        MediaUtil.onError(str2);
        Log.i("lzhgsTxnRecv()", cmdRequest._trcd + " : " + str2);
        if (cmdRequest._trcd.contains("100010") && str2.equals("SCDM06") && !Server.getDomain().equals("www.htrack.cn")) {
            TreeNode treeNodeNode = cmdRequest._trecv.node("body");
            treeNodeNode.set(SerializableCookie.DOMAIN, "zxy268.com");
            treeNodeNode.set("domain2", "www.htrack.cn");
            treeNodeNode.set("domain3", "www.vsmart.top");
            treeNodeNode.set("ip", "119.23.228.82");
            treeNodeNode.set("portcmd", "3050");
            treeNodeNode.set("portst", "3010");
            str = "DOMAIN";
        } else {
            str = str2;
        }
        if (str.equals("DOMAIN")) {
            Server.init(cmdRequest._trecv.node("body"));
            cmdRequest._keys.set("redirect", "1");
            cmdRequest._ip = Server.getIp();
            cmdRequest._domain = Server.getDomain();
            cmdRequest._domain2 = Server.getDomain2();
            cmdRequest._domain3 = Server.getDomain3();
            cmdRequest._port = Server.getPortCmd();
            cmdRequest._timeout = Server.getTimeout();
            ConnTcp.putRequest(this._req, this);
            return;
        }
        if (str.compareTo("SE1001") == 0 || str.compareTo("SE1002") == 0 || str.compareTo("SE2251") == 0 || str.compareTo("SE0002") == 0 || str.compareTo("SE0003") == 0) {
            CmdHelper.delSlot(this._slot);
            if (ConfigActivity.topActivity() != null && ConfigActivity.topActivity().isLocked()) {
                this.hLogin.sendEmptyMessage(0);
            } else {
                if (UtilsField.bleMode() || UtilsField.uid().isEmpty() || UtilsField.login() <= 0) {
                    return;
                }
                UtilsField.clear();
                SpUtil.getInstance().setLogin(UtilsField.runtime());
                UtilsField.setLogin2(-1);
                BluetoothControl.disconnect();
                UtilsDialog.showAlert("lang.usr.alert.relogin", this.hLogin);
                return;
            }
        } else if (str.equalsIgnoreCase("TH0001")) {
            UtilsDialog.hideWaiting();
            if (UtilsApp.gsSwap().get("third.chnl").equals("qq")) {
                CmdHelper.delSlot(cmdRequest._slot);
                SendAction.bindqq();
            } else if (UtilsApp.gsSwap().get("third.chnl").equals("wx")) {
                CmdHelper.delSlot(cmdRequest._slot);
                SendAction.bindwx();
            } else {
                CmdHelper.sendMessage(cmdRequest._slot, 0, this.recv);
            }
        } else if (str.equalsIgnoreCase("SC0014")) {
            UtilsDialog.hideWaiting();
            TreeNode treeNodeNode2 = Lang.node("lang.usr.alert.user_lock");
            String str3 = this.recv.get("sys_head.ret_msg");
            UtilsField.getRetMsg(this.recv);
            UtilsDialog.showConfirm(treeNodeNode2, str, str3, treeNodeNode2.get("button1"), treeNodeNode2.get("button2"), l1, this.h2);
        } else if (str.equals("TE0015") || str.equals("SE0011")) {
            UtilsVar.setDevReload("1");
            String str4 = this.recv.get("body.expire_date");
            if (!str4.isEmpty() && UtilsField.curdev() != null) {
                UtilsField.curdev().set("expire_date", str4);
            }
            if (this.recv.get("sys_head.code").startsWith("3031")) {
                UtilsDialog.showAlert(this.recv.get("sys_head.ret_code"), this.recv.get("sys_head.ret_msg"), Lang.get("lang.common.keys.ok"), this.hExpire);
            } else {
                CmdHelper.sendMessage(cmdRequest._slot, 0, this.recv);
            }
        } else if (str.equalsIgnoreCase("ACTION")) {
            CmdTransfer.checkResp(this.recv);
            UtilsDialog.hideWaiting();
        } else if (str.substring(0, 2).equals("CR")) {
            TreeNode treeNodeNode3 = Lang.node("lang.usr.alert.retry_force");
            UtilsDialog.showConfirm(treeNodeNode3, str, UtilsField.getRetMsg(this.recv), treeNodeNode3.get("button1"), treeNodeNode3.get("button2"), this.h1, this.h2);
        } else if (str.equals("TE0001")) {
            if (this._blesend) {
                return;
            } else {
                CmdHelper.sendMessage(cmdRequest._slot, 0, this.recv);
            }
        } else if (str.equals(ErrorCode.SUCCESS) || this.recv.get("sys_head.status").equals(ExifInterface.LATITUDE_SOUTH)) {
            CmdTransfer.checkResp(this.recv);
            this.recv.set("sys_head.code", this._req._trcd);
            ControllerHelper.onNotify(this._cfg, this.recv);
            MediaUtil.onCommand(this._req._trcd);
            if (!this._cfg.get("cache").isEmpty()) {
                UtilsApp.gsTxnCache().node(this._cfg.get("cache")).copy(this.recv.node("body"));
            }
            if (this._req._trcd.equals("303125")) {
                Command._sttime = 0L;
            }
            if (this._req._trcd != null && this._req._trcd.length() >= 6 && Command._trcd.length() >= 6 && Command._trcd.substring(0, 4).equals("3031")) {
                delayQueryStatus();
            }
            if (this._cfg.getInt("skip") <= 0) {
                if (this._cfg.getInt("waitstatus") > 0) {
                    if (this.h != null) {
                        this._tcheck = 0L;
                        if ((this._req._trcd.equals("303120") || this._req._trcd.equals("303121") || this._req._trcd.equals("303122")) && (treeNodeCurdev = UtilsField.curdev()) != null) {
                            treeNodeCurdev.set("start_wait", "1");
                            this.startwait = 1;
                        }
                        if (UtilsApp.gsAppCfg().get("widget.loading.text").equals("hide")) {
                            return;
                        }
                        ToastUtil.makeText(Lang.get("lang.tips.wait_execute"), 17);
                        return;
                    }
                    MainActivity.runUiThread(new Runnable() { // from class: com.hyll.Cmd.SendJson.2
                        @Override // java.lang.Runnable
                        public void run() {
                            CmdHelper.sendMessage(cmdRequest._slot, 0, SendJson.this.recv);
                        }
                    });
                } else {
                    MainActivity.runUiThread(new Runnable() { // from class: com.hyll.Cmd.SendJson.3
                        @Override // java.lang.Runnable
                        public void run() {
                            CmdHelper.sendMessage(cmdRequest._slot, 0, SendJson.this.recv);
                        }
                    });
                }
            }
        } else if (this._cfg.getInt("skip") <= 0) {
            if (this._req._cfg.get("action_fail").isEmpty()) {
                CmdRequest cmdRequest2 = this._req;
                if (cmdRequest2 != null && cmdRequest2._trcd != null && this._req._trcd.equals("303599")) {
                    ControllerHelper.onNotify(this._cfg, this.recv);
                } else {
                    TreeNode treeNodeCurdev2 = UtilsField.curdev();
                    if (treeNodeCurdev2 != null && cmdRequest._trcd.startsWith("303")) {
                        treeNodeCurdev2.set("last_wcmd", "");
                    }
                    CmdHelper.sendMessage(cmdRequest._slot, 0, this.recv);
                }
            } else {
                CmdHelper.callAction(this._req._cfg.get("action_fail"), this._req._slot, "");
            }
        }
        Log.e("SendJson doend", System.currentTimeMillis() + " " + cmdRequest._trcd);
    }

    @Override // com.hyll.Cmd.ICommand
    public void setDelegate(IAction.Delegate delegate) {
        this._call = delegate;
    }

    @Override // com.hyll.Cmd.ICommand
    public void onRequestCompleted(int i, String str) {
        IAction.Delegate delegate = this._call;
        if (delegate != null) {
            delegate.finishExecute(i, this.recv);
        }
    }

    void clearCheck() {
        Runnable runnable = this.r;
        if (runnable != null) {
            this.h.removeCallbacks(runnable);
            this.r = null;
        }
    }

    void setCheck() {
        TreeNode treeNode = this._cfg;
        if (treeNode == null || treeNode.getInt("waitstatus") <= 0) {
            return;
        }
        this._wait = this._req._expire;
        this.h = new Handler(MyApplication.workLooper());
        this.r = new Runnable() { // from class: com.hyll.Cmd.SendJson.12
            @Override // java.lang.Runnable
            public void run() {
                TreeNode treeNodeCurdev;
                if (SendJson.this._wait >= 0 && (treeNodeCurdev = UtilsField.curdev()) != null) {
                    if (treeNodeCurdev.getLong("lloc.sdt") > SendJson.this._tcheck && !SendJson.this._cfg.get(com.alipay.sdk.m.p0.b.d).isEmpty() && !SendJson.this._cfg.get("field").isEmpty() && treeNodeCurdev.get(SendJson.this._cfg.get("field")).equals(SendJson.this._cfg.get(com.alipay.sdk.m.p0.b.d))) {
                        Log.i("lzhcheck", treeNodeCurdev.get(SendJson.this._cfg.get("field")) + " " + SendJson.this._cfg.get(com.alipay.sdk.m.p0.b.d));
                        SendJson.this._wait = -1L;
                        CmdHelper.sendMessage(SendJson.this._req._slot, 0, null);
                        CmdHelper.delSlot(SendJson.this._req._slot);
                        UtilsDialog.hideWaiting();
                        return;
                    }
                    if (System.currentTimeMillis() > SendJson.this._wait) {
                        if (SendJson.this.startwait == 1) {
                            treeNodeCurdev.set("start_wait", "0");
                        }
                        ToastUtil.makeText(Lang.get("lang.tips.res_unknown"), 17);
                        CmdHelper.sendMessage(SendJson.this._req._slot, -1, null);
                        return;
                    }
                    SendJson.this.h.postDelayed(SendJson.this.r, 1000L);
                }
            }
        };
        TreeNode treeNodeCurdev = UtilsField.curdev();
        if (treeNodeCurdev == null || this.h == null) {
            return;
        }
        this._tcheck = treeNodeCurdev.getLong("lloc.sdt");
        this.h.postDelayed(this.r, 1000L);
    }
}
