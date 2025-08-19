package com.hyll.Activity;

import android.content.Intent;
import android.content.res.Resources;
import android.database.ContentObserver;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.provider.Settings;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.collection.ArrayMap;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.internal.view.SupportMenu;
import androidx.core.view.ViewCompat;
import com.hyll.Cmd.ActionMngInput;
import com.hyll.Cmd.CmdHelper;
import com.hyll.Cmd.SendAction;
import com.hyll.Cmd.SendTcpStatus;
import com.hyll.Controller.ConfigActivity;
import com.hyll.Controller.ConfigController;
import com.hyll.Controller.ControllerHelper;
import com.hyll.Utils.DensityUtil;
import com.hyll.Utils.Distribute;
import com.hyll.Utils.FontUtil;
import com.hyll.Utils.ImageLoader;
import com.hyll.Utils.Lang;
import com.hyll.Utils.MediaUtil;
import com.hyll.Utils.MyApplication;
import com.hyll.Utils.ScreenUtil;
import com.hyll.Utils.StatusBarUtils;
import com.hyll.Utils.ToastUtil;
import com.hyll.Utils.TreeNode;
import com.hyll.Utils.Utils;
import com.hyll.Utils.UtilsApp;
import com.hyll.Utils.UtilsField;
import com.hyll.View.MyRelativeLayout;
import com.hyll.View.TabRelativeLayout;
import com.hyll.ViewCreator.CreatorAbsImLstAmi;
import com.hyll.ViewCreator.IViewCreator;
import com.hyll.ViewCreator.ViewHelper;
import com.hyll.ble.BluetoothControl;
import com.hyll.cyhy2.R;
import com.hyll.export.NetStateChangeReceiver;
import com.hyll.export.UtilsDialog;
import com.hyll.export.UtilsVar;
import com.hyll.push.PushUtils;
import com.hyll.speech.SpeechRecognizer;
import com.yarolegovich.slidingrootnav.SlidingRootNav;
import com.yarolegovich.slidingrootnav.SlidingRootNavBuilder;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Timer;
import java.util.TimerTask;

/* loaded from: classes2.dex */
public class MainActivity extends ConfigActivity {
    public static final int HIDDEN_SEEKBAR = 1;
    public static final int UPADTE_QOSVIEW = 3;
    public static final int UPDATE_QOSMESS = 2;
    public static final int UPDATE_SEEKBAR = 0;
    private static IViewCreator _callView;
    private static MyRelativeLayout _layout;
    public static Bundle _savedInstanceState;
    private int _clrNor;
    private int _clrSel;
    private ImageView _imgBottom;
    private ImageView _imgLoading;
    private ImageView _imgTop;
    MyRelativeLayout _menuLeft;
    private long currentTime;
    private View decorView;
    private Timer mTimer;
    private TimerTask mTimerTask;
    SlidingRootNav sidingNav;
    private static TreeNode _tcfg = new TreeNode();
    private static TreeNode _lmcfg = new TreeNode();
    private static TreeNode _rmcfg = new TreeNode();
    private static Map<Integer, TabItem> _tabs = new ArrayMap();
    private static List<ConfigController> _ctls = new ArrayList();
    private static int _cursel = -1;
    public boolean _inited = false;
    public int _lvid = 0;
    public boolean _voice = false;
    private boolean resinit = false;
    boolean _initmain = false;
    long _stime = System.currentTimeMillis();
    Handler startTimer = new Handler(new Handler.Callback() { // from class: com.hyll.Activity.MainActivity.4
        @Override // android.os.Handler.Callback
        public boolean handleMessage(Message message) {
            return false;
        }
    });
    Runnable startRun = null;
    private String loadtabbar = "";
    int _push_view_id = 0;
    int _tab_vid = 0;
    TreeNode _tabwidget = new TreeNode();
    int gsNavbar = 0;
    private ContentObserver mNavigationBarObserver = new ContentObserver(new Handler()) { // from class: com.hyll.Activity.MainActivity.11
        @Override // android.database.ContentObserver
        public void onChange(boolean z) {
            int i;
            String deviceInfo = ScreenUtil.getDeviceInfo();
            if (Build.VERSION.SDK_INT < 21) {
                i = Settings.System.getInt(MainActivity.this.getContentResolver(), deviceInfo, 0);
            } else {
                i = Settings.Global.getInt(MainActivity.this.getContentResolver(), deviceInfo, 0);
            }
            Log.e("aaa", "onChange: " + i);
            MainActivity.this.gsNavigationBarIsMin = i;
            MainActivity mainActivity = MainActivity.this;
            mainActivity.gsNavbar = ScreenUtil.getNavHeight(mainActivity);
            MainActivity mainActivity2 = MainActivity.this;
            mainActivity2.reinitSize(mainActivity2);
            MainActivity.this.onResize();
        }
    };
    boolean gsFirst = true;
    boolean initpush = false;
    long tn = 0;

    public static void runUiThread(Runnable runnable) {
        _mainAct.runOnUiThread(runnable);
    }

    class TabItem {
        TreeNode _cfg;
        TabClickListener _clk;
        int _idx;
        ImageView _img;
        RelativeLayout _lay;
        TextView _txt;
        int _type;
        int _vidx;

        TabItem() {
        }
    }

    @Override // com.hyll.Controller.ConfigActivity
    public void onUpdateStatus() {
        if (_ctls == null) {
            return;
        }
        runOnUiThread(new Runnable() { // from class: com.hyll.Activity.MainActivity.1
            @Override // java.lang.Runnable
            public void run() {
                TreeNode treeNodeCurdev;
                if (MainActivity.this._main_fg_vid != 0 && (treeNodeCurdev = UtilsField.curdev()) != null) {
                    ViewHelper.updateField(MainActivity.this._main_fg_vid, treeNodeCurdev);
                }
                Iterator it = MainActivity._ctls.iterator();
                while (it.hasNext()) {
                    ((ConfigController) it.next()).refreshData(0, null);
                }
            }
        });
    }

    @Override // com.hyll.Controller.ConfigActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onCreate(Bundle bundle) throws IllegalAccessException, NoSuchFieldException, NoSuchMethodException, ClassNotFoundException, SecurityException, IllegalArgumentException, InvocationTargetException {
        super.onCreate(bundle);
        try {
            setRequestedOrientation(1);
        } catch (Exception unused) {
        }
        setContentView(R.layout.fragment_loading);
        this.decorView = getWindow().getDecorView();
        this._context = this;
        ConfigActivity._mainAct = this;
        this._activity = this;
        _savedInstanceState = bundle;
        Log.e("lzhtime", System.currentTimeMillis() + "");
        this._root = (RelativeLayout) findViewById(R.id.root);
        this._root.setBackgroundColor(-1);
        if (UtilsApp.gsAppCfg().get("application.sys.keep_screen_on").equals("1")) {
            try {
                this.decorView.setKeepScreenOn(true);
            } catch (Exception unused2) {
            }
        }
        UtilsApp.checkAppStatus();
        UtilsField.checkAppStatus();
        UtilsApp.load();
        StatusBarUtils.transparencyBar(this);
        if (UtilsApp.gsAppCfg().get("application.window.statusbar").equals("light")) {
            StatusBarUtils.setLightStatusBar(this, true);
        }
        if (UtilsApp.gsAppCfg().get("application.sys.foceble").equals("1") && BluetoothControl.isBLEOK(MyApplication.getInstance()) != 0) {
            BluetoothControl.enableBLE(MyApplication.getInstance());
        }
        registerNavigationBarObserver();
        ControllerHelper.resetStack(this);
        if (Build.VERSION.SDK_INT >= 21) {
            getWindow().setNavigationBarColor(ContextCompat.getColor(this, R.color.transparent));
        }
        if (MyApplication.appStatus == -1) {
            initLoading();
            MyApplication.appStatus = 1;
            initPush();
            SendTcpStatus.checkConnect(System.currentTimeMillis());
            startTimer();
        } else {
            initPush();
            SendTcpStatus.checkConnect(System.currentTimeMillis());
            this._initmain = true;
            loadMain();
        }
        NetStateChangeReceiver.registerReceiver(this);
        SendAction.wakeUp();
        SendAction.appCheck();
        UtilsField.config().set("showctrl", "");
        UtilsField.config().set("ctrlmore", "");
        UtilsField.config().set("shownavi", "1");
        UtilsVar.setLong("203100_get", System.currentTimeMillis() / 1000);
        SendAction.queryDevSt();
    }

    public void getNotificationPermission() {
        try {
            if (Build.VERSION.SDK_INT > 32) {
                ActivityCompat.requestPermissions(this, new String[]{"android.permission.POST_NOTIFICATIONS"}, 1000);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, android.app.Activity
    protected void onNewIntent(Intent intent) throws IllegalAccessException, NoSuchFieldException, NoSuchMethodException, ClassNotFoundException, SecurityException, IllegalArgumentException, InvocationTargetException {
        super.onNewIntent(intent);
        setIntent(intent);
        try {
            setRequestedOrientation(1);
        } catch (Exception unused) {
        }
        this._context = this;
        ConfigActivity._mainAct = this;
        this._activity = this;
        String stringExtra = intent.getStringExtra("action_type");
        UtilsApp.load();
        StatusBarUtils.transparencyBar(this);
        if (UtilsApp.gsAppCfg().get("application.window.statusbar").equals("light")) {
            StatusBarUtils.setLightStatusBar(this, true);
        }
        if (UtilsApp.gsAppCfg().get("application.sys.foceble").equals("1") && BluetoothControl.isBLEOK(MyApplication.getInstance()) != 0) {
            BluetoothControl.enableBLE(MyApplication.getInstance());
        }
        registerNavigationBarObserver();
        ControllerHelper.resetStack(this);
        if (Build.VERSION.SDK_INT >= 21) {
            getWindow().setNavigationBarColor(ContextCompat.getColor(this, R.color.transparent));
        }
        if (MyApplication.appStatus == -1) {
            initLoading();
            MyApplication.appStatus = 1;
            initPush();
            SendTcpStatus.checkConnect(System.currentTimeMillis());
            startTimer();
        } else {
            initPush();
            SendTcpStatus.checkConnect(System.currentTimeMillis());
            this._initmain = true;
            loadMain();
        }
        UtilsVar.setLong("203100_get", System.currentTimeMillis() / 1000);
        SendAction.queryDevSt();
        if (stringExtra != null && stringExtra.equals("go_tab1")) {
            setTabItem(1);
        }
        NetStateChangeReceiver.registerReceiver(this);
        SendAction.wakeUp();
        SendAction.appCheck();
        UtilsField.config().set("showctrl", "");
    }

    @Override // androidx.fragment.app.FragmentActivity, android.app.Activity
    protected void onStart() {
        super.onStart();
    }

    @Override // android.app.Activity
    public void setRequestedOrientation(int i) {
        if (Build.VERSION.SDK_INT == 26) {
            return;
        }
        super.setRequestedOrientation(i);
    }

    public void forceReshowMain() {
        this.loadtabbar = "";
        reshowMain();
    }

    @Override // com.hyll.Controller.ConfigActivity
    public int reshowMain() {
        runUiThread(new Runnable() { // from class: com.hyll.Activity.MainActivity.2
            @Override // java.lang.Runnable
            public void run() throws Resources.NotFoundException {
                MainActivity.this.doReshowMain();
            }
        });
        return 0;
    }

    public int doReshowMain() throws Resources.NotFoundException {
        UtilsApp.checkAppStatus();
        UtilsField.checkAppStatus();
        TreeNode treeNodeNode = UtilsApp.gsAppCfg().node("widget");
        TreeNode treeNodeCurdev = UtilsField.curdev();
        String devType = UtilsField.getDevType(treeNodeCurdev);
        String devRole = UtilsField.getDevRole(treeNodeCurdev);
        String str = UtilsField.runtime().get("roleid");
        String language = Distribute.getLanguage();
        String strTid = UtilsField.tid();
        if (str.length() < 4) {
            str = "R02500";
        }
        if (treeNodeCurdev != null && treeNodeCurdev.getLong("auth_begin") > 0) {
            str = "R02501";
        }
        String strSubstring = str.substring(0, 3);
        String strSubstring2 = str.substring(0, 4);
        if (devType.length() < 5) {
            devType = "UNDEF";
        }
        if (devRole.length() < 5) {
            devRole = devType;
        }
        String str2 = str.startsWith("R02") ? str + "_" + devRole + "_" + language + strTid : str;
        if (str2.equals(this.loadtabbar)) {
            return 0;
        }
        String str3 = "widget.root.tabbar";
        if (treeNodeNode.has("root.tab_role")) {
            TreeNode treeNodeNode2 = treeNodeNode.node("root.tab_role");
            TreeNode treeNodeNode3 = null;
            if (treeNodeNode2.has(str)) {
                treeNodeNode3 = treeNodeNode2.node(str);
            } else if (treeNodeNode2.has(strSubstring2)) {
                treeNodeNode3 = treeNodeNode2.node(strSubstring2);
            } else if (treeNodeNode2.has(strSubstring)) {
                treeNodeNode3 = treeNodeNode2.node(strSubstring);
            } else if (treeNodeNode2.has("def")) {
                treeNodeNode3 = treeNodeNode2.node("def");
            }
            if (treeNodeNode3 != null) {
                if (treeNodeNode3.has(devRole)) {
                    str3 = treeNodeNode3.get(devRole);
                } else if (treeNodeNode3.has(devRole.substring(0, 3))) {
                    str3 = treeNodeNode3.get(devRole.substring(0, 3));
                } else if (treeNodeNode3.has(devRole.substring(0, 2))) {
                    str3 = treeNodeNode3.get(devRole.substring(0, 2));
                } else if (treeNodeNode3.has(devType)) {
                    str3 = treeNodeNode3.get(devType);
                } else if (treeNodeNode3.has(devType.substring(0, 3))) {
                    str3 = treeNodeNode3.get(devType.substring(0, 3));
                } else if (treeNodeNode3.has(devType.substring(0, 2))) {
                    str3 = treeNodeNode3.get(devType.substring(0, 2));
                } else if (treeNodeNode3.has("def")) {
                    str3 = treeNodeNode3.get("def");
                }
                _tcfg = UtilsApp.gsAppCfg().node(str3);
            } else {
                _tcfg = UtilsApp.gsAppCfg().node("widget.root.tabbar");
            }
        } else {
            _tcfg = UtilsApp.gsAppCfg().node("widget.root.tabbar");
        }
        this.loadtabbar = str2;
        this._loaded = true;
        reinitSize(this._activity);
        BluetoothControl.init();
        initMain();
        checkLogin(false);
        if (UtilsField.login() > 0) {
            Utils.canBle(true);
        }
        Log.e("reshowMain", this.loadtabbar);
        return -1;
    }

    public void checkMapChange() {
        String mapType = UtilsField.getMapType();
        if (mapType.isEmpty() || this._maptype.isEmpty() || mapType.equals(this._maptype)) {
            return;
        }
        loadMain();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void loadMain() {
        reshowMain();
    }

    private void initLoading() {
        TreeNode treeNodeNode;
        UtilsApp.checkLoading();
        setContentView(R.layout.fragment_loading);
        reinitSize(this);
        _layout = (MyRelativeLayout) findViewById(R.id.layout);
        this._imgLoading = (ImageView) findViewById(R.id.imageView1);
        this._imgBottom = (ImageView) findViewById(R.id.img2);
        this._imgTop = (ImageView) findViewById(R.id.top);
        this._root = (RelativeLayout) findViewById(R.id.root);
        Drawable drawable = ImageLoader.getDrawable(this, Distribute.distribute() + "/loading.png");
        if (drawable != null) {
            this._root.setBackground(drawable);
        }
        try {
            if (UtilsApp.gsAppCfg().has("widget.loadview")) {
                TreeNode treeNodeNode2 = UtilsApp.gsAppCfg().node("widget.loadview");
                _layout._iw = _width;
                _layout._ih = _screen_height;
                _layout._vw = treeNodeNode2.getInt("width");
                _layout._vh = treeNodeNode2.getInt("height");
                Rect rect = new Rect();
                rect.left = 0;
                rect.top = 0;
                rect.right = _layout._iw;
                rect.bottom = _layout._ih;
                ViewHelper.create(UtilsApp.gsAppCfg(), treeNodeNode2, _layout, rect);
            } else {
                if (UtilsApp.gsAppCfg().has("widget.loading")) {
                    treeNodeNode = UtilsApp.gsAppCfg().node("widget.loading");
                } else {
                    treeNodeNode = UtilsApp.gsAppCfg().node("widget.root.loading");
                }
                WindowManager windowManager = getWindowManager();
                int width = windowManager.getDefaultDisplay().getWidth();
                int height = windowManager.getDefaultDisplay().getHeight();
                Drawable drawable2 = ImageLoader.getDrawable(this, Distribute.distribute() + "/loading_icon.png");
                if (drawable2 != null) {
                    this._imgLoading.setBackground(drawable2);
                    RelativeLayout.LayoutParams layoutParams = new RelativeLayout.LayoutParams(-1, -1);
                    layoutParams.leftMargin = 0;
                    layoutParams.topMargin = (height - width) / 2;
                    layoutParams.width = width;
                    layoutParams.height = width;
                    this._imgLoading.setLayoutParams(layoutParams);
                }
                if (!treeNodeNode.get("bottom").isEmpty()) {
                    String str = treeNodeNode.get("bottom");
                    if (!str.isEmpty() && ImageLoader.getDrawable(this, str) != null) {
                        RelativeLayout.LayoutParams layoutParams2 = new RelativeLayout.LayoutParams(-1, -1);
                        layoutParams2.leftMargin = 0;
                        layoutParams2.topMargin = height - width;
                        layoutParams2.width = width;
                        layoutParams2.height = width;
                        this._imgBottom.setBackground(ImageLoader.getDrawable(this, str));
                        this._imgBottom.setLayoutParams(layoutParams2);
                    }
                }
                if (!treeNodeNode.get("top").isEmpty()) {
                    String str2 = treeNodeNode.get("top");
                    if (!str2.isEmpty() && this._imgTop != null && ImageLoader.getDrawable(this, str2) != null) {
                        RelativeLayout.LayoutParams layoutParams3 = new RelativeLayout.LayoutParams(-1, -1);
                        layoutParams3.leftMargin = 0;
                        layoutParams3.topMargin = 0;
                        layoutParams3.width = width;
                        layoutParams3.height = width;
                        this._imgTop.setBackground(ImageLoader.getDrawable(this, str2));
                        this._imgTop.setLayoutParams(layoutParams3);
                    }
                }
                if (treeNodeNode.has("imglst")) {
                    CreatorAbsImLstAmi creatorAbsImLstAmi = new CreatorAbsImLstAmi();
                    Rect rect2 = new Rect();
                    rect2.left = 0;
                    rect2.top = 0;
                    rect2.right = width;
                    rect2.bottom = height;
                    creatorAbsImLstAmi.create(0, _layout, treeNodeNode.node("imglst"), rect2, 0.0f);
                    treeNodeNode.node("imglst").set("rflag", "1");
                    creatorAbsImLstAmi.viewDidAppear();
                    creatorAbsImLstAmi.updateField(treeNodeNode.node("imglst"));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        _layout.setCallback(new MyRelativeLayout.onResize() { // from class: com.hyll.Activity.MainActivity.3
            @Override // com.hyll.View.MyRelativeLayout.onResize
            public void layoutResize() {
                if (ConfigActivity._width <= 0) {
                    Log.i("lzhlayoutResize ", " width=" + MainActivity._width + "  height=" + MainActivity._app_height);
                    if (MainActivity.this._initmain || System.currentTimeMillis() - MainActivity.this._stime <= 2000) {
                        return;
                    }
                    MainActivity.this._initmain = true;
                    MainActivity.this.loadMain();
                }
            }
        });
        SendAction.chkupdateslience();
    }

    private synchronized void startTimer() {
        if (this.startRun == null) {
            Runnable runnable = new Runnable() { // from class: com.hyll.Activity.MainActivity.5
                @Override // java.lang.Runnable
                public void run() {
                    MainActivity.this._initmain = true;
                    MainActivity.this.loadMain();
                }
            };
            this.startRun = runnable;
            this.startTimer.postDelayed(runnable, 2000L);
        }
    }

    private void initMain() {
        TreeNode treeNodeCurdev;
        UtilsApp.gsAppCfg().node("widget");
        UtilsField.getDevType(UtilsField.curdev());
        UtilsField.runtime().get("roleid");
        if (!_tcfg.get("tabheight").isEmpty() && _tcfg.getInt("tabheight") == 0) {
            setContentView(R.layout.fragment_main);
        } else {
            setContentView(R.layout.fragment_main_tab);
        }
        findView();
        init();
        initView();
        if (_tcfg.get("load_back").equals("1")) {
            initBackground();
        }
        if (_tcfg.get("load_fore").equals("1")) {
            initForeground();
        }
        if (_tcfg.get("load_container").equals("1")) {
            initShowView();
        }
        if (!_tcfg.get("main.background.image").isEmpty()) {
            this._root.setBackground(ImageLoader.getDrawable(this._menuLeft.getContext(), _tcfg.get("main.background.image")));
        }
        if (this._tab != null) {
            initTab();
            initTabView(_tcfg);
        }
        TreeNode treeNodeNode = UtilsApp.gsAppCfg().node("application.window");
        if (treeNodeNode.getFloat("drawer_left") > 0.1d) {
            Rect rect = new Rect();
            UtilsApp.loadFileWidget(this._widget, treeNodeNode.get("drawer"));
            _lmcfg = this._widget.node(treeNodeNode.get("drawer"));
            MyRelativeLayout myRelativeLayout = new MyRelativeLayout(this);
            this._menuLeft = myRelativeLayout;
            myRelativeLayout._iw = ConfigActivity._width;
            this._menuLeft._ih = _screen_height;
            this._menuLeft._vw = _lmcfg.getInt("width");
            this._menuLeft._vh = _lmcfg.getInt("height");
            this._menuLeft.setClickable(true);
            if (treeNodeNode.get("drawer_background").isEmpty()) {
                this._menuLeft.setBackgroundColor(getResources().getColor(R.color.black));
            } else {
                this._menuLeft.setBackgroundColor(getResources().getColor(R.color.black));
                MyRelativeLayout myRelativeLayout2 = this._menuLeft;
                myRelativeLayout2.setBackground(ImageLoader.getDrawable(myRelativeLayout2.getContext(), treeNodeNode.get("drawer_background")));
            }
            RelativeLayout.LayoutParams layoutParams = new RelativeLayout.LayoutParams(-1, -1);
            layoutParams.leftMargin = 0;
            layoutParams.topMargin = 0;
            layoutParams.width = ConfigActivity._width;
            layoutParams.height = ConfigActivity._screen_height;
            rect.set(0, 0, layoutParams.width, layoutParams.height);
            this._lvid = ViewHelper.create(this._widget, _lmcfg, this._menuLeft, rect);
            UtilsApp.gsRuntime().set("main.idx", "0");
            if (this._lvid > 0 && (treeNodeCurdev = UtilsField.curdev()) != null) {
                ViewHelper.updateField(this._lvid, treeNodeCurdev);
            }
            getWindow().getDecorView().setClickable(false);
            getWindow().getDecorView().setOnClickListener(new View.OnClickListener() { // from class: com.hyll.Activity.MainActivity.6
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    if (MainActivity.this.sidingNav == null || MainActivity.this.sidingNav.isMenuClosed()) {
                        return;
                    }
                    MainActivity.this.sidingNav.closeMenu(true);
                }
            });
            this.sidingNav = new SlidingRootNavBuilder(this).withMenuView(this._menuLeft).withContentClickableWhenMenuOpened(true).withDragDistance((int) (DensityUtil.px2dip(this, _width) * treeNodeNode.getFloat("drawer_left"))).withRootViewScale(1.0f).withRootViewYTranslation(3).inject();
        }
    }

    public void initBackground() {
        this._main_bg = (MyRelativeLayout) findViewById(R.id.main_bg);
        if (this._main_bg == null) {
            return;
        }
        String str = UtilsApp.gsAppCfg().get("widget.root.main.background.image");
        if (!str.isEmpty()) {
            this._main_bg.setBackground(ImageLoader.getDrawable(this._main_bg.getContext(), str));
            return;
        }
        if (UtilsApp.loadFileWidget(this._main_cfg, UtilsApp.gsAppCfg().get("widget.root.main.background"))) {
            TreeNode treeNodeNode = this._main_cfg.node("widget.tab.main_bg");
            this._main_bg._ih = _screen_height;
            this._main_bg._iw = _width;
            this._main_bg._vh = treeNodeNode.getInt("height");
            this._main_bg._vw = treeNodeNode.getInt("width");
            this._main_bg._title_height = 0.0f;
            this._main_vid = ViewHelper.create(this._main_cfg, treeNodeNode, this._main_bg, new Rect(0, 0, this._main_bg._iw, this._main_bg._ih));
            this._main_bg.setBackgroundColor(SupportMenu.CATEGORY_MASK);
        }
    }

    public void initForeground() {
        this._main_fg = (MyRelativeLayout) findViewById(R.id.main_fg);
        if (this._main_fg == null) {
            return;
        }
        String str = UtilsApp.gsAppCfg().get("widget.root.main.foreground.image");
        if (!str.isEmpty()) {
            this._main_fg.setBackground(ImageLoader.getDrawable(this._main_fg.getContext(), str));
            return;
        }
        if (UtilsApp.loadFileWidget(this._main_cfg, UtilsApp.gsAppCfg().get("widget.root.main.foreground"))) {
            TreeNode treeNodeNode = this._main_cfg.node("widget.tab.main_fg");
            this._main_fg._ih = _app_height;
            this._main_fg._iw = _width;
            this._main_fg._vh = treeNodeNode.getInt("height");
            this._main_fg._vw = treeNodeNode.getInt("width");
            this._main_fg._title_height = 0.0f;
            this._main_fg_vid = ViewHelper.create(this._main_cfg, treeNodeNode, this._main_fg, new Rect(0, 0, this._main_fg._iw, this._main_fg._ih));
            TreeNode treeNodeCurdev = UtilsField.curdev();
            if (treeNodeCurdev != null) {
                ViewHelper.updateField(this._main_fg_vid, treeNodeCurdev);
            }
        }
    }

    public void checkShowView() {
        if (UtilsApp.gsAppCfg().has("widget.root.push_view")) {
            getWindowManager().getDefaultDisplay().getMetrics(new DisplayMetrics());
        }
    }

    public void initShowView() {
        getScreenInfo();
        if (!UtilsApp.gsAppCfg().has("widget.root.push_view")) {
            this._push = null;
            return;
        }
        this._push = (MyRelativeLayout) findViewById(R.id.pushctl0);
        if (this._push == null) {
            return;
        }
        this._push.removeAllViews();
        this._push2 = (MyRelativeLayout) findViewById(R.id.pushctl1);
        this._push2._ih = _app_height;
        this._push2._iw = _width;
        Log.e("initShowView", "h:" + _app_height + " w:" + _width);
        getWindowManager().getDefaultDisplay().getMetrics(new DisplayMetrics());
        if (r0.heightPixels - _app_height > r0.widthPixels * 0.8d) {
            reinitSize(this._activity);
            initMain();
            return;
        }
        TreeNode treeNodeNode = UtilsApp.gsAppCfg().node("widget.root.push_view");
        this._push._ih = _app_height;
        this._push._iw = _width;
        this._push._vh = treeNodeNode.getInt("height");
        this._push._vw = treeNodeNode.getInt("width");
        this._push._title_height = 0.0f;
        int iCreate = ViewHelper.create(UtilsApp.gsAppCfg(), treeNodeNode, this._push, new Rect(0, 0, this._push._iw, this._push._ih));
        this._push_view_id = iCreate;
        IViewCreator creator = ViewHelper.getCreator(iCreate, "container");
        if (creator == null || creator.getView() == null) {
            return;
        }
        this._push.setContainer((MyRelativeLayout) creator.getView());
        this._push.setVisibility(8);
    }

    public void resizeShowView() {
        getWindowManager().getDefaultDisplay().getMetrics(new DisplayMetrics());
        if (r0.heightPixels - _app_height > r0.widthPixels * 0.8d) {
            reinitSize(this._activity);
            initMain();
        }
    }

    public void closeMenu() {
        SlidingRootNav slidingRootNav = this.sidingNav;
        if (slidingRootNav != null && slidingRootNav.isMenuOpened()) {
            this.sidingNav.closeMenu(false);
        }
    }

    @Override // com.hyll.Controller.ConfigActivity
    public void closeMenu(boolean z) {
        SlidingRootNav slidingRootNav = this.sidingNav;
        if (slidingRootNav != null && slidingRootNav.isMenuOpened()) {
            this.sidingNav.closeMenu(z);
        }
    }

    @Override // com.hyll.Controller.ConfigActivity
    public void openMenu() {
        SlidingRootNav slidingRootNav = this.sidingNav;
        if (slidingRootNav == null) {
            return;
        }
        slidingRootNav.openMenu(true);
    }

    @Override // com.hyll.Controller.ConfigActivity
    public void lockMenu(boolean z) {
        SlidingRootNav slidingRootNav = this.sidingNav;
        if (slidingRootNav == null) {
            return;
        }
        slidingRootNav.setMenuLocked(z);
    }

    @Override // com.hyll.Controller.ConfigActivity
    public void switchMenu() {
        SlidingRootNav slidingRootNav = this.sidingNav;
        if (slidingRootNav == null) {
            return;
        }
        if (slidingRootNav.isMenuClosed()) {
            this.sidingNav.openMenu(true);
        } else {
            this.sidingNav.closeMenu(true);
        }
    }

    public Rect pushRect() {
        if (this._push != null && UtilsApp.gsAppCfg().has("widget.root.push_view")) {
            return this._push.getRect();
        }
        return new Rect(0, 0, _width, _screen_height);
    }

    private void initSize() {
        reinitSize(this);
    }

    private void findView() {
        this._root = (RelativeLayout) findViewById(R.id.root);
        this._main = (MyRelativeLayout) findViewById(R.id.main);
        this._layout0 = (TabRelativeLayout) findViewById(R.id.layout0);
        this._layout1 = (TabRelativeLayout) findViewById(R.id.layout1);
        this._layout2 = (TabRelativeLayout) findViewById(R.id.layout2);
        this._layout3 = (TabRelativeLayout) findViewById(R.id.layout3);
        this._layout4 = (TabRelativeLayout) findViewById(R.id.layout4);
        this._layout5 = (TabRelativeLayout) findViewById(R.id.layout5);
        this._login = (RelativeLayout) findViewById(R.id.login);
        this._pop = (RelativeLayout) findViewById(R.id.pop);
        this._tips = (MyRelativeLayout) findViewById(R.id.tips);
        this._tabbg = (RelativeLayout) findViewById(R.id.tabbg);
        this._tab = (MyRelativeLayout) findViewById(R.id.tabbar);
        this._map = findViewById(R.id.map);
        this._push = (MyRelativeLayout) findViewById(R.id.pushctl0);
        this._push._ih = _screen_height;
        this._push._iw = _width;
        this._push2 = (MyRelativeLayout) findViewById(R.id.pushctl1);
        this._push2._ih = _screen_height;
        this._push2._iw = _width;
        if (UtilsApp.gsAppCfg().has("widget.root.mainstyle")) {
            IViewCreator.styleBackground(UtilsApp.gsAppCfg().node("widget.root.mainstyle"), this._root);
            this._root.setBackgroundColor(-1);
        } else {
            this._root.setBackgroundColor(ViewCompat.MEASURED_STATE_MASK);
        }
    }

    private void init() {
        this._used.clear();
        this._unused.clear();
        _ctls.clear();
        _tabs.clear();
        this._unused.add(this._layout5);
        this._unused.add(this._layout4);
        this._unused.add(this._layout3);
        this._unused.add(this._layout2);
        this._unused.add(this._layout1);
        this._unused.add(this._layout0);
        this._login.setVisibility(8);
        this._pop.setVisibility(8);
        this._layout3.setVisibility(8);
        this._layout2.setVisibility(8);
        this._layout1.setVisibility(8);
        this._layout0.setVisibility(8);
        this._main.setVisibility(0);
        if (this._tab != null) {
            this._tab.setVisibility(0);
        }
        this._layout3.removeAllViews();
        this._layout2.removeAllViews();
        this._layout1.removeAllViews();
        this._layout0.removeAllViews();
        this._login.removeAllViews();
        this._pop.removeAllViews();
        this._tips.removeAllViews();
        TreeNode treeNodeNode = UtilsApp.gsAppCfg().node("widget.root.tips");
        Rect rect = new Rect();
        if (treeNodeNode.getInt("width") == 0) {
            treeNodeNode.set("width", "750");
            treeNodeNode.set("height", "220");
        }
        rect.left = 0;
        rect.top = 0;
        rect.right = _width;
        rect.bottom = 300;
        this._tips._iw = _width;
        this._tips._vw = treeNodeNode.getInt("width");
        this._tips._vh = treeNodeNode.getInt("height");
        if (this._tips._vw < 0.001d) {
            this._tips._vw = 750.0f;
        }
        if (this._tips._vh < 0.001d) {
            this._tips._vh = 220.0f;
        }
        this._tips._sx = _width / this._tips._vw;
        this._tips._ih = (int) (this._tips._sx * treeNodeNode.getInt("height"));
        this._tips._sy = this._tips._ih / this._tips._vh;
        this._tips.setBackgroundResource(0);
        this._tvid = ViewHelper.create(UtilsApp.gsAppCfg(), treeNodeNode, this._tips, rect);
        RelativeLayout.LayoutParams layoutParams = new RelativeLayout.LayoutParams(-1, -1);
        layoutParams.leftMargin = 0;
        layoutParams.width = ConfigActivity._width;
        layoutParams.topMargin = ConfigActivity._sttop;
        layoutParams.height = this._tips._ih;
        this._tips.setLayoutParams(layoutParams);
        this._tips.setClickable(true);
        this._tips.setOnClickListener(this.tipsClick);
        this._inited = true;
        this._ctrlpush = null;
    }

    public void onFling(int i) {
        int i2 = _cursel;
        if (i == 1) {
            i2--;
            if (i2 < 0) {
                return;
            }
        } else if (i == 2 && (i2 = i2 + 1) >= this._used.size()) {
            return;
        }
        int i3 = _cursel;
        if (i3 >= 0) {
            TabItem tabItem = _tabs.get(Integer.valueOf(i3));
            tabItem._txt.setTextColor(this._clrNor);
            if (!tabItem._cfg.get("image.selected").isEmpty()) {
                tabItem._img.setImageBitmap(ImageLoader.getBitmap(this._activity, tabItem._cfg.get("image.normal")));
            }
            if (!tabItem._cfg.get("image.background").isEmpty()) {
                tabItem._lay.setBackgroundResource(0);
            }
        }
        if (_cursel >= 0) {
            this._used.get(_cursel).setVisibility(8);
            _ctls.get(_cursel).viewDidDisappear();
        }
        this._used.get(i2).setVisibility(0);
        _ctls.get(i2).viewDidAppear();
        int i4 = _cursel;
        if (i4 > i2) {
            if (i4 >= 0) {
                this._used.get(_cursel).setAnimation(ConfigActivity.getLeftHideMainAnimation());
            }
            this._used.get(i2).setAnimation(ConfigActivity.getLeftShowMainAnimation());
        } else {
            if (i4 >= 0) {
                this._used.get(_cursel).setAnimation(ConfigActivity.getHideMainAnimation());
            }
            this._used.get(i2).setAnimation(ConfigActivity.getShowMainAnimation());
        }
        _cursel = i2;
        TabItem tabItem2 = _tabs.get(Integer.valueOf(i2));
        tabItem2._txt.setTextColor(this._clrSel);
        if (!tabItem2._cfg.get("image.selected").isEmpty()) {
            tabItem2._img.setImageBitmap(ImageLoader.getBitmap(this._activity, tabItem2._cfg.get("image.selected")));
        }
        if (tabItem2._cfg.get("image.background").isEmpty()) {
            return;
        }
        tabItem2._lay.setBackground(ImageLoader.getDrawable(this._activity, tabItem2._cfg.get("image.background")));
    }

    class TabClickListener implements View.OnClickListener {
        int _idx;

        public TabClickListener(int i) {
            this._idx = i;
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            MainActivity.this.setTabItem(this._idx);
        }
    }

    public void updRefresh() {
        int i = _cursel;
        if (i >= 0) {
            _ctls.get(i).refreshData(0, null);
        }
    }

    public void setTabItem(final int i) {
        TreeNode treeNodeCurdev;
        closeMenu();
        popAllController();
        if (i < _ctls.size() && _cursel != i && i < this._used.size()) {
            int i2 = _cursel;
            if (i2 >= 0) {
                TabItem tabItem = _tabs.get(Integer.valueOf(i2));
                tabItem._txt.setTextColor(this._clrNor);
                if (!tabItem._cfg.get("image.selected").isEmpty()) {
                    tabItem._img.setImageBitmap(ImageLoader.getBitmap(this._activity, tabItem._cfg.get("image.normal")));
                }
                if (!tabItem._cfg.get("image.background").isEmpty()) {
                    tabItem._lay.setBackgroundResource(0);
                }
            } else {
                new Handler(Looper.myLooper()).postDelayed(new Runnable() { // from class: com.hyll.Activity.MainActivity.7
                    @Override // java.lang.Runnable
                    public void run() {
                        ((ConfigController) MainActivity._ctls.get(i)).viewDidAppear();
                    }
                }, 1500L);
            }
            if (_cursel >= 0) {
                this._used.get(_cursel).setVisibility(8);
                _ctls.get(_cursel).viewDidDisappear();
                _ctls.get(_cursel).onPause();
            }
            this._used.get(i).setVisibility(0);
            int i3 = _cursel;
            if (i3 > i) {
                if (i3 >= 0) {
                    this._used.get(_cursel).setAnimation(ConfigActivity.getLeftHideMainAnimation());
                    this._used.get(i).setAnimation(ConfigActivity.getLeftShowMainAnimation());
                }
            } else if (i3 >= 0) {
                this._used.get(_cursel).setAnimation(ConfigActivity.getHideMainAnimation());
                this._used.get(i).setAnimation(ConfigActivity.getShowMainAnimation());
            }
            _cursel = i;
            TabItem tabItem2 = _tabs.get(Integer.valueOf(i));
            tabItem2._txt.setTextColor(this._clrSel);
            _ctls.get(i).viewDidAppear();
            _ctls.get(i).onResume();
            if (!tabItem2._cfg.get("image.selected").isEmpty()) {
                tabItem2._img.setImageBitmap(ImageLoader.getBitmap(this._activity, tabItem2._cfg.get("image.selected")));
            }
            if (!tabItem2._cfg.get("image.background").isEmpty()) {
                tabItem2._lay.setBackground(ImageLoader.getDrawable(this._activity, tabItem2._cfg.get("image.background")));
            }
            UtilsApp.gsRuntime().set("main.idx", _cursel + "");
            if (this._lvid <= 0 || (treeNodeCurdev = UtilsField.curdev()) == null) {
                return;
            }
            ViewHelper.updateField(this._lvid, treeNodeCurdev);
        }
    }

    public void loadTabView() {
        UtilsApp.loadFileWidget(this._tabwidget, _tcfg.get("widget"));
        onResize();
        this._tab_vid = ViewHelper.initVid();
        this._tab.removeAllViews();
        if (!this._tabwidget.has(_tcfg.get("widget"))) {
            this._tabwidget = UtilsApp.gsAppCfg();
        }
        ViewHelper.createView(this._tabwidget, this._tab, this._tabwidget.node(_tcfg.get("widget")), this._tab_vid);
    }

    public void initTabView(TreeNode treeNode) {
        String str;
        Typeface font;
        _tcfg = treeNode;
        TreeNode treeNodeNode = treeNode.node("items");
        Iterator<String> it = treeNodeNode.enumerator(-14).iterator();
        int i = _tcfg.getInt("slider");
        if (this._tab == null) {
            return;
        }
        this._ctrlpush = null;
        _tabs.clear();
        if (_tcfg.getInt("initvoice") > 0) {
            this._voice = true;
        }
        _twidth = _width;
        _theight = (int) UtilsField.mainTabHeight(this._activity, _tcfg);
        this._tab._iw = ConfigActivity._width;
        this._tab._ih = _theight;
        if (!_tcfg.get("text.color_nor").isEmpty()) {
            this._clrNor = DensityUtil.getRgb(_tcfg.get("text.color_nor"));
            this._clrSel = DensityUtil.getRgb(_tcfg.get("text.color_sel"));
        } else {
            this._clrNor = getResources().getColor(R.color.gray);
            this._clrSel = getResources().getColor(R.color.red);
        }
        RelativeLayout.LayoutParams layoutParams = new RelativeLayout.LayoutParams(-1, -1);
        layoutParams.leftMargin = 0;
        layoutParams.topMargin = 0;
        layoutParams.width = _width;
        layoutParams.height = _screen_height;
        onResize();
        final int i2 = -2;
        int i3 = 0;
        int i4 = 0;
        while (it.hasNext()) {
            TabItem tabItem = new TabItem();
            TreeNode treeNodeNode2 = treeNodeNode.node(it.next());
            String str2 = treeNodeNode2.get("type");
            tabItem._idx = i3;
            tabItem._type = 0;
            if (ViewHelper.checkRole(treeNodeNode2)) {
                if (str2.equals("tabitem")) {
                    ConfigController configControllerCreateTabControler = ControllerHelper.createTabControler(treeNodeNode2);
                    if (configControllerCreateTabControler != null) {
                        tabItem._cfg = treeNodeNode2;
                        tabItem._img = new ImageView(this._activity);
                        tabItem._lay = new RelativeLayout(this._activity);
                        tabItem._txt = new TextView(this._activity);
                        tabItem._txt.getPaint().setFlags(32);
                        TabClickListener tabClickListener = new TabClickListener(i4);
                        tabItem._lay.setClickable(true);
                        tabItem._lay.setOnClickListener(tabClickListener);
                        tabItem._clk = tabClickListener;
                        _tabs.put(Integer.valueOf(i4), tabItem);
                        configControllerCreateTabControler._activity = this;
                        _ctls.add(configControllerCreateTabControler);
                        configControllerCreateTabControler.viewDidLoad();
                        tabItem._vidx = configControllerCreateTabControler._vid;
                        this._used.add(this._unused.get(0));
                        this._unused.remove(0);
                        this._used.get(i4).removeAllViews();
                        this._used.get(i4).addView(configControllerCreateTabControler);
                        this._used.get(i4).setLayoutParams(layoutParams);
                        if (i == 1) {
                            this._used.get(i4).setActivite(this);
                        }
                        i4++;
                        i3++;
                        tabItem._txt.setGravity(17);
                        tabItem._txt.setText(Lang.get(treeNodeNode2.get("label")));
                        tabItem._txt.setTextColor(this._clrNor);
                        str = treeNodeNode2.get("style.font");
                        if (!str.isEmpty() && (font = FontUtil.getFont(this._activity, str)) != null) {
                            tabItem._txt.setTypeface(font);
                        }
                        tabItem._img.setImageBitmap(ImageLoader.getBitmap(this._activity, treeNodeNode2.get("image.normal")));
                        this._tab.addView(tabItem._lay);
                        tabItem._lay.addView(tabItem._img);
                        tabItem._lay.addView(tabItem._txt);
                    }
                } else {
                    if (str2.equals("voice")) {
                        tabItem._cfg = treeNodeNode2;
                        tabItem._img = new ImageView(this._activity);
                        tabItem._lay = new RelativeLayout(this._activity);
                        tabItem._txt = new TextView(this._activity);
                        tabItem._txt.getPaint().setFlags(32);
                        tabItem._type = 1;
                        this._voice = true;
                        tabItem._lay.setOnTouchListener(new View.OnTouchListener() { // from class: com.hyll.Activity.MainActivity.8
                            @Override // android.view.View.OnTouchListener
                            public boolean onTouch(View view, MotionEvent motionEvent) {
                                TabItem tabItem2 = (TabItem) MainActivity._tabs.get(-1);
                                int action = motionEvent.getAction();
                                if (action == 0) {
                                    SpeechRecognizer.begin();
                                    if (!tabItem2._cfg.get("image.selected").isEmpty()) {
                                        tabItem2._img.setImageBitmap(ImageLoader.getBitmap(MainActivity.this._activity, tabItem2._cfg.get("image.selected")));
                                    }
                                    if (!tabItem2._cfg.get("image.background").isEmpty()) {
                                        tabItem2._lay.setBackground(ImageLoader.getDrawable(MainActivity.this._activity, tabItem2._cfg.get("image.background")));
                                    }
                                    return true;
                                }
                                if (action == 1) {
                                    SpeechRecognizer.finish();
                                    if (!tabItem2._cfg.get("image.selected").isEmpty()) {
                                        tabItem2._img.setImageBitmap(ImageLoader.getBitmap(MainActivity.this._activity, tabItem2._cfg.get("image.normal")));
                                    }
                                    if (!tabItem2._cfg.get("image.background").isEmpty()) {
                                        tabItem2._lay.setBackgroundResource(0);
                                    }
                                    return false;
                                }
                                if (action == 3) {
                                    SpeechRecognizer.cancel();
                                    if (!tabItem2._cfg.get("image.selected").isEmpty()) {
                                        tabItem2._img.setImageBitmap(ImageLoader.getBitmap(MainActivity.this._activity, tabItem2._cfg.get("image.normal")));
                                    }
                                    if (!tabItem2._cfg.get("image.background").isEmpty()) {
                                        tabItem2._lay.setBackgroundResource(0);
                                    }
                                }
                                return false;
                            }
                        });
                        _tabs.put(-1, tabItem);
                    } else if (str2.equals("tabbtn")) {
                        tabItem._cfg = treeNodeNode2;
                        tabItem._img = new ImageView(this._activity);
                        tabItem._lay = new RelativeLayout(this._activity);
                        tabItem._txt = new TextView(this._activity);
                        tabItem._type = 0;
                        tabItem._txt.getPaint().setFlags(32);
                        tabItem._lay.setOnClickListener(new View.OnClickListener() { // from class: com.hyll.Activity.MainActivity.9
                            @Override // android.view.View.OnClickListener
                            public void onClick(View view) {
                                TabItem tabItem2 = (TabItem) MainActivity._tabs.get(Integer.valueOf(i2));
                                if (tabItem2 != null) {
                                    CmdHelper.viewAction(((TabItem) MainActivity._tabs.get(0))._vidx, UtilsApp.gsAppCfg(), tabItem2._cfg, null, "");
                                }
                            }
                        });
                        _tabs.put(Integer.valueOf(i2), tabItem);
                        i2--;
                    } else if (str2.equals("button")) {
                        tabItem._cfg = treeNodeNode2;
                        tabItem._img = new ImageView(this._activity);
                        tabItem._lay = new RelativeLayout(this._activity);
                        tabItem._txt = new TextView(this._activity);
                        tabItem._type = 0;
                        tabItem._lay.setOnTouchListener(new View.OnTouchListener() { // from class: com.hyll.Activity.MainActivity.10
                            @Override // android.view.View.OnTouchListener
                            public boolean onTouch(View view, MotionEvent motionEvent) {
                                TabItem tabItem2 = (TabItem) MainActivity._tabs.get(-1);
                                if (tabItem2 == null) {
                                    return false;
                                }
                                int action = motionEvent.getAction();
                                if (action == 0) {
                                    if (!tabItem2._cfg.get("image.selected").isEmpty()) {
                                        tabItem2._img.setImageBitmap(ImageLoader.getBitmap(MainActivity.this._activity, tabItem2._cfg.get("image.selected")));
                                    }
                                    if (!tabItem2._cfg.get("image.background").isEmpty()) {
                                        tabItem2._lay.setBackground(ImageLoader.getDrawable(MainActivity.this._activity, tabItem2._cfg.get("image.background")));
                                    }
                                    return true;
                                }
                                if (action != 1) {
                                    if (action == 3) {
                                        if (!tabItem2._cfg.get("image.selected").isEmpty()) {
                                            tabItem2._img.setImageBitmap(ImageLoader.getBitmap(MainActivity.this._activity, tabItem2._cfg.get("image.normal")));
                                        }
                                        if (!tabItem2._cfg.get("image.background").isEmpty()) {
                                            tabItem2._lay.setBackgroundResource(0);
                                        }
                                    }
                                    return false;
                                }
                                if (!tabItem2._cfg.get("image.selected").isEmpty()) {
                                    tabItem2._img.setImageBitmap(ImageLoader.getBitmap(MainActivity.this._activity, tabItem2._cfg.get("image.normal")));
                                }
                                if (!tabItem2._cfg.get("image.background").isEmpty()) {
                                    tabItem2._lay.setBackgroundResource(0);
                                }
                                CmdHelper.viewAction(((ConfigController) MainActivity._ctls.get(MainActivity._cursel)).getVid(), MainActivity.this._widget, tabItem2._cfg, null, "");
                                return false;
                            }
                        });
                        _tabs.put(-1, tabItem);
                    }
                    i3++;
                    tabItem._txt.setGravity(17);
                    tabItem._txt.setText(Lang.get(treeNodeNode2.get("label")));
                    tabItem._txt.setTextColor(this._clrNor);
                    str = treeNodeNode2.get("style.font");
                    if (!str.isEmpty()) {
                        tabItem._txt.setTypeface(font);
                    }
                    tabItem._img.setImageBitmap(ImageLoader.getBitmap(this._activity, treeNodeNode2.get("image.normal")));
                    this._tab.addView(tabItem._lay);
                    tabItem._lay.addView(tabItem._img);
                    tabItem._lay.addView(tabItem._txt);
                }
            }
        }
        if (_tcfg.getFloat("backrate") > 0.01d) {
            RelativeLayout.LayoutParams layoutParams2 = new RelativeLayout.LayoutParams(-1, -1);
            layoutParams2.leftMargin = 0;
            layoutParams2.width = _width;
            layoutParams2.height = (int) (_width * _tcfg.getFloat("backrate"));
            layoutParams2.topMargin = _app_height - layoutParams2.height;
            this._tabbg.setBackground(ImageLoader.getDrawable(this._activity, _tcfg.get("background")));
        } else {
            this._tab.setBackground(ImageLoader.getDrawable(this._activity, _tcfg.get("background")));
        }
        if (!_tcfg.get("tabidx").isEmpty()) {
            _cursel = _tcfg.getInt("tabidx");
        }
        if (!_tabs.isEmpty()) {
            int i5 = _cursel;
            if (i5 != -1 && i5 < _tabs.size()) {
                int i6 = _cursel;
                _cursel = -1;
                _tabs.get(Integer.valueOf(i6))._clk.onClick(null);
            } else {
                _cursel = -1;
                _tabs.get(0)._clk.onClick(null);
            }
        }
        if (!_tcfg.get("widget").isEmpty()) {
            loadTabView();
            RelativeLayout.LayoutParams layoutParams3 = new RelativeLayout.LayoutParams(-1, -1);
            if (_tcfg.get("align").equals("top")) {
                layoutParams3.leftMargin = 0;
                layoutParams3.width = _width;
                layoutParams3.height = this._tab._ih + _sttop;
                layoutParams3.topMargin = 0;
            } else {
                layoutParams3.leftMargin = 0;
                layoutParams3.width = _width;
                layoutParams3.height = this._tab._ih;
                layoutParams3.topMargin = _app_height - layoutParams3.height;
            }
            this._tab.setLayoutParams(layoutParams3);
        } else {
            onTabAdjustLayout();
        }
        onResize();
    }

    public void langUpdate() {
        Iterator<Integer> it = _tabs.keySet().iterator();
        _tabs.size();
        while (it.hasNext()) {
            TabItem tabItem = _tabs.get(it.next());
            tabItem._txt.setText(Lang.get(tabItem._cfg.get("label")));
        }
    }

    public void onTabAdjustLayout() {
        int i;
        Iterator<Integer> it = _tabs.keySet().iterator();
        int size = _tabs.size();
        int i2 = _theight;
        if (size == 0) {
            i = _twidth;
        } else {
            i = _twidth / size;
        }
        while (it.hasNext()) {
            TabItem tabItem = _tabs.get(it.next());
            RelativeLayout.LayoutParams layoutParams = new RelativeLayout.LayoutParams(-1, -1);
            layoutParams.leftMargin = tabItem._idx * i;
            layoutParams.topMargin = 0;
            layoutParams.width = i;
            layoutParams.height = i2;
            if (tabItem._idx == size - 1) {
                layoutParams.width = _twidth - layoutParams.leftMargin;
            }
            tabItem._lay.setLayoutParams(layoutParams);
            onTabAdjustItem(tabItem, layoutParams);
        }
    }

    protected void onTabAdjustItem(TabItem tabItem, RelativeLayout.LayoutParams layoutParams) {
        TreeNode treeNode = tabItem._cfg;
        ImageView imageView = tabItem._img;
        TextView textView = tabItem._txt;
        float f = UtilsApp.gsAppCfg().getInt("widget.root.tabbar.icon_size");
        float f2 = UtilsApp.gsAppCfg().getInt("widget.root.tabbar.label_size");
        float f3 = UtilsApp.gsAppCfg().getInt("widget.root.tabbar.width");
        float f4 = UtilsApp.gsAppCfg().getInt("widget.root.tabbar.height");
        if (f > 0.001d && f2 > 0.001d && f3 > 0.001d && f4 > 0.001d) {
            float f5 = (_width / f3) * f;
            float f6 = (_width / f3) * f2;
            float f7 = ((((_width / f3) * f4) - f5) - f6) / 3.0f;
            RelativeLayout.LayoutParams layoutParams2 = new RelativeLayout.LayoutParams(-1, -1);
            layoutParams2.leftMargin = (int) ((layoutParams.width - f5) / 2.0f);
            layoutParams2.topMargin = (int) f7;
            int i = (int) f5;
            layoutParams2.width = i;
            layoutParams2.height = i;
            RelativeLayout.LayoutParams layoutParams3 = new RelativeLayout.LayoutParams(-1, -1);
            layoutParams3.leftMargin = 0;
            layoutParams3.topMargin = (int) (f5 + f7);
            layoutParams3.width = layoutParams.width;
            layoutParams3.height = (int) f6;
            imageView.setLayoutParams(layoutParams2);
            textView.setLayoutParams(layoutParams3);
            textView.setGravity(17);
            textView.setTextSize(DensityUtil.px2dip(this._activity, f6 * 0.8f));
            return;
        }
        if (tabItem._type == 1) {
            RelativeLayout.LayoutParams layoutParams4 = new RelativeLayout.LayoutParams(-1, -1);
            layoutParams4.leftMargin = (int) ((layoutParams.width / 2) - (layoutParams.height * 0.45d));
            layoutParams4.topMargin = (int) (_theight * 0.05d);
            layoutParams4.width = (int) (_theight * 0.9d);
            layoutParams4.height = (int) (_theight * 0.9d);
            imageView.setLayoutParams(layoutParams4);
            return;
        }
        if (textView.getText().length() > 0) {
            textView.setTextSize(_theight * 0.105f);
            RelativeLayout.LayoutParams layoutParams5 = new RelativeLayout.LayoutParams(-1, -1);
            layoutParams5.leftMargin = (int) ((layoutParams.width / 2) - (layoutParams.height * 0.25d));
            layoutParams5.topMargin = (int) (_theight * 0.1d);
            layoutParams5.width = (int) (_theight * 0.5d);
            layoutParams5.height = (int) (_theight * 0.5d);
            RelativeLayout.LayoutParams layoutParams6 = new RelativeLayout.LayoutParams(-1, -1);
            layoutParams6.leftMargin = 0;
            layoutParams6.topMargin = (int) (_theight * 0.55d);
            layoutParams6.width = layoutParams.width;
            layoutParams6.height = (int) (_theight * 0.45d);
            imageView.setLayoutParams(layoutParams5);
            textView.setLayoutParams(layoutParams6);
            textView.setGravity(17);
            textView.setTextSize(DensityUtil.px2dip(this._activity, layoutParams6.height * 0.5f));
            return;
        }
        RelativeLayout.LayoutParams layoutParams7 = new RelativeLayout.LayoutParams(-1, -1);
        layoutParams7.topMargin = (int) (_theight * 0.1d);
        layoutParams7.height = (int) (_theight * 0.8d);
        if (treeNode.getFloat("image.rate") > 0.0f) {
            layoutParams7.width = (int) (layoutParams7.height * treeNode.getFloat("image.rate"));
        } else {
            layoutParams7.width = layoutParams7.height;
        }
        layoutParams7.leftMargin = (layoutParams.width / 2) - (layoutParams7.width / 2);
        imageView.setLayoutParams(layoutParams7);
    }

    public void initTab() {
        this._clrNor = getResources().getColor(R.color.white);
        this._clrSel = getResources().getColor(R.color.red);
    }

    @Override // com.hyll.Controller.ConfigActivity
    public void showMain() {
        UtilsDialog.hideWaiting();
        if (this._login.getVisibility() == 0) {
            popController(true);
            this._login.setVisibility(8);
            viewDidAppear();
        }
        popAllController();
    }

    private void registerNavigationBarObserver() {
        String deviceInfo = ScreenUtil.getDeviceInfo();
        if (Build.VERSION.SDK_INT < 21) {
            getContentResolver().registerContentObserver(Settings.System.getUriFor(deviceInfo), true, this.mNavigationBarObserver);
        } else {
            getContentResolver().registerContentObserver(Settings.Global.getUriFor(deviceInfo), true, this.mNavigationBarObserver);
        }
    }

    @Override // com.hyll.Controller.ConfigActivity
    public void onResize() {
        int i;
        if (_ctls == null || this._main == null || _tcfg == null) {
            return;
        }
        RelativeLayout.LayoutParams layoutParams = new RelativeLayout.LayoutParams(-1, -1);
        RelativeLayout.LayoutParams layoutParams2 = new RelativeLayout.LayoutParams(-1, -1);
        if (_tcfg.get("align").equals("top")) {
            layoutParams2.leftMargin = 0;
            layoutParams2.width = _width;
            layoutParams2.height = this._tab._ih + _sttop;
            layoutParams2.topMargin = 0;
            i = layoutParams2.height;
        } else {
            layoutParams2.leftMargin = 0;
            layoutParams2.width = _width;
            layoutParams2.height = this._tab._ih;
            layoutParams2.topMargin = _app_height - layoutParams2.height;
            i = 0;
        }
        this._tab.setLayoutParams(layoutParams2);
        RelativeLayout.LayoutParams layoutParams3 = new RelativeLayout.LayoutParams(-1, -1);
        layoutParams3.leftMargin = 0;
        layoutParams3.topMargin = 0;
        layoutParams3.width = _width;
        layoutParams3.height = _screen_height;
        this._login.setLayoutParams(layoutParams3);
        this._pop.setLayoutParams(layoutParams3);
        RelativeLayout.LayoutParams layoutParams4 = new RelativeLayout.LayoutParams(-1, -1);
        layoutParams4.leftMargin = 0;
        layoutParams4.topMargin = i;
        layoutParams4.width = _width;
        layoutParams4.height = _bg_height - i;
        this._main.setLayoutParams(layoutParams4);
        if (this._menuLeft != null) {
            ViewHelper.onResize(this._lvid);
        }
        Iterator<TabRelativeLayout> it = this._used.iterator();
        while (it.hasNext()) {
            it.next().setLayoutParams(layoutParams3);
        }
        for (ConfigController configController : _ctls) {
            if (this._mapctrl == configController) {
                layoutParams.leftMargin = 0;
                layoutParams.topMargin = 0;
                layoutParams.width = _width;
                layoutParams.height = _screen_height;
                configController.setLayoutParams(layoutParams);
                configController.onResize();
            } else {
                configController.setLayoutParams(layoutParams3);
                configController.onResize();
            }
        }
        for (ConfigController configController2 : _ctrls) {
            configController2.setLayoutParams(layoutParams3);
            configController2.onResize();
        }
        resizeShowView();
    }

    @Override // com.hyll.Controller.ConfigActivity, android.app.Activity, android.view.Window.Callback
    public void onWindowFocusChanged(boolean z) {
        super.onWindowFocusChanged(z);
        Log.e("UtilsApp.checkWnd ", "onWindowFocusChanged MainActivity  ");
        MyApplication.gsActive = z;
        if (z && this.gsFirst) {
            this.gsFirst = false;
        }
    }

    protected void initPush() {
        if (this.initpush) {
            return;
        }
        this.initpush = true;
        MyApplication.getInstance().loadThird(this);
        if (!UtilsApp.gsAppCfg().get("application.sys.hellow").isEmpty()) {
            MediaUtil.onMP(UtilsApp.gsAppCfg().get("application.sys.hellow"), this, 1);
        }
        PushUtils.mainRegPush();
    }

    @Override // com.hyll.Controller.ConfigActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    protected void onResume() {
        super.onResume();
        long jCurrentTimeMillis = System.currentTimeMillis();
        if (jCurrentTimeMillis - this.tn < 1500) {
            return;
        }
        this.tn = jCurrentTimeMillis;
        UtilsApp.checkAppStatus();
        UtilsField.checkAppStatus();
        Log.i("lzhMainActivity", "onResume" + ConfigActivity._width + " : " + ConfigActivity._app_height);
        UtilsDialog.hideWaiting();
        ControllerHelper.resetStack(this);
        ControllerHelper.startWakeUp();
        MyApplication.getInstance().restartBleScan();
        SendTcpStatus.checkConnect(System.currentTimeMillis());
        UtilsVar.setLong("203100_get", System.currentTimeMillis() / 1000);
        SendAction.queryDevSt();
        getNotificationPermission();
        try {
            if (getRequestedOrientation() != 1) {
                setRequestedOrientation(1);
            }
        } catch (Exception unused) {
        }
        if (!UtilsField.roleid().isEmpty() && UtilsField.roleid().contains("R025")) {
            SendAction.listtermst();
        }
        setDevQuery(1);
        startDevQuery();
        SendAction.appCheck();
        if (this._initmain) {
            if (UtilsField.login() <= 0) {
                checkLogin(true);
            } else if (UtilsField.curdev() == null) {
                Log.e("UtilsApp.load ", "Command send ");
                if (UtilsField.ssk().isEmpty() || UtilsField.uid().isEmpty()) {
                    ControllerHelper.showLogin("LoginController");
                }
            }
        }
        int i = _cursel;
        if (i < 0 || i >= this._used.size()) {
            return;
        }
        _ctls.get(_cursel).viewDidAppear();
        _ctls.get(_cursel).onResume();
    }

    @Override // com.hyll.Controller.ConfigActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    protected void onPause() {
        super.onPause();
        if (this._loaded) {
            UtilsField.save();
            if (this._voice) {
                SpeechRecognizer.destory();
            }
        }
        if (this._mapctrl != null) {
            this._mapctrl.onPause();
        }
        this._leaftime = System.currentTimeMillis();
        stopDevQuery();
        ControllerHelper.stopWakeUp();
    }

    @Override // com.hyll.Controller.ConfigActivity
    public void viewDidAppear() {
        int i;
        if (this._mapctrl != null) {
            this._mapctrl.viewDidAppear();
        }
        if (_ctls.size() <= 0 || _cursel >= _ctls.size() || (i = _cursel) < 0) {
            return;
        }
        _ctls.get(i).viewDidAppear();
    }

    @Override // com.hyll.Controller.ConfigActivity
    public void viewDidDisappear() {
        if (this._mapctrl != null) {
            this._mapctrl.viewDidDisappear();
        }
    }

    @Override // android.app.Activity, android.view.KeyEvent.Callback
    public boolean onKeyDown(int i, KeyEvent keyEvent) {
        int i2;
        if (i == 4) {
            SlidingRootNav slidingRootNav = this.sidingNav;
            if (slidingRootNav != null && slidingRootNav.isMenuOpened()) {
                this.sidingNav.closeMenu(true);
                return true;
            }
            if (this._pop != null && this._pop.getVisibility() == 0) {
                removeWidget();
                return true;
            }
            if (ActionMngInput.closeWnd()) {
                return true;
            }
            if (_ctrls.size() > 0 && this._ctrlpush != null) {
                if (!this._ctrlpush.popController()) {
                    popController(true);
                }
                return true;
            }
            if (this._login != null && this._login.getVisibility() == 0 && this._ctrlpush != null && !this._ctrlpush.getTitle().equals("LoginController")) {
                SendAction.login();
                return true;
            }
            if (!_ctls.isEmpty() && (i2 = _cursel) >= 0 && i2 < _ctls.size() && _ctls.get(_cursel).popController()) {
                return true;
            }
            long jCurrentTimeMillis = System.currentTimeMillis();
            long j = this.currentTime;
            if (jCurrentTimeMillis - j < 2000 && jCurrentTimeMillis - j > 20) {
                UtilsField.setLogin(0);
                UtilsField.save();
                System.exit(0);
            } else {
                ToastUtil.makeText(this, Lang.get("lang.sys.tooltip.exit"), 0, -1);
                this.currentTime = jCurrentTimeMillis;
                return true;
            }
        }
        return super.onKeyDown(i, keyEvent);
    }

    @Override // com.hyll.Controller.ConfigActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onDestroy() {
        NetStateChangeReceiver.unRegisterReceiver(this);
        super.onDestroy();
        SpeechRecognizer.destory();
        if (this._mapctrl != null) {
            this._mapctrl.onDestroy();
        }
    }

    @Override // com.hyll.Controller.ConfigActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, android.app.Activity
    protected void onActivityResult(int i, int i2, Intent intent) {
        super.onActivityResult(i, i2, intent);
    }

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, android.app.Activity
    public void onRequestPermissionsResult(int i, String[] strArr, int[] iArr) {
        if (Build.VERSION.SDK_INT >= 21) {
            super.onRequestPermissionsResult(i, strArr, iArr);
        }
    }
}
