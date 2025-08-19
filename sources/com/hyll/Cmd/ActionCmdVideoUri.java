package com.hyll.Cmd;

import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import com.hyll.Cmd.IAction;
import com.hyll.Utils.Callback;
import com.hyll.Utils.TreeNode;
import com.hyll.Utils.UtilsField;
import com.hyll.export.UtilsDialog;
import com.tencent.connect.common.Constants;

/* loaded from: classes2.dex */
public class ActionCmdVideoUri implements IAction, IAction.Delegate {
    static Callback.Alert alertCallback = new Callback.Alert() { // from class: com.hyll.Cmd.ActionCmdVideoUri.4
        @Override // com.hyll.Utils.Callback.Alert
        public void execute(int i) {
        }
    };
    protected TreeNode _cfg;
    protected TreeNode _map;
    protected int _slot;
    int _vid;
    long _wait;
    Handler h1 = new Handler(Looper.getMainLooper()) { // from class: com.hyll.Cmd.ActionCmdVideoUri.1
        @Override // android.os.Handler
        public void handleMessage(Message message) {
            if (message.arg1 == -1) {
                return;
            }
            TreeNode treeNodeCurdev = UtilsField.curdev();
            if (treeNodeCurdev != null) {
                treeNodeCurdev.set("video_flag", "1");
            }
            String str = ActionCmdVideoUri.this._cfg.get("code");
            int cmdMode = UtilsField.getCmdMode(ActionCmdVideoUri.this._cfg);
            ActionCmdVideoUri.this._map.set("video_chnl", "1");
            Command.sendTcp(str, ActionCmdVideoUri.this._cfg, ActionCmdVideoUri.this._map, cmdMode, ActionCmdVideoUri.this._slot, ActionCmdVideoUri.this._vid);
        }
    };
    Handler h2 = new Handler(Looper.getMainLooper()) { // from class: com.hyll.Cmd.ActionCmdVideoUri.2
        @Override // android.os.Handler
        public void handleMessage(Message message) {
            if (message.arg1 == -1) {
                return;
            }
            TreeNode treeNodeCurdev = UtilsField.curdev();
            if (treeNodeCurdev != null) {
                treeNodeCurdev.set("video_flag", "2");
            }
            String str = ActionCmdVideoUri.this._cfg.get("code");
            int cmdMode = UtilsField.getCmdMode(ActionCmdVideoUri.this._cfg);
            ActionCmdVideoUri.this._map.set("video_chnl", "2");
            Command.sendTcp(str, ActionCmdVideoUri.this._cfg, ActionCmdVideoUri.this._map, cmdMode, ActionCmdVideoUri.this._slot, ActionCmdVideoUri.this._vid);
        }
    };
    Handler h3 = new Handler(Looper.getMainLooper()) { // from class: com.hyll.Cmd.ActionCmdVideoUri.3
        @Override // android.os.Handler
        public void handleMessage(Message message) {
            UtilsDialog.hideWaiting();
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

    @Override // com.hyll.Cmd.IAction.Delegate
    public void finishExecute(int i, TreeNode treeNode) {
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
        this._map = treeNode3;
        TreeNode treeNodeModules = UtilsField.modules();
        if (treeNodeModules != null && treeNodeModules.has(Constants.VIA_REPORT_TYPE_JOININ_GROUP)) {
            String str = treeNodeModules.node(Constants.VIA_REPORT_TYPE_JOININ_GROUP).get("term_type");
            if (str.length() == 5 && str.charAt(3) == '2') {
                UtilsDialog.showConfirm2(treeNode2, "lang.module.alert.mod_13_idx_0_1", this.h1, this.h2, this.h3, (Handler) null);
                return 0;
            }
        }
        TreeNode treeNodeCurdev = UtilsField.curdev();
        if (treeNodeCurdev != null) {
            treeNodeCurdev.set("video_flag", "1");
        }
        Command.sendTcp(this._cfg.get("code"), this._cfg, this._map, UtilsField.getCmdMode(this._cfg), this._slot, this._vid);
        return 0;
    }

    @Override // com.hyll.Cmd.IAction.Delegate
    public void exceptinExecute(int i, TreeNode treeNode) {
        CmdHelper.sendMessage(this._slot, i, treeNode);
    }
}
