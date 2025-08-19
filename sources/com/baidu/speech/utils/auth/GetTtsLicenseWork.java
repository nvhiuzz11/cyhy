package com.baidu.speech.utils.auth;

import android.content.Context;
import com.baidu.speech.VoiceRecognitionService;
import com.baidu.speech.utils.LogUtil;
import com.baidu.speech.utils.Policy;
import com.baidu.speech.utils.Utility;
import java.io.UnsupportedEncodingException;
import java.util.concurrent.Callable;
import org.json.JSONException;
import org.json.JSONObject;

/* loaded from: classes.dex */
public class GetTtsLicenseWork implements Callable<Integer> {
    private static final String TAG = "GetTtsLicenseWork";
    private String appCode;
    private String authSN;
    private String licenseFilePath;
    private Context mContext;

    public GetTtsLicenseWork(Context context, String str, String str2, String str3) {
        this.mContext = context;
        this.appCode = str;
        this.licenseFilePath = str2;
        this.authSN = str3;
    }

    private String getEntity() throws JSONException, UnsupportedEncodingException {
        try {
            JSONObject jSONObject = new JSONObject();
            String strUid = Policy.uid(this.mContext);
            Context context = this.mContext;
            String strStringToMd5 = Utility.stringToMd5(this.appCode + strUid);
            int i = SharedPreferencesUtils.getInt(context, "getLicense_err_no");
            jSONObject.put(KeyEnum.CUID.getShortName(), strUid);
            jSONObject.put(KeyEnum.SIGN.getShortName(), strStringToMd5);
            jSONObject.put(KeyEnum.ID.getShortName(), this.appCode);
            jSONObject.put(KeyEnum.SERIAL_NUMBER.getShortName(), this.authSN);
            jSONObject.put(KeyEnum.APPNAME.getShortName(), Utility.getPackageName(context));
            jSONObject.put(KeyEnum.STA.getShortName(), Utility.getPlatform(context));
            jSONObject.put(KeyEnum.GETLICENSE_ERRNO.getShortName(), "" + i);
            jSONObject.put(KeyEnum.VERSION.getAlias(), VoiceRecognitionService.VERSION_NAME);
            String string = jSONObject.toString();
            LogUtil.d(TAG, "getLicense params: " + string);
            return string;
        } catch (Exception unused) {
            return null;
        }
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // java.util.concurrent.Callable
    public Integer call() throws Exception {
        StringBuilder sbAppend;
        String str;
        String url = UrlEnum.GETLICENSE_SERVER.getUrl();
        boolean z = SharedPreferencesUtils.getBoolean(this.mContext, "isRegister", false);
        String string = SharedPreferencesUtils.getString(this.mContext, "SN", "");
        if (z && string.equals(this.authSN)) {
            sbAppend = new StringBuilder().append(url);
            str = "check?logid=";
        } else {
            sbAppend = new StringBuilder().append(url);
            str = "register?logid=";
        }
        String string2 = sbAppend.append(str).append(System.currentTimeMillis()).toString();
        LogUtil.d(TAG, " isRegister:" + z + "  getlicense url:" + string2);
        HttpClientUtil httpClientUtil = new HttpClientUtil();
        GetLicenseHandler getLicenseHandler = new GetLicenseHandler(this.licenseFilePath, this.authSN);
        getLicenseHandler.setContext(this.mContext);
        httpClientUtil.post(string2, getEntity(), getLicenseHandler);
        return Integer.valueOf(getLicenseHandler.getStatusCode());
    }
}
