package com.hyll.ViewCreator;

import android.graphics.Rect;
import android.view.MotionEvent;
import android.view.View;
import android.widget.CompoundButton;
import android.widget.RelativeLayout;
import com.hyll.Cmd.CmdHelper;
import com.hyll.Cmd.IAction;
import com.hyll.Controller.ConfigActivity;
import com.hyll.Utils.DensityUtil;
import com.hyll.Utils.ImageLoader;
import com.hyll.Utils.ResUtil;
import com.hyll.Utils.TreeNode;
import com.hyll.Utils.UtilsApp;
import com.hyll.View.MyRelativeLayout;
import com.hyll.cyhy2.R;
import com.kyleduo.switchbutton.SwitchButton;

/* loaded from: classes2.dex */
public class CreatorAbsSw extends IViewCreator implements IAction.Delegate {
    int _click = 0;
    RelativeLayout _layout;
    View _line;
    SwitchButton _switch;
    TreeNode ptree;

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

    @Override // com.hyll.ViewCreator.IViewCreator
    public boolean verify() {
        return false;
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public int create(int i, MyRelativeLayout myRelativeLayout, TreeNode treeNode, Rect rect, float f) {
        TreeNode treeNode2 = new TreeNode();
        treeNode.getFloat("style.text.ems");
        super.create(i, myRelativeLayout, treeNode, rect, f);
        this._vidx = i;
        this._trans = myRelativeLayout.trans();
        this._prect = new Rect(rect);
        this._node = treeNode;
        this._parent = myRelativeLayout;
        initSize();
        rect.set((int) this.il, (int) this.it, (int) this.iw, (int) this.ih);
        this._layout = new RelativeLayout(myRelativeLayout.getContext());
        this._line = new View(myRelativeLayout.getContext());
        this._switch = new SwitchButton(myRelativeLayout.getContext());
        String str = this._node.get("style.button.background");
        if (str.equalsIgnoreCase("transparent")) {
            this._layout.setBackgroundResource(R.drawable.transparent);
        } else if (!str.isEmpty()) {
            if (str.charAt(0) == '@') {
                int draw = ResUtil.getDraw(str);
                if (draw > 0) {
                    this._layout.setBackgroundResource(draw);
                }
            } else {
                this._layout.setBackground(ImageLoader.getDrawable(ConfigActivity.topActivity(), str));
            }
        } else if (this._node.has("style.layer")) {
            this._layout.setOnTouchListener(new View.OnTouchListener() { // from class: com.hyll.ViewCreator.CreatorAbsSw.1
                @Override // android.view.View.OnTouchListener
                public boolean onTouch(View view, MotionEvent motionEvent) {
                    if (motionEvent.getAction() == 0 || motionEvent.getAction() == 11 || motionEvent.getAction() == 9) {
                        CreatorAbsSw.this._layout.setBackground(DensityUtil.getLayerPress(CreatorAbsSw.this._node.node("style.layer")));
                        return false;
                    }
                    CreatorAbsSw.this._layout.setBackground(DensityUtil.getLayerStatus(CreatorAbsSw.this._node.node("style.layer")));
                    return false;
                }
            });
        } else {
            this._layout.setBackgroundResource(R.drawable.relative_layout_selector);
        }
        this._layout.setClickable(true);
        if (!this._node.get("separator.color").isEmpty()) {
            this._line.setBackgroundColor(DensityUtil.getArgb(this._node.get("separator.color")));
        } else {
            this._line.setBackgroundColor(myRelativeLayout.getResources().getColor(R.color.devide_line));
        }
        RelativeLayout.LayoutParams layoutParams = new RelativeLayout.LayoutParams(-1, -1);
        layoutParams.leftMargin = rect.left;
        layoutParams.topMargin = rect.top;
        layoutParams.width = rect.width();
        layoutParams.height = rect.height();
        RelativeLayout.LayoutParams layoutParams2 = new RelativeLayout.LayoutParams(-1, -1);
        if (this._node.get("style.icon.hide").equals("1")) {
            layoutParams2.leftMargin = (int) (rect.height() * 0.1d);
            layoutParams2.topMargin = 0;
            layoutParams2.width = (int) ((rect.width() - (rect.height() * 0.5f)) - DensityUtil.dip2px(myRelativeLayout.getContext(), 70.0f));
            layoutParams2.height = rect.height();
        } else {
            layoutParams2.leftMargin = (int) (rect.height() * 1.1d);
            layoutParams2.topMargin = 0;
            layoutParams2.width = (int) ((rect.width() - (rect.height() * 1.5f)) - DensityUtil.dip2px(myRelativeLayout.getContext(), 70.0f));
            layoutParams2.height = rect.height();
        }
        RelativeLayout.LayoutParams layoutParams3 = new RelativeLayout.LayoutParams(-1, -1);
        layoutParams3.leftMargin = 0;
        layoutParams3.topMargin = rect.height() - 1;
        layoutParams3.width = rect.width();
        layoutParams3.height = rect.height();
        RelativeLayout.LayoutParams layoutParams4 = new RelativeLayout.LayoutParams(-1, -1);
        layoutParams4.leftMargin = rect.width() - DensityUtil.dip2px(myRelativeLayout.getContext(), 70.0f);
        layoutParams4.topMargin = (int) (rect.height() * 0.1d);
        layoutParams4.width = DensityUtil.dip2px(myRelativeLayout.getContext(), 50.0f);
        layoutParams4.height = (int) (rect.height() * 0.8d);
        if (this._node.get("stylelink").isEmpty()) {
            this.ptree = this._node;
        } else {
            this.ptree = UtilsApp.gsAppCfg().node(this._node.get("stylelink"));
        }
        this.ptree.get("style.switch.background").isEmpty();
        this._switch.setThumbMargin(-1.0f, -1.0f, -1.0f, -1.0f);
        this._switch.setAnimationDuration(300L);
        this._switch.setBackRadius(1.6f);
        this._switch.setThumbDrawableRes(R.drawable.ios_thumb_selector);
        this._switch.setBackDrawableRes(R.drawable.ios_back_drawable);
        myRelativeLayout.addView(this._switch, layoutParams);
        if (ViewHelper.hasBind(treeNode)) {
            treeNode2.set(this._node.get("field"), ViewHelper.getBind(treeNode));
            updateField(treeNode2);
        }
        this._switch.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { // from class: com.hyll.ViewCreator.CreatorAbsSw.2
            @Override // android.widget.CompoundButton.OnCheckedChangeListener
            public void onCheckedChanged(CompoundButton compoundButton, boolean z) {
                if (CreatorAbsSw.this._click == 0) {
                    return;
                }
                if (!CreatorAbsSw.this._node.get("actionon").isEmpty() && z) {
                    TreeNode treeNode3 = CreatorAbsSw.this._widget;
                    String str2 = CreatorAbsSw.this._node.get("actionon");
                    CreatorAbsSw creatorAbsSw = CreatorAbsSw.this;
                    CmdHelper.ctrlAction(treeNode3, str2, creatorAbsSw, creatorAbsSw._vidx, CreatorAbsSw.this._trans);
                } else if (!CreatorAbsSw.this._node.get("actionoff").isEmpty() && !z) {
                    TreeNode treeNode4 = CreatorAbsSw.this._widget;
                    String str3 = CreatorAbsSw.this._node.get("actionoff");
                    CreatorAbsSw creatorAbsSw2 = CreatorAbsSw.this;
                    CmdHelper.ctrlAction(treeNode4, str3, creatorAbsSw2, creatorAbsSw2._vidx, CreatorAbsSw.this._trans);
                } else {
                    CmdHelper.viewAction(CreatorAbsSw.this._vidx, CreatorAbsSw.this._widget, CreatorAbsSw.this._node, null, CreatorAbsSw.this._trans);
                }
                if (ViewHelper.hasBind(CreatorAbsSw.this._node)) {
                    if (z) {
                        ViewHelper.setBind(CreatorAbsSw.this._vidx, CreatorAbsSw.this._node, "1");
                    } else {
                        ViewHelper.setBind(CreatorAbsSw.this._vidx, CreatorAbsSw.this._node, "0");
                    }
                }
            }
        });
        return rect.height();
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public boolean setField(TreeNode treeNode) {
        SwitchButton switchButton = this._switch;
        if (switchButton != null && treeNode != null) {
            if (switchButton.isChecked()) {
                treeNode.set(this._node.get("field"), "1");
            } else {
                treeNode.set(this._node.get("field"), "0");
            }
        }
        return true;
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public boolean updateField(TreeNode treeNode) {
        String bind;
        if (this._switch != null) {
            if (ViewHelper.hasBind(this._node)) {
                bind = ViewHelper.getBind(this._node);
            } else {
                bind = treeNode.get(this._node.get("field"));
            }
            this._click = 0;
            if (bind.equals("1") || bind.equals("Y")) {
                this._switch.setChecked(true);
            } else {
                this._switch.setChecked(false);
            }
            this._click = 1;
        }
        return true;
    }

    @Override // com.hyll.Cmd.IAction.Delegate
    public void exceptinExecute(int i, TreeNode treeNode) {
        ConfigActivity.topActivity().runOnUiThread(new Runnable() { // from class: com.hyll.ViewCreator.CreatorAbsSw.3
            @Override // java.lang.Runnable
            public void run() {
                if (CreatorAbsSw.this._switch.isChecked()) {
                    CreatorAbsSw.this._switch.setChecked(false);
                } else {
                    CreatorAbsSw.this._switch.setChecked(true);
                }
            }
        });
    }
}
