package com.hyll.Cmd;

import com.hyll.Cmd.IAction;
import com.hyll.Utils.DateTime;
import com.hyll.Utils.TreeNode;
import com.hyll.Utils.UtilsField;
import com.hyll.export.UtilsVar;
import com.hyll.payment.PayUtils;

/* loaded from: classes2.dex */
public class ActionDeviceExpire implements IAction, IAction.Delegate {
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
        if (treeNode3 == null) {
            return -1;
        }
        TreeNode treeNodeNode = treeNode3.node("rows");
        if (treeNode3.get("module").equals("1")) {
            UtilsField.updateModules(UtilsField.tid(), treeNodeNode);
        } else {
            UtilsField.updateExpire(treeNodeNode);
            PayUtils.checkExpire();
        }
        CmdHelper.sendMessage(i, 0, null);
        UtilsVar.setExpireQry(DateTime.format("Ymd"));
        return 0;
    }
}
