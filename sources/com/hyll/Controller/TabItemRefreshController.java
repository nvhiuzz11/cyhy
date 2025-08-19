package com.hyll.Controller;

import android.content.Context;
import android.graphics.Rect;
import android.os.Handler;
import android.os.Message;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import com.alipay.sdk.m.x.d;
import com.hyll.Cmd.CmdHelper;
import com.hyll.Cmd.SendAction;
import com.hyll.Utils.DateTime;
import com.hyll.Utils.DensityUtil;
import com.hyll.Utils.ImageLoader;
import com.hyll.Utils.ScreenUtil;
import com.hyll.Utils.TreeNode;
import com.hyll.Utils.UtilsApp;
import com.hyll.Utils.UtilsField;
import com.hyll.View.MyRefreshRelativeLayout;
import com.hyll.View.PullToRefreshLayout;
import com.hyll.View.TitleBarView;
import com.hyll.ViewCreator.ViewHelper;
import com.hyll.cyhy2.R;
import com.hyll.map.MapUtils;

/* loaded from: classes2.dex */
public class TabItemRefreshController extends PullToRefreshLayout {
    String _lsupdstr;
    Rect rect;

    public TabItemRefreshController(Context context) {
        super(context);
        this.rect = new Rect();
        this._lsupdstr = "";
    }

    @Override // com.hyll.Controller.ConfigController
    public String getName() {
        return getClass().getSimpleName();
    }

    @Override // com.hyll.Controller.ConfigController
    protected void findView() {
        removeAllViews();
        this._root = this;
        this._bgimg = new ImageView(getContext());
        this._titleView = new TitleBarView(getContext());
        this._layout = new MyRefreshRelativeLayout(getContext());
        RelativeLayout.LayoutParams layoutParams = new RelativeLayout.LayoutParams(-1, -1);
        layoutParams.leftMargin = 0;
        layoutParams.topMargin = 0;
        layoutParams.width = ConfigActivity._width;
        layoutParams.height = ConfigActivity._screen_height;
        setLayoutParams(layoutParams);
        setBackgroundColor(getResources().getColor(R.color.white));
        this.refreshView = ConfigActivity._mainAct.getLayoutInflater().inflate(R.layout.refresh_head, (ViewGroup) null);
        this.pullableView = (MyRefreshRelativeLayout) this._layout;
        addView(this.refreshView);
        addView(this._layout);
        addView(this._titleView);
        addView(this._bgimg, layoutParams);
        setOnRefreshListener(new MyListener());
    }

    public class MyListener implements PullToRefreshLayout.OnRefreshListener {
        public MyListener() {
        }

        /* JADX WARN: Type inference failed for: r0v0, types: [com.hyll.Controller.TabItemRefreshController$MyListener$1] */
        @Override // com.hyll.View.PullToRefreshLayout.OnRefreshListener
        public void onRefresh(final PullToRefreshLayout pullToRefreshLayout) {
            new Handler() { // from class: com.hyll.Controller.TabItemRefreshController.MyListener.1
                @Override // android.os.Handler
                public void handleMessage(Message message) {
                    pullToRefreshLayout.refreshFinish(0);
                    SendAction.queryDevSt();
                }
            }.sendEmptyMessageDelayed(0, 1000L);
        }

        /* JADX WARN: Type inference failed for: r0v0, types: [com.hyll.Controller.TabItemRefreshController$MyListener$2] */
        @Override // com.hyll.View.PullToRefreshLayout.OnRefreshListener
        public void onLoadMore(final PullToRefreshLayout pullToRefreshLayout) {
            new Handler() { // from class: com.hyll.Controller.TabItemRefreshController.MyListener.2
                @Override // android.os.Handler
                public void handleMessage(Message message) {
                    pullToRefreshLayout.loadmoreFinish(0);
                }
            }.sendEmptyMessageDelayed(0, 1000L);
        }
    }

    @Override // com.hyll.Controller.ConfigController
    public boolean setConfig(TreeNode treeNode) {
        super.setConfig(treeNode);
        this._cfg = treeNode;
        if (!UtilsApp.loadFileWidget(this._widget, this._cfgPath)) {
            return false;
        }
        this._vcfg = this._widget.node(this._cfg.get("widget"));
        return true;
    }

    private void resizeView() {
        int iDip2px;
        int i = ConfigActivity._width;
        int iMainTabHeight = ConfigActivity._app_height - ((int) UtilsField.mainTabHeight(this._activity, null));
        int dimension = (int) getResources().getDimension(R.dimen.fragment_title_head);
        if (this._vcfg == null) {
            return;
        }
        if (this._vcfg.getInt("titlebar.height") < 0) {
            dimension = 0;
        } else if (!this._vcfg.get("titlebar.height").isEmpty() && (iDip2px = DensityUtil.dip2px(getContext(), this._vcfg.getInt("titlebar.height"))) > 20) {
            dimension = iDip2px;
        }
        RelativeLayout.LayoutParams layoutParams = new RelativeLayout.LayoutParams(-1, -1);
        if (ScreenUtil.showFullScreen()) {
            layoutParams.leftMargin = 0;
            layoutParams.topMargin = 0;
            layoutParams.width = ConfigActivity._width;
            layoutParams.height = ConfigActivity._sttop + dimension;
        } else {
            layoutParams.leftMargin = 0;
            layoutParams.topMargin = 0;
            layoutParams.width = ConfigActivity._width;
            layoutParams.height = dimension;
        }
        this._titleView.setLayoutParams(layoutParams);
        RelativeLayout.LayoutParams layoutParams2 = new RelativeLayout.LayoutParams(-1, -1);
        if (this._vcfg.get("full").equals("1")) {
            if (ScreenUtil.showFullScreen()) {
                layoutParams2.leftMargin = 0;
                layoutParams2.topMargin = ConfigActivity._sttop;
                layoutParams2.width = ConfigActivity._width;
                layoutParams2.height = iMainTabHeight - ConfigActivity._sttop;
            } else {
                layoutParams2.leftMargin = 0;
                layoutParams2.topMargin = 0;
                layoutParams2.width = ConfigActivity._width;
                layoutParams2.height = iMainTabHeight;
            }
        } else if (ScreenUtil.showFullScreen()) {
            layoutParams2.leftMargin = 0;
            layoutParams2.topMargin = ConfigActivity._sttop + dimension;
            layoutParams2.width = ConfigActivity._width;
            layoutParams2.height = (iMainTabHeight - dimension) - ConfigActivity._sttop;
        } else {
            layoutParams2.leftMargin = 0;
            layoutParams2.topMargin = dimension;
            layoutParams2.width = ConfigActivity._width;
            layoutParams2.height = iMainTabHeight - dimension;
        }
        this.rect.left = 0;
        this.rect.top = 0;
        this.rect.right = ConfigActivity._width;
        this.rect.bottom = layoutParams.height;
        this._titleView.reinitView(this.rect);
        this._layout._ih = layoutParams2.height;
        this._layout._iw = i;
        layoutParams2.width *= 2;
        this._layout.setLayoutParams(layoutParams2);
    }

    @Override // com.hyll.Controller.ConfigController
    public void onResize() {
        onResizeView((int) UtilsField.mainTabHeight(getContext(), null));
        ViewHelper.onResize(this._vid);
    }

    @Override // com.hyll.Controller.ConfigController
    public void viewDidLoad() {
        findView();
        loadView((int) UtilsField.mainTabHeight(getContext(), null));
        setBackground("tab");
    }

    @Override // com.hyll.Controller.ConfigController
    protected void setBackground(String str) {
        if (this._vcfg == null || this._bgimg == null) {
            return;
        }
        this._bgimg.setScaleType(ImageView.ScaleType.CENTER_CROP);
        if (this._vcfg.has("background")) {
            String str2 = this._vcfg.get("background.image");
            if (str2 != null && !str2.isEmpty()) {
                this._root.setBackground(ImageLoader.getDrawable(ConfigActivity.topActivity(), str2, false));
                return;
            } else {
                if (this._vcfg.get("background.color").isEmpty()) {
                    return;
                }
                this._bgimg.setBackgroundColor(DensityUtil.getArgb(this._vcfg.get("background.color")));
                return;
            }
        }
        if (UtilsApp.gsAppCfg().has("widget.root." + str)) {
            TreeNode treeNodeNode = UtilsApp.gsAppCfg().node("widget.root." + str);
            String str3 = treeNodeNode.get("background.image");
            if (str3 != null && !str3.isEmpty()) {
                this._root.setBackgroundResource(0);
                this._bgimg.setImageDrawable(ImageLoader.getDrawable(ConfigActivity.topActivity(), str3, false));
            } else {
                if (treeNodeNode.get("background.color").isEmpty()) {
                    return;
                }
                this._bgimg.setBackgroundColor(DensityUtil.getArgb(treeNodeNode.get("background.color")));
            }
        }
    }

    @Override // com.hyll.Controller.ConfigController
    public void viewDidAppear() {
        if (this._skin.compareToIgnoreCase(_loadskin) != 0) {
            viewDidLoad();
        }
        this._updsdt = 0L;
        this._lsupdstr = "";
        ViewHelper.viewDidAppear(this._vid);
        refreshData(0, null);
        if (!this._vcfg.get("qryaction").isEmpty()) {
            setDevQuery(1);
        }
        if (this._vcfg.get(d.w).equals("1")) {
            setDevQuery(1);
        }
        if (UtilsField.curdev() != null) {
            UtilsField.curdev().set("lloc.trip.qryflag", "");
        }
        super.viewDidAppear();
    }

    @Override // com.hyll.Controller.ConfigController
    public void viewDidDisappear() {
        super.viewDidDisappear();
    }

    @Override // com.hyll.Controller.ConfigController
    public synchronized void devQruery() {
        long jCurrentTimeMillis = System.currentTimeMillis();
        if (!UtilsField.uid().isEmpty() && this._vcfg != null) {
            if (!this._vcfg.get("qryaction").isEmpty()) {
                CmdHelper.ctrlAction(this._widget, this._vcfg.get("qryaction"), this._vid, this._trans);
            } else {
                super.devQruery();
            }
            if (this._vcfg.get("weather").equals("1") && UtilsField.curdev() != null && !UtilsField.curdev().get("lloc.weather.txndate").equals(DateTime.format("Ymd"))) {
                SendAction.queryWeather();
            }
            if (this._vcfg.get("qrytrip").equals("1") && UtilsField.curdev() != null && jCurrentTimeMillis - UtilsField.curdev().getLong("lloc.trip.qry") > 10000) {
                UtilsField.curdev().set("lloc.trip.qry", jCurrentTimeMillis + "");
                SendAction.queryTrip();
            }
            if (this._vcfg.get("qryacct").equals("1") && UtilsField.curdev() != null && jCurrentTimeMillis - UtilsField.runtime().getLong("qry.acct.qry") > 10000) {
                UtilsField.runtime().set("qry.acct.qry", jCurrentTimeMillis + "");
                SendAction.queryAcct();
            }
        }
    }

    @Override // com.hyll.Controller.ConfigController
    public void refreshData(int i, TreeNode treeNode) {
        TreeNode treeNodeCurdev = UtilsField.curdev();
        long jCurrentTimeMillis = System.currentTimeMillis();
        if (treeNodeCurdev == null) {
            return;
        }
        if (this._vcfg.get("qryaddr").equals("1")) {
            MapUtils.getLocalAddress(UtilsField.tid());
        }
        UtilsField.setBTSt(treeNodeCurdev);
        if (treeNodeCurdev.getLong("lloc.sdt") > this._updsdt) {
            this._updsdt = treeNodeCurdev.getLong("lloc.sdt");
        } else if (jCurrentTimeMillis - this._updtime < 1000) {
            String str = treeNodeCurdev.toJson() + treeNodeCurdev.node("lloc").toJson();
            if (str.equals(this._lsupdstr)) {
                return;
            } else {
                this._lsupdstr = str;
            }
        }
        this._updtime = jCurrentTimeMillis;
        this._activity.runOnUiThread(new Runnable() { // from class: com.hyll.Controller.TabItemRefreshController.1
            @Override // java.lang.Runnable
            public void run() {
                TreeNode treeNodeCurdev2 = UtilsField.curdev();
                if (treeNodeCurdev2 == null) {
                    UtilsApp.gsSwap().clear();
                    treeNodeCurdev2 = UtilsApp.gsSwap();
                }
                ViewHelper.updateField(TabItemRefreshController.this._vid, treeNodeCurdev2);
                if (TabItemRefreshController.this._titleView != null) {
                    TabItemRefreshController.this._titleView.refreshData(treeNodeCurdev2);
                }
            }
        });
    }
}
