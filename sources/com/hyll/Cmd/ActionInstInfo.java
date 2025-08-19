package com.hyll.Cmd;

import android.util.Log;
import com.hyll.Cmd.IAction;
import com.hyll.Controller.UnLockController;
import com.hyll.Utils.TreeNode;
import com.hyll.Utils.UtilsApp;
import com.hyll.Utils.UtilsField;
import com.hyll.ViewCreator.ViewHelper;

/* loaded from: classes2.dex */
public class ActionInstInfo implements IAction, IAction.Delegate {
    protected TreeNode _cfg;
    protected String _paswd;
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
        this._cfg = treeNode2;
        this._widget = treeNode;
        this._vid = i2;
        String str = treeNode2.get("code");
        int cmdMode = UtilsField.getCmdMode(treeNode2);
        long jCurrentTimeMillis = System.currentTimeMillis() / 1000;
        treeNode3.set("inst_id", UtilsField.iid());
        Command.sendTcp(str, treeNode2, treeNode3, cmdMode, i, i2);
        return 0;
    }

    @Override // com.hyll.Cmd.IAction
    public void finish(TreeNode treeNode, TreeNode treeNode2) {
        this._cfg.get(UnLockController.MODE);
        Log.i("lzhActionMngLogin", "finish");
        TreeNode treeNodeNode = treeNode2.node("body");
        treeNodeNode.node("rows");
        if (treeNodeNode.get("devidl").isEmpty()) {
            treeNodeNode.set("devidl", "0");
        }
        if (treeNodeNode.get("devtrs").isEmpty()) {
            treeNodeNode.set("devtrs", "0");
        }
        treeNodeNode.set("idltot", (treeNodeNode.getInt("devtot") - treeNodeNode.getInt("acttot")) + "");
        treeNodeNode.set("idlcnt", (treeNodeNode.getInt("devcnt") - treeNodeNode.getInt("actcnt")) + "");
        treeNodeNode.set("idlsal", (treeNodeNode.getInt("idltot") - treeNodeNode.getInt("idlcnt")) + "");
        treeNodeNode.set("actidl", (treeNodeNode.getInt("devtot") - treeNodeNode.getInt("acttot")) + "");
        UtilsField.runtime().node("calc").copy(treeNodeNode);
        UtilsField.saveLogin();
        UtilsField.curdev();
        ViewHelper.updateField(this._vid, UtilsApp.gsRuntime());
    }

    @Override // com.hyll.Cmd.IAction.Delegate
    public void exceptinExecute(int i, TreeNode treeNode) {
        CmdHelper.sendMessage(this._slot2, i, treeNode);
    }
}
