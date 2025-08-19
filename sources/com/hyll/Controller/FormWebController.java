package com.hyll.Controller;

import android.content.ClipData;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.util.Log;
import android.view.View;
import android.webkit.JavascriptInterface;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;
import com.alipay.sdk.m.l.c;
import com.alipay.sdk.m.u.i;
import com.allure.thirdlogin.PlatformType;
import com.allure.thirdlogin.share_media.ShareWebMedia;
import com.amap.api.maps.AMap;
import com.hyll.Activity.MainActivity;
import com.hyll.Cmd.ActionThirdWexin;
import com.hyll.Cmd.CmdHelper;
import com.hyll.Cmd.CmdRequest;
import com.hyll.Utils.Distribute;
import com.hyll.Utils.Lang;
import com.hyll.Utils.MyApplication;
import com.hyll.Utils.TreeJson;
import com.hyll.Utils.TreeNode;
import com.hyll.Utils.UrlUtil;
import com.hyll.Utils.Utils;
import com.hyll.Utils.UtilsApp;
import com.hyll.Utils.UtilsField;
import com.hyll.Utils.WebUtils;
import com.hyll.ViewCreator.ViewHelper;
import com.hyll.ble.BLESend;
import com.hyll.export.UtilsDialog;
import com.hyll.map.IMap;
import com.lzy.okgo.utils.HttpUtils;
import com.zhy.http.okhttp.OkHttpUtils;
import com.zhy.http.okhttp.callback.StringCallback;
import okhttp3.Call;
import okhttp3.Response;
import org.json.JSONException;
import org.json.JSONObject;

/* loaded from: classes2.dex */
public class FormWebController extends ConfigController {
    public static final int FshouldOverrideUrlLoadingILECHOOSER_RESULTCODE = 7936;
    protected View _baseView;
    protected int _local;
    protected String _luid;
    protected boolean _setbg;
    protected int _showView;
    protected String _url;
    protected WebView _webview;
    private Uri imageUri;
    String lsUrl;
    private ValueCallback<Uri[]> mUploadCallbackAboveL;
    private ValueCallback<Uri> mUploadMessage;
    private ValueCallback<Uri[]> uploadMessageAboveL;

    protected void showWeb() {
    }

    public FormWebController(Context context) {
        super(context);
        this._setbg = false;
        this._showView = 0;
        this._luid = "";
        this._url = "";
        this._local = 0;
        this.lsUrl = "";
        this._context = context;
    }

    @Override // com.hyll.Controller.ConfigController
    public String getName() {
        return getClass().getSimpleName();
    }

    public void onActivityResultAboveL(int i, int i2, Intent intent) {
        Uri[] uriArr;
        if (i != 4609 || this.uploadMessageAboveL == null) {
            return;
        }
        if (i2 != -1 || intent == null) {
            uriArr = null;
        } else {
            String dataString = intent.getDataString();
            ClipData clipData = intent.getClipData();
            if (clipData != null) {
                uriArr = new Uri[clipData.getItemCount()];
                for (int i3 = 0; i3 < clipData.getItemCount(); i3++) {
                    uriArr[i3] = clipData.getItemAt(i3).getUri();
                }
            } else {
                uriArr = null;
            }
            if (dataString != null) {
                uriArr = new Uri[]{Uri.parse(dataString)};
            }
        }
        this.uploadMessageAboveL.onReceiveValue(uriArr);
        this.uploadMessageAboveL = null;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void openImageChooserActivity() {
        Intent intent = new Intent("android.intent.action.GET_CONTENT");
        intent.addCategory("android.intent.category.OPENABLE");
        intent.setType("image/*");
        MainActivity.topActivity()._webctrl = this;
        MainActivity.topActivity().startActivityForResult(Intent.createChooser(intent, "Image Chooser"), ConfigActivity.FILE_CHOOSER_RESULT_CODE);
    }

    @Override // com.hyll.Controller.ConfigController
    public void viewDidLoad() {
        findView();
        checkView();
        initTitleView();
        setBackground(c.c);
    }

    protected void initTitleView() {
        this._titleView.setBtnLeftOnclickListener(new View.OnClickListener() { // from class: com.hyll.Controller.FormWebController.1
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                if (FormWebController.this._webview.canGoBack()) {
                    FormWebController.this._webview.goBack();
                } else {
                    FormWebController.this.getTitle();
                    ControllerHelper.popControler(FormWebController.this, true);
                }
            }
        });
        this._titleView.setBtnRightOnclickListener(new View.OnClickListener() { // from class: com.hyll.Controller.FormWebController.2
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                FormWebController.this.lsUrl = "";
                FormWebController.this.checkWeb();
            }
        });
        if (this._vcfg.get(AMap.LOCAL).isEmpty()) {
            return;
        }
        this._local = 1;
        this._titleView.setRightImage("images/icon_reload.png", "images/icon_reload_sel.png");
    }

    @Override // com.hyll.Controller.ConfigController
    public void viewDidAppear() {
        super.viewDidAppear();
        ConfigActivity.topActivity()._webctrl = this;
        showView();
        checkWeb();
    }

    @Override // com.hyll.Controller.ConfigController
    public boolean popController() {
        if (!this._webview.canGoBack()) {
            return false;
        }
        this._webview.goBack();
        return true;
    }

    @Override // com.hyll.Controller.ConfigController
    public void viewDidDisappear() {
        super.viewDidDisappear();
    }

    protected void showView() {
        if (this._vid == -1) {
            this._showView = 1;
            return;
        }
        if (this._cfg != null) {
            String str = this._cfg.get("didAppear");
            if (!str.isEmpty()) {
                CmdHelper.ctrlAction(this._widget, str, this._vid, this._trans);
            }
            checkWeb();
        }
        ConfigActivity.topActivity()._webview = this._webview;
    }

    protected void checkView() {
        if (this._vcfg == null) {
            return;
        }
        int iMainTabHeight = this._cfg.get("type").equals("tabitem") ? (int) UtilsField.mainTabHeight(getContext(), null) : 0;
        if (loadView(iMainTabHeight) != 0) {
            return;
        }
        if (!this._vcfg.get(AMap.LOCAL).isEmpty()) {
            this._local = 1;
        }
        this._webview = new WebView(getContext());
        if (this._cfg.get("type").equals("tabitem")) {
            if (this._vcfg.get("fullstate").equals("1")) {
                this.playout.topMargin = 0;
                this.playout.height -= iMainTabHeight;
                addView(this._webview, this.playout);
            } else if (this._vcfg.get("full").equals("1")) {
                this.playout.topMargin = MainActivity._sttop;
                this.playout.height = (this.playout.height - iMainTabHeight) - MainActivity._sttop;
                addView(this._webview, this.playout);
            } else {
                this.playout.topMargin = this._titleView._ih + MainActivity._sttop;
                this.playout.height = ((this.playout.height - iMainTabHeight) - this._titleView._ih) - MainActivity._sttop;
                addView(this._webview, this.playout);
            }
        } else {
            removeView(this._layout);
            removeView(this._titleView);
            addView(this._webview, this.playout);
            addView(this._titleView);
        }
        this._webview.setWebViewClient(new WebViewClient() { // from class: com.hyll.Controller.FormWebController.3
            @Override // android.webkit.WebViewClient
            public boolean shouldOverrideUrlLoading(WebView webView, WebResourceRequest webResourceRequest) {
                if (Build.VERSION.SDK_INT < 21) {
                    return false;
                }
                return shouldOverrideUrlLoading(webView, webResourceRequest.getUrl().toString());
            }

            @Override // android.webkit.WebViewClient
            public boolean shouldOverrideUrlLoading(WebView webView, String str) {
                String strSubstring;
                Log.e("url=", str);
                if (str.startsWith("weixin://") || str.contains("alipays://platformapi")) {
                    FormWebController.this._webview.goBack();
                    try {
                        Intent intent = new Intent();
                        intent.setAction("android.intent.action.VIEW");
                        intent.setData(Uri.parse(str));
                        ConfigActivity.topActivity().startActivity(intent);
                    } catch (Exception unused) {
                        Toast.makeText(ConfigActivity.topActivity(), "未安装相应的客户端", 1).show();
                    }
                    return true;
                }
                if (str.startsWith("wxshare://") && str.length() > 10) {
                    String[] strArrSplit = str.substring(10).split(i.b);
                    if (strArrSplit.length == 3) {
                        String str2 = strArrSplit[0];
                        String str3 = strArrSplit[1];
                        String str4 = strArrSplit[2];
                        ShareWebMedia shareWebMedia = new ShareWebMedia();
                        shareWebMedia.setTitle(str2);
                        shareWebMedia.setDescription(str3);
                        shareWebMedia.setWebPageUrl(str4);
                        shareWebMedia.setThumb(ActionThirdWexin.readBitMap(MyApplication.getInstance().getApplicationContext(), ConfigActivity.topActivity().getIcon()));
                        MyApplication.getInstance().getSocialApi().doShare(ConfigActivity.topActivity(), PlatformType.WEIXIN, shareWebMedia, new ActionThirdWexin.MyShareListener());
                        return true;
                    }
                    if (strArrSplit.length == 2) {
                        String str5 = strArrSplit[0];
                        String str6 = strArrSplit[1];
                        ShareWebMedia shareWebMedia2 = new ShareWebMedia();
                        shareWebMedia2.setTitle(str5);
                        shareWebMedia2.setDescription(str5);
                        shareWebMedia2.setWebPageUrl(str6);
                        shareWebMedia2.setThumb(ActionThirdWexin.readBitMap(MyApplication.getInstance().getApplicationContext(), ConfigActivity.topActivity().getIcon()));
                        MyApplication.getInstance().getSocialApi().doShare(ConfigActivity.topActivity(), PlatformType.WEIXIN, shareWebMedia2, new ActionThirdWexin.MyShareListener());
                        return true;
                    }
                } else {
                    if (str.startsWith("androidamap://route")) {
                        if (IMap.isOPen(ConfigActivity.topActivity())) {
                            UrlUtil.UrlEntity urlEntity = UrlUtil.parse(str);
                            if (urlEntity.params != null) {
                                TreeNode treeNodeGsSwap = UtilsApp.gsSwap();
                                String str7 = urlEntity.params.get("slat");
                                String str8 = urlEntity.params.get("slon");
                                String str9 = urlEntity.params.get("dlat");
                                String str10 = urlEntity.params.get("dlon");
                                treeNodeGsSwap.set("navi.mode", "1");
                                treeNodeGsSwap.set("navi.start.lat", str7);
                                treeNodeGsSwap.set("navi.start.lng", str8);
                                treeNodeGsSwap.set("navi.target.lat", str9);
                                treeNodeGsSwap.set("navi.target.lng", str10);
                            }
                        } else {
                            IMap.showMissingPermissionDialog();
                        }
                        return true;
                    }
                    if (str.contains("app9vcom")) {
                        TreeNode treeNodeNode = UtilsApp.gsSwap().node("h5sale");
                        if (str.contains("SetWxpayInfo")) {
                            strSubstring = str.substring(27);
                            treeNodeNode.set("pay_chnl", "wxp");
                        } else {
                            if (str.contains("SetAli")) {
                                strSubstring = str.substring(28);
                                treeNodeNode.set("pay_chnl", "alip");
                            }
                            return true;
                        }
                        String[] strArrSplit2 = strSubstring.split("\\[,\\]");
                        if (strArrSplit2.length >= 6) {
                            treeNodeNode.set("uuid", "paydh5" + Distribute.distribute());
                            treeNodeNode.set("name", strArrSplit2[0]);
                            treeNodeNode.set("pdesc", strArrSplit2[1]);
                            treeNodeNode.set("amt", strArrSplit2[3]);
                            treeNodeNode.set("sys_ssn", strArrSplit2[4]);
                            treeNodeNode.set("uniacid", strArrSplit2[5]);
                            CmdHelper.viewAction(FormWebController.this._vid, FormWebController.this._widget, FormWebController.this._vcfg, null, FormWebController.this._trans);
                        }
                        return true;
                    }
                    if (str.startsWith("http://ditu.amap.com") || str.startsWith("https://ditu.amap.com")) {
                        return true;
                    }
                }
                return super.shouldOverrideUrlLoading(webView, str);
            }
        });
        this._webview.setWebChromeClient(new WebChromeClient() { // from class: com.hyll.Controller.FormWebController.4
            @Override // android.webkit.WebChromeClient
            public boolean onShowFileChooser(WebView webView, ValueCallback<Uri[]> valueCallback, WebChromeClient.FileChooserParams fileChooserParams) {
                FormWebController.this.uploadMessageAboveL = valueCallback;
                FormWebController.this.openImageChooserActivity();
                return true;
            }
        });
        WebSettings settings = this._webview.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setCacheMode(2);
        settings.setDomStorageEnabled(true);
        settings.setDefaultTextEncodingName("utf-8");
        settings.setLoadsImagesAutomatically(true);
        settings.setJavaScriptCanOpenWindowsAutomatically(false);
        settings.setGeolocationEnabled(true);
        this._webview.clearCache(true);
        if (!this._vcfg.get("userAgent").isEmpty()) {
            if (this._vcfg.get("userAgent").equals("CK 2.0")) {
                settings.setUserAgentString("zxy CK 2.0 (iPhone; CPU iPhone OS 11_4 like Mac OS X) AppleWebKit/605.1.15 (KHTML, like Gecko) Mobile/15F79");
            } else {
                settings.setUserAgentString(this._vcfg.get("userAgent"));
            }
        }
        showWeb();
        this._vid = 99999999;
    }

    /* JADX WARN: Removed duplicated region for block: B:45:0x0372  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    protected void checkWeb() {
        /*
            Method dump skipped, instructions count: 925
            To view this dump change 'Code comments level' option to 'DEBUG'
        */
        throw new UnsupportedOperationException("Method not decompiled: com.hyll.Controller.FormWebController.checkWeb():void");
    }

    protected void initToken(final String str) {
        this._url = this._vcfg.get("token") + UtilsField.lphone();
        OkHttpUtils.get().url(this._url).build().execute(new StringCallback() { // from class: com.hyll.Controller.FormWebController.5
            @Override // com.zhy.http.okhttp.callback.Callback
            public void onError(Call call, Response response, Exception exc, int i) {
                new Handler().postDelayed(new Runnable() { // from class: com.hyll.Controller.FormWebController.5.1
                    @Override // java.lang.Runnable
                    public void run() {
                        if (str.equals(UtilsField.uid())) {
                            FormWebController.this.initToken(str);
                        }
                    }
                }, 2000L);
            }

            @Override // com.zhy.http.okhttp.callback.Callback
            public void onResponse(String str2, int i) {
                if (str2.contains("html")) {
                    FormWebController.this._webview.loadUrl(FormWebController.this._url);
                    return;
                }
                try {
                    String strOptString = new JSONObject(str2).getJSONObject("data").optString("token");
                    FormWebController formWebController = FormWebController.this;
                    formWebController._url = String.format(formWebController._vcfg.get("url"), strOptString, UtilsField.lphone());
                } catch (JSONException e) {
                    e.printStackTrace();
                    new Handler().postDelayed(new Runnable() { // from class: com.hyll.Controller.FormWebController.5.2
                        @Override // java.lang.Runnable
                        public void run() {
                            if (str.equals(UtilsField.uid())) {
                                FormWebController.this.initToken(str);
                            }
                        }
                    }, 2000L);
                }
            }
        });
    }

    protected void release() {
        if (this._vid != -1) {
            return;
        }
        this._webview.removeAllViews();
        ViewHelper.release(this._vid);
        this._vid = -1;
    }

    public static String getDataColumn(Context context, Uri uri, String str, String[] strArr) throws Throwable {
        Cursor cursor = null;
        try {
            Cursor cursorQuery = context.getContentResolver().query(uri, new String[]{"_data"}, str, strArr, null);
            if (cursorQuery != null) {
                try {
                    if (cursorQuery.moveToFirst()) {
                        String string = cursorQuery.getString(cursorQuery.getColumnIndexOrThrow("_data"));
                        if (cursorQuery != null) {
                            cursorQuery.close();
                        }
                        return string;
                    }
                } catch (Throwable th) {
                    th = th;
                    cursor = cursorQuery;
                    if (cursor != null) {
                        cursor.close();
                    }
                    throw th;
                }
            }
            if (cursorQuery != null) {
                cursorQuery.close();
            }
            return null;
        } catch (Throwable th2) {
            th = th2;
        }
    }

    public static boolean isExternalStorageDocument(Uri uri) {
        return "com.android.externalstorage.documents".equals(uri.getAuthority());
    }

    public static boolean isDownloadsDocument(Uri uri) {
        return "com.android.providers.downloads.documents".equals(uri.getAuthority());
    }

    public static boolean isMediaDocument(Uri uri) {
        return "com.android.providers.media.documents".equals(uri.getAuthority());
    }

    class JSInterface {
        private String _fail;
        private String _suc;
        private String _trsq;
        Handler hClose = new Handler(Looper.getMainLooper()) { // from class: com.hyll.Controller.FormWebController.JSInterface.5
            @Override // android.os.Handler
            public void handleMessage(Message message) {
                MainActivity.topActivity().popController(true);
            }
        };
        private int _bleseq = 0;
        Handler hBt = new Handler(Looper.getMainLooper()) { // from class: com.hyll.Controller.FormWebController.JSInterface.8
            @Override // android.os.Handler
            public void handleMessage(Message message) {
                String str = message.obj != null ? (String) message.obj : "";
                FormWebController.this._webview.loadUrl(message.what < 0 ? "javascript:" + JSInterface.this._fail + "('" + JSInterface.this._trsq + "','" + str + "')" : "javascript:" + JSInterface.this._suc + "('" + JSInterface.this._trsq + "','" + str + "')");
            }
        };
        String _jscallback = "";
        Handler blecb = new Handler(Looper.getMainLooper()) { // from class: com.hyll.Controller.FormWebController.JSInterface.9
            @Override // android.os.Handler
            public void handleMessage(Message message) {
                FormWebController.this._webview.loadUrl("javascript:" + JSInterface.this._jscallback);
            }
        };

        @JavascriptInterface
        public void onCommand(String str) {
        }

        JSInterface() {
        }

        @JavascriptInterface
        public String saveImage(String str) {
            WebUtils.url2bitmap(str);
            return str;
        }

        @JavascriptInterface
        public void scanCode() {
            HttpUtils.runOnUiThread(new Runnable() { // from class: com.hyll.Controller.FormWebController.JSInterface.1
                @Override // java.lang.Runnable
                public void run() {
                }
            });
        }

        @JavascriptInterface
        public void showLoading() {
            HttpUtils.runOnUiThread(new Runnable() { // from class: com.hyll.Controller.FormWebController.JSInterface.2
                @Override // java.lang.Runnable
                public void run() {
                    UtilsDialog.showWaiting();
                }
            });
        }

        @JavascriptInterface
        public void hideLoading() {
            HttpUtils.runOnUiThread(new Runnable() { // from class: com.hyll.Controller.FormWebController.JSInterface.3
                @Override // java.lang.Runnable
                public void run() {
                    UtilsDialog.hideWaiting();
                }
            });
        }

        @JavascriptInterface
        public void wecharShare(final String str, final String str2, final String str3) {
            HttpUtils.runOnUiThread(new Runnable() { // from class: com.hyll.Controller.FormWebController.JSInterface.4
                @Override // java.lang.Runnable
                public void run() {
                    ShareWebMedia shareWebMedia = new ShareWebMedia();
                    shareWebMedia.setTitle(str);
                    shareWebMedia.setDescription(str2);
                    shareWebMedia.setWebPageUrl(str3);
                    shareWebMedia.setThumb(Utils.readBitMap(MyApplication.getInstance(), ConfigActivity.topActivity().getIcon()));
                    MyApplication.getInstance().getSocialApi().doShare(ConfigActivity.topActivity(), PlatformType.WEIXIN, shareWebMedia, new ActionThirdWexin.MyShareListener());
                }
            });
        }

        @JavascriptInterface
        public void popWnd() {
            HttpUtils.runOnUiThread(new Runnable() { // from class: com.hyll.Controller.FormWebController.JSInterface.6
                @Override // java.lang.Runnable
                public void run() {
                    MainActivity.topActivity().popController(true);
                }
            });
        }

        @JavascriptInterface
        public void popWndAlert(final String str, final String str2) {
            HttpUtils.runOnUiThread(new Runnable() { // from class: com.hyll.Controller.FormWebController.JSInterface.7
                @Override // java.lang.Runnable
                public void run() {
                    UtilsDialog.showAlert(str, str2, Lang.get("lang.common.keys.ok"), JSInterface.this.hClose);
                }
            });
        }

        @JavascriptInterface
        public String getSwap(String str) {
            if (str.equals("llat")) {
                return UtilsApp.gsRuntime().get("location.phlat");
            }
            if (str.equals("llng")) {
                return UtilsApp.gsRuntime().get("location.phlng");
            }
            return UtilsApp.gsSwap().get(str);
        }

        @JavascriptInterface
        public void sendBle(String str, String str2, String str3, String str4, String str5) {
            CmdRequest cmdRequest = new CmdRequest();
            cmdRequest._keys = new TreeNode();
            cmdRequest._hb = this.hBt;
            int i = this._bleseq + 1;
            this._bleseq = i;
            cmdRequest._ret = i;
            this._suc = str4;
            this._fail = str5;
            this._trsq = str3;
            cmdRequest._trcd = str;
            if (TreeJson.parse(cmdRequest._keys, str2)) {
                cmdRequest._timeout = 5000;
                cmdRequest._expire = System.currentTimeMillis() + cmdRequest._timeout;
                cmdRequest._mode = 2;
                cmdRequest._slot = -1;
                cmdRequest._keys = cmdRequest._keys.node("body");
                BLESend.sendCmd(cmdRequest);
                return;
            }
            FormWebController.this._webview.loadUrl("javascript:" + this._fail + "('')");
        }

        @JavascriptInterface
        public String btol() {
            TreeNode treeNodeCurdev = UtilsField.curdev();
            return (treeNodeCurdev == null || treeNodeCurdev.get("btol").isEmpty()) ? "0" : treeNodeCurdev.get("btol");
        }

        @JavascriptInterface
        public void bleSend(String str, String str2, String str3) throws JSONException {
            CmdRequest cmdRequest = new CmdRequest();
            cmdRequest._hbs = this.blecb;
            cmdRequest._trcd = str;
            cmdRequest._keys = new TreeNode();
            TreeJson.parse(cmdRequest._keys, str2);
            BLESend.sendCmd(cmdRequest);
            this._jscallback = str3;
        }
    }
}
