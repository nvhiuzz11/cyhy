package com.hyll.Cmd;

import com.hyll.Cmd.IAction;
import com.hyll.Utils.TreeNode;
import com.hyll.Utils.UtilsField;

/* loaded from: classes2.dex */
public class ActionDeviceSetStatus implements IAction, IAction.Delegate {
    TreeNode _cfg;
    int _slot;
    int _vid;
    int _wait;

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

    @Override // com.hyll.Cmd.IAction
    public String type() {
        return "";
    }

    @Override // com.hyll.Cmd.IAction
    public int execute(TreeNode treeNode, TreeNode treeNode2, TreeNode treeNode3, int i, int i2) throws NumberFormatException {
        TreeNode treeNodeCurdev = UtilsField.curdev();
        System.currentTimeMillis();
        this._slot = i;
        this._cfg = treeNode2;
        if (treeNodeCurdev != null) {
            if (UtilsField.getDevType(treeNodeCurdev).contains("AS")) {
                setAsd(treeNode, treeNode2, treeNode3, i, i2);
            } else {
                setComm(treeNode, treeNode2, treeNode3, i, i2);
            }
        }
        CmdHelper.sendMessage(this._slot, 0, null);
        return 0;
    }

    /* JADX WARN: Removed duplicated region for block: B:135:0x0601  */
    /* JADX WARN: Removed duplicated region for block: B:188:0x0884  */
    /* JADX WARN: Removed duplicated region for block: B:191:0x08b6  */
    /* JADX WARN: Removed duplicated region for block: B:202:0x090c  */
    /* JADX WARN: Removed duplicated region for block: B:30:0x0120  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public int setComm(com.hyll.Utils.TreeNode r32, com.hyll.Utils.TreeNode r33, com.hyll.Utils.TreeNode r34, int r35, int r36) throws java.lang.NumberFormatException {
        /*
            Method dump skipped, instructions count: 2365
            To view this dump change 'Code comments level' option to 'DEBUG'
        */
        throw new UnsupportedOperationException("Method not decompiled: com.hyll.Cmd.ActionDeviceSetStatus.setComm(com.hyll.Utils.TreeNode, com.hyll.Utils.TreeNode, com.hyll.Utils.TreeNode, int, int):int");
    }

    /* JADX WARN: Removed duplicated region for block: B:160:0x084d  */
    /* JADX WARN: Removed duplicated region for block: B:163:0x087f  */
    /* JADX WARN: Removed duplicated region for block: B:174:0x08d5  */
    /* JADX WARN: Removed duplicated region for block: B:175:0x08d7  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public int setAsd(com.hyll.Utils.TreeNode r30, com.hyll.Utils.TreeNode r31, com.hyll.Utils.TreeNode r32, int r33, int r34) throws java.lang.NumberFormatException {
        /*
            Method dump skipped, instructions count: 2312
            To view this dump change 'Code comments level' option to 'DEBUG'
        */
        throw new UnsupportedOperationException("Method not decompiled: com.hyll.Cmd.ActionDeviceSetStatus.setAsd(com.hyll.Utils.TreeNode, com.hyll.Utils.TreeNode, com.hyll.Utils.TreeNode, int, int):int");
    }

    @Override // com.hyll.Cmd.IAction.Delegate
    public void finishExecute(int i, TreeNode treeNode) {
        CmdHelper.sendMessage(this._slot, 0, null);
    }
}
