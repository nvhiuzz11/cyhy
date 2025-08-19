package com.baidu.speech.utils.auth;

import android.content.Context;
import com.baidu.speech.core.BDSSDKLoader;
import com.baidu.speech.utils.AsrError;
import com.baidu.speech.utils.LogUtil;
import com.baidu.speech.utils.Policy;
import com.baidu.speech.utils.Utility;
import com.tencent.connect.common.Constants;
import java.io.File;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

/* loaded from: classes.dex */
public class OfflineAuth implements IMemorizable<OfflineAuth, OfflineResult> {
    private static final String TAG = "OfflineAuth";
    private Context context;
    private String mAppCode;
    private String mAuthSN;
    private String mLicenseFilePath;
    private final int downloadLicenseFailureInvalidSN = 100017;
    private final int offlineEngineDownloadLicenseFailure = 100019;

    public static class OfflineResult implements IMResult {
        private static final int CODE_TEMP_LICENSE_MIN = 10000;
        private static final int CODE_VERIFY_OK_MIN = 0;
        private static final int CUID_UNMATCH = -4;
        private static final int INVALID_LICENSE = -8;
        private static final int OFFICIAL_LICENSE_EXPIRED = -5;
        private static final int PACKAGE_NAME_UNMATCH = -2;
        private static final int PLATFORM_UNMATCH = -7;
        private static final int SIGN_OR_CODE_UNMATCH = -3;
        private static final int TEMP_LICENSE_EXPIRED = -10;
        private static final int WILL_EXPIRED_AFTER_A_MONTH = -6;
        private Context context;
        private String mAppId;
        private String mAuthSN;
        private int mError;
        private String mLicenseFilePath;
        private int mVerifyResult = -1;
        private int mDownloadLicenseResult = -1;

        public String getAppId() {
            return this.mAppId;
        }

        public String getAuthSN() {
            return this.mAuthSN;
        }

        public int getDownloadLicenseResult() {
            return this.mDownloadLicenseResult;
        }

        public int getError() {
            return this.mError;
        }

        public int getLeftValidDays() {
            int i = this.mVerifyResult;
            if (i >= 10000) {
                return i - 10000;
            }
            return 0;
        }

        public String getLicenseFilePath() {
            return this.mLicenseFilePath;
        }

        public String getNotifyMessage() {
            if (isValidOfficial()) {
                return "valid official";
            }
            if (isValidTemp()) {
                return "valid temp";
            }
            switch (this.mVerifyResult) {
                case -10:
                    return "temp license expired";
                case Constants.ERROR_HTTPSTATUS_ERROR /* -9 */:
                default:
                    return "not a valid result";
                case -8:
                    return "license not exist or invalid license";
                case -7:
                    return "platform unmatched";
                case -6:
                    return "will expire after a month";
                case -5:
                    return "official license expired";
                case -4:
                    return "cuid unmatched";
                case -3:
                    return "sign or appcode unmatched";
                case -2:
                    return "package name unmatched";
            }
        }

        public int getVerifyResult() {
            return this.mVerifyResult;
        }

        public boolean isOfficialExpired() {
            int i = this.mVerifyResult;
            return i == -5 || i == -6;
        }

        @Override // com.baidu.speech.utils.auth.IMResult
        public boolean isValid() {
            LogUtil.d(OfflineAuth.TAG, "isValid begin");
            if (StringTool.isEmpty(this.mLicenseFilePath) || !new File(this.mLicenseFilePath).exists()) {
                return false;
            }
            String strUid = Policy.uid(this.context);
            String packageName = Utility.getPackageName(this.context);
            byte[] bArr = new byte[128];
            LogUtil.d(OfflineAuth.TAG, "verify license before ");
            this.mVerifyResult = BDSSDKLoader.bdVerifyLicense(this.context, this.mAppId, strUid, this.mAuthSN, packageName, this.mLicenseFilePath, bArr);
            LogUtil.d(OfflineAuth.TAG, "verify result=" + this.mVerifyResult);
            LogUtil.d(OfflineAuth.TAG, "get appIdStr=" + new String(bArr));
            return this.mVerifyResult >= 0;
        }

        public boolean isValidOfficial() {
            int i = this.mVerifyResult;
            return i >= 0 && i < 10000;
        }

        public boolean isValidTemp() {
            return this.mVerifyResult >= 10000;
        }

        public void setAppId(String str) {
            this.mAppId = str;
        }

        public void setAuthSN(String str) {
            this.mAuthSN = str;
        }

        public void setContext(Context context) {
            this.context = context;
        }

        public void setDownloadLicenseResult(int i) {
            this.mDownloadLicenseResult = i;
        }

        public void setError(int i) {
            LogUtil.d(OfflineAuth.TAG, "this=" + this + "--error=" + AsrError.getDescFromCode(this.mError));
            this.mError = i;
        }

        public void setLicenseFilePath(String str) {
            this.mLicenseFilePath = str;
        }

        public void setVerifyResult(int i) {
            this.mVerifyResult = i;
        }
    }

    @Override // java.util.concurrent.Callable
    public OfflineResult call() throws Exception {
        OfflineResult offlineResult = new OfflineResult();
        offlineResult.setContext(this.context);
        offlineResult.setLicenseFilePath(this.mLicenseFilePath);
        offlineResult.setAppId(this.mAppCode);
        offlineResult.setAuthSN(this.mAuthSN);
        if (!offlineResult.isValid()) {
            long j = SharedPreferencesUtils.getLong(this.context, "getLicense_expires", 0L);
            long j2 = SharedPreferencesUtils.getLong(this.context, "getLicense_time", 0L);
            int iIntValue = -1;
            int i = SharedPreferencesUtils.getInt(this.context, "getLicense_err_no", -1);
            String string = SharedPreferencesUtils.getString(this.context, "SN", "");
            long jCurrentTimeMillis = System.currentTimeMillis() - j2;
            if (string.equals(this.mAuthSN) && ((i == -1006 || i == -1007 || i == -1008 || i == -1011) && jCurrentTimeMillis <= 86400000)) {
                offlineResult.setError(100017);
                return offlineResult;
            }
            if (jCurrentTimeMillis > j) {
                try {
                    FutureTask futureTask = new FutureTask(new GetTtsLicenseWork(this.context, this.mAppCode, this.mLicenseFilePath, this.mAuthSN));
                    new Thread(futureTask).start();
                    iIntValue = ((Integer) futureTask.get(2000L, TimeUnit.MILLISECONDS)).intValue();
                } catch (InterruptedException e) {
                    LogUtil.d(TAG, e.toString());
                } catch (ExecutionException e2) {
                    LogUtil.d(TAG, e2.getCause().toString());
                } catch (TimeoutException e3) {
                    LogUtil.d(TAG, e3.toString());
                }
            }
            LogUtil.d(TAG, "- downloadLicense ret = " + iIntValue);
            offlineResult.setDownloadLicenseResult(iIntValue);
            if (iIntValue < 0) {
                offlineResult.setError(100019);
            } else {
                offlineResult.isValid();
            }
        }
        return offlineResult;
    }

    @Override // java.lang.Comparable
    public int compareTo(OfflineAuth offlineAuth) {
        return (StringTool.isEqual(this.mAppCode, offlineAuth.getAppCode()) && StringTool.isEqual(this.mLicenseFilePath, offlineAuth.getLicenseFilePath())) ? 0 : 1;
    }

    public String getAppCode() {
        return this.mAppCode;
    }

    public String getAuthSN() {
        return this.mAuthSN;
    }

    public String getLicenseFilePath() {
        return this.mLicenseFilePath;
    }

    public void setAppCode(String str) {
        this.mAppCode = str;
    }

    public void setAuthSN(String str) {
        this.mAuthSN = str;
    }

    public void setContext(Context context) {
        this.context = context;
    }

    public void setLicenseFilePath(String str) {
        this.mLicenseFilePath = str;
    }
}
