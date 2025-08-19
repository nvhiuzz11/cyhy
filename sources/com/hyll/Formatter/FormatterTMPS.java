package com.hyll.Formatter;

import android.util.Base64;
import com.hyll.Utils.FileUtils;
import com.hyll.Utils.Hex;
import com.hyll.Utils.Lang;
import com.hyll.Utils.TreeNode;
import com.hyll.Utils.UtilsField;
import java.util.Locale;

/* loaded from: classes2.dex */
public class FormatterTMPS implements IFormatter {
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
        byte[] bArrHexStringToByteArray;
        TreeNode treeNodeCurdev;
        String str2 = treeNode.get("field");
        String str3 = treeNode2.get("tmps");
        if (str3.isEmpty() && (treeNodeCurdev = UtilsField.curdev()) != null) {
            str3 = treeNodeCurdev.get("lloc.tmps");
        }
        if (str3.length() < 17) {
            bArrHexStringToByteArray = Hex.hexStringToByteArray("00000000000000000000000000000000000000");
        } else {
            try {
                bArrHexStringToByteArray = Base64.decode(str3, 2);
            } catch (Exception unused) {
                bArrHexStringToByteArray = Hex.hexStringToByteArray("00000000000000000000000000000000000000");
            }
        }
        String strBytesToHexString = Hex.bytesToHexString(bArrHexStringToByteArray);
        if (str2.equals("tmps_alert")) {
            String str4 = treeNode.get("format.dict");
            if (bArrHexStringToByteArray[14] <= 0 && bArrHexStringToByteArray[15] <= 0) {
                byte b = bArrHexStringToByteArray[16];
            }
            String str5 = Lang.get(str4 + FileUtils.FILE_EXTENSION_SEPARATOR + "0");
            if (str5.isEmpty()) {
                str5 = Lang.get(str4 + ".default");
            }
            return str5.isEmpty() ? "0" : str5;
        }
        if (str2.equals("tmps_lf_temp")) {
            return bArrHexStringToByteArray[0] == 0 ? "-" : String.format(Locale.getDefault(), "%d℃", Integer.valueOf(bArrHexStringToByteArray[1]));
        }
        if (str2.equals("tmps_rf_temp")) {
            return bArrHexStringToByteArray[0] == 0 ? "-" : String.format(Locale.getDefault(), "%d℃", Integer.valueOf(bArrHexStringToByteArray[2]));
        }
        if (str2.equals("tmps_lb_temp")) {
            return bArrHexStringToByteArray[0] == 0 ? "-" : String.format(Locale.getDefault(), "%d℃", Integer.valueOf(bArrHexStringToByteArray[3]));
        }
        if (str2.equals("tmps_rb_temp")) {
            return bArrHexStringToByteArray[0] == 0 ? "-" : String.format(Locale.getDefault(), "%d℃", Integer.valueOf(bArrHexStringToByteArray[4]));
        }
        if (str2.equals("tmps_lf_pres")) {
            return strBytesToHexString.substring(10, 14).equals("0000") ? "-" : (Integer.parseInt(strBytesToHexString.substring(10, 14)) / 100) + "";
        }
        if (str2.equals("tmps_rf_pres")) {
            return strBytesToHexString.substring(14, 18).equals("0000") ? "-" : (Integer.parseInt(strBytesToHexString.substring(14, 18)) / 100) + "";
        }
        if (str2.equals("tmps_lb_pres")) {
            return strBytesToHexString.substring(18, 22).equals("0000") ? "-" : (Integer.parseInt(strBytesToHexString.substring(18, 22)) / 100) + "";
        }
        if (str2.equals("tmps_rb_pres")) {
            return strBytesToHexString.substring(22, 26).equals("0000") ? "-" : (Integer.parseInt(strBytesToHexString.substring(22, 26)) / 100) + "";
        }
        if (str2.equals("tmps_lf_alm_temp")) {
            return (bArrHexStringToByteArray[14] & 1) > 0 ? "1" : "0";
        }
        if (str2.equals("tmps_rf_alm_temp")) {
            return (bArrHexStringToByteArray[14] & 2) > 0 ? "1" : "0";
        }
        if (str2.equals("tmps_lb_alm_temp")) {
            return (bArrHexStringToByteArray[14] & 4) > 0 ? "1" : "0";
        }
        if (str2.equals("tmps_rb_alm_temp")) {
            return (bArrHexStringToByteArray[14] & 8) > 0 ? "1" : "0";
        }
        if (str2.equals("tmps_lf_alm_dev")) {
            return (bArrHexStringToByteArray[15] & 3) + "";
        }
        if (str2.equals("tmps_rf_alm_dev")) {
            return ((bArrHexStringToByteArray[15] >> 2) & 3) + "";
        }
        if (str2.equals("tmps_lb_alm_dev")) {
            return ((bArrHexStringToByteArray[15] >> 4) & 3) + "";
        }
        if (str2.equals("tmps_rb_alm_dev")) {
            return ((bArrHexStringToByteArray[15] >> 6) & 3) + "";
        }
        if (str2.equals("tmps_lf_alm_tmps")) {
            return (bArrHexStringToByteArray[16] & 3) + "";
        }
        if (str2.equals("tmps_rf_alm_tmps")) {
            return ((bArrHexStringToByteArray[16] >> 2) & 3) + "";
        }
        if (str2.equals("tmps_lb_alm_tmps")) {
            return ((bArrHexStringToByteArray[16] >> 4) & 3) + "";
        }
        return str2.equals("tmps_rb_alm_tmps") ? ((bArrHexStringToByteArray[16] >> 6) & 3) + "" : "";
    }
}
