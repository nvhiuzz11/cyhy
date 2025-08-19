package com.hyll.Cmd;

import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import com.hyll.Cmd.IAction;
import com.hyll.Controller.ConfigActivity;
import com.hyll.Utils.Callback;
import com.hyll.Utils.TreeNode;
import com.hyll.Utils.UtilsField;
import com.hyll.ble.BLESend;
import com.hyll.ble.BluetoothControl;
import com.hyll.export.UtilsDialog;

/* loaded from: classes2.dex */
public class ActionCmdBt implements IAction, IAction.Delegate {
    static Callback.Alert alertCallback = new Callback.Alert() { // from class: com.hyll.Cmd.ActionCmdBt.2
        @Override // com.hyll.Utils.Callback.Alert
        public void execute(int i) {
        }
    };
    protected TreeNode _cfg;
    protected int _slot;
    Handler h1 = new Handler(Looper.getMainLooper()) { // from class: com.hyll.Cmd.ActionCmdBt.1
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
        if (BLESend.isValid()) {
            Command.sendBt(str, treeNode2, treeNode3, cmdMode, i, i2);
        } else {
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
        }
        return 0;
    }

    @Override // com.hyll.Cmd.IAction.Delegate
    public void exceptinExecute(int i, TreeNode treeNode) {
        CmdHelper.sendMessage(this._slot, i, treeNode);
    }
}
