package com.hyll.Cmd;

import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.util.Log;
import com.hyll.Cmd.IAction;
import com.hyll.Controller.ConfigActivity;
import com.hyll.Utils.Callback;
import com.hyll.Utils.ErrorCode;
import com.hyll.Utils.MyApplication;
import com.hyll.Utils.Server;
import com.hyll.Utils.TreeNode;
import com.hyll.Utils.UtilsField;
import com.hyll.ble.BLESend;
import com.hyll.ble.BluetoothControl;
import com.hyll.export.UtilsDialog;

/* loaded from: classes2.dex */
public class ActionCmdBleAnion implements IAction, IAction.Delegate {
    static Callback.Alert alertCallback = new Callback.Alert() { // from class: com.hyll.Cmd.ActionCmdBleAnion.4
        @Override // com.hyll.Utils.Callback.Alert
        public void execute(int i) {
        }
    };
    protected TreeNode _cfg;
    protected int _slot;
    Handler hCheck = new Handler(Looper.getMainLooper()) { // from class: com.hyll.Cmd.ActionCmdBleAnion.1
        @Override // android.os.Handler
        public void handleMessage(Message message) {
            TreeNode treeNode = new TreeNode();
            if (message.arg1 == 0) {
                UtilsField.setRetCode(treeNode, ErrorCode.SUCCESS);
                CmdHelper.sendMessage(ActionCmdBleAnion.this._slot, 0, treeNode);
            } else if (message.arg1 > 0) {
                UtilsField.setRetCode(treeNode, (String) message.obj);
                CmdHelper.sendMessage(ActionCmdBleAnion.this._slot, 0, treeNode);
            } else {
                UtilsField.setRetCode(treeNode, (String) message.obj);
                CmdHelper.sendMessage(ActionCmdBleAnion.this._slot, 0, treeNode);
            }
        }
    };
    Handler hBs = new Handler(Looper.getMainLooper()) { // from class: com.hyll.Cmd.ActionCmdBleAnion.2
        @Override // android.os.Handler
        public void handleMessage(Message message) {
        }
    };
    Handler h1 = new Handler(Looper.getMainLooper()) { // from class: com.hyll.Cmd.ActionCmdBleAnion.3
        @Override // android.os.Handler
        public void handleMessage(Message message) {
        }
    };

    @Override // com.hyll.Cmd.IAction.Delegate
    public void beginExecute(int i, TreeNode treeNode) {
    }

    @Override // com.hyll.Cmd.IAction.Delegate
    public void endExecute(int i, TreeNode treeNode) {
    }

    @Override // com.hyll.Cmd.IAction
    public void finish(TreeNode treeNode, TreeNode treeNode2) {
    }

    @Override // com.hyll.Cmd.IAction.Delegate
    public void finishExecute(int i, TreeNode treeNode) {
    }

    @Override // com.hyll.Cmd.IAction
    public String type() {
        return "cmdbt";
    }

    @Override // com.hyll.Cmd.IAction
    public int execute(TreeNode treeNode, TreeNode treeNode2, TreeNode treeNode3, int i, int i2) {
        this._cfg = treeNode2;
        this._slot = i;
        String str = treeNode2.get("code");
        int cmdMode = UtilsField.getCmdMode(treeNode2);
        this._cfg = treeNode2;
        if (MyApplication.bleAnion().isConnected()) {
            CmdRequest cmdRequest = new CmdRequest();
            cmdRequest._timeout = Server.getTimeout();
            cmdRequest._expire = System.currentTimeMillis() + (cmdRequest._timeout / 2);
            cmdRequest._slot = i;
            cmdRequest._mode = cmdMode;
            cmdRequest._keys = treeNode3;
            cmdRequest._trcd = str;
            cmdRequest._tid = UtilsField.tid();
            this._cfg = treeNode2;
            this._slot = i;
            cmdRequest._h = this.hCheck;
            cmdRequest._hbs = this.hBs;
            Log.i("lzhSend BLE", "checkBLE");
            BLESend.sendAnion(cmdRequest);
            return 0;
        }
        if (ConfigActivity.topActivity() == null) {
            UtilsDialog.hideWaiting();
            return 0;
        }
        int iCmdCheckBLE = BluetoothControl.cmdCheckBLE(ConfigActivity.topActivity());
        if (iCmdCheckBLE == 0) {
            UtilsDialog.showAlert("lang.ble.alert.blennotcon", (Handler) null);
        }
        if (iCmdCheckBLE < 0) {
            UtilsDialog.showAlert("lang.ble.alert.notble", (Handler) null);
        } else {
            UtilsDialog.showAlert("lang.ble.alert.blennotcon", (Handler) null);
        }
        UtilsDialog.hideWaiting();
        return 0;
    }

    @Override // com.hyll.Cmd.IAction.Delegate
    public void exceptinExecute(int i, TreeNode treeNode) {
        CmdHelper.sendMessage(this._slot, i, treeNode);
    }
}
