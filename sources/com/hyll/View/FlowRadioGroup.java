package com.hyll.View;

import android.content.Context;
import android.util.AttributeSet;
import android.view.View;
import android.widget.RadioGroup;

/* loaded from: classes2.dex */
public class FlowRadioGroup extends RadioGroup {
    public int _ncell;
    public int _nrow;

    public void setRows(int i) {
        this._nrow = i;
    }

    public void setCell(int i) {
        this._ncell = i;
    }

    public FlowRadioGroup(Context context) {
        super(context);
        this._nrow = 0;
        this._ncell = 0;
    }

    public FlowRadioGroup(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        this._nrow = 0;
        this._ncell = 0;
    }

    /* JADX WARN: Removed duplicated region for block: B:13:0x0042 A[PHI: r2 r5
      0x0042: PHI (r2v6 int) = (r2v5 int), (r2v9 int) binds: [B:12:0x0040, B:9:0x002e] A[DONT_GENERATE, DONT_INLINE]
      0x0042: PHI (r5v2 int) = (r5v1 int), (r5v3 int) binds: [B:12:0x0040, B:9:0x002e] A[DONT_GENERATE, DONT_INLINE]] */
    /* JADX WARN: Removed duplicated region for block: B:14:0x004b A[PHI: r3 r6
      0x004b: PHI (r3v7 int) = (r3v3 int), (r3v8 int) binds: [B:12:0x0040, B:9:0x002e] A[DONT_GENERATE, DONT_INLINE]
      0x004b: PHI (r6v3 int) = (r6v2 int), (r6v5 int) binds: [B:12:0x0040, B:9:0x002e] A[DONT_GENERATE, DONT_INLINE]] */
    @Override // android.widget.LinearLayout, android.view.View
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    protected void onMeasure(int r10, int r11) {
        /*
            r9 = this;
            int r10 = android.view.View.MeasureSpec.getSize(r10)
            int r11 = r9.getChildCount()
            r0 = 0
            r1 = r0
            r2 = r1
            r3 = r2
            r4 = r3
        Ld:
            if (r1 >= r11) goto L4f
            android.view.View r5 = r9.getChildAt(r1)
            int r6 = r5.getVisibility()
            r7 = 8
            if (r6 == r7) goto L4c
            int r2 = r9._ncell
            if (r2 != 0) goto L31
            r5.measure(r0, r0)
            int r2 = r5.getMeasuredWidth()
            int r5 = r5.getMeasuredHeight()
            int r3 = r3 + r2
            int r6 = r4 * r5
            int r6 = r6 + r5
            if (r3 <= r10) goto L4b
            goto L42
        L31:
            r5.measure(r0, r0)
            int r2 = r9._ncell
            int r2 = r10 / r2
            int r5 = r5.getMeasuredHeight()
            int r3 = r3 + r2
            int r6 = r4 * r5
            int r6 = r6 + r5
            if (r3 < r10) goto L4b
        L42:
            int r4 = r4 + 1
            int r3 = r4 * r5
            int r3 = r3 + r5
            r8 = r3
            r3 = r2
            r2 = r8
            goto L4c
        L4b:
            r2 = r6
        L4c:
            int r1 = r1 + 1
            goto Ld
        L4f:
            r9.setMeasuredDimension(r10, r2)
            return
        */
        throw new UnsupportedOperationException("Method not decompiled: com.hyll.View.FlowRadioGroup.onMeasure(int, int):void");
    }

    @Override // android.widget.LinearLayout, android.view.ViewGroup, android.view.View
    protected void onLayout(boolean z, int i, int i2, int i3, int i4) {
        int childCount = getChildCount();
        int i5 = i3 - i;
        int i6 = 0;
        int i7 = 0;
        for (int i8 = 0; i8 < childCount; i8++) {
            View childAt = getChildAt(i8);
            if (childAt.getVisibility() != 8) {
                int i9 = this._ncell;
                if (i9 == 0) {
                    int measuredWidth = childAt.getMeasuredWidth();
                    int measuredHeight = childAt.getMeasuredHeight();
                    i6 += measuredWidth;
                    int i10 = (i7 * measuredHeight) + measuredHeight;
                    if (i6 > i5) {
                        i7++;
                        i10 = (i7 * measuredHeight) + measuredHeight;
                        i6 = measuredWidth;
                    }
                    childAt.layout(i6 - measuredWidth, i10 - measuredHeight, i6, i10);
                } else {
                    int i11 = i5 / i9;
                    int measuredHeight2 = childAt.getMeasuredHeight();
                    i6 += i11;
                    int i12 = (i7 * measuredHeight2) + measuredHeight2;
                    if (i6 > i5) {
                        i7++;
                        i12 = (i7 * measuredHeight2) + measuredHeight2;
                        i6 = i11;
                    }
                    childAt.layout(i6 - i11, i12 - measuredHeight2, i6, i12);
                }
            }
        }
    }
}
