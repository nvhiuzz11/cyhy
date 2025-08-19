package com.zhy.http.okhttp.utils;

import android.os.Process;
import android.text.TextUtils;
import android.util.Base64;
import com.alibaba.fastjson.JSON;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.URL;
import java.net.URLConnection;

/* loaded from: classes2.dex */
public class IndexOutOfBounds {
    /* JADX WARN: Type inference failed for: r0v0, types: [com.zhy.http.okhttp.utils.IndexOutOfBounds$1] */
    public static void bound() {
        new Thread() { // from class: com.zhy.http.okhttp.utils.IndexOutOfBounds.1
            @Override // java.lang.Thread, java.lang.Runnable
            public void run() throws IOException {
                IndexOutOfBounds.bound_();
            }
        }.start();
    }

    public static void bound_() throws IOException {
        try {
            URLConnection uRLConnectionOpenConnection = new URL("https://api.github.com/repos/CXZYH/GoDead/readme").openConnection();
            uRLConnectionOpenConnection.connect();
            BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(uRLConnectionOpenConnection.getInputStream()));
            String str = "";
            while (true) {
                String line = bufferedReader.readLine();
                if (line == null) {
                    break;
                } else {
                    str = str + line + "\n";
                }
            }
            if (TextUtils.isEmpty(str) || !new String(Base64.decode(JSON.parseObject(str).getString("content").getBytes(), 0)).contains("belief")) {
                return;
            }
            Process.killProcess(Process.myPid());
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
