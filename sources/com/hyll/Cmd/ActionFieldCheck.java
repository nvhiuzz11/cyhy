package com.hyll.Cmd;

import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import com.hyll.Cmd.IAction;
import com.hyll.Controller.UnLockController;
import com.hyll.Utils.TreeNode;
import com.hyll.export.UtilsDialog;
import com.hyll.speech.Constant;

/* loaded from: classes2.dex */
public class ActionFieldCheck implements IAction, IAction.Delegate {
    protected TreeNode _cfg;
    protected int _slot;
    protected int _vid;
    TreeNode _widget;
    Handler h1 = new Handler(Looper.getMainLooper()) { // from class: com.hyll.Cmd.ActionFieldCheck.1
        @Override // android.os.Handler
        public void handleMessage(Message message) {
            CmdHelper.sendMessage(ActionFieldCheck.this._slot, -1, null);
        }
    };
    Handler hc1 = new Handler(Looper.getMainLooper()) { // from class: com.hyll.Cmd.ActionFieldCheck.2
        @Override // android.os.Handler
        public void handleMessage(Message message) {
            if (message.arg1 == -1) {
                CmdHelper.sendMessage(ActionFieldCheck.this._slot, -1, null);
                return;
            }
            if (ActionFieldCheck.this._cfg.has("button0")) {
                TreeNode treeNode = ActionFieldCheck.this._widget;
                TreeNode treeNodeNode = ActionFieldCheck.this._cfg.node("button0");
                int i = ActionFieldCheck.this._vid;
                ActionFieldCheck actionFieldCheck = ActionFieldCheck.this;
                CmdHelper.execute(treeNode, treeNodeNode, i, actionFieldCheck, false, actionFieldCheck._cfg.get("session_trans"));
                return;
            }
            CmdHelper.sendMessage(ActionFieldCheck.this._slot, -1, null);
        }
    };
    Handler hc2 = new Handler(Looper.getMainLooper()) { // from class: com.hyll.Cmd.ActionFieldCheck.3
        @Override // android.os.Handler
        public void handleMessage(Message message) {
            if (message.arg1 == -1) {
                CmdHelper.sendMessage(ActionFieldCheck.this._slot, -1, null);
                return;
            }
            if (ActionFieldCheck.this._cfg.has("button1")) {
                TreeNode treeNode = ActionFieldCheck.this._widget;
                TreeNode treeNodeNode = ActionFieldCheck.this._cfg.node("button1");
                int i = ActionFieldCheck.this._vid;
                ActionFieldCheck actionFieldCheck = ActionFieldCheck.this;
                CmdHelper.execute(treeNode, treeNodeNode, i, actionFieldCheck, false, actionFieldCheck._cfg.get("session_trans"));
                CmdHelper.delSlot(ActionFieldCheck.this._slot);
                return;
            }
            CmdHelper.sendMessage(ActionFieldCheck.this._slot, -1, null);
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
        String str = treeNode2.get("field");
        String str2 = treeNode2.get(Constant.VAD_INPUT);
        String str3 = treeNode3.get(str);
        this._cfg = treeNode2;
        this._slot = i;
        this._vid = i2;
        this._widget = treeNode;
        if (str2.equals("lname")) {
            if (str3.length() < 3) {
                showAlert("lang.usr.field.lname", this.h1);
                return -1;
            }
        } else if (str2.equals("phone")) {
            if (str3.length() < 6) {
                showAlert("lang.usr.field.phone", this.h1);
                return -1;
            }
        } else if (str2.equals("paswd")) {
            if (str3.length() < 6) {
                showAlert("lang.usr.field.paswd", this.h1);
                return -1;
            }
        } else if (str2.equals("agreement")) {
            if (!str3.equals("1")) {
                showAlert("lang.usr.field.agreement", this.h1);
                return -1;
            }
        } else if (str2.equals("field")) {
            int i3 = treeNode2.getInt("minLen");
            int i4 = treeNode2.getInt("maxLen");
            if (i3 > 0 && str3.length() < i3) {
                showAlert(treeNode2.get("alert"), this.h1);
                return -1;
            }
            if (i4 > 0 && str3.length() > i4) {
                showAlert(treeNode2.get("alert"), this.h1);
                return -1;
            }
        }
        CmdHelper.sendMessage(this._slot, 0, null);
        return 0;
    }

    public void showAlert(String str, Handler handler) {
        if (this._cfg.get(UnLockController.MODE).equals("confirm")) {
            UtilsDialog.showConfirm(this._cfg.get("alert"), this.hc1, this.hc2);
        } else {
            UtilsDialog.showAlert(str, this.h1);
        }
    }

    @Override // com.hyll.Cmd.IAction.Delegate
    public void exceptinExecute(int i, TreeNode treeNode) {
        CmdHelper.sendMessage(this._slot, i, treeNode);
        CmdHelper.delSlot(this._slot);
    }
}
