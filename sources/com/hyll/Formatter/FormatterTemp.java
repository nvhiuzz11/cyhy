package com.hyll.Formatter;

import com.hyll.Utils.TreeNode;

/* loaded from: classes2.dex */
public class FormatterTemp implements IFormatter {
    @Override // com.hyll.Formatter.IFormatter
    public String set(TreeNode treeNode, TreeNode treeNode2, String str) {
        return null;
    }

    @Override // com.hyll.Formatter.IFormatter
    public String type() {
        return null;
    }

    @Override // com.hyll.Formatter.IFormatter
    public String get(TreeNode treeNode, TreeNode treeNode2, String str) throws NumberFormatException {
        treeNode.get("field");
        String str2 = "0.0";
        try {
            float f = Float.parseFloat(str);
            return Math.round((1.8f * f) + 32.0f) + "°F/" + Math.round(f) + "°C";
        } catch (Exception unused) {
            return str2;
        }
    }
}
