package me.codeboy.android.aligntextview.util;

import kotlin.text.Typography;

/* loaded from: classes2.dex */
public class CBAlignTextViewUtil {
    public static String replacePunctuation(String str) {
        return str.replace((char) 65292, ',').replace((char) 12290, '.').replace((char) 12304, '[').replace((char) 12305, ']').replace((char) 65311, '?').replace((char) 65281, '!').replace((char) 65288, '(').replace((char) 65289, ')').replace(Typography.leftDoubleQuote, Typography.quote).replace(Typography.rightDoubleQuote, Typography.quote);
    }
}
