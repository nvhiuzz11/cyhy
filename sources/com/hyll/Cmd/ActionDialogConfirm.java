package com.hyll.Cmd;

import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import com.hyll.Cmd.IAction;
import com.hyll.Controller.UnLockController;
import com.hyll.Utils.Lang;
import com.hyll.Utils.TreeNode;
import com.hyll.Utils.UtilsField;
import com.hyll.export.UtilsDialog;

/* loaded from: classes2.dex */
public class ActionDialogConfirm implements IAction, IAction.Delegate {
    protected TreeNode _cfg;
    protected int _slot;
    protected int _vid;
    TreeNode _widget;
    Handler h1 = new Handler(Looper.getMainLooper()) { // from class: com.hyll.Cmd.ActionDialogConfirm.1
        @Override // android.os.Handler
        public void handleMessage(Message message) {
            if (message.arg1 == -1) {
                CmdHelper.sendMessage(ActionDialogConfirm.this._slot, -1, null);
            } else if (ActionDialogConfirm.this._cfg.has("button0")) {
                CmdHelper.execute(ActionDialogConfirm.this._widget, ActionDialogConfirm.this._cfg.node("button0"), ActionDialogConfirm.this._vid, ActionDialogConfirm.this, false, ActionDialogConfirm.this._cfg.get("session_trans"));
            } else {
                CmdHelper.sendMessage(ActionDialogConfirm.this._slot, -1, null);
            }
        }
    };
    Handler h2 = new Handler(Looper.getMainLooper()) { // from class: com.hyll.Cmd.ActionDialogConfirm.2
        @Override // android.os.Handler
        public void handleMessage(Message message) {
            if (message.arg1 == -1) {
                CmdHelper.sendMessage(ActionDialogConfirm.this._slot, -1, null);
                return;
            }
            if (ActionDialogConfirm.this._cfg.has("button1")) {
                TreeNode treeNode = ActionDialogConfirm.this._widget;
                TreeNode treeNodeNode = ActionDialogConfirm.this._cfg.node("button1");
                int i = ActionDialogConfirm.this._vid;
                ActionDialogConfirm actionDialogConfirm = ActionDialogConfirm.this;
                CmdHelper.execute(treeNode, treeNodeNode, i, actionDialogConfirm, false, actionDialogConfirm._cfg.get("session_trans"));
                CmdHelper.delSlot(ActionDialogConfirm.this._slot);
                return;
            }
            CmdHelper.sendMessage(ActionDialogConfirm.this._slot, -1, null);
        }
    };
    Handler h3 = new Handler(Looper.getMainLooper()) { // from class: com.hyll.Cmd.ActionDialogConfirm.3
        @Override // android.os.Handler
        public void handleMessage(Message message) {
            if (message.arg1 == -1) {
                CmdHelper.sendMessage(ActionDialogConfirm.this._slot, -1, null);
                return;
            }
            if (ActionDialogConfirm.this._cfg.has("button2")) {
                TreeNode treeNode = ActionDialogConfirm.this._widget;
                TreeNode treeNodeNode = ActionDialogConfirm.this._cfg.node("button2");
                int i = ActionDialogConfirm.this._vid;
                ActionDialogConfirm actionDialogConfirm = ActionDialogConfirm.this;
                CmdHelper.execute(treeNode, treeNodeNode, i, actionDialogConfirm, false, actionDialogConfirm._cfg.get("session_trans"));
                CmdHelper.delSlot(ActionDialogConfirm.this._slot);
                return;
            }
            CmdHelper.sendMessage(ActionDialogConfirm.this._slot, 0, null);
        }
    };
    Handler h4 = new Handler(Looper.getMainLooper()) { // from class: com.hyll.Cmd.ActionDialogConfirm.4
        @Override // android.os.Handler
        public void handleMessage(Message message) {
            if (message.arg1 == -1) {
                CmdHelper.sendMessage(ActionDialogConfirm.this._slot, -1, null);
                return;
            }
            if (ActionDialogConfirm.this._cfg.has("button3")) {
                TreeNode treeNode = ActionDialogConfirm.this._widget;
                TreeNode treeNodeNode = ActionDialogConfirm.this._cfg.node("button3");
                int i = ActionDialogConfirm.this._vid;
                ActionDialogConfirm actionDialogConfirm = ActionDialogConfirm.this;
                CmdHelper.execute(treeNode, treeNodeNode, i, actionDialogConfirm, false, actionDialogConfirm._cfg.get("session_trans"));
                CmdHelper.delSlot(ActionDialogConfirm.this._slot);
                return;
            }
            CmdHelper.sendMessage(ActionDialogConfirm.this._slot, 0, null);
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
        return "fldcmp";
    }

    @Override // com.hyll.Cmd.IAction
    public int execute(TreeNode treeNode, TreeNode treeNode2, TreeNode treeNode3, int i, int i2) {
        this._cfg = treeNode2;
        this._slot = i;
        this._vid = i2;
        String str = treeNode2.get(UnLockController.MODE);
        this._widget = treeNode;
        if (treeNode3.get("alert_msg").length() > 0 && treeNode2.get("msg").equals("field")) {
            TreeNode treeNodeNode = Lang.node(treeNode2.get("info"));
            if (treeNode2.get("alert").equals("1")) {
                UtilsDialog.showConfirmAlert(treeNodeNode, treeNodeNode.get("title"), treeNode3.get("alert_msg"), treeNodeNode.get("button1"), treeNodeNode.get("button2"), "", "", this.h1, this.h2, this.h3, this.h4);
            } else if (!str.equals("btpke") || UtilsField.btpke() || UtilsField.btShake()) {
                UtilsDialog.showConfirm(treeNodeNode, treeNodeNode.get("title"), treeNode3.get("alert_msg"), treeNodeNode.get("button1"), treeNodeNode.get("button2"), this.h1, this.h2);
            }
            treeNode3.set("alert_msg", "");
            return 0;
        }
        if (treeNode2.get("alert").equals("1")) {
            UtilsDialog.showConfirmAlertConfig(treeNode2, this.h1, this.h2, this.h3, this.h4);
            return 0;
        }
        UtilsDialog.showConfirm2Config(treeNode2, this.h1, this.h2, this.h3, this.h4);
        return 0;
    }

    @Override // com.hyll.Cmd.IAction.Delegate
    public void finishExecute(int i, TreeNode treeNode) {
        CmdHelper.sendMessage(this._slot, i, treeNode);
        CmdHelper.delSlot(this._slot);
    }

    @Override // com.hyll.Cmd.IAction.Delegate
    public void exceptinExecute(int i, TreeNode treeNode) {
        CmdHelper.sendMessage(this._slot, i, treeNode);
        CmdHelper.delSlot(this._slot);
    }
}
