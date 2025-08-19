package com.yarolegovich.slidingrootnav;

import androidx.customview.widget.ViewDragHelper;

/* loaded from: classes2.dex */
public enum SlideGravity {
    LEFT { // from class: com.yarolegovich.slidingrootnav.SlideGravity.1
        @Override // com.yarolegovich.slidingrootnav.SlideGravity
        Helper createHelper() {
            return new LeftHelper();
        }
    },
    RIGHT { // from class: com.yarolegovich.slidingrootnav.SlideGravity.2
        @Override // com.yarolegovich.slidingrootnav.SlideGravity
        Helper createHelper() {
            return new RightHelper();
        }
    };

    interface Helper {
        int clampViewPosition(int i, int i2);

        void enableEdgeTrackingOn(ViewDragHelper viewDragHelper);

        float getDragProgress(int i, int i2);

        int getLeftAfterFling(float f, int i);

        int getLeftToSettle(float f, int i);

        int getRootLeft(float f, int i);
    }

    abstract Helper createHelper();

    static class LeftHelper implements Helper {
        @Override // com.yarolegovich.slidingrootnav.SlideGravity.Helper
        public float getDragProgress(int i, int i2) {
            return i / i2;
        }

        @Override // com.yarolegovich.slidingrootnav.SlideGravity.Helper
        public int getLeftAfterFling(float f, int i) {
            if (f > 0.0f) {
                return i;
            }
            return 0;
        }

        @Override // com.yarolegovich.slidingrootnav.SlideGravity.Helper
        public int getLeftToSettle(float f, int i) {
            if (f > 0.5f) {
                return i;
            }
            return 0;
        }

        @Override // com.yarolegovich.slidingrootnav.SlideGravity.Helper
        public int getRootLeft(float f, int i) {
            return (int) (f * i);
        }

        LeftHelper() {
        }

        @Override // com.yarolegovich.slidingrootnav.SlideGravity.Helper
        public int clampViewPosition(int i, int i2) {
            return Math.max(0, Math.min(i, i2));
        }

        @Override // com.yarolegovich.slidingrootnav.SlideGravity.Helper
        public void enableEdgeTrackingOn(ViewDragHelper viewDragHelper) {
            viewDragHelper.setEdgeTrackingEnabled(1);
        }
    }

    static class RightHelper implements Helper {
        @Override // com.yarolegovich.slidingrootnav.SlideGravity.Helper
        public int getLeftAfterFling(float f, int i) {
            if (f > 0.0f) {
                return 0;
            }
            return -i;
        }

        @Override // com.yarolegovich.slidingrootnav.SlideGravity.Helper
        public int getLeftToSettle(float f, int i) {
            if (f > 0.5f) {
                return -i;
            }
            return 0;
        }

        @Override // com.yarolegovich.slidingrootnav.SlideGravity.Helper
        public int getRootLeft(float f, int i) {
            return (int) (-(f * i));
        }

        RightHelper() {
        }

        @Override // com.yarolegovich.slidingrootnav.SlideGravity.Helper
        public float getDragProgress(int i, int i2) {
            return Math.abs(i) / i2;
        }

        @Override // com.yarolegovich.slidingrootnav.SlideGravity.Helper
        public int clampViewPosition(int i, int i2) {
            return Math.max(-i2, Math.min(i, 0));
        }

        @Override // com.yarolegovich.slidingrootnav.SlideGravity.Helper
        public void enableEdgeTrackingOn(ViewDragHelper viewDragHelper) {
            viewDragHelper.setEdgeTrackingEnabled(2);
        }
    }
}
