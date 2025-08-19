package com.hyll.Utils;

/* loaded from: classes2.dex */
public class TreeUtils {
    public static String formatLang(TreeNode treeNode, String str) {
        return format(treeNode, Lang.get(str));
    }

    public static String format(TreeNode treeNode, String str) {
        int iIndexOf = str.indexOf(123);
        if (iIndexOf < 0) {
            return str;
        }
        int i = 0;
        String str2 = "";
        while (iIndexOf >= 0) {
            int i2 = iIndexOf + 1;
            int iIndexOf2 = str.indexOf(125, i2);
            if (iIndexOf2 > 0) {
                String str3 = treeNode.get(str.substring(i2, iIndexOf2));
                String str4 = str2 + str.substring(i, i2 - 1);
                if (!str3.isEmpty()) {
                    str4 = str4 + str3;
                }
                str2 = str4;
                i = iIndexOf2 + 1;
                iIndexOf = str.indexOf(123, i);
            } else {
                return str2 + str.substring(i2);
            }
        }
        return i > 0 ? str2 + str.substring(i) : str2;
    }
}
