package com.hyll.View;

import android.os.Handler;
import android.os.Message;

/* loaded from: classes2.dex */
public class SwitchAnimationController {
    public static final int ANIMATION_FRAME_DURATION = 16;
    private static final int MSG_ANIMATE = 500;
    private static final Handler mHandler = new AnimationHandler();

    private SwitchAnimationController() {
        throw new UnsupportedOperationException();
    }

    public static void requestAnimationFrame(Runnable runnable) {
        Message message = new Message();
        message.what = 500;
        message.obj = runnable;
        mHandler.sendMessageDelayed(message, 16L);
    }

    public static void requestFrameDelay(Runnable runnable, long j) {
        Message message = new Message();
        message.what = 500;
        message.obj = runnable;
        mHandler.sendMessageDelayed(message, j);
    }

    private static class AnimationHandler extends Handler {
        private AnimationHandler() {
        }

        @Override // android.os.Handler
        public void handleMessage(Message message) {
            if (message.what == 500 && message.obj != null) {
                ((Runnable) message.obj).run();
            }
        }
    }
}
