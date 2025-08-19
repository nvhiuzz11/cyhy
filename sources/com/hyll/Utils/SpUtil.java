package com.hyll.Utils;

import android.content.Context;
import android.content.SharedPreferences;

/* loaded from: classes2.dex */
public class SpUtil {
    public static final String TXN_BTKEY = "sys.txn.btkey";
    public static final String TXN_SEQUENCE = "sys.txn.sequence";
    public static final String TXN_SYS_CFG = "sys.cfg.file";
    public static final String WND_HEIGHT = "wnd.screen.height";
    public static final String WND_WIDTH = "wnd.screen.width";
    public boolean mInit = false;
    private SharedPreferences sp;
    static final String NAME = "com.hylh." + Distribute.getDistribute();
    private static SpUtil instance = new SpUtil();

    public static SpUtil getInstance() {
        SpUtil spUtil = instance;
        if (spUtil == null) {
            SpUtil spUtil2 = new SpUtil();
            instance = spUtil2;
            spUtil2.init(MyApplication.getInstance());
        } else if (spUtil.sp == null) {
            spUtil.init(MyApplication.getInstance());
        }
        return instance;
    }

    public void init(Context context) {
        if (!this.mInit || this.sp == null) {
            this.mInit = true;
            this.sp = getSharePerference(context);
        }
    }

    public void clear() {
        SharedPreferences.Editor editorEdit = this.sp.edit();
        editorEdit.putString(TXN_SYS_CFG, "");
        editorEdit.clear();
        editorEdit.apply();
    }

    public String getConfig() {
        try {
            return this.sp.getString(TXN_SYS_CFG, "");
        } catch (ClassCastException e) {
            e.printStackTrace();
            return "";
        }
    }

    public void setConfig(String str) {
        SharedPreferences.Editor editorEdit = this.sp.edit();
        editorEdit.putString(TXN_SYS_CFG, str);
        editorEdit.apply();
    }

    public static SharedPreferences getSharePerference(Context context) {
        return context.getSharedPreferences(context.getPackageName(), 0);
    }

    public static void setStringSharedPerference(SharedPreferences sharedPreferences, String str, String str2) {
        SharedPreferences.Editor editorEdit = sharedPreferences.edit();
        editorEdit.putString(str, str2);
        editorEdit.apply();
    }

    public static void setBooleanSharedPerference(SharedPreferences sharedPreferences, String str, boolean z) {
        SharedPreferences.Editor editorEdit = sharedPreferences.edit();
        editorEdit.putBoolean(str, z);
        editorEdit.apply();
    }

    public void setString(String str, String str2) {
        SharedPreferences.Editor editorEdit = this.sp.edit();
        editorEdit.putString(str, str2);
        editorEdit.apply();
    }

    public String getString(String str) {
        return this.sp.getString(str, "");
    }

    public String getString(String str, String str2) {
        return this.sp.getString(str, str2);
    }

    public void setInt(String str, int i) {
        SharedPreferences.Editor editorEdit = this.sp.edit();
        editorEdit.putInt(str, i);
        editorEdit.apply();
    }

    public int getInt(String str) {
        return this.sp.getInt(str, 0);
    }

    public int getInt(String str, int i) {
        return this.sp.getInt(str, i);
    }

    public void setLong(String str, long j) {
        SharedPreferences.Editor editorEdit = this.sp.edit();
        editorEdit.putLong(str, j);
        editorEdit.apply();
    }

    public long getLong(String str) {
        return this.sp.getLong(str, 0L);
    }

    public long getLong(String str, long j) {
        return this.sp.getLong(str, j);
    }

    public void setBool(String str, boolean z) {
        SharedPreferences.Editor editorEdit = this.sp.edit();
        editorEdit.putBoolean(str, z);
        editorEdit.apply();
    }

    public boolean getBool(String str) {
        return this.sp.getBoolean(str, false);
    }

    public boolean getBool(String str, boolean z) {
        return this.sp.getBoolean(str, z);
    }

    public String getBtKey() {
        try {
            return this.sp.getString(TXN_BTKEY, "");
        } catch (ClassCastException e) {
            e.printStackTrace();
            return "";
        }
    }

    public void setBtKey(String str) {
        SharedPreferences.Editor editorEdit = this.sp.edit();
        editorEdit.putString(TXN_BTKEY, str);
        editorEdit.apply();
    }

    public void setLogin(TreeNode treeNode) {
        SharedPreferences.Editor editorEdit = this.sp.edit();
        editorEdit.putString("llogin.ssk", treeNode.get("ssk"));
        editorEdit.putString("llogin.rid", treeNode.get("rid"));
        editorEdit.putString("llogin.uid", treeNode.get("uid"));
        editorEdit.putString("llogin.iid", treeNode.get("iid"));
        editorEdit.putString("llogin.lname", treeNode.get("lname"));
        editorEdit.putString("llogin.lphone", treeNode.get("lphone"));
        editorEdit.putString("llogin.roleid", treeNode.get("roleid"));
        editorEdit.putString("srvauth.enable", treeNode.get("srvauth.enable"));
        editorEdit.putString("srvauth.ip", treeNode.get("srvauth.ip"));
        editorEdit.putString("srvauth.domain", treeNode.get("srvauth.domain"));
        editorEdit.putString("srvauth.domain2", treeNode.get("srvauth.domain2"));
        editorEdit.putString("srvauth.domain3", treeNode.get("srvauth.domain3"));
        editorEdit.putString("srvauth.portst", treeNode.get("srvauth.portst"));
        editorEdit.putString("srvauth.portcmd", treeNode.get("srvauth.portcmd"));
        editorEdit.putString("srvauth.ctrltimeout", treeNode.get("srvauth.ctrltimeout"));
        editorEdit.putString("srvauth.mngtimeout", treeNode.get("srvauth.mngtimeout"));
        if (editorEdit.commit()) {
            return;
        }
        editorEdit.apply();
    }

    public void setSelDev(TreeNode treeNode) {
        SharedPreferences.Editor editorEdit = this.sp.edit();
        if (treeNode == null) {
            editorEdit.putString("llogin.tid", "");
            editorEdit.putString("llogin.tname", "");
            editorEdit.putString("llogin.mac", "");
        } else {
            treeNode.get("tid");
            editorEdit.putString("llogin.tid", treeNode.get("tid"));
            editorEdit.putString("llogin.tname", UtilsField.getTName(treeNode));
            editorEdit.putString("llogin.mac", treeNode.get("mac"));
        }
        if (editorEdit.commit()) {
            return;
        }
        editorEdit.apply();
    }

    /* JADX WARN: Removed duplicated region for block: B:10:0x0026 A[RETURN] */
    /* JADX WARN: Removed duplicated region for block: B:9:0x0025 A[RETURN] */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public java.lang.String getLogin(java.lang.String r4, java.lang.String r5) {
        /*
            r3 = this;
            android.content.SharedPreferences r0 = r3.sp     // Catch: java.lang.ClassCastException -> L1a java.lang.NullPointerException -> L1e
            java.lang.StringBuilder r1 = new java.lang.StringBuilder     // Catch: java.lang.ClassCastException -> L1a java.lang.NullPointerException -> L1e
            r1.<init>()     // Catch: java.lang.ClassCastException -> L1a java.lang.NullPointerException -> L1e
            java.lang.String r2 = "llogin."
            java.lang.StringBuilder r1 = r1.append(r2)     // Catch: java.lang.ClassCastException -> L1a java.lang.NullPointerException -> L1e
            java.lang.StringBuilder r4 = r1.append(r4)     // Catch: java.lang.ClassCastException -> L1a java.lang.NullPointerException -> L1e
            java.lang.String r4 = r4.toString()     // Catch: java.lang.ClassCastException -> L1a java.lang.NullPointerException -> L1e
            java.lang.String r4 = r0.getString(r4, r5)     // Catch: java.lang.ClassCastException -> L1a java.lang.NullPointerException -> L1e
            goto L1f
        L1a:
            r4 = move-exception
            r4.printStackTrace()
        L1e:
            r4 = r5
        L1f:
            boolean r0 = r4.isEmpty()
            if (r0 == 0) goto L26
            return r5
        L26:
            return r4
        */
        throw new UnsupportedOperationException("Method not decompiled: com.hyll.Utils.SpUtil.getLogin(java.lang.String, java.lang.String):java.lang.String");
    }

    public String getServer(String str, String str2) {
        try {
            return this.sp.getString("srvauth." + str, str2);
        } catch (ClassCastException e) {
            e.printStackTrace();
            return str2;
        }
    }

    public int getServerInt(String str, int i) {
        try {
            return Integer.parseInt(this.sp.getString("srvauth." + str, ""));
        } catch (ClassCastException e) {
            e.printStackTrace();
            return i;
        } catch (NumberFormatException | Exception unused) {
            return i;
        }
    }
}
