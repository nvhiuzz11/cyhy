package com.hyll.Formatter;

import com.hyll.Utils.TreeNode;

/* loaded from: classes2.dex */
public class FormatterLatLng implements IFormatter {
    @Override // com.hyll.Formatter.IFormatter
    public String set(TreeNode treeNode, TreeNode treeNode2, String str) {
        return null;
    }

    @Override // com.hyll.Formatter.IFormatter
    public String type() {
        return null;
    }

    @Override // com.hyll.Formatter.IFormatter
    public String get(TreeNode treeNode, TreeNode treeNode2, String str) {
        String str2 = treeNode.get("format.lat");
        String str3 = treeNode.get("format.lng");
        String str4 = treeNode.get("format.addr");
        if (!treeNode2.get(str4).isEmpty()) {
            return treeNode2.get(str4);
        }
        if (str2.isEmpty()) {
            str2 = "lat";
        }
        if (str3.isEmpty()) {
            str3 = "lng";
        }
        String str5 = treeNode2.get(str2);
        return str5.isEmpty() ? "" : str5 + "," + treeNode2.get(str3);
    }
}
