package com.amap.api.mapcore.util;

import android.content.Context;
import android.os.Bundle;
import android.text.TextUtils;
import com.tencent.open.SocialConstants;
import java.nio.ByteBuffer;
import org.json.JSONObject;

/* compiled from: MapParser.java */
/* loaded from: classes.dex */
public final class jh {
    private StringBuilder a = new StringBuilder();

    public final je a(String str, Context context, hj hjVar) {
        je jeVar = new je("");
        jeVar.setErrorCode(7);
        try {
            JSONObject jSONObject = new JSONObject(str);
            if (!jSONObject.has("status") || !jSONObject.has("info")) {
                this.a.append("json is error ".concat(String.valueOf(str)));
            }
            String string = jSONObject.getString("status");
            String string2 = jSONObject.getString("info");
            if (string.equals("0")) {
                this.a.append("auth fail:".concat(String.valueOf(string2)));
            }
        } catch (Throwable th) {
            this.a.append("json exception error:" + th.getMessage());
            it.a(th, "MapParser", "paseAuthFailurJson");
        }
        try {
            this.a.append("#SHA1AndPackage#").append(ev.e(context));
            String str2 = hjVar.b.get("gsid").get(0);
            if (!TextUtils.isEmpty(str2)) {
                this.a.append(" #gsid#").append(str2);
            }
            String str3 = hjVar.c;
            if (!TextUtils.isEmpty(str3)) {
                this.a.append(" #csid#".concat(String.valueOf(str3)));
            }
        } catch (Throwable unused) {
        }
        jeVar.setLocationDetail(this.a.toString());
        if (this.a.length() > 0) {
            StringBuilder sb = this.a;
            sb.delete(0, sb.length());
        }
        return jeVar;
    }

    public final je a(byte[] bArr) {
        je jeVar;
        String str;
        String str2;
        String str3;
        String str4;
        String str5;
        String str6;
        ByteBuffer byteBuffer = null;
        try {
            jeVar = new je("");
        } catch (Throwable th) {
            try {
                je jeVar2 = new je("");
                jeVar2.setErrorCode(5);
                this.a.append("parser data error:" + th.getMessage());
                jeVar2.setLocationDetail(this.a.toString());
                jeVar = jeVar2;
            } finally {
                if (0 != 0) {
                    byteBuffer.clear();
                }
            }
        }
        if (bArr == null) {
            jeVar.setErrorCode(5);
            this.a.append("byte[] is null");
            jeVar.setLocationDetail(this.a.toString());
            StringBuilder sb = this.a;
            sb.delete(0, sb.length());
            return jeVar;
        }
        ByteBuffer byteBufferWrap = ByteBuffer.wrap(bArr);
        if (byteBufferWrap.get() == 0) {
            jeVar.b(String.valueOf((int) byteBufferWrap.getShort()));
            byteBufferWrap.clear();
            if (byteBufferWrap != null) {
                byteBufferWrap.clear();
            }
            return jeVar;
        }
        jeVar.setLongitude(ix.a(byteBufferWrap.getInt() / 1000000.0d));
        jeVar.setLatitude(ix.a(byteBufferWrap.getInt() / 1000000.0d));
        jeVar.setAccuracy(byteBufferWrap.getShort());
        jeVar.c(String.valueOf((int) byteBufferWrap.get()));
        jeVar.d(String.valueOf((int) byteBufferWrap.get()));
        if (byteBufferWrap.get() == 1) {
            byte[] bArr2 = new byte[byteBufferWrap.get() & 255];
            byteBufferWrap.get(bArr2);
            try {
                jeVar.setCountry(new String(bArr2, "UTF-8"));
            } catch (Throwable unused) {
            }
            byte[] bArr3 = new byte[byteBufferWrap.get() & 255];
            byteBufferWrap.get(bArr3);
            try {
                str = new String(bArr3, "UTF-8");
                try {
                    jeVar.setProvince(str);
                } catch (Throwable unused2) {
                }
            } catch (Throwable unused3) {
                str = "";
            }
            byte[] bArr4 = new byte[byteBufferWrap.get() & 255];
            byteBufferWrap.get(bArr4);
            try {
                str2 = new String(bArr4, "UTF-8");
                try {
                    jeVar.setCity(str2);
                } catch (Throwable unused4) {
                }
            } catch (Throwable unused5) {
                str2 = "";
            }
            byte[] bArr5 = new byte[byteBufferWrap.get() & 255];
            byteBufferWrap.get(bArr5);
            try {
                str3 = new String(bArr5, "UTF-8");
                try {
                    jeVar.setDistrict(str3);
                } catch (Throwable unused6) {
                }
            } catch (Throwable unused7) {
                str3 = "";
            }
            byte[] bArr6 = new byte[byteBufferWrap.get() & 255];
            byteBufferWrap.get(bArr6);
            try {
                str4 = new String(bArr6, "UTF-8");
                try {
                    jeVar.setStreet(str4);
                    jeVar.setRoad(str4);
                } catch (Throwable unused8) {
                }
            } catch (Throwable unused9) {
                str4 = "";
            }
            byte[] bArr7 = new byte[byteBufferWrap.get() & 255];
            byteBufferWrap.get(bArr7);
            try {
                jeVar.setNumber(new String(bArr7, "UTF-8"));
            } catch (Throwable unused10) {
            }
            byte[] bArr8 = new byte[byteBufferWrap.get() & 255];
            byteBufferWrap.get(bArr8);
            try {
                str5 = new String(bArr8, "UTF-8");
                try {
                    jeVar.setPoiName(str5);
                } catch (Throwable unused11) {
                }
            } catch (Throwable unused12) {
                str5 = "";
            }
            byte[] bArr9 = new byte[byteBufferWrap.get() & 255];
            byteBufferWrap.get(bArr9);
            try {
                jeVar.setAoiName(new String(bArr9, "UTF-8"));
            } catch (Throwable unused13) {
            }
            byte[] bArr10 = new byte[byteBufferWrap.get() & 255];
            byteBufferWrap.get(bArr10);
            try {
                str6 = new String(bArr10, "UTF-8");
                try {
                    jeVar.setAdCode(str6);
                } catch (Throwable unused14) {
                }
            } catch (Throwable unused15) {
                str6 = "";
            }
            byte[] bArr11 = new byte[byteBufferWrap.get() & 255];
            byteBufferWrap.get(bArr11);
            try {
                jeVar.setCityCode(new String(bArr11, "UTF-8"));
            } catch (Throwable unused16) {
            }
            StringBuilder sb2 = new StringBuilder();
            if (!TextUtils.isEmpty(str)) {
                sb2.append(str).append(" ");
            }
            if (!TextUtils.isEmpty(str2) && (!str.contains("市") || !str.equals(str2))) {
                sb2.append(str2).append(" ");
            }
            if (!TextUtils.isEmpty(str3)) {
                sb2.append(str3).append(" ");
            }
            if (!TextUtils.isEmpty(str4)) {
                sb2.append(str4).append(" ");
            }
            if (!TextUtils.isEmpty(str5)) {
                if (!TextUtils.isEmpty(str6)) {
                    sb2.append("靠近");
                }
                sb2.append(str5).append(" ");
            }
            Bundle bundle = new Bundle();
            bundle.putString("citycode", jeVar.getCityCode());
            bundle.putString(SocialConstants.PARAM_APP_DESC, sb2.toString());
            bundle.putString("adcode", jeVar.getAdCode());
            jeVar.setExtras(bundle);
            jeVar.e(sb2.toString());
            String adCode = jeVar.getAdCode();
            jeVar.setAddress((adCode == null || adCode.trim().length() <= 0) ? sb2.toString() : sb2.toString().replace(" ", ""));
        }
        byteBufferWrap.get(new byte[byteBufferWrap.get() & 255]);
        if (byteBufferWrap.get() == 1) {
            byteBufferWrap.getInt();
            byteBufferWrap.getInt();
            byteBufferWrap.getShort();
        }
        if (byteBufferWrap.get() == 1) {
            byte[] bArr12 = new byte[byteBufferWrap.get() & 255];
            byteBufferWrap.get(bArr12);
            try {
                jeVar.setBuildingId(new String(bArr12, "UTF-8"));
            } catch (Throwable unused17) {
            }
            byte[] bArr13 = new byte[byteBufferWrap.get() & 255];
            byteBufferWrap.get(bArr13);
            try {
                jeVar.setFloor(new String(bArr13, "UTF-8"));
            } catch (Throwable unused18) {
            }
        }
        if (byteBufferWrap.get() == 1) {
            byteBufferWrap.get();
            byteBufferWrap.getInt();
            byteBufferWrap.get();
        }
        if (byteBufferWrap.get() == 1) {
            jeVar.setTime(byteBufferWrap.getLong());
        }
        byte[] bArr14 = new byte[byteBufferWrap.getShort()];
        byteBufferWrap.get(bArr14);
        try {
            jeVar.a(new String(bArr14, "UTF-8"));
        } catch (Throwable unused19) {
        }
        if (byteBufferWrap != null) {
            byteBufferWrap.clear();
        }
        if (this.a.length() > 0) {
            StringBuilder sb3 = this.a;
            sb3.delete(0, sb3.length());
        }
        return jeVar;
    }
}
