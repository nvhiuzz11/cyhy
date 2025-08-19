package com.vector.update_app;

import com.hyll.Activity.MainActivity;
import com.hyll.Utils.Distribute;
import com.hyll.Utils.ErrorCode;
import com.vector.update_app.UpdateAppManager;
import org.json.JSONException;
import org.json.JSONObject;

/* loaded from: classes2.dex */
public class UpdateUtils {
    public static void checkUpdate() {
        new UpdateAppManager.Builder().setActivity(MainActivity.topActivity()).setAppKey(Distribute.distribute()).setUpdateUrl(Distribute.getUpdateUrl()).setHttpManager(new UpdateAppHttpUtil()).build().checkNewApp(new UpdateCallback() { // from class: com.vector.update_app.UpdateUtils.1
            @Override // com.vector.update_app.UpdateCallback
            public void noNewApp(String str) {
            }

            @Override // com.vector.update_app.UpdateCallback
            public void onAfter() {
            }

            @Override // com.vector.update_app.UpdateCallback
            public void onBefore() {
            }

            @Override // com.vector.update_app.UpdateCallback
            protected UpdateAppBean parseJson(String str) throws JSONException {
                UpdateAppBean updateAppBean = new UpdateAppBean();
                try {
                    JSONObject jSONObject = new JSONObject(str);
                    JSONObject jSONObject2 = jSONObject.getJSONObject("body");
                    if (jSONObject.getJSONObject("sys_head").optString("ret_code").equals(ErrorCode.SUCCESS)) {
                        String appVersion = Distribute.getAppVersion();
                        String strOptString = jSONObject2.optString("version");
                        String strOptString2 = jSONObject2.optString("path");
                        String strOptString3 = jSONObject2.optString("force");
                        String strOptString4 = jSONObject2.optString("log");
                        String strOptString5 = jSONObject2.optString("size");
                        jSONObject2.optString("md5");
                        if (strOptString.compareTo(appVersion) > 0 && !strOptString2.isEmpty()) {
                            updateAppBean.setUpdate("Yes").setNewVersion(strOptString).setApkFileUrl(strOptString2).setUpdateLog(strOptString4).setTargetSize(strOptString5).setConstraint(strOptString3.equals("1"));
                        }
                    }
                } catch (JSONException e) {
                    e.printStackTrace();
                }
                return updateAppBean;
            }
        });
    }
}
