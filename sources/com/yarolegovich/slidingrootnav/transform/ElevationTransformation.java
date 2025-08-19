package com.yarolegovich.slidingrootnav.transform;

import android.os.Build;
import android.view.View;
import com.yarolegovich.slidingrootnav.util.SideNavUtils;

/* loaded from: classes2.dex */
public class ElevationTransformation implements RootTransformation {
    private static final float START_ELEVATION = 0.0f;
    private final float endElevation;

    public ElevationTransformation(float f) {
        this.endElevation = f;
    }

    @Override // com.yarolegovich.slidingrootnav.transform.RootTransformation
    public void transform(float f, View view) {
        if (Build.VERSION.SDK_INT >= 21) {
            view.setElevation(SideNavUtils.evaluate(f, 0.0f, this.endElevation));
        }
    }
}
