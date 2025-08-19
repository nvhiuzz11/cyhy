package com.hyll.Cmd;

import com.hyll.Utils.TreeNode;
import com.hyll.ViewCreator.ViewHelper;

/* loaded from: classes2.dex */
public class ActionDateRange implements IAction {
    protected TreeNode _cfg;
    int _slot;
    int _vid;

    @Override // com.hyll.Cmd.IAction
    public void finish(TreeNode treeNode, TreeNode treeNode2) {
    }

    @Override // com.hyll.Cmd.IAction
    public String type() {
        return "delay";
    }

    @Override // com.hyll.Cmd.IAction
    public int execute(TreeNode treeNode, TreeNode treeNode2, TreeNode treeNode3, int i, int i2) {
        long j = treeNode2.getLong("bgdt");
        long j2 = treeNode2.getLong("eddt");
        String str = treeNode2.get("bgfield");
        String str2 = treeNode2.get("edfield");
        long jCurrentTimeMillis = System.currentTimeMillis() / 1000;
        TreeNode treeNode4 = new TreeNode();
        this._cfg = treeNode2;
        this._slot = i;
        this._vid = i2;
        if (str.isEmpty() || str2.isEmpty()) {
            CmdHelper.sendMessage(this._slot, 0, null);
            return 0;
        }
        ViewHelper.setField(i2, treeNode4);
        treeNode4.set(str, (j + jCurrentTimeMillis) + "");
        treeNode4.set(str2, (jCurrentTimeMillis + j2) + "");
        ViewHelper.updateField(i2, treeNode4);
        CmdHelper.sendMessage(this._slot, 0, null);
        return 0;
    }
}
