package com.hyll.Cmd;

import android.util.Log;
import com.hyll.Cmd.IAction;
import com.hyll.Utils.TreeNode;
import com.hyll.Utils.UtilsField;

/* loaded from: classes2.dex */
public class ActionDeviceListTerm implements IAction, IAction.Delegate {
    static long _lastqry;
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

    @Override // com.hyll.Cmd.IAction.Delegate
    public void finishExecute(int i, TreeNode treeNode) {
    }

    @Override // com.hyll.Cmd.IAction
    public String type() {
        return "";
    }

    @Override // com.hyll.Cmd.IAction
    public int execute(TreeNode treeNode, TreeNode treeNode2, TreeNode treeNode3, int i, int i2) {
        this._slot = i;
        this._vid = i2;
        if (UtilsField.ssk().isEmpty() || UtilsField.uid().isEmpty()) {
            CmdHelper.delSlot(i);
            return 0;
        }
        if (System.currentTimeMillis() - _lastqry > 20000) {
            _lastqry = System.currentTimeMillis();
            Command.sendTcp(treeNode2.get("code"), treeNode2, treeNode3, 1, i, i2);
            return 0;
        }
        CmdHelper.delSlot(i);
        return 0;
    }

    @Override // com.hyll.Cmd.IAction
    public void finish(TreeNode treeNode, TreeNode treeNode2) {
        if (treeNode2 == null) {
            Log.i("lzhActionMngLogin", "null");
            return;
        }
        TreeNode treeNodeNode = treeNode2.node("body").node("rows");
        if (treeNodeNode.size() > 0) {
            UtilsField.updateDevs(treeNodeNode);
            CmdHelper.delSlot(this._slot);
        }
    }
}
