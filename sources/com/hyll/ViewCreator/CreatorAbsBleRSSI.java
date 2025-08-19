package com.hyll.ViewCreator;

import android.graphics.Rect;
import android.graphics.drawable.GradientDrawable;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.widget.RelativeLayout;
import com.hyll.Cmd.IAction;
import com.hyll.Controller.ConfigActivity;
import com.hyll.Utils.DensityUtil;
import com.hyll.Utils.TreeNode;
import com.hyll.View.LImageButton;
import com.hyll.View.MyRelativeLayout;
import com.hyll.ble.BLESend;
import com.hyll.ble.IBleCmd;

/* loaded from: classes2.dex */
public class CreatorAbsBleRSSI extends IViewCreator implements IAction.Delegate, IBleCmd.BleRssiListener {
    String _bind;
    int _cl;
    int _cmr;
    int _cr;
    int _ct;
    LImageButton _imglock;
    LImageButton _imgunlock;
    MyRelativeLayout _laylock;
    MyRelativeLayout _layout;
    MyRelativeLayout _layunlock;
    int _lh;
    int _ll;
    LImageButton _local;
    int _lw;
    int _oval;
    RelativeLayout.LayoutParams _params;
    RelativeLayout.LayoutParams _params2;
    float _step;
    float _step_split;
    long _t;
    int _val;
    MyRelativeLayout lev1;
    MyRelativeLayout lev2;
    MyRelativeLayout lev3;
    long _stime = 0;
    private float pos_x = 0.0f;
    int _il = 0;
    int _lst_il = 0;
    View.OnTouchListener _lisunlock = new View.OnTouchListener() { // from class: com.hyll.ViewCreator.CreatorAbsBleRSSI.1
        @Override // android.view.View.OnTouchListener
        public boolean onTouch(View view, MotionEvent motionEvent) throws NumberFormatException {
            if (motionEvent.getAction() == 0 || motionEvent.getAction() == 11 || motionEvent.getAction() == 9) {
                CreatorAbsBleRSSI.this.pos_x = motionEvent.getX() + CreatorAbsBleRSSI.this.il;
                CreatorAbsBleRSSI creatorAbsBleRSSI = CreatorAbsBleRSSI.this;
                creatorAbsBleRSSI._lst_il = creatorAbsBleRSSI._il;
            } else if (motionEvent.getAction() == 2 || motionEvent.getAction() == 1 || motionEvent.getAction() == 4) {
                float x = (motionEvent.getX() + ((RelativeLayout.LayoutParams) CreatorAbsBleRSSI.this._imgunlock.getLayoutParams()).leftMargin) - CreatorAbsBleRSSI.this.pos_x;
                if (CreatorAbsBleRSSI.this.il + x < (CreatorAbsBleRSSI.this._cl + CreatorAbsBleRSSI.this._cr) - (CreatorAbsBleRSSI.this._params.width / 2)) {
                    CreatorAbsBleRSSI.this._params.leftMargin = (CreatorAbsBleRSSI.this._cl + CreatorAbsBleRSSI.this._cr) - (CreatorAbsBleRSSI.this._params.width / 2);
                } else if (CreatorAbsBleRSSI.this.il + x > ((CreatorAbsBleRSSI.this._cl + CreatorAbsBleRSSI.this._cmr) - CreatorAbsBleRSSI.this._step_split) - (CreatorAbsBleRSSI.this._params.width / 2)) {
                    CreatorAbsBleRSSI.this._params.leftMargin = (int) (((CreatorAbsBleRSSI.this._cl + CreatorAbsBleRSSI.this._cmr) - CreatorAbsBleRSSI.this._step_split) - (CreatorAbsBleRSSI.this._params.width / 2));
                } else {
                    CreatorAbsBleRSSI.this._params.leftMargin = (int) (CreatorAbsBleRSSI.this.il + x);
                }
                CreatorAbsBleRSSI.this._imgunlock.setLayoutParams(CreatorAbsBleRSSI.this._params);
                CreatorAbsBleRSSI.this.updateCircle(1, motionEvent.getAction() == 1 || motionEvent.getAction() == 4);
            } else {
                motionEvent.getAction();
            }
            return false;
        }
    };
    private float pos2_x = 0.0f;
    int _il2 = 0;
    int _lst_il2 = 0;
    View.OnTouchListener _lislock = new View.OnTouchListener() { // from class: com.hyll.ViewCreator.CreatorAbsBleRSSI.2
        @Override // android.view.View.OnTouchListener
        public boolean onTouch(View view, MotionEvent motionEvent) throws NumberFormatException {
            if (motionEvent.getAction() == 0 || motionEvent.getAction() == 11 || motionEvent.getAction() == 9) {
                CreatorAbsBleRSSI.this.pos2_x = motionEvent.getX() + CreatorAbsBleRSSI.this.il;
            } else {
                boolean z = true;
                if (motionEvent.getAction() == 2 || motionEvent.getAction() == 1 || motionEvent.getAction() == 4) {
                    float x = (motionEvent.getX() + ((RelativeLayout.LayoutParams) CreatorAbsBleRSSI.this._imglock.getLayoutParams()).leftMargin) - CreatorAbsBleRSSI.this.pos2_x;
                    Log.e("zwm aaa", x + "aa" + motionEvent.getX());
                    if (CreatorAbsBleRSSI.this.il + x < ((CreatorAbsBleRSSI.this._cl + CreatorAbsBleRSSI.this._cr) - (CreatorAbsBleRSSI.this._params2.width / 2)) + CreatorAbsBleRSSI.this._step_split) {
                        CreatorAbsBleRSSI.this._params2.leftMargin = (int) (((CreatorAbsBleRSSI.this._cl + CreatorAbsBleRSSI.this._cr) - (CreatorAbsBleRSSI.this._params2.width / 2)) + CreatorAbsBleRSSI.this._step_split);
                    } else if (CreatorAbsBleRSSI.this.il + x > (CreatorAbsBleRSSI.this._cl + CreatorAbsBleRSSI.this._cmr) - (CreatorAbsBleRSSI.this._params2.width / 2)) {
                        CreatorAbsBleRSSI.this._params2.leftMargin = (CreatorAbsBleRSSI.this._cl + CreatorAbsBleRSSI.this._cmr) - (CreatorAbsBleRSSI.this._params2.width / 2);
                    } else {
                        CreatorAbsBleRSSI.this._params2.leftMargin = (int) (CreatorAbsBleRSSI.this.il + x);
                    }
                    CreatorAbsBleRSSI.this._imglock.setLayoutParams(CreatorAbsBleRSSI.this._params2);
                    CreatorAbsBleRSSI creatorAbsBleRSSI = CreatorAbsBleRSSI.this;
                    if (motionEvent.getAction() != 1 && motionEvent.getAction() != 4) {
                        z = false;
                    }
                    creatorAbsBleRSSI.updateCircle(0, z);
                } else {
                    motionEvent.getAction();
                }
            }
            return false;
        }
    };
    boolean _initrssi = false;

    @Override // com.hyll.Cmd.IAction.Delegate
    public void beginExecute(int i, TreeNode treeNode) {
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public void changeLang(TreeNode treeNode) {
    }

    @Override // com.hyll.Cmd.IAction.Delegate
    public void endExecute(int i, TreeNode treeNode) {
    }

    @Override // com.hyll.Cmd.IAction.Delegate
    public void finishExecute(int i, TreeNode treeNode) {
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public String getLabel() {
        return null;
    }

    public void updateImgs() {
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public boolean verify() {
        return false;
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public int create(int i, MyRelativeLayout myRelativeLayout, TreeNode treeNode, Rect rect, float f) throws NumberFormatException {
        super.create(i, myRelativeLayout, treeNode, rect, f);
        this._layout = new MyRelativeLayout(myRelativeLayout.getContext());
        this._laylock = new MyRelativeLayout(myRelativeLayout.getContext());
        this._layunlock = new MyRelativeLayout(myRelativeLayout.getContext());
        this._imgunlock = new LImageButton(myRelativeLayout.getContext());
        this._imglock = new LImageButton(myRelativeLayout.getContext());
        LImageButton lImageButton = new LImageButton(myRelativeLayout.getContext());
        this._local = lImageButton;
        lImageButton.setClickable(false);
        this._gv = this._imgunlock;
        this._vidx = i;
        this._trans = myRelativeLayout.trans();
        this._prect = new Rect(rect);
        this._node = treeNode;
        this._parent = myRelativeLayout;
        initSize();
        this._il2 = this._il;
        this._cl = (int) (this._node.getInt("center.left") * this._parent._sx);
        this._ct = (int) (this._node.getInt("center.top") * this._parent._sx);
        this._cr = (int) (this._node.getInt("center.radius") * this._parent._sx);
        int i2 = (int) (this._node.getInt("center.max_radius") * this._parent._sx);
        this._cmr = i2;
        float f2 = (i2 - this._cr) / 40.0f;
        this._step = f2;
        this._step_split = f2 * 5.0f;
        this._ll = (int) (this._node.getInt("local.left") * this._parent._sx);
        this._lw = (int) (this._node.getInt("local.width") * this._parent._sx);
        this._lh = (int) (this._node.getInt("local.height") * this._parent._sx);
        this._bind = this._node.get("bind");
        if (this.ih < DensityUtil.dip2px(myRelativeLayout.getContext(), 40.0f)) {
            this.it -= (DensityUtil.dip2px(myRelativeLayout.getContext(), 40.0f) - this.ih) / 2.0f;
            this.ih = DensityUtil.dip2px(myRelativeLayout.getContext(), 40.0f);
        }
        RelativeLayout.LayoutParams layoutParams = new RelativeLayout.LayoutParams(-1, -1);
        layoutParams.leftMargin = (int) this.il;
        layoutParams.topMargin = (int) this.it;
        layoutParams.width = (int) this.iw;
        layoutParams.height = (int) this.ih;
        this._imgunlock.setImage(this._node.get("unlock.image"));
        this._imglock.setImage(this._node.get("lock.image"));
        this._local.setImage(this._node.get("local.image"));
        RelativeLayout.LayoutParams layoutParams2 = new RelativeLayout.LayoutParams(-1, -1);
        this._params = layoutParams2;
        layoutParams2.leftMargin = (int) (this.il + (this._node.getInt("unlock.left") * this._parent._sx));
        this._params.topMargin = (int) (this.il + (this._node.getInt("unlock.top") * this._parent._sx));
        this._params.width = (int) (this._node.getInt("unlock.width") * this._parent._sx);
        this._params.height = (int) (this._node.getInt("unlock.height") * this._parent._sx);
        RelativeLayout.LayoutParams layoutParams3 = new RelativeLayout.LayoutParams(-1, -1);
        this._params2 = layoutParams3;
        layoutParams3.leftMargin = (int) (this.il + (this._node.getInt("lock.left") * this._parent._sx));
        this._params2.topMargin = (int) (this.il + (this._node.getInt("lock.top") * this._parent._sx));
        this._params2.width = (int) (this._node.getInt("lock.width") * this._parent._sx);
        this._params2.height = (int) (this._node.getInt("lock.height") * this._parent._sx);
        myRelativeLayout.addView(this._laylock);
        myRelativeLayout.addView(this._layunlock);
        myRelativeLayout.addView(this._layout, layoutParams);
        this._layout.addView(this._imgunlock, this._params);
        this._layout.addView(this._imglock, this._params2);
        this._layout.addView(this._local);
        this._imgunlock.setOnTouchListener(this._lisunlock);
        this._imglock.setOnTouchListener(this._lislock);
        updateCircle(0, false);
        return rect.height();
    }

    public void updateLocal(int i) {
        if (i < 50) {
            i = 50;
        } else if (i > 90) {
            i = 90;
        }
        int i2 = (int) (this._step * (i - 50));
        RelativeLayout.LayoutParams layoutParams = new RelativeLayout.LayoutParams(-1, -1);
        layoutParams.leftMargin = this._cl + i2 + (this._lw / 2);
        layoutParams.topMargin = this._ct - (this._lw / 2);
        int i3 = this._lw;
        layoutParams.width = i3;
        layoutParams.height = i3;
        this._local.setLayoutParams(layoutParams);
    }

    public void updateCircle(int i, boolean z) throws NumberFormatException {
        if (i == 1) {
            if (this._params.leftMargin + (this._params.width / 2) > (this._params2.leftMargin + (this._params2.width / 2)) - this._step_split) {
                this._params2.leftMargin = (int) (this._params.leftMargin + this._step_split);
            }
        } else if (i == 0) {
            if (this._params.leftMargin + (this._params.width / 2) > (this._params2.leftMargin + (this._params2.width / 2)) - this._step_split) {
                this._params.leftMargin = (int) (this._params2.leftMargin - this._step_split);
            }
            float f = this._params.leftMargin;
            int i2 = this._cl;
            int i3 = this._cr;
            float f2 = this._step_split;
            if (f < (i2 + i3) - f2) {
                this._params.leftMargin = (int) ((i2 + i3) - f2);
            }
        }
        int i4 = (int) (this._node.getInt("unlock.layer.borderWidth") * this._parent._sx);
        int i5 = (this._params.leftMargin - this._cl) + (this._params.width / 2);
        int argb = DensityUtil.getArgb(this._node.get("unlock.layer.borderColor"));
        int argb2 = DensityUtil.getArgb(this._node.get("unlock.layer.backgroundColor"));
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setColor(argb2);
        gradientDrawable.setCornerRadius(i5);
        gradientDrawable.setStroke(i4, argb);
        this._layunlock.setBackground(gradientDrawable);
        RelativeLayout.LayoutParams layoutParams = new RelativeLayout.LayoutParams(-1, -1);
        layoutParams.leftMargin = (int) ((this._cl - i5) + this.il);
        layoutParams.topMargin = (int) ((this._ct - i5) + this.it);
        int i6 = i5 * 2;
        layoutParams.width = i6;
        layoutParams.height = i6;
        this._layunlock.setLayoutParams(layoutParams);
        int i7 = (int) (this._node.getInt("lock.layer.borderWidth") * this._parent._sx);
        int i8 = (this._params2.leftMargin - this._cl) + (this._params2.width / 2);
        int argb3 = DensityUtil.getArgb(this._node.get("lock.layer.borderColor"));
        int argb4 = DensityUtil.getArgb(this._node.get("lock.layer.backgroundColor"));
        GradientDrawable gradientDrawable2 = new GradientDrawable();
        gradientDrawable2.setColor(argb4);
        gradientDrawable2.setCornerRadius(i8);
        gradientDrawable2.setStroke(i7, argb3);
        this._laylock.setBackground(gradientDrawable2);
        RelativeLayout.LayoutParams layoutParams2 = new RelativeLayout.LayoutParams(-1, -1);
        layoutParams2.leftMargin = (int) ((this._cl - i8) + this.il);
        layoutParams2.topMargin = (int) ((this._ct - i8) + this.it);
        int i9 = i8 * 2;
        layoutParams2.width = i9;
        layoutParams2.height = i9;
        this._laylock.setLayoutParams(layoutParams2);
        int i10 = (int) ((((this._params.leftMargin - this._cl) + (this._params.width / 2)) - this._cr) / this._step);
        int i11 = (int) ((((this._params2.leftMargin - this._cl) + (this._params2.width / 2)) - this._cr) / this._step);
        TreeNode treeNode = new TreeNode();
        treeNode.set("rssi_unlock", i10 + "");
        treeNode.set("rssi_lock", i11 + "");
        ViewHelper.updateField(this._vidx, treeNode);
        if (z) {
            BLESend.setRssiSettingValue(i10 + 50, i11 + 50);
        }
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public boolean setField(TreeNode treeNode) {
        treeNode.set(this._node.get("field"), this._val + "");
        return true;
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public boolean updateField(TreeNode treeNode) {
        if (System.currentTimeMillis() - this._stime >= 8000 && this._imgunlock != null && !this._node.get("field").isEmpty()) {
            ConfigActivity.topActivity().runOnUiThread(new Runnable() { // from class: com.hyll.ViewCreator.CreatorAbsBleRSSI.3
                @Override // java.lang.Runnable
                public void run() {
                }
            });
        }
        return true;
    }

    @Override // com.hyll.Cmd.IAction.Delegate
    public void exceptinExecute(int i, TreeNode treeNode) {
        this._val = this._oval;
        ConfigActivity.topActivity().runOnUiThread(new Runnable() { // from class: com.hyll.ViewCreator.CreatorAbsBleRSSI.4
            @Override // java.lang.Runnable
            public void run() {
            }
        });
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public void viewDidAppear() {
        BLESend.getRssiSettingValue(true, this);
        if (this.lev1 == null) {
            IViewCreator creator = ViewHelper.getCreator(this._vidx, "lock_lev1");
            if (creator != null) {
                MyRelativeLayout myRelativeLayout = (MyRelativeLayout) creator.getView();
                this.lev1 = myRelativeLayout;
                myRelativeLayout.setClickable(true);
                this.lev1.setOnClickListener(new View.OnClickListener() { // from class: com.hyll.ViewCreator.CreatorAbsBleRSSI.5
                    @Override // android.view.View.OnClickListener
                    public void onClick(View view) throws NumberFormatException {
                        CreatorAbsBleRSSI.this._initrssi = false;
                        CreatorAbsBleRSSI.this.onRssi(65, 58);
                        BLESend.setRssiSettingValue(58, 65);
                    }
                });
            }
            IViewCreator creator2 = ViewHelper.getCreator(this._vidx, "lock_lev2");
            if (creator2 != null) {
                MyRelativeLayout myRelativeLayout2 = (MyRelativeLayout) creator2.getView();
                this.lev2 = myRelativeLayout2;
                myRelativeLayout2.setClickable(true);
                this.lev2.setOnClickListener(new View.OnClickListener() { // from class: com.hyll.ViewCreator.CreatorAbsBleRSSI.6
                    @Override // android.view.View.OnClickListener
                    public void onClick(View view) throws NumberFormatException {
                        CreatorAbsBleRSSI.this._initrssi = false;
                        CreatorAbsBleRSSI.this.onRssi(70, 63);
                        BLESend.setRssiSettingValue(63, 70);
                    }
                });
            }
            IViewCreator creator3 = ViewHelper.getCreator(this._vidx, "lock_lev3");
            if (creator3 != null) {
                MyRelativeLayout myRelativeLayout3 = (MyRelativeLayout) creator3.getView();
                this.lev3 = myRelativeLayout3;
                myRelativeLayout3.setClickable(true);
                this.lev3.setOnClickListener(new View.OnClickListener() { // from class: com.hyll.ViewCreator.CreatorAbsBleRSSI.7
                    @Override // android.view.View.OnClickListener
                    public void onClick(View view) throws NumberFormatException {
                        CreatorAbsBleRSSI.this._initrssi = false;
                        CreatorAbsBleRSSI.this.onRssi(76, 71);
                        BLESend.setRssiSettingValue(71, 76);
                    }
                });
            }
        }
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public void viewDidDisappear() {
        BLESend.getRssiSettingValue(false, null);
    }

    @Override // com.hyll.ble.IBleCmd.BleRssiListener
    public void onRssi(int i) {
        updateLocal(i);
    }

    @Override // com.hyll.ble.IBleCmd.BleRssiListener
    public void onRssi(int i, int i2) throws NumberFormatException {
        if (i < 55) {
            i = 55;
        } else if (i > 90) {
            i = 90;
        }
        if (i2 < 50) {
            i2 = 50;
        } else if (i2 > 85) {
            i2 = 85;
        }
        int i3 = i - 50;
        int i4 = i2 - 50;
        if (this._initrssi) {
            return;
        }
        this._initrssi = true;
        this._params2.leftMargin = (int) (((this._cl + this._cr) + (i3 * this._step)) - (r0.width / 2));
        this._imglock.setLayoutParams(this._params2);
        this._params.leftMargin = (int) (((this._cl + this._cr) + (i4 * this._step)) - (r0.width / 2));
        this._imgunlock.setLayoutParams(this._params);
        updateCircle(2, false);
        TreeNode treeNode = new TreeNode();
        treeNode.set("rssi_unlock", i4 + "");
        treeNode.set("rssi_lock", i3 + "");
        ViewHelper.updateField(this._vidx, treeNode);
    }
}
