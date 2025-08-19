package com.allure.thirdlogin.util;

import android.os.Handler;
import java.util.Map;
import org.json.JSONException;
import org.json.JSONObject;

/* loaded from: classes.dex */
public class NetUtils {

    public interface HttpResponseCallBack {
        void onFailure();

        void onSuccess(JSONObject jSONObject);
    }

    public static void doPost(final String str, final Map<String, String> map, final HttpResponseCallBack httpResponseCallBack) {
        final Handler handler = new Handler();
        new Thread(new Runnable() { // from class: com.allure.thirdlogin.util.NetUtils.1
            @Override // java.lang.Runnable
            public void run() throws Throwable {
                final String strPost = NetUtils.post(str, map, null);
                handler.post(new Runnable() { // from class: com.allure.thirdlogin.util.NetUtils.1.1
                    @Override // java.lang.Runnable
                    public void run() {
                        if (strPost == null) {
                            httpResponseCallBack.onFailure();
                            return;
                        }
                        try {
                            httpResponseCallBack.onSuccess(new JSONObject(strPost));
                        } catch (JSONException unused) {
                            httpResponseCallBack.onFailure();
                        }
                    }
                });
            }
        }).start();
    }

    public static void doPost(final String str, final Map<String, String> map, final Map<String, String> map2, final HttpResponseCallBack httpResponseCallBack) {
        final Handler handler = new Handler();
        new Thread(new Runnable() { // from class: com.allure.thirdlogin.util.NetUtils.2
            @Override // java.lang.Runnable
            public void run() throws Throwable {
                final String strPost = NetUtils.post(str, map, map2);
                handler.post(new Runnable() { // from class: com.allure.thirdlogin.util.NetUtils.2.1
                    @Override // java.lang.Runnable
                    public void run() {
                        if (strPost == null) {
                            httpResponseCallBack.onFailure();
                            return;
                        }
                        try {
                            httpResponseCallBack.onSuccess(new JSONObject(strPost));
                        } catch (JSONException unused) {
                            httpResponseCallBack.onFailure();
                        }
                    }
                });
            }
        }).start();
    }

    public static void doGet(final String str, final HttpResponseCallBack httpResponseCallBack) {
        final Handler handler = new Handler();
        new Thread(new Runnable() { // from class: com.allure.thirdlogin.util.NetUtils.3
            @Override // java.lang.Runnable
            public void run() throws Throwable {
                final String str2 = NetUtils.get(str);
                handler.post(new Runnable() { // from class: com.allure.thirdlogin.util.NetUtils.3.1
                    @Override // java.lang.Runnable
                    public void run() {
                        if (str2 == null) {
                            httpResponseCallBack.onFailure();
                            return;
                        }
                        try {
                            httpResponseCallBack.onSuccess(new JSONObject(str2));
                        } catch (JSONException unused) {
                            httpResponseCallBack.onFailure();
                        }
                    }
                });
            }
        }).start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Removed duplicated region for block: B:59:0x0247  */
    /* JADX WARN: Type inference failed for: r2v1 */
    /* JADX WARN: Type inference failed for: r2v2, types: [java.net.HttpURLConnection] */
    /* JADX WARN: Type inference failed for: r2v3 */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public static java.lang.String post(java.lang.String r16, java.util.Map<java.lang.String, java.lang.String> r17, java.util.Map<java.lang.String, java.lang.String> r18) throws java.lang.Throwable {
        /*
            Method dump skipped, instructions count: 587
            To view this dump change 'Code comments level' option to 'DEBUG'
        */
        throw new UnsupportedOperationException("Method not decompiled: com.allure.thirdlogin.util.NetUtils.post(java.lang.String, java.util.Map, java.util.Map):java.lang.String");
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Removed duplicated region for block: B:30:0x007d  */
    /* JADX WARN: Type inference failed for: r6v0, types: [java.lang.String] */
    /* JADX WARN: Type inference failed for: r6v2 */
    /* JADX WARN: Type inference failed for: r6v4, types: [java.net.HttpURLConnection] */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public static java.lang.String get(java.lang.String r6) throws java.lang.Throwable {
        /*
            r0 = 0
            java.net.URL r1 = new java.net.URL     // Catch: java.lang.Throwable -> L6a java.lang.Exception -> L6f
            r1.<init>(r6)     // Catch: java.lang.Throwable -> L6a java.lang.Exception -> L6f
            java.net.URLConnection r6 = r1.openConnection()     // Catch: java.lang.Throwable -> L6a java.lang.Exception -> L6f
            java.net.HttpURLConnection r6 = (java.net.HttpURLConnection) r6     // Catch: java.lang.Throwable -> L6a java.lang.Exception -> L6f
            java.lang.String r1 = "GET"
            r6.setRequestMethod(r1)     // Catch: java.lang.Exception -> L68 java.lang.Throwable -> L7a
            r1 = 5000(0x1388, float:7.006E-42)
            r6.setReadTimeout(r1)     // Catch: java.lang.Exception -> L68 java.lang.Throwable -> L7a
            r1 = 10000(0x2710, float:1.4013E-41)
            r6.setConnectTimeout(r1)     // Catch: java.lang.Exception -> L68 java.lang.Throwable -> L7a
            int r1 = r6.getResponseCode()     // Catch: java.lang.Exception -> L68 java.lang.Throwable -> L7a
            r2 = 200(0xc8, float:2.8E-43)
            if (r1 != r2) goto L4f
            java.io.InputStream r1 = r6.getInputStream()     // Catch: java.lang.Exception -> L68 java.lang.Throwable -> L7a
            java.io.BufferedReader r2 = new java.io.BufferedReader     // Catch: java.lang.Exception -> L68 java.lang.Throwable -> L7a
            java.io.InputStreamReader r3 = new java.io.InputStreamReader     // Catch: java.lang.Exception -> L68 java.lang.Throwable -> L7a
            r3.<init>(r1)     // Catch: java.lang.Exception -> L68 java.lang.Throwable -> L7a
            r2.<init>(r3)     // Catch: java.lang.Exception -> L68 java.lang.Throwable -> L7a
            java.lang.StringBuilder r3 = new java.lang.StringBuilder     // Catch: java.lang.Exception -> L68 java.lang.Throwable -> L7a
            r3.<init>()     // Catch: java.lang.Exception -> L68 java.lang.Throwable -> L7a
        L36:
            java.lang.String r4 = r2.readLine()     // Catch: java.lang.Exception -> L68 java.lang.Throwable -> L7a
            if (r4 == 0) goto L40
            r3.append(r4)     // Catch: java.lang.Exception -> L68 java.lang.Throwable -> L7a
            goto L36
        L40:
            if (r1 == 0) goto L45
            r1.close()     // Catch: java.lang.Exception -> L68 java.lang.Throwable -> L7a
        L45:
            java.lang.String r0 = r3.toString()     // Catch: java.lang.Exception -> L68 java.lang.Throwable -> L7a
            if (r6 == 0) goto L4e
            r6.disconnect()
        L4e:
            return r0
        L4f:
            android.accounts.NetworkErrorException r2 = new android.accounts.NetworkErrorException     // Catch: java.lang.Exception -> L68 java.lang.Throwable -> L7a
            java.lang.StringBuilder r3 = new java.lang.StringBuilder     // Catch: java.lang.Exception -> L68 java.lang.Throwable -> L7a
            r3.<init>()     // Catch: java.lang.Exception -> L68 java.lang.Throwable -> L7a
            java.lang.String r4 = "response status is "
            java.lang.StringBuilder r3 = r3.append(r4)     // Catch: java.lang.Exception -> L68 java.lang.Throwable -> L7a
            java.lang.StringBuilder r1 = r3.append(r1)     // Catch: java.lang.Exception -> L68 java.lang.Throwable -> L7a
            java.lang.String r1 = r1.toString()     // Catch: java.lang.Exception -> L68 java.lang.Throwable -> L7a
            r2.<init>(r1)     // Catch: java.lang.Exception -> L68 java.lang.Throwable -> L7a
            throw r2     // Catch: java.lang.Exception -> L68 java.lang.Throwable -> L7a
        L68:
            r1 = move-exception
            goto L71
        L6a:
            r6 = move-exception
            r5 = r0
            r0 = r6
            r6 = r5
            goto L7b
        L6f:
            r1 = move-exception
            r6 = r0
        L71:
            r1.printStackTrace()     // Catch: java.lang.Throwable -> L7a
            if (r6 == 0) goto L79
            r6.disconnect()
        L79:
            return r0
        L7a:
            r0 = move-exception
        L7b:
            if (r6 == 0) goto L80
            r6.disconnect()
        L80:
            throw r0
        */
        throw new UnsupportedOperationException("Method not decompiled: com.allure.thirdlogin.util.NetUtils.get(java.lang.String):java.lang.String");
    }
}
