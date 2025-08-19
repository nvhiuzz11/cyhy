package com.hyll.Cmd;

import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import com.hyll.Utils.Callback;
import com.hyll.Utils.TreeNode;
import com.hyll.export.UtilsDialog;
import com.hyll.speech.Constant;

/* loaded from: classes2.dex */
public class ActionFieldCompare implements IAction {
    static Callback.Alert alertCallback = new Callback.Alert() { // from class: com.hyll.Cmd.ActionFieldCompare.1
        @Override // com.hyll.Utils.Callback.Alert
        public void execute(int i) {
        }
    };
    protected TreeNode _cfg;
    protected int _slot;
    Handler hCall = new Handler(Looper.getMainLooper()) { // from class: com.hyll.Cmd.ActionFieldCompare.2
        @Override // android.os.Handler
        public void handleMessage(Message message) {
            CmdHelper.sendMessage(ActionFieldCompare.this._slot, -1, null);
        }
    };

    @Override // com.hyll.Cmd.IAction
    public void finish(TreeNode treeNode, TreeNode treeNode2) {
    }

    @Override // com.hyll.Cmd.IAction
    public String type() {
        return "fldcmp";
    }

    @Override // com.hyll.Cmd.IAction
    public int execute(TreeNode treeNode, TreeNode treeNode2, TreeNode treeNode3, int i, int i2) {
        String str = treeNode2.get("first");
        String str2 = treeNode2.get("second");
        String str3 = treeNode2.get(Constant.VAD_INPUT);
        String str4 = treeNode3.get(str);
        String str5 = treeNode3.get(str2);
        String str6 = treeNode2.get("compare");
        this._slot = i;
        if (str3.equals("paswd")) {
            if (str4.compareTo(str5) != 0) {
                if (!treeNode2.get("alert").isEmpty()) {
                    UtilsDialog.showAlert(treeNode2.get("alert"), this.hCall);
                } else {
                    UtilsDialog.showAlert("lang.usr.alert.paswdcmp", this.hCall);
                }
                return -1;
            }
        } else if (str6.equals("eq")) {
            if (str4.compareTo(str5) == 0) {
                UtilsDialog.showAlert(treeNode2.get("alert"), this.hCall);
                return -1;
            }
        } else if (str4.compareTo(str5) != 0) {
            UtilsDialog.showAlert(treeNode2.get("alert"), this.hCall);
            return -1;
        }
        CmdHelper.sendMessage(this._slot, 0, null);
        return 0;
    }
}
