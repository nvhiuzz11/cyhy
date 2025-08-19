package com.hyll.Cmd;

import com.hyll.Cmd.IAction;
import com.hyll.Controller.ControllerHelper;
import com.hyll.Controller.UnLockController;
import com.hyll.Utils.Callback;
import com.hyll.Utils.TreeNode;
import com.hyll.Utils.UtilsApp;
import com.hyll.Utils.UtilsField;

/* loaded from: classes2.dex */
public class ActionSaveState implements IAction, IAction.Delegate {
    static Callback.Alert alertCallback = new Callback.Alert() { // from class: com.hyll.Cmd.ActionSaveState.1
        @Override // com.hyll.Utils.Callback.Alert
        public void execute(int i) {
        }
    };
    protected TreeNode _cfg;
    protected int _slot;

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
        return "fldcmp";
    }

    @Override // com.hyll.Cmd.IAction
    public int execute(TreeNode treeNode, TreeNode treeNode2, TreeNode treeNode3, int i, int i2) {
        TreeNode state;
        String str = treeNode2.get(UnLockController.MODE);
        this._cfg = treeNode2;
        this._slot = i;
        if (treeNode3 == null) {
            CmdHelper.sendMessage(i, 0, null);
            return 0;
        }
        if (str.equals("acct")) {
            state = UtilsApp.getAcct();
        } else {
            state = UtilsApp.getState();
        }
        if (treeNode3.has("status")) {
            state.copy(treeNode3.node("status"));
        } else {
            state.copy(treeNode3);
        }
        UtilsField.save();
        CmdHelper.sendMessage(this._slot, 0, null);
        ControllerHelper.sendUpdate(0, treeNode3);
        return 0;
    }

    @Override // com.hyll.Cmd.IAction.Delegate
    public void exceptinExecute(int i, TreeNode treeNode) {
        CmdHelper.sendMessage(this._slot, i, treeNode);
    }
}
