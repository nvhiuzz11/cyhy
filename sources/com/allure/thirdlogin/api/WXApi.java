package com.allure.thirdlogin.api;

import com.allure.thirdlogin.util.NetUtils;
import com.tencent.connect.common.Constants;
import com.tencent.open.SocialOperation;
import java.util.HashMap;
import java.util.Map;
import org.json.JSONObject;

/* loaded from: classes.dex */
public class WXApi {
    private static final String WX_ACCESS_TOKEN_URL = "https://api.weixin.qq.com/sns/oauth2/access_token";
    private static final String WX_GET_USER_INFO_URL = "https://api.weixin.qq.com/sns/userinfo";

    public interface Callback {
        void onComplete(Map<String, String> map);

        void onError(String str);
    }

    public static void getAccessToken(String str, String str2, String str3, final Callback callback) {
        NetUtils.doGet("https://api.weixin.qq.com/sns/oauth2/access_token?appid=" + str + "&secret=" + str2 + "&code=" + str3 + "&grant_type=authorization_code", new NetUtils.HttpResponseCallBack() { // from class: com.allure.thirdlogin.api.WXApi.1
            @Override // com.allure.thirdlogin.util.NetUtils.HttpResponseCallBack
            public void onSuccess(JSONObject jSONObject) {
                if (jSONObject == null || jSONObject.length() == 0) {
                    callback.onError("null respone");
                    return;
                }
                if (jSONObject.optString(Constants.PARAM_ACCESS_TOKEN) == null || jSONObject.optString(Constants.PARAM_ACCESS_TOKEN).length() == 0) {
                    callback.onError("errcode=" + jSONObject.optString("errcode") + " errmsg=" + jSONObject.optString("errmsg"));
                    return;
                }
                HashMap map = new HashMap();
                String[] strArr = {Constants.PARAM_ACCESS_TOKEN, Constants.PARAM_EXPIRES_IN, "refresh_token", "openid", Constants.PARAM_SCOPE};
                for (int i = 0; i < 5; i++) {
                    String str4 = strArr[i];
                    map.put(str4, jSONObject.optString(str4));
                }
                callback.onComplete(map);
            }

            @Override // com.allure.thirdlogin.util.NetUtils.HttpResponseCallBack
            public void onFailure() {
                callback.onError("error net");
            }
        });
    }

    public static void getUserInfo(String str, String str2, final Callback callback) {
        NetUtils.doGet("https://api.weixin.qq.com/sns/userinfo?access_token=" + str2 + "&openid=" + str, new NetUtils.HttpResponseCallBack() { // from class: com.allure.thirdlogin.api.WXApi.2
            @Override // com.allure.thirdlogin.util.NetUtils.HttpResponseCallBack
            public void onSuccess(JSONObject jSONObject) {
                if (jSONObject == null || jSONObject.length() == 0) {
                    callback.onError("null respone");
                    return;
                }
                if (jSONObject.optString("openid") == null || jSONObject.optString("openid").length() == 0) {
                    callback.onError("errcode=" + jSONObject.optString("errcode") + " errmsg=" + jSONObject.optString("errmsg"));
                    return;
                }
                HashMap map = new HashMap();
                String[] strArr = {"openid", "nickname", "sex", "province", "city", "country", "headimgurl", SocialOperation.GAME_UNION_ID};
                for (int i = 0; i < 8; i++) {
                    String str3 = strArr[i];
                    map.put(str3, jSONObject.optString(str3));
                }
                callback.onComplete(map);
            }

            @Override // com.allure.thirdlogin.util.NetUtils.HttpResponseCallBack
            public void onFailure() {
                callback.onError("error net");
            }
        });
    }
}
