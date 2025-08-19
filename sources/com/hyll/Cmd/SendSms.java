package com.hyll.Cmd;

import com.hyll.Cmd.IAction;
import com.hyll.Utils.TreeNode;
import com.hyll.Utils.UtilsApp;

/* loaded from: classes2.dex */
public class SendSms implements ICommand {
    private IAction.Delegate _call;

    @Override // com.hyll.Cmd.ICommand, com.hyll.Cmd.IAction
    public String type() {
        return "cmdtcp";
    }

    @Override // com.hyll.Cmd.ICommand
    public int send(String str, TreeNode treeNode, TreeNode treeNode2, int i, int i2, int i3) {
        IAction.Delegate delegate = this._call;
        if (delegate != null) {
            delegate.beginExecute(0, treeNode2);
        }
        return 0;
    }

    @Override // com.hyll.Cmd.ICommand
    public void setDelegate(IAction.Delegate delegate) {
        this._call = delegate;
    }

    @Override // com.hyll.Cmd.ICommand
    public void onRequestCompleted(int i, String str) {
        IAction.Delegate delegate = this._call;
        if (delegate != null) {
            delegate.finishExecute(i, UtilsApp.gsTxnRecv());
        }
    }
}
