package com.hyll.Cmd;

import android.util.Log;
import com.hyll.Cmd.IAction;
import com.hyll.Utils.DateTime;
import com.hyll.Utils.TreeNode;
import com.hyll.Utils.UtilsField;
import com.hyll.export.UtilsVar;

/* loaded from: classes2.dex */
public class ActionDevicePushReg implements IAction, IAction.Delegate {
    public static ActionDevicePushReg gsActionPushReg;
    TreeNode _cfg;
    int _slot;
    int _vid;

    @Override // com.hyll.Cmd.IAction.Delegate
    public void beginExecute(int i, TreeNode treeNode) {
    }

    @Override // com.hyll.Cmd.IAction.Delegate
    public void endExecute(int i, TreeNode treeNode) {
    }

    @Override // com.hyll.Cmd.IAction
    public String type() {
        return "";
    }

    public static ActionDevicePushReg instance() {
        if (gsActionPushReg == null) {
            gsActionPushReg = new ActionDevicePushReg();
        }
        return gsActionPushReg;
    }

    @Override // com.hyll.Cmd.IAction
    public int execute(TreeNode treeNode, TreeNode treeNode2, TreeNode treeNode3, int i, int i2) {
        String pushReg = UtilsField.getPushReg();
        this._cfg = treeNode2;
        this._slot = CmdHelper.getSlot(this, false);
        this._vid = i2;
        UtilsField.getPushInfo();
        if (!UtilsVar.sendPushToken()) {
            return 0;
        }
        if (UtilsField.uid().isEmpty()) {
            Log.e("lzhAction", "ActionPushReg not login" + UtilsVar.pushToken());
            return 0;
        }
        Log.e("lzhAction", "ActionPushReg login" + UtilsVar.pushToken());
        if (treeNode3 == null || treeNode3.get("pushid").isEmpty()) {
            treeNode3 = new TreeNode();
        }
        TreeNode treeNode4 = treeNode3;
        treeNode4.set("luid", UtilsField.uid());
        treeNode4.set("pushchnl", UtilsVar.pushChnl());
        treeNode4.set("pushid", UtilsVar.pushToken());
        treeNode4.set("timezone", DateTime.timezone() + "");
        Log.e("lzhuid : %s", pushReg);
        Command.sendTcp("102106", treeNode2, treeNode4, 1, this._slot, i2);
        return 0;
    }

    @Override // com.hyll.Cmd.IAction
    public void finish(TreeNode treeNode, TreeNode treeNode2) {
        UtilsVar.setPushTokenSend();
        Log.e("pushupd", UtilsVar.pushChnl());
    }

    @Override // com.hyll.Cmd.IAction.Delegate
    public void finishExecute(int i, TreeNode treeNode) {
        CmdHelper.delSlot(this._slot);
    }

    @Override // com.hyll.Cmd.IAction.Delegate
    public void exceptinExecute(int i, TreeNode treeNode) {
        CmdHelper.delSlot(this._slot);
    }
}
