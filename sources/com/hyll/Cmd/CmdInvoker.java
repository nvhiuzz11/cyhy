package com.hyll.Cmd;

import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.util.Log;
import com.hyll.Activity.MainActivity;
import com.hyll.Cmd.IAction;
import com.hyll.Controller.ConfigActivity;
import com.hyll.Controller.ControllerHelper;
import com.hyll.Controller.UnLockController;
import com.hyll.Utils.Distribute;
import com.hyll.Utils.ErrorCode;
import com.hyll.Utils.MediaUtil;
import com.hyll.Utils.ToastUtil;
import com.hyll.Utils.TreeNode;
import com.hyll.Utils.UtilsApp;
import com.hyll.Utils.UtilsField;
import com.hyll.Utils.UtilsTips;
import com.hyll.ViewCreator.IViewCreator;
import com.hyll.ViewCreator.ViewHelper;
import com.hyll.export.UtilsDialog;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

/* loaded from: classes2.dex */
public class CmdInvoker implements IAction.Delegate {
    public TreeNode _actions;
    IAction.Delegate _call;
    public TreeNode _cfg;
    IAction _curaction;
    TreeNode _curcfg;
    public Iterator<String> _it;
    private int _mode;
    int _slot;
    String _sound;
    public TreeNode _step;
    int _viewid;
    public TreeNode _widget;
    public Set<String> _list = new TreeSet();
    public TreeNode _txn = new TreeNode();
    public TreeNode _rsp = null;
    String _loadStep = "";
    String _trans = "";
    int _index = 0;
    boolean _loading = false;
    boolean _showReset = false;
    boolean _showAlert = false;
    Handler _hcall = new Handler(Looper.getMainLooper()) { // from class: com.hyll.Cmd.CmdInvoker.1
        @Override // android.os.Handler
        public void handleMessage(Message message) {
            CmdInvoker.this.finishExecute(-1, null);
        }
    };
    Handler hAlert = new Handler(Looper.getMainLooper()) { // from class: com.hyll.Cmd.CmdInvoker.4
        @Override // android.os.Handler
        public void handleMessage(Message message) {
            if (CmdInvoker.this._showReset) {
                ControllerHelper.startControler(UtilsApp.gsAppCfg().node("actions.manager.paswd.showReset"), true);
            }
        }
    };

    @Override // com.hyll.Cmd.IAction.Delegate
    public void beginExecute(int i, TreeNode treeNode) {
    }

    void setTarget(IAction.Delegate delegate) {
        this._call = delegate;
    }

    public TreeNode getActions(TreeNode treeNode, int i, String str) {
        if (treeNode != null && treeNode.has(str)) {
            return treeNode.node(str);
        }
        return UtilsApp.gsAppCfg().node(str);
    }

    int execute(TreeNode treeNode, String str, int i, String str2) {
        boolean z;
        this._viewid = i;
        this._trans = str2;
        this._list.clear();
        this._txn.clear();
        this._index = 0;
        this._widget = treeNode;
        TreeNode actions = getActions(treeNode, i, str);
        this._actions = actions;
        this._cfg = actions;
        this._step = actions.node("steps");
        this._mode = UtilsField.getCmdMode(this._actions);
        this._list = this._step.enumerator(-14);
        this._loading = UtilsField.getShowLoading(this._actions);
        this._it = this._list.iterator();
        if (!this._list.isEmpty()) {
            if (this._loading) {
                UtilsDialog.showWaiting();
                z = true;
            } else {
                z = false;
            }
            this._slot = CmdHelper.getSlot(this, z);
            Log.i("lzhCmdIvoker get", this._slot + "");
            execute(true);
        }
        return 0;
    }

    int execute(int i, TreeNode treeNode, TreeNode treeNode2, String str) {
        boolean z;
        String str2 = treeNode2.get("action");
        this._widget = treeNode;
        this._viewid = i;
        this._trans = str;
        this._cfg = treeNode2;
        this._list.clear();
        this._txn.clear();
        this._index = 0;
        if (!str2.isEmpty()) {
            TreeNode actions = getActions(treeNode, i, str2);
            this._actions = actions;
            this._step = actions.node("steps");
        } else {
            TreeNode treeNodeNode = treeNode2.node("action");
            this._actions = treeNodeNode;
            this._step = treeNodeNode.node("steps");
        }
        this._list = this._step.enumerator(-14);
        this._loading = UtilsField.getShowLoading(this._actions);
        this._loadStep = this._actions.get("loadstep");
        if (!this._list.isEmpty()) {
            if (this._loading) {
                UtilsDialog.showWaiting();
                z = true;
            } else {
                z = false;
            }
            this._it = this._list.iterator();
            if (!this._loadStep.isEmpty()) {
                CmdHelper.setLoadStep(this._loadStep);
                if (ConfigActivity.topActivity() != null) {
                    ConfigActivity.topActivity().initLoadView();
                }
            }
            this._slot = CmdHelper.getSlot(this, z);
            Log.i("lzhCmdIvoker get", this._slot + "");
            execute(true);
        }
        return 0;
    }

    private int execute(boolean z) {
        this._curaction = null;
        while (this._it.hasNext()) {
            TreeNode treeNodeNode = this._step.node(this._it.next());
            this._curcfg = treeNodeNode;
            IAction action = CmdHelper.getAction(UtilsField.getType(treeNodeNode));
            String str = this._curcfg.get("runlang");
            String str2 = this._curcfg.get("check");
            if (str.isEmpty() || str.equals(Distribute.getLanguage())) {
                String str3 = this._curcfg.get("skiplang");
                if (str3.isEmpty() || !str3.equals(Distribute.getLanguage())) {
                    if (str2.isEmpty() || ViewHelper.checkCond(str2)) {
                        if (action != null) {
                            if (UtilsField.getReset(this._curcfg) > 0) {
                                this._txn.clear();
                            }
                            if (this._viewid >= 0 && UtilsField.getLoadData(this._curcfg) && this._txn != null) {
                                List<IViewCreator> viewList = ViewHelper.getViewList(this._viewid);
                                this._rsp = null;
                                if (viewList != null) {
                                    Iterator<IViewCreator> it = viewList.iterator();
                                    while (it.hasNext()) {
                                        it.next().setField(this._txn);
                                    }
                                }
                            }
                            if (this._curcfg.has("fields") && this._txn != null) {
                                this._txn.copy(this._curcfg.node("fields"));
                            }
                            if (this._curcfg.has("runvar") && this._txn != null) {
                                TreeNode treeNodeNode2 = this._curcfg.node("runvar");
                                for (String str4 : treeNodeNode2.enumerator(-1)) {
                                    String strSubstring = treeNodeNode2.get(str4);
                                    if (strSubstring.startsWith("config.")) {
                                        String strSubstring2 = strSubstring.substring(7);
                                        if (!UtilsApp.getCfg().get(strSubstring2).isEmpty()) {
                                            this._txn.set(str4, UtilsApp.getCfg().get(strSubstring2));
                                        }
                                    } else {
                                        if (strSubstring.startsWith("runtime.")) {
                                            strSubstring = strSubstring.substring(8);
                                        }
                                        if (!UtilsApp.gsRuntime().get(strSubstring).isEmpty()) {
                                            this._txn.set(str4, UtilsApp.gsRuntime().get(strSubstring));
                                        }
                                    }
                                }
                            }
                            if (this._curcfg.has("txnvar") && this._txn != null) {
                                TreeNode treeNodeNode3 = this._curcfg.node("txnvar");
                                TreeNode treeNodeGsSwap = UtilsApp.gsSwap();
                                for (String str5 : treeNodeNode3.enumerator(-1)) {
                                    String str6 = treeNodeNode3.get(str5);
                                    if (!treeNodeGsSwap.get(str6).isEmpty()) {
                                        this._txn.set(str5, treeNodeGsSwap.get(treeNodeNode3.get(str5)));
                                    } else if (!this._txn.get(str6).isEmpty()) {
                                        TreeNode treeNode = this._txn;
                                        treeNode.set(str5, treeNode.get(treeNodeNode3.get(str5)));
                                    }
                                }
                            }
                            if (this._curcfg.has("cpyvar") && this._txn != null) {
                                TreeNode treeNodeNode4 = this._curcfg.node("cpyvar");
                                for (String str7 : treeNodeNode4.enumerator(-1)) {
                                    String str8 = treeNodeNode4.get(str7);
                                    if (!str7.isEmpty() && !str8.isEmpty()) {
                                        this._txn.node(str7).copy(UtilsApp.gsSwap().node(str8));
                                    }
                                }
                            }
                            if (this._curcfg.has("acctvar") && this._txn != null) {
                                TreeNode treeNodeNode5 = this._curcfg.node("acctvar");
                                TreeNode acct = UtilsApp.getAcct();
                                if (acct != null) {
                                    for (String str9 : treeNodeNode5.enumerator(-1)) {
                                        String str10 = treeNodeNode5.get(str9);
                                        if (!acct.get(str10).isEmpty()) {
                                            this._txn.set(str9, acct.get(str10));
                                        }
                                    }
                                }
                            }
                            if (this._curcfg.has("devvar") && this._txn != null) {
                                TreeNode treeNodeNode6 = this._curcfg.node("devvar");
                                TreeNode treeNodeCurdev = UtilsField.curdev();
                                if (treeNodeCurdev != null) {
                                    for (String str11 : treeNodeNode6.enumerator(-1)) {
                                        String str12 = treeNodeNode6.get(str11);
                                        if (!treeNodeCurdev.get(str12).isEmpty()) {
                                            this._txn.set(str11, treeNodeCurdev.get(str12));
                                        }
                                    }
                                }
                            }
                            if (this._curcfg.has("trans") && this._txn != null) {
                                TreeNode treeNodeNode7 = this._curcfg.node("trans");
                                Iterator<String> it2 = treeNodeNode7.enumerator(-1).iterator();
                                String str13 = this._trans;
                                if (str13 == null || str13.isEmpty()) {
                                    while (it2.hasNext()) {
                                        String next = it2.next();
                                        String str14 = treeNodeNode7.get(next);
                                        if (!UtilsField.runtime().get(str14).isEmpty()) {
                                            this._txn.set(next, UtilsField.runtime().get(str14));
                                        } else if (next.equals("tid")) {
                                            this._txn.set(next, UtilsField.tid());
                                        }
                                    }
                                } else {
                                    TreeNode treeNodeNode8 = UtilsApp.gsTrans().node(this._trans);
                                    while (it2.hasNext()) {
                                        String next2 = it2.next();
                                        String str15 = treeNodeNode7.get(next2);
                                        if (!treeNodeNode8.get(str15).isEmpty()) {
                                            this._txn.set(next2, treeNodeNode8.get(str15));
                                        } else if (next2.equals("tid")) {
                                            if (!treeNodeNode8.get("term_id").isEmpty()) {
                                                this._txn.set(next2, treeNodeNode8.get("term_id"));
                                            } else {
                                                this._txn.set(next2, UtilsField.tid());
                                            }
                                        }
                                    }
                                }
                            }
                            if (this._curcfg.get("flowchar").equals("init")) {
                                ControllerHelper.initLoading();
                            }
                            this._curaction = action;
                            this._curcfg.set("session_trans", this._trans);
                            if (this._rsp != null) {
                                this._curcfg.set("i_s_mode", this._mode + "");
                                action.execute(this._widget, this._curcfg, this._rsp, this._slot, this._viewid);
                                return 0;
                            }
                            this._curcfg.set("i_s_mode", this._mode + "");
                            action.execute(this._widget, this._curcfg, this._txn, this._slot, this._viewid);
                            return 0;
                        }
                        this._index = this._list.size();
                        CmdHelper.delSlot(this._slot);
                        Log.i("lzhCmdIvoker del", this._slot + "");
                        return -1;
                    }
                }
            }
        }
        return 0;
    }

    @Override // com.hyll.Cmd.IAction.Delegate
    public void exceptinExecute(int i, TreeNode treeNode) {
        if (this._loading) {
            UtilsDialog.hideWaiting();
        }
        IAction.Delegate delegate = this._call;
        if (delegate != null) {
            delegate.exceptinExecute(i, treeNode);
        }
    }

    @Override // com.hyll.Cmd.IAction.Delegate
    public void finishExecute(int i, final TreeNode treeNode) {
        if (!UtilsField.getSucceed(treeNode, i)) {
            CmdHelper.delSlot(this._slot);
            if (this._loading) {
                UtilsDialog.hideWaiting();
            }
            if (treeNode != null) {
                if (UtilsField.getRetCode(treeNode).equals(ErrorCode.EX_RESET_PASWD)) {
                    this._showReset = true;
                    this._showAlert = true;
                    UtilsDialog.showResponse(treeNode, this.hAlert);
                } else if (!this._actions.get(UnLockController.MODE).equals("slient") && !treeNode.get("invoke_show_alert").equals("1")) {
                    this._showAlert = true;
                    treeNode.set("invoke_show_alert", "1");
                    if (!UtilsField.getRetMsg(treeNode).isEmpty()) {
                        if (UtilsApp.gsAppCfg().get("application.sys.alert").equals("toast")) {
                            ToastUtil.makeText(UtilsField.getRetMsg(treeNode), 17);
                        } else {
                            UtilsTips.showTips(UtilsField.getRetCode(treeNode), UtilsField.getRetMsg(treeNode), "images/cmd_warn.png");
                        }
                    }
                }
            }
            IAction.Delegate delegate = this._call;
            if (delegate != null) {
                delegate.exceptinExecute(i, treeNode);
            }
            Log.i("lzhCmdIvoker del", this._slot + "");
            if (!this._actions.get("sound").isEmpty()) {
                MediaUtil.audio(this._actions.get("sound"));
            }
            if (this._loadStep.isEmpty()) {
                return;
            }
            CmdHelper.setLoadStep("");
            return;
        }
        IAction iAction = this._curaction;
        if (iAction != null) {
            iAction.finish(this._cfg, treeNode);
        }
        if (treeNode != null && treeNode.get("req_rsp").equals("1")) {
            if (this._rsp == null) {
                this._rsp = new TreeNode();
            }
            this._rsp.copy(treeNode.node("body"));
        }
        if (treeNode == null) {
            treeNode = this._txn;
        }
        TreeNode treeNode2 = this._curcfg;
        if (treeNode2 != null) {
            if (this._viewid >= 0 && UtilsField.getUpdateData(treeNode2)) {
                if (this._rsp != null) {
                    MainActivity._mainAct.runOnUiThread(new Runnable() { // from class: com.hyll.Cmd.CmdInvoker.2
                        @Override // java.lang.Runnable
                        public void run() {
                            ViewHelper.updateField(CmdInvoker.this._viewid, CmdInvoker.this._rsp);
                        }
                    });
                } else {
                    MainActivity._mainAct.runOnUiThread(new Runnable() { // from class: com.hyll.Cmd.CmdInvoker.3
                        @Override // java.lang.Runnable
                        public void run() {
                            ViewHelper.updateField(CmdInvoker.this._viewid, treeNode);
                        }
                    });
                }
            } else if (this._viewid >= 0 && UtilsField.getUpdateDev(this._curcfg)) {
                List<IViewCreator> viewList = ViewHelper.getViewList(this._viewid);
                TreeNode treeNodeCurdev = UtilsField.curdev();
                if (viewList != null && treeNodeCurdev != null) {
                    Iterator<IViewCreator> it = viewList.iterator();
                    while (it.hasNext()) {
                        it.next().updateField(treeNodeCurdev);
                    }
                }
            }
        }
        if (this._it.hasNext()) {
            execute(false);
            return;
        }
        CmdHelper.delSlot(this._slot);
        if (this._loading) {
            UtilsDialog.hideWaiting();
        }
        IAction.Delegate delegate2 = this._call;
        if (delegate2 != null) {
            delegate2.finishExecute(i, treeNode);
        }
        Log.i("lzhCmdIvoker del", this._slot + "");
        if (this._loadStep.isEmpty()) {
            return;
        }
        CmdHelper.setLoadStep("");
    }

    @Override // com.hyll.Cmd.IAction.Delegate
    public void endExecute(int i, TreeNode treeNode) {
        CmdHelper.delSlot(this._slot);
        if (this._loading) {
            UtilsDialog.hideWaiting();
        }
        IAction.Delegate delegate = this._call;
        if (delegate != null) {
            delegate.endExecute(i, treeNode);
        }
    }
}
