package com.hyll.View;

import android.content.Context;
import android.graphics.Rect;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.util.AttributeSet;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RelativeLayout;
import com.hyll.Controller.ConfigController;
import com.hyll.Utils.TreeNode;

/* loaded from: classes2.dex */
public class MyRelativeLayout extends RelativeLayout {
    protected View.OnClickListener _anilistener;
    private onResize _call;
    public View.OnClickListener _cbclk;
    int _childs;
    MyRelativeLayout _container;
    public ConfigController _ctrl;
    private int _delay;
    public int _ih;
    public int _il;
    private int _init;
    public int _it;
    public int _iw;
    public String _lname;
    public float _max;
    public float _min;
    public TreeNode _node;
    private boolean _run;
    public float _sx;
    public float _sy;
    private Handler _timer;
    private String _title;
    public float _title_height;
    public float _top;
    public String _trans;
    public float _vh;
    public int _vid;
    public float _vw;
    public float _weight;
    private int _xy;
    Handler hRotate;

    public interface onResize {
        void layoutResize();
    }

    public MyRelativeLayout(Context context) {
        super(context);
        this._it = 0;
        this._il = 0;
        this._iw = 0;
        this._ih = 0;
        this._vw = 0.0f;
        this._vh = 0.0f;
        this._sx = 1.0f;
        this._sy = 1.0f;
        this._top = 0.0f;
        this._min = 0.0f;
        this._max = 0.0f;
        this._weight = 0.0f;
        this._title_height = 0.0f;
        this._lname = "";
        this._vid = 0;
        this._init = 0;
        this._xy = 0;
        this._trans = "";
        this._run = false;
        this._title = "";
        this._childs = 0;
    }

    public MyRelativeLayout(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        this._it = 0;
        this._il = 0;
        this._iw = 0;
        this._ih = 0;
        this._vw = 0.0f;
        this._vh = 0.0f;
        this._sx = 1.0f;
        this._sy = 1.0f;
        this._top = 0.0f;
        this._min = 0.0f;
        this._max = 0.0f;
        this._weight = 0.0f;
        this._title_height = 0.0f;
        this._lname = "";
        this._vid = 0;
        this._init = 0;
        this._xy = 0;
        this._trans = "";
        this._run = false;
        this._title = "";
        this._childs = 0;
    }

    public MyRelativeLayout(Context context, AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
        this._it = 0;
        this._il = 0;
        this._iw = 0;
        this._ih = 0;
        this._vw = 0.0f;
        this._vh = 0.0f;
        this._sx = 1.0f;
        this._sy = 1.0f;
        this._top = 0.0f;
        this._min = 0.0f;
        this._max = 0.0f;
        this._weight = 0.0f;
        this._title_height = 0.0f;
        this._lname = "";
        this._vid = 0;
        this._init = 0;
        this._xy = 0;
        this._trans = "";
        this._run = false;
        this._title = "";
        this._childs = 0;
    }

    public boolean setAnimationEnd(View.OnClickListener onClickListener) {
        if (this._anilistener != null) {
            return false;
        }
        this._anilistener = onClickListener;
        return true;
    }

    @Override // android.view.View
    protected void onAnimationEnd() {
        super.onAnimationEnd();
        View.OnClickListener onClickListener = this._anilistener;
        if (onClickListener != null) {
            onClickListener.onClick(null);
            this._anilistener = null;
        }
    }

    public String trans() {
        String str = this._trans;
        return str == null ? "" : str;
    }

    public void setTitle(String str) {
        this._title = str;
    }

    public String title() {
        return this._title;
    }

    public void setCallback(onResize onresize) {
        this._call = onresize;
        if (this._iw == 0 || this._ih == 0) {
            return;
        }
        onresize.layoutResize();
        this._init = 1;
    }

    public float getX(float f) {
        chekcXY();
        return this._sx * f;
    }

    public float getYofX(float f) {
        chekcXY();
        return this._sx * f;
    }

    public float getY(float f) {
        chekcXY();
        return this._sy * f;
    }

    private void chekcXY() {
        int i;
        int i2 = this._iw;
        if (i2 > 0) {
            float f = this._vw;
            if (f > 0.0f) {
                float f2 = this._vh;
                if (f2 <= 0.0f || (i = this._ih) <= 0) {
                    return;
                }
                this._sx = i2 / f;
                this._sy = i / f2;
                if ((i2 / i) - (f / f2) > 1.0E-4d) {
                    this._xy = -1;
                } else {
                    this._xy = 1;
                }
            }
        }
    }

    public float getX(float f, float f2, float f3) {
        float f4;
        chekcXY();
        if (this._xy >= 0) {
            f4 = this._sx;
        } else {
            if (f == 0.0f) {
                return 0.0f;
            }
            if (Math.abs(f - this._vw) < 0.001d) {
                return this._iw;
            }
            if (Math.abs(f2 - f3) < 0.001d) {
                return (this._sx * (f + (f2 / 2.0f))) - ((this._sy * f3) / 2.0f);
            }
            f4 = this._sx;
        }
        return f4 * f;
    }

    public float getW(float f, float f2, float f3) {
        float f4;
        chekcXY();
        if (this._xy >= 0) {
            f4 = this._sx;
        } else {
            if (f == 0.0f) {
                return 0.0f;
            }
            if (Math.abs(f - this._vw) < 0.001d) {
                return this._iw;
            }
            if (Math.abs(f2 - f3) < 0.001d) {
                if (Math.abs(f - f2) < 0.001d) {
                    return this._sy * f3;
                }
                return (this._sx * (f + (f2 / 2.0f))) - ((this._sy * f3) / 2.0f);
            }
            f4 = this._sx;
        }
        return f4 * f;
    }

    public float getY(float f, float f2, float f3, float f4) {
        float f5;
        chekcXY();
        if (Math.abs((f + f4) - this._vh) < 0.1d) {
            return this._ih - getH(f4, f2, f3, f4);
        }
        if (this._xy < 0) {
            f5 = this._sy;
        } else {
            if (Math.abs(f) < 0.01d) {
                return 0.0f;
            }
            if (Math.abs(f - this._vh) < 0.001d) {
                return this._ih;
            }
            if (Math.abs(f3 - f4) < 0.001d) {
                return (this._sy * (f + (f4 / 2.0f))) - ((this._sx * f3) / 2.0f);
            }
            f5 = this._sy;
        }
        return f * f5;
    }

    public float getH(float f, float f2, float f3, float f4) {
        chekcXY();
        if (Math.abs(f4) < 0.01d) {
            return -2.0f;
        }
        if (this._xy < 0) {
            if (f == f3) {
                return getW(f3, f3, f4);
            }
            return this._sy * f;
        }
        if (f == f3) {
            return getW(f3, f3, f4);
        }
        if (Math.abs(f) < 0.01d) {
            return 0.0f;
        }
        if (Math.abs(f - this._vh) < 0.001d) {
            return this._ih;
        }
        if (Math.abs(f3 - f4) >= 0.001d) {
            return this._sy * f;
        }
        if (Math.abs(f - f3) < 0.001d) {
            return this._sx * f3;
        }
        return (this._sy * (f + (f4 / 2.0f))) - ((this._sx * f3) / 2.0f);
    }

    @Override // android.view.View
    protected void onSizeChanged(int i, int i2, int i3, int i4) {
        if (isInEditMode()) {
            return;
        }
        ViewGroup.LayoutParams layoutParams = getLayoutParams();
        layoutParams.width = i;
        this._iw = i;
        layoutParams.height = i2;
        this._ih = i2;
        onResize onresize = this._call;
        if (onresize == null || this._init != 0) {
            return;
        }
        onresize.layoutResize();
    }

    public void start(Handler handler, int i) {
        this._timer = handler;
        this._delay = i;
        if (this.hRotate == null) {
            this.hRotate = new Handler(Looper.getMainLooper()) { // from class: com.hyll.View.MyRelativeLayout.1
                @Override // android.os.Handler
                public void handleMessage(Message message) {
                    if (!MyRelativeLayout.this._run || MyRelativeLayout.this._timer == null) {
                        return;
                    }
                    MyRelativeLayout.this._timer.sendEmptyMessage(0);
                    MyRelativeLayout.this.hRotate.sendEmptyMessageDelayed(0, MyRelativeLayout.this._delay);
                }
            };
        }
        if (this._run) {
            return;
        }
        this._run = true;
        this.hRotate.sendEmptyMessageDelayed(0, this._delay);
    }

    public void stop() {
        this._run = false;
        this._timer = null;
    }

    public void setContainer(MyRelativeLayout myRelativeLayout) {
        this._container = myRelativeLayout;
    }

    @Override // android.view.ViewGroup
    public void addView(View view) {
        synchronized (this) {
            MyRelativeLayout myRelativeLayout = this._container;
            if (myRelativeLayout != null) {
                myRelativeLayout.addView(view);
                if (getVisibility() != 0) {
                    setVisibility(0);
                }
                this._childs++;
                return;
            }
            super.addView(view);
        }
    }

    public Rect getRect() {
        if (this._container != null) {
            MyRelativeLayout myRelativeLayout = this._container;
            return new Rect(0, 0, myRelativeLayout._iw, myRelativeLayout._ih);
        }
        return new Rect(0, 0, this._iw, this._ih);
    }

    @Override // android.view.ViewGroup, android.view.ViewManager
    public void removeView(View view) {
        synchronized (this) {
            MyRelativeLayout myRelativeLayout = this._container;
            if (myRelativeLayout != null) {
                myRelativeLayout.removeView(view);
                int i = this._childs - 1;
                this._childs = i;
                if (i == 0) {
                    setVisibility(8);
                }
                return;
            }
            super.removeView(view);
        }
    }
}
