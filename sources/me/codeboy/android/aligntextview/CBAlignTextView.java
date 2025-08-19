package me.codeboy.android.aligntextview;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Paint;
import android.os.Build;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.util.Log;
import android.widget.TextView;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import me.codeboy.android.aligntextview.util.CBAlignTextViewUtil;

/* loaded from: classes2.dex */
public class CBAlignTextView extends TextView {
    private static final char SPACE = ' ';
    private static final String TAG = "CBAlignTextView";
    private static List<Character> punctuation;
    private List<Integer> addCharPosition;
    private boolean inProcess;
    private boolean isAddPadding;
    private boolean isConvert;
    private CharSequence newText;
    private CharSequence oldText;

    static {
        ArrayList arrayList = new ArrayList();
        punctuation = arrayList;
        arrayList.clear();
        punctuation.add(',');
        punctuation.add('.');
        punctuation.add('?');
        punctuation.add('!');
        punctuation.add(';');
        punctuation.add((char) 65292);
        punctuation.add((char) 12290);
        punctuation.add((char) 65311);
        punctuation.add((char) 65281);
        punctuation.add((char) 65307);
        punctuation.add((char) 65289);
        punctuation.add((char) 12305);
        punctuation.add(')');
        punctuation.add(']');
        punctuation.add('}');
    }

    public CBAlignTextView(Context context) {
        super(context);
        this.addCharPosition = new ArrayList();
        this.oldText = "";
        this.newText = "";
        this.inProcess = false;
        this.isAddPadding = false;
        this.isConvert = false;
    }

    public CBAlignTextView(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        this.addCharPosition = new ArrayList();
        this.oldText = "";
        this.newText = "";
        this.inProcess = false;
        this.isAddPadding = false;
        this.isConvert = false;
        TypedArray typedArrayObtainStyledAttributes = context.obtainStyledAttributes(attributeSet, R.styleable.CBAlignTextView);
        this.isConvert = typedArrayObtainStyledAttributes.getBoolean(R.styleable.CBAlignTextView_punctuationConvert, false);
        typedArrayObtainStyledAttributes.recycle();
        TypedArray typedArrayObtainStyledAttributes2 = context.obtainStyledAttributes(attributeSet, new int[]{android.R.attr.text});
        String string = typedArrayObtainStyledAttributes2.getString(0);
        typedArrayObtainStyledAttributes2.recycle();
        if (TextUtils.isEmpty(string)) {
            return;
        }
        setText(string);
    }

    @Override // android.widget.TextView
    public boolean onTextContextMenuItem(int i) throws IllegalAccessException, NoSuchMethodException, SecurityException, IllegalArgumentException, InvocationTargetException {
        Method declaredMethod;
        if (i == 16908321) {
            if (isFocused()) {
                int selectionStart = getSelectionStart();
                int selectionEnd = getSelectionEnd();
                int iMax = Math.max(0, Math.min(selectionStart, selectionEnd));
                int iMax2 = Math.max(0, Math.max(selectionStart, selectionEnd));
                try {
                    Class<? super Object> superclass = getClass().getSuperclass();
                    Method declaredMethod2 = superclass.getDeclaredMethod("getTransformedText", Integer.TYPE, Integer.TYPE);
                    declaredMethod2.setAccessible(true);
                    copy(((CharSequence) declaredMethod2.invoke(this, Integer.valueOf(iMax), Integer.valueOf(iMax2))).toString());
                    if (Build.VERSION.SDK_INT < 23) {
                        declaredMethod = superclass.getDeclaredMethod("stopSelectionActionMode", new Class[0]);
                    } else {
                        declaredMethod = superclass.getDeclaredMethod("stopTextActionMode", new Class[0]);
                    }
                    declaredMethod.setAccessible(true);
                    declaredMethod.invoke(this, new Object[0]);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
            return true;
        }
        return super.onTextContextMenuItem(i);
    }

    private void copy(String str) {
        ClipboardManager clipboardManager = (ClipboardManager) getContext().getSystemService("clipboard");
        int iIndexOf = this.newText.toString().indexOf(str);
        int length = str.length() + iIndexOf;
        StringBuilder sb = new StringBuilder(str);
        for (int size = this.addCharPosition.size() - 1; size >= 0; size--) {
            int iIntValue = this.addCharPosition.get(size).intValue();
            if (iIntValue < length && iIntValue >= iIndexOf) {
                sb.deleteCharAt(iIntValue - iIndexOf);
            }
        }
        try {
            clipboardManager.setPrimaryClip(ClipData.newPlainText(null, sb.toString()));
        } catch (Exception e) {
            Log.e(TAG, e.getMessage());
        }
    }

    public void reset() {
        this.inProcess = false;
        this.addCharPosition.clear();
        this.newText = "";
    }

    private String processText(Paint paint, String str, int i) {
        if (str == null || str.length() == 0) {
            return "";
        }
        String[] strArrSplit = str.split("\\n");
        StringBuilder sb = new StringBuilder();
        for (String str2 : strArrSplit) {
            sb.append('\n');
            sb.append(processLine(paint, str2, i, sb.length() - 1));
        }
        if (sb.length() > 0) {
            sb.deleteCharAt(0);
        }
        return sb.toString();
    }

    private String processLine(Paint paint, String str, int i, int i2) {
        int i3;
        if (str == null || str.length() == 0) {
            return "";
        }
        StringBuilder sb = new StringBuilder(str);
        float fMeasureText = paint.measureText("中");
        float fMeasureText2 = paint.measureText(" ");
        float f = i;
        int i4 = ((int) (f / fMeasureText)) - 1;
        if (i4 <= 0) {
            return "";
        }
        int i5 = i4;
        int i6 = 0;
        while (i5 < sb.length()) {
            float f2 = f - fMeasureText2;
            if (paint.measureText(sb.substring(i6, i5 + 1)) > f2) {
                float fMeasureText3 = f2 - paint.measureText(sb.substring(i6, i5));
                ArrayList arrayList = new ArrayList();
                while (i6 < i5) {
                    if (punctuation.contains(Character.valueOf(sb.charAt(i6)))) {
                        arrayList.add(Integer.valueOf(i6 + 1));
                    }
                    i6++;
                }
                int i7 = (int) (fMeasureText3 / fMeasureText2);
                char c = ' ';
                if (arrayList.size() > 0) {
                    int i8 = 0;
                    i3 = 0;
                    while (i8 < arrayList.size() && i7 > 0) {
                        int size = i7 / (arrayList.size() - i8);
                        int iIntValue = ((Integer) arrayList.get(i8 / arrayList.size())).intValue();
                        int i9 = 0;
                        while (i9 < size) {
                            int i10 = iIntValue + i9;
                            sb.insert(i10, c);
                            this.addCharPosition.add(Integer.valueOf(i10 + i2));
                            i3++;
                            i7--;
                            i9++;
                            c = ' ';
                        }
                        i8++;
                        c = ' ';
                    }
                } else {
                    i3 = 0;
                }
                int i11 = i5 + i3;
                sb.insert(i11, ' ');
                this.addCharPosition.add(Integer.valueOf(i11 + i2));
                i6 = i11 + 1;
                i5 = i11 + i4;
            }
            i5++;
        }
        return sb.toString();
    }

    @Override // android.widget.TextView
    public void setText(CharSequence charSequence, TextView.BufferType bufferType) {
        if (this.addCharPosition == null) {
            super.setText(charSequence, bufferType);
            return;
        }
        if (!this.inProcess && charSequence != null && !charSequence.equals(this.newText)) {
            this.oldText = charSequence;
            process(false);
            super.setText(this.newText, bufferType);
        } else {
            this.inProcess = false;
            super.setText(charSequence, bufferType);
        }
    }

    public CharSequence getRealText() {
        return this.oldText;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void process(boolean z) {
        if (this.oldText == null) {
            this.oldText = "";
        }
        if (this.inProcess || getVisibility() != 0) {
            return;
        }
        this.addCharPosition.clear();
        if (this.isConvert) {
            this.oldText = CBAlignTextViewUtil.replacePunctuation(this.oldText.toString());
        }
        if (getWidth() == 0) {
            post(new Runnable() { // from class: me.codeboy.android.aligntextview.CBAlignTextView.1
                @Override // java.lang.Runnable
                public void run() {
                    CBAlignTextView.this.process(true);
                }
            });
            return;
        }
        if (!this.isAddPadding) {
            int iMeasureText = (int) getPaint().measureText(" ");
            this.newText = processText(getPaint(), this.oldText.toString(), ((getWidth() - getPaddingLeft()) - getPaddingRight()) - iMeasureText);
            setPadding(getPaddingLeft() + iMeasureText, getPaddingTop(), getPaddingRight(), getPaddingBottom());
            this.isAddPadding = true;
        } else {
            this.newText = processText(getPaint(), this.oldText.toString(), (getWidth() - getPaddingLeft()) - getPaddingRight());
        }
        this.inProcess = true;
        if (z) {
            setText(this.newText);
        }
    }

    public void setPunctuationConvert(boolean z) {
        this.isConvert = z;
    }
}
