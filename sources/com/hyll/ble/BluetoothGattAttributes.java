package com.hyll.ble;

import java.util.HashMap;

/* loaded from: classes2.dex */
public class BluetoothGattAttributes {
    public static String CLIENT_CHARACTERISTIC_CONFIG;
    public static String HEART_RATE_MEASUREMENT;
    public static String UUID_BRACELETREAD;
    public static String UUID_BRACELETREAD1;
    private static HashMap<String, String> attributes;

    static {
        HashMap<String, String> map = new HashMap<>();
        attributes = map;
        UUID_BRACELETREAD = "0000fff4-0000-1000-8000-00805f9b34fb";
        UUID_BRACELETREAD1 = "0000fff0-0000-1000-8000-00805f9b34fb";
        HEART_RATE_MEASUREMENT = "00002a37-0000-1000-8000-00805f9b34fb";
        CLIENT_CHARACTERISTIC_CONFIG = "00002902-0000-1000-8000-00805f9b34fb";
        map.put("0000180d-0000-1000-8000-00805f9b34fb", "Heart Rate Service");
        attributes.put("0000180a-0000-1000-8000-00805f9b34fb", "Device Information Service");
        attributes.put(HEART_RATE_MEASUREMENT, "Heart Rate Measurement");
        attributes.put("00002a29-0000-1000-8000-00805f9b34fb", "Manufacturer Name String");
    }

    public static String lookup(String str, String str2) {
        String str3 = attributes.get(str);
        return str3 == null ? str2 : str3;
    }
}
