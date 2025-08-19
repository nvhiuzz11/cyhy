package com.hyll.ViewCreator;

import android.graphics.Rect;
import android.view.View;
import android.widget.CompoundButton;
import android.widget.RelativeLayout;
import android.widget.TextView;
import com.hyll.Cmd.CmdHelper;
import com.hyll.Cmd.IAction;
import com.hyll.Formatter.FormatterHelper;
import com.hyll.Utils.DensityUtil;
import com.hyll.Utils.Lang;
import com.hyll.Utils.TreeNode;
import com.hyll.View.MyRelativeLayout;
import com.hyll.cyhy2.R;
import com.hyll.export.UtilsVar;
import com.kyleduo.switchbutton.SwitchButton;

/* loaded from: classes2.dex */
public class CreatorAbsSwitch extends IViewCreator implements IAction.Delegate {
    int _click = 0;
    TextView _label;
    RelativeLayout _layout;
    View _line;
    SwitchButton _switch;

    @Override // com.hyll.Cmd.IAction.Delegate
    public void beginExecute(int i, TreeNode treeNode) {
    }

    @Override // com.hyll.Cmd.IAction.Delegate
    public void endExecute(int i, TreeNode treeNode) {
    }

    @Override // com.hyll.Cmd.IAction.Delegate
    public void exceptinExecute(int i, TreeNode treeNode) {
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
    public void changeLang(TreeNode treeNode) {
        this._label.setText(Lang.get(this._node, "label"));
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public int create(int i, MyRelativeLayout myRelativeLayout, TreeNode treeNode, Rect rect, float f) {
        TreeNode treeNode2 = new TreeNode();
        this._vidx = i;
        this._trans = myRelativeLayout.trans();
        this._prect = new Rect(rect);
        this._node = treeNode;
        this._parent = myRelativeLayout;
        initSize();
        this._label = new TextView(myRelativeLayout.getContext());
        this._layout = new RelativeLayout(myRelativeLayout.getContext());
        this._line = new View(myRelativeLayout.getContext());
        this._switch = new SwitchButton(myRelativeLayout.getContext());
        this._gv = this._layout;
        this._layout.setClickable(true);
        this._label.setTextColor(myRelativeLayout.getContext().getResources().getColor(R.color.black));
        this._label.setText(Lang.get(treeNode, "label"));
        this._label.setTextSize((float) (DensityUtil.px2dip(myRelativeLayout.getContext(), rect.height()) * 0.32d));
        RelativeLayout.LayoutParams layoutParams = new RelativeLayout.LayoutParams(-1, -1);
        layoutParams.leftMargin = (int) this.il;
        layoutParams.topMargin = (int) this.it;
        layoutParams.width = (int) this.iw;
        layoutParams.height = (int) this.ih;
        RelativeLayout.LayoutParams layoutParams2 = new RelativeLayout.LayoutParams(-1, -1);
        if (!this._node.get("style.icon.hide").equals("1")) {
            layoutParams2.leftMargin = (int) (rect.height() * 1.1d);
            layoutParams2.topMargin = 0;
            layoutParams2.width = (int) ((rect.width() - (rect.height() * 1.5f)) - DensityUtil.dip2px(myRelativeLayout.getContext(), 70.0f));
            layoutParams2.height = rect.height();
        } else {
            layoutParams2.leftMargin = (int) (rect.height() * 0.1d);
            layoutParams2.topMargin = 0;
            layoutParams2.width = (int) ((rect.width() - (rect.height() * 0.5f)) - DensityUtil.dip2px(myRelativeLayout.getContext(), 70.0f));
            layoutParams2.height = rect.height();
        }
        RelativeLayout.LayoutParams layoutParams3 = new RelativeLayout.LayoutParams(-1, -1);
        layoutParams3.leftMargin = 0;
        layoutParams3.topMargin = rect.height() - 1;
        layoutParams3.width = rect.width();
        layoutParams3.height = rect.height();
        RelativeLayout.LayoutParams layoutParams4 = new RelativeLayout.LayoutParams(-1, -1);
        layoutParams4.leftMargin = 0;
        layoutParams4.topMargin = 0;
        layoutParams4.width = (int) this.iw;
        layoutParams4.height = (int) this.ih;
        styleBackground(this._layout);
        this._switch.setThumbMargin(-1.0f, -1.0f, -1.0f, -1.0f);
        this._switch.setAnimationDuration(300L);
        this._switch.setBackRadius(1.2f);
        this._switch.setThumbDrawableRes(R.drawable.ios_thumb_selector);
        this._switch.setBackDrawableRes(R.drawable.ios_back_drawable);
        if (this._node.get("enable").equals("0")) {
            this._switch.setEnabled(false);
        }
        if (treeNode.get("vertical").equals("1")) {
            layoutParams4.leftMargin = 0;
            layoutParams4.topMargin = 0;
            layoutParams4.width = rect.width();
            layoutParams4.height = (int) (rect.height() * 0.6d);
            layoutParams2.leftMargin = 0;
            layoutParams2.topMargin = (int) (layoutParams4.height + (rect.height() * 0.05f));
            layoutParams2.width = rect.width();
            layoutParams2.height = (int) (rect.height() * 0.35d);
            myRelativeLayout.addView(this._layout, layoutParams);
            this._layout.addView(this._switch, layoutParams4);
        } else {
            myRelativeLayout.addView(this._layout, layoutParams);
            this._layout.addView(this._switch, layoutParams4);
        }
        if (ViewHelper.hasBind(treeNode)) {
            treeNode2.set(this._node.get("field"), ViewHelper.getBind(treeNode));
            updateField(treeNode2);
        } else if (!this._node.get("initload").isEmpty()) {
            UtilsVar.getString("field." + treeNode.get("initload"));
            treeNode2.set(this._node.get("field"), "FFFFFFFF");
            updateField(treeNode2);
        }
        this._switch.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { // from class: com.hyll.ViewCreator.CreatorAbsSwitch.1
            @Override // android.widget.CompoundButton.OnCheckedChangeListener
            public void onCheckedChanged(CompoundButton compoundButton, boolean z) {
                if (CreatorAbsSwitch.this._click == 0) {
                    return;
                }
                if (!CreatorAbsSwitch.this._node.get("actionon").isEmpty() && z) {
                    TreeNode treeNode3 = CreatorAbsSwitch.this._widget;
                    String str = CreatorAbsSwitch.this._node.get("actionon");
                    CreatorAbsSwitch creatorAbsSwitch = CreatorAbsSwitch.this;
                    CmdHelper.ctrlAction(treeNode3, str, creatorAbsSwitch, creatorAbsSwitch._vidx, CreatorAbsSwitch.this._trans);
                } else if (!CreatorAbsSwitch.this._node.get("actionoff").isEmpty() && !z) {
                    TreeNode treeNode4 = CreatorAbsSwitch.this._widget;
                    String str2 = CreatorAbsSwitch.this._node.get("actionoff");
                    CreatorAbsSwitch creatorAbsSwitch2 = CreatorAbsSwitch.this;
                    CmdHelper.ctrlAction(treeNode4, str2, creatorAbsSwitch2, creatorAbsSwitch2._vidx, CreatorAbsSwitch.this._trans);
                } else {
                    CmdHelper.viewAction(CreatorAbsSwitch.this._vidx, CreatorAbsSwitch.this._widget, CreatorAbsSwitch.this._node, null, CreatorAbsSwitch.this._trans);
                }
                if (ViewHelper.hasBind(CreatorAbsSwitch.this._node)) {
                    if (z) {
                        ViewHelper.setBind(CreatorAbsSwitch.this._vidx, CreatorAbsSwitch.this._node, "1");
                    } else {
                        ViewHelper.setBind(CreatorAbsSwitch.this._vidx, CreatorAbsSwitch.this._node, "0");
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
                bind = FormatterHelper.get(this._node, treeNode);
            }
            this._click = 0;
            if (bind.compareTo("1") == 0) {
                this._switch.setChecked(true);
            } else {
                this._switch.setChecked(false);
            }
            this._click = 1;
        }
        return true;
    }
}
