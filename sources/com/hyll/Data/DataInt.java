package com.hyll.Data;

import android.util.Base64;
import com.hyll.Utils.Base64Encoder;
import com.hyll.Utils.Hex;
import com.hyll.Utils.TreeNode;

/* loaded from: classes2.dex */
public class DataInt implements IData {
    @Override // com.hyll.Data.IData
    public String type() {
        return "int";
    }

    @Override // com.hyll.Data.IData
    public String get(TreeNode treeNode, TreeNode treeNode2) {
        int i;
        String str;
        byte[] bArrDecode;
        int i2;
        int i3 = treeNode.getInt("len");
        int i4 = treeNode.getInt("pos");
        int i5 = treeNode.getInt("size");
        int i6 = treeNode.getInt("adj");
        int i7 = treeNode.getInt("bigend");
        String str2 = treeNode.get("field");
        if (i5 < 0) {
            i5 = 1;
        }
        int i8 = 0;
        if (i4 < 0) {
            i4 = 0;
        }
        if (i3 < 1 || i4 >= i3 || (i = i5 + i4) > i3) {
            return "0";
        }
        if (str2.equals("dinfo")) {
            str = treeNode2.get("lloc.dinfo");
        } else {
            str = treeNode2.get(str2);
        }
        try {
            bArrDecode = Base64.decode(str, 2);
        } catch (Exception unused) {
            bArrDecode = null;
        }
        if (bArrDecode == null || bArrDecode.length < i3) {
            return treeNode.get("defval");
        }
        if (i7 > 0) {
            i2 = 0;
            while (i8 < i5) {
                i2 = (i2 * 256) + (bArrDecode[(i - i8) - 1] & 255);
                i8++;
            }
        } else {
            i2 = 0;
            while (i8 < i5) {
                i2 = (i2 * 256) + (bArrDecode[i4 + i8] & 255);
                i8++;
            }
        }
        int i9 = i2 + i6;
        if (treeNode.get("invalid").equals(i9 + "")) {
            i9 = treeNode.getInt("defval");
        }
        return i9 + "";
    }

    @Override // com.hyll.Data.IData
    public int set(TreeNode treeNode, TreeNode treeNode2, String str) throws NumberFormatException {
        int i;
        String str2;
        byte[] bArrHexToBytes;
        int i2;
        int i3 = treeNode.getInt("len");
        int i4 = treeNode.getInt("pos");
        int i5 = treeNode.getInt("size");
        treeNode.getInt("adj");
        int i6 = treeNode.getInt("bigend");
        String str3 = treeNode.get("field");
        if (i5 < 0) {
            i5 = 1;
        }
        if (i4 < 0) {
            i4 = 0;
        }
        if (str3.isEmpty()) {
            str3 = treeNode.get("field");
        }
        if (i3 < 1 || i4 >= i3 || (i = i5 + i4) > i3) {
            return -1;
        }
        if (str3.equals("dinfo")) {
            str2 = treeNode2.get("lloc.dinfo");
        } else {
            str2 = treeNode2.get(str3);
        }
        try {
            bArrHexToBytes = Base64.decode(str2, 2);
        } catch (Exception unused) {
            bArrHexToBytes = null;
        }
        if (bArrHexToBytes == null) {
            String str4 = "";
            while (i3 > 0) {
                str4 = str4 + "00";
                i3--;
            }
            treeNode.getInt("len");
            bArrHexToBytes = Hex.hexToBytes(str4);
        } else if (bArrHexToBytes.length < i3) {
            byte[] bArr = new byte[i3];
            int i7 = 0;
            while (i7 < bArrHexToBytes.length) {
                bArr[i7] = bArrHexToBytes[i7];
                i7++;
            }
            while (i7 < i3) {
                bArr[i7] = 0;
                i7++;
            }
            bArrHexToBytes = bArr;
        }
        try {
            i2 = Integer.parseInt(str);
        } catch (NumberFormatException unused2) {
            i2 = 0;
        }
        if (i6 > 0) {
            for (int i8 = 0; i8 < i5; i8++) {
                bArrHexToBytes[i4 + i8] = Hex.getByte(i2 % 256);
                i2 /= 256;
            }
        } else {
            for (int i9 = 0; i9 < i5; i9++) {
                bArrHexToBytes[(i - i9) - 1] = Hex.getByte(i2 % 256);
                i2 /= 256;
            }
        }
        try {
            String strEncode = Base64Encoder.encode(bArrHexToBytes);
            if (str3.equals("dinfo")) {
                treeNode2.set("lloc.dinfo", strEncode);
            } else {
                treeNode2.set(str3, strEncode);
            }
        } catch (Exception unused3) {
        }
        return 0;
    }
}
