package com.hyll.Cmd;

import com.hyll.Utils.ErrorCode;
import com.hyll.Utils.UtilsMsg;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.SocketTimeoutException;
import java.net.URL;
import java.net.UnknownHostException;
import java.util.NoSuchElementException;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;

/* loaded from: classes2.dex */
public class ConfigHttps {
    private static BlockingQueue<CmdRequest> _bq = new ArrayBlockingQueue(30);
    private static HttpsThread _conn;

    public static void Execute() {
    }

    public static synchronized int putRequest(CmdRequest cmdRequest) {
        if (_conn != null) {
            return 0;
        }
        HttpsThread httpsThread = new HttpsThread(cmdRequest);
        _conn = httpsThread;
        httpsThread.start();
        return 0;
    }

    public static CmdRequest getRequest() {
        try {
            return _bq.take();
        } catch (InterruptedException e) {
            e.printStackTrace();
            return null;
        } catch (NoSuchElementException e2) {
            e2.printStackTrace();
            return null;
        }
    }

    public static class HttpsThread extends Thread {
        private CmdRequest _req;

        private void GetHttps() {
        }

        public HttpsThread(CmdRequest cmdRequest) {
            this._req = cmdRequest;
        }

        @Override // java.lang.Thread, java.lang.Runnable
        public void run() {
            HttpsThread unused = ConfigHttps._conn = null;
        }

        private void GetHttp() throws IOException {
            try {
                HttpURLConnection httpURLConnection = (HttpURLConnection) new URL(this._req._domain).openConnection();
                httpURLConnection.setConnectTimeout(5000);
                httpURLConnection.getInputStream();
                BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(httpURLConnection.getInputStream()));
                StringBuffer stringBuffer = new StringBuffer();
                while (true) {
                    String line = bufferedReader.readLine();
                    if (line != null) {
                        stringBuffer.append(line);
                    } else {
                        UtilsMsg.process(this._req, null, 0, stringBuffer.toString());
                        return;
                    }
                }
            } catch (SocketTimeoutException unused) {
                UtilsMsg.process(this._req, null, 1, ErrorCode.EX_BT_READ_TIMEOUT);
            } catch (UnknownHostException e) {
                UtilsMsg.process(this._req, null, 1, ErrorCode.EX_NETWORK_CLIENT);
                e.printStackTrace();
            } catch (Exception e2) {
                UtilsMsg.process(this._req, null, 1, ErrorCode.SUCCESS);
                e2.printStackTrace();
            }
        }
    }
}
