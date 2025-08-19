package com.hyll.Cmd;

import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import com.alipay.sdk.m.p.e;
import com.hyll.Controller.UnLockController;
import com.hyll.Utils.TreeNode;

/* loaded from: classes2.dex */
public class ActionThirdAli implements IAction {
    protected TreeNode _cfg;
    protected int _slot;
    Handler hCall = new Handler(Looper.getMainLooper()) { // from class: com.hyll.Cmd.ActionThirdAli.1
        @Override // android.os.Handler
        public void handleMessage(Message message) {
            CmdHelper.sendMessage(ActionThirdAli.this._slot, -1, null);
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
        String str = treeNode2.get(e.s);
        treeNode2.get(UnLockController.MODE);
        this._slot = i;
        this._cfg = treeNode2;
        if (!str.equals("bind") && !str.equals("login") && !str.equals("share")) {
            str.equals("pay");
        }
        CmdHelper.sendMessage(this._slot, 0, null, true);
        return 0;
    }
}
