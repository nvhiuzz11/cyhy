package com.hyll.Data;

import android.util.Base64;
import com.hyll.Utils.Base64Encoder;
import com.hyll.Utils.TreeNode;

/* loaded from: classes2.dex */
public class DataStr implements IData {
    @Override // com.hyll.Data.IData
    public String type() {
        return "hex";
    }

    @Override // com.hyll.Data.IData
    public String get(TreeNode treeNode, TreeNode treeNode2) {
        int i;
        String str;
        byte[] bArrDecode;
        int i2 = treeNode.getInt("len");
        int i3 = treeNode.getInt("pos");
        int i4 = treeNode.getInt("size");
        treeNode.getInt("adj");
        treeNode.getInt("bigend");
        String str2 = treeNode.get("field");
        String str3 = treeNode.get("encode");
        if (i4 < 0) {
            i4 = 1;
        }
        if (i3 < 0) {
            i3 = 0;
        }
        if (i2 < 1 || i3 >= i2 || (i = i4 + i3) > i2) {
            return "0";
        }
        if (str2.equals("dinfo")) {
            str = treeNode2.get("lloc.dinfo");
        } else {
            str = treeNode2.get(str2);
        }
        if (str3.equals("0")) {
            if (str.length() < i) {
                return treeNode.get("defval");
            }
            return str.substring(i3, i);
        }
        try {
            bArrDecode = Base64.decode(str, 2);
        } catch (Exception unused) {
            bArrDecode = null;
        }
        if (bArrDecode == null || bArrDecode.length < i) {
            return treeNode.get("defval");
        }
        byte[] bArr = new byte[i4];
        for (int i5 = 0; i5 < i4; i5++) {
            bArr[i5] = (byte) (bArr[i5] + bArrDecode[i3 + i5]);
        }
        return bArr[0] == 0 ? "" : new String(bArr);
    }

    @Override // com.hyll.Data.IData
    public int set(TreeNode treeNode, TreeNode treeNode2, String str) {
        int i;
        byte[] bArrDecode;
        int i2 = treeNode.getInt("len");
        int i3 = treeNode.getInt("pos");
        int i4 = treeNode.getInt("size");
        String str2 = treeNode.get("field");
        String str3 = treeNode.get("encode");
        if (i4 < 0) {
            i4 = 1;
        }
        if (i3 < 0) {
            i3 = 0;
        }
        if (str2.isEmpty()) {
            str2 = treeNode.get("field");
        }
        if (i2 < 1 || i3 >= i2 || (i = i4 + i3) > i2) {
            return -1;
        }
        String strEncode = treeNode2.get(str2);
        if (strEncode.isEmpty() && str2.equals("dinfo")) {
            strEncode = treeNode2.get("lloc.dinfo");
        }
        if (str3.equals("0")) {
            int length = strEncode.length();
            if (length < i2) {
                while (length < i2) {
                    strEncode = strEncode + "0";
                    i2--;
                }
            }
            while (str.length() < i4) {
                str = str + "0";
            }
            strEncode = strEncode.substring(0, i3) + str + strEncode.substring(i);
        } else {
            try {
                bArrDecode = Base64.decode(strEncode, 2);
            } catch (Exception unused) {
                bArrDecode = null;
            }
            if (bArrDecode == null || bArrDecode.length < i2) {
                byte[] bArr = new byte[i2];
                if (bArrDecode != null) {
                    for (int i5 = 0; i5 < bArrDecode.length; i5++) {
                        bArr[i5] = bArrDecode[i5];
                    }
                }
                bArrDecode = bArr;
            }
            try {
                byte[] bytes = str.getBytes();
                for (int i6 = 0; i6 < i4; i6++) {
                    bArrDecode[i3 + i6] = bytes[i6];
                }
                strEncode = Base64Encoder.encode(bArrDecode);
            } catch (Exception unused2) {
            }
        }
        if (str2.equals("dinfo")) {
            treeNode2.set("lloc.dinfo", strEncode);
        } else {
            treeNode2.set(str2, strEncode);
        }
        return 0;
    }
}
