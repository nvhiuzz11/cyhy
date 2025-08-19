package com.hyll.Activity;

import android.content.Intent;
import android.database.ContentObserver;
import android.graphics.Rect;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.provider.Settings;
import android.util.Log;
import android.view.KeyEvent;
import android.webkit.JavascriptInterface;
import android.webkit.WebView;
import android.widget.RelativeLayout;
import com.hyll.Cmd.CmdHelper;
import com.hyll.Controller.ConfigActivity;
import com.hyll.Controller.ControllerHelper;
import com.hyll.Utils.FileSelectUtils;
import com.hyll.Utils.Lang;
import com.hyll.Utils.MyApplication;
import com.hyll.Utils.ScreenUtil;
import com.hyll.Utils.StatusBarUtils;
import com.hyll.Utils.TreeNode;
import com.hyll.Utils.UtilsApp;
import com.hyll.View.MyRelativeLayout;
import com.hyll.ViewCreator.IViewCreator;
import com.hyll.ViewCreator.ViewHelper;
import com.hyll.cyhy2.R;
import com.hyll.export.UtilsDialog;
import java.lang.reflect.InvocationTargetException;

/* loaded from: classes2.dex */
public class PushActivity extends ConfigActivity {
    private static final String DECODED_CONTENT_KEY = "codedContent";
    public static final int RESULT_FILE = 256;
    public static final int RESULT_OTHER = 512;
    public static FileSelectUtils.Call _fileCall;
    int _orvid;
    String _scontrol;
    String _slayout;
    String _swidget;
    public WebView _webview;
    public boolean _inited = false;
    int gsNavbar = 0;
    private ContentObserver mNavigationBarObserver = new ContentObserver(new Handler()) { // from class: com.hyll.Activity.PushActivity.1
        @Override // android.database.ContentObserver
        public void onChange(boolean z) {
            int i;
            String deviceInfo = ScreenUtil.getDeviceInfo();
            if (Build.VERSION.SDK_INT < 21) {
                i = Settings.System.getInt(PushActivity.this.getContentResolver(), deviceInfo, 0);
            } else {
                i = Settings.Global.getInt(PushActivity.this.getContentResolver(), deviceInfo, 0);
            }
            Log.e("aaa", "onChange: " + i);
            PushActivity.this.gsNavigationBarIsMin = i;
            PushActivity pushActivity = PushActivity.this;
            pushActivity.gsNavbar = ScreenUtil.getNavHeight(pushActivity);
            PushActivity pushActivity2 = PushActivity.this;
            pushActivity2.reinitSize(pushActivity2);
            PushActivity.this.onResize();
        }
    };
    boolean _resume = false;
    Handler hClose = new Handler(Looper.getMainLooper()) { // from class: com.hyll.Activity.PushActivity.6
        @Override // android.os.Handler
        public void handleMessage(Message message) {
            PushActivity.this.finish();
        }
    };

    @Override // com.hyll.Controller.ConfigActivity
    public int getIcon() {
        return R.drawable.loading;
    }

    @Override // com.hyll.Controller.ConfigActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onCreate(Bundle bundle) throws IllegalAccessException, NoSuchFieldException, NoSuchMethodException, ClassNotFoundException, SecurityException, IllegalArgumentException, InvocationTargetException {
        super.onCreate(bundle);
        if (MyApplication.appStatus == -1) {
            finish();
            return;
        }
        try {
            if (getRequestedOrientation() != 1) {
                setRequestedOrientation(1);
            }
        } catch (Exception unused) {
        }
        StatusBarUtils.transparencyBar(this);
        if (UtilsApp.gsAppCfg().get("application.window.statusbar").equals("light")) {
            StatusBarUtils.setLightStatusBar(this, true);
        }
        Intent intent = getIntent();
        this._swidget = intent.getStringExtra("widget");
        this._slayout = intent.getStringExtra("layout");
        this._scontrol = intent.getStringExtra("controller");
        this._orvid = intent.getIntExtra("orivid", 0);
        String str = this._slayout;
        if (str == null || str.isEmpty()) {
            this._slayout = UtilsApp.gsAppCfg().get(this._swidget + ".layout");
        }
        ControllerHelper.showActivity(this);
    }

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, android.app.Activity
    protected void onNewIntent(Intent intent) throws IllegalAccessException, NoSuchFieldException, NoSuchMethodException, ClassNotFoundException, SecurityException, IllegalArgumentException, InvocationTargetException {
        super.onNewIntent(intent);
        setIntent(intent);
        if (MyApplication.appStatus == -1) {
            finish();
            return;
        }
        try {
            if (getRequestedOrientation() != 1) {
                setRequestedOrientation(1);
            }
        } catch (Exception unused) {
        }
        StatusBarUtils.transparencyBar(this);
        if (UtilsApp.gsAppCfg().get("application.window.statusbar").equals("light")) {
            StatusBarUtils.setLightStatusBar(this, true);
        }
        Intent intent2 = getIntent();
        this._swidget = intent2.getStringExtra("widget");
        this._slayout = intent2.getStringExtra("layout");
        this._scontrol = intent2.getStringExtra("controller");
        this._orvid = intent2.getIntExtra("orivid", 0);
        String str = this._slayout;
        if (str == null || str.isEmpty()) {
            this._slayout = UtilsApp.gsAppCfg().get(this._swidget + ".layout");
        }
        ControllerHelper.showActivity(this);
    }

    @Override // com.hyll.Controller.ConfigActivity
    public void onResize() {
        if (this._ctrl == null || this._main == null) {
            return;
        }
        new RelativeLayout.LayoutParams(-1, -1);
        RelativeLayout.LayoutParams layoutParams = new RelativeLayout.LayoutParams(-1, -1);
        layoutParams.leftMargin = 0;
        layoutParams.topMargin = 0;
        layoutParams.width = MainActivity._width;
        layoutParams.height = MainActivity._screen_height;
        this._login.setLayoutParams(layoutParams);
        this._pop.setLayoutParams(layoutParams);
        RelativeLayout.LayoutParams layoutParams2 = new RelativeLayout.LayoutParams(-1, -1);
        layoutParams2.leftMargin = 0;
        layoutParams2.topMargin = 0;
        layoutParams2.width = MainActivity._width;
        layoutParams2.height = MainActivity._screen_height;
        this._main.setLayoutParams(layoutParams2);
        this._ctrl.setLayoutParams(layoutParams2);
        this._ctrl.onResize();
    }

    private void initMain() {
        setContentView(R.layout.fragment_push);
        findView();
        init();
        initView();
        this._loaded = true;
    }

    private void findView() {
        this._root = (RelativeLayout) findViewById(R.id.root);
        this._main = (RelativeLayout) findViewById(R.id.main);
        this._login = (RelativeLayout) findViewById(R.id.login);
        this._pop = (RelativeLayout) findViewById(R.id.pop);
        this._tips = (MyRelativeLayout) findViewById(R.id.tips);
        this._map = findViewById(R.id.map);
        this._push = (MyRelativeLayout) findViewById(R.id.pushctl0);
        this._root.setBackgroundColor(getResources().getColor(R.color.white));
    }

    private void init() {
        this._login.setVisibility(8);
        this._pop.setVisibility(8);
        this._tips.setVisibility(8);
        this._main.setVisibility(0);
        this._tips.setClickable(true);
        TreeNode treeNodeNode = UtilsApp.gsAppCfg().node("widget.root.tips");
        Rect rect = new Rect();
        rect.left = 0;
        rect.top = 0;
        rect.right = _width;
        rect.bottom = 300;
        this._tips._iw = _width;
        if (treeNodeNode.getInt("width") > 0) {
            this._tips._sx = _width / treeNodeNode.getInt("width");
        } else {
            this._tips._sx = 1.0f;
        }
        this._tips._ih = (int) (this._tips._sx * treeNodeNode.getInt("height"));
        this._tips._sy = 1.0f;
        this._tips._vw = treeNodeNode.getInt("width");
        this._tips._vh = treeNodeNode.getInt("height");
        this._tvid = ViewHelper.create(this._widget, treeNodeNode, this._tips, rect);
        RelativeLayout.LayoutParams layoutParams = new RelativeLayout.LayoutParams(-1, -1);
        layoutParams.leftMargin = 0;
        layoutParams.width = ConfigActivity._width;
        layoutParams.topMargin = ConfigActivity._sttop;
        layoutParams.height = this._tips._ih;
        this._tips.setLayoutParams(layoutParams);
        this._tips.setOnClickListener(this.tipsClick);
        this._inited = true;
        this._ctrl = ControllerHelper.createControler(this._scontrol, this._swidget, this);
        if (this._ctrl != null) {
            this._main.addView(this._ctrl);
            this._ctrl._activity = this;
            this._ctrl.setOriVid(this._orvid);
            this._ctrl.viewDidAppear();
        }
    }

    @Override // com.hyll.Controller.ConfigActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    protected void onResume() {
        super.onResume();
        Log.i("lzhMainActivity", "onResume");
        UtilsDialog.hideWaiting();
        ControllerHelper.checkTop(this);
        if (!this._loaded) {
            initMain();
        }
        CmdHelper.restartCheck();
        if (this._inited && this._root != null) {
            this._resume = true;
            checkLogin(true);
        }
        if (this._ctrl != null) {
            this._ctrl.viewDidAppear();
            this._ctrl.onResume();
        }
        if (this._updst != 0) {
            setDevQuery(this._updst);
            startDevQuery();
        }
    }

    @Override // com.hyll.Controller.ConfigActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    protected void onPause() {
        super.onPause();
        if (this._ctrl != null) {
            this._ctrl.viewDidDisappear();
            this._ctrl.onPause();
        }
        try {
            ConfigActivity._mainAct._leaftime = System.currentTimeMillis();
        } catch (NullPointerException unused) {
        }
        if (this._updst != 0) {
            stopDevQuery();
        }
    }

    @Override // android.app.Activity, android.view.KeyEvent.Callback
    public boolean onKeyDown(int i, KeyEvent keyEvent) {
        if (this._pop != null && this._pop.getVisibility() == 0) {
            removeWidget();
            return true;
        }
        if (i == 4) {
            if (this._mapctrl != null) {
                if (!this._mapctrl.popController()) {
                    finish();
                }
            } else if (this._ctrl != null && !this._ctrl.popController()) {
                finish();
            }
            return true;
        }
        return super.onKeyDown(i, keyEvent);
    }

    @Override // com.hyll.Controller.ConfigActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onDestroy() {
        super.onDestroy();
        if (this._mapctrl != null) {
            this._mapctrl.onDestroy();
        }
        hideDialog();
        if (this._ctrl != null) {
            ControllerHelper.unregUpdate(this._ctrl);
            ControllerHelper.unregNotify(this._ctrl);
        }
        ControllerHelper.finishActivity(this);
    }

    @Override // com.hyll.Controller.ConfigActivity
    public void setCallView(IViewCreator iViewCreator) {
        this._callView = iViewCreator;
    }

    @Override // com.hyll.Controller.ConfigActivity
    public void invCallView(String str) {
        if (this._callView != null) {
            this._callView.setField(str);
            this._callView = null;
        }
    }

    @Override // com.hyll.Controller.ConfigActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, android.app.Activity
    protected void onActivityResult(int i, int i2, Intent intent) {
        super.onActivityResult(i, i2, intent);
        Log.e("lzhonActivityResult", "@Override");
        if (i == 256 && i2 == -1) {
            Uri data = intent.getData();
            if (data != null) {
                FileSelectUtils.Call call = _fileCall;
                if (call != null) {
                    call.onFileSelect(data);
                    return;
                }
                return;
            }
            _fileCall.onFileSelect(null);
        }
    }

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, android.app.Activity
    public void onRequestPermissionsResult(int i, String[] strArr, int[] iArr) {
        if (Build.VERSION.SDK_INT >= 21) {
            super.onRequestPermissionsResult(i, strArr, iArr);
        }
    }

    @JavascriptInterface
    public void actionFromJsScanCode() {
        runOnUiThread(new Runnable() { // from class: com.hyll.Activity.PushActivity.2
            @Override // java.lang.Runnable
            public void run() {
            }
        });
    }

    @JavascriptInterface
    public void actionFromJsShowLoading() {
        runOnUiThread(new Runnable() { // from class: com.hyll.Activity.PushActivity.3
            @Override // java.lang.Runnable
            public void run() {
                UtilsDialog.showWaiting();
            }
        });
    }

    @JavascriptInterface
    public void actionFromJsHideLoading() {
        runOnUiThread(new Runnable() { // from class: com.hyll.Activity.PushActivity.4
            @Override // java.lang.Runnable
            public void run() {
                UtilsDialog.hideWaiting();
            }
        });
    }

    @JavascriptInterface
    public void actionFromJsCloseWnd() {
        runOnUiThread(new Runnable() { // from class: com.hyll.Activity.PushActivity.5
            @Override // java.lang.Runnable
            public void run() {
                PushActivity.this.finish();
            }
        });
    }

    @JavascriptInterface
    public void actionFromJsCloseWnd(final String str, final String str2) {
        runOnUiThread(new Runnable() { // from class: com.hyll.Activity.PushActivity.7
            @Override // java.lang.Runnable
            public void run() {
                UtilsDialog.showAlert(str, str2, Lang.get("lang.common.keys.ok"), PushActivity.this.hClose);
            }
        });
    }

    @JavascriptInterface
    public void actionFromJsGetSwap(final String str) {
        runOnUiThread(new Runnable() { // from class: com.hyll.Activity.PushActivity.8
            @Override // java.lang.Runnable
            public void run() {
                if (PushActivity.this._webview != null) {
                    if (str.equals("llat")) {
                        PushActivity.this._webview.loadUrl("javascript:setSwap('" + str + "','" + UtilsApp.gsRuntime().get("location.phlat") + "')");
                    } else if (str.equals("llng")) {
                        PushActivity.this._webview.loadUrl("javascript:setSwap('" + str + "','" + UtilsApp.gsRuntime().get("location.phlng") + "')");
                    } else {
                        PushActivity.this._webview.loadUrl("javascript:setSwap('" + str + "','" + UtilsApp.gsSwap().get(str) + "')");
                    }
                }
            }
        });
    }

    @Override // com.hyll.Controller.ConfigActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onSaveInstanceState(Bundle bundle) {
        super.onSaveInstanceState(bundle);
        bundle.putString("_swidget", this._swidget);
        bundle.putString("_slayout", this._slayout);
        bundle.putString("_scontrol", this._scontrol);
    }

    @Override // com.hyll.Controller.ConfigActivity, android.app.Activity
    protected void onRestoreInstanceState(Bundle bundle) {
        super.onRestoreInstanceState(bundle);
        this._swidget = bundle.getString("_swidget");
        this._slayout = bundle.getString("_slayout");
        this._scontrol = bundle.getString("_scontrol");
    }
}
