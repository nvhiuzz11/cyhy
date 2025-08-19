package com.hyll.Utils;

/* loaded from: classes2.dex */
public class UtilsBt {
    public static TreeNode gsBt = new TreeNode();
    public static boolean gsEnable = false;
    public static final String gsFile = "bt.cfg";
    public static int gsLoad;

    public static void checkLoad() {
        if (gsBt.get("sys_load_bt").equals("1")) {
            return;
        }
        load();
    }

    public static void save() {
        if (gsBt.get("sys_load_bt").equals("1")) {
            DbUtil.getInstance().setString(gsFile, gsBt.toJson());
        }
    }

    public static void load() {
        String string = DbUtil.getInstance().getString(gsFile);
        gsBt.clear();
        try {
            TreeJson.parse(gsBt, string);
            gsBt.node("devs").node("curdev").set("btol", "0");
            gsBt.set("sys_load_bt", "1");
        } catch (Exception unused) {
        }
        gsLoad = 1;
    }

    public static void setString(String str, String str2) {
        checkLoad();
        gsBt.set(str, str2);
        save();
    }

    public static void putString(String str, String str2) {
        checkLoad();
        gsBt.set(str, str2);
    }

    public static void flush() {
        save();
    }

    public static String getString(String str) {
        checkLoad();
        return gsBt.get(str);
    }

    public static int getInt(String str) {
        checkLoad();
        return gsBt.getInt(str);
    }

    public static long getLong(String str) {
        checkLoad();
        return gsBt.getLong(str);
    }

    public static void setBTMac(String str) {
        setString("bt.mac", str);
    }

    public static String getBTMac() {
        checkLoad();
        return getString("bt.mac");
    }

    public static void setBTName(String str) {
        checkLoad();
        setString("bt.name", str);
    }

    public static String getBTName() {
        checkLoad();
        return getString("bt.name");
    }

    public static String getBlePaswd() {
        TreeNode treeNodeCurdev = UtilsField.curdev();
        return treeNodeCurdev != null ? treeNodeCurdev.get("paswd") : "";
    }

    public static void setPaswd(String str) {
        TreeNode treeNodeCurdev = UtilsField.curdev();
        if (!str.isEmpty()) {
            if (str.equals(ErrorCode.SUCCESS)) {
                str = "3030303030303030303030303030";
            } else if (str.length() != 28) {
                if (str.length() == 40) {
                    str = str.substring(0, 28);
                } else {
                    str = Password.encode(str).substring(0, 28);
                }
            }
        }
        if (treeNodeCurdev != null) {
            treeNodeCurdev.set("paswd", str);
            treeNodeCurdev.set("ble_paswd", str);
        }
    }

    public static String getPaswd(String str) {
        checkLoad();
        if (str.isEmpty()) {
            return str;
        }
        if (str.equals(ErrorCode.SUCCESS)) {
            return "3030303030303030303030303030";
        }
        if (str.equals("123456")) {
            return "3132333435363030303030303030";
        }
        if (str.length() == 28) {
            return str;
        }
        if (str.length() == 40) {
            return str.substring(0, 28);
        }
        return Password.encode(str).substring(0, 28);
    }

    public static void clear() {
        gsBt.clear();
        DbUtil.getInstance().setString(gsFile, "{}");
    }
}
