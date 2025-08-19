package com.hyll.View;

import android.graphics.Paint;
import android.text.TextPaint;
import android.text.TextUtils;
import android.widget.TextView;
import java.util.ArrayList;

/* loaded from: classes2.dex */
public class XRTextView {
    public static void justify(TextView textView, float f) {
        String string = textView.getText().toString();
        TextPaint paint = textView.getPaint();
        new ArrayList();
        ArrayList<String> arrayListParaBreak = paraBreak(string, textView);
        String str = "";
        for (int i = 0; i < arrayListParaBreak.size(); i++) {
            str = str + TextUtils.join(" ", lineBreak(arrayListParaBreak.get(i).trim(), paint, f)).replaceFirst("\\s*", "").replaceFirst("\\s*", "") + "\n";
        }
        textView.setText(str);
    }

    public static ArrayList<String> paraBreak(String str, TextView textView) {
        ArrayList<String> arrayList = new ArrayList<>();
        for (String str2 : str.split("\\n+")) {
            arrayList.add(str2);
        }
        return arrayList;
    }

    private static ArrayList<String> lineBreak(String str, Paint paint, float f) {
        String[] strArrSplit = str.split("\\s");
        ArrayList<String> arrayList = new ArrayList<>();
        String str2 = "";
        for (String str3 : strArrSplit) {
            if (paint.measureText(str2 + " " + str3) <= f) {
                str2 = str2 + " " + str3;
            } else {
                arrayList.add(justifyLine(str2, (int) ((f - paint.measureText(str2)) / paint.measureText(" "))));
                str2 = str3;
            }
        }
        arrayList.add(str2);
        return arrayList;
    }

    private static String justifyLine(String str, int i) {
        String[] strArrSplit = str.split("\\s");
        String str2 = " ";
        while (i >= strArrSplit.length - 1) {
            str2 = str2 + " ";
            i -= strArrSplit.length - 1;
        }
        String str3 = "";
        int i2 = 0;
        for (String str4 : strArrSplit) {
            if (i2 < i) {
                str3 = str3 + str4 + " " + str2;
            } else {
                str3 = str3 + str4 + str2;
            }
            i2++;
        }
        return str3;
    }
}
