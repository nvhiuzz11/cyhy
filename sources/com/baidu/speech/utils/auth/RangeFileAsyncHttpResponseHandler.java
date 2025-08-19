package com.baidu.speech.utils.auth;

import com.baidu.speech.utils.LogUtil;
import com.lzy.okgo.model.HttpHeaders;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.util.List;
import java.util.Map;

/* loaded from: classes.dex */
public abstract class RangeFileAsyncHttpResponseHandler extends FileAsyncHttpResponseHandler {
    public static final String HEADER_CONTENT_RANGE = "Content-Range";
    private static final String TAG = "RangeFileAsyncHttpRH";
    private boolean append;
    private long current;

    public RangeFileAsyncHttpResponseHandler(File file) {
        super(file);
        this.current = 0L;
        this.append = false;
    }

    protected byte[] getResponseData(HttpResponseEntity httpResponseEntity) throws IOException {
        if (httpResponseEntity != null) {
            try {
                InputStream content = httpResponseEntity.getContent();
                long contentLength = httpResponseEntity.getContentLength();
                FileOutputStream fileOutputStream = new FileOutputStream(getTargetFile(), this.append);
                if (content != null) {
                    try {
                        byte[] bArr = new byte[4096];
                        int i = 0;
                        while (true) {
                            int i2 = content.read(bArr);
                            if (i2 == -1 || Thread.currentThread().isInterrupted()) {
                                break;
                            }
                            i += i2;
                            fileOutputStream.write(bArr, 0, i2);
                            onProgress(i, contentLength);
                        }
                        fileOutputStream.flush();
                        fileOutputStream.close();
                    } catch (Throwable th) {
                        fileOutputStream.flush();
                        fileOutputStream.close();
                        throw th;
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return new byte[0];
    }

    @Override // com.baidu.speech.utils.auth.ResponseHandler, com.baidu.speech.utils.auth.ResponseHandlerInterface
    public void sendResponseMessage(HttpResponseEntity httpResponseEntity) {
        if (Thread.currentThread().isInterrupted()) {
            return;
        }
        int responseCode = httpResponseEntity.getResponseCode();
        Map<String, List<String>> header = httpResponseEntity.getHeader();
        if (responseCode == 416) {
            if (Thread.currentThread().isInterrupted()) {
                return;
            }
            onFailure(responseCode, header, null, null);
        } else if (responseCode > 300) {
            if (Thread.currentThread().isInterrupted()) {
                return;
            }
            onFailure(responseCode, header, new Exception("response failed "), null);
        } else {
            if (Thread.currentThread().isInterrupted()) {
                return;
            }
            List<String> list = header.get("Content-Range");
            if (list == null) {
                this.append = false;
                this.current = 0L;
            } else {
                LogUtil.v(TAG, " HEADER_CONTENT_RANGE: " + ((Object) list.get(0)));
            }
            onSuccess(responseCode, header, httpResponseEntity.getContentType(), getResponseData(httpResponseEntity));
        }
    }

    public void updateRequestHeaders(HttpURLConnection httpURLConnection) {
        if (this.file.exists() && this.file.canWrite()) {
            this.current = this.file.length();
        }
        if (this.current > 0) {
            this.append = true;
            httpURLConnection.setRequestProperty(HttpHeaders.HEAD_KEY_RANGE, "bytes=" + this.current + "-");
        }
    }
}
