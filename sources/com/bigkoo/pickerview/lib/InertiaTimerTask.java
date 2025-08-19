package com.bigkoo.pickerview.lib;

import java.util.TimerTask;

/* loaded from: classes.dex */
final class InertiaTimerTask extends TimerTask {
    float a = 2.14748365E9f;
    final WheelView loopView;
    final float velocityY;

    InertiaTimerTask(WheelView wheelView, float f) {
        this.loopView = wheelView;
        this.velocityY = f;
    }

    @Override // java.util.TimerTask, java.lang.Runnable
    public final void run() {
        if (this.a == 2.14748365E9f) {
            if (Math.abs(this.velocityY) <= 2000.0f) {
                this.a = this.velocityY;
            } else if (this.velocityY > 0.0f) {
                this.a = 2000.0f;
            } else {
                this.a = -2000.0f;
            }
        }
        if (Math.abs(this.a) >= 0.0f && Math.abs(this.a) <= 20.0f) {
            this.loopView.cancelFuture();
            this.loopView.handler.sendEmptyMessage(2000);
            return;
        }
        int i = (int) ((this.a * 10.0f) / 1000.0f);
        float f = i;
        this.loopView.totalScrollY -= f;
        if (!this.loopView.isLoop) {
            float f2 = this.loopView.itemHeight;
            float f3 = (-this.loopView.initPosition) * f2;
            float itemsCount = ((this.loopView.getItemsCount() - 1) - this.loopView.initPosition) * f2;
            double d = f2 * 0.25d;
            if (this.loopView.totalScrollY - d < f3) {
                f3 = this.loopView.totalScrollY + f;
            } else if (this.loopView.totalScrollY + d > itemsCount) {
                itemsCount = this.loopView.totalScrollY + f;
            }
            if (this.loopView.totalScrollY <= f3) {
                this.a = 40.0f;
                this.loopView.totalScrollY = (int) f3;
            } else if (this.loopView.totalScrollY >= itemsCount) {
                this.loopView.totalScrollY = (int) itemsCount;
                this.a = -40.0f;
            }
        }
        float f4 = this.a;
        if (f4 < 0.0f) {
            this.a = f4 + 20.0f;
        } else {
            this.a = f4 - 20.0f;
        }
        this.loopView.handler.sendEmptyMessage(1000);
    }
}
