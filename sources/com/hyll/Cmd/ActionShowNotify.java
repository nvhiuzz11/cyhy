package com.hyll.Cmd;

import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import com.hyll.Activity.MainActivity;
import com.hyll.Cmd.IAction;
import com.hyll.Utils.DateTime;
import com.hyll.Utils.Lang;
import com.hyll.Utils.TreeNode;
import com.hyll.Utils.UtilsApp;
import com.hyll.speech.Constant;

/* loaded from: classes2.dex */
public class ActionShowNotify implements IAction, IAction.Delegate {
    protected TreeNode _cfg;
    protected TreeNode _msg;
    protected int _slot;
    protected int _slot2;
    protected int _vid;
    TreeNode _widget;
    Handler h2 = new Handler(Looper.getMainLooper()) { // from class: com.hyll.Cmd.ActionShowNotify.1
        @Override // android.os.Handler
        public void handleMessage(Message message) {
            CmdHelper.sendMessage(ActionShowNotify.this._slot, 0, null);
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
        this._slot = i;
        this._cfg = treeNode2;
        this._msg = treeNode3;
        this._vid = i2;
        this._widget = treeNode;
        final TreeNode treeNodeNode = treeNode2.node("tips");
        Handler handler = new Handler(Looper.getMainLooper()) { // from class: com.hyll.Cmd.ActionShowNotify.2
            @Override // android.os.Handler
            public void handleMessage(Message message) {
                if (message.what == 0) {
                    CmdHelper.viewAction(ActionShowNotify.this._vid, ActionShowNotify.this._widget, treeNodeNode, null, "");
                }
            }
        };
        MainActivity.topActivity().showTips(treeNodeNode.get("title"), treeNodeNode.get("msg"), handler, Constant.SAMPLE_8K);
        return 0;
    }

    public void showTips(String str, long j) {
        if (j > UtilsApp.gsAppCfg().getInt("application.tips.module") * DateTime.secOfDay || !Lang.has("lang.module.tips." + str)) {
            return;
        }
        final TreeNode treeNodeNode = Lang.node("lang.module.tips." + str);
        MainActivity.topActivity().showTips(treeNodeNode.get("title"), String.format(treeNodeNode.get("msg"), Long.valueOf(((int) j) / DateTime.secOfDay)), new Handler(Looper.getMainLooper()) { // from class: com.hyll.Cmd.ActionShowNotify.3
            @Override // android.os.Handler
            public void handleMessage(Message message) {
                if (message.what == 0) {
                    CmdHelper.viewAction(ActionShowNotify.this._vid, ActionShowNotify.this._widget, treeNodeNode, null, "");
                }
            }
        }, Constant.SAMPLE_8K);
    }

    @Override // com.hyll.Cmd.IAction.Delegate
    public void exceptinExecute(int i, TreeNode treeNode) {
        CmdHelper.sendMessage(this._slot2, i, treeNode);
    }
}
