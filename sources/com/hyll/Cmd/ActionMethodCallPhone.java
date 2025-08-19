package com.hyll.Cmd;

import android.content.Intent;
import android.net.Uri;
import androidx.core.app.NotificationCompat;
import com.autonavi.amap.mapcore.AMapEngineUtils;
import com.hyll.Controller.ConfigActivity;
import com.hyll.Utils.TreeNode;
import com.hyll.Utils.UtilsApp;
import com.hyll.Utils.UtilsField;
import com.hyll.ViewCreator.ViewHelper;

/* loaded from: classes2.dex */
public class ActionMethodCallPhone implements IAction {
    protected TreeNode _cfg;
    protected int _slot;

    @Override // com.hyll.Cmd.IAction
    public void finish(TreeNode treeNode, TreeNode treeNode2) {
    }

    @Override // com.hyll.Cmd.IAction
    public String type() {
        return null;
    }

    @Override // com.hyll.Cmd.IAction
    public int execute(TreeNode treeNode, TreeNode treeNode2, TreeNode treeNode3, int i, int i2) {
        String bind = treeNode2.get("number");
        String str = treeNode2.get("field");
        if (bind.isEmpty()) {
            if (!str.isEmpty()) {
                bind = treeNode3.get(str);
            }
        } else if (bind.equals(NotificationCompat.CATEGORY_SERVICE)) {
            bind = UtilsField.runtime().get("service_call");
            if (bind.isEmpty()) {
                bind = UtilsApp.gsAppCfg().get("application.service.call");
            }
            if (bind.isEmpty()) {
                CmdHelper.sendMessage(i, 0, null);
                return 0;
            }
        }
        if (bind.isEmpty()) {
            if (ViewHelper.hasBind(treeNode2)) {
                bind = ViewHelper.getBind(treeNode2);
            } else if (!treeNode2.get("session_trans").isEmpty()) {
                bind = UtilsApp.gsTrans().node(treeNode2.get("session_trans")).get(str);
            }
        }
        if (!bind.isEmpty()) {
            Intent intent = new Intent("android.intent.action.DIAL", Uri.parse("tel:" + bind));
            intent.setFlags(AMapEngineUtils.MAX_P20_WIDTH);
            ConfigActivity.topActivity().startActivity(intent);
        }
        CmdHelper.sendMessage(i, 0, null);
        return 0;
    }
}
