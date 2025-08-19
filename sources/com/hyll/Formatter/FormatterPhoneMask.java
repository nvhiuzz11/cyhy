package com.hyll.Formatter;

import com.hyll.Utils.TreeNode;

/* loaded from: classes2.dex */
public class FormatterPhoneMask implements IFormatter {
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
        int length = str.length();
        if (length > 8 && length < 30) {
            return str.substring(0, 3) + "*********************************************".substring(0, length - 5) + str.substring(length - 2);
        }
        if (length < 6 || length >= 30) {
            return str;
        }
        return str.substring(0, 2) + "*********************************************".substring(0, length - 4) + str.substring(length - 2);
    }
}
