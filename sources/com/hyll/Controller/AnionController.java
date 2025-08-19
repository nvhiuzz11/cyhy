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
import com.hyll.Utils.MyApplication;
import com.hyll.Utils.ToastUtil;
import com.hyll.Utils.TreeNode;
import com.hyll.Utils.UtilsBt;
import com.hyll.Utils.UtilsField;
import com.hyll.ViewCreator.ViewHelper;
import com.hyll.export.UtilsVar;

/* loaded from: classes2.dex */
public class AnionController extends ConfigController {
    protected ScrollView _scroll;
    protected boolean _setbg;
    public long queryTime;
    public boolean updated;

    public AnionController(Context context) {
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
        this._drole = UtilsField.roleid();
        String string = UtilsBt.getString("anion.mac");
        TreeNode treeNodeCurdev = UtilsField.curdev();
        if (string.isEmpty() || treeNodeCurdev == null) {
            return;
        }
        if (MyApplication.bleAnion().isConnected()) {
            treeNodeCurdev.set("anion_ol", "1");
        } else {
            treeNodeCurdev.set("anion_ol", "0");
            MyApplication.bleAnion().connect(string);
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
        if (!this._drole.equals(UtilsField.roleid()) || !this._dtype.equals(UtilsField.getDevType(null))) {
            this._drole = UtilsField.roleid();
            this._dtype = UtilsField.getDevType(null);
            viewDidLoad();
        }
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
            if (this._vcfg.get("updatefield").equals("1")) {
                TreeNode treeNode = new TreeNode();
                ViewHelper.setField(this._vid, treeNode);
                ViewHelper.updateField(this._vid, treeNode);
            }
            if (!this._vcfg.get("qryst").isEmpty()) {
                setDevQuery(this._vcfg.getInt("qryst"));
            }
            ViewHelper.viewDidAppear(this._vid);
        }
        refreshData(0, null);
        super.viewDidAppear();
        ViewHelper.viewDidAppear(this._vid);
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
        if (!this._vcfg.get("qryaction").isEmpty()) {
            CmdHelper.ctrlAction(this._widget, this._vcfg.get("qryaction"), this._vid, this._trans);
        }
        if (this._vcfg.get(d.w).equals("1")) {
            super.devQruery();
        }
    }

    @Override // com.hyll.Controller.ConfigController
    public void refreshData(int i, TreeNode treeNode) {
        if (UtilsField.curdev() == null) {
            return;
        }
        ConfigActivity.topActivity().runOnUiThread(new Runnable() { // from class: com.hyll.Controller.AnionController.1
            @Override // java.lang.Runnable
            public void run() {
                TreeNode treeNodeCurdev = UtilsField.curdev();
                ViewHelper.updateField(AnionController.this._vid, treeNodeCurdev);
                if (AnionController.this._titleView != null) {
                    AnionController.this._titleView.refreshData(treeNodeCurdev);
                }
            }
        });
    }
}
