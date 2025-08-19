package com.hyll.Formatter;

import com.hyll.Utils.TreeNode;

/* loaded from: classes2.dex */
public class FormatterKmMile implements IFormatter {
    @Override // com.hyll.Formatter.IFormatter
    public String set(TreeNode treeNode, TreeNode treeNode2, String str) {
        return null;
    }

    @Override // com.hyll.Formatter.IFormatter
    public String type() {
        return null;
    }

    /* JADX WARN: Removed duplicated region for block: B:21:0x0068  */
    /* JADX WARN: Removed duplicated region for block: B:36:? A[RETURN, SYNTHETIC] */
    @Override // com.hyll.Formatter.IFormatter
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public java.lang.String get(com.hyll.Utils.TreeNode r8, com.hyll.Utils.TreeNode r9, java.lang.String r10) {
        /*
            r7 = this;
            java.lang.String r9 = "format.unit"
            java.lang.String r9 = r8.get(r9)
            java.lang.String r0 = "format.rate"
            float r8 = r8.getFloat(r0)
            double r0 = (double) r8
            r2 = 4487126258331716666(0x3e45798ee2308c3a, double:1.0E-8)
            int r0 = (r0 > r2 ? 1 : (r0 == r2 ? 0 : -1))
            if (r0 >= 0) goto L18
            r8 = 1065353216(0x3f800000, float:1.0)
        L18:
            r0 = 0
            r1 = 1
            java.lang.String r2 = "role.devrole.303624"
            java.lang.String r2 = com.hyll.Data.DataHelper.getcfg(r2)     // Catch: java.lang.Exception -> L5f
            java.lang.String r3 = "1"
            boolean r2 = r2.equals(r3)     // Catch: java.lang.Exception -> L5f
            if (r2 == 0) goto L2a
            r2 = r1
            goto L2b
        L2a:
            r2 = r0
        L2b:
            float r10 = java.lang.Float.parseFloat(r10)     // Catch: java.lang.Exception -> L5e
            float r10 = r10 * r8
            java.lang.String r8 = "%.0f"
            if (r2 != r1) goto L4d
            double r3 = (double) r10
            r5 = 4603772033684911044(0x3fe3e245d6aab3c4, double:0.621371192237)
            double r3 = r3 * r5
            float r10 = (float) r3
            java.util.Locale r3 = java.util.Locale.getDefault()     // Catch: java.lang.Exception -> L5e
            java.lang.Object[] r4 = new java.lang.Object[r1]     // Catch: java.lang.Exception -> L5e
            java.lang.Float r10 = java.lang.Float.valueOf(r10)     // Catch: java.lang.Exception -> L5e
            r4[r0] = r10     // Catch: java.lang.Exception -> L5e
            java.lang.String r8 = java.lang.String.format(r3, r8, r4)     // Catch: java.lang.Exception -> L5e
            goto L62
        L4d:
            java.util.Locale r3 = java.util.Locale.getDefault()     // Catch: java.lang.Exception -> L5e
            java.lang.Object[] r4 = new java.lang.Object[r1]     // Catch: java.lang.Exception -> L5e
            java.lang.Float r10 = java.lang.Float.valueOf(r10)     // Catch: java.lang.Exception -> L5e
            r4[r0] = r10     // Catch: java.lang.Exception -> L5e
            java.lang.String r8 = java.lang.String.format(r3, r8, r4)     // Catch: java.lang.Exception -> L5e
            goto L62
        L5e:
            r0 = r2
        L5f:
            java.lang.String r8 = ""
            r2 = r0
        L62:
            boolean r10 = r8.isEmpty()
            if (r10 != 0) goto Lc3
            java.lang.String r10 = "speed"
            boolean r9 = r9.equals(r10)
            if (r9 == 0) goto L9a
            if (r2 != r1) goto L86
            java.lang.StringBuilder r9 = new java.lang.StringBuilder
            r9.<init>()
            java.lang.StringBuilder r8 = r9.append(r8)
            java.lang.String r9 = "mi/H"
            java.lang.StringBuilder r8 = r8.append(r9)
            java.lang.String r8 = r8.toString()
            goto Lc3
        L86:
            java.lang.StringBuilder r9 = new java.lang.StringBuilder
            r9.<init>()
            java.lang.StringBuilder r8 = r9.append(r8)
            java.lang.String r9 = "KM/H"
            java.lang.StringBuilder r8 = r8.append(r9)
            java.lang.String r8 = r8.toString()
            goto Lc3
        L9a:
            if (r2 != r1) goto Lb0
            java.lang.StringBuilder r9 = new java.lang.StringBuilder
            r9.<init>()
            java.lang.StringBuilder r8 = r9.append(r8)
            java.lang.String r9 = "mi"
            java.lang.StringBuilder r8 = r8.append(r9)
            java.lang.String r8 = r8.toString()
            goto Lc3
        Lb0:
            java.lang.StringBuilder r9 = new java.lang.StringBuilder
            r9.<init>()
            java.lang.StringBuilder r8 = r9.append(r8)
            java.lang.String r9 = "KM"
            java.lang.StringBuilder r8 = r8.append(r9)
            java.lang.String r8 = r8.toString()
        Lc3:
            return r8
        */
        throw new UnsupportedOperationException("Method not decompiled: com.hyll.Formatter.FormatterKmMile.get(com.hyll.Utils.TreeNode, com.hyll.Utils.TreeNode, java.lang.String):java.lang.String");
    }
}
