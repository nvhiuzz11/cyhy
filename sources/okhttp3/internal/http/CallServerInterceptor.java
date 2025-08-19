package okhttp3.internal.http;

import com.zhy.http.okhttp.intercepter.HttpLoggingInterceptor;
import kotlin.Metadata;
import okhttp3.Interceptor;

/* compiled from: CallServerInterceptor.kt */
@Metadata(bv = {1, 0, 3}, d1 = {"\u0000\u001e\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\u0018\u00002\u00020\u0001B\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004J\u0010\u0010\u0005\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\bH\u0016R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\t"}, d2 = {"Lokhttp3/internal/http/CallServerInterceptor;", "Lokhttp3/Interceptor;", "forWebSocket", "", "(Z)V", "intercept", "Lokhttp3/Response;", "chain", "Lokhttp3/Interceptor$Chain;", HttpLoggingInterceptor.TAG}, k = 1, mv = {1, 4, 1})
/* loaded from: classes2.dex */
public final class CallServerInterceptor implements Interceptor {
    private final boolean forWebSocket;

    public CallServerInterceptor(boolean z) {
        this.forWebSocket = z;
    }

    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Removed duplicated region for block: B:37:0x00a6  */
    /* JADX WARN: Removed duplicated region for block: B:45:0x00e3 A[Catch: IOException -> 0x01a8, TryCatch #0 {IOException -> 0x01a8, blocks: (B:40:0x00ae, B:42:0x00b7, B:43:0x00bb, B:45:0x00e3, B:47:0x00ec, B:48:0x00ef, B:49:0x0113, B:53:0x011e, B:55:0x013d, B:57:0x014b, B:64:0x0161, B:66:0x0167, B:70:0x0174, B:72:0x0191, B:73:0x0199, B:74:0x01a6, B:59:0x0156, B:54:0x012d), top: B:86:0x00ae }] */
    /* JADX WARN: Removed duplicated region for block: B:54:0x012d A[Catch: IOException -> 0x01a8, TryCatch #0 {IOException -> 0x01a8, blocks: (B:40:0x00ae, B:42:0x00b7, B:43:0x00bb, B:45:0x00e3, B:47:0x00ec, B:48:0x00ef, B:49:0x0113, B:53:0x011e, B:55:0x013d, B:57:0x014b, B:64:0x0161, B:66:0x0167, B:70:0x0174, B:72:0x0191, B:73:0x0199, B:74:0x01a6, B:59:0x0156, B:54:0x012d), top: B:86:0x00ae }] */
    /* JADX WARN: Removed duplicated region for block: B:59:0x0156 A[Catch: IOException -> 0x01a8, TryCatch #0 {IOException -> 0x01a8, blocks: (B:40:0x00ae, B:42:0x00b7, B:43:0x00bb, B:45:0x00e3, B:47:0x00ec, B:48:0x00ef, B:49:0x0113, B:53:0x011e, B:55:0x013d, B:57:0x014b, B:64:0x0161, B:66:0x0167, B:70:0x0174, B:72:0x0191, B:73:0x0199, B:74:0x01a6, B:59:0x0156, B:54:0x012d), top: B:86:0x00ae }] */
    /* JADX WARN: Removed duplicated region for block: B:64:0x0161 A[Catch: IOException -> 0x01a8, TryCatch #0 {IOException -> 0x01a8, blocks: (B:40:0x00ae, B:42:0x00b7, B:43:0x00bb, B:45:0x00e3, B:47:0x00ec, B:48:0x00ef, B:49:0x0113, B:53:0x011e, B:55:0x013d, B:57:0x014b, B:64:0x0161, B:66:0x0167, B:70:0x0174, B:72:0x0191, B:73:0x0199, B:74:0x01a6, B:59:0x0156, B:54:0x012d), top: B:86:0x00ae }] */
    /* JADX WARN: Removed duplicated region for block: B:66:0x0167 A[Catch: IOException -> 0x01a8, TryCatch #0 {IOException -> 0x01a8, blocks: (B:40:0x00ae, B:42:0x00b7, B:43:0x00bb, B:45:0x00e3, B:47:0x00ec, B:48:0x00ef, B:49:0x0113, B:53:0x011e, B:55:0x013d, B:57:0x014b, B:64:0x0161, B:66:0x0167, B:70:0x0174, B:72:0x0191, B:73:0x0199, B:74:0x01a6, B:59:0x0156, B:54:0x012d), top: B:86:0x00ae }] */
    /* JADX WARN: Removed duplicated region for block: B:67:0x016c  */
    /* JADX WARN: Removed duplicated region for block: B:70:0x0174 A[Catch: IOException -> 0x01a8, TryCatch #0 {IOException -> 0x01a8, blocks: (B:40:0x00ae, B:42:0x00b7, B:43:0x00bb, B:45:0x00e3, B:47:0x00ec, B:48:0x00ef, B:49:0x0113, B:53:0x011e, B:55:0x013d, B:57:0x014b, B:64:0x0161, B:66:0x0167, B:70:0x0174, B:72:0x0191, B:73:0x0199, B:74:0x01a6, B:59:0x0156, B:54:0x012d), top: B:86:0x00ae }] */
    /* JADX WARN: Removed duplicated region for block: B:84:0x01b9  */
    /* JADX WARN: Removed duplicated region for block: B:86:0x00ae A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Type inference failed for: r9v0 */
    /* JADX WARN: Type inference failed for: r9v1 */
    /* JADX WARN: Type inference failed for: r9v14, types: [boolean] */
    /* JADX WARN: Type inference failed for: r9v15 */
    /* JADX WARN: Type inference failed for: r9v16 */
    /* JADX WARN: Type inference failed for: r9v17 */
    /* JADX WARN: Type inference failed for: r9v2 */
    /* JADX WARN: Type inference failed for: r9v22, types: [okhttp3.Response$Builder] */
    /* JADX WARN: Type inference failed for: r9v24 */
    /* JADX WARN: Type inference failed for: r9v25 */
    /* JADX WARN: Type inference failed for: r9v26 */
    /* JADX WARN: Type inference failed for: r9v27 */
    @Override // okhttp3.Interceptor
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public okhttp3.Response intercept(okhttp3.Interceptor.Chain r14) throws java.io.IOException {
        /*
            Method dump skipped, instructions count: 444
            To view this dump change 'Code comments level' option to 'DEBUG'
        */
        throw new UnsupportedOperationException("Method not decompiled: okhttp3.internal.http.CallServerInterceptor.intercept(okhttp3.Interceptor$Chain):okhttp3.Response");
    }
}
