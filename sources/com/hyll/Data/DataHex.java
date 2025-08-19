package com.hyll.Data;

import android.util.Base64;
import android.util.Log;
import com.hyll.Utils.Base64Encoder;
import com.hyll.Utils.Hex;
import com.hyll.Utils.TreeNode;

/* loaded from: classes2.dex */
public class DataHex implements IData {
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
        if (i4 < 0) {
            i4 = 1;
        }
        treeNode.get("lfield").equals("lf_temp");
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
            bArr[i5] = bArrDecode[i3 + i5];
        }
        return Hex.bytesToHex(bArr);
    }

    @Override // com.hyll.Data.IData
    public int set(TreeNode treeNode, TreeNode treeNode2, String str) {
        byte[] bArrHexToBytes;
        int i = treeNode.getInt("len");
        int i2 = treeNode.getInt("pos");
        int i3 = treeNode.getInt("size");
        String str2 = treeNode.get("field");
        if (i3 < 0) {
            i3 = 1;
        }
        if (i2 < 0) {
            i2 = 0;
        }
        if (str2.isEmpty()) {
            str2 = treeNode.get("field");
        }
        if (treeNode.get("lfield").equals("lf_temp")) {
            Log.e("aircond set", str);
        }
        if (i >= 1 && i2 < i && i3 + i2 <= i) {
            String str3 = treeNode2.get(str2);
            if (str3.isEmpty() && str2.equals("dinfo")) {
                str3 = treeNode2.get("lloc.dinfo");
            }
            try {
                bArrHexToBytes = Base64.decode(str3, 2);
            } catch (Exception unused) {
                bArrHexToBytes = null;
            }
            if (bArrHexToBytes == null) {
                String str4 = "";
                while (i > 0) {
                    str4 = str4 + "00";
                    i--;
                }
                treeNode.getInt("len");
                bArrHexToBytes = Hex.hexToBytes(str4);
            } else if (bArrHexToBytes.length < i) {
                byte[] bArr = new byte[i];
                int i4 = 0;
                while (i4 < bArrHexToBytes.length) {
                    bArr[i4] = bArrHexToBytes[i4];
                    i4++;
                }
                while (i4 < i) {
                    bArr[i4] = 0;
                    i4++;
                }
                bArrHexToBytes = bArr;
            }
            try {
                byte[] bArrHex2byte = Hex.hex2byte(str);
                for (int i5 = 0; i5 < i3; i5++) {
                    bArrHexToBytes[i2 + i5] = bArrHex2byte[i5];
                }
                try {
                    String strEncode = Base64Encoder.encode(bArrHexToBytes);
                    if (str2.equals("dinfo")) {
                        treeNode2.set("lloc.dinfo", strEncode);
                    } else {
                        treeNode2.set(str2, strEncode);
                    }
                } catch (Exception unused2) {
                }
                return 0;
            } catch (RuntimeException e) {
                e.printStackTrace();
            }
        }
        return -1;
    }
}
