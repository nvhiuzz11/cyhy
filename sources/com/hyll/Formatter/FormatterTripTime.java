package com.hyll.Formatter;

import com.hyll.Utils.DateTime;
import com.hyll.Utils.Lang;
import com.hyll.Utils.TreeNode;

/* loaded from: classes2.dex */
public class FormatterTripTime implements IFormatter {
    @Override // com.hyll.Formatter.IFormatter
    public String set(TreeNode treeNode, TreeNode treeNode2, String str) {
        return null;
    }

    @Override // com.hyll.Formatter.IFormatter
    public String type() {
        return null;
    }

    public static String format(long j) {
        long j2 = j / 60;
        long j3 = j2 / 60;
        if (j3 / 24 > 0) {
            return String.format("%d%s%d%s%d%s", Long.valueOf(((j / 24) / 60) / 60), Lang.get("lang.common.unit.day"), Long.valueOf(((j % DateTime.secOfDay) / 60) / 60), Lang.get("lang.common.unit.hour2"), Long.valueOf((j % DateTime.secOfHour) / 60), Lang.get("lang.common.unit.minute"));
        }
        if (j3 > 0) {
            return String.format("%d%s%d%s", Long.valueOf(j3), Lang.get("lang.common.unit.hour2"), Long.valueOf((j % DateTime.secOfHour) / 60), Lang.get("lang.common.unit.minute"));
        }
        if (j2 > 0) {
            return String.format("%d%s%d%s", Long.valueOf(j2), Lang.get("lang.common.unit.minute"), Long.valueOf(j % 60), Lang.get("lang.common.unit.sec"));
        }
        return String.format("%d%s", Long.valueOf(j % 60), Lang.get("lang.common.unit.sec"));
    }

    public static String format(String str) throws NumberFormatException {
        long j;
        try {
            j = Long.parseLong(str);
        } catch (Exception unused) {
            j = 0;
        }
        return format(j);
    }

    @Override // com.hyll.Formatter.IFormatter
    public String get(TreeNode treeNode, TreeNode treeNode2, String str) {
        return str.isEmpty() ? str : format(str);
    }
}
