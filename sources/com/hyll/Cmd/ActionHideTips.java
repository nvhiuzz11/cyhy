package com.hyll.Cmd;

import com.hyll.Activity.MainActivity;
import com.hyll.Utils.TreeNode;

/* loaded from: classes2.dex */
public class ActionHideTips implements IAction {
    protected TreeNode _cfg;
    protected int _slot;

    @Override // com.hyll.Cmd.IAction
    public void finish(TreeNode treeNode, TreeNode treeNode2) {
    }

    @Override // com.hyll.Cmd.IAction
    public String type() {
        return "fldcmp";
    }

    @Override // com.hyll.Cmd.IAction
    public int execute(TreeNode treeNode, TreeNode treeNode2, TreeNode treeNode3, int i, int i2) {
        this._cfg = treeNode2;
        this._slot = i;
        MainActivity._mainAct.hideTips(true, 666);
        return 0;
    }
}
