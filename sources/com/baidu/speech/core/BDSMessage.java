package com.baidu.speech.core;

import com.baidu.speech.core.BDSParamBase;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/* loaded from: classes.dex */
public class BDSMessage {
    public long m_dataOffset;
    public byte[] m_messageData;
    public String m_messageName;
    public HashMap<String, BDSParamBase> m_messageParams;

    public String toString() {
        StringBuilder sbAppend;
        String str = this.m_messageName;
        Set<Map.Entry<String, BDSParamBase>> setEntrySet = this.m_messageParams.entrySet();
        String string = str + " messageParamsCount=" + this.m_messageParams.size() + " messageParams:{  ";
        for (Map.Entry<String, BDSParamBase> entry : setEntrySet) {
            String key = entry.getKey();
            if (key.endsWith("int")) {
                sbAppend = new StringBuilder().append(string).append(" (").append(entry.getKey()).append(" , ").append(((BDSParamBase.BDSIntParam) entry.getValue()).iValue);
            } else if (key.endsWith("string")) {
                sbAppend = new StringBuilder().append(string).append(" (").append(entry.getKey()).append(" , ").append(((BDSParamBase.BDSObjectParam) entry.getValue()).iValue);
            } else if (key.endsWith("float")) {
                sbAppend = new StringBuilder().append(string).append(" (").append(entry.getKey()).append(" , ").append(((BDSParamBase.BDSFloatParam) entry.getValue()).iValue);
            } else if (key.endsWith("bool")) {
                sbAppend = new StringBuilder().append(string).append(" (").append(entry.getKey()).append(" , ").append(((BDSParamBase.BDSBooleanParam) entry.getValue()).iValue);
            }
            string = sbAppend.append(") ").toString();
        }
        return string + "  } ";
    }
}
