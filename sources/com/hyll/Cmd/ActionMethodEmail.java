package com.hyll.Cmd;

import android.content.Intent;
import android.net.Uri;
import androidx.core.app.NotificationCompat;
import androidx.core.net.MailTo;
import com.autonavi.amap.mapcore.AMapEngineUtils;
import com.hyll.Controller.ConfigActivity;
import com.hyll.Utils.TreeNode;
import com.hyll.ViewCreator.ViewHelper;

/* loaded from: classes2.dex */
public class ActionMethodEmail implements IAction {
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
        String bind = treeNode2.get(NotificationCompat.CATEGORY_EMAIL);
        String str = treeNode2.get("field");
        if (bind.isEmpty() && !str.isEmpty()) {
            bind = treeNode3.get(str);
        }
        if (bind.isEmpty() && ViewHelper.hasBind(treeNode2)) {
            bind = ViewHelper.getBind(treeNode2);
        }
        if (!bind.isEmpty()) {
            Intent intent = new Intent("android.intent.action.DIAL", Uri.parse(MailTo.MAILTO_SCHEME + bind));
            intent.putExtra("android.intent.extra.SUBJECT", "Sales");
            intent.setFlags(AMapEngineUtils.MAX_P20_WIDTH);
            ConfigActivity.topActivity().startActivity(intent);
        }
        CmdHelper.sendMessage(i, 0, null);
        return 0;
    }
}
