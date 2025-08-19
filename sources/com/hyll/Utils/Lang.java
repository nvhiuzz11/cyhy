package com.hyll.Utils;

/* loaded from: classes2.dex */
public class Lang {
    protected static String _strLang = "cn";
    public static Lang gsLang;
    public TreeNode _lang = new TreeNode();

    public Lang() {
        gsLang = this;
    }

    public static void set(String str, String str2) {
        gsLang._lang.set(str, str2);
    }

    public static void addList(String str, int i, String str2, String str3) {
        gsLang._lang.set(String.format("%s[%d].%s", str, Integer.valueOf(i), str2), str3);
    }

    public static void addArray(String str, int i, String str2) {
        gsLang._lang.set(String.format("%s[%d].val", str, Integer.valueOf(i)), str2);
    }

    public static String get(String str) {
        String str2 = gsLang._lang.get(str);
        if (!str2.isEmpty()) {
            return str2;
        }
        if (str.length() > 5 && str.substring(0, 5).compareTo("lang.") == 0) {
            return str2;
        }
        if (str.length() <= 5 || str.substring(0, 5).compareTo("dict.") != 0) {
            return (str.length() <= 5 || str.substring(0, 6).compareTo("sysrun") != 0) ? str : str2;
        }
        return UtilsApp.gsAppCfg().get(str);
    }

    public static String getDict(String str, String str2) {
        String str3 = gsLang._lang.get(str + FileUtils.FILE_EXTENSION_SEPARATOR + str2);
        return str3.isEmpty() ? gsLang._lang.get(str + ".default") : str3;
    }

    public static String getList(String str, int i, String str2) {
        return gsLang._lang.get(String.format("%s[%d].%s", str, Integer.valueOf(i), str2));
    }

    public static String getArray(String str, int i) {
        return gsLang._lang.get(String.format("%s[%d].val", str, Integer.valueOf(i)));
    }

    public static TreeNode node(String str) {
        return gsLang._lang.node(str);
    }

    public static boolean has(String str) {
        return gsLang._lang.has(str);
    }

    public static String get(TreeNode treeNode, String str) {
        return get(treeNode.get(str));
    }

    public static String getMsg(String str) {
        return gsLang._lang.get("lang.sys.code." + str);
    }

    public static String langCode() {
        String str = UtilsApp.gsRuntime().get("config.lang");
        if (!str.isEmpty()) {
            return str;
        }
        String str2 = gsLang._lang.get("lang.language.code");
        return str2.isEmpty() ? Distribute.getLangCode(MyApplication.getInstance()) : str2;
    }
}
