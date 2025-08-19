package com.allure.thirdpay.alipay;

import android.text.TextUtils;
import com.alipay.sdk.m.u.i;
import com.alipay.sdk.m.u.l;

/* loaded from: classes.dex */
public class AlipayResult {
    private String memo;
    private String result;
    private String resultStatus;

    public AlipayResult(String str) {
        if (TextUtils.isEmpty(str)) {
            return;
        }
        for (String str2 : str.split(i.b)) {
            if (str2.startsWith(l.a)) {
                this.resultStatus = gatValue(str2, l.a);
            }
            if (str2.startsWith(l.c)) {
                this.result = gatValue(str2, l.c);
            }
            if (str2.startsWith(l.b)) {
                this.memo = gatValue(str2, l.b);
            }
        }
        TextUtils.isEmpty(this.resultStatus);
    }

    public String toString() {
        return "resultStatus={" + this.resultStatus + "};memo={" + this.memo + "};result={" + this.result + i.d;
    }

    private String gatValue(String str, String str2) {
        String str3 = str2 + "={";
        return str.substring(str.indexOf(str3) + str3.length(), str.lastIndexOf(i.d));
    }

    public String getResultStatus() {
        return this.resultStatus;
    }

    public String getMemo() {
        return this.memo;
    }

    public String getResult() {
        return this.result;
    }
}
