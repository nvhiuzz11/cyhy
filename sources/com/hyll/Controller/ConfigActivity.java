package com.hyll.Controller;

import android.app.Activity;
import android.app.Dialog;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.View;
import android.view.ViewTreeObserver;
import android.view.animation.AlphaAnimation;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.view.animation.TranslateAnimation;
import android.view.inputmethod.InputMethodManager;
import android.webkit.WebView;
import android.widget.FrameLayout;
import android.widget.RelativeLayout;
import androidx.fragment.app.FragmentActivity;
import com.blankj.utilcode.util.ScreenUtils;
import com.hyll.Activity.MainActivity;
import com.hyll.Cmd.CmdHelper;
import com.hyll.Cmd.SendAction;
import com.hyll.Utils.Base64Encoder;
import com.hyll.Utils.DbUtil;
import com.hyll.Utils.DensityUtil;
import com.hyll.Utils.Distribute;
import com.hyll.Utils.FileSelectUtils;
import com.hyll.Utils.Lang;
import com.hyll.Utils.MyApplication;
import com.hyll.Utils.ScreenUtil;
import com.hyll.Utils.TreeNode;
import com.hyll.Utils.UtilsApp;
import com.hyll.Utils.UtilsField;
import com.hyll.Utils.UtilsLoding;
import com.hyll.View.MyRelativeLayout;
import com.hyll.View.TabRelativeLayout;
import com.hyll.ViewCreator.CreatorAbsWebview;
import com.hyll.ViewCreator.IViewCreator;
import com.hyll.ViewCreator.ViewHelper;
import com.hyll.cyhy2.R;
import com.hyll.export.UtilsDialog;
import com.hyll.export.UtilsVar;
import com.hyll.payment.PayUtils;
import com.hyll.payment.WXPayUtil;
import com.wang.avi.AVLoadingIndicatorView;
import evan.wang.ClipImageActivity;
import evan.wang.util.FileUtil;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;

/* loaded from: classes2.dex */
public class ConfigActivity extends FragmentActivity implements ViewTreeObserver.OnGlobalLayoutListener {
    public static final int FILE_CHOOSER_RESULT_CODE = 4609;
    public static final int READ_EXTERNAL_STORAGE_REQUEST_CODE = 203;
    public static final int REQUEST_CAPTURE = 200;
    public static final int REQUEST_CODE_GPS = 769;
    public static final int REQUEST_CROP_PHOTO = 202;
    public static final int REQUEST_CROP_USR_PHOTO = 302;
    public static final int REQUEST_IMG_CAPTURE = 300;
    public static final int REQUEST_IMG_PICK = 301;
    public static final int REQUEST_PICK = 201;
    public static final int RESULT_FILE = 256;
    public static final int RESULT_LOAC = 705;
    public static final int RESULT_OTHER = 272;
    public static final int WRITE_EXTERNAL_STORAGE_REQUEST_CODE = 204;
    public static int _app_height;
    public static File _avatarPath;
    public static int _bg_height;
    public static MainActivity _mainAct;
    public static int _nav_height;
    static Runnable _r;
    public static int _screen_height;
    public static int _sttop;
    public static int _tabform_height2;
    public static TreeNode _tcfg;
    public static int _theight;
    public static ConfigActivity _topActivity;
    public static int _twidth;
    public static int _width;
    public CreatorAbsWebview _abswebview;
    public ConfigActivity _activity;
    public IViewCreator _callView;
    public Context _context;
    public ConfigController _ctrl;
    protected ConfigController _ctrlpop;
    protected ConfigController _ctrlpush;
    public Dialog _dlg;
    public TabRelativeLayout _layout0;
    public TabRelativeLayout _layout1;
    public TabRelativeLayout _layout2;
    public TabRelativeLayout _layout3;
    public TabRelativeLayout _layout4;
    public TabRelativeLayout _layout5;
    AVLoadingIndicatorView _loading2;
    public RelativeLayout _login;
    public RelativeLayout _main;
    protected MyRelativeLayout _main_bg;
    protected MyRelativeLayout _main_fg;
    public View _map;
    public ConfigController _mapctrl;
    public RelativeLayout _pop;
    public MyRelativeLayout _push;
    public MyRelativeLayout _push2;
    public RelativeLayout _root;
    public Bundle _savedInstanceState;
    public MyRelativeLayout _tab;
    public RelativeLayout _tabbg;
    protected MyRelativeLayout _tips;
    public FormWebController _webctrl;
    public WebView _webview;
    public FrameLayout framelayout;
    protected static List<ConfigController> _ctrls = new ArrayList();
    public static long _tlocalimg = 0;
    static Handler _h = new Handler(Looper.getMainLooper());
    protected static Handler _htips = null;
    protected TreeNode _widget = new TreeNode();
    public long _leaftime = 0;
    public List<TabRelativeLayout> _used = new ArrayList();
    public List<TabRelativeLayout> _unused = new ArrayList();
    public String _maptype = "";
    public boolean _resume = false;
    protected int _tvid = -1;
    public boolean _loaded = false;
    public boolean _forceground = false;
    public FileSelectUtils.Call _fileCall = null;
    protected TreeNode _main_fg_cfg = new TreeNode();
    protected int _main_fg_vid = 0;
    protected TreeNode _main_cfg = new TreeNode();
    protected int _main_vid = 0;
    public int gsNavigationBarIsMin = 0;
    private UtilsLoding _loading = null;
    public View.OnClickListener tipsClick = new View.OnClickListener() { // from class: com.hyll.Controller.ConfigActivity.4
        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            ConfigActivity.this.hideTips(true, 0);
        }
    };
    private boolean mLayoutComplete = false;
    public int _updst = 0;
    Handler _hp2 = null;
    Runnable _hpr = null;
    long tmdevqry = 0;
    private BroadcastReceiver mHomeKeyEventReceiver = new BroadcastReceiver() { // from class: com.hyll.Controller.ConfigActivity.8
        String SYSTEM_REASON = "reason";
        String SYSTEM_HOME_KEY = "homekey";
        String SYSTEM_HOME_KEY_LONG = "recentapps";

        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            if (intent.getAction().equals("android.intent.action.CLOSE_SYSTEM_DIALOGS")) {
                String stringExtra = intent.getStringExtra(this.SYSTEM_REASON);
                if (TextUtils.equals(stringExtra, this.SYSTEM_HOME_KEY)) {
                    ConfigActivity.this._forceground = false;
                    ConfigActivity.this._leaftime = System.currentTimeMillis();
                    UtilsField.setLogin2(0);
                    return;
                }
                if (TextUtils.equals(stringExtra, this.SYSTEM_HOME_KEY_LONG)) {
                    ConfigActivity.this._leaftime = System.currentTimeMillis();
                    UtilsField.setLogin2(0);
                }
            }
        }
    };
    public final String DECODED_CONTENT_KEY = "codedContent";

    private void initMain() {
    }

    public void closeMenu(boolean z) {
    }

    public int getIcon() {
        return R.drawable.loading;
    }

    public void lockMenu(boolean z) {
    }

    protected void onNavigationBarStatusChanged() {
    }

    public void onResize() {
    }

    public void onUpdateStatus() {
    }

    public void openMenu() {
    }

    public int reshowMain() {
        return 0;
    }

    public void switchMenu() {
    }

    public void viewDidAppear() {
    }

    public void viewDidDisappear() {
    }

    public static void setLocalImg() {
        _tlocalimg = System.currentTimeMillis();
    }

    public static long getLocalImg() {
        return _tlocalimg;
    }

    public void resetUI() {
        this._used.clear();
        this._unused.clear();
    }

    /* JADX WARN: Removed duplicated region for block: B:24:0x005b  */
    /* JADX WARN: Removed duplicated region for block: B:38:? A[ADDED_TO_REGION, RETURN, SYNTHETIC] */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public void getScreenInfo() {
        /*
            r5 = this;
            com.hyll.Utils.MyApplication r0 = com.hyll.Utils.MyApplication.getInstance()
            java.lang.String r1 = "window"
            java.lang.Object r0 = r0.getSystemService(r1)
            android.view.WindowManager r0 = (android.view.WindowManager) r0
            android.graphics.Point r1 = new android.graphics.Point
            r1.<init>()
            android.view.Display r0 = r0.getDefaultDisplay()
            r0.getRealSize(r1)
            android.view.WindowManager r0 = r5.getWindowManager()
            android.view.Display r0 = r0.getDefaultDisplay()
            int r1 = android.os.Build.VERSION.SDK_INT
            r2 = 0
            r3 = 29
            if (r1 < r3) goto L4e
            android.view.DisplayCutout r1 = r0.getCutout()     // Catch: java.lang.Exception -> L40 java.lang.NullPointerException -> L46
            if (r1 == 0) goto L4e
            r1.getBoundingRectTop()     // Catch: java.lang.Exception -> L40 java.lang.NullPointerException -> L46
            r1.getBoundingRectBottom()     // Catch: java.lang.Exception -> L40 java.lang.NullPointerException -> L46
            int r3 = r1.getSafeInsetTop()     // Catch: java.lang.Exception -> L40 java.lang.NullPointerException -> L46
            int r1 = r1.getSafeInsetBottom()     // Catch: java.lang.Exception -> L3c java.lang.NullPointerException -> L3e
            goto L4c
        L3c:
            r1 = move-exception
            goto L42
        L3e:
            r1 = move-exception
            goto L48
        L40:
            r1 = move-exception
            r3 = r2
        L42:
            r1.printStackTrace()
            goto L4b
        L46:
            r1 = move-exception
            r3 = r2
        L48:
            r1.printStackTrace()
        L4b:
            r1 = r2
        L4c:
            r2 = r3
            goto L4f
        L4e:
            r1 = r2
        L4f:
            android.graphics.Point r3 = new android.graphics.Point
            r3.<init>()
            r0.getSize(r3)
            int r0 = r3.x
            if (r0 <= 0) goto L9f
            int r0 = r3.y
            if (r0 <= 0) goto L9f
            int r0 = com.hyll.Controller.ConfigActivity._screen_height
            int r4 = r3.y
            int r4 = r4 + r2
            int r4 = r4 + r1
            if (r0 >= r4) goto L82
            int r0 = r3.y
            int r4 = r3.x
            if (r0 <= r4) goto L78
            int r0 = r3.x
            com.hyll.Controller.ConfigActivity._width = r0
            int r0 = r3.y
            int r0 = r0 + r2
            int r0 = r0 + r1
            com.hyll.Controller.ConfigActivity._screen_height = r0
            goto L82
        L78:
            int r0 = r3.y
            com.hyll.Controller.ConfigActivity._width = r0
            int r0 = r3.x
            int r0 = r0 + r2
            int r0 = r0 + r1
            com.hyll.Controller.ConfigActivity._screen_height = r0
        L82:
            r5.onResize()
            java.lang.StringBuilder r0 = new java.lang.StringBuilder
            r0.<init>()
            int r1 = com.hyll.Controller.ConfigActivity._screen_height
            java.lang.StringBuilder r0 = r0.append(r1)
            java.lang.String r1 = ""
            java.lang.StringBuilder r0 = r0.append(r1)
            java.lang.String r0 = r0.toString()
            java.lang.String r1 = "_screen_height re"
            android.util.Log.e(r1, r0)
        L9f:
            return
        */
        throw new UnsupportedOperationException("Method not decompiled: com.hyll.Controller.ConfigActivity.getScreenInfo():void");
    }

    public synchronized void showDialog(Dialog dialog) {
        Dialog dialog2 = this._dlg;
        if (dialog2 != null) {
            dialog2.dismiss();
            this._dlg = null;
        }
        this._dlg = dialog;
        try {
            dialog.show();
        } catch (Exception unused) {
        }
    }

    public void hideDialog() {
        Dialog dialog = this._dlg;
        if (dialog != null) {
            dialog.dismiss();
            this._dlg = null;
        }
    }

    public boolean isForceground() {
        return this._forceground;
    }

    public static int width() {
        return _width;
    }

    public static int appheight() {
        return _app_height;
    }

    public static int screenheight() {
        return _screen_height;
    }

    public static int formheight() {
        return _screen_height - _nav_height;
    }

    public static int tabFormheight() {
        return _tabform_height2;
    }

    public static Animation getShowAlphaAnimation() {
        AlphaAnimation alphaAnimation = new AlphaAnimation(0.2f, 1.0f);
        alphaAnimation.setDuration(500L);
        alphaAnimation.setFillAfter(true);
        alphaAnimation.setFillBefore(true);
        alphaAnimation.setRepeatCount(0);
        return alphaAnimation;
    }

    public static Animation getHideAlphaAnimation() {
        AlphaAnimation alphaAnimation = new AlphaAnimation(1.0f, 0.2f);
        alphaAnimation.setDuration(500L);
        alphaAnimation.setFillAfter(true);
        alphaAnimation.setFillBefore(true);
        alphaAnimation.setRepeatCount(0);
        return alphaAnimation;
    }

    public static Animation getShowAnimation() {
        TranslateAnimation translateAnimation = new TranslateAnimation(1, 1.0f, 1, 0.0f, 1, 0.0f, 1, 0.0f);
        translateAnimation.setDuration(500L);
        return translateAnimation;
    }

    public static Animation getHideAnimation() {
        TranslateAnimation translateAnimation = new TranslateAnimation(1, 0.0f, 1, 1.0f, 1, 0.0f, 1, 0.0f);
        translateAnimation.setDuration(500L);
        return translateAnimation;
    }

    public static Animation getHideMainAnimation() {
        TranslateAnimation translateAnimation = new TranslateAnimation(1, 0.0f, 1, -1.0f, 1, 0.0f, 1, 0.0f);
        translateAnimation.setDuration(500L);
        return translateAnimation;
    }

    public static Animation getShowMainAnimation() {
        TranslateAnimation translateAnimation = new TranslateAnimation(1, 1.0f, 1, 0.0f, 1, 0.0f, 1, 0.0f);
        translateAnimation.setDuration(500L);
        return translateAnimation;
    }

    public static Animation getLeftHideMainAnimation() {
        TranslateAnimation translateAnimation = new TranslateAnimation(1, 0.0f, 1, 1.0f, 1, 0.0f, 1, 0.0f);
        translateAnimation.setDuration(500L);
        return translateAnimation;
    }

    public static Animation getLeftShowMainAnimation() {
        TranslateAnimation translateAnimation = new TranslateAnimation(1, -1.0f, 1, 0.0f, 1, 0.0f, 1, 0.0f);
        translateAnimation.setDuration(500L);
        return translateAnimation;
    }

    public static Animation getPopDownAnimation() {
        TranslateAnimation translateAnimation = new TranslateAnimation(1, 0.0f, 1, 0.0f, 1, 0.0f, 1, 1.0f);
        translateAnimation.setDuration(390L);
        return translateAnimation;
    }

    public static Animation getPopUpAnimation() {
        TranslateAnimation translateAnimation = new TranslateAnimation(1, 0.0f, 1, 0.0f, 1, 1.0f, 1, 0.0f);
        translateAnimation.setDuration(390L);
        return translateAnimation;
    }

    public static ConfigActivity topActivity() {
        ConfigActivity configActivity = _topActivity;
        return configActivity != null ? configActivity : _mainAct;
    }

    public View getMapView() {
        return this._map;
    }

    public void reinitSize(Activity activity) {
        int navHeight = ScreenUtil.getNavHeight(this);
        int statusBarHeight = ScreenUtil.getStatusBarHeight((Activity) this);
        _sttop = statusBarHeight;
        _tcfg = UtilsApp.gsAppCfg().node("widget.root.tabbar");
        View viewFindViewById = _mainAct.findViewById(R.id.root);
        int width = viewFindViewById.getRootView().getWidth();
        int screenRealHeight = ScreenUtil.getScreenRealHeight(this);
        if (screenRealHeight == 0 && Build.VERSION.SDK_INT >= 26) {
            screenRealHeight = viewFindViewById.getHeight();
        }
        if (width <= 0) {
            width = ScreenUtil.screnWidth;
        }
        Log.e("_screen_height1 get", screenRealHeight + "s:" + ScreenUtils.getScreenHeight() + "t:" + _sttop + " a:" + ScreenUtils.getAppScreenHeight());
        if (screenRealHeight <= 0 || width <= 0) {
            width = ScreenUtil.screnWidth;
            screenRealHeight = ScreenUtil.screnHeight;
        }
        Log.e("_screen_height get", screenRealHeight + "");
        int i = _screen_height;
        boolean z = screenRealHeight > i && i > 0;
        if (Distribute.isSamsum()) {
            int screenHeight = ScreenUtils.getScreenHeight();
            int screenHeight2 = (ScreenUtils.getScreenHeight() - ScreenUtils.getAppScreenHeight()) - _sttop;
            MainActivity._nav_height = screenHeight2;
            MainActivity._screen_height = screenHeight;
            MainActivity._app_height = screenHeight - screenHeight2;
            MainActivity._width = width;
        } else {
            MainActivity._nav_height = navHeight;
            MainActivity._screen_height = screenRealHeight;
            MainActivity._app_height = screenRealHeight - navHeight;
            MainActivity._width = width;
        }
        MainActivity._bg_height = MainActivity._screen_height;
        MainActivity._screen_height = MainActivity._app_height;
        Log.e("_screen_height nre", _screen_height + " :a" + _app_height);
        if (!ScreenUtil.showFullScreen()) {
            MainActivity._app_height -= statusBarHeight;
        }
        UtilsVar.setWidth(_width);
        UtilsVar.setHeight(_app_height);
        UtilsVar.save();
        if (!_tcfg.get("tabheight").isEmpty() && _tcfg.getInt("tabheight") == 0) {
            _tabform_height2 = MainActivity._app_height;
        } else {
            MainActivity._tabform_height2 = (int) (MainActivity._app_height - UtilsField.mainTabHeight(this, null));
        }
        float f = _width * 1.0f;
        int i2 = _screen_height;
        if (f / i2 > 0.5625d) {
            _width = (int) (i2 * 0.5d);
        }
        if (z) {
            onResize();
        }
        Log.i("lzhreinitSize width", " width=" + MainActivity._width + "  height=" + MainActivity._app_height + " s" + MainActivity._screen_height);
    }

    public void updMain() {
        MainActivity._mainAct.runOnUiThread(new Runnable() { // from class: com.hyll.Controller.ConfigActivity.1
            @Override // java.lang.Runnable
            public void run() {
                ConfigActivity.this.reshowMain();
            }
        });
    }

    public void initView() {
        RelativeLayout relativeLayout = this._pop;
        if (relativeLayout != null) {
            relativeLayout.setOnClickListener(new View.OnClickListener() { // from class: com.hyll.Controller.ConfigActivity.2
                @Override // android.view.View.OnClickListener
                public void onClick(View view) throws Resources.NotFoundException {
                    ConfigActivity.this.removeWidget();
                }
            });
        }
    }

    public void showMain() throws Resources.NotFoundException {
        hideWaiting();
        removeWidget();
        popController(true);
    }

    public void showWaiting() {
        if (this._loading == null) {
            this._loading = new UtilsLoding(this);
        }
        this._loading.showWaiting();
    }

    public void hideWaiting() {
        UtilsLoding utilsLoding = this._loading;
        if (utilsLoding != null) {
            utilsLoding.hideWaiting();
        }
    }

    public void addText(String str) {
        if (this._loading == null) {
            this._loading = new UtilsLoding(this);
        }
        this._loading.addText(str);
    }

    public void initLoadView() {
        if (this._loading == null) {
            this._loading = new UtilsLoding(this);
        }
        this._loading.initLoadView();
    }

    public void initFlag() {
        if (this._loading == null) {
            this._loading = new UtilsLoding(this);
        }
        this._loading.initFlag();
    }

    public ConfigController topController() {
        if (this._activity == null || this._login == null) {
            return null;
        }
        return this._ctrlpush;
    }

    public void popAllController() throws Resources.NotFoundException {
        removeWidget();
        try {
            if (this._login.getVisibility() == 0) {
                this._login.setVisibility(8);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        while (_ctrls.size() > 0) {
            int size = _ctrls.size() - 1;
            try {
                try {
                    this._push.removeView(_ctrls.get(size));
                } catch (Exception e2) {
                    e2.printStackTrace();
                }
            } finally {
                _ctrls.remove(size);
            }
        }
    }

    public void popController(final boolean z) {
        topActivity().runOnUiThread(new Runnable() { // from class: com.hyll.Controller.ConfigActivity.3
            @Override // java.lang.Runnable
            public void run() throws Resources.NotFoundException {
                boolean z2;
                ConfigActivity.this.hideLoading2();
                if (ConfigActivity.this._activity == null || ConfigActivity.this._login == null) {
                    return;
                }
                if (ConfigActivity._ctrls.size() <= 1) {
                    ConfigActivity._mainAct.lockMenu(false);
                }
                if (ConfigActivity.this._login.getVisibility() == 0) {
                    if (UtilsField.login() > 0) {
                        z2 = false;
                    } else {
                        if (ConfigActivity.this._ctrlpush == null) {
                            return;
                        }
                        if (!ConfigActivity.this._ctrlpush._title.equals("FormController")) {
                            ControllerHelper.showLogin("LoginController");
                            return;
                        }
                        z2 = true;
                    }
                    if (z) {
                        ConfigActivity.this._login.startAnimation(ConfigActivity.getHideAnimation());
                        ConfigActivity.this._login.setVisibility(8);
                    } else {
                        ConfigActivity.this._login.setVisibility(8);
                    }
                } else {
                    z2 = false;
                }
                if (ConfigActivity.this._ctrlpush != null) {
                    ConfigActivity.this._ctrlpush = null;
                }
                int size = ConfigActivity._ctrls.size() - 1;
                if (size < 0) {
                    ConfigActivity.this.removeWidget();
                    return;
                }
                if (ConfigActivity._mainAct == null) {
                    return;
                }
                final ConfigController configController = ConfigActivity._ctrls.get(size);
                configController.getTitle();
                configController.viewDidDisappear();
                ControllerHelper.unregNotify(configController);
                ControllerHelper.unregUpdate(configController);
                ConfigActivity.this._push.removeView(configController);
                ConfigActivity._ctrls.remove(size);
                if (z) {
                    configController.setAnimationEnd(new View.OnClickListener() { // from class: com.hyll.Controller.ConfigActivity.3.1
                        @Override // android.view.View.OnClickListener
                        public void onClick(View view) {
                            configController.setVisibility(8);
                        }
                    });
                } else {
                    configController.setVisibility(8);
                }
                if (ConfigActivity._ctrls.size() == 0) {
                    ConfigActivity.this._main.setVisibility(0);
                    ConfigActivity.this.viewDidAppear();
                    ConfigActivity.this.checkLogin(false);
                    return;
                }
                ConfigActivity.this._ctrlpush = ConfigActivity._ctrls.get(ConfigActivity._ctrls.size() - 1);
                ConfigActivity.this._ctrlpush.viewDidAppear();
                View viewPeekDecorView = ConfigActivity._mainAct.getWindow().peekDecorView();
                if (viewPeekDecorView != null) {
                    ((InputMethodManager) ConfigActivity._mainAct.getSystemService("input_method")).hideSoftInputFromWindow(viewPeekDecorView.getApplicationWindowToken(), 2);
                }
                if (z2) {
                    SendAction.login();
                }
            }
        });
    }

    public void pushController(ConfigController configController, boolean z) throws Resources.NotFoundException {
        if (this._push == null) {
            return;
        }
        _mainAct.closeMenu();
        if (_mainAct == null) {
            return;
        }
        DisplayMetrics displayMetrics = new DisplayMetrics();
        getWindowManager().getDefaultDisplay().getMetrics(displayMetrics);
        if (displayMetrics.heightPixels - _app_height > displayMetrics.widthPixels) {
            reinitSize(this._activity);
            initMain();
        }
        String title = configController.getTitle();
        if (title.equals("LoginController")) {
            topActivity().showLogin(configController, false);
            return;
        }
        if (title.equals("RegisgerController") || title.equals("UnLockController") || title.equals("DrawLock") || title.equals("TouchID") || title.equals("ResetPaswdController") || title.equals("UnLockNumberController")) {
            topActivity().showLogin(configController, z);
            return;
        }
        configController._activity = this;
        this._push.addView(configController);
        if (this._push.getVisibility() == 8) {
            this._push.setVisibility(0);
        }
        configController.startAnimation(getShowAnimation());
        configController.viewDidAppear();
        configController.setClickable(true);
        this._push.setVisibility(0);
        RelativeLayout.LayoutParams layoutParams = new RelativeLayout.LayoutParams(this._push.getLayoutParams());
        layoutParams.leftMargin = 0;
        layoutParams.topMargin = 0;
        configController.setLayoutParams(layoutParams);
        MyRelativeLayout myRelativeLayout = this._main_fg;
        if (myRelativeLayout != null) {
            myRelativeLayout.setVisibility(0);
        }
        MyRelativeLayout myRelativeLayout2 = this._main_bg;
        if (myRelativeLayout2 != null) {
            myRelativeLayout2.setVisibility(0);
        }
        this._ctrlpush = configController;
        _ctrls.add(configController);
        if (_ctrls.size() == 1) {
            _mainAct.viewDidDisappear();
            _mainAct.closeMenu();
            _mainAct.lockMenu(true);
        }
    }

    public void showLogin(ConfigController configController, boolean z) throws Resources.NotFoundException {
        if (this._activity == null) {
            return;
        }
        removeWidget();
        configController._activity = this;
        ConfigController configController2 = this._ctrlpush;
        if (configController2 != null) {
            String title = configController2.getTitle();
            if ((title.equals("LoginController") || title.equals("RegisgerController") || title.equals("UnLockController") || title.equals("DrawLock") || title.equals("TouchID") || title.equals("ResetPaswdController") || title.equals("UnLockNumberController")) && (title.equals("ResetPaswdController") || title.equals("RegisgerController"))) {
                return;
            }
        }
        RelativeLayout relativeLayout = this._login;
        if (relativeLayout == null) {
            return;
        }
        configController.viewDidAppear();
        this._ctrlpush = configController;
        relativeLayout.removeAllViews();
        relativeLayout.addView(configController);
        relativeLayout.setVisibility(0);
        MainActivity mainActivity = _mainAct;
        if (mainActivity != null) {
            mainActivity.lockMenu(true);
        }
    }

    public void showTips(final String str, final String str2, final Handler handler, final int i) {
        if (this._tips == null) {
            return;
        }
        topActivity().runOnUiThread(new Runnable() { // from class: com.hyll.Controller.ConfigActivity.5
            @Override // java.lang.Runnable
            public void run() {
                String str3 = str;
                ConfigActivity.this._tips.setVisibility(8);
                TreeNode treeNodeNode = UtilsApp.gsTrans().node("tips");
                treeNodeNode.clear();
                if (str3.isEmpty()) {
                    str3 = Lang.get("lang.common.keys.info");
                }
                treeNodeNode.set("title", str3);
                treeNodeNode.set("msg", str2);
                treeNodeNode.set("sdt", (System.currentTimeMillis() / 1000) + "");
                ViewHelper.updateField(ConfigActivity.this._tvid, treeNodeNode);
                ConfigActivity.this._tips.setVisibility(0);
                ConfigActivity.this._pop.startAnimation(ConfigActivity.getPopDownAnimation());
                if (ConfigActivity._htips != null) {
                    ConfigActivity._htips.sendEmptyMessage(-1);
                }
                ConfigActivity._htips = handler;
                if (ConfigActivity._r != null) {
                    ConfigActivity._h.removeCallbacks(ConfigActivity._r);
                }
                ConfigActivity._r = new Runnable() { // from class: com.hyll.Controller.ConfigActivity.5.1
                    @Override // java.lang.Runnable
                    public void run() {
                        if (handler == ConfigActivity._htips) {
                            ConfigActivity.this.hideTips(true, -1);
                            if (handler != null) {
                                handler.sendEmptyMessage(1);
                            }
                        }
                    }
                };
                if (i > 0) {
                    ConfigActivity._h.postDelayed(ConfigActivity._r, i);
                }
            }
        });
    }

    public void showTips(TreeNode treeNode, Handler handler, int i) {
        showTips(treeNode.get("title"), treeNode.get("msg"), handler, treeNode.getInt("delay"));
    }

    public void showTips(String str, Handler handler, int i) {
        showTips(Lang.get("lang.common.keys.notify"), str, handler, i);
    }

    public void hideTips(boolean z, int i) {
        MyRelativeLayout myRelativeLayout = this._tips;
        if (myRelativeLayout == null || myRelativeLayout.getVisibility() == 8) {
            return;
        }
        Handler handler = _htips;
        if (handler != null) {
            handler.sendEmptyMessage(i);
            _htips = null;
        }
        this._tips.setVisibility(8);
        if (z) {
            this._tips.startAnimation(getPopUpAnimation());
        }
    }

    public void addWidget(ConfigController configController, boolean z) throws Resources.NotFoundException {
        if (this._ctrlpop != null && configController.getTitle().equals(this._ctrlpop.getTitle())) {
            this._ctrlpop.viewDidDisappear();
            this._ctrlpop = null;
            this._pop.setVisibility(8);
            return;
        }
        ConfigController configController2 = this._ctrlpop;
        if (configController2 != null) {
            configController2.viewDidDisappear();
            this._ctrlpop = null;
            this._pop.setVisibility(8);
        }
        this._pop.removeAllViews();
        this._pop.addView(configController);
        configController.viewDidAppear();
        this._pop.setVisibility(0);
        if (z) {
            this._pop.startAnimation(AnimationUtils.loadAnimation(topActivity(), R.anim.popup_alpha_out));
        }
        this._ctrlpop = configController;
    }

    public void removeWidget() throws Resources.NotFoundException {
        ConfigController configController = this._ctrlpop;
        if (configController != null) {
            configController.viewDidDisappear();
            this._ctrlpop.removeAllViews();
            this._ctrlpop = null;
        }
        RelativeLayout relativeLayout = this._pop;
        if (relativeLayout != null) {
            relativeLayout.setVisibility(8);
            this._pop.startAnimation(AnimationUtils.loadAnimation(topActivity(), R.anim.popup_alpha_in));
        }
    }

    public boolean lockView() {
        RelativeLayout relativeLayout;
        this._used.size();
        return (this._activity == null || (relativeLayout = this._login) == null || relativeLayout.getVisibility() != 0) ? false : true;
    }

    public boolean isLocked() {
        RelativeLayout relativeLayout = this._login;
        return relativeLayout != null && relativeLayout.getVisibility() == 0;
    }

    public Class getMainClass() {
        return MainActivity.class;
    }

    public boolean checkLogin(boolean z) {
        boolean z2;
        boolean z3;
        boolean z4 = true;
        if (lockView()) {
            return true;
        }
        if (!UtilsField.bleMode()) {
            if (UtilsVar.payJump() > 0) {
                UtilsVar.setPayJump("0");
                UtilsField.setLogin(1);
                WXPayUtil.payRsp();
                z2 = true;
            } else {
                z2 = false;
            }
            int iLogin = UtilsField.login();
            if (iLogin < 0) {
                RelativeLayout relativeLayout = this._login;
                if (relativeLayout == null || relativeLayout.getVisibility() != 0) {
                    ControllerHelper.showLogin("LoginController");
                    z3 = true;
                    z4 = false;
                } else {
                    z3 = true;
                }
            } else if (UtilsField.uid().isEmpty()) {
                ControllerHelper.showLogin("LoginController");
                z3 = false;
            } else {
                if (iLogin == 0) {
                    if (UtilsField.config().get(DbUtil.touchid).equals("1")) {
                        ControllerHelper.showLogin("TouchID");
                    } else if (UtilsField.config().get(DbUtil.drawpwd).equals("1")) {
                        ControllerHelper.showLogin("DrawLock");
                    } else {
                        UtilsField.setLogin(1);
                    }
                } else {
                    UtilsField.setLogin(1);
                }
                z3 = true;
            }
            if (z4) {
                System.currentTimeMillis();
                UtilsVar.getLong("device.expquery");
                if (z2) {
                    SendAction.devExpireQry(null);
                }
                if (this._resume) {
                    this._resume = false;
                }
                PayUtils.checkExpire();
            }
            return z3;
        }
        if (UtilsField.login() == 0) {
            if (UtilsField.config().get(DbUtil.touchid).equals("1")) {
                ControllerHelper.showLogin("TouchID");
                return true;
            }
            if (UtilsField.config().get(DbUtil.drawpwd).equals("1")) {
                ControllerHelper.showLogin("DrawLock");
                return true;
            }
            UtilsField.setLogin(1);
            return true;
        }
        UtilsField.setLogin(1);
        return true;
    }

    public void checkShowLogin() {
        if (UtilsField.login() <= 0 && this._loaded) {
            checkLogin(false);
            if (UtilsApp.gsAppCfg().has("application.user.license")) {
                UtilsDialog.showLience();
            }
        }
    }

    @Override // android.view.ViewTreeObserver.OnGlobalLayoutListener
    public void onGlobalLayout() {
        if (this.mLayoutComplete) {
            onNavigationBarStatusChanged();
        }
    }

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        this._context = this;
        this._activity = this;
        this._savedInstanceState = bundle;
        if (Build.VERSION.SDK_INT >= 33) {
            registerReceiver(this.mHomeKeyEventReceiver, new IntentFilter("android.intent.action.CLOSE_SYSTEM_DIALOGS"), 2);
        } else {
            registerReceiver(this.mHomeKeyEventReceiver, new IntentFilter("android.intent.action.CLOSE_SYSTEM_DIALOGS"));
        }
        FrameLayout frameLayout = (FrameLayout) findViewById(android.R.id.content);
        frameLayout.post(new Runnable() { // from class: com.hyll.Controller.ConfigActivity.6
            @Override // java.lang.Runnable
            public void run() {
                ConfigActivity.this.mLayoutComplete = true;
                Log.e("lzhonGlobalLayout", "content 布局完成");
            }
        });
        frameLayout.getViewTreeObserver().addOnGlobalLayoutListener(this);
    }

    public void setDevQuery(int i) {
        this._updst = i;
        devQruery();
    }

    public void poststCheck() {
        if (this._hp2 == null) {
            this._hp2 = new Handler(Looper.getMainLooper());
            Runnable runnable = new Runnable() { // from class: com.hyll.Controller.ConfigActivity.7
                @Override // java.lang.Runnable
                public void run() {
                    ConfigActivity.this._activity.runOnUiThread(new Runnable() { // from class: com.hyll.Controller.ConfigActivity.7.1
                        @Override // java.lang.Runnable
                        public void run() {
                            ConfigActivity.this._hp2.postDelayed(ConfigActivity.this._hpr, 8000L);
                            if (UtilsField.login() <= 0 || UtilsField.background()) {
                                return;
                            }
                            ConfigActivity.this.devQruery();
                        }
                    });
                }
            };
            this._hpr = runnable;
            this._hp2.postDelayed(runnable, 10000L);
        }
    }

    public synchronized void devQruery() {
        if (UtilsField.uid().isEmpty()) {
            return;
        }
        long jCurrentTimeMillis = System.currentTimeMillis();
        if (jCurrentTimeMillis - this.tmdevqry < 2000) {
            return;
        }
        this.tmdevqry = jCurrentTimeMillis;
        SendAction.queryDevSt();
        if (UtilsVar.appSave().equals("1")) {
            SendAction.saveAppCfg();
        }
    }

    public void startDevQuery() {
        synchronized (this) {
            poststCheck();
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

    @Override // android.app.Activity, android.view.Window.Callback
    public void onWindowFocusChanged(boolean z) {
        super.onWindowFocusChanged(z);
        Log.e("UtilsApp.checkWnd ", "onWindowFocusChanged ConfigActivity  ");
        MyApplication.gsActive = z;
    }

    @Override // androidx.fragment.app.FragmentActivity, android.app.Activity
    protected void onResume() {
        super.onResume();
        this._forceground = true;
        if (_ctrls.size() > 0) {
            List<ConfigController> list = _ctrls;
            list.get(list.size() - 1).viewDidAppear();
        }
    }

    @Override // androidx.fragment.app.FragmentActivity, android.app.Activity
    protected void onPause() {
        super.onPause();
        this._forceground = false;
        stopDevQuery();
        if (_ctrls.size() > 0) {
            _ctrls.get(r0.size() - 1).viewDidDisappear();
        }
    }

    @Override // androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onDestroy() {
        super.onDestroy();
        try {
            unregisterReceiver(this.mHomeKeyEventReceiver);
        } catch (IllegalArgumentException unused) {
        }
        UtilsDialog.hideWaiting();
        ConfigController configController = this._mapctrl;
        if (configController != null) {
            configController.onDestroy();
        }
    }

    @Override // androidx.fragment.app.FragmentActivity, android.app.Activity, android.content.ComponentCallbacks
    public void onLowMemory() {
        super.onLowMemory();
    }

    @Override // androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onSaveInstanceState(Bundle bundle) {
        super.onSaveInstanceState(bundle);
        Log.i("lzhrestore", "onSaveInstanceState");
        MyApplication.getInstance().onSaveInstanceState(bundle);
        bundle.putInt("_iw", _width);
        bundle.putInt("_tabform_height2", _tabform_height2);
        bundle.putInt("_app_height", _app_height);
        bundle.putInt("_twidth", _twidth);
        bundle.putInt("_theight", _theight);
    }

    @Override // android.app.Activity
    protected void onRestoreInstanceState(Bundle bundle) {
        super.onRestoreInstanceState(bundle);
        Log.i("lzhrestore", "onRestoreInstanceState");
        MyApplication.getInstance().onRestoreInstanceState(bundle);
        _width = bundle.getInt("_iw");
        _tabform_height2 = bundle.getInt("_tabform_height2");
        _app_height = bundle.getInt("_app_height");
        _twidth = bundle.getInt("_twidth");
        _theight = bundle.getInt("_theight");
    }

    @Override // androidx.activity.ComponentActivity, android.app.Activity, android.content.ComponentCallbacks2
    public void onTrimMemory(int i) {
        super.onTrimMemory(i);
        if (i == 60 || i == 80) {
            finish();
        }
    }

    public void setCallView(IViewCreator iViewCreator) {
        this._callView = iViewCreator;
    }

    public void invCallView(String str) {
        IViewCreator iViewCreator = this._callView;
        if (iViewCreator != null) {
            iViewCreator.setField(str);
            this._callView = null;
        }
    }

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, android.app.Activity
    protected void onActivityResult(int i, int i2, Intent intent) {
        Uri data;
        super.onActivityResult(i, i2, intent);
        Log.e("lzhonActivityResult", "@Override");
        Bitmap bitmapDecodeStream = null;
        if (i != 256) {
            if (i != 4609) {
                switch (i) {
                    case 200:
                        break;
                    case REQUEST_PICK /* 201 */:
                        if (i2 == -1) {
                            gotoClipActivity(intent.getData(), 1, REQUEST_CROP_PHOTO);
                            break;
                        }
                        break;
                    case REQUEST_CROP_PHOTO /* 202 */:
                        if (i2 == -1 && (data = intent.getData()) != null) {
                            SendAvatar(FileUtil.getRealFilePathFromUri(getApplicationContext(), data));
                            break;
                        }
                        break;
                    default:
                        switch (i) {
                            case 300:
                                if (i2 == -1) {
                                    String str = UtilsApp.gsSwap().get("clip.name");
                                    if (str.indexOf("_bg") > 0) {
                                        try {
                                            FileInputStream fileInputStream = new FileInputStream(FileUtil.getRealFilePathFromUri(this, Uri.fromFile(_avatarPath)));
                                            bitmapDecodeStream = BitmapFactory.decodeStream(fileInputStream);
                                            fileInputStream.close();
                                        } catch (IOException unused) {
                                            Log.e("lzhAssetsUtil", str);
                                        }
                                        if (bitmapDecodeStream != null) {
                                            try {
                                                OutputStream outputStreamOpenOutputStream = getContentResolver().openOutputStream(Uri.fromFile(new File(getFilesDir(), "/" + str + ".png")));
                                                if (outputStreamOpenOutputStream != null) {
                                                    bitmapDecodeStream.compress(Bitmap.CompressFormat.PNG, 90, outputStreamOpenOutputStream);
                                                    MainActivity.setLocalImg();
                                                    break;
                                                }
                                            } catch (IOException unused2) {
                                                Log.e("lzhAssetsUtil", str);
                                                return;
                                            }
                                        }
                                    } else {
                                        gotoClipActivity(Uri.fromFile(_avatarPath), 1, REQUEST_CROP_PHOTO);
                                        break;
                                    }
                                }
                                break;
                            case REQUEST_IMG_PICK /* 301 */:
                                if (i2 == -1) {
                                    String str2 = UtilsApp.gsSwap().get("clip.name");
                                    try {
                                        FileInputStream fileInputStream2 = new FileInputStream(FileUtil.getRealFilePathFromUri(this, intent.getData()));
                                        bitmapDecodeStream = BitmapFactory.decodeStream(fileInputStream2);
                                        fileInputStream2.close();
                                    } catch (IOException unused3) {
                                        Log.e("lzhAssetsUtil", str2);
                                    }
                                    if (bitmapDecodeStream != null) {
                                        try {
                                            OutputStream outputStreamOpenOutputStream2 = getContentResolver().openOutputStream(Uri.fromFile(new File(getFilesDir(), "/" + str2 + ".png")));
                                            if (outputStreamOpenOutputStream2 != null) {
                                                bitmapDecodeStream.compress(Bitmap.CompressFormat.PNG, 100, outputStreamOpenOutputStream2);
                                                MainActivity.setLocalImg();
                                            }
                                        } catch (IOException unused4) {
                                            Log.e("lzhAssetsUtil", str2);
                                        }
                                    }
                                    Log.e("saveimgf", str2);
                                    break;
                                }
                                break;
                            case REQUEST_CROP_USR_PHOTO /* 302 */:
                                setLocalImg();
                                break;
                        }
                }
            }
            FormWebController formWebController = this._webctrl;
            if (formWebController != null) {
                formWebController.onActivityResultAboveL(i, i2, intent);
            }
            CreatorAbsWebview creatorAbsWebview = this._abswebview;
            if (creatorAbsWebview != null) {
                creatorAbsWebview.onActivityResultAboveL(i, i2, intent);
                return;
            }
            return;
        }
        if (i2 == -1) {
            Uri data2 = intent.getData();
            if (data2 != null) {
                FileSelectUtils.Call call = this._fileCall;
                if (call != null) {
                    call.onFileSelect(data2);
                }
            } else {
                this._fileCall.onFileSelect(null);
            }
        }
        if (i2 == -1) {
            gotoClipActivity(Uri.fromFile(_avatarPath), 1, REQUEST_CROP_PHOTO);
        }
    }

    public void SendAvatar(String str) throws IOException {
        try {
            File file = new File(str);
            FileInputStream fileInputStream = new FileInputStream(file);
            byte[] bArr = new byte[(int) file.length()];
            fileInputStream.read(bArr);
            fileInputStream.close();
            UtilsApp.gsSwap().set("context", Base64Encoder.encode(bArr));
            CmdHelper.callAction("actions.file.205201", -1, "");
            viewDidAppear();
        } catch (IOException e) {
            e.printStackTrace();
        } catch (Exception e2) {
            e2.printStackTrace();
        }
    }

    public void gotoClipActivity(Uri uri, int i, int i2) {
        if (uri == null) {
            return;
        }
        Intent intent = new Intent();
        intent.setClass(this, ClipImageActivity.class);
        intent.putExtra("type", i);
        intent.setData(uri);
        startActivityForResult(intent, i2);
    }

    public void showLoading2() {
        this._pop.setVisibility(0);
        AVLoadingIndicatorView aVLoadingIndicatorView = this._loading2;
        if (aVLoadingIndicatorView != null) {
            aVLoadingIndicatorView.hide();
            this._pop.removeView(this._loading2);
            this._loading2 = null;
        }
        AVLoadingIndicatorView aVLoadingIndicatorView2 = new AVLoadingIndicatorView(this._pop.getContext());
        this._loading2 = aVLoadingIndicatorView2;
        aVLoadingIndicatorView2.setIndicator("LineScaleIndicator");
        this._loading2.setIndicatorColor(DensityUtil.getRgb("26487B"));
        RelativeLayout.LayoutParams layoutParams = new RelativeLayout.LayoutParams(-1, -1);
        int i = _width / 2;
        int iAppheight = appheight() / 2;
        if (i > iAppheight) {
            i = iAppheight;
        }
        layoutParams.leftMargin = (_width - i) / 2;
        layoutParams.topMargin = (appheight() - i) / 2;
        layoutParams.width = i;
        layoutParams.height = i;
        this._pop.addView(this._loading2, layoutParams);
        this._loading2.show();
    }

    public void hideLoading2() {
        AVLoadingIndicatorView aVLoadingIndicatorView = this._loading2;
        if (aVLoadingIndicatorView != null) {
            aVLoadingIndicatorView.hide();
            this._pop.removeView(this._loading2);
            this._loading2 = null;
        }
        this._pop.setVisibility(8);
    }
}
