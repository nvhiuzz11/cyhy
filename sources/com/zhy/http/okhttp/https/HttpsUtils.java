package com.zhy.http.okhttp.https;

/* loaded from: classes2.dex */
public class HttpsUtils {
    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Removed duplicated region for block: B:48:0x006d A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:53:0x007a A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Type inference failed for: r0v0 */
    /* JADX WARN: Type inference failed for: r0v1, types: [java.io.InputStream] */
    /* JADX WARN: Type inference failed for: r0v2 */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public static javax.net.ssl.SSLSocketFactory getSSLSocketFactory(java.lang.String r4, android.content.Context r5) throws java.lang.Throwable {
        /*
            r0 = 0
            java.lang.String r1 = "X.509"
            java.security.cert.CertificateFactory r1 = java.security.cert.CertificateFactory.getInstance(r1)     // Catch: java.lang.Throwable -> L5c java.io.IOException -> L5e java.security.KeyStoreException -> L60 java.security.KeyManagementException -> L62 java.security.NoSuchAlgorithmException -> L64 java.security.cert.CertificateException -> L66
            java.lang.String r2 = java.security.KeyStore.getDefaultType()     // Catch: java.lang.Throwable -> L5c java.io.IOException -> L5e java.security.KeyStoreException -> L60 java.security.KeyManagementException -> L62 java.security.NoSuchAlgorithmException -> L64 java.security.cert.CertificateException -> L66
            java.security.KeyStore r2 = java.security.KeyStore.getInstance(r2)     // Catch: java.lang.Throwable -> L5c java.io.IOException -> L5e java.security.KeyStoreException -> L60 java.security.KeyManagementException -> L62 java.security.NoSuchAlgorithmException -> L64 java.security.cert.CertificateException -> L66
            r2.load(r0)     // Catch: java.lang.Throwable -> L5c java.io.IOException -> L5e java.security.KeyStoreException -> L60 java.security.KeyManagementException -> L62 java.security.NoSuchAlgorithmException -> L64 java.security.cert.CertificateException -> L66
            r3 = 0
            java.lang.String r3 = java.lang.Integer.toString(r3)     // Catch: java.lang.Throwable -> L5c java.io.IOException -> L5e java.security.KeyStoreException -> L60 java.security.KeyManagementException -> L62 java.security.NoSuchAlgorithmException -> L64 java.security.cert.CertificateException -> L66
            android.content.res.AssetManager r5 = r5.getAssets()     // Catch: java.lang.Throwable -> L5c java.io.IOException -> L5e java.security.KeyStoreException -> L60 java.security.KeyManagementException -> L62 java.security.NoSuchAlgorithmException -> L64 java.security.cert.CertificateException -> L66
            java.io.InputStream r4 = r5.open(r4)     // Catch: java.lang.Throwable -> L5c java.io.IOException -> L5e java.security.KeyStoreException -> L60 java.security.KeyManagementException -> L62 java.security.NoSuchAlgorithmException -> L64 java.security.cert.CertificateException -> L66
            java.security.cert.Certificate r5 = r1.generateCertificate(r4)     // Catch: java.io.IOException -> L52 java.security.KeyStoreException -> L54 java.security.KeyManagementException -> L56 java.security.NoSuchAlgorithmException -> L58 java.security.cert.CertificateException -> L5a java.lang.Throwable -> L76
            r2.setCertificateEntry(r3, r5)     // Catch: java.io.IOException -> L52 java.security.KeyStoreException -> L54 java.security.KeyManagementException -> L56 java.security.NoSuchAlgorithmException -> L58 java.security.cert.CertificateException -> L5a java.lang.Throwable -> L76
            java.lang.String r5 = "TLS"
            javax.net.ssl.SSLContext r5 = javax.net.ssl.SSLContext.getInstance(r5)     // Catch: java.io.IOException -> L52 java.security.KeyStoreException -> L54 java.security.KeyManagementException -> L56 java.security.NoSuchAlgorithmException -> L58 java.security.cert.CertificateException -> L5a java.lang.Throwable -> L76
            java.lang.String r1 = javax.net.ssl.TrustManagerFactory.getDefaultAlgorithm()     // Catch: java.io.IOException -> L52 java.security.KeyStoreException -> L54 java.security.KeyManagementException -> L56 java.security.NoSuchAlgorithmException -> L58 java.security.cert.CertificateException -> L5a java.lang.Throwable -> L76
            javax.net.ssl.TrustManagerFactory r1 = javax.net.ssl.TrustManagerFactory.getInstance(r1)     // Catch: java.io.IOException -> L52 java.security.KeyStoreException -> L54 java.security.KeyManagementException -> L56 java.security.NoSuchAlgorithmException -> L58 java.security.cert.CertificateException -> L5a java.lang.Throwable -> L76
            r1.init(r2)     // Catch: java.io.IOException -> L52 java.security.KeyStoreException -> L54 java.security.KeyManagementException -> L56 java.security.NoSuchAlgorithmException -> L58 java.security.cert.CertificateException -> L5a java.lang.Throwable -> L76
            javax.net.ssl.TrustManager[] r1 = r1.getTrustManagers()     // Catch: java.io.IOException -> L52 java.security.KeyStoreException -> L54 java.security.KeyManagementException -> L56 java.security.NoSuchAlgorithmException -> L58 java.security.cert.CertificateException -> L5a java.lang.Throwable -> L76
            java.security.SecureRandom r2 = new java.security.SecureRandom     // Catch: java.io.IOException -> L52 java.security.KeyStoreException -> L54 java.security.KeyManagementException -> L56 java.security.NoSuchAlgorithmException -> L58 java.security.cert.CertificateException -> L5a java.lang.Throwable -> L76
            r2.<init>()     // Catch: java.io.IOException -> L52 java.security.KeyStoreException -> L54 java.security.KeyManagementException -> L56 java.security.NoSuchAlgorithmException -> L58 java.security.cert.CertificateException -> L5a java.lang.Throwable -> L76
            r5.init(r0, r1, r2)     // Catch: java.io.IOException -> L52 java.security.KeyStoreException -> L54 java.security.KeyManagementException -> L56 java.security.NoSuchAlgorithmException -> L58 java.security.cert.CertificateException -> L5a java.lang.Throwable -> L76
            javax.net.ssl.SSLSocketFactory r5 = r5.getSocketFactory()     // Catch: java.io.IOException -> L52 java.security.KeyStoreException -> L54 java.security.KeyManagementException -> L56 java.security.NoSuchAlgorithmException -> L58 java.security.cert.CertificateException -> L5a java.lang.Throwable -> L76
            if (r4 == 0) goto L51
            r4.close()     // Catch: java.io.IOException -> L4d
            goto L51
        L4d:
            r4 = move-exception
            r4.printStackTrace()
        L51:
            return r5
        L52:
            r5 = move-exception
            goto L68
        L54:
            r5 = move-exception
            goto L68
        L56:
            r5 = move-exception
            goto L68
        L58:
            r5 = move-exception
            goto L68
        L5a:
            r5 = move-exception
            goto L68
        L5c:
            r5 = move-exception
            goto L78
        L5e:
            r5 = move-exception
            goto L67
        L60:
            r5 = move-exception
            goto L67
        L62:
            r5 = move-exception
            goto L67
        L64:
            r5 = move-exception
            goto L67
        L66:
            r5 = move-exception
        L67:
            r4 = r0
        L68:
            r5.printStackTrace()     // Catch: java.lang.Throwable -> L76
            if (r4 == 0) goto L75
            r4.close()     // Catch: java.io.IOException -> L71
            goto L75
        L71:
            r4 = move-exception
            r4.printStackTrace()
        L75:
            return r0
        L76:
            r5 = move-exception
            r0 = r4
        L78:
            if (r0 == 0) goto L82
            r0.close()     // Catch: java.io.IOException -> L7e
            goto L82
        L7e:
            r4 = move-exception
            r4.printStackTrace()
        L82:
            throw r5
        */
        throw new UnsupportedOperationException("Method not decompiled: com.zhy.http.okhttp.https.HttpsUtils.getSSLSocketFactory(java.lang.String, android.content.Context):javax.net.ssl.SSLSocketFactory");
    }
}
