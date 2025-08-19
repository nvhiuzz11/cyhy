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
import com.hyll.Utils.UtilsField;
import com.hyll.export.UtilsDialog;
import com.hyll.speech.Constant;

/* loaded from: classes2.dex */
public class ActionModuleTips implements IAction, IAction.Delegate {
    protected TreeNode _cfg;
    protected int _slot;
    protected String _tid;
    protected int _vid = 0;
    TreeNode _widget;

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
        return "if";
    }

    @Override // com.hyll.Cmd.IAction
    public int execute(TreeNode treeNode, TreeNode treeNode2, TreeNode treeNode3, int i, int i2) {
        TreeNode treeNodeCurdev = UtilsField.curdev();
        this._cfg = treeNode2;
        this._slot = i;
        this._vid = i2;
        this._widget = treeNode;
        if (treeNodeCurdev == null) {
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
        }
        CmdHelper.sendMessage(this._slot, 0, null);
        return 0;
    }

    public void showTips(String str, long j) {
        if (j > UtilsApp.gsAppCfg().getInt("application.tips.module") * DateTime.secOfDay || !Lang.has("lang.module.tips." + str)) {
            return;
        }
        final TreeNode treeNodeNode = Lang.node("lang.module.tips." + str);
        MainActivity.topActivity().showTips(treeNodeNode.get("title"), String.format(treeNodeNode.get("msg"), Long.valueOf(((int) j) / DateTime.secOfDay)), new Handler(Looper.getMainLooper()) { // from class: com.hyll.Cmd.ActionModuleTips.1
            @Override // android.os.Handler
            public void handleMessage(Message message) {
                if (message.what == 0) {
                    CmdHelper.viewAction(ActionModuleTips.this._vid, ActionModuleTips.this._widget, treeNodeNode, null, "");
                }
            }
        }, Constant.SAMPLE_8K);
    }

    public void checkModule(TreeNode treeNode) {
        long jCurrentTimeMillis = System.currentTimeMillis() / 1000;
        String str = this._cfg.get("module_id");
        String str2 = UtilsField.tid() + this._cfg.get("module_id");
        if (treeNode.has(str2)) {
            TreeNode treeNodeNode = treeNode.node(str2);
            if (treeNodeNode.get("expire_date").isEmpty()) {
                return;
            }
            long j = treeNodeNode.getLong("expire_date");
            if (j < 0 || j == 1) {
                return;
            }
            long j2 = j - jCurrentTimeMillis;
            if (j2 > 0) {
                showTips(str, j2);
            }
        }
    }

    @Override // com.hyll.Cmd.IAction.Delegate
    public void exceptinExecute(int i, TreeNode treeNode) {
        UtilsDialog.hideWaiting();
    }
}
