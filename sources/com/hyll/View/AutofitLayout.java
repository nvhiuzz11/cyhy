package com.hyll.View;

import android.content.Context;
import android.content.res.TypedArray;
import android.util.AttributeSet;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.TextView;
import com.hyll.core.R;
import java.util.WeakHashMap;

/* loaded from: classes2.dex */
public class AutofitLayout extends FrameLayout {
    private boolean mEnabled;
    private WeakHashMap<View, AutofitHelper> mHelpers;
    private float mMinTextSize;
    private float mPrecision;

    public AutofitLayout(Context context) {
        super(context);
        this.mHelpers = new WeakHashMap<>();
        init(context, null, 0);
    }

    public AutofitLayout(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        this.mHelpers = new WeakHashMap<>();
        init(context, attributeSet, 0);
    }

    public AutofitLayout(Context context, AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
        this.mHelpers = new WeakHashMap<>();
        init(context, attributeSet, i);
    }

    private void init(Context context, AttributeSet attributeSet, int i) {
        boolean z = true;
        int dimensionPixelSize = -1;
        float f = -1.0f;
        if (attributeSet != null) {
            TypedArray typedArrayObtainStyledAttributes = context.obtainStyledAttributes(attributeSet, R.styleable.AutofitTextView, i, 0);
            boolean z2 = typedArrayObtainStyledAttributes.getBoolean(2, true);
            dimensionPixelSize = typedArrayObtainStyledAttributes.getDimensionPixelSize(0, -1);
            f = typedArrayObtainStyledAttributes.getFloat(1, -1.0f);
            typedArrayObtainStyledAttributes.recycle();
            z = z2;
        }
        this.mEnabled = z;
        this.mMinTextSize = dimensionPixelSize;
        this.mPrecision = f;
    }

    @Override // android.view.ViewGroup
    public void addView(View view, int i, ViewGroup.LayoutParams layoutParams) {
        super.addView(view, i, layoutParams);
        TextView textView = (TextView) view;
        AutofitHelper enabled = AutofitHelper.create(textView).setEnabled(this.mEnabled);
        float f = this.mPrecision;
        if (f > 0.0f) {
            enabled.setPrecision(f);
        }
        float f2 = this.mMinTextSize;
        if (f2 > 0.0f) {
            enabled.setMinTextSize(0, f2);
        }
        this.mHelpers.put(textView, enabled);
    }

    public AutofitHelper getAutofitHelper(TextView textView) {
        return this.mHelpers.get(textView);
    }

    public AutofitHelper getAutofitHelper(int i) {
        return this.mHelpers.get(getChildAt(i));
    }
}
