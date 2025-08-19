package com.baidu.speech.utils.auth;

import java.io.IOException;
import java.net.URI;
import java.util.List;
import java.util.Map;

/* loaded from: classes.dex */
public interface ResponseHandlerInterface {
    void sendErrorMessage(int i, Map<String, List<String>> map, String str, Exception exc);

    void sendResponseMessage(HttpResponseEntity httpResponseEntity) throws IOException;

    void setRequestURI(URI uri);
}
