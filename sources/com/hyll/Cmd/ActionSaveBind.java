package com.hyll.Cmd;

import com.alipay.sdk.m.p0.b;
import com.hyll.Cmd.IAction;
import com.hyll.Controller.ConfigActivity;
import com.hyll.Controller.UnLockController;
import com.hyll.Utils.Callback;
import com.hyll.Utils.MyApplication;
import com.hyll.Utils.PowerSaver;
import com.hyll.Utils.TreeNode;
import com.hyll.Utils.UtilsField;
import com.hyll.ViewCreator.ViewHelper;
import com.hyll.export.UtilsVar;

/* loaded from: classes2.dex */
public class ActionSaveBind implements IAction, IAction.Delegate {
    static Callback.Alert alertCallback = new Callback.Alert() { // from class: com.hyll.Cmd.ActionSaveBind.1
        @Override // com.hyll.Utils.Callback.Alert
        public void execute(int i) {
        }
    };
    protected TreeNode _cfg;
    protected int _slot;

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
    public int execute(TreeNode treeNode, TreeNode treeNode2, TreeNode treeNode3, int i, int i2) throws IllegalStateException {
        this._cfg = treeNode2;
        this._slot = i;
        TreeNode treeNode4 = new TreeNode();
        String str = treeNode2.get(UnLockController.MODE);
        if (str.equals(UnLockController.MODE_SET)) {
            ViewHelper.setBind(i2, treeNode2, treeNode2.get(b.d));
            ViewHelper.setField(i2, treeNode4);
            ViewHelper.updateField(i2, treeNode4);
            CmdHelper.sendMessage(this._slot, 0, null);
        }
        if (str.equals("blepower")) {
            PowerSaver.powerSaverIntent(ConfigActivity.topActivity());
        } else if (str.equals("blebgforce")) {
            ViewHelper.setBind(i2, treeNode2, treeNode2.get(b.d));
            ViewHelper.setField(i2, treeNode4);
            ViewHelper.updateField(i2, treeNode4);
            CmdHelper.sendMessage(this._slot, 0, null);
            MyApplication.startBleBgForce();
        } else if (str.equals("bledoze")) {
            PowerSaver.requestChangeBatteryOptimizations();
        } else if (str.equals("blerolechk")) {
            PowerSaver.StartPowerSaverIntent(ConfigActivity.topActivity());
        } else if (str.equals("bleautorun")) {
            PowerSaver.jumpStartInterface(ConfigActivity.topActivity());
        } else if (str.equals("initsave")) {
            UtilsVar.setString("field." + treeNode2.get("initsave"), treeNode3.get(treeNode2.get("field")));
        } else {
            ViewHelper.saveBindField(i2);
            UtilsField.save();
            CmdHelper.sendMessage(this._slot, 0, null);
        }
        return 0;
    }

    @Override // com.hyll.Cmd.IAction.Delegate
    public void exceptinExecute(int i, TreeNode treeNode) {
        CmdHelper.sendMessage(this._slot, i, treeNode);
    }
}
