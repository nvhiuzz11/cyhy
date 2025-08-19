package com.hyll.Cmd;

import android.util.Log;
import com.hyll.Cmd.IAction;
import com.hyll.Controller.UnLockController;
import com.hyll.Utils.TreeNode;
import com.hyll.Utils.UtilsField;

/* loaded from: classes2.dex */
public class ActionInstLoadDevs implements IAction, IAction.Delegate {
    protected TreeNode _cfg;
    protected int _slot;
    protected int _slot2;
    protected int _vid;
    TreeNode _widget;

    @Override // com.hyll.Cmd.IAction.Delegate
    public void beginExecute(int i, TreeNode treeNode) {
    }

    @Override // com.hyll.Cmd.IAction.Delegate
    public void endExecute(int i, TreeNode treeNode) {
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
        String str = treeNode2.get(UnLockController.MODE);
        String str2 = treeNode2.get("code");
        this._cfg = treeNode2;
        this._widget = treeNode;
        int cmdMode = UtilsField.getCmdMode(treeNode2);
        if (str.equals("update")) {
            Command.sendTcp(str2, treeNode2, treeNode3, cmdMode, i, i2);
            return 0;
        }
        Command.sendTcp(str2, treeNode2, treeNode3, cmdMode, i, i2);
        return 0;
    }

    @Override // com.hyll.Cmd.IAction
    public void finish(TreeNode treeNode, TreeNode treeNode2) {
        String str = this._cfg.get(UnLockController.MODE);
        Log.i("lzhActionMngLogin", "finish");
        if (str.equals("update")) {
            return;
        }
        if (treeNode2 == null) {
            Log.i("lzhActionMngLogin", "null");
            return;
        }
        TreeNode treeNodeNode = treeNode2.node("body");
        TreeNode treeNode3 = new TreeNode();
        treeNode3.replace(treeNodeNode.node("rows"));
        UtilsField.updateDevs(treeNode3);
        UtilsField.setDefaultTid();
        CmdHelper.runUpdateState();
    }

    @Override // com.hyll.Cmd.IAction.Delegate
    public void exceptinExecute(int i, TreeNode treeNode) {
        CmdHelper.sendMessage(this._slot2, i, treeNode);
    }
}
