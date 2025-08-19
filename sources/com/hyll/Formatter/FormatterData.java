package com.hyll.Formatter;

import com.hyll.Data.DataHelper;
import com.hyll.Utils.TreeNode;
import com.hyll.Utils.UtilsApp;

/* loaded from: classes2.dex */
public class FormatterData implements IFormatter {
    @Override // com.hyll.Formatter.IFormatter
    public String set(TreeNode treeNode, TreeNode treeNode2, String str) {
        return "";
    }

    @Override // com.hyll.Formatter.IFormatter
    public String type() {
        return null;
    }

    @Override // com.hyll.Formatter.IFormatter
    public String get(TreeNode treeNode, TreeNode treeNode2, String str) {
        String str2 = treeNode.get("format.struct");
        if (str2.isEmpty() || !UtilsApp.gsAppCfg().has(str2)) {
            return str;
        }
        String str3 = DataHelper.get(UtilsApp.gsAppCfg().node(str2), treeNode2);
        return str3.isEmpty() ? str : str3;
    }
}
