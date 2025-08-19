package com.hyll.Cmd;

import com.hyll.Cmd.IAction;
import com.hyll.Controller.ConfigActivity;
import com.hyll.Controller.UnLockController;
import com.hyll.Utils.TreeNode;
import com.lzy.okgo.model.HttpHeaders;

/* loaded from: classes2.dex */
public class ActionSliding implements IAction, IAction.Delegate {
    protected TreeNode _cfg;
    protected int _slot;
    protected int _vid;

    @Override // com.hyll.Cmd.IAction.Delegate
    public void beginExecute(int i, TreeNode treeNode) {
    }

    @Override // com.hyll.Cmd.IAction.Delegate
    public void endExecute(int i, TreeNode treeNode) {
    }

    @Override // com.hyll.Cmd.IAction
    public void finish(TreeNode treeNode, TreeNode treeNode2) {
    }

    @Override // com.hyll.Cmd.IAction
    public String type() {
        return "if";
    }

    @Override // com.hyll.Cmd.IAction
    public int execute(TreeNode treeNode, TreeNode treeNode2, TreeNode treeNode3, int i, int i2) {
        String str = treeNode2.get(UnLockController.MODE);
        this._cfg = treeNode2;
        this._slot = i;
        this._vid = i2;
        if (str.equals(HttpHeaders.HEAD_VALUE_CONNECTION_CLOSE)) {
            ConfigActivity._mainAct.closeMenu(treeNode2.get("animated").equals("1"));
        } else if (str.equals("open")) {
            ConfigActivity._mainAct.openMenu();
        } else if (str.equals("sw")) {
            ConfigActivity._mainAct.switchMenu();
        }
        CmdHelper.sendMessage(i, 0, null);
        return 0;
    }

    @Override // com.hyll.Cmd.IAction.Delegate
    public void finishExecute(int i, TreeNode treeNode) {
        CmdHelper.sendMessage(this._slot, i, treeNode);
    }

    @Override // com.hyll.Cmd.IAction.Delegate
    public void exceptinExecute(int i, TreeNode treeNode) {
        CmdHelper.sendMessage(this._slot, i, treeNode);
    }
}
