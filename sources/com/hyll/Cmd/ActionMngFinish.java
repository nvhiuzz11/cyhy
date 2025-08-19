package com.hyll.Cmd;

import android.content.res.Resources;
import com.alipay.sdk.m.x.d;
import com.hyll.Activity.MainActivity;
import com.hyll.Cmd.IAction;
import com.hyll.Controller.ConfigActivity;
import com.hyll.Controller.ControllerHelper;
import com.hyll.Controller.UnLockController;
import com.hyll.Utils.TreeNode;
import com.hyll.Utils.UtilsField;

/* loaded from: classes2.dex */
public class ActionMngFinish implements IAction, IAction.Delegate {
    protected TreeNode _cfg;
    protected int _slot;
    protected int _slot2;

    @Override // com.hyll.Cmd.IAction.Delegate
    public void beginExecute(int i, TreeNode treeNode) {
    }

    @Override // com.hyll.Cmd.IAction.Delegate
    public void endExecute(int i, TreeNode treeNode) {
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
        if (treeNode2.get(UnLockController.MODE).equals(d.z)) {
            MainActivity._mainAct.finish();
            System.exit(0);
            CmdHelper.sendMessage(i, 0, null);
            return 0;
        }
        if (UtilsField.bleMode()) {
            CmdHelper.sendMessage(i, 0, null);
            return 0;
        }
        if (treeNode2.get("popall").equals("1")) {
            MainActivity._mainAct.popAllController();
            CmdHelper.sendMessage(i, 0, null);
        } else {
            if (treeNode2.has("animated")) {
                treeNode2.getInt("animated");
            }
            if (treeNode2.get(UnLockController.MODE).equals("widget")) {
                ConfigActivity.topActivity().removeWidget();
            } else {
                ControllerHelper.popControler(true);
            }
            CmdHelper.sendMessage(i, 0, null);
        }
        return 0;
    }

    @Override // com.hyll.Cmd.IAction.Delegate
    public void exceptinExecute(int i, TreeNode treeNode) {
        CmdHelper.sendMessage(this._slot2, i, treeNode);
    }
}
