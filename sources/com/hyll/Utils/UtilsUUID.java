package com.hyll.Utils;

import android.os.Build;
import android.util.Base64;
import java.util.UUID;
import okhttp3.internal.ws.WebSocketProtocol;

/* loaded from: classes2.dex */
public class UtilsUUID {
    public static String shorter(String str) {
        byte[] bArrAsBytes = asBytes(str);
        return new String(Base64.encode(bArrAsBytes, bArrAsBytes.length), 0, r3.length - 2);
    }

    public static UUID fromStringJava8(String str) {
        String[] strArrSplit = str.split("-");
        if (strArrSplit.length != 5) {
            throw new IllegalArgumentException("Invalid UUID string: " + str);
        }
        for (int i = 0; i < 5; i++) {
            strArrSplit[i] = "0x" + strArrSplit[i];
        }
        return new UUID((((Long.decode(strArrSplit[0]).longValue() << 16) | Long.decode(strArrSplit[1]).longValue()) << 16) | Long.decode(strArrSplit[2]).longValue(), (Long.decode(strArrSplit[3]).longValue() << 48) | Long.decode(strArrSplit[4]).longValue());
    }

    private static UUID fromString1(String str) {
        int length = str.length();
        if (length > 36) {
            throw new IllegalArgumentException("UUID string too large");
        }
        int iIndexOf = str.indexOf(45, 0);
        int i = iIndexOf + 1;
        int iIndexOf2 = str.indexOf(45, i);
        int i2 = iIndexOf2 + 1;
        int iIndexOf3 = str.indexOf(45, i2);
        int i3 = iIndexOf3 + 1;
        int iIndexOf4 = str.indexOf(45, i3);
        int i4 = iIndexOf4 + 1;
        int iIndexOf5 = str.indexOf(45, i4);
        if (iIndexOf4 < 0 || iIndexOf5 >= 0) {
            throw new IllegalArgumentException("Invalid UUID string: " + str);
        }
        return new UUID(((((Long.parseLong(str.subSequence(0, iIndexOf).toString(), 16) & 4294967295L) << 16) | (Long.parseLong(str.subSequence(i, iIndexOf2).toString(), 16) & WebSocketProtocol.PAYLOAD_SHORT_MAX)) << 16) | (Long.parseLong(str.subSequence(i2, iIndexOf3).toString(), 16) & WebSocketProtocol.PAYLOAD_SHORT_MAX), (Long.parseLong(str.subSequence(i4, length).toString(), 16) & 281474976710655L) | ((Long.parseLong(str.subSequence(i3, iIndexOf4).toString(), 16) & WebSocketProtocol.PAYLOAD_SHORT_MAX) << 48));
    }

    public static UUID fromString(String str) {
        return fromStringJava8(str);
    }

    public static byte[] asBytes(String str) {
        try {
            UUID uuidFromString = fromString(str);
            long mostSignificantBits = uuidFromString.getMostSignificantBits();
            long leastSignificantBits = uuidFromString.getLeastSignificantBits();
            byte[] bArr = new byte[16];
            for (int i = 0; i < 8; i++) {
                bArr[i] = (byte) (mostSignificantBits >>> ((7 - i) * 8));
            }
            for (int i2 = 8; i2 < 16; i2++) {
                bArr[i2] = (byte) (leastSignificantBits >>> ((7 - i2) * 8));
            }
            return bArr;
        } catch (IllegalArgumentException unused) {
            return null;
        }
    }

    public static String getUUID() {
        String string = UUID.randomUUID().toString();
        return string.substring(0, 8) + string.substring(9, 13) + string.substring(14, 18) + string.substring(19, 23) + string.substring(24);
    }

    public static String getClientSSN() {
        String uniquePsuedoID = getUniquePsuedoID();
        return uniquePsuedoID.substring(0, 8) + uniquePsuedoID.substring(9, 13) + uniquePsuedoID.substring(14, 18) + uniquePsuedoID.substring(19, 23) + uniquePsuedoID.substring(24);
    }

    public static String getClientPaswd() {
        return ("" + (Build.BOARD.length() % 10) + (Build.BRAND.length() % 10) + (Build.CPU_ABI.length() % 10) + (Build.DEVICE.length() % 10) + (Build.DISPLAY.length() % 10) + (Build.HOST.length() % 10) + (Build.ID.length() % 10) + (Build.MANUFACTURER.length() % 10) + (Build.MODEL.length() % 10) + (Build.PRODUCT.length() % 10) + (Build.TAGS.length() % 10) + (Build.TYPE.length() % 10) + (Build.USER.length() % 10)).substring(0, 8);
    }

    public static String getClientBtMac() {
        String uniquePsuedoID = getUniquePsuedoID();
        return (uniquePsuedoID.substring(0, 8) + uniquePsuedoID.substring(9, 13) + uniquePsuedoID.substring(14, 18) + uniquePsuedoID.substring(19, 23) + uniquePsuedoID.substring(24)).substring(0, 14);
    }

    public static String getUniquePsuedoID() {
        String str = Distribute.getDistribute() + (Build.BOARD.length() % 10) + (Build.BRAND.length() % 10) + (Build.CPU_ABI.length() % 10) + (Build.DEVICE.length() % 10) + (Build.DISPLAY.length() % 10) + (Build.HOST.length() % 10) + (Build.ID.length() % 10) + (Build.MANUFACTURER.length() % 10) + (Build.MODEL.length() % 10) + (Build.PRODUCT.length() % 10) + (Build.TAGS.length() % 10) + (Build.TYPE.length() % 10) + (Build.USER.length() % 10);
        try {
            return new UUID(str.hashCode(), Build.class.getField("SERIAL").get(null).toString().hashCode()).toString();
        } catch (Exception unused) {
            return new UUID(str.hashCode(), Distribute.getAppName().hashCode()).toString();
        }
    }
}
