package com.amap.api.mapcore.util;

import com.amap.api.maps.AMapException;
import com.amap.api.maps.AMapUtils;
import com.amap.api.maps.model.LatLng;
import com.baidu.speech.utils.AsrError;
import java.util.List;
import org.json.JSONException;
import org.json.JSONObject;

/* compiled from: CoreUtil.java */
/* loaded from: classes.dex */
public final class ep {
    private static String[] a = {"com.amap.api.trace", "com.amap.api.trace.core"};

    public static void a(String str) throws JSONException, em {
        try {
            JSONObject jSONObject = new JSONObject(str);
            if (jSONObject.has("errcode")) {
                a(jSONObject.getInt("errcode"), jSONObject.getString("errmsg"));
                return;
            }
            if (jSONObject.has("status") && jSONObject.has("infocode")) {
                String string = jSONObject.getString("status");
                int i = jSONObject.getInt("infocode");
                if ("1".equals(string)) {
                    return;
                }
                String string2 = jSONObject.getString("info");
                if ("0".equals(string)) {
                    a(i, string2);
                }
            }
        } catch (JSONException unused) {
            throw new em(AMapException.ERROR_PROTOCOL);
        }
    }

    private static void a(int i, String str) throws em {
        if (i != 0) {
            switch (i) {
                case com.alipay.sdk.m.m.a.B /* 10000 */:
                    return;
                case 10001:
                    throw new em("用户key不正确或过期");
                case 10002:
                    throw new em("请求服务不存在");
                case 10003:
                    throw new em("访问已超出日访问量");
                case AsrError.ERROR_OFFLINE_PARAM /* 10004 */:
                    throw new em("用户访问过于频繁");
                case AsrError.ERROR_OFFLINE_NOT_INITIAL /* 10005 */:
                    throw new em("用户IP无效");
                case AsrError.ERROR_OFFLINE_INVALID_MODEL /* 10006 */:
                    throw new em("用户域名无效");
                case AsrError.ERROR_OFFLINE_INVALID_GRAMMAR /* 10007 */:
                    throw new em("用户签名未通过");
                case AsrError.ERROR_OFFLINE_ENGINE_RESET_FAIL /* 10008 */:
                    throw new em("用户MD5安全码未通过");
                case AsrError.ERROR_OFFLINE_ENGINE_INITIAL_FAIL /* 10009 */:
                    throw new em("请求key与绑定平台不符");
                case AsrError.ERROR_OFFLINE_ENGINE_FREE_FAIL /* 10010 */:
                    throw new em("IP访问超限");
                case AsrError.ERROR_OFFLINE_ENGINE_NOT_SUPPORT /* 10011 */:
                    throw new em("服务不支持https请求");
                case AsrError.ERROR_OFFLINE_RECOGNIZE_FAIL /* 10012 */:
                    throw new em("权限不足，服务请求被拒绝");
                case 10013:
                    throw new em("开发者删除了key，key被删除后无法正常使用");
                default:
                    switch (i) {
                        case 20000:
                            throw new em("请求参数非法");
                        case 20001:
                            throw new em("缺少必填参数");
                        case 20002:
                            throw new em("请求协议非法");
                        case 20003:
                            throw new em("其他未知错误");
                        default:
                            switch (i) {
                                case 30000:
                                    throw new em("请求服务响应错误");
                                case 30001:
                                    throw new em("引擎返回数据异常");
                                case 30002:
                                    throw new em("服务端请求链接超时");
                                case 30003:
                                    throw new em("读取服务结果超时");
                                default:
                                    throw new em(str);
                            }
                    }
            }
        }
    }

    public static int a(List<LatLng> list) {
        int i = 0;
        if (list == null || list.size() == 0) {
            return 0;
        }
        int iCalculateLineDistance = 0;
        while (i < list.size() - 1) {
            LatLng latLng = list.get(i);
            i++;
            LatLng latLng2 = list.get(i);
            if (latLng == null || latLng2 == null) {
                break;
            }
            iCalculateLineDistance = (int) (iCalculateLineDistance + AMapUtils.calculateLineDistance(latLng, latLng2));
        }
        return iCalculateLineDistance;
    }
}
