package com.baidu.speech.core;

import android.text.TextUtils;
import android.util.Log;
import com.baidu.speech.utils.AsrError;
import com.baidu.speech.utils.CommonParam;
import java.io.DataInputStream;
import java.io.EOFException;
import java.io.IOException;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.Proxy;
import java.net.URL;
import java.security.KeyManagementException;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import javax.net.ssl.HostnameVerifier;
import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSession;
import javax.net.ssl.SSLSocketFactory;

/* loaded from: classes.dex */
public class BDSHttpRequestMaker {
    private static final String BACKUP_URL_NORTH = "119.75.222.172";
    private static final String BACKUP_URL_SOUTH = "182.61.62.25";
    private static final int CONNECTION_TIMEOUT = 3;
    private static final String TAG = "BDSHttpRequestMaker";
    private static final int TIMEOUT_DURATION = 10;
    private static final int TYPE_DOWNLOAD_FINAL = 241;
    private static final int TYPE_DOWNLOAD_FINISH = 243;
    private static final int TYPE_DOWNLOAD_PARTIAL = 240;
    private static final int TYPE_DOWNLOAD_THIRD_DATA = 242;
    private static final int TYPE_UPLOAD_AUDIO = 1;
    private static final int TYPE_UPLOAD_CANCEL = 4;
    private static final int TYPE_UPLOAD_FINISH = 3;
    private static final int TYPE_UPLOAD_PARAM = 0;
    private static final int TYPE_UPLOAD_THIRD_DATA = 2;
    private String mNorthDownUrl;
    private String mNorthUpUrl;
    private String mSouthDownUrl;
    private String mSouthUpUrl;
    private static final Boolean DEBUG = false;
    private static SSLContext sSSLContext = null;
    private static String mHostIp = "";
    private static SSLSocketFactory defaultSslFactory = HttpsURLConnection.getDefaultSSLSocketFactory();
    private static HostnameVerifier defaulthostVerifier = HttpsURLConnection.getDefaultHostnameVerifier();
    private boolean mRetriedNorth = false;
    private boolean mRetriedSouth = false;
    private final int CONNECTION_STATUS_INIT = 0;
    private final int CONNECTION_STATUS_WORKING = 1;
    private final int CONNECTION_STATUS_CLOSE = 2;
    private HttpURLConnection mUploadConnection = null;
    private HttpURLConnection mDownloadConnection = null;
    private OutputStream mUploadOutputStream = null;
    private DataInputStream mDownloadInputStream = null;
    private int mUploadConnctionStatus = 0;
    private int mDownloadConnectionStatus = 0;
    private MyUploadThread mUploadThread = new MyUploadThread();
    private ArrayList<BDSHTTPResponse> mErrorArray = new ArrayList<>();
    private boolean mUploadedData = false;
    private boolean mAgentUpload = false;
    private boolean mAgentDownload = false;
    final HostnameVerifier DO_NOT_VERIFY = new HostnameVerifier() { // from class: com.baidu.speech.core.BDSHttpRequestMaker.1
        @Override // javax.net.ssl.HostnameVerifier
        public boolean verify(String str, SSLSession sSLSession) {
            String strConvertHostname = BDSHttpRequestMaker.convertHostname(str);
            if (TextUtils.isEmpty(strConvertHostname)) {
                return false;
            }
            if (Log.isLoggable(BDSHttpRequestMaker.TAG, 3) || BDSHttpRequestMaker.DEBUG.booleanValue()) {
                BDSHttpRequestMaker.this.logD(BDSHttpRequestMaker.TAG, "hostname : " + str + " verifyUrl : " + strConvertHostname);
            }
            return strConvertHostname.equals("vse.baidu.com") || strConvertHostname.equals("vop.baidu.com") || strConvertHostname.equals("openapi.baidu.com") || strConvertHostname.equals("audiotest.baidu.com") || strConvertHostname.equals(BDSHttpRequestMaker.BACKUP_URL_NORTH) || strConvertHostname.equals(BDSHttpRequestMaker.BACKUP_URL_SOUTH) || strConvertHostname.equals("httpsdns.baidu.com") || strConvertHostname.equals("upl.baidu.com") || strConvertHostname.contains(".baidu.");
        }
    };

    private class AudioData {
        public byte[] mData;
        public boolean mIsLast;
        public int mType;

        public AudioData(int i, byte[] bArr, boolean z) {
            this.mType = i;
            this.mIsLast = z;
            int length = bArr.length + 1;
            byte[] bArr2 = {(byte) i};
            byte[] bArr3 = new byte[length + 4];
            this.mData = bArr3;
            System.arraycopy(new byte[]{(byte) (length & 255), (byte) ((length >> 8) & 255), (byte) ((length >> 16) & 255), (byte) (length >> 24)}, 0, bArr3, 0, 4);
            System.arraycopy(bArr2, 0, this.mData, 4, 1);
            System.arraycopy(bArr, 0, this.mData, 5, bArr.length);
            if (Log.isLoggable(BDSHttpRequestMaker.TAG, 3) || BDSHttpRequestMaker.DEBUG.booleanValue()) {
                BDSHttpRequestMaker.this.logI(BDSHttpRequestMaker.TAG, "AudioData : mType = " + this.mType + " | mIsLast = " + this.mIsLast + " | mData = " + this.mData.length);
            }
        }
    }

    private class MyDownloadThread extends Thread {
        private MyDownloadThread() {
        }

        @Override // java.lang.Thread, java.lang.Runnable
        public void run() {
        }
    }

    private class MyUploadThread extends Thread {
        private MyUploadThread() {
        }

        @Override // java.lang.Thread, java.lang.Runnable
        public void run() {
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static String convertHostname(String str) {
        return (str.equals("vse.baidu.com") || str.equals("vop.baidu.com") || str.equals("openapi.baidu.com") || str.equals("upl.baidu.com") || !str.equals(mHostIp)) ? str : CommonParam.REQUEST_URL;
    }

    private void generateBackupUrls(String str, int i) {
        if (1 == i) {
            this.mNorthUpUrl = str.replace(mHostIp, BACKUP_URL_NORTH);
            this.mSouthUpUrl = str.replace(mHostIp, BACKUP_URL_SOUTH);
        } else if (2 == i) {
            this.mNorthDownUrl = str.replace(mHostIp, BACKUP_URL_NORTH);
            this.mSouthDownUrl = str.replace(mHostIp, BACKUP_URL_SOUTH);
        }
    }

    public static BDSHttpRequestMaker newRequestMaker() throws NoSuchAlgorithmException, KeyManagementException {
        if (sSSLContext == null) {
            try {
                SSLContext sSLContext = SSLContext.getInstance("TLS");
                sSSLContext = sSLContext;
                sSLContext.init(null, null, null);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return new BDSHttpRequestMaker();
    }

    private Proxy setAgent() {
        String str = CommonParam.AGENT_URL;
        if (str == "") {
            return null;
        }
        try {
            URL url = new URL(str);
            Log.e(TAG, "ip: " + InetAddress.getByName(url.getHost()).getHostAddress() + " port: " + url.getPort());
            return new Proxy(Proxy.Type.HTTP, new InetSocketAddress(url.getHost(), url.getPort()));
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    public void cancelRequest() {
        try {
            this.mAgentDownload = false;
            this.mAgentUpload = false;
            HttpURLConnection httpURLConnection = this.mUploadConnection;
            if (httpURLConnection != null) {
                httpURLConnection.disconnect();
                this.mUploadConnection = null;
            }
            HttpURLConnection httpURLConnection2 = this.mDownloadConnection;
            if (httpURLConnection2 != null) {
                httpURLConnection2.disconnect();
                this.mDownloadConnection = null;
            }
        } catch (Exception e) {
            e.printStackTrace();
            Log.e(TAG, "BDSHttpRequestMaker cancelRequest exception");
        }
    }

    void logD(String str, String str2) {
        Log.d(str, str2 + " &" + Integer.toHexString(hashCode()) + ", ");
    }

    void logI(String str, String str2) {
        Log.i(str, str2 + " &" + Integer.toHexString(hashCode()) + ", ");
    }

    void logW(String str, String str2) {
        Log.w(str, str2 + " &" + Integer.toHexString(hashCode()) + ", ");
    }

    /* JADX WARN: Code restructure failed: missing block: B:80:0x0259, code lost:
    
        if (r13 == null) goto L245;
     */
    /* JADX WARN: Code restructure failed: missing block: B:81:0x025b, code lost:
    
        r13.disconnect();
     */
    /* JADX WARN: Code restructure failed: missing block: B:82:0x025e, code lost:
    
        r9.close();
     */
    /* JADX WARN: Code restructure failed: missing block: B:84:0x0262, code lost:
    
        r0 = move-exception;
     */
    /* JADX WARN: Code restructure failed: missing block: B:85:0x0263, code lost:
    
        r0.printStackTrace();
     */
    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Removed duplicated region for block: B:143:0x0303  */
    /* JADX WARN: Removed duplicated region for block: B:150:0x0313 A[Catch: IOException -> 0x026c, TRY_ENTER, TRY_LEAVE, TryCatch #5 {IOException -> 0x026c, blocks: (B:86:0x0267, B:182:0x039a, B:150:0x0313, B:196:0x03c0), top: B:222:0x004d }] */
    /* JADX WARN: Removed duplicated region for block: B:157:0x0329 A[Catch: all -> 0x03c4, TryCatch #21 {all -> 0x03c4, blocks: (B:155:0x0322, B:157:0x0329, B:159:0x0336, B:173:0x0361, B:141:0x02e0, B:187:0x03a4), top: B:232:0x0322 }] */
    /* JADX WARN: Removed duplicated region for block: B:189:0x03b0  */
    /* JADX WARN: Removed duplicated region for block: B:196:0x03c0 A[Catch: IOException -> 0x026c, TRY_ENTER, TRY_LEAVE, TryCatch #5 {IOException -> 0x026c, blocks: (B:86:0x0267, B:182:0x039a, B:150:0x0313, B:196:0x03c0), top: B:222:0x004d }] */
    /* JADX WARN: Removed duplicated region for block: B:201:0x03c8  */
    /* JADX WARN: Removed duplicated region for block: B:213:0x03b5 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:235:0x03cd A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:241:0x0308 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:247:0x03d8 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:254:0x0259 A[EDGE_INSN: B:254:0x0259->B:80:0x0259 BREAK  A[LOOP:0: B:8:0x0026->B:172:0x0354], SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:257:0x0361 A[SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:263:0x0121 A[EDGE_INSN: B:263:0x0121->B:53:0x0121 BREAK  A[LOOP:2: B:49:0x010f->B:52:0x0119], SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:264:? A[SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:43:0x00f2  */
    /* JADX WARN: Removed duplicated region for block: B:52:0x0119 A[Catch: IOException -> 0x0273, all -> 0x0275, Exception -> 0x0278, SocketTimeoutException -> 0x0280, LOOP:2: B:49:0x010f->B:52:0x0119, LOOP_END, TryCatch #1 {IOException -> 0x0273, blocks: (B:50:0x0112, B:52:0x0119, B:53:0x0121, B:55:0x0193, B:58:0x01c4, B:60:0x01d3, B:65:0x01e8, B:67:0x01f6, B:68:0x020d, B:70:0x0213, B:73:0x0225, B:75:0x022e, B:77:0x0243, B:78:0x0251, B:64:0x01db, B:57:0x019b), top: B:215:0x0112 }] */
    /* JADX WARN: Removed duplicated region for block: B:57:0x019b A[Catch: IOException -> 0x0273, all -> 0x0275, Exception -> 0x0278, SocketTimeoutException -> 0x0280, TRY_LEAVE, TryCatch #1 {IOException -> 0x0273, blocks: (B:50:0x0112, B:52:0x0119, B:53:0x0121, B:55:0x0193, B:58:0x01c4, B:60:0x01d3, B:65:0x01e8, B:67:0x01f6, B:68:0x020d, B:70:0x0213, B:73:0x0225, B:75:0x022e, B:77:0x0243, B:78:0x0251, B:64:0x01db, B:57:0x019b), top: B:215:0x0112 }] */
    /* JADX WARN: Removed duplicated region for block: B:60:0x01d3 A[Catch: Exception -> 0x01d9, IOException -> 0x0273, all -> 0x0275, SocketTimeoutException -> 0x0280, TRY_LEAVE, TryCatch #1 {IOException -> 0x0273, blocks: (B:50:0x0112, B:52:0x0119, B:53:0x0121, B:55:0x0193, B:58:0x01c4, B:60:0x01d3, B:65:0x01e8, B:67:0x01f6, B:68:0x020d, B:70:0x0213, B:73:0x0225, B:75:0x022e, B:77:0x0243, B:78:0x0251, B:64:0x01db, B:57:0x019b), top: B:215:0x0112 }] */
    /* JADX WARN: Removed duplicated region for block: B:67:0x01f6 A[Catch: IOException -> 0x0273, all -> 0x0275, Exception -> 0x0278, SocketTimeoutException -> 0x0280, TryCatch #1 {IOException -> 0x0273, blocks: (B:50:0x0112, B:52:0x0119, B:53:0x0121, B:55:0x0193, B:58:0x01c4, B:60:0x01d3, B:65:0x01e8, B:67:0x01f6, B:68:0x020d, B:70:0x0213, B:73:0x0225, B:75:0x022e, B:77:0x0243, B:78:0x0251, B:64:0x01db, B:57:0x019b), top: B:215:0x0112 }] */
    /* JADX WARN: Type inference failed for: r15v0 */
    /* JADX WARN: Type inference failed for: r15v1 */
    /* JADX WARN: Type inference failed for: r15v10 */
    /* JADX WARN: Type inference failed for: r15v11 */
    /* JADX WARN: Type inference failed for: r15v12 */
    /* JADX WARN: Type inference failed for: r15v13 */
    /* JADX WARN: Type inference failed for: r15v14 */
    /* JADX WARN: Type inference failed for: r15v16 */
    /* JADX WARN: Type inference failed for: r15v2 */
    /* JADX WARN: Type inference failed for: r15v3 */
    /* JADX WARN: Type inference failed for: r15v4, types: [java.net.HttpURLConnection] */
    /* JADX WARN: Type inference failed for: r15v5, types: [java.net.HttpURLConnection] */
    /* JADX WARN: Type inference failed for: r15v6, types: [java.net.HttpURLConnection] */
    /* JADX WARN: Type inference failed for: r15v7, types: [java.net.HttpURLConnection] */
    /* JADX WARN: Type inference failed for: r15v8 */
    /* JADX WARN: Type inference failed for: r15v9 */
    /* JADX WARN: Type inference failed for: r9v19 */
    /* JADX WARN: Type inference failed for: r9v20 */
    /* JADX WARN: Type inference failed for: r9v21 */
    /* JADX WARN: Type inference failed for: r9v22 */
    /* JADX WARN: Type inference failed for: r9v29 */
    /* JADX WARN: Type inference failed for: r9v30 */
    /* JADX WARN: Type inference failed for: r9v31 */
    /* JADX WARN: Type inference failed for: r9v32 */
    /* JADX WARN: Type inference failed for: r9v33 */
    /* JADX WARN: Type inference failed for: r9v36 */
    /* JADX WARN: Type inference failed for: r9v37 */
    /* JADX WARN: Type inference failed for: r9v40 */
    /* JADX WARN: Type inference failed for: r9v41 */
    /* JADX WARN: Type inference failed for: r9v6, types: [java.io.BufferedInputStream] */
    /* JADX WARN: Type inference failed for: r9v7, types: [java.io.BufferedInputStream] */
    /* JADX WARN: Type inference failed for: r9v8, types: [java.io.BufferedInputStream] */
    /* JADX WARN: Type inference failed for: r9v9, types: [java.io.BufferedInputStream] */
    /* JADX WARN: Unsupported multi-entry loop pattern (BACK_EDGE: B:89:0x026d -> B:221:0x03c3). Please report as a decompilation issue!!! */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public com.baidu.speech.core.BDSHTTPResponse makeRequest(java.lang.String r24, byte[] r25, java.lang.String[] r26, float r27, int r28) throws java.lang.Throwable {
        /*
            Method dump skipped, instructions count: 994
            To view this dump change 'Code comments level' option to 'DEBUG'
        */
        throw new UnsupportedOperationException("Method not decompiled: com.baidu.speech.core.BDSHttpRequestMaker.makeRequest(java.lang.String, byte[], java.lang.String[], float, int):com.baidu.speech.core.BDSHTTPResponse");
    }

    /* JADX WARN: Removed duplicated region for block: B:66:0x0193  */
    /* JADX WARN: Removed duplicated region for block: B:67:0x0196  */
    /* JADX WARN: Removed duplicated region for block: B:72:0x01b0 A[RETURN] */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public com.baidu.speech.core.BDSHTTPResponse readData() throws java.io.IOException {
        /*
            Method dump skipped, instructions count: 433
            To view this dump change 'Code comments level' option to 'DEBUG'
        */
        throw new UnsupportedOperationException("Method not decompiled: com.baidu.speech.core.BDSHttpRequestMaker.readData():com.baidu.speech.core.BDSHTTPResponse");
    }

    public int sendData(byte[] bArr, boolean z) throws IOException {
        HttpURLConnection httpURLConnection;
        if (this.mUploadConnctionStatus == 2) {
            logW(TAG, "Upload connection stauts has already been closed.");
            return 0;
        }
        int i = bArr[4] & 255;
        if (Log.isLoggable(TAG, 3) || DEBUG.booleanValue()) {
            logI(TAG, "sendData  dataType : " + i + " " + this.mUploadConnection.getURL());
        }
        try {
            try {
                httpURLConnection = this.mUploadConnection;
            } catch (Exception e) {
                e.printStackTrace();
                BDSHTTPResponse bDSHTTPResponse = new BDSHTTPResponse();
                bDSHTTPResponse.m_http_status = this.mAgentUpload ? AsrError.ERROR_NETWORK_FAIL_AGENT_READ_UP : AsrError.ERROR_NETWORK_FAIL_READ_UP;
                bDSHTTPResponse.m_response_data = null;
                bDSHTTPResponse.m_request_status = 0;
                this.mErrorArray.add(bDSHTTPResponse);
                this.mAgentUpload = false;
            }
            if (httpURLConnection == null) {
                Log.e(TAG, "Upload conncetion not exist");
                return -1;
            }
            if (this.mUploadOutputStream == null) {
                this.mUploadOutputStream = httpURLConnection.getOutputStream();
            }
            this.mUploadOutputStream.write(bArr);
            this.mUploadOutputStream.flush();
            if (z) {
                this.mUploadOutputStream.close();
                try {
                    this.mUploadConnection.getInputStream().close();
                } catch (EOFException e2) {
                    e2.printStackTrace();
                }
                this.mUploadConnection.disconnect();
            }
            return 0;
        } catch (EOFException unused) {
            logW(TAG, "send data EOFException");
            BDSHTTPResponse bDSHTTPResponse2 = new BDSHTTPResponse();
            bDSHTTPResponse2.m_http_status = AsrError.ERROR_NETWORK_NOT_AVAILABLE;
            bDSHTTPResponse2.m_response_data = null;
            bDSHTTPResponse2.m_request_status = 0;
            this.mErrorArray.add(bDSHTTPResponse2);
            return -1;
        }
    }

    public int setupConnection(String str, String[] strArr, float f, int i) {
        if (Log.isLoggable(TAG, 3) || DEBUG.booleanValue()) {
            logI(TAG, "url = " + str);
        }
        this.mErrorArray.clear();
        try {
            mHostIp = new URL(str).getHost();
            if (Log.isLoggable(TAG, 3) || DEBUG.booleanValue()) {
                logD(TAG, "url: " + str + " mHostIp: " + mHostIp);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        if (str.contains("up")) {
            generateBackupUrls(str, 1);
            return setupUploadConnection(str, strArr, f, i);
        }
        if (str.contains("down")) {
            generateBackupUrls(str, 2);
            return setupDownloadConnection(str, strArr, f, i);
        }
        Log.e(TAG, "Error url : " + str);
        return -1;
    }

    /* JADX WARN: Removed duplicated region for block: B:34:0x00ef  */
    /* JADX WARN: Removed duplicated region for block: B:36:0x00f4  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public int setupDownloadConnection(java.lang.String r7, java.lang.String[] r8, float r9, int r10) throws java.io.IOException {
        /*
            Method dump skipped, instructions count: 267
            To view this dump change 'Code comments level' option to 'DEBUG'
        */
        throw new UnsupportedOperationException("Method not decompiled: com.baidu.speech.core.BDSHttpRequestMaker.setupDownloadConnection(java.lang.String, java.lang.String[], float, int):int");
    }

    /* JADX WARN: Removed duplicated region for block: B:27:0x0094  */
    /* JADX WARN: Removed duplicated region for block: B:29:0x0099  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public int setupUploadConnection(java.lang.String r6, java.lang.String[] r7, float r8, int r9) throws java.net.ProtocolException {
        /*
            r5 = this;
            r0 = 0
            r1 = 1
            java.net.Proxy r2 = r5.setAgent()     // Catch: java.lang.Exception -> L72
            if (r2 == 0) goto L18
            java.net.URL r3 = new java.net.URL     // Catch: java.lang.Exception -> L72
            r3.<init>(r6)     // Catch: java.lang.Exception -> L72
            java.net.URLConnection r6 = r3.openConnection(r2)     // Catch: java.lang.Exception -> L72
            java.net.HttpURLConnection r6 = (java.net.HttpURLConnection) r6     // Catch: java.lang.Exception -> L72
            r5.mUploadConnection = r6     // Catch: java.lang.Exception -> L72
            r5.mAgentUpload = r1     // Catch: java.lang.Exception -> L72
            goto L25
        L18:
            java.net.URL r2 = new java.net.URL     // Catch: java.lang.Exception -> L72
            r2.<init>(r6)     // Catch: java.lang.Exception -> L72
            java.net.URLConnection r6 = r2.openConnection()     // Catch: java.lang.Exception -> L72
            java.net.HttpURLConnection r6 = (java.net.HttpURLConnection) r6     // Catch: java.lang.Exception -> L72
            r5.mUploadConnection = r6     // Catch: java.lang.Exception -> L72
        L25:
            java.net.HttpURLConnection r6 = r5.mUploadConnection     // Catch: java.lang.Exception -> L72
            boolean r2 = r6 instanceof javax.net.ssl.HttpsURLConnection     // Catch: java.lang.Exception -> L72
            if (r2 == 0) goto L32
            javax.net.ssl.HttpsURLConnection r6 = (javax.net.ssl.HttpsURLConnection) r6     // Catch: java.lang.Exception -> L72
            javax.net.ssl.HostnameVerifier r2 = r5.DO_NOT_VERIFY     // Catch: java.lang.Exception -> L72
            r6.setHostnameVerifier(r2)     // Catch: java.lang.Exception -> L72
        L32:
            java.net.HttpURLConnection r6 = r5.mUploadConnection     // Catch: java.lang.Exception -> L72
            r2 = 3000(0xbb8, float:4.204E-42)
            r6.setConnectTimeout(r2)     // Catch: java.lang.Exception -> L72
            java.net.HttpURLConnection r6 = r5.mUploadConnection     // Catch: java.lang.Exception -> L72
            r2 = 10000(0x2710, float:1.4013E-41)
            r6.setReadTimeout(r2)     // Catch: java.lang.Exception -> L72
            java.net.HttpURLConnection r6 = r5.mUploadConnection     // Catch: java.lang.Exception -> L72
            java.lang.String r2 = "POST"
            r6.setRequestMethod(r2)     // Catch: java.lang.Exception -> L72
            r6 = r0
        L48:
            if (r7 == 0) goto L5c
            int r2 = r7.length     // Catch: java.lang.Exception -> L72
            int r2 = r2 - r1
            if (r6 >= r2) goto L5c
            java.net.HttpURLConnection r2 = r5.mUploadConnection     // Catch: java.lang.Exception -> L72
            r3 = r7[r6]     // Catch: java.lang.Exception -> L72
            int r4 = r6 + 1
            r4 = r7[r4]     // Catch: java.lang.Exception -> L72
            r2.setRequestProperty(r3, r4)     // Catch: java.lang.Exception -> L72
            int r6 = r6 + 2
            goto L48
        L5c:
            java.net.HttpURLConnection r6 = r5.mUploadConnection     // Catch: java.lang.Exception -> L72
            java.lang.String r2 = "Connection"
            java.lang.String r3 = "close"
            r6.setRequestProperty(r2, r3)     // Catch: java.lang.Exception -> L72
            java.net.HttpURLConnection r6 = r5.mUploadConnection     // Catch: java.lang.Exception -> L72
            r6.setChunkedStreamingMode(r0)     // Catch: java.lang.Exception -> L72
            java.net.HttpURLConnection r6 = r5.mUploadConnection     // Catch: java.lang.Exception -> L72
            r6.connect()     // Catch: java.lang.Exception -> L72
            r5.mUploadConnctionStatus = r1     // Catch: java.lang.Exception -> L72
            goto Lb0
        L72:
            r6 = move-exception
            r6.printStackTrace()
            boolean r2 = r5.mRetriedNorth
            if (r2 != 0) goto L82
            r5.mRetriedNorth = r1
            java.lang.String r1 = r5.mNorthUpUrl
        L7e:
            r5.setupUploadConnection(r1, r7, r8, r9)
            goto L8b
        L82:
            boolean r2 = r5.mRetriedSouth
            if (r2 != 0) goto L8b
            r5.mRetriedSouth = r1
            java.lang.String r1 = r5.mSouthUpUrl
            goto L7e
        L8b:
            com.baidu.speech.core.BDSHTTPResponse r7 = new com.baidu.speech.core.BDSHTTPResponse
            r7.<init>()
            boolean r6 = r6 instanceof java.net.SocketTimeoutException
            if (r6 == 0) goto L99
            r6 = 1003(0x3eb, float:1.406E-42)
        L96:
            r7.m_http_status = r6
            goto La4
        L99:
            boolean r6 = r5.mAgentUpload
            if (r6 == 0) goto La0
            r6 = 2002(0x7d2, float:2.805E-42)
            goto L96
        La0:
            r6 = 2106(0x83a, float:2.951E-42)
            r7.m_request_status = r6
        La4:
            r5.mAgentUpload = r0
            r6 = 0
            r7.m_response_data = r6
            r7.m_request_status = r0
            java.util.ArrayList<com.baidu.speech.core.BDSHTTPResponse> r6 = r5.mErrorArray
            r6.add(r7)
        Lb0:
            return r0
        */
        throw new UnsupportedOperationException("Method not decompiled: com.baidu.speech.core.BDSHttpRequestMaker.setupUploadConnection(java.lang.String, java.lang.String[], float, int):int");
    }
}
