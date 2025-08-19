package com.baidu.speech.utils.auth;

import android.content.Context;
import com.baidu.speech.utils.LogUtil;
import com.lzy.okgo.OkGo;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import org.json.JSONObject;

/* loaded from: classes.dex */
public class GetLicenseHandler extends JsonResponseHandler {
    private static final String TAG = "GetLicenseHandler";
    private String mAuthSN;
    private Context mContext;
    private String mLicenseFile;
    private int statusCode = -2;
    private String suffix = "_new";

    public GetLicenseHandler(String str, String str2) {
        this.mLicenseFile = str;
        this.mAuthSN = str2;
    }

    public int getStatusCode() {
        return this.statusCode;
    }

    @Override // com.baidu.speech.utils.auth.JsonResponseHandler
    public void onFailure(int i, Map<String, List<String>> map, String str, Throwable th) {
        super.onFailure(i, map, str, th);
        LogUtil.d(TAG, " statusCode: " + i + " responseString: " + str);
    }

    @Override // com.baidu.speech.utils.auth.JsonResponseHandler
    public void onFailure(int i, Map<String, List<String>> map, Throwable th, JSONObject jSONObject) {
        super.onFailure(i, map, th, jSONObject);
        LogUtil.d(TAG, "getLicense statusCode: " + i);
    }

    @Override // com.baidu.speech.utils.auth.JsonResponseHandler
    public void onSuccess(int i, Map<String, List<String>> map, JSONObject jSONObject) {
        super.onSuccess(i, map, jSONObject);
        LogUtil.d(TAG, "getLicense resopse=" + jSONObject.toString());
        int iOptInt = jSONObject.optInt("err_no");
        this.statusCode = iOptInt;
        LogUtil.d(TAG, " onSuccess statusCode: " + i + " errNo: " + iOptInt);
        String strOptString = jSONObject.optString("err_msg");
        long jOptLong = jSONObject.optLong("expires");
        long jOptLong2 = jSONObject.optLong("time");
        SharedPreferencesUtils.putLong(this.mContext, "getLicense_expires", jOptLong);
        SharedPreferencesUtils.putInt(this.mContext, "getLicense_err_no", iOptInt);
        SharedPreferencesUtils.putString(this.mContext, "SN", this.mAuthSN);
        long jCurrentTimeMillis = System.currentTimeMillis();
        long j = jCurrentTimeMillis - jOptLong2;
        if (j >= OkGo.DEFAULT_MILLISECONDS || j <= 0) {
            SharedPreferencesUtils.putLong(this.mContext, "getLicense_time", jCurrentTimeMillis);
        } else {
            SharedPreferencesUtils.putLong(this.mContext, "getLicense_time", jOptLong2);
        }
        String strReplaceAll = jSONObject.optString("license").replaceAll("license_begin|license_end", "");
        if (iOptInt == 0 && !strReplaceAll.isEmpty()) {
            SharedPreferencesUtils.putBoolean(this.mContext, "isRegister", true);
            File file = new File(this.mLicenseFile);
            if (file.exists()) {
                File file2 = new File(this.mLicenseFile + this.suffix);
                LogUtil.d(TAG, "isSave=" + writeStringToFile(this.mLicenseFile + this.suffix, strReplaceAll));
                LogUtil.d(TAG, "isDelete=" + file.delete());
                LogUtil.d(TAG, "isRename=" + file2.renameTo(file));
            } else {
                LogUtil.d(TAG, "isSave=" + writeStringToFile(this.mLicenseFile, strReplaceAll));
            }
        }
        LogUtil.d(TAG, "getLicense statusCode: " + i + " err_msg: " + strOptString + " err_no: " + iOptInt);
    }

    public void setContext(Context context) {
        this.mContext = context;
    }

    public boolean writeStringToFile(String str, String str2) throws Throwable {
        if (str2 == null) {
            return false;
        }
        FileOutputStream fileOutputStream = null;
        try {
            try {
                File file = new File(str);
                if (!file.exists()) {
                    new File(file.getParent()).mkdirs();
                    file.createNewFile();
                }
                FileOutputStream fileOutputStream2 = new FileOutputStream(file);
                try {
                    fileOutputStream2.write(str2.getBytes("utf-8"));
                    try {
                        fileOutputStream2.close();
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                    return true;
                } catch (Exception e2) {
                    fileOutputStream = fileOutputStream2;
                    e = e2;
                    LogUtil.d(TAG, "download license success, write file failed");
                    this.statusCode = -1010;
                    e.printStackTrace();
                    if (fileOutputStream != null) {
                        try {
                            fileOutputStream.close();
                        } catch (IOException e3) {
                            e3.printStackTrace();
                        }
                    }
                    return false;
                } catch (Throwable th) {
                    fileOutputStream = fileOutputStream2;
                    th = th;
                    if (fileOutputStream != null) {
                        try {
                            fileOutputStream.close();
                        } catch (IOException e4) {
                            e4.printStackTrace();
                        }
                    }
                    throw th;
                }
            } catch (Throwable th2) {
                th = th2;
            }
        } catch (Exception e5) {
            e = e5;
        }
    }
}
