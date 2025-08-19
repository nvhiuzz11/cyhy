package com.hyll.Cmd;

import com.hyll.Cmd.IAction;
import com.hyll.Controller.ControllerHelper;
import com.hyll.Utils.TreeNode;
import com.hyll.Utils.UtilsApp;

/* loaded from: classes2.dex */
public class ActionTransSet implements IAction, IAction.Delegate {
    TreeNode _cfg;
    int _slot;
    int _vid;

    @Override // com.hyll.Cmd.IAction.Delegate
    public void beginExecute(int i, TreeNode treeNode) {
    }

    @Override // com.hyll.Cmd.IAction.Delegate
    public void endExecute(int i, TreeNode treeNode) {
    }

    @Override // com.hyll.Cmd.IAction.Delegate
    public void exceptinExecute(int i, TreeNode treeNode) {
    }

    @Override // com.hyll.Cmd.IAction
    public void finish(TreeNode treeNode, TreeNode treeNode2) {
    }

    @Override // com.hyll.Cmd.IAction.Delegate
    public void finishExecute(int i, TreeNode treeNode) {
    }

    @Override // com.hyll.Cmd.IAction
    public String type() {
        return "";
    }

    @Override // com.hyll.Cmd.IAction
    public int execute(TreeNode treeNode, TreeNode treeNode2, TreeNode treeNode3, int i, int i2) {
        String str = treeNode2.get("field");
        if (treeNode3 != null && !str.isEmpty()) {
            UtilsApp.gsTrans().node(str).replace(treeNode3);
            ControllerHelper.sendUpdate(0, null);
        }
        CmdHelper.sendMessage(i, 0, null);
        return 0;
    }
}
