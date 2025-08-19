package com.hyll.ble;

import com.hyll.Utils.Hex;
import com.hyll.Utils.SpUtil;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import javax.crypto.BadPaddingException;
import javax.crypto.Cipher;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.NoSuchPaddingException;
import javax.crypto.spec.SecretKeySpec;

/* loaded from: classes2.dex */
public class BleHelper {
    private static final String CipherMode = "AES/ECB/NoPadding";

    private static SecretKeySpec createKey(String str) {
        if (str == null) {
            str = "";
        }
        while (str.length() < 32) {
            str = str + "0";
        }
        return new SecretKeySpec(Hex.hex2byte(str), "AES");
    }

    public static String bleenc(String str) throws BadPaddingException, NoSuchPaddingException, IllegalBlockSizeException, NoSuchAlgorithmException, InvalidKeyException {
        byte[] bArrHex2byte;
        String btKey = SpUtil.getInstance().getBtKey();
        byte[] bArrDoFinal = null;
        try {
            bArrHex2byte = Hex.hex2byte(str);
        } catch (Exception e) {
            e.printStackTrace();
            bArrHex2byte = null;
        }
        try {
            SecretKeySpec secretKeySpecCreateKey = createKey(btKey);
            Cipher cipher = Cipher.getInstance(CipherMode);
            cipher.init(1, secretKeySpecCreateKey);
            bArrDoFinal = cipher.doFinal(bArrHex2byte);
        } catch (Exception e2) {
            e2.printStackTrace();
        }
        return bArrDoFinal != null ? byte2hex(bArrDoFinal) : "";
    }

    public static byte[] decrypt(byte[] bArr) throws NoSuchPaddingException, NoSuchAlgorithmException, InvalidKeyException {
        try {
            SecretKeySpec secretKeySpecCreateKey = createKey(SpUtil.getInstance().getBtKey());
            Cipher cipher = Cipher.getInstance(CipherMode);
            cipher.init(2, secretKeySpecCreateKey);
            return cipher.doFinal(bArr);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public static String decrypt(String str) throws NoSuchPaddingException, NoSuchAlgorithmException, InvalidKeyException {
        byte[] bArrHex2byte;
        try {
            bArrHex2byte = hex2byte(str);
        } catch (Exception e) {
            e.printStackTrace();
            bArrHex2byte = null;
        }
        byte[] bArrDecrypt = decrypt(bArrHex2byte);
        if (bArrDecrypt == null) {
            return null;
        }
        return byte2hex(bArrDecrypt);
    }

    public static String byte2hex(byte[] bArr) {
        StringBuffer stringBuffer = new StringBuffer(bArr.length * 2);
        for (byte b : bArr) {
            String hexString = Integer.toHexString(b & 255);
            if (hexString.length() == 1) {
                stringBuffer.append("0");
            }
            stringBuffer.append(hexString);
        }
        return stringBuffer.toString().toUpperCase();
    }

    private static byte[] hex2byte(String str) {
        if (str == null || str.length() < 2) {
            return new byte[0];
        }
        String lowerCase = str.toLowerCase();
        int length = lowerCase.length() / 2;
        byte[] bArr = new byte[length];
        for (int i = 0; i < length; i++) {
            int i2 = i * 2;
            bArr[i] = (byte) (Integer.parseInt(lowerCase.substring(i2, i2 + 2), 16) & 255);
        }
        return bArr;
    }
}
