package com.hyll.Cmd;

import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import com.hyll.Cmd.IAction;
import com.hyll.Utils.TreeNode;
import com.hyll.Utils.UtilsField;
import com.hyll.export.UtilsDialog;

/* loaded from: classes2.dex */
public class ActionMngChkPhone implements IAction, IAction.Delegate {
    protected TreeNode _cfg;
    protected int _slot;
    protected int _vid;
    TreeNode _widget;
    Handler h1 = new Handler(Looper.getMainLooper()) { // from class: com.hyll.Cmd.ActionMngChkPhone.1
        @Override // android.os.Handler
        public void handleMessage(Message message) {
            if (message.arg1 == -1) {
                CmdHelper.sendMessage(ActionMngChkPhone.this._slot, -1, null);
                return;
            }
            if (ActionMngChkPhone.this._cfg.has("button0")) {
                TreeNode treeNode = ActionMngChkPhone.this._widget;
                TreeNode treeNodeNode = ActionMngChkPhone.this._cfg.node("button0");
                int i = ActionMngChkPhone.this._vid;
                ActionMngChkPhone actionMngChkPhone = ActionMngChkPhone.this;
                CmdHelper.execute(treeNode, treeNodeNode, i, actionMngChkPhone, false, actionMngChkPhone._cfg.get("session_trans"));
                return;
            }
            CmdHelper.sendMessage(ActionMngChkPhone.this._slot, 0, null);
        }
    };
    Handler h2 = new Handler(Looper.getMainLooper()) { // from class: com.hyll.Cmd.ActionMngChkPhone.2
        @Override // android.os.Handler
        public void handleMessage(Message message) {
            if (message.arg1 == -1) {
                CmdHelper.sendMessage(ActionMngChkPhone.this._slot, -1, null);
                return;
            }
            if (ActionMngChkPhone.this._cfg.has("button1")) {
                TreeNode treeNode = ActionMngChkPhone.this._widget;
                TreeNode treeNodeNode = ActionMngChkPhone.this._cfg.node("button1");
                int i = ActionMngChkPhone.this._vid;
                ActionMngChkPhone actionMngChkPhone = ActionMngChkPhone.this;
                CmdHelper.execute(treeNode, treeNodeNode, i, actionMngChkPhone, false, actionMngChkPhone._cfg.get("session_trans"));
                return;
            }
            CmdHelper.sendMessage(ActionMngChkPhone.this._slot, 0, null);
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
        String strBphone = UtilsField.bphone();
        if (UtilsField.roleid().startsWith("R0") && strBphone.isEmpty()) {
            CmdHelper.sendEndMessage(this._slot, 0, null);
            UtilsDialog.showConfirmConfig(treeNode2, this.h1, this.h2);
        } else {
            CmdHelper.sendMessage(this._slot, 0, null);
        }
        return 0;
    }

    @Override // com.hyll.Cmd.IAction.Delegate
    public void finishExecute(int i, TreeNode treeNode) {
        CmdHelper.sendMessage(this._slot, i, treeNode);
    }

    @Override // com.hyll.Cmd.IAction.Delegate
    public void exceptinExecute(int i, TreeNode treeNode) {
        CmdHelper.sendMessage(this._slot, i, treeNode);
    }
}
