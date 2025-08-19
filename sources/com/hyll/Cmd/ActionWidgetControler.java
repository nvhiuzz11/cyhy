package com.hyll.Cmd;

import android.content.res.Resources;
import com.hyll.Cmd.IAction;
import com.hyll.Controller.ControllerHelper;
import com.hyll.Utils.Callback;
import com.hyll.Utils.TreeNode;

/* loaded from: classes2.dex */
public class ActionWidgetControler implements IAction, IAction.Delegate {
    static Callback.Alert alertCallback = new Callback.Alert() { // from class: com.hyll.Cmd.ActionWidgetControler.1
        @Override // com.hyll.Utils.Callback.Alert
        public void execute(int i) {
        }
    };
    protected TreeNode _cfg;
    protected int _slot;
    protected int _slot2;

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
        return "fldcmp";
    }

    @Override // com.hyll.Cmd.IAction
    public int execute(TreeNode treeNode, TreeNode treeNode2, TreeNode treeNode3, int i, int i2) throws Resources.NotFoundException {
        boolean z = true;
        if (!treeNode2.get("animated").isEmpty() && treeNode2.getInt("animated") <= 0) {
            z = false;
        }
        ControllerHelper.widgetControler(treeNode2, i2, z);
        CmdHelper.sendMessage(i, 0, null);
        return 0;
    }
}
