package com.hyll.Formatter;

import com.hyll.Utils.FileUtils;
import com.hyll.Utils.Lang;
import com.hyll.Utils.TreeNode;

/* loaded from: classes2.dex */
public class FormatterAiraddsub implements IFormatter {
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
        String str2 = treeNode.get("format.mode");
        String str3 = treeNode.get("format.dict");
        String str4 = Lang.get(str3 + FileUtils.FILE_EXTENSION_SEPARATOR + str);
        if (str4.isEmpty()) {
            if (str.isEmpty()) {
                String str5 = Lang.get(str3 + ".empty");
                if (!str5.isEmpty()) {
                    return str5;
                }
            }
            str4 = Lang.get(str3 + ".default");
        }
        if (!str4.isEmpty()) {
            str = str4;
        }
        int i = 0;
        try {
            i = Integer.parseInt(str);
        } catch (Exception unused) {
        }
        if (str2.equals("add")) {
            i++;
        } else if (str2.equals("sub")) {
            i--;
        }
        return i + "";
    }
}
