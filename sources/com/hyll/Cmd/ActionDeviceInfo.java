package com.hyll.Cmd;

import com.hyll.Cmd.IAction;
import com.hyll.Utils.TreeNode;
import com.hyll.Utils.UtilsField;

/* loaded from: classes2.dex */
public class ActionDeviceInfo implements IAction, IAction.Delegate {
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
        String tid = UtilsField.getTid(treeNode3);
        if (tid.isEmpty()) {
            tid = UtilsField.tid();
        }
        TreeNode device = UtilsField.getDevice(tid);
        if (device != null) {
            String str = treeNode3.get("vel_icon");
            if (!str.isEmpty()) {
                device.set("dicon", str);
            }
            String str2 = treeNode3.get("vel_lpn");
            if (!str2.isEmpty()) {
                device.set("vel_lpn", str2);
                device.set("dev_name", str2);
            }
            String str3 = treeNode3.get("dev_name");
            if (!str3.isEmpty()) {
                device.set("dev_name", str3);
            }
            String str4 = treeNode3.get("skin");
            if (!str4.isEmpty()) {
                device.set("skin", str4);
            }
            if (tid.equals(UtilsField.tid())) {
                UtilsField.updateSelDev(device);
            }
            UtilsField.saveDevs();
        }
        CmdHelper.sendMessage(i, 0, null);
        return 0;
    }
}
