package com.hyll.View;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.util.AttributeSet;
import android.widget.EditText;
import androidx.core.view.ViewCompat;
import com.hyll.Utils.DensityUtil;

/* loaded from: classes2.dex */
public class PwdEditText extends EditText {
    private final int PWD_LENGTH;
    private final int PWD_SIZE;
    private final int PWD_SPACING;
    private Context mContext;
    private int mHeight;
    private int mInputLength;
    private OnInputFinishListener mOnInputFinishListener;
    private Paint mPwdPaint;
    private Rect mRect;
    private Paint mRectPaint;
    private int mWidth;

    public interface OnInputFinishListener {
        void onInputFinish(String str);
    }

    public PwdEditText(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        this.PWD_SPACING = 5;
        this.PWD_SIZE = 5;
        this.PWD_LENGTH = 10;
        Paint paint = new Paint();
        this.mPwdPaint = paint;
        paint.setColor(ViewCompat.MEASURED_STATE_MASK);
        this.mPwdPaint.setStyle(Paint.Style.FILL);
        this.mPwdPaint.setAntiAlias(true);
        this.mPwdPaint.setTextSize(45.0f);
        Paint paint2 = new Paint();
        this.mRectPaint = paint2;
        paint2.setStyle(Paint.Style.STROKE);
        this.mRectPaint.setColor(-3355444);
        this.mRectPaint.setAntiAlias(true);
        setInputType(2);
    }

    @Override // android.widget.TextView, android.view.View
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        this.mWidth = getWidth();
        this.mHeight = getHeight();
        Paint paint = new Paint();
        paint.setColor(-1);
        canvas.drawRect(0.0f, 0.0f, this.mWidth, this.mHeight, paint);
        int i = (this.mWidth - 45) / 10;
        int i2 = 0;
        for (int i3 = 0; i3 < 10; i3++) {
            int i4 = (i + 5) * i3;
            Rect rect = new Rect(i4, 2, i4 + i, this.mHeight - 2);
            this.mRect = rect;
            canvas.drawRect(rect, this.mRectPaint);
        }
        this.mPwdPaint.setTextSize(DensityUtil.px2dip(getContext(), this.mHeight));
        while (true) {
            int i5 = i2;
            if (i5 >= this.mInputLength) {
                return;
            }
            i2 = i5 + 1;
            String strSubstring = getText().toString().substring(i5, i2);
            int textWidths = this.mPwdPaint.getTextWidths(strSubstring, new float[strSubstring.length()]);
            int iAbs = (int) (Math.abs(this.mPwdPaint.ascent()) + Math.abs(this.mPwdPaint.descent()));
            canvas.drawText(getText(), i5, i2, ((i - textWidths) / 4) + ((i + 5) * i5), ((this.mHeight - iAbs) / 4) + iAbs, this.mPwdPaint);
        }
    }

    @Override // android.widget.TextView
    protected void onTextChanged(CharSequence charSequence, int i, int i2, int i3) {
        OnInputFinishListener onInputFinishListener;
        super.onTextChanged(charSequence, i, i2, i3);
        this.mInputLength = charSequence.toString().length();
        invalidate();
        if (this.mInputLength != 10 || (onInputFinishListener = this.mOnInputFinishListener) == null) {
            return;
        }
        onInputFinishListener.onInputFinish(charSequence.toString());
    }

    public void setOnInputFinishListener(OnInputFinishListener onInputFinishListener) {
        this.mOnInputFinishListener = onInputFinishListener;
    }
}
