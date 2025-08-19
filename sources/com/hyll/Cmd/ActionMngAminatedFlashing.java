package com.hyll.Cmd;

import com.hyll.Cmd.IAction;
import com.hyll.Utils.TreeNode;
import com.hyll.ViewCreator.IViewCreator;
import com.hyll.ViewCreator.ViewHelper;
import java.util.Iterator;
import java.util.List;

/* loaded from: classes2.dex */
public class ActionMngAminatedFlashing implements IAction, IAction.Delegate {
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
        String str = treeNode2.get("bind");
        int i3 = treeNode2.getInt("loop");
        int i4 = (int) (treeNode2.getFloat("delay") * 1000.0f);
        List<IViewCreator> creator2 = ViewHelper.getCreator2(i2, str);
        if (creator2 != null) {
            Iterator<IViewCreator> it = creator2.iterator();
            while (it.hasNext()) {
                it.next().flashing(i3, i4);
            }
        }
        CmdHelper.sendMessage(i, 0, null);
        return 0;
    }
}
