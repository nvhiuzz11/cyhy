package com.hyll.Controller;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.widget.RelativeLayout;
import android.widget.ScrollView;
import androidx.exifinterface.media.ExifInterface;
import com.alipay.sdk.m.l.c;
import com.alipay.sdk.m.u.b;
import com.baidu.speech.asr.SpeechConstant;
import com.hyll.Activity.MainActivity;
import com.hyll.Cmd.CmdHelper;
import com.hyll.Cmd.IAction;
import com.hyll.Cmd.SendAction;
import com.hyll.Utils.TreeNode;
import com.hyll.Utils.UtilsApp;
import com.hyll.Utils.UtilsField;
import com.hyll.ViewCreator.ViewHelper;
import com.hyll.export.UtilsDialog;
import com.hyll.export.UtilsVar;

/* loaded from: classes2.dex */
public class PayController extends ConfigController implements IAction.Delegate {
    protected TreeNode _contact;
    int _finish;
    protected ScrollView _scroll;
    protected boolean _setbg;
    public long checkTime;
    public long queryTime;
    public boolean updated;

    @Override // com.hyll.Cmd.IAction.Delegate
    public void beginExecute(int i, TreeNode treeNode) {
    }

    @Override // com.hyll.Cmd.IAction.Delegate
    public void endExecute(int i, TreeNode treeNode) {
    }

    @Override // com.hyll.Cmd.IAction.Delegate
    public void exceptinExecute(int i, TreeNode treeNode) {
    }

    public PayController(Context context) {
        super(context);
        this._setbg = false;
        this._contact = null;
        this.queryTime = 0L;
        this.checkTime = 0L;
        this.updated = false;
        this._finish = 0;
        this._context = context;
    }

    @Override // com.hyll.Controller.ConfigController
    public String getName() {
        return getClass().getSimpleName();
    }

    @Override // com.hyll.Controller.ConfigController
    public void onResize() {
        onResizeView(0);
        setBackground("tab");
        ViewHelper.onResize(this._vid);
    }

    protected void checkView() {
        if (loadView(0) == 0 && this._lrect.height() > this.playout.height) {
            RelativeLayout.LayoutParams layoutParams = new RelativeLayout.LayoutParams(-1, -1);
            layoutParams.leftMargin = 0;
            layoutParams.topMargin = 0;
            layoutParams.height = this._lrect.height() + (layoutParams.width / 2);
            layoutParams.width = this.playout.width;
            ScrollView scrollView = new ScrollView(getContext());
            this._scroll = scrollView;
            scrollView.setLayoutParams(this.playout);
            removeView(this._layout);
            this._scroll.addView(this._layout, layoutParams);
            this._scroll.fullScroll(33);
            addView(this._scroll);
        }
    }

    @Override // com.hyll.Controller.ConfigController
    public void viewDidLoad() {
        this._vcfg.set("titlebar.left.visibile", "1");
        TreeNode treeNodeNode = UtilsApp.gsAppCfg().node("payinfo");
        if (treeNodeNode.size() == 1) {
            String str = treeNodeNode.node("[0000]").get("param1");
            if (str.equals("rcharge")) {
                setConfig("widget.form.pay_card");
            } else if (str.equals(SpeechConstant.CONTACT)) {
                this._contact = treeNodeNode.node("[0000]");
                setConfig("widget.form.pay_contact");
            }
        }
        findView();
        checkView();
        initFormTitleView();
        setBackground(c.c);
        setTouchBack(this._layout, true);
        this._layout.setClickable(true);
        this._drole = UtilsField.roleid();
        if (this._contact != null) {
            ViewHelper.updateField(this._vid, this._contact);
        }
        if (UtilsApp.gsAppCfg().node("paytips").size() > 0) {
            ViewHelper.updateField(this._vid, UtilsApp.gsAppCfg().node("paytips"));
        }
    }

    protected void release() {
        if (this._vid != -1) {
            return;
        }
        this._layout.removeAllViews();
        ViewHelper.release(this._vid);
        this._vid = -1;
    }

    @Override // com.hyll.Controller.ConfigController
    public void viewDidAppear() {
        UtilsField.regUpdate(this);
        if (this._vcfg != null && System.currentTimeMillis() - this.queryTime > b.a) {
            this.queryTime = System.currentTimeMillis();
            refreshData(0, null);
            ViewHelper.viewDidAppear(this._vid);
        }
        setDevQuery(1);
        super.viewDidAppear();
        ViewHelper.viewDidAppear(this._vid);
        showLoading();
    }

    @Override // com.hyll.Controller.ConfigController
    public void viewDidDisappear() {
        UtilsField.unregUpdate(this);
        super.viewDidDisappear();
        ViewHelper.viewDidDisappear(this._vid);
        if (this._vcfg == null || !UtilsVar.appSave().equals("1")) {
            return;
        }
        SendAction.saveAppCfg();
    }

    @Override // com.hyll.Controller.ConfigController
    public synchronized void devQruery() {
        if (UtilsField.uid().isEmpty()) {
            return;
        }
        showLoading();
    }

    public void showLoading() {
        long jCurrentTimeMillis = System.currentTimeMillis();
        if (UtilsVar.paySsn().isEmpty() || this._finish != 0) {
            return;
        }
        long jPayTime = UtilsVar.payTime();
        if (this.checkTime == 0) {
            this.checkTime = jCurrentTimeMillis;
        }
        if (jCurrentTimeMillis - jPayTime >= 120 || jPayTime <= 0) {
            return;
        }
        if (jCurrentTimeMillis - this.checkTime > 30000) {
            this._finish = 1;
            MainActivity._mainAct.showLoading2();
            UtilsDialog.showAlert("lang.usr.pay.confirmSuccess", (Handler) null);
        } else {
            UtilsApp.gsSwap().set("pay.sys_ssn", UtilsVar.paySsn());
            CmdHelper.ctrlAction(this._widget, "actions.usr.pay_check", this, -1, "");
        }
    }

    @Override // com.hyll.Controller.ConfigController
    public void refreshData(int i, TreeNode treeNode) {
        if (this._updsdt <= 0 && UtilsField.curdev() != null) {
            ConfigActivity.topActivity().runOnUiThread(new Runnable() { // from class: com.hyll.Controller.PayController.1
                @Override // java.lang.Runnable
                public void run() {
                    TreeNode treeNodeCurdev = UtilsField.curdev();
                    ViewHelper.updateField(PayController.this._vid, treeNodeCurdev);
                    PayController.this._updsdt = System.currentTimeMillis();
                    if (PayController.this._titleView != null) {
                        PayController.this._titleView.refreshData(treeNodeCurdev);
                    }
                }
            });
        }
    }

    @Override // com.hyll.Cmd.IAction.Delegate
    public void finishExecute(int i, TreeNode treeNode) {
        if (treeNode.node("body").get("pay_flg").equals(ExifInterface.LATITUDE_SOUTH) && this._finish == 0) {
            this._finish = 1;
            MainActivity._mainAct.hideLoading2();
            UtilsVar.setPaySsn("");
            UtilsDialog.showAlert("lang.usr.pay.success", new Handler(Looper.getMainLooper()) { // from class: com.hyll.Controller.PayController.2
                @Override // android.os.Handler
                public void handleMessage(Message message) {
                    ControllerHelper.popControler(true);
                }
            });
        }
    }
}
