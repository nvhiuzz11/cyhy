package com.hyll.Controller;

import android.content.Context;
import android.widget.RelativeLayout;
import android.widget.ScrollView;
import com.alipay.sdk.m.l.c;
import com.alipay.sdk.m.u.b;
import com.alipay.sdk.m.x.d;
import com.hyll.Cmd.CmdHelper;
import com.hyll.Cmd.SendAction;
import com.hyll.Utils.Lang;
import com.hyll.Utils.ToastUtil;
import com.hyll.Utils.TreeNode;
import com.hyll.Utils.UtilsApp;
import com.hyll.Utils.UtilsField;
import com.hyll.ViewCreator.ViewHelper;
import com.hyll.export.UtilsVar;

/* loaded from: classes2.dex */
public class FormAcctController extends ConfigController {
    protected ScrollView _scroll;
    protected boolean _setbg;
    public long queryTime;
    public boolean updated;

    public void refreshTrans() {
    }

    public FormAcctController(Context context) {
        super(context);
        this._setbg = false;
        this.queryTime = 0L;
        this.updated = false;
        this._context = context;
    }

    @Override // com.hyll.Controller.ConfigController
    public String getName() {
        return getClass().getSimpleName();
    }

    @Override // com.hyll.Controller.ConfigController
    public void onResize() {
        onResizeView(0);
        setBackground(c.c);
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
        findView();
        checkView();
        initFormTitleView();
        setBackground(c.c);
        setTouchBack(this._layout, true);
        this._layout.setClickable(true);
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
            String str = this._vcfg.get("didAppear");
            if (!str.isEmpty() && this._loaded == 0) {
                CmdHelper.ctrlAction(this._widget, str, this._vid, this._trans);
                this._loaded = 1;
            }
            String str2 = this._vcfg.get("tips");
            if (!str2.isEmpty()) {
                ToastUtil.makeText(Lang.get(str2), 17);
            }
            ViewHelper.viewDidAppear(this._vid);
        }
        if (this._vcfg.get(d.w).equals("1")) {
            startDevQuery();
        }
        refreshTrans();
        super.viewDidAppear();
        ViewHelper.viewDidAppear(this._vid);
    }

    @Override // com.hyll.Controller.ConfigController
    public void viewDidDisappear() {
        UtilsField.unregUpdate(this);
        super.viewDidDisappear();
        ViewHelper.viewDidDisappear(this._vid);
        if (this._vcfg != null) {
            if (UtilsVar.appSave().equals("1")) {
                SendAction.saveAppCfg();
            }
            if (this._vcfg.get(d.w).equals("1")) {
                stopDevQuery();
            }
        }
    }

    @Override // com.hyll.Controller.ConfigController
    public synchronized void devQruery() {
        if (UtilsField.uid().isEmpty()) {
            return;
        }
        if (!this._vcfg.get("qryaction").isEmpty()) {
            CmdHelper.ctrlAction(this._widget, this._vcfg.get("qryaction"), this._vid, this._trans);
        }
        if (this._vcfg.get(d.w).equals("1")) {
            super.devQruery();
        }
    }

    @Override // com.hyll.Controller.ConfigController
    public void refreshData(int i, TreeNode treeNode) {
        ConfigActivity.topActivity().runOnUiThread(new Runnable() { // from class: com.hyll.Controller.FormAcctController.1
            @Override // java.lang.Runnable
            public void run() {
                TreeNode state = UtilsApp.getState();
                ViewHelper.updateField(FormAcctController.this._vid, state);
                if (FormAcctController.this._titleView != null) {
                    FormAcctController.this._titleView.refreshData(state);
                }
            }
        });
    }
}
