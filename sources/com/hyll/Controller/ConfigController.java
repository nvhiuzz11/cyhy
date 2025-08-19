package com.hyll.Controller;

import android.content.Context;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.AttributeSet;
import android.util.Log;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.view.View;
import android.webkit.WebView;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import com.hyll.Activity.MainActivity;
import com.hyll.Cmd.ActionModuleTips;
import com.hyll.Cmd.CmdHelper;
import com.hyll.Cmd.SendAction;
import com.hyll.Data.DataHelper;
import com.hyll.Utils.DensityUtil;
import com.hyll.Utils.Distribute;
import com.hyll.Utils.FileUtils;
import com.hyll.Utils.ImageLoader;
import com.hyll.Utils.MyApplication;
import com.hyll.Utils.ScreenUtil;
import com.hyll.Utils.TreeNode;
import com.hyll.Utils.UtilsApp;
import com.hyll.Utils.UtilsField;
import com.hyll.View.MyRelativeLayout;
import com.hyll.View.TitleBarView;
import com.hyll.View.TitleBarWidget;
import com.hyll.ViewCreator.IViewCreator;
import com.hyll.ViewCreator.ViewHelper;
import com.hyll.cyhy2.R;
import com.hyll.export.UtilsVar;
import com.hyll.speech.Constant;
import org.altbeacon.beacon.service.RangedBeacon;

/* loaded from: classes2.dex */
public class ConfigController extends RelativeLayout implements Comparable {
    protected static final float FLIP_DISTANCE = 50.0f;
    protected static String _loadskin = "";
    public ConfigActivity _activity;
    protected View.OnClickListener _anilistener;
    protected MyApplication _app;
    protected ImageView _bgimg;
    protected TreeNode _cfg;
    protected String _cfgPath;
    protected Context _context;
    int _delrow;
    protected String _drole;
    protected String _dtype;
    Handler _hp2;
    Runnable _hpr;
    WebView _iwebview;
    protected String _lang;
    protected MyRelativeLayout _layout;
    public int _loaded;
    protected long _loadsdt;
    long _local;
    protected Rect _lrect;
    protected int _ori_vid;
    TreeNode _parms;
    protected RelativeLayout _root;
    protected String _skin;
    protected String _skincolor;
    protected int _slot;
    protected String _ssk;
    long _tinst;
    protected String _title;
    protected TitleBarView _titleView;
    TreeNode _title_cfg;
    public String _trans;
    protected long _updsdt;
    public int _updst;
    protected long _updtime;
    protected TreeNode _vcfg;
    public int _vid;
    protected TreeNode _widget;
    float mCurPosX;
    float mCurPosY;
    GestureDetector mDetector;
    float mPosX;
    float mPosY;
    protected RelativeLayout.LayoutParams playout;
    private boolean showtips;
    RelativeLayout touchLayout;
    long ttm;

    public boolean checkSkin() {
        return false;
    }

    public View findViewByid(int i) {
        return null;
    }

    public void init() {
    }

    public boolean keyBackClicked() {
        return true;
    }

    public void onCreate(Bundle bundle) {
    }

    public void onDestroy() {
    }

    public void onNotify(TreeNode treeNode, TreeNode treeNode2) {
    }

    public void onPause() {
    }

    public void onResize() {
    }

    public void onSaveInstanceState(Bundle bundle) {
    }

    public void refreshData(int i, TreeNode treeNode) {
    }

    public void viewDidLoad() {
    }

    public void viewDidUnload() {
    }

    public ConfigController(Context context) {
        super(context);
        this._skin = "";
        this._lang = "";
        this._skincolor = "";
        this._title = "";
        this._cfgPath = "";
        this._cfg = null;
        this._vcfg = null;
        this._widget = new TreeNode();
        this._dtype = "";
        this._drole = "";
        this._ssk = "";
        this._vid = -1;
        this._slot = -1;
        this._loaded = 0;
        this._loadsdt = 0L;
        this._updsdt = 0L;
        this._updtime = 0L;
        this._trans = "";
        this._lrect = new Rect();
        this._parms = new TreeNode();
        this._local = 0L;
        this.showtips = false;
        this._updst = 0;
        this._hp2 = null;
        this._hpr = null;
        this._tinst = 0L;
        this.ttm = 0L;
        this._context = context;
        this._skin = _loadskin;
    }

    public ConfigController(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        this._skin = "";
        this._lang = "";
        this._skincolor = "";
        this._title = "";
        this._cfgPath = "";
        this._cfg = null;
        this._vcfg = null;
        this._widget = new TreeNode();
        this._dtype = "";
        this._drole = "";
        this._ssk = "";
        this._vid = -1;
        this._slot = -1;
        this._loaded = 0;
        this._loadsdt = 0L;
        this._updsdt = 0L;
        this._updtime = 0L;
        this._trans = "";
        this._lrect = new Rect();
        this._parms = new TreeNode();
        this._local = 0L;
        this.showtips = false;
        this._updst = 0;
        this._hp2 = null;
        this._hpr = null;
        this._tinst = 0L;
        this.ttm = 0L;
        this._context = context;
        this._skin = _loadskin;
    }

    public ConfigController(Context context, AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
        this._skin = "";
        this._lang = "";
        this._skincolor = "";
        this._title = "";
        this._cfgPath = "";
        this._cfg = null;
        this._vcfg = null;
        this._widget = new TreeNode();
        this._dtype = "";
        this._drole = "";
        this._ssk = "";
        this._vid = -1;
        this._slot = -1;
        this._loaded = 0;
        this._loadsdt = 0L;
        this._updsdt = 0L;
        this._updtime = 0L;
        this._trans = "";
        this._lrect = new Rect();
        this._parms = new TreeNode();
        this._local = 0L;
        this.showtips = false;
        this._updst = 0;
        this._hp2 = null;
        this._hpr = null;
        this._tinst = 0L;
        this.ttm = 0L;
        this._context = context;
        this._skin = _loadskin;
    }

    public void setAnimationEnd(View.OnClickListener onClickListener) {
        this._anilistener = onClickListener;
    }

    @Override // android.view.View
    protected void onAnimationEnd() {
        super.onAnimationEnd();
        View.OnClickListener onClickListener = this._anilistener;
        if (onClickListener != null) {
            onClickListener.onClick(null);
            this._anilistener = null;
        }
    }

    public void setParams(TreeNode treeNode) {
        this._parms.copy(treeNode.node("fields"));
    }

    public String getParms(String str) {
        return this._parms.get(str);
    }

    public int getParmsInt(String str) {
        return this._parms.getInt(str);
    }

    public TreeNode parms() {
        return this._parms;
    }

    class ListDeleteOnClickListener implements View.OnClickListener {
        public int _idx;
        protected TreeNode _node;
        protected String _trans;
        protected int _vid;

        ListDeleteOnClickListener(int i, int i2, TreeNode treeNode, String str) {
            this._idx = i2;
            this._vid = i;
            this._node = treeNode;
            this._trans = str;
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            ConfigController.this._delrow = this._idx;
            CmdHelper.viewAction(this._vid, ConfigController.this._widget, this._node, null, this._trans);
        }
    }

    public boolean checkSkinColor() {
        String str = DataHelper.getcfg("config.setting.skincolor");
        if (this._skincolor.equals(str)) {
            return false;
        }
        this._skincolor = str;
        ImageLoader.setSkinColor(str);
        return true;
    }

    public boolean checkLang() {
        if (this._lang.isEmpty()) {
            this._lang = Distribute.getLanguage();
        }
        if (this._lang.equals(Distribute.getLanguage())) {
            return false;
        }
        this._lang = Distribute.getLanguage();
        ViewHelper.changeLang(this._vid, UtilsApp.gsSwap().node("lang"));
        return false;
    }

    public int getVid() {
        return this._vid;
    }

    protected void findView() {
        int iDip2px;
        int iDip2px2;
        int dimension = (int) getResources().getDimension(R.dimen.fragment_title_head);
        removeAllViews();
        this._root = this;
        this._bgimg = new ImageView(getContext());
        if (this._vcfg.get("titlebar.bglink").isEmpty()) {
            if (this._vcfg.get("titlebar.widget").isEmpty()) {
                TitleBarView titleBarView = new TitleBarView(getContext());
                this._titleView = titleBarView;
                titleBarView._iw = MainActivity._width;
                this._titleView._it = 0;
                this._titleView._il = 0;
                if (this._vcfg.getInt("titlebar.height") < 0) {
                    dimension = 0;
                } else if (!this._vcfg.get("titlebar.height").isEmpty() && (iDip2px2 = DensityUtil.dip2px(getContext(), this._vcfg.getInt("titlebar.height"))) > 20) {
                    dimension = iDip2px2;
                }
                if (ScreenUtil.showFullScreen()) {
                    this._titleView._it = 0;
                    this._titleView._ih = dimension;
                    this._titleView._title_height = ConfigActivity._sttop + this._titleView._ih;
                } else {
                    this._titleView._it = 0;
                    this._titleView._ih = dimension;
                    this._titleView._title_height = r0._it + this._titleView._ih;
                }
            } else {
                this._titleView = new TitleBarWidget(getContext(), this._vcfg);
            }
        } else {
            TreeNode treeNodeNode = UtilsApp.gsAppCfg().node(this._vcfg.get("titlebar.bglink"));
            this._title_cfg = treeNodeNode;
            if (treeNodeNode.get("widget").isEmpty()) {
                this._titleView = new TitleBarView(getContext());
                if (this._vcfg.getInt("titlebar.height") < 0) {
                    dimension = 0;
                } else if (!this._vcfg.get("titlebar.height").isEmpty() && (iDip2px = DensityUtil.dip2px(getContext(), this._vcfg.getInt("titlebar.height"))) > 20) {
                    dimension = iDip2px;
                }
                if (ScreenUtil.showFullScreen()) {
                    this._titleView._it = 0;
                    this._titleView._ih = dimension;
                    this._titleView._title_height = ConfigActivity._sttop + this._titleView._ih;
                } else {
                    this._titleView._it = 0;
                    this._titleView._ih = dimension;
                    this._titleView._title_height = r0._it + this._titleView._ih;
                }
            } else {
                TitleBarWidget titleBarWidget = new TitleBarWidget(getContext(), this._title_cfg);
                this._titleView = titleBarWidget;
                float f = titleBarWidget._title_height;
            }
        }
        MyRelativeLayout myRelativeLayout = new MyRelativeLayout(getContext());
        this._layout = myRelativeLayout;
        addView(myRelativeLayout);
        if (!this._vcfg.get("titlebar.hide").equals("1")) {
            addView(this._titleView);
        }
        this._titleView._widget = this._widget;
        RelativeLayout.LayoutParams layoutParams = new RelativeLayout.LayoutParams(-2, -2);
        layoutParams.leftMargin = 0;
        layoutParams.topMargin = 0;
        layoutParams.width = ConfigActivity._width;
        layoutParams.height = ConfigActivity._screen_height;
        setLayoutParams(layoutParams);
        this._layout.setLayoutParams(layoutParams);
        addView(this._bgimg, 0, layoutParams);
    }

    protected void onResizeView(int i) {
        int i2 = ConfigActivity._width;
        int i3 = (int) this._titleView._title_height;
        if (this._vcfg == null) {
            return;
        }
        RelativeLayout.LayoutParams layoutParams = new RelativeLayout.LayoutParams(-2, -2);
        layoutParams.leftMargin = 0;
        layoutParams.topMargin = 0;
        layoutParams.width = ConfigActivity._width;
        layoutParams.height = ConfigActivity.screenheight();
        setLayoutParams(layoutParams);
        this.playout = new RelativeLayout.LayoutParams(-2, -2);
        if (this._vcfg.get("fullstate").equals("1")) {
            this.playout.leftMargin = 0;
            this.playout.width = ConfigActivity._width;
            this.playout.topMargin = 0;
            this.playout.height = ConfigActivity.screenheight() - i;
        } else if (this._vcfg.get("full").equals("1")) {
            this.playout.leftMargin = 0;
            this.playout.width = ConfigActivity._width;
            this.playout.topMargin = ConfigActivity._sttop;
            this.playout.height = (ConfigActivity.screenheight() - ConfigActivity._sttop) - i;
        } else {
            this.playout.leftMargin = 0;
            this.playout.topMargin = i3;
            this.playout.width = ConfigActivity._width;
            this.playout.height = (ConfigActivity.screenheight() - i3) - i;
        }
        this._layout._ih = this.playout.height;
        this._layout._iw = i2;
        this._layout._vw = this._vcfg.getInt("width");
        this._layout._vh = this._vcfg.getInt("height");
        this.playout.height = MainActivity.screenheight();
        this._layout.setLayoutParams(this.playout);
    }

    protected int loadView(int i) {
        int i2 = ConfigActivity._width;
        int i3 = (int) this._titleView._title_height;
        Rect rect = new Rect();
        if (this._vcfg == null) {
            return -1;
        }
        RelativeLayout.LayoutParams layoutParams = new RelativeLayout.LayoutParams(-2, -2);
        layoutParams.leftMargin = 0;
        layoutParams.topMargin = 0;
        layoutParams.width = ConfigActivity._width;
        layoutParams.height = ConfigActivity.screenheight();
        RelativeLayout.LayoutParams layoutParams2 = new RelativeLayout.LayoutParams(-2, -2);
        layoutParams2.leftMargin = 0;
        layoutParams2.topMargin = 0;
        layoutParams2.width = ConfigActivity._width;
        layoutParams2.height = (int) this._titleView._title_height;
        this._titleView.setLayoutParams(layoutParams2);
        this.playout = new RelativeLayout.LayoutParams(-2, -2);
        if (this._vcfg.get("fullstate").equals("1")) {
            this.playout.leftMargin = 0;
            this.playout.width = ConfigActivity._width;
            this.playout.topMargin = 0;
            this.playout.height = ConfigActivity._screen_height - i;
            Log.i("lzhreinitSize t vfullst", " width=" + this.playout.width + "  height=" + this.playout.height + " s" + i + this._cfgPath);
        } else if (this._vcfg.get("full").equals("1")) {
            this.playout.leftMargin = 0;
            this.playout.width = ConfigActivity._width;
            this.playout.topMargin = ConfigActivity._sttop;
            this.playout.height = (ConfigActivity._screen_height - ConfigActivity._sttop) - i;
            Log.i("lzhreinitSize t vfull", " width=" + this.playout.width + "  height=" + this.playout.height + " s" + i + this._cfgPath);
        } else {
            this.playout.leftMargin = 0;
            this.playout.topMargin = i3;
            this.playout.width = ConfigActivity._width;
            this.playout.height = (ConfigActivity._screen_height - i3) - i;
            Log.i("lzhreinitSize t view", " width=" + this.playout.width + "  height=" + this.playout.height + " s" + i + this._cfgPath);
        }
        rect.left = 0;
        rect.top = 0;
        rect.right = ConfigActivity._width;
        rect.bottom = this._titleView._ih;
        this._titleView.initView(rect);
        this._layout._ih = this.playout.height;
        this._layout._iw = i2;
        this._layout._vw = this._vcfg.getInt("width");
        this._layout._vh = this._vcfg.getInt("height");
        this._layout._title_height = layoutParams2.height;
        this._layout._trans = this._trans;
        Rect rectPushRect = MainActivity._mainAct.pushRect();
        if (rectPushRect.width() > 0) {
            RelativeLayout.LayoutParams layoutParams3 = this.playout;
            MyRelativeLayout myRelativeLayout = this._layout;
            int iWidth = rectPushRect.width();
            myRelativeLayout._iw = iWidth;
            layoutParams3.width = iWidth;
            RelativeLayout.LayoutParams layoutParams4 = this.playout;
            MyRelativeLayout myRelativeLayout2 = this._layout;
            int iHeight = (rectPushRect.height() - i) - i3;
            myRelativeLayout2._ih = iHeight;
            layoutParams4.height = iHeight;
        }
        this._lrect.set(0, 0, this._layout._iw, this._layout._ih);
        this._layout._ctrl = this;
        this._layout._lname = "rootv";
        Log.i("lzhreinitSize t view", ConfigActivity._screen_height + " " + ConfigActivity._sttop + " width=" + this._lrect.right + "  height=" + this._lrect.bottom + " s" + i + this._cfgPath);
        int iCreate = ViewHelper.create(this._widget, this._vcfg, this._layout, this._lrect);
        this._vid = iCreate;
        this._titleView._vid = iCreate;
        this._titleView.setConfig(this, this._vcfg);
        ViewHelper.setTrans(this._vid, this._trans);
        if (this._lrect.height() <= this.playout.height) {
            this.playout.height = ConfigActivity._screen_height;
            this._layout.setLayoutParams(this.playout);
        } else {
            RelativeLayout.LayoutParams layoutParams5 = new RelativeLayout.LayoutParams(-2, -2);
            layoutParams5.leftMargin = this.playout.leftMargin;
            layoutParams5.topMargin = this.playout.topMargin;
            layoutParams5.width = ConfigActivity._width;
            layoutParams5.height = this._lrect.height() + (layoutParams5.width / 2);
            this._layout.setLayoutParams(layoutParams5);
        }
        return 0;
    }

    protected void initFormTitleView() {
        IViewCreator creator = ViewHelper.getCreator(this._vid, "webview");
        if (creator != null) {
            this._iwebview = (WebView) creator.getView();
        }
        if (this._vcfg.has("titlebar.left.action")) {
            return;
        }
        this._titleView.setBtnLeftOnclickListener(new View.OnClickListener() { // from class: com.hyll.Controller.ConfigController.1
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                if (ConfigController.this._iwebview != null && ConfigController.this._iwebview.canGoBack()) {
                    ConfigController.this._iwebview.goBack();
                    return;
                }
                if (ConfigController.this.popController()) {
                    return;
                }
                String title = ConfigController.this.getTitle();
                if (title.equals("LoginController") || title.equals("RegisgerController") || title.equals("ResetPaswdController") || title.equals("DrawLock") || title.equals("NumberLock") || title.equals("UnLockController") || title.equals("UnLockNumberController")) {
                    ControllerHelper.popControler(ConfigController.this, true);
                } else {
                    ControllerHelper.popControler(true);
                }
            }
        });
    }

    protected void setBackground(String str) {
        TreeNode treeNode = this._vcfg;
        if (treeNode == null) {
            return;
        }
        String str2 = treeNode.get("local_background");
        if (!str2.isEmpty()) {
            Log.e("saveimgf", "tab chk" + str2);
            if (this._local > MainActivity.getLocalImg()) {
                return;
            }
            Log.e("saveimgf", "tab load");
            Drawable localFile = ImageLoader.getLocalFile(str2);
            if (localFile != null && this._bgimg != null) {
                Log.e("saveimgf", "tab set");
                this._bgimg.setImageDrawable(localFile);
                this._local = System.currentTimeMillis();
                return;
            }
        }
        ImageView imageView = this._bgimg;
        if (imageView != null) {
            imageView.setScaleType(ImageView.ScaleType.CENTER_CROP);
            if (this._vcfg.has("background")) {
                String str3 = this._vcfg.get("background.image");
                if (str3 != null && !str3.isEmpty()) {
                    this._root.setBackgroundResource(0);
                    this._bgimg.setImageDrawable(ImageLoader.getDrawable(ConfigActivity.topActivity(), str3, false));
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
                String str4 = treeNodeNode.get("background.image");
                if (str4 != null && !str4.isEmpty()) {
                    this._root.setBackgroundResource(0);
                    this._bgimg.setImageDrawable(ImageLoader.getDrawable(ConfigActivity.topActivity(), str4, false));
                } else {
                    if (treeNodeNode.get("background.color").isEmpty()) {
                        return;
                    }
                    this._bgimg.setBackgroundColor(DensityUtil.getArgb(treeNodeNode.get("background.color")));
                }
            }
        }
    }

    public static void setBackground(TreeNode treeNode, View view, String str) {
        if (treeNode == null) {
            return;
        }
        if (treeNode.has("background")) {
            String str2 = treeNode.get("background.image");
            if (str2 != null && !str2.isEmpty()) {
                view.setBackgroundResource(0);
                view.setBackground(ImageLoader.getDrawable(ConfigActivity.topActivity(), str2, false));
                return;
            } else {
                if (treeNode.get("background.color").isEmpty()) {
                    return;
                }
                view.setBackgroundColor(DensityUtil.getArgb(treeNode.get("background.color")));
                return;
            }
        }
        if (UtilsApp.gsAppCfg().has("widget.root." + str)) {
            TreeNode treeNodeNode = UtilsApp.gsAppCfg().node("widget.root." + str);
            String str3 = treeNodeNode.get("background.image");
            if (str3 != null && !str3.isEmpty()) {
                view.setBackgroundResource(0);
                view.setBackground(ImageLoader.getDrawable(ConfigActivity.topActivity(), str3, false));
            } else {
                if (treeNodeNode.get("background.color").isEmpty()) {
                    return;
                }
                view.setBackgroundColor(DensityUtil.getArgb(treeNodeNode.get("background.color")));
            }
        }
    }

    public void onTrigger(int i, TreeNode treeNode) {
        ViewHelper.sendTrigger(this._vid, 0, treeNode);
    }

    public void setOriVid(int i) {
        this._ori_vid = i;
    }

    public static void setSkin(String str) {
        _loadskin = str;
    }

    public String getTitle() {
        return this._title;
    }

    public void setTitle(String str) {
        this._title = str;
    }

    public void setTrans(String str) {
        this._trans = str;
    }

    public String getTrans() {
        return this._trans;
    }

    public boolean setConfig(String str) {
        this._cfgPath = str;
        if (!str.contains(FileUtils.FILE_EXTENSION_SEPARATOR)) {
            return false;
        }
        if (!UtilsApp.loadFileWidget(this._widget, str)) {
            this._widget = UtilsApp.gsAppCfg();
        }
        TreeNode treeNodeNode = this._widget.node(str);
        this._cfg = treeNodeNode;
        setConfig(treeNodeNode);
        return true;
    }

    public boolean setConfig(TreeNode treeNode) {
        this._cfg = treeNode;
        if (!treeNode.get("widget").isEmpty()) {
            String str = this._cfg.get("widget");
            this._cfgPath = str;
            if (!UtilsApp.loadFileWidget(this._widget, str)) {
                return false;
            }
            this._vcfg = this._widget.node(this._cfgPath);
        } else {
            this._vcfg = this._cfg;
        }
        if (this._vcfg.get("clear_trans").isEmpty()) {
            return true;
        }
        this._trans = this._vcfg.get("clear_trans");
        UtilsApp.gsSwap().node(this._trans).clear();
        return true;
    }

    public void onResume() {
        UtilsField.checkDefaultTid();
    }

    public void viewDidAppear() {
        if (this._updst != 0) {
            startDevQuery();
            devQruery();
        }
        checkSkin();
        checkLang();
        UtilsField.checkDefaultTid();
        if (!this._trans.isEmpty()) {
            UtilsApp.gsTrans().set("cur_trans", this._trans);
        }
        ControllerHelper.setWidget(this._vid, this._widget);
        moduleTips();
    }

    public void viewDidDisappear() {
        stopDevQuery();
        if (this._trans.isEmpty()) {
            return;
        }
        UtilsApp.gsTrans().set("cur_trans", "");
    }

    public void moduleTips() {
        TreeNode treeNode = this._vcfg;
        if (treeNode == null || this.showtips || !treeNode.get("mod_tips").equals("1")) {
            return;
        }
        this.showtips = true;
        new ActionModuleTips().execute(this._widget, this._vcfg, UtilsApp.gsTrans(), 0, this._vid);
    }

    public void checkSync(int i) {
        if (UtilsVar.getString("save_usrinf").equals("1")) {
            SendAction.saveUsrInfo();
        }
        if (UtilsVar.getString("save_appcfg").equals("1")) {
            SendAction.saveAppCfg();
        }
        if (UtilsVar.getString("save_devinf").equals("1")) {
            SendAction.saveDevInfo();
        }
    }

    public void setDevQuery(int i) {
        this._updst = i;
        devQruery();
    }

    public void postCheck() {
        if (this._hp2 == null) {
            this._hp2 = new Handler(Looper.getMainLooper());
            Runnable runnable = new Runnable() { // from class: com.hyll.Controller.ConfigController.2
                @Override // java.lang.Runnable
                public void run() {
                    MainActivity._mainAct.runOnUiThread(new Runnable() { // from class: com.hyll.Controller.ConfigController.2.1
                        @Override // java.lang.Runnable
                        public void run() {
                            int i;
                            TreeNode treeNode = ConfigController.this._vcfg;
                            int i2 = Constant.SAMPLE_8K;
                            if (treeNode != null) {
                                try {
                                    i = ConfigController.this._vcfg.getInt("qry_delay");
                                } catch (NullPointerException | Exception unused) {
                                }
                            } else {
                                i = 8000;
                            }
                            if (i != 0) {
                                i2 = i;
                            }
                            ConfigController.this._hp2.postDelayed(ConfigController.this._hpr, i2);
                            if (UtilsField.login() <= 0 || UtilsField.background()) {
                                return;
                            }
                            ConfigController.this.devQruery();
                        }
                    });
                }
            };
            this._hpr = runnable;
            this._hp2.postDelayed(runnable, RangedBeacon.DEFAULT_MAX_TRACKING_AGE);
        }
    }

    public synchronized void devQruery() {
        if (UtilsField.uid().isEmpty()) {
            return;
        }
        long jCurrentTimeMillis = System.currentTimeMillis();
        int i = this._updst;
        if (i == 1) {
            SendAction.queryDevSt();
        } else if (i == 2) {
            SendAction.queryDevMap();
        } else if (i == 3) {
            SendAction.queryDevLight(this._vid);
        } else if (i == 4) {
            this._tinst = jCurrentTimeMillis;
            SendAction.queryInstInfo(this._vid);
        }
        if (UtilsVar.appSave().equals("1")) {
            SendAction.saveAppCfg();
        }
        if (UtilsVar.sendPushToken()) {
            CmdHelper.callAction("actions.sys.sync_pushtoken", -1, "");
        }
    }

    public void startDevQuery() {
        synchronized (this) {
            postCheck();
        }
    }

    public void stopDevQuery() {
        Runnable runnable;
        synchronized (this) {
            Handler handler = this._hp2;
            if (handler != null && (runnable = this._hpr) != null) {
                handler.removeCallbacks(runnable);
                this._hp2 = null;
                this._hpr = null;
            }
        }
    }

    public boolean popController() {
        WebView webView = this._iwebview;
        if (webView == null || !webView.canGoBack()) {
            return false;
        }
        this._iwebview.goBack();
        return true;
    }

    @Override // java.lang.Comparable
    public int compareTo(Object obj) {
        return this._title.compareTo(((ConfigController) obj).getTitle());
    }

    public String getName() {
        return getClass().getSimpleName();
    }

    public void setTouchBack(View view, final boolean z) {
        if (view == null) {
            return;
        }
        view.setOnTouchListener(new View.OnTouchListener() { // from class: com.hyll.Controller.ConfigController.3
            @Override // android.view.View.OnTouchListener
            public boolean onTouch(View view2, MotionEvent motionEvent) {
                int action = motionEvent.getAction();
                if (action == 0) {
                    ConfigController.this.mPosX = motionEvent.getX();
                    ConfigController.this.mPosY = motionEvent.getY();
                    ConfigController.this.ttm = System.currentTimeMillis();
                } else if (action != 1) {
                    if (action == 2) {
                        ConfigController.this.mCurPosX = motionEvent.getX();
                        ConfigController.this.mCurPosY = motionEvent.getY();
                    }
                } else if (System.currentTimeMillis() - ConfigController.this.ttm < 200) {
                    if (ConfigController.this.mCurPosX - ConfigController.this.mPosX <= 0.0f) {
                        float f = ConfigController.this.mCurPosX;
                        float f2 = ConfigController.this.mPosX;
                    } else if (ConfigController.this.mPosX < 30.0f) {
                        if (Math.abs(ConfigController.this.mCurPosX - ConfigController.this.mPosX) > ConfigActivity._width / 6) {
                            ControllerHelper.unregNotify(ConfigController.this);
                            ControllerHelper.popControler(ConfigController.this, true);
                        }
                    } else if (Math.abs(ConfigController.this.mCurPosX - ConfigController.this.mPosX) > ConfigActivity._width / 3.5d) {
                        ControllerHelper.unregNotify(ConfigController.this);
                        ControllerHelper.popControler(ConfigController.this, true);
                    }
                }
                return z;
            }
        });
    }

    public static void setButtonBg(final Button button, final String str, final String str2) {
        button.setBackground(ImageLoader.getDrawable(button.getContext(), str));
        button.setOnTouchListener(new View.OnTouchListener() { // from class: com.hyll.Controller.ConfigController.4
            @Override // android.view.View.OnTouchListener
            public boolean onTouch(View view, MotionEvent motionEvent) {
                if (motionEvent.getAction() == 0 || motionEvent.getAction() == 11 || motionEvent.getAction() == 9 || motionEvent.getAction() == 2) {
                    Button button2 = button;
                    button2.setBackground(ImageLoader.getDrawable(button2.getContext(), str2));
                    return false;
                }
                Button button3 = button;
                button3.setBackground(ImageLoader.getDrawable(button3.getContext(), str));
                return false;
            }
        });
    }

    public TreeNode getAction(String str) {
        if (this._widget.has(str)) {
            return this._widget.node(str);
        }
        return null;
    }
}
