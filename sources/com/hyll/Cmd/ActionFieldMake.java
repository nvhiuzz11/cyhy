package com.hyll.Cmd;

import com.hyll.Utils.TreeNode;
import com.hyll.Utils.UtilsApp;
import com.hyll.Utils.UtilsField;

/* loaded from: classes2.dex */
public class ActionFieldMake implements IAction {
    protected TreeNode _cfg;
    protected int _slot;
    protected int _vid;

    @Override // com.hyll.Cmd.IAction
    public void finish(TreeNode treeNode, TreeNode treeNode2) {
    }

    @Override // com.hyll.Cmd.IAction
    public String type() {
        return "fldmake";
    }

    @Override // com.hyll.Cmd.IAction
    public int execute(TreeNode treeNode, TreeNode treeNode2, TreeNode treeNode3, int i, int i2) {
        String str = treeNode2.get("code");
        String str2 = treeNode2.get("field");
        if (str2.isEmpty()) {
            CmdHelper.sendMessage(i, 0, null);
            return 0;
        }
        if (str.equals("303420")) {
            treeNode3.set(str2, String.format("%08X", Long.valueOf(Long.parseLong(((("00" + treeNode3.getBoolStr("hornalert") + treeNode3.getBoolStr("autolock") + treeNode3.getBoolStr("flushlight") + "1" + treeNode3.getBoolStr("reparemode") + treeNode3.getBoolStr("autolock")) + "0000000" + treeNode3.getBoolStr("localmode")) + "00000000") + "00000000", 2))));
        } else if (str.equals("303552")) {
            treeNode3.set(str2, String.format("%02X", Long.valueOf(Long.parseLong("" + treeNode3.getBoolStr("301203") + treeNode3.getBoolStr("301205") + treeNode3.getBoolStr("301204") + treeNode3.getBoolStr("301202") + treeNode3.getBoolStr("301201") + "1", 2))));
        } else if (str.equals("303553")) {
            treeNode3.set(str2, String.format("%04X", Long.valueOf(Long.parseLong("" + treeNode3.getBoolStr("301511") + treeNode3.getBoolStr("301606") + treeNode3.getBoolStr("301509") + treeNode3.getBoolStr("301603") + treeNode3.getBoolStr("301602") + treeNode3.getBoolStr("301601") + treeNode3.getBoolStr("301610") + treeNode3.getBoolStr("301611") + treeNode3.getBoolStr("301503") + treeNode3.getBoolStr("301502") + treeNode3.getBoolStr("301501") + "00" + treeNode3.getBoolStr("301507") + treeNode3.getBoolStr("301302") + treeNode3.getBoolStr("301506"), 2))));
        } else if (str.equals("303421")) {
            treeNode3.set("field1", String.format("%02X", Long.valueOf(Long.parseLong("" + treeNode3.getBoolStr("findsound") + treeNode3.getBoolStr("findlight") + treeNode3.getBoolStr("lockvoic") + treeNode3.getBoolStr("ulkdwnd") + treeNode3.getBoolStr("lckuwnd") + treeNode3.getBoolStr("okeyuwnd") + treeNode3.getBoolStr("lockuwnd") + treeNode3.getBoolStr("blepke") + "0000" + treeNode3.getBoolStr("blesw") + treeNode3.getBoolStr("gpson") + treeNode3.getBoolStr("gpunlock") + treeNode3.getBoolStr("gdlock"), 2))));
        } else if (str.equals("100071")) {
            TreeNode treeNodeGsRuntime = UtilsApp.gsRuntime();
            treeNode3.set("role_mark", UtilsField.getAppSetting());
            treeNode3.node("config").set("cfg_dtl", "1");
            treeNode3.node("config").copy(treeNodeGsRuntime.node("config"));
        }
        CmdHelper.sendMessage(i, 0, null);
        return 0;
    }
}
