package com.hyll.ViewCreator;

import android.graphics.Rect;
import android.os.Handler;
import android.os.Looper;
import android.view.animation.Animation;
import android.view.animation.RotateAnimation;
import android.widget.RelativeLayout;
import com.hyll.Controller.UnLockController;
import com.hyll.Utils.TreeNode;
import com.hyll.Utils.UtilsField;
import com.hyll.View.MyRelativeLayout;
import com.hyll.View.RotateImageView;
import java.util.concurrent.locks.Lock;

/* loaded from: classes2.dex */
public class CreatorAbsImgRotate extends IViewCreator {
    int _angleCur;
    int _angleEnd;
    float _angleRate;
    int _delay;
    int _idx;
    int _input;
    Lock _lock;
    int _loop;
    float _rate;
    String _rfield;
    float _rotate;
    boolean _run;
    String _simg;
    RotateImageView _view;
    RotateAnimation animation;
    boolean ost;
    String _mode = "";
    float _curangle = 0.0f;
    float _toangle = 0.0f;
    long _rotime = 0;
    Handler hCall = new Handler(Looper.getMainLooper());
    Runnable runnable = new Runnable() { // from class: com.hyll.ViewCreator.CreatorAbsImgRotate.2
        @Override // java.lang.Runnable
        public void run() {
            CreatorAbsImgRotate creatorAbsImgRotate = CreatorAbsImgRotate.this;
            creatorAbsImgRotate._loop--;
            if (CreatorAbsImgRotate.this._loop % 2 > 0) {
                CreatorAbsImgRotate.this._view.setVisibility(8);
            } else {
                CreatorAbsImgRotate.this._view.setVisibility(0);
            }
            if (CreatorAbsImgRotate.this._loop > 0) {
                CreatorAbsImgRotate.this.hCall.postDelayed(this, CreatorAbsImgRotate.this._delay);
            } else if (CreatorAbsImgRotate.this.ost) {
                CreatorAbsImgRotate.this._view.setVisibility(0);
            } else {
                CreatorAbsImgRotate.this._view.setVisibility(8);
            }
        }
    };

    @Override // com.hyll.ViewCreator.IViewCreator
    public String getLabel() {
        return null;
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public boolean setField(TreeNode treeNode) {
        return true;
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public boolean verify() {
        return false;
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public void onResize() {
        initSize();
        RelativeLayout.LayoutParams layoutParams = new RelativeLayout.LayoutParams(-1, -1);
        layoutParams.leftMargin = (int) this.il;
        layoutParams.topMargin = (int) this.it;
        layoutParams.width = (int) this.iw;
        layoutParams.height = (int) this.ih;
        this._view.setLayoutParams(layoutParams);
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public int create(int i, MyRelativeLayout myRelativeLayout, TreeNode treeNode, Rect rect, float f) {
        super.create(i, myRelativeLayout, treeNode, rect, f);
        this._idx = i;
        this._node = treeNode;
        this._view = new RotateImageView(myRelativeLayout.getContext());
        this._prect = new Rect(rect);
        this._node = treeNode;
        this._parent = myRelativeLayout;
        initSize();
        this._angleCur = 0;
        this._angleEnd = 0;
        this._angleRate = 0.0f;
        this._run = false;
        this._rfield = treeNode.get("rfield");
        float f2 = treeNode.getFloat("rotate");
        this._rotate = f2;
        this._angleCur = (int) f2;
        this._rate = treeNode.getFloat("rate");
        this._mode = treeNode.get(UnLockController.MODE);
        RelativeLayout.LayoutParams layoutParams = new RelativeLayout.LayoutParams(-1, -1);
        layoutParams.leftMargin = (int) this.il;
        layoutParams.topMargin = (int) this.it;
        layoutParams.width = (int) this.iw;
        layoutParams.height = (int) this.ih;
        String str = treeNode.get("visibile.default");
        this._simg = str;
        if (!str.equals("1")) {
            this._view.setVisibility(8);
        }
        String str2 = treeNode.get("image.default");
        this._simg = str2;
        if (!str2.isEmpty()) {
            this._view.setImage(this._simg);
            this._view.setCenter(this.iw / 2.0f, this.ih / 2.0f);
            this._view.setDegree(this._rotate);
            this._view.invalidate();
        }
        myRelativeLayout.addView(this._view, layoutParams);
        if (treeNode.get("hasspace").equals("1")) {
            return (int) this.ih;
        }
        return 0;
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public boolean updateField(TreeNode treeNode) {
        boolean z;
        TreeNode treeNodeNode = this._node.node("visibile");
        String str = this._node.get("field");
        if (str.isEmpty()) {
            z = false;
        } else {
            String str2 = treeNode.get(str);
            if (str2.isEmpty()) {
                str2 = "default";
            }
            String str3 = treeNodeNode.get(str2);
            if (str3.isEmpty()) {
                str3 = treeNodeNode.get("default");
            }
            if (str3.equals("1") || str3.equalsIgnoreCase("true")) {
                if (this._view.getVisibility() != 0) {
                    this._view.setVisibility(0);
                }
                z = true;
            } else {
                if (this._view.getVisibility() != 8) {
                    this._view.setVisibility(8);
                }
                z = false;
            }
        }
        if (!z) {
            rotaImage(treeNode);
            return true;
        }
        TreeNode treeNodeNode2 = this._node.node("image");
        String str4 = this._node.get("field");
        String str5 = "";
        int i = 0;
        while (true) {
            String str6 = treeNode.get(str4);
            str5 = str5 + str6;
            i++;
            String str7 = this._node.get("field" + i);
            if (str6.isEmpty()) {
                break;
            }
            str4 = str7;
        }
        if (str5.isEmpty()) {
            str5 = "default";
        }
        String str8 = treeNodeNode2.get(str5);
        if (str8.isEmpty()) {
            str8 = treeNodeNode2.get("default");
        }
        if (!str8.isEmpty()) {
            if (!str8.equals(this._simg)) {
                this._simg = str8;
                this._view.setImage(str8);
                this._view.setCenter(this.iw / 2.0f, this.ih / 2.0f);
                this._view.invalidate();
            }
        } else {
            this._view.setBackgroundResource(0);
        }
        rotaImage(treeNode);
        return true;
    }

    public void doRotate(float f, float f2) {
        if (this.animation == null || System.currentTimeMillis() - this._rotime > 1000) {
            RotateAnimation rotateAnimation = new RotateAnimation(f, f2, 1, 0.5f, 1, 0.5f);
            this.animation = rotateAnimation;
            rotateAnimation.setDuration(500L);
            this.animation.setRepeatCount(0);
            this.animation.setFillAfter(true);
            this._view.startAnimation(this.animation);
            this._curangle = f2;
            this._toangle = 0.0f;
            this.animation.setAnimationListener(new Animation.AnimationListener() { // from class: com.hyll.ViewCreator.CreatorAbsImgRotate.1
                @Override // android.view.animation.Animation.AnimationListener
                public void onAnimationRepeat(Animation animation) {
                }

                @Override // android.view.animation.Animation.AnimationListener
                public void onAnimationStart(Animation animation) {
                }

                @Override // android.view.animation.Animation.AnimationListener
                public void onAnimationEnd(Animation animation) {
                    CreatorAbsImgRotate.this.animation = null;
                    if (CreatorAbsImgRotate.this._toangle > 0.1d) {
                        CreatorAbsImgRotate creatorAbsImgRotate = CreatorAbsImgRotate.this;
                        creatorAbsImgRotate.doRotate(creatorAbsImgRotate._curangle, CreatorAbsImgRotate.this._toangle);
                        CreatorAbsImgRotate.this._toangle = 0.0f;
                    }
                }
            });
            return;
        }
        this._toangle = f2;
    }

    public void rotaImage(TreeNode treeNode) {
        float f = treeNode.getFloat(this._rfield);
        if (this._mode.equals("eng_rmp")) {
            TreeNode treeNodeCurdev = UtilsField.curdev();
            if (treeNodeCurdev == null) {
                return;
            }
            if (treeNodeCurdev.get("lloc.eng").equals("1")) {
                int iRandom = treeNodeCurdev.getInt("lloc.speed");
                if (iRandom == 0) {
                    iRandom = ((int) (Math.random() * 18.0d)) % 5;
                }
                doRotate(this._curangle, (((iRandom % 30) / 30.0f) * 90.0f) + 39.0f);
                return;
            }
            float f2 = this._curangle;
            if (f2 > 0.1d) {
                doRotate(f2, 0.0f);
                return;
            }
            return;
        }
        doRotate(this._curangle, (f * this._rate) + this._rotate);
    }
}
