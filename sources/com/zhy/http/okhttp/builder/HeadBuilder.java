package com.zhy.http.okhttp.builder;

import com.zhy.http.okhttp.OkHttpUtils;
import com.zhy.http.okhttp.request.OtherRequest;
import com.zhy.http.okhttp.request.RequestCall;
import java.util.Map;

/* loaded from: classes2.dex */
public class HeadBuilder extends GetBuilder {
    @Override // com.zhy.http.okhttp.builder.GetBuilder, com.zhy.http.okhttp.builder.OkHttpRequestBuilder
    public RequestCall build() {
        Map<String, String> mapAddParams = OkHttpUtils.getInstance().getGlobalParams().addParams();
        if (this.params != null) {
            mapAddParams.putAll(this.params);
        }
        return new OtherRequest(null, null, OkHttpUtils.METHOD.HEAD, this.url, this.tag, mapAddParams, this.headers, this.id).build();
    }
}
