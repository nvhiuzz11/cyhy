package com.hyll.View;

import android.content.Context;
import android.os.AsyncTask;
import android.os.Handler;
import android.os.Message;
import android.util.AttributeSet;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AnimationUtils;
import android.view.animation.LinearInterpolator;
import android.view.animation.RotateAnimation;
import android.widget.TextView;
import com.hyll.Controller.ConfigActivity;
import com.hyll.Controller.ConfigController;
import com.hyll.Utils.Distribute;
import com.hyll.Utils.ImageLoader;
import com.hyll.Utils.Lang;
import com.hyll.cyhy2.R;
import java.util.Timer;
import java.util.TimerTask;

/* loaded from: classes2.dex */
public class PullToRefreshLayout extends ConfigController {
    public static final int DONE = 5;
    public static final int FAIL = 1;
    public static final int INIT = 0;
    public static final int LOADING = 4;
    public static final int REFRESHING = 2;
    public static final int RELEASE_TO_LOAD = 3;
    public static final int RELEASE_TO_REFRESH = 1;
    public static final int SUCCEED = 0;
    public static final String TAG = "PullToRefreshLayout";
    public float MOVE_SPEED;
    private View _baseView;
    private boolean canPullDown;
    private boolean canPullUp;
    private float downY;
    protected boolean isLayout;
    private boolean isTouch;
    private float lastY;
    protected float loadmoreDist;
    private Context mContext;
    private int mEvents;
    private OnRefreshListener mListener;
    public float pullDownY;
    protected float pullUpY;
    private View pullView;
    protected MyRefreshRelativeLayout pullableView;
    private float radio;
    protected float refreshDist;
    private View refreshStateImageView;
    private TextView refreshStateTextView;
    protected View refreshView;
    private RotateAnimation refreshingAnimation;
    private View refreshingView;
    private RotateAnimation rotateAnimation;
    private int state;
    private MyTimer timer;
    Handler updateHandler;

    public interface OnRefreshListener {
        void onLoadMore(PullToRefreshLayout pullToRefreshLayout);

        void onRefresh(PullToRefreshLayout pullToRefreshLayout);
    }

    public void loadmoreFinish(int i) {
    }

    public void setOnRefreshListener(OnRefreshListener onRefreshListener) {
        this.mListener = onRefreshListener;
    }

    public PullToRefreshLayout(Context context) {
        super(context);
        this.state = 0;
        this.pullDownY = 0.0f;
        this.pullUpY = 0.0f;
        this.refreshDist = 200.0f;
        this.loadmoreDist = 200.0f;
        this.MOVE_SPEED = 8.0f;
        this.isLayout = false;
        this.isTouch = false;
        this.radio = 2.0f;
        this.canPullDown = true;
        this.canPullUp = false;
        this.updateHandler = new Handler() { // from class: com.hyll.View.PullToRefreshLayout.1
            @Override // android.os.Handler
            public void handleMessage(Message message) {
                PullToRefreshLayout.this.MOVE_SPEED = (float) ((Math.tan((1.5707963267948966d / r6.getMeasuredHeight()) * (PullToRefreshLayout.this.pullDownY + Math.abs(PullToRefreshLayout.this.pullUpY))) * 5.0d) + 8.0d);
                if (!PullToRefreshLayout.this.isTouch) {
                    if (PullToRefreshLayout.this.state != 2 || PullToRefreshLayout.this.pullDownY > PullToRefreshLayout.this.refreshDist) {
                        if (PullToRefreshLayout.this.state == 4 && (-PullToRefreshLayout.this.pullUpY) <= PullToRefreshLayout.this.loadmoreDist) {
                            PullToRefreshLayout pullToRefreshLayout = PullToRefreshLayout.this;
                            pullToRefreshLayout.pullUpY = -pullToRefreshLayout.loadmoreDist;
                            PullToRefreshLayout.this.timer.cancel();
                        }
                    } else {
                        PullToRefreshLayout pullToRefreshLayout2 = PullToRefreshLayout.this;
                        pullToRefreshLayout2.pullDownY = pullToRefreshLayout2.refreshDist;
                        PullToRefreshLayout.this.timer.cancel();
                    }
                }
                if (PullToRefreshLayout.this.pullDownY > 0.0f) {
                    PullToRefreshLayout.this.pullDownY -= PullToRefreshLayout.this.MOVE_SPEED;
                } else if (PullToRefreshLayout.this.pullUpY < 0.0f) {
                    PullToRefreshLayout.this.pullUpY += PullToRefreshLayout.this.MOVE_SPEED;
                }
                if (PullToRefreshLayout.this.pullDownY < 0.0f) {
                    PullToRefreshLayout.this.pullDownY = 0.0f;
                    PullToRefreshLayout.this.pullView.clearAnimation();
                    if (PullToRefreshLayout.this.state != 2 && PullToRefreshLayout.this.state != 4) {
                        PullToRefreshLayout.this.changeState(0);
                    }
                    PullToRefreshLayout.this.timer.cancel();
                    PullToRefreshLayout.this.requestLayout();
                }
                Log.d("handle", "handle");
                PullToRefreshLayout.this.requestLayout();
                if (PullToRefreshLayout.this.pullDownY + Math.abs(PullToRefreshLayout.this.pullUpY) == 0.0f) {
                    PullToRefreshLayout.this.timer.cancel();
                }
            }
        };
        initView(context);
    }

    public PullToRefreshLayout(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        this.state = 0;
        this.pullDownY = 0.0f;
        this.pullUpY = 0.0f;
        this.refreshDist = 200.0f;
        this.loadmoreDist = 200.0f;
        this.MOVE_SPEED = 8.0f;
        this.isLayout = false;
        this.isTouch = false;
        this.radio = 2.0f;
        this.canPullDown = true;
        this.canPullUp = false;
        this.updateHandler = new Handler() { // from class: com.hyll.View.PullToRefreshLayout.1
            @Override // android.os.Handler
            public void handleMessage(Message message) {
                PullToRefreshLayout.this.MOVE_SPEED = (float) ((Math.tan((1.5707963267948966d / r6.getMeasuredHeight()) * (PullToRefreshLayout.this.pullDownY + Math.abs(PullToRefreshLayout.this.pullUpY))) * 5.0d) + 8.0d);
                if (!PullToRefreshLayout.this.isTouch) {
                    if (PullToRefreshLayout.this.state != 2 || PullToRefreshLayout.this.pullDownY > PullToRefreshLayout.this.refreshDist) {
                        if (PullToRefreshLayout.this.state == 4 && (-PullToRefreshLayout.this.pullUpY) <= PullToRefreshLayout.this.loadmoreDist) {
                            PullToRefreshLayout pullToRefreshLayout = PullToRefreshLayout.this;
                            pullToRefreshLayout.pullUpY = -pullToRefreshLayout.loadmoreDist;
                            PullToRefreshLayout.this.timer.cancel();
                        }
                    } else {
                        PullToRefreshLayout pullToRefreshLayout2 = PullToRefreshLayout.this;
                        pullToRefreshLayout2.pullDownY = pullToRefreshLayout2.refreshDist;
                        PullToRefreshLayout.this.timer.cancel();
                    }
                }
                if (PullToRefreshLayout.this.pullDownY > 0.0f) {
                    PullToRefreshLayout.this.pullDownY -= PullToRefreshLayout.this.MOVE_SPEED;
                } else if (PullToRefreshLayout.this.pullUpY < 0.0f) {
                    PullToRefreshLayout.this.pullUpY += PullToRefreshLayout.this.MOVE_SPEED;
                }
                if (PullToRefreshLayout.this.pullDownY < 0.0f) {
                    PullToRefreshLayout.this.pullDownY = 0.0f;
                    PullToRefreshLayout.this.pullView.clearAnimation();
                    if (PullToRefreshLayout.this.state != 2 && PullToRefreshLayout.this.state != 4) {
                        PullToRefreshLayout.this.changeState(0);
                    }
                    PullToRefreshLayout.this.timer.cancel();
                    PullToRefreshLayout.this.requestLayout();
                }
                Log.d("handle", "handle");
                PullToRefreshLayout.this.requestLayout();
                if (PullToRefreshLayout.this.pullDownY + Math.abs(PullToRefreshLayout.this.pullUpY) == 0.0f) {
                    PullToRefreshLayout.this.timer.cancel();
                }
            }
        };
        initView(context);
    }

    public PullToRefreshLayout(Context context, AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
        this.state = 0;
        this.pullDownY = 0.0f;
        this.pullUpY = 0.0f;
        this.refreshDist = 200.0f;
        this.loadmoreDist = 200.0f;
        this.MOVE_SPEED = 8.0f;
        this.isLayout = false;
        this.isTouch = false;
        this.radio = 2.0f;
        this.canPullDown = true;
        this.canPullUp = false;
        this.updateHandler = new Handler() { // from class: com.hyll.View.PullToRefreshLayout.1
            @Override // android.os.Handler
            public void handleMessage(Message message) {
                PullToRefreshLayout.this.MOVE_SPEED = (float) ((Math.tan((1.5707963267948966d / r6.getMeasuredHeight()) * (PullToRefreshLayout.this.pullDownY + Math.abs(PullToRefreshLayout.this.pullUpY))) * 5.0d) + 8.0d);
                if (!PullToRefreshLayout.this.isTouch) {
                    if (PullToRefreshLayout.this.state != 2 || PullToRefreshLayout.this.pullDownY > PullToRefreshLayout.this.refreshDist) {
                        if (PullToRefreshLayout.this.state == 4 && (-PullToRefreshLayout.this.pullUpY) <= PullToRefreshLayout.this.loadmoreDist) {
                            PullToRefreshLayout pullToRefreshLayout = PullToRefreshLayout.this;
                            pullToRefreshLayout.pullUpY = -pullToRefreshLayout.loadmoreDist;
                            PullToRefreshLayout.this.timer.cancel();
                        }
                    } else {
                        PullToRefreshLayout pullToRefreshLayout2 = PullToRefreshLayout.this;
                        pullToRefreshLayout2.pullDownY = pullToRefreshLayout2.refreshDist;
                        PullToRefreshLayout.this.timer.cancel();
                    }
                }
                if (PullToRefreshLayout.this.pullDownY > 0.0f) {
                    PullToRefreshLayout.this.pullDownY -= PullToRefreshLayout.this.MOVE_SPEED;
                } else if (PullToRefreshLayout.this.pullUpY < 0.0f) {
                    PullToRefreshLayout.this.pullUpY += PullToRefreshLayout.this.MOVE_SPEED;
                }
                if (PullToRefreshLayout.this.pullDownY < 0.0f) {
                    PullToRefreshLayout.this.pullDownY = 0.0f;
                    PullToRefreshLayout.this.pullView.clearAnimation();
                    if (PullToRefreshLayout.this.state != 2 && PullToRefreshLayout.this.state != 4) {
                        PullToRefreshLayout.this.changeState(0);
                    }
                    PullToRefreshLayout.this.timer.cancel();
                    PullToRefreshLayout.this.requestLayout();
                }
                Log.d("handle", "handle");
                PullToRefreshLayout.this.requestLayout();
                if (PullToRefreshLayout.this.pullDownY + Math.abs(PullToRefreshLayout.this.pullUpY) == 0.0f) {
                    PullToRefreshLayout.this.timer.cancel();
                }
            }
        };
        initView(context);
    }

    private void initView(Context context) {
        this.mContext = context;
        this.timer = new MyTimer(this.updateHandler);
        this.rotateAnimation = (RotateAnimation) AnimationUtils.loadAnimation(context, R.anim.reverse_anim);
        this.refreshingAnimation = (RotateAnimation) AnimationUtils.loadAnimation(context, R.anim.rotating);
        LinearInterpolator linearInterpolator = new LinearInterpolator();
        this.rotateAnimation.setInterpolator(linearInterpolator);
        this.refreshingAnimation.setInterpolator(linearInterpolator);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void hide() {
        this.timer.schedule(5L);
    }

    /* JADX WARN: Type inference failed for: r4v7, types: [com.hyll.View.PullToRefreshLayout$2] */
    public void refreshFinish(int i) {
        this.refreshingView.clearAnimation();
        this.refreshingView.setVisibility(8);
        if (i == 0) {
            this.refreshStateImageView.setVisibility(0);
            this.refreshStateTextView.setText(Lang.get("lang.refresh.refresh_succeed"));
            this.refreshStateImageView.setBackground(ImageLoader.getDrawable(getContext(), "images/refresh_succeed.png"));
        } else {
            this.refreshStateImageView.setVisibility(0);
            this.refreshStateTextView.setText(Lang.get("lang.refresh.refresh_fail"));
            this.refreshStateImageView.setBackground(ImageLoader.getDrawable(getContext(), "images/refresh_failed.png"));
        }
        if (this.pullDownY > 0.0f) {
            new Handler() { // from class: com.hyll.View.PullToRefreshLayout.2
                @Override // android.os.Handler
                public void handleMessage(Message message) {
                    PullToRefreshLayout.this.changeState(5);
                    PullToRefreshLayout.this.hide();
                }
            }.sendEmptyMessageDelayed(0, 1000L);
        } else {
            changeState(5);
            hide();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void changeState(int i) {
        this.state = i;
        if (i == 0) {
            this.refreshStateImageView.setVisibility(8);
            this.refreshStateTextView.setText(Lang.get("lang.refresh.pull_to_refresh"));
            this.pullView.clearAnimation();
            this.pullView.setVisibility(0);
            return;
        }
        if (i == 1) {
            this.refreshStateTextView.setText(Lang.get("lang.refresh.release_to_refresh"));
            this.pullView.startAnimation(this.rotateAnimation);
        } else {
            if (i != 2) {
                return;
            }
            this.pullView.clearAnimation();
            this.refreshingView.setVisibility(0);
            this.pullView.setVisibility(4);
            this.refreshingView.startAnimation(this.refreshingAnimation);
            this.refreshStateTextView.setText(Lang.get("lang.refresh.refreshing"));
        }
    }

    private void releasePull() {
        this.canPullDown = true;
        this.canPullUp = false;
    }

    @Override // android.view.ViewGroup, android.view.View
    public boolean dispatchTouchEvent(MotionEvent motionEvent) {
        int i;
        int i2;
        int actionMasked = motionEvent.getActionMasked();
        if (actionMasked == 0) {
            float y = motionEvent.getY();
            this.downY = y;
            this.lastY = y;
            this.timer.cancel();
            this.mEvents = 0;
            releasePull();
        } else if (actionMasked == 1) {
            if (this.pullDownY > this.refreshDist || (-this.pullUpY) > this.loadmoreDist) {
                this.isTouch = false;
            }
            int i3 = this.state;
            if (i3 == 1) {
                changeState(2);
                OnRefreshListener onRefreshListener = this.mListener;
                if (onRefreshListener != null) {
                    onRefreshListener.onRefresh(this);
                }
            } else if (i3 == 3) {
                changeState(4);
                OnRefreshListener onRefreshListener2 = this.mListener;
                if (onRefreshListener2 != null) {
                    onRefreshListener2.onLoadMore(this);
                }
            }
            hide();
        } else if (actionMasked == 2) {
            if (this.mEvents == 0) {
                if (this.pullDownY > 0.0f || (this.pullableView.canPullDown() && this.canPullDown && this.state != 4)) {
                    float y2 = this.pullDownY + ((motionEvent.getY() - this.lastY) / this.radio);
                    this.pullDownY = y2;
                    if (y2 < 0.0f) {
                        this.pullDownY = 0.0f;
                        this.canPullDown = false;
                        this.canPullUp = true;
                    }
                    if (this.pullDownY > getMeasuredHeight()) {
                        this.pullDownY = getMeasuredHeight();
                    }
                    if (this.state == 2) {
                        this.isTouch = true;
                    }
                } else if (this.pullUpY < 0.0f || (this.pullableView.canPullUp() && this.canPullUp && this.state != 2)) {
                    float y3 = this.pullUpY + ((motionEvent.getY() - this.lastY) / this.radio);
                    this.pullUpY = y3;
                    if (y3 > 0.0f) {
                        this.pullUpY = 0.0f;
                        this.canPullDown = true;
                        this.canPullUp = false;
                    }
                    if (this.pullUpY < (-getMeasuredHeight())) {
                        this.pullUpY = -getMeasuredHeight();
                    }
                    if (this.state == 4) {
                        this.isTouch = true;
                    }
                } else {
                    releasePull();
                }
            } else {
                this.mEvents = 0;
            }
            this.lastY = motionEvent.getY();
            this.radio = (float) ((Math.tan((1.5707963267948966d / getMeasuredHeight()) * (this.pullDownY + Math.abs(this.pullUpY))) * 2.0d) + 2.0d);
            if (this.pullDownY > 0.0f || this.pullUpY < 0.0f) {
                requestLayout();
            }
            float f = this.pullDownY;
            if (f > 0.0f) {
                if (f <= this.refreshDist && ((i2 = this.state) == 1 || i2 == 5)) {
                    changeState(0);
                }
                if (this.pullDownY >= this.refreshDist && this.state == 0) {
                    changeState(1);
                }
            } else {
                float f2 = this.pullUpY;
                if (f2 < 0.0f) {
                    if ((-f2) <= this.loadmoreDist && ((i = this.state) == 3 || i == 5)) {
                        changeState(0);
                    }
                    if ((-this.pullUpY) >= this.loadmoreDist && this.state == 0) {
                        changeState(3);
                    }
                }
            }
            if (this.pullDownY + Math.abs(this.pullUpY) > 8.0f) {
                motionEvent.setAction(3);
            }
        } else if (actionMasked == 5 || actionMasked == 6) {
            this.mEvents = -1;
        }
        super.dispatchTouchEvent(motionEvent);
        return true;
    }

    private class AutoRefreshAndLoadTask extends AsyncTask<Integer, Float, String> {
        private AutoRefreshAndLoadTask() {
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.os.AsyncTask
        public String doInBackground(Integer... numArr) throws InterruptedException {
            while (PullToRefreshLayout.this.pullDownY < PullToRefreshLayout.this.refreshDist * 1.0f) {
                PullToRefreshLayout.this.pullDownY += PullToRefreshLayout.this.MOVE_SPEED;
                publishProgress(Float.valueOf(PullToRefreshLayout.this.pullDownY));
                try {
                    Thread.sleep(numArr[0].intValue());
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
            return null;
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.os.AsyncTask
        public void onPostExecute(String str) {
            PullToRefreshLayout.this.changeState(2);
            if (PullToRefreshLayout.this.mListener != null) {
                PullToRefreshLayout.this.mListener.onRefresh(PullToRefreshLayout.this);
            }
            PullToRefreshLayout.this.hide();
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.os.AsyncTask
        public void onProgressUpdate(Float... fArr) {
            if (PullToRefreshLayout.this.pullDownY > PullToRefreshLayout.this.refreshDist) {
                PullToRefreshLayout.this.changeState(1);
            }
            PullToRefreshLayout.this.requestLayout();
        }
    }

    public void autoRefresh() {
        new AutoRefreshAndLoadTask().execute(20);
    }

    public void autoLoad() {
        this.pullUpY = -this.loadmoreDist;
        requestLayout();
        changeState(4);
        OnRefreshListener onRefreshListener = this.mListener;
        if (onRefreshListener != null) {
            onRefreshListener.onLoadMore(this);
        }
    }

    private void initView() {
        this.pullView = this.refreshView.findViewById(R.id.pull_icon);
        this.refreshStateTextView = (TextView) this.refreshView.findViewById(R.id.state_tv);
        this.refreshingView = this.refreshView.findViewById(R.id.refreshing_icon);
        this.refreshStateImageView = this.refreshView.findViewById(R.id.state_iv);
        this.pullView.setBackground(ImageLoader.getDrawable(getContext(), Distribute.distribute() + "/push_icon.png"));
    }

    @Override // android.widget.RelativeLayout, android.view.ViewGroup, android.view.View
    protected void onLayout(boolean z, int i, int i2, int i3, int i4) {
        Log.d("Test", "Test");
        if (!this.isLayout) {
            this.isLayout = true;
            initView();
            this.refreshDist = ((ViewGroup) this.refreshView).getChildAt(0).getMeasuredHeight();
        }
        int i5 = this.pullableView._ih;
        View view = this.refreshView;
        view.layout(0, ((int) (this.pullDownY + this.pullUpY)) - view.getMeasuredHeight(), this.refreshView.getMeasuredWidth(), (int) (this.pullDownY + this.pullUpY));
        this.pullableView.layout(0, (int) (this.pullDownY + this.pullUpY + ConfigActivity._sttop), this.pullableView.getMeasuredWidth(), ((int) (this.pullDownY + this.pullUpY)) + i5 + ConfigActivity._sttop);
    }

    class MyTimer {
        private Handler handler;
        private MyTask mTask;
        private Timer timer = new Timer();

        public MyTimer(Handler handler) {
            this.handler = handler;
        }

        public void schedule(long j) {
            MyTask myTask = this.mTask;
            if (myTask != null) {
                myTask.cancel();
                this.mTask = null;
            }
            MyTask myTask2 = new MyTask(this.handler);
            this.mTask = myTask2;
            this.timer.schedule(myTask2, 0L, j);
        }

        public void cancel() {
            MyTask myTask = this.mTask;
            if (myTask != null) {
                myTask.cancel();
                this.mTask = null;
            }
        }

        class MyTask extends TimerTask {
            private Handler handler;

            public MyTask(Handler handler) {
                this.handler = handler;
            }

            @Override // java.util.TimerTask, java.lang.Runnable
            public void run() {
                this.handler.obtainMessage().sendToTarget();
            }
        }
    }
}
