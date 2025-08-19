package com.hyll.Cmd;

import android.os.Handler;
import com.hyll.Activity.MainActivity;
import com.hyll.Utils.Distribute;
import com.hyll.Utils.FileLoader;
import com.hyll.Utils.Server;
import com.hyll.Utils.UtilsField;
import com.hyll.Utils.UtilsFile;
import com.hyll.Utils.UtilsTips;
import com.hyll.export.UtilsDialog;
import com.tencent.connect.common.Constants;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;

/* loaded from: classes2.dex */
public class CashHttp {
    private static HttpsThread _conn;

    public static void postCash() {
        new HttpsThread().start();
    }

    public static class HttpsThread extends Thread {
        @Override // java.lang.Thread, java.lang.Runnable
        public void run() {
            postCrash();
        }

        private boolean postCrash() {
            String catchPath;
            int i;
            try {
                UtilsDialog.showWaiting();
                catchPath = UtilsFile.getCatchPath(Distribute.distribute());
            } catch (Exception e) {
                UtilsDialog.hideWaiting();
                UtilsDialog.showAlert("send failed", (Handler) null);
                e.printStackTrace();
            }
            if (catchPath != null && !catchPath.isEmpty()) {
                File file = new File(catchPath, "ble.log");
                char[] cArr = new char[4096];
                StringBuffer stringBuffer = new StringBuffer();
                BufferedReader bufferedReader = new BufferedReader(new FileReader(file));
                do {
                    i = bufferedReader.read(cArr);
                    if (i > 0) {
                        stringBuffer.append(cArr, 0, i);
                    }
                    if (i < 4096) {
                        i = 0;
                    }
                } while (i > 0);
                String str = ("dis:" + Distribute.getDistribute() + " ver:" + Distribute.getAppVersion() + " tid:" + UtilsField.tid() + "\n") + stringBuffer.toString();
                if (!str.isEmpty()) {
                    httpPOST(str);
                    MainActivity._mainAct.runOnUiThread(new Runnable() { // from class: com.hyll.Cmd.CashHttp.HttpsThread.1
                        @Override // java.lang.Runnable
                        public void run() {
                            UtilsTips.showTips("Sending......");
                        }
                    });
                }
                return false;
            }
            return false;
        }

        private boolean postCrashBackground() {
            String path;
            int i;
            try {
                path = FileLoader.getPath();
            } catch (Exception e) {
                e.printStackTrace();
            }
            if (path != null && !path.isEmpty()) {
                File file = new File(path, "ble.log");
                char[] cArr = new char[4096];
                StringBuffer stringBuffer = new StringBuffer();
                BufferedReader bufferedReader = new BufferedReader(new FileReader(file));
                do {
                    i = bufferedReader.read(cArr);
                    if (i > 0) {
                        stringBuffer.append(cArr, 0, i);
                    }
                    if (i < 4096) {
                        i = 0;
                    }
                } while (i > 0);
                String string = stringBuffer.toString();
                if (!string.isEmpty()) {
                    httpPOST(string);
                    MainActivity._mainAct.runOnUiThread(new Runnable() { // from class: com.hyll.Cmd.CashHttp.HttpsThread.2
                        @Override // java.lang.Runnable
                        public void run() {
                            UtilsDialog.hideWaiting();
                            UtilsDialog.showAlert("lang.ble.alert.sendlog", (Handler) null);
                        }
                    });
                }
                return false;
            }
            return false;
        }

        private void getFiles(ArrayList<File> arrayList, String str) {
            File[] fileArrListFiles = new File(str).listFiles();
            if (fileArrListFiles != null) {
                for (File file : fileArrListFiles) {
                    if (file.isFile() && file.getName().substring(0, 5).compareTo("crash") == 0) {
                        arrayList.add(file);
                    }
                }
            }
        }

        private void httpPOST(String str) throws IOException {
            try {
                HttpURLConnection httpURLConnection = (HttpURLConnection) new URL(Server.getPortLog()).openConnection();
                httpURLConnection.setDoOutput(true);
                httpURLConnection.setDoInput(true);
                httpURLConnection.setUseCaches(false);
                httpURLConnection.setRequestMethod(Constants.HTTP_POST);
                byte[] bytes = str.getBytes();
                OutputStream outputStream = httpURLConnection.getOutputStream();
                outputStream.write(bytes);
                outputStream.close();
                if (200 != httpURLConnection.getResponseCode()) {
                    return;
                }
                StringBuffer stringBuffer = new StringBuffer();
                BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(httpURLConnection.getInputStream()));
                while (true) {
                    String line = bufferedReader.readLine();
                    if (line != null) {
                        stringBuffer.append(line).append("\n");
                    } else {
                        bufferedReader.close();
                        MainActivity._mainAct.runOnUiThread(new Runnable() { // from class: com.hyll.Cmd.CashHttp.HttpsThread.3
                            @Override // java.lang.Runnable
                            public void run() {
                                UtilsDialog.hideWaiting();
                                UtilsDialog.showAlert("lang.ble.alert.sendlog", (Handler) null);
                            }
                        });
                        return;
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
                UtilsDialog.hideWaiting();
            }
        }
    }
}
