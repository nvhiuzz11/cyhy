package com.allure.thirdpay.weixin;

import android.app.Activity;
import android.content.Context;
import android.widget.Toast;
import com.hyll.Activity.MainActivity;
import com.hyll.Utils.MyApplication;
import com.hyll.Utils.UtilsApp;
import com.hyll.export.UtilsDialog;
import com.tencent.mm.opensdk.modelpay.PayReq;
import com.tencent.mm.opensdk.openapi.IWXAPI;
import com.tencent.mm.opensdk.openapi.WXAPIFactory;

/* loaded from: classes.dex */
public class WXPay {
    public static final int ERROR_PAY = 3;
    public static final int ERROR_PAY_PARAM = 2;
    public static final int NO_OR_LOW_WX = 1;
    private static WXPay mWXPay;
    private String _wxid = "";
    private WXPayResultCallBack mCallback;
    private IWXAPI mWXApi;

    public interface WXPayResultCallBack {
        void onCancel();

        void onError(int i);

        void onSuccess();
    }

    public WXPay(Activity activity, String str) {
        IWXAPI iwxapiCreateWXAPI = WXAPIFactory.createWXAPI(activity, null);
        this.mWXApi = iwxapiCreateWXAPI;
        iwxapiCreateWXAPI.registerApp(str);
    }

    public void reinitWx(Context context, String str) {
        try {
            IWXAPI iwxapiCreateWXAPI = WXAPIFactory.createWXAPI(context, null);
            this.mWXApi = iwxapiCreateWXAPI;
            iwxapiCreateWXAPI.registerApp(str);
            this._wxid = str;
        } catch (Exception unused) {
            UtilsDialog.showAlert("错误", "初始化微信支付失败！！", "确定", null);
        }
    }

    public static void init(Activity activity, String str) {
        if (mWXPay == null) {
            mWXPay = new WXPay(activity, str);
        }
    }

    public static WXPay getInstance() {
        if (mWXPay == null) {
            UtilsApp.checkAppStatus();
            MyApplication.getInstance().loadThird(MainActivity.topActivity());
        }
        return mWXPay;
    }

    public IWXAPI getWXApi() {
        return this.mWXApi;
    }

    public void doPay(PayReq payReq, String str, WXPayResultCallBack wXPayResultCallBack) {
        this.mCallback = wXPayResultCallBack;
        if (!str.isEmpty()) {
            reinitWx(MyApplication.getInstance(), str);
        } else if (!MyApplication.getInstance().wxappid().isEmpty()) {
            reinitWx(MyApplication.getInstance(), MyApplication.getInstance().wxappid());
        }
        IWXAPI iwxapi = this.mWXApi;
        if (iwxapi == null) {
            Toast.makeText(MyApplication.getInstance(), "微信支付款异常", 0).show();
        } else {
            iwxapi.sendReq(payReq);
        }
    }

    public void onResp(int i) {
        WXPayResultCallBack wXPayResultCallBack = this.mCallback;
        if (wXPayResultCallBack == null) {
            return;
        }
        if (i == 0) {
            wXPayResultCallBack.onSuccess();
        } else if (i == -1) {
            wXPayResultCallBack.onError(3);
        } else if (i == -2) {
            wXPayResultCallBack.onCancel();
        }
        this.mCallback = null;
    }

    private boolean check() {
        return this.mWXApi.isWXAppInstalled() && this.mWXApi.getWXAppSupportAPI() >= 570425345;
    }
}
