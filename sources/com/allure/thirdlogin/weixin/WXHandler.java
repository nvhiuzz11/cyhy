package com.allure.thirdlogin.weixin;

import android.app.Activity;
import android.content.Context;
import android.graphics.Bitmap;
import android.text.TextUtils;
import com.allure.thirdlogin.PlatformConfig;
import com.allure.thirdlogin.PlatformType;
import com.allure.thirdlogin.SSOHandler;
import com.allure.thirdlogin.listener.AuthListener;
import com.allure.thirdlogin.listener.ShareListener;
import com.allure.thirdlogin.share_media.IShareMedia;
import com.allure.thirdlogin.share_media.ShareImageMedia;
import com.allure.thirdlogin.share_media.ShareMiniProgram;
import com.allure.thirdlogin.share_media.ShareMusicMedia;
import com.allure.thirdlogin.share_media.ShareTextMedia;
import com.allure.thirdlogin.share_media.ShareVideoMedia;
import com.allure.thirdlogin.share_media.ShareWebMedia;
import com.allure.thirdlogin.util.BitmapUtils;
import com.allure.thirdlogin.util.LogUtils;
import com.tencent.mm.opensdk.modelbase.BaseReq;
import com.tencent.mm.opensdk.modelbase.BaseResp;
import com.tencent.mm.opensdk.modelmsg.SendAuth;
import com.tencent.mm.opensdk.modelmsg.SendMessageToWX;
import com.tencent.mm.opensdk.modelmsg.WXImageObject;
import com.tencent.mm.opensdk.modelmsg.WXMediaMessage;
import com.tencent.mm.opensdk.modelmsg.WXMiniProgramObject;
import com.tencent.mm.opensdk.modelmsg.WXMusicObject;
import com.tencent.mm.opensdk.modelmsg.WXTextObject;
import com.tencent.mm.opensdk.modelmsg.WXVideoObject;
import com.tencent.mm.opensdk.modelmsg.WXWebpageObject;
import com.tencent.mm.opensdk.openapi.IWXAPI;
import com.tencent.mm.opensdk.openapi.IWXAPIEventHandler;
import com.tencent.mm.opensdk.openapi.WXAPIFactory;
import java.util.HashMap;

/* loaded from: classes.dex */
public class WXHandler extends SSOHandler {
    private static String sScope = "snsapi_userinfo,snsapi_friend,snsapi_message";
    private static String sState = "none";
    private Activity mActivtiy;
    private AuthListener mAuthListener;
    private PlatformConfig.Weixin mConfig;
    private Context mContext;
    private ShareListener mShareListener;
    private IWXAPI mWXApi;
    private String mLastTransaction = "";
    private IWXAPIEventHandler mEventHandler = new IWXAPIEventHandler() { // from class: com.allure.thirdlogin.weixin.WXHandler.1
        @Override // com.tencent.mm.opensdk.openapi.IWXAPIEventHandler
        public void onReq(BaseReq baseReq) {
        }

        @Override // com.tencent.mm.opensdk.openapi.IWXAPIEventHandler
        public void onResp(BaseResp baseResp) {
            if (WXHandler.this.mLastTransaction.equals(baseResp.transaction)) {
                int type = baseResp.getType();
                if (type == 1) {
                    WXHandler.this.onAuthCallback((SendAuth.Resp) baseResp);
                } else {
                    if (type != 2) {
                        return;
                    }
                    WXHandler.this.onShareCallback((SendMessageToWX.Resp) baseResp);
                }
            }
        }
    };

    public static void setScopeState(String str, String str2) {
        sScope = str;
        sState = str2;
    }

    @Override // com.allure.thirdlogin.SSOHandler
    public void onCreate(Context context, PlatformConfig.Platform platform) {
        this.mContext = context;
        this.mConfig = (PlatformConfig.Weixin) platform;
        IWXAPI iwxapiCreateWXAPI = WXAPIFactory.createWXAPI(context.getApplicationContext(), this.mConfig.appId);
        this.mWXApi = iwxapiCreateWXAPI;
        iwxapiCreateWXAPI.registerApp(this.mConfig.appId);
    }

    @Override // com.allure.thirdlogin.SSOHandler
    public boolean isInstall() {
        return this.mWXApi.isWXAppInstalled();
    }

    @Override // com.allure.thirdlogin.SSOHandler
    public void authorize(Activity activity, AuthListener authListener) {
        if (!isInstall()) {
            authListener.onError(this.mConfig.getName(), "wx not install");
            LogUtils.e("wx not install");
            return;
        }
        this.mActivtiy = activity;
        this.mAuthListener = authListener;
        SendAuth.Req req = new SendAuth.Req();
        req.scope = sScope;
        req.state = sState;
        req.transaction = buildTransaction("authorize");
        this.mLastTransaction = req.transaction;
        if (this.mWXApi.sendReq(req)) {
            return;
        }
        this.mAuthListener.onError(this.mConfig.getName(), "sendReq fail");
        LogUtils.e("wxapi sendReq fail");
    }

    protected void onAuthCallback(SendAuth.Resp resp) {
        int i = resp.errCode;
        if (i == -2) {
            AuthListener authListener = this.mAuthListener;
            if (authListener != null) {
                authListener.onCancel(PlatformType.WEIXIN);
                return;
            }
            return;
        }
        if (i == 0) {
            HashMap map = new HashMap();
            map.put("code", resp.code);
            this.mAuthListener.onComplete(PlatformType.WEIXIN, map);
        } else {
            CharSequence charSequenceConcat = TextUtils.concat("weixin auth error (", String.valueOf(resp.errCode), "):", resp.errStr);
            AuthListener authListener2 = this.mAuthListener;
            if (authListener2 != null) {
                authListener2.onError(PlatformType.WEIXIN, charSequenceConcat.toString());
            }
        }
    }

    @Override // com.allure.thirdlogin.SSOHandler
    public void share(Activity activity, IShareMedia iShareMedia, ShareListener shareListener) {
        String str;
        if (!isInstall()) {
            shareListener.onError(this.mConfig.getName(), "wx not install");
            LogUtils.e("wx not install");
            return;
        }
        this.mActivtiy = activity;
        this.mShareListener = shareListener;
        WXMediaMessage wXMediaMessage = new WXMediaMessage();
        if (iShareMedia instanceof ShareWebMedia) {
            ShareWebMedia shareWebMedia = (ShareWebMedia) iShareMedia;
            WXWebpageObject wXWebpageObject = new WXWebpageObject();
            wXWebpageObject.webpageUrl = shareWebMedia.getWebPageUrl();
            wXMediaMessage.mediaObject = wXWebpageObject;
            wXMediaMessage.title = shareWebMedia.getTitle();
            wXMediaMessage.description = shareWebMedia.getDescription();
            wXMediaMessage.thumbData = BitmapUtils.bitmap2Bytes(shareWebMedia.getThumb());
            str = "webpage";
        } else if (iShareMedia instanceof ShareTextMedia) {
            ShareTextMedia shareTextMedia = (ShareTextMedia) iShareMedia;
            WXTextObject wXTextObject = new WXTextObject();
            wXTextObject.text = shareTextMedia.getText();
            wXMediaMessage.mediaObject = wXTextObject;
            wXMediaMessage.description = shareTextMedia.getText();
            str = "text";
        } else if (iShareMedia instanceof ShareImageMedia) {
            ShareImageMedia shareImageMedia = (ShareImageMedia) iShareMedia;
            WXImageObject wXImageObject = new WXImageObject();
            wXImageObject.imageData = BitmapUtils.compressBitmap(BitmapUtils.bitmap2Bytes(shareImageMedia.getImage()), 10485760);
            wXMediaMessage.mediaObject = wXImageObject;
            Bitmap bitmapCreateScaledBitmap = Bitmap.createScaledBitmap(shareImageMedia.getImage(), 200, 200, true);
            wXMediaMessage.thumbData = BitmapUtils.bitmap2Bytes(bitmapCreateScaledBitmap);
            bitmapCreateScaledBitmap.recycle();
            str = "image";
        } else if (iShareMedia instanceof ShareMusicMedia) {
            ShareMusicMedia shareMusicMedia = (ShareMusicMedia) iShareMedia;
            WXMusicObject wXMusicObject = new WXMusicObject();
            wXMusicObject.musicUrl = shareMusicMedia.getMusicUrl();
            wXMediaMessage.mediaObject = wXMusicObject;
            wXMediaMessage.title = shareMusicMedia.getTitle();
            wXMediaMessage.description = shareMusicMedia.getDescription();
            wXMediaMessage.thumbData = BitmapUtils.bitmap2Bytes(shareMusicMedia.getThumb());
            str = "music";
        } else if (iShareMedia instanceof ShareVideoMedia) {
            ShareVideoMedia shareVideoMedia = (ShareVideoMedia) iShareMedia;
            WXVideoObject wXVideoObject = new WXVideoObject();
            wXVideoObject.videoUrl = shareVideoMedia.getVideoUrl();
            wXMediaMessage.mediaObject = wXVideoObject;
            wXMediaMessage.title = shareVideoMedia.getTitle();
            wXMediaMessage.description = shareVideoMedia.getDescription();
            wXMediaMessage.thumbData = BitmapUtils.bitmap2Bytes(shareVideoMedia.getThumb());
            str = "video";
        } else if (iShareMedia instanceof ShareMiniProgram) {
            ShareMiniProgram shareMiniProgram = (ShareMiniProgram) iShareMedia;
            WXMiniProgramObject wXMiniProgramObject = new WXMiniProgramObject();
            wXMiniProgramObject.webpageUrl = shareMiniProgram.getWebPageUrl();
            wXMiniProgramObject.miniprogramType = 0;
            wXMiniProgramObject.userName = shareMiniProgram.getAppid();
            wXMiniProgramObject.path = shareMiniProgram.getParam();
            wXMediaMessage.mediaObject = wXMiniProgramObject;
            wXMediaMessage.title = shareMiniProgram.getTitle();
            wXMediaMessage.description = shareMiniProgram.getDescription();
            wXMediaMessage.thumbData = BitmapUtils.bitmap2Bytes(shareMiniProgram.getThumb());
            str = "";
        } else {
            ShareListener shareListener2 = this.mShareListener;
            if (shareListener2 != null) {
                shareListener2.onError(this.mConfig.getName(), "weixin is not support this shareMedia");
                return;
            }
            return;
        }
        if (wXMediaMessage.thumbData != null && wXMediaMessage.thumbData.length > 12288) {
            wXMediaMessage.thumbData = BitmapUtils.compressBitmap(wXMediaMessage.thumbData, 12288);
        }
        SendMessageToWX.Req req = new SendMessageToWX.Req();
        req.message = wXMediaMessage;
        req.transaction = buildTransaction(str);
        this.mLastTransaction = req.transaction;
        if (this.mConfig.getName() == PlatformType.WEIXIN) {
            req.scene = 0;
        } else if (this.mConfig.getName() == PlatformType.WEIXIN_CIRCLE) {
            req.scene = 1;
        }
        if (this.mWXApi.sendReq(req)) {
            return;
        }
        ShareListener shareListener3 = this.mShareListener;
        if (shareListener3 != null) {
            shareListener3.onError(this.mConfig.getName(), "sendReq fail");
        }
        LogUtils.e("wxapi sendReq fail");
    }

    protected void onShareCallback(SendMessageToWX.Resp resp) {
        int i = resp.errCode;
        if (i == -2) {
            ShareListener shareListener = this.mShareListener;
            if (shareListener != null) {
                shareListener.onCancel(this.mConfig.getName());
                return;
            }
            return;
        }
        if (i == 0) {
            ShareListener shareListener2 = this.mShareListener;
            if (shareListener2 != null) {
                shareListener2.onComplete(this.mConfig.getName());
                return;
            }
            return;
        }
        CharSequence charSequenceConcat = TextUtils.concat("weixin share error (", String.valueOf(resp.errCode), "):", resp.errStr);
        ShareListener shareListener3 = this.mShareListener;
        if (shareListener3 != null) {
            shareListener3.onError(this.mConfig.getName(), charSequenceConcat.toString());
        }
    }

    private String buildTransaction(String str) {
        return str == null ? String.valueOf(System.currentTimeMillis()) : str + System.currentTimeMillis();
    }

    public IWXAPI getWXApi() {
        return this.mWXApi;
    }

    public IWXAPIEventHandler getWXEventHandler() {
        return this.mEventHandler;
    }
}
