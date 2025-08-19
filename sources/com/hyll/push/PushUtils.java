package com.hyll.push;

import android.app.Application;
import com.hyll.Cmd.ActionDevicePushReg;
import com.hyll.Utils.Distribute;
import com.hyll.Utils.TreeNode;
import com.hyll.Utils.UtilsApp;
import com.hyll.export.UtilsVar;

/* loaded from: classes2.dex */
public class PushUtils {
    public static void huaweiToken() {
    }

    public static void initApplication(Application application) {
    }

    public static void oppoToken() {
    }

    public static void unregXgPush() {
    }

    public static void vivoToken() {
    }

    public static void xiaoToken() {
    }

    public static void sendXgPush() {
        String strPushToken = UtilsVar.pushToken();
        if (strPushToken == null || strPushToken.isEmpty()) {
            return;
        }
        TreeNode treeNode = new TreeNode();
        ActionDevicePushReg.instance().execute(null, treeNode, treeNode, 0, 0);
    }

    public static void mainRegPush() {
        TreeNode treeNodeNode = UtilsApp.gsAppCfg().node("application.push");
        if (Distribute.isHuawei() && treeNodeNode.get("huawei.enable").equals("1")) {
            xiaoToken();
        } else if (treeNodeNode.get("xiaomi.enable").equals("1")) {
            xiaoToken();
        }
    }
}
