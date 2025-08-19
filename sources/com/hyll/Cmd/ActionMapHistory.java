package com.hyll.Cmd;

import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import com.hyll.Utils.TreeNode;
import com.hyll.export.UtilsDialog;

/* loaded from: classes2.dex */
public class ActionMapHistory implements IAction {
    protected TreeNode _cfg;
    protected int _slot;
    Handler hCall = new Handler(Looper.getMainLooper()) { // from class: com.hyll.Cmd.ActionMapHistory.1
        @Override // android.os.Handler
        public void handleMessage(Message message) {
            CmdHelper.sendMessage(ActionMapHistory.this._slot, -1, null);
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
        String str3 = treeNode3.get(str);
        String str4 = treeNode3.get(str2);
        this._slot = i;
        if (!str3.equals(str4)) {
            UtilsDialog.showAlert(treeNode2.get("alert"), this.hCall);
        } else {
            CmdHelper.sendMessage(this._slot, 0, null, true);
        }
        return 0;
    }
}
