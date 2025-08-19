package com.hyll.Cmd;

import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import com.hyll.Cmd.IAction;
import com.hyll.Utils.TreeNode;
import com.hyll.Utils.UtilsTips;
import com.hyll.export.UtilsDialog;

/* loaded from: classes2.dex */
public class ActionDialogConfirm2 implements IAction, IAction.Delegate {
    protected TreeNode _cfg;
    protected int _slot;
    protected int _vid;
    TreeNode _widget;
    Handler h1 = new Handler(Looper.getMainLooper()) { // from class: com.hyll.Cmd.ActionDialogConfirm2.1
        @Override // android.os.Handler
        public void handleMessage(Message message) {
            if (message.arg1 == -1) {
                CmdHelper.sendMessage(ActionDialogConfirm2.this._slot, -1, null);
                return;
            }
            UtilsTips.hideTips();
            if (ActionDialogConfirm2.this._cfg.has("button0")) {
                TreeNode treeNode = ActionDialogConfirm2.this._widget;
                TreeNode treeNodeNode = ActionDialogConfirm2.this._cfg.node("button0");
                int i = ActionDialogConfirm2.this._vid;
                ActionDialogConfirm2 actionDialogConfirm2 = ActionDialogConfirm2.this;
                CmdHelper.execute(treeNode, treeNodeNode, i, actionDialogConfirm2, false, actionDialogConfirm2._cfg.get("session_trans"));
                return;
            }
            CmdHelper.sendMessage(ActionDialogConfirm2.this._slot, 0, null);
        }
    };
    Handler h2 = new Handler(Looper.getMainLooper()) { // from class: com.hyll.Cmd.ActionDialogConfirm2.2
        @Override // android.os.Handler
        public void handleMessage(Message message) {
            if (message.arg1 == -1) {
                CmdHelper.sendMessage(ActionDialogConfirm2.this._slot, -1, null);
                return;
            }
            if (ActionDialogConfirm2.this._cfg.has("button1")) {
                TreeNode treeNode = ActionDialogConfirm2.this._widget;
                TreeNode treeNodeNode = ActionDialogConfirm2.this._cfg.node("button1");
                int i = ActionDialogConfirm2.this._vid;
                ActionDialogConfirm2 actionDialogConfirm2 = ActionDialogConfirm2.this;
                CmdHelper.execute(treeNode, treeNodeNode, i, actionDialogConfirm2, false, actionDialogConfirm2._cfg.get("session_trans"));
                CmdHelper.delSlot(ActionDialogConfirm2.this._slot);
                return;
            }
            CmdHelper.sendMessage(ActionDialogConfirm2.this._slot, 0, null);
        }
    };
    Handler h3 = new Handler(Looper.getMainLooper()) { // from class: com.hyll.Cmd.ActionDialogConfirm2.3
        @Override // android.os.Handler
        public void handleMessage(Message message) {
            if (message.arg1 == -1) {
                CmdHelper.sendMessage(ActionDialogConfirm2.this._slot, -1, null);
                return;
            }
            if (ActionDialogConfirm2.this._cfg.has("button2")) {
                TreeNode treeNode = ActionDialogConfirm2.this._widget;
                TreeNode treeNodeNode = ActionDialogConfirm2.this._cfg.node("button2");
                int i = ActionDialogConfirm2.this._vid;
                ActionDialogConfirm2 actionDialogConfirm2 = ActionDialogConfirm2.this;
                CmdHelper.execute(treeNode, treeNodeNode, i, actionDialogConfirm2, false, actionDialogConfirm2._cfg.get("session_trans"));
                CmdHelper.delSlot(ActionDialogConfirm2.this._slot);
                return;
            }
            CmdHelper.sendMessage(ActionDialogConfirm2.this._slot, 0, null);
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
        this._widget = treeNode;
        if (treeNode2.get("alert").equals("1")) {
            UtilsDialog.showConfirm2AlertConfig(treeNode2, this.h1, this.h2, this.h3);
            return 0;
        }
        UtilsDialog.showConfirm2Config(treeNode2, this.h1, this.h2, this.h3, null);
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
