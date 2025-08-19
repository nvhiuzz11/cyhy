package com.hyll.Cmd;

import com.hyll.Utils.TreeNode;
import com.hyll.Utils.UtilsApp;
import com.hyll.Utils.UtilsField;

/* loaded from: classes2.dex */
public class ActionMapAddr implements IAction {
    protected TreeNode _cfg;
    protected int _slot;

    private void openGaodeMapToGuide() {
    }

    @Override // com.hyll.Cmd.IAction
    public void finish(TreeNode treeNode, TreeNode treeNode2) {
    }

    @Override // com.hyll.Cmd.IAction
    public String type() {
        return "fldcmp";
    }

    @Override // com.hyll.Cmd.IAction
    public int execute(TreeNode treeNode, TreeNode treeNode2, TreeNode treeNode3, int i, int i2) {
        TreeNode treeNodeCurdev = UtilsField.curdev();
        long jCurrentTimeMillis = System.currentTimeMillis() / 1000;
        if (treeNodeCurdev != null && jCurrentTimeMillis - treeNodeCurdev.getLong("geotime") > 5) {
            String str = treeNodeCurdev.get("alat");
            String str2 = treeNodeCurdev.get("alng");
            String str3 = treeNodeCurdev.get("lloc.lat");
            String str4 = treeNodeCurdev.get("lloc.lng");
            if (!str.equals(str3) || !str2.equals(str4) || treeNodeCurdev.get("lloc.addr").isEmpty()) {
                treeNodeCurdev.set("geotime", jCurrentTimeMillis + "");
                UtilsApp.gsSwap().set("geo.lat", treeNodeCurdev.get("lloc.lat"));
                UtilsApp.gsSwap().set("geo.lng", treeNodeCurdev.get("lloc.lng"));
                UtilsApp.gsSwap().set("geo.tid", treeNodeCurdev.get("tid"));
                SendAction.queryAddr();
            }
        }
        CmdHelper.sendMessage(this._slot, 0, null, true);
        return 0;
    }
}
