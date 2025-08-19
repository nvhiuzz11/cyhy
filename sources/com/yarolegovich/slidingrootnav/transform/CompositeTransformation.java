package com.yarolegovich.slidingrootnav.transform;

import android.view.View;
import java.util.Iterator;
import java.util.List;

/* loaded from: classes2.dex */
public class CompositeTransformation implements RootTransformation {
    private List<RootTransformation> transformations;

    public CompositeTransformation(List<RootTransformation> list) {
        this.transformations = list;
    }

    @Override // com.yarolegovich.slidingrootnav.transform.RootTransformation
    public void transform(float f, View view) {
        Iterator<RootTransformation> it = this.transformations.iterator();
        while (it.hasNext()) {
            it.next().transform(f, view);
        }
    }
}
