package com.hyll.ViewCreator;

import android.graphics.Rect;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.view.animation.LinearInterpolator;
import android.view.animation.RotateAnimation;
import android.widget.RelativeLayout;
import com.hyll.Cmd.CmdHelper;
import com.hyll.Controller.ConfigActivity;
import com.hyll.Data.DataHelper;
import com.hyll.Formatter.FormatterHelper;
import com.hyll.Utils.TreeNode;
import com.hyll.View.LImageView;
import com.hyll.View.MyRelativeLayout;
import com.hyll.cyhy2.R;
import java.util.ArrayList;

/* loaded from: classes2.dex */
public class CreatorAbsImgAmi extends IViewCreator {
    TreeNode _act;
    String _fld;
    int _idx;
    ArrayList<String> _imglst = new ArrayList<>();
    int _input;
    String _sbg;
    String _simg;
    LImageView _view;
    Animation hyperspaceJumpAnimation;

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
        this._view = new LImageView(myRelativeLayout.getContext());
        this._prect = new Rect(rect);
        this._node = treeNode;
        this._parent = myRelativeLayout;
        initSize();
        this._idx = i;
        this._act = this._node.node("actions");
        this._delay = this._node.getInt("delay");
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
        this._hidden_field = treeNode.get("visibile.field");
        if (this._hidden_field.isEmpty()) {
            this._hidden_field = treeNode.get("field");
        }
        String str2 = treeNode.get("image");
        this._simg = str2;
        if (str2.isEmpty()) {
            this._view.setImage(treeNode.get("image.animation"));
        } else {
            this._view.setImage(this._simg);
        }
        if (this._node.has("style.alhpa")) {
            this._view.setAlpha(this._node.getFloat("style.alpha"));
        }
        if (this._node.getFloat("alpha") >= 0.1d) {
            this._view.setAlpha(this._node.getFloat("alpha"));
        }
        if (this._node.get("longclick").equals("1") || this._node.getInt("tkeep") > 2) {
            this._view.setLongClickable(true);
            this._view.setOnLongClickListener(new View.OnLongClickListener() { // from class: com.hyll.ViewCreator.CreatorAbsImgAmi.1
                @Override // android.view.View.OnLongClickListener
                public boolean onLongClick(View view) {
                    CmdHelper.viewAction(CreatorAbsImgAmi.this._idx, CreatorAbsImgAmi.this._widget, CreatorAbsImgAmi.this._node, null, CreatorAbsImgAmi.this._trans);
                    return false;
                }
            });
        }
        if (this._node.get("click").equals("1") || this._node.get("clickable").equals("1")) {
            this._view.setOnClickListener(new View.OnClickListener() { // from class: com.hyll.ViewCreator.CreatorAbsImgAmi.2
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    CmdHelper.viewAction(CreatorAbsImgAmi.this._idx, CreatorAbsImgAmi.this._widget, CreatorAbsImgAmi.this._node, null, CreatorAbsImgAmi.this._trans + CreatorAbsImgAmi.this._node.get("trans_subfix"));
                }
            });
        }
        if (this._node.get("ro").equals("-1")) {
            RotateAnimation rotateAnimation = new RotateAnimation(360.0f, 0.0f, 1, 0.5f, 1, 0.5f);
            this.hyperspaceJumpAnimation = rotateAnimation;
            rotateAnimation.setInterpolator(new LinearInterpolator());
            this.hyperspaceJumpAnimation.setDuration(2000L);
            this.hyperspaceJumpAnimation.setRepeatCount(-1);
            this.hyperspaceJumpAnimation.setStartOffset(0L);
        } else {
            this.hyperspaceJumpAnimation = AnimationUtils.loadAnimation(ConfigActivity.topActivity(), R.anim.loading_animation);
        }
        myRelativeLayout.addView(this._view, layoutParams);
        if (treeNode.get("hasspace").equals("1")) {
            return (int) this.ih;
        }
        return 0;
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public boolean updateField(TreeNode treeNode) {
        TreeNode treeNodeNode = this._node.node("visibile");
        this._node.get("field");
        if (!this._hidden_field.isEmpty()) {
            String str = DataHelper.getval(this._node, treeNode, this._hidden_field);
            if (str.isEmpty()) {
                str = "default";
            }
            String str2 = treeNodeNode.get(str);
            if (str2.isEmpty()) {
                str2 = treeNodeNode.get("default");
            }
            if (str2.equals("1") || str2.equals("true")) {
                TreeNode treeNodeNode2 = this._node.node("run");
                String str3 = FormatterHelper.get(this._node, treeNode);
                if (str3.isEmpty()) {
                    str3 = "default";
                }
                String str4 = treeNodeNode2.get(str3);
                if (str4.isEmpty()) {
                    str4 = treeNodeNode2.get("default");
                }
                if (str4.equals("1") || str4.equals("true")) {
                    this._simg = str4;
                    if (this._view.getVisibility() != 8) {
                        return true;
                    }
                    this._view.setVisibility(0);
                    this._view.clearAnimation();
                    this._view.startAnimation(this.hyperspaceJumpAnimation);
                    this._simg = str4;
                    return true;
                }
                if (this._view.getVisibility() == 8) {
                    this._view.setVisibility(0);
                }
                this._view.clearAnimation();
                this._simg = "";
                return true;
            }
            this._simg = str2;
            if (this._view.getVisibility() == 0) {
                this._view.setVisibility(8);
                this._view.clearAnimation();
            }
            this._simg = "";
            return true;
        }
        if (this._view.getVisibility() != 0) {
            return true;
        }
        this._view.setVisibility(8);
        this._view.clearAnimation();
        return true;
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public void viewDidDisappear() {
        this._view.clearAnimation();
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public void viewDidAppear() {
        if (this._view.getVisibility() == 0) {
            this._view.clearAnimation();
            this._view.startAnimation(this.hyperspaceJumpAnimation);
        }
    }
}
