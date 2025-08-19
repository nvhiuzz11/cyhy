package com.zhy.http.okhttp.intercepter;

import com.zhy.http.okhttp.utils.Utils;
import java.io.IOException;
import okhttp3.Interceptor;
import okhttp3.Response;

/* loaded from: classes2.dex */
public class NetInterceptor implements Interceptor {
    @Override // okhttp3.Interceptor
    public Response intercept(Interceptor.Chain chain) throws IOException {
        if (!Utils.isConnected()) {
            throw new NoNetWorkException();
        }
        return chain.proceed(chain.request());
    }
}
