package com.hyll.Cmd;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.util.Base64;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.ImageView;
import androidx.core.view.ViewCompat;
import com.alipay.sdk.m.p.e;
import com.allure.thirdlogin.PlatformType;
import com.allure.thirdlogin.listener.AuthListener;
import com.allure.thirdlogin.listener.ShareListener;
import com.allure.thirdlogin.share_media.ShareImageMedia;
import com.allure.thirdlogin.share_media.ShareMiniProgram;
import com.allure.thirdlogin.share_media.ShareWebMedia;
import com.hyll.Activity.MainActivity;
import com.hyll.Controller.ConfigActivity;
import com.hyll.Controller.UnLockController;
import com.hyll.Utils.DateTime;
import com.hyll.Utils.Distribute;
import com.hyll.Utils.ErrorCode;
import com.hyll.Utils.ImageLoader;
import com.hyll.Utils.Lang;
import com.hyll.Utils.MyApplication;
import com.hyll.Utils.Server;
import com.hyll.Utils.TreeJson;
import com.hyll.Utils.TreeNode;
import com.hyll.Utils.UtilsApp;
import com.hyll.Utils.UtilsField;
import com.hyll.ViewCreator.ViewHelper;
import com.hyll.cyhy2.R;
import com.hyll.export.UtilsDialog;
import com.hyll.map.MapUtils;
import com.hyll.scancode.QRCode;
import com.tencent.connect.common.Constants;
import com.tencent.open.SocialConstants;
import com.tencent.open.SocialOperation;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.Map;
import org.json.JSONException;

/* loaded from: classes2.dex */
public class ActionThirdWexin implements IAction {
    protected TreeNode _cfg;
    protected int _slot;
    Handler hCall = new Handler(Looper.getMainLooper()) { // from class: com.hyll.Cmd.ActionThirdWexin.1
        @Override // android.os.Handler
        public void handleMessage(Message message) {
            CmdHelper.sendMessage(ActionThirdWexin.this._slot, -1, null);
        }
    };
    Handler token = new Handler(Looper.getMainLooper()) { // from class: com.hyll.Cmd.ActionThirdWexin.2
        @Override // android.os.Handler
        public void handleMessage(Message message) throws JSONException {
            if (message.what == 0) {
                TreeNode treeNode = new TreeNode();
                TreeJson.parse(treeNode, (String) message.obj);
                new HttpsPostThread(ActionThirdWexin.this.openid, "https://api.weixin.qq.com/sns/userinfo?access_token=" + treeNode.get(Constants.PARAM_ACCESS_TOKEN) + "&openid=" + treeNode.get("openid")).start();
                return;
            }
            TreeNode treeNode2 = new TreeNode();
            UtilsField.setRetCode(treeNode2, ErrorCode.THIRD_AUTH_INFO);
            CmdHelper.sendMessage(ActionThirdWexin.this._slot, 0, treeNode2);
        }
    };
    Handler openid = new Handler(Looper.getMainLooper()) { // from class: com.hyll.Cmd.ActionThirdWexin.3
        @Override // android.os.Handler
        public void handleMessage(Message message) throws JSONException {
            if (message.what == 0) {
                TreeNode treeNode = new TreeNode();
                TreeJson.parse(treeNode, (String) message.obj);
                UtilsDialog.showWaiting();
                UtilsApp.gsSwap().set("third.wx.avatar", treeNode.get("headimgurl").replace("\\/", "/"));
                UtilsApp.gsSwap().set("third.wx.nickname", treeNode.get("nickname"));
                UtilsApp.gsSwap().set("third.wx.union_id", treeNode.get(SocialOperation.GAME_UNION_ID));
                UtilsApp.gsSwap().set("third.wx.open_id", treeNode.get("openid"));
                CmdHelper.sendMessage(ActionThirdWexin.this._slot, 0, null, false);
                return;
            }
            TreeNode treeNode2 = new TreeNode();
            UtilsField.setRetCode(treeNode2, ErrorCode.THIRD_AUTH_INFO);
            CmdHelper.sendMessage(ActionThirdWexin.this._slot, 0, treeNode2);
        }
    };

    public static class MyShareListener implements ShareListener {
        @Override // com.allure.thirdlogin.listener.ShareListener
        public void onCancel(PlatformType platformType) {
        }

        @Override // com.allure.thirdlogin.listener.ShareListener
        public void onComplete(PlatformType platformType) {
        }

        @Override // com.allure.thirdlogin.listener.ShareListener
        public void onError(PlatformType platformType, String str) {
        }
    }

    @Override // com.hyll.Cmd.IAction
    public String type() {
        return "fldcmp";
    }

    @Override // com.hyll.Cmd.IAction
    public int execute(TreeNode treeNode, TreeNode treeNode2, TreeNode treeNode3, int i, int i2) throws NumberFormatException {
        String str;
        String str2;
        String str3;
        TreeNode treeNodeNode = treeNode3;
        String str4 = treeNode2.get(e.s);
        treeNode2.get(UnLockController.MODE);
        String str5 = treeNode2.get("info");
        this._slot = i;
        this._cfg = treeNode2;
        if (str4.equals("bind")) {
            MyApplication.getInstance().getSocialApi().doOauthVerify(ConfigActivity.topActivity(), PlatformType.WEIXIN, new MyAuthListener());
        } else if (str4.equals("login")) {
            UtilsApp.gsSwap().set("third.chnl", "wx");
            MyApplication.getInstance().getSocialApi().doOauthVerify(ConfigActivity.topActivity(), PlatformType.WEIXIN, new MyAuthListener());
        } else if (str4.equals("sharewxapp")) {
            String str6 = treeNode2.get("logo");
            String str7 = treeNode2.get("orid");
            if (!this._cfg.get("session_trans").isEmpty()) {
                treeNodeNode = UtilsApp.gsTrans().node(this._cfg.get("session_trans"));
            }
            if (treeNode2.get("url").isEmpty()) {
                str3 = Server.getWxMinAuth() + "?uid=" + UtilsField.uid() + "&tid=" + treeNodeNode.get("tid");
            } else {
                str3 = treeNode2.get("url") + "?uid=" + UtilsField.uid() + "&tid=" + treeNodeNode.get("tid");
            }
            String str8 = treeNode2.get("title");
            ShareMiniProgram shareMiniProgram = new ShareMiniProgram();
            shareMiniProgram.setTitle(str8);
            shareMiniProgram.setAppid(str7);
            shareMiniProgram.setParam("/pages/tab/ctrl?o_p=" + UtilsField.lphone());
            shareMiniProgram.setDescription("");
            shareMiniProgram.setWebPageUrl(str3);
            if (!str6.isEmpty()) {
                shareMiniProgram.setThumb(ImageLoader.getBitmap(MainActivity.topActivity(), str6));
            } else {
                shareMiniProgram.setThumb(readBitMap(MyApplication.getInstance().getApplicationContext(), ConfigActivity.topActivity().getIcon()));
            }
            MyApplication.getInstance().getSocialApi().doShare(ConfigActivity.topActivity(), PlatformType.WEIXIN, shareMiniProgram, new MyShareListener());
        } else {
            if (str4.equals("miniapp") || str4.equals("wxapp_auth")) {
                String str9 = UtilsApp.gsAppCfg().get("application.wxapp.logo_auth");
                treeNode2.get("appid");
                String str10 = treeNodeNode.get("code");
                String str11 = UtilsApp.gsAppCfg().get("application.wxapp.orid");
                TreeNode treeNodeNode2 = this._cfg.get("session_trans").isEmpty() ? treeNodeNode : UtilsApp.gsTrans().node(this._cfg.get("session_trans"));
                if (treeNodeNode2.get("term_id").isEmpty()) {
                    ViewHelper.setField(i2, treeNodeNode);
                } else {
                    treeNodeNode = treeNodeNode2;
                }
                if (treeNode2.get("url").isEmpty()) {
                    str = Server.getWxMinAuth() + "?uid=" + UtilsField.uid() + "&tid=" + treeNodeNode.get("tid");
                } else {
                    str = treeNode2.get("url") + "?uid=" + UtilsField.uid() + "&tid=" + treeNodeNode.get("tid");
                }
                String str12 = Lang.get("lang.third.auth.auth_car");
                TreeNode device = UtilsField.getDevice(treeNodeNode.get("term_id"));
                if (device != null) {
                    str2 = str12 + UtilsField.getTName(device);
                } else {
                    str2 = str12 + treeNodeNode.get("term_id");
                }
                String str13 = str2 + Lang.get("lang.third.auth.auth_exp") + DateTime.format(treeNodeNode.get("auth_end"), "Y-m-d h:i:s", 0);
                String str14 = Lang.get("lang.third.auth.vecl_exp") + DateTime.format(treeNodeNode.get("auth_begin"), "Y-m-d h:i:s", 0) + "-" + DateTime.format(treeNodeNode.get("auth_end"), "Y-m-d h:i:s", 0);
                ShareMiniProgram shareMiniProgram2 = new ShareMiniProgram();
                shareMiniProgram2.setTitle(str13);
                shareMiniProgram2.setAppid(str11);
                shareMiniProgram2.setParam("/pages/tab/auth?a_c=" + str10);
                shareMiniProgram2.setDescription(str14);
                shareMiniProgram2.setWebPageUrl(str);
                if (!str9.isEmpty()) {
                    shareMiniProgram2.setThumb(ImageLoader.getBitmap(MainActivity.topActivity(), str9));
                } else {
                    shareMiniProgram2.setThumb(readBitMap(MyApplication.getInstance().getApplicationContext(), ConfigActivity.topActivity().getIcon()));
                }
                MyApplication.getInstance().getSocialApi().doShare(ConfigActivity.topActivity(), PlatformType.WEIXIN, shareMiniProgram2, new MyShareListener());
            } else if (str4.equals("wxapp_scan")) {
                byte[] bArrDecode = Base64.decode(treeNodeNode.get("imgbase64"), 0);
                Bitmap bitmapDecodeByteArray = BitmapFactory.decodeByteArray(bArrDecode, 0, bArrDecode.length);
                ConfigActivity configActivity = MainActivity.topActivity();
                View viewInflate = LayoutInflater.from(configActivity).inflate(R.layout.auth_scancode_view, (ViewGroup) null);
                viewInflate.setMinimumWidth(((WindowManager) configActivity.getSystemService("window")).getDefaultDisplay().getWidth());
                ((ImageView) viewInflate.findViewById(R.id.scan)).setImageBitmap(bitmapDecodeByteArray);
                Dialog dialog = new Dialog(configActivity, R.style.ActionSheetDialogStyle);
                dialog.setContentView(viewInflate);
                dialog.getWindow().setGravity(17);
                dialog.show();
            } else if (str4.equals("wxh5app")) {
                Bitmap bitmapCreateQRCodeBitmap = QRCode.createQRCodeBitmap(UtilsApp.gsAppCfg().get("application.h5app.url") + "?code=" + treeNodeNode.get("code"), 1024, 1024, "UTF-8", "H", "", ViewCompat.MEASURED_STATE_MASK, -1, readBitMap(MyApplication.getInstance().getApplicationContext(), ConfigActivity.topActivity().getIcon()), 0.2f);
                ShareImageMedia shareImageMedia = new ShareImageMedia();
                shareImageMedia.setImage(bitmapCreateQRCodeBitmap);
                MyApplication.getInstance().getSocialApi().doShare(ConfigActivity.topActivity(), PlatformType.WEIXIN, shareImageMedia, new MyShareListener());
            } else if (str4.equals("h5scan")) {
                Bitmap bitmapCreateQRCodeBitmap2 = QRCode.createQRCodeBitmap(UtilsApp.gsAppCfg().get("application.h5app.url") + "?code=" + treeNodeNode.get("code"), 1024, 1024, "UTF-8", "H", "", ViewCompat.MEASURED_STATE_MASK, -1, readBitMap(MyApplication.getInstance().getApplicationContext(), ConfigActivity.topActivity().getIcon()), 0.2f);
                ConfigActivity configActivity2 = MainActivity.topActivity();
                View viewInflate2 = LayoutInflater.from(configActivity2).inflate(R.layout.auth_scancode_view, (ViewGroup) null);
                viewInflate2.setMinimumWidth(((WindowManager) configActivity2.getSystemService("window")).getDefaultDisplay().getWidth());
                ((ImageView) viewInflate2.findViewById(R.id.scan)).setImageBitmap(bitmapCreateQRCodeBitmap2);
                Dialog dialog2 = new Dialog(configActivity2, R.style.ActionSheetDialogStyle);
                dialog2.setContentView(viewInflate2);
                dialog2.getWindow().setGravity(17);
                dialog2.show();
            } else if (str4.equals("share")) {
                String str15 = treeNode2.get("title");
                String str16 = treeNode2.get(SocialConstants.PARAM_APP_DESC);
                String str17 = treeNode2.get(SocialConstants.PARAM_IMG_URL);
                String str18 = treeNode2.get("url");
                if (str18.isEmpty()) {
                    str18 = Lang.get("lang.third.share.normal.url") + UtilsField.uid();
                }
                if (str15.isEmpty()) {
                    str15 = Lang.get("lang.third.share.normal.title");
                }
                if (str16.isEmpty()) {
                    str16 = Lang.get("lang.third.share.normal.desc");
                }
                ShareWebMedia shareWebMedia = new ShareWebMedia();
                shareWebMedia.setTitle(str15);
                shareWebMedia.setDescription(str16);
                shareWebMedia.setWebPageUrl(str18);
                if (str17.isEmpty()) {
                    shareWebMedia.setThumb(readBitMap(MyApplication.getInstance().getApplicationContext(), ConfigActivity.topActivity().getIcon()));
                } else {
                    shareWebMedia.setThumb(ImageLoader.getBitmap(MainActivity.topActivity(), str17));
                }
                MyApplication.getInstance().getSocialApi().doShare(ConfigActivity.topActivity(), PlatformType.WEIXIN, shareWebMedia, new MyShareListener());
            } else if (str4.equals("shareapp")) {
                String appName = treeNode2.get("title");
                String appName2 = treeNode2.get(SocialConstants.PARAM_APP_DESC);
                String str19 = treeNode2.get(SocialConstants.PARAM_IMG_URL);
                String str20 = treeNode2.get("url");
                if (str20.isEmpty()) {
                    str20 = "http://d.zxy268.com/app/" + Distribute.distribute() + ".html";
                }
                if (appName.isEmpty()) {
                    appName = Distribute.getAppName();
                }
                if (appName2.isEmpty()) {
                    appName2 = Distribute.getAppName();
                }
                ShareWebMedia shareWebMedia2 = new ShareWebMedia();
                shareWebMedia2.setTitle(appName);
                shareWebMedia2.setDescription(appName2);
                shareWebMedia2.setWebPageUrl(str20);
                if (str19.isEmpty()) {
                    shareWebMedia2.setThumb(readBitMap(MyApplication.getInstance().getApplicationContext(), ConfigActivity.topActivity().getIcon()));
                } else {
                    shareWebMedia2.setThumb(ImageLoader.getBitmap(MainActivity.topActivity(), str19));
                }
                MyApplication.getInstance().getSocialApi().doShare(ConfigActivity.topActivity(), PlatformType.WEIXIN, shareWebMedia2, new MyShareListener());
            } else if (str4.equals("shareaddr")) {
                TreeNode treeNodeCurdev = UtilsField.curdev();
                String str21 = Lang.get(str5 + ".title");
                String str22 = Lang.get(str5 + ".desc");
                Lang.get("");
                String str23 = Lang.get(str5 + ".url") + UtilsField.uid();
                if (treeNodeCurdev == null) {
                    return 0;
                }
                MapUtils.LatLng latLngGdMars = MapUtils.gdMars(treeNodeCurdev.getDouble("lloc.lat"), treeNodeCurdev.getDouble("lloc.lng"));
                if (!treeNodeCurdev.get("lloc.addr").isEmpty()) {
                    str22 = str22 + ":" + treeNodeCurdev.get("lloc.addr");
                }
                try {
                    str23 = "https://m.amap.com/navi/?dest=" + URLEncoder.encode(String.format("%.6f,%.6f", Double.valueOf(latLngGdMars.longitude), Double.valueOf(latLngGdMars.latitude)), "UTF-8") + "&destName=" + UtilsField.getTName(treeNodeCurdev) + "&hideRouteIcon=1&key=4b549afa6568187dcd1a8036ffed5b75";
                } catch (UnsupportedEncodingException e) {
                    e.printStackTrace();
                }
                ShareWebMedia shareWebMedia3 = new ShareWebMedia();
                shareWebMedia3.setTitle(str21);
                shareWebMedia3.setDescription(str22);
                shareWebMedia3.setWebPageUrl(str23);
                shareWebMedia3.setThumb(readBitMap(MyApplication.getInstance().getApplicationContext(), ConfigActivity.topActivity().getIcon()));
                MyApplication.getInstance().getSocialApi().doShare(ConfigActivity.topActivity(), PlatformType.WEIXIN, shareWebMedia3, new MyShareListener());
            } else {
                str4.equals("pay");
            }
            return 0;
        }
        return 0;
    }

    public static Bitmap readBitMap(Context context, int i) {
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inPreferredConfig = Bitmap.Config.RGB_565;
        options.inPurgeable = true;
        options.inInputShareable = true;
        return BitmapFactory.decodeStream(context.getResources().openRawResource(i), null, options);
    }

    public class MyAuthListener implements AuthListener {
        public MyAuthListener() {
        }

        @Override // com.allure.thirdlogin.listener.AuthListener
        public void onComplete(PlatformType platformType, Map<String, String> map) {
            new HttpsPostThread(ActionThirdWexin.this.token, "https://api.weixin.qq.com/sns/oauth2/access_token?appid=" + UtilsApp.gsAppCfg().get("application.third.weixin.appid") + "&secret=" + UtilsApp.gsAppCfg().get("application.third.weixin.secret") + "&code=" + map.get("code") + "&grant_type=authorization_code").start();
        }

        @Override // com.allure.thirdlogin.listener.AuthListener
        public void onError(PlatformType platformType, String str) {
            TreeNode treeNode = new TreeNode();
            treeNode.clear();
            UtilsField.setRetCode(treeNode, ErrorCode.THIRD_AUTH_FAILED);
            CmdHelper.sendMessage(ActionThirdWexin.this._slot, 0, treeNode);
        }

        @Override // com.allure.thirdlogin.listener.AuthListener
        public void onCancel(PlatformType platformType) {
            TreeNode treeNode = new TreeNode();
            UtilsField.setRetCode(treeNode, ErrorCode.THIRD_AUTH_FAILED);
            CmdHelper.sendMessage(ActionThirdWexin.this._slot, 0, treeNode);
        }
    }

    @Override // com.hyll.Cmd.IAction
    public void finish(TreeNode treeNode, TreeNode treeNode2) {
        String str = this._cfg.get(e.s);
        this._cfg.get(UnLockController.MODE);
        if (str.equals("bind") || str.equals("login") || str.equals("share")) {
            return;
        }
        str.equals("pay");
    }
}
