package com.hyll.Cmd;

import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import com.hyll.Cmd.IAction;
import com.hyll.Utils.TreeNode;
import com.hyll.Utils.UtilsApp;
import com.hyll.Utils.UtilsField;
import com.hyll.export.UtilsDialog;
import com.tencent.connect.common.Constants;

/* loaded from: classes2.dex */
public class ActionModuleCheck implements IAction, IAction.Delegate {
    protected TreeNode _cfg;
    protected int _slot;
    protected String _tid;
    protected int _vid;
    TreeNode _widget;
    Handler h1 = new Handler(Looper.getMainLooper()) { // from class: com.hyll.Cmd.ActionModuleCheck.1
        @Override // android.os.Handler
        public void handleMessage(Message message) {
            ActionModuleCheck.this.onAction(message.arg1);
        }
    };
    Handler h2 = new Handler(Looper.getMainLooper()) { // from class: com.hyll.Cmd.ActionModuleCheck.2
        @Override // android.os.Handler
        public void handleMessage(Message message) {
            ActionModuleCheck.this.onAction(message.arg1);
        }
    };

    @Override // com.hyll.Cmd.IAction.Delegate
    public void beginExecute(int i, TreeNode treeNode) {
    }

    @Override // com.hyll.Cmd.IAction.Delegate
    public void endExecute(int i, TreeNode treeNode) {
    }

    @Override // com.hyll.Cmd.IAction
    public void finish(TreeNode treeNode, TreeNode treeNode2) {
    }

    @Override // com.hyll.Cmd.IAction
    public String type() {
        return "if";
    }

    public void onAction(int i) {
        if (i == -1) {
            CmdHelper.sendMessage(this._slot, -1, null);
            return;
        }
        String str = "case" + i;
        if (this._cfg.has(str)) {
            CmdHelper.execute(this._widget, this._cfg.node(str), this._vid, this, false, this._cfg.get("session_trans"));
        } else {
            CmdHelper.sendMessage(this._slot, 0, null);
        }
    }

    @Override // com.hyll.Cmd.IAction
    public int execute(TreeNode treeNode, TreeNode treeNode2, TreeNode treeNode3, int i, int i2) {
        TreeNode treeNodeCurdev = UtilsField.curdev();
        this._cfg = treeNode2;
        this._slot = i;
        this._vid = i2;
        this._widget = treeNode;
        if (treeNodeCurdev == null) {
            SendAction.bindDevice();
            UtilsDialog.hideWaiting();
            return 0;
        }
        String tid = UtilsField.getTid(treeNodeCurdev);
        this._tid = tid;
        if (tid.isEmpty()) {
            CmdHelper.sendMessage(this._slot, 0, null);
            return 0;
        }
        TreeNode treeNodeModules = UtilsField.modules(UtilsField.getTid(treeNodeCurdev));
        if (treeNodeModules != null && treeNodeModules.size() > 0) {
            checkModule(treeNodeModules);
        } else {
            SendAction.modSync(this._widget, this._vid, this, "");
        }
        return 0;
    }

    public void checkModule(TreeNode treeNode) {
        long jCurrentTimeMillis = System.currentTimeMillis() / 1000;
        String str = this._cfg.get("module_id");
        if (treeNode.has(str)) {
            TreeNode treeNodeNode = treeNode.node(str);
            if (!treeNodeNode.get("expire_date").isEmpty()) {
                long j = treeNodeNode.getLong("expire_date");
                if (j <= 0 || j == 1 || j - jCurrentTimeMillis > 0) {
                    UtilsApp.gsSwap().set("module.mid", str);
                    UtilsApp.gsSwap().set("module.serial", treeNodeNode.get("serial"));
                    CmdHelper.sendMessage(this._slot, 0, null);
                    return;
                }
                SendAction.modSync(this._widget, this._vid, this, "");
                return;
            }
            UtilsDialog.hideWaiting();
            SendAction.modSync(this._widget, this._vid, this, "");
            return;
        }
        UtilsDialog.hideWaiting();
        SendAction.modSync(this._widget, this._vid, this, "");
    }

    public void qryCheckModule(TreeNode treeNode) {
        long jCurrentTimeMillis = System.currentTimeMillis() / 1000;
        UtilsField.curdev();
        String str = this._cfg.get("module_id");
        String str2 = UtilsField.tid() + this._cfg.get("module_id");
        if (treeNode.has(str)) {
            TreeNode treeNodeNode = treeNode.node(str);
            if (!treeNodeNode.get("expire_date").isEmpty()) {
                long j = treeNodeNode.getLong("expire_date");
                if (j == 1 || j - jCurrentTimeMillis > 0) {
                    UtilsApp.gsSwap().set("module.mid", str);
                    UtilsApp.gsSwap().set("module.serial", treeNodeNode.get("serial"));
                    CmdHelper.sendMessage(this._slot, 0, null);
                    return;
                } else {
                    UtilsDialog.hideWaiting();
                    SendAction.modExpire(this._widget, str, this._vid, this, "");
                    return;
                }
            }
            UtilsDialog.hideWaiting();
            SendAction.modBuy(this._widget, str, this._vid, null, "");
            return;
        }
        if (UtilsApp.gsAppCfg().get("application.module.trial_" + str).equals("0") || UtilsApp.gsAppCfg().get("application.module.trial").equals("0")) {
            UtilsDialog.hideWaiting();
            SendAction.modBuy(this._widget, str, this._vid, null, "");
        } else if (str.equals(Constants.VIA_REPORT_TYPE_JOININ_GROUP)) {
            UtilsDialog.hideWaiting();
            SendAction.modBind(this._widget, str, this._vid, null, "");
        } else {
            CmdHelper.sendMessage(this._slot, 0, null);
        }
    }

    @Override // com.hyll.Cmd.IAction.Delegate
    public void finishExecute(int i, TreeNode treeNode) {
        if (treeNode != null) {
            if (treeNode.get("sys_head.code").equals("201110")) {
                UtilsField.updateModules(UtilsField.tid(), treeNode.node("body.rows"));
                qryCheckModule(UtilsField.modules(this._tid));
                return;
            }
            return;
        }
        UtilsDialog.hideWaiting();
    }

    @Override // com.hyll.Cmd.IAction.Delegate
    public void exceptinExecute(int i, TreeNode treeNode) {
        qryCheckModule(UtilsField.modules(this._tid));
    }
}
