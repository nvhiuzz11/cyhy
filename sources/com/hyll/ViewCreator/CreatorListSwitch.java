package com.hyll.ViewCreator;

import android.content.res.Resources;
import android.graphics.Rect;
import android.util.Log;
import android.view.View;
import android.widget.CompoundButton;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import com.hyll.Cmd.CmdHelper;
import com.hyll.Cmd.IAction;
import com.hyll.Controller.ConfigActivity;
import com.hyll.Formatter.FormatterHelper;
import com.hyll.Utils.DensityUtil;
import com.hyll.Utils.Lang;
import com.hyll.Utils.MediaUtil;
import com.hyll.Utils.TreeNode;
import com.hyll.Utils.UtilsApp;
import com.hyll.Utils.UtilsField;
import com.hyll.View.AutoFitTextView;
import com.hyll.View.MyRelativeLayout;
import com.hyll.cyhy2.R;
import com.hyll.export.UtilsVar;
import com.kyleduo.switchbutton.SwitchButton;

/* loaded from: classes2.dex */
public class CreatorListSwitch extends IViewCreator implements IAction.Delegate {
    public ImageView _arrow;
    RelativeLayout _click;
    TextView _label;
    RelativeLayout _layout;
    SwitchButton _switch;
    AutoFitTextView _text;
    public boolean gsUpdate = false;
    private View.OnClickListener onClick = new View.OnClickListener() { // from class: com.hyll.ViewCreator.CreatorListSwitch.3
        @Override // android.view.View.OnClickListener
        public void onClick(View view) throws Resources.NotFoundException {
            ConfigActivity.topActivity().removeWidget();
            CmdHelper.viewAction(CreatorListSwitch.this._vidx, CreatorListSwitch.this._widget, CreatorListSwitch.this._node.node("click"), null, CreatorListSwitch.this._trans);
        }
    };

    @Override // com.hyll.Cmd.IAction.Delegate
    public void beginExecute(int i, TreeNode treeNode) {
    }

    @Override // com.hyll.Cmd.IAction.Delegate
    public void endExecute(int i, TreeNode treeNode) {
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
    public int create(int i, MyRelativeLayout myRelativeLayout, TreeNode treeNode, Rect rect, float f) throws NumberFormatException {
        RelativeLayout.LayoutParams layoutParams;
        RelativeLayout.LayoutParams layoutParams2;
        TreeNode treeNodeCurdev;
        TreeNode treeNode2 = new TreeNode();
        this._vidx = i;
        this._trans = myRelativeLayout.trans();
        this._prect = new Rect(rect);
        this._node = treeNode;
        this._parent = myRelativeLayout;
        initSizeFlat();
        float f2 = f < 0.5f ? 0.7f : f;
        this._label = new TextView(myRelativeLayout.getContext());
        this._layout = new RelativeLayout(myRelativeLayout.getContext());
        this._switch = new SwitchButton(myRelativeLayout.getContext());
        AutoFitTextView autoFitTextView = new AutoFitTextView(myRelativeLayout.getContext());
        this._text = autoFitTextView;
        autoFitTextView.setSizeToFit(true);
        styleLabel(this._label);
        styleFieldLabel(this._text);
        styleListBackground(this._layout, rect);
        styleSeparator(this._layout, rect);
        addListIcon(this._layout, rect);
        setListLabelLayoutParams(this._layout, this._label, rect, f2);
        this._label.setText(Lang.get(treeNode, "label"));
        this._layout.setClickable(true);
        RelativeLayout.LayoutParams layoutParams3 = new RelativeLayout.LayoutParams(-1, -1);
        layoutParams3.leftMargin = rect.left;
        layoutParams3.topMargin = rect.top;
        layoutParams3.width = rect.width();
        layoutParams3.height = rect.height();
        if (this._node.get("arrow").isEmpty()) {
            layoutParams = new RelativeLayout.LayoutParams(-1, -1);
            layoutParams.leftMargin = (int) (rect.width() - (rect.width() * 0.5d));
            layoutParams.topMargin = (int) (rect.height() * 0.15d);
            layoutParams.height = (int) (rect.height() * 0.7d);
            layoutParams.width = (int) ((rect.width() * 0.5d) - (layoutParams.height * 2.0f));
        } else {
            layoutParams = new RelativeLayout.LayoutParams(-1, -1);
            layoutParams.leftMargin = (int) (rect.width() - (rect.width() * 0.5d));
            layoutParams.topMargin = (int) (rect.height() * 0.15d);
            layoutParams.height = (int) (rect.height() * 0.7d);
            layoutParams.width = (int) (((rect.width() * 0.5d) - (layoutParams.height * 2.0f)) - (rect.height() * 0.6d));
        }
        this._layout.addView(this._text, layoutParams);
        if (this._node.get("arrow").isEmpty()) {
            layoutParams2 = new RelativeLayout.LayoutParams(-1, -1);
            layoutParams2.leftMargin = rect.width() - DensityUtil.dip2px(myRelativeLayout.getContext(), 70.0f);
            layoutParams2.topMargin = (int) (rect.height() * 0.15d);
            layoutParams2.height = (int) (rect.height() * 0.7d);
            layoutParams2.width = (int) (layoutParams2.height * 1.8f);
        } else {
            layoutParams2 = new RelativeLayout.LayoutParams(-1, -1);
            layoutParams2.leftMargin = (int) ((rect.width() - DensityUtil.dip2px(myRelativeLayout.getContext(), 70.0f)) - (rect.height() * 0.6d));
            layoutParams2.topMargin = (int) (rect.height() * 0.15d);
            layoutParams2.height = (int) (rect.height() * 0.7d);
            layoutParams2.width = (int) (layoutParams2.height * 1.8f);
            addListArrow(this._layout, rect);
        }
        this._switch.setThumbMargin(-1.0f, -1.0f, -1.0f, -1.0f);
        this._switch.setAnimationDuration(300L);
        this._switch.setThumbDrawableRes(R.drawable.ios_thumb_selector);
        this._switch.setBackDrawableRes(R.drawable.ios_back_drawable);
        myRelativeLayout.addView(this._layout, layoutParams3);
        if (!this._node.get("arrow").isEmpty()) {
            RelativeLayout relativeLayout = new RelativeLayout(myRelativeLayout.getContext());
            this._click = relativeLayout;
            relativeLayout.setClickable(true);
            this._click.setOnClickListener(this.onClick);
            RelativeLayout.LayoutParams layoutParams4 = new RelativeLayout.LayoutParams(-1, -1);
            layoutParams4.leftMargin = 0;
            layoutParams4.topMargin = (int) (rect.height() * 0.15d);
            layoutParams4.height = (int) (rect.height() * 0.7d);
            layoutParams4.width = (int) (layoutParams2.leftMargin - (rect.height() * 0.7d));
            this._layout.addView(this._click, layoutParams4);
        }
        this._layout.addView(this._switch, layoutParams2);
        this._label.setSingleLine();
        if (this._node.has("format") && (treeNodeCurdev = UtilsField.curdev()) != null) {
            String str = FormatterHelper.get(this._node, treeNodeCurdev);
            try {
                this.gsUpdate = true;
                this._switch.setChecked(str.equals("1"));
                this.gsUpdate = false;
            } catch (Exception unused) {
            }
        }
        if (this._node.get("grpsel").equals("1")) {
            this._switch.setChecked(true);
        }
        if (ViewHelper.hasBind(treeNode)) {
            treeNode2.set(this._node.get("field"), ViewHelper.getBind(treeNode));
            updateField(treeNode2);
        } else if (!this._node.get("initload").isEmpty()) {
            treeNode2.set(this._node.get("field"), UtilsVar.getString("field." + treeNode.get("initload")));
            updateField(treeNode2);
        } else if (!this._node.get("defval").isEmpty()) {
            treeNode2.set(this._node.get("field"), this._node.get("defval"));
            updateField(treeNode2);
        } else if (this._node.has("format.struct")) {
            updateField(treeNode2);
        }
        if (this._node.has("field_txt")) {
            if (this._node.has("databind_txt")) {
                this._text.setText((Lang.get(this._node, "field_prefix") + ViewHelper.getBind2(this._node.node("databind_txt"))) + Lang.get(this._node, "field_subfix"));
            }
            this._text.setOnClickListener(new View.OnClickListener() { // from class: com.hyll.ViewCreator.CreatorListSwitch.1
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    CmdHelper.ctrlAction(CreatorListSwitch.this._widget, CreatorListSwitch.this._node.get("action_txt"), CreatorListSwitch.this._vidx, CreatorListSwitch.this._trans);
                }
            });
        }
        this._switch.setClickable(true);
        this._switch.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { // from class: com.hyll.ViewCreator.CreatorListSwitch.2
            @Override // android.widget.CompoundButton.OnCheckedChangeListener
            public void onCheckedChanged(CompoundButton compoundButton, boolean z) {
                if (CreatorListSwitch.this.gsUpdate) {
                    return;
                }
                if (z) {
                    MediaUtil.onMP("fob_sound2", CreatorListSwitch.this._label.getContext(), 1);
                }
                if (ViewHelper.hasBind(CreatorListSwitch.this._node)) {
                    if (!CreatorListSwitch.this._node.get("autosave").equals("0")) {
                        ViewHelper.setBind(CreatorListSwitch.this._vidx, CreatorListSwitch.this._node, z ? "1" : "0");
                    }
                }
                if (z && !CreatorListSwitch.this._node.get("grpid").isEmpty()) {
                    TreeNode treeNode3 = new TreeNode();
                    ViewHelper.setField(CreatorListSwitch.this._vidx, treeNode3);
                    treeNode3.set(CreatorListSwitch.this._node.get("grpid"), CreatorListSwitch.this._node.get("grpval"));
                    ViewHelper.updateField(CreatorListSwitch.this._vidx, treeNode3);
                }
                if (CreatorListSwitch.this._node.has("action")) {
                    int i2 = CreatorListSwitch.this._vidx;
                    TreeNode treeNode4 = CreatorListSwitch.this._widget;
                    TreeNode treeNode5 = CreatorListSwitch.this._node;
                    CreatorListSwitch creatorListSwitch = CreatorListSwitch.this;
                    CmdHelper.viewAction(i2, treeNode4, treeNode5, creatorListSwitch, creatorListSwitch._trans);
                    return;
                }
                if (z) {
                    if (!CreatorListSwitch.this._node.get("actionon").isEmpty()) {
                        CmdHelper.ctrlAction(CreatorListSwitch.this._widget, CreatorListSwitch.this._node.get("actionon"), CreatorListSwitch.this._vidx, CreatorListSwitch.this._trans);
                        return;
                    }
                    if (CreatorListSwitch.this._node.has("actionon")) {
                        int i3 = CreatorListSwitch.this._vidx;
                        TreeNode treeNode6 = CreatorListSwitch.this._widget;
                        TreeNode treeNodeNode = CreatorListSwitch.this._node.node("actionon");
                        CreatorListSwitch creatorListSwitch2 = CreatorListSwitch.this;
                        CmdHelper.viewAction(i3, treeNode6, treeNodeNode, creatorListSwitch2, creatorListSwitch2._trans);
                        return;
                    }
                    return;
                }
                if (!CreatorListSwitch.this._node.get("actionoff").isEmpty()) {
                    CmdHelper.ctrlAction(CreatorListSwitch.this._widget, CreatorListSwitch.this._node.get("actionoff"), CreatorListSwitch.this._vidx, CreatorListSwitch.this._trans);
                    return;
                }
                if (CreatorListSwitch.this._node.has("actionoff")) {
                    int i4 = CreatorListSwitch.this._vidx;
                    TreeNode treeNode7 = CreatorListSwitch.this._widget;
                    TreeNode treeNodeNode2 = CreatorListSwitch.this._node.node("actionoff");
                    CreatorListSwitch creatorListSwitch3 = CreatorListSwitch.this;
                    CmdHelper.viewAction(i4, treeNode7, treeNodeNode2, creatorListSwitch3, creatorListSwitch3._trans);
                }
            }
        });
        return rect.height();
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public boolean setField(TreeNode treeNode) {
        String str = this._node.get("field");
        if (this._switch != null && treeNode != null && !str.isEmpty()) {
            if (this._node.get("grpid").isEmpty()) {
                if (this._node.get("format.type").isEmpty()) {
                    if (this._switch.isChecked()) {
                        FormatterHelper.set(this._node, treeNode, "1");
                        treeNode.set(str, "1");
                    } else {
                        FormatterHelper.set(this._node, treeNode, "0");
                        treeNode.set(str, "0");
                    }
                } else if (this._switch.isChecked()) {
                    FormatterHelper.set(this._node, treeNode, "1");
                } else {
                    FormatterHelper.set(this._node, treeNode, "0");
                }
            } else if (this._switch.isChecked()) {
                treeNode.set(this._node.get("grpid"), this._node.get("grpval"));
            }
        }
        return true;
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public boolean updateField(TreeNode treeNode) throws NumberFormatException {
        String bind2;
        String bind;
        int i;
        if (this._switch != null) {
            this.gsUpdate = true;
            String str = treeNode.get(this._node.get("grpid"));
            if (this._node.get("grpid").isEmpty()) {
                if (ViewHelper.hasBind(this._node)) {
                    bind = ViewHelper.getBind(this._node);
                } else {
                    this._node.get("field").equals("303623");
                    bind = FormatterHelper.get(this._node, treeNode);
                }
                try {
                    i = Integer.parseInt(bind);
                } catch (Exception unused) {
                    i = 0;
                }
                this.gsUpdate = true;
                this._switch.setChecked(i > 0);
                this.gsUpdate = false;
                Log.i("FF0010" + this._node.get("field"), bind);
            } else if (!str.isEmpty()) {
                String str2 = this._node.get("grpval");
                this.gsUpdate = true;
                if (str.equals(str2)) {
                    this._switch.setChecked(true);
                } else {
                    this._switch.setChecked(false);
                }
                this.gsUpdate = false;
            }
            this.gsUpdate = false;
            return true;
        }
        this.gsUpdate = false;
        if (this._node.has("field_txt")) {
            if (this._node.has("databind_txt")) {
                bind2 = ViewHelper.getBind2(this._node.node("databind_txt"));
            } else {
                bind2 = treeNode.get(this._node.get("field_txt"));
            }
            this._text.setText((Lang.get(this._node, "field_prefix") + bind2) + Lang.get(this._node, "field_subfix"));
        }
        return true;
    }

    @Override // com.hyll.Cmd.IAction.Delegate
    public void finishExecute(int i, TreeNode treeNode) {
        if (this._node.get("initsave").isEmpty()) {
            return;
        }
        TreeNode treeNodeNode = UtilsApp.gsSwap().node("swap");
        treeNodeNode.clear();
        ViewHelper.setField(this._vidx, treeNodeNode);
        UtilsVar.setString("field." + this._node.get("initsave"), treeNodeNode.get(this._node.get("initsave")));
    }

    @Override // com.hyll.Cmd.IAction.Delegate
    public void exceptinExecute(int i, TreeNode treeNode) {
        if (this._node.get("restore").equals("1")) {
            this.gsUpdate = true;
            SwitchButton switchButton = this._switch;
            switchButton.setChecked(true ^ switchButton.isChecked());
            this.gsUpdate = false;
            return;
        }
        if (this._node.get("restore").isEmpty()) {
            return;
        }
        CmdHelper.ctrlAction(this._widget, this._node.get("restore"), this._vidx, this._trans);
    }
}
