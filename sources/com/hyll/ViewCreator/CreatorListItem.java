package com.hyll.ViewCreator;

import android.content.res.Resources;
import android.graphics.Rect;
import android.text.Html;
import android.view.View;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import com.hyll.Cmd.CmdHelper;
import com.hyll.Controller.ConfigActivity;
import com.hyll.Controller.UnLockController;
import com.hyll.Formatter.FormatterHelper;
import com.hyll.Utils.DensityUtil;
import com.hyll.Utils.Distribute;
import com.hyll.Utils.Lang;
import com.hyll.Utils.TreeNode;
import com.hyll.Utils.Utils;
import com.hyll.View.AutoFitTextView;
import com.hyll.View.MyRelativeLayout;
import com.hyll.ble.BluetoothControl;
import com.tencent.open.SocialConstants;

/* loaded from: classes2.dex */
public class CreatorListItem extends IViewCreator {
    public ImageView _arrow;
    String _hidden_field;
    TextView _label;
    RelativeLayout _layout;
    AutoFitTextView _text;
    String _mode = "";
    private View.OnClickListener onClick = new View.OnClickListener() { // from class: com.hyll.ViewCreator.CreatorListItem.1
        @Override // android.view.View.OnClickListener
        public void onClick(View view) throws Resources.NotFoundException {
            ConfigActivity.topActivity().removeWidget();
            CmdHelper.viewAction(CreatorListItem.this._vidx, CreatorListItem.this._widget, CreatorListItem.this._node, null, CreatorListItem.this._trans);
        }
    };

    @Override // com.hyll.ViewCreator.IViewCreator
    public String getLabel() {
        return null;
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public boolean verify() {
        return false;
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public void viewDidAppear() {
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public void changeLang(TreeNode treeNode) {
        this._label.setText(Lang.get(this._node, "label"));
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public int create(int i, MyRelativeLayout myRelativeLayout, TreeNode treeNode, Rect rect, float f) {
        this._vidx = i;
        this._trans = myRelativeLayout.trans();
        this._node = treeNode;
        this._parent = myRelativeLayout;
        this._prect = new Rect(rect);
        this._label = new TextView(myRelativeLayout.getContext());
        this._layout = new RelativeLayout(myRelativeLayout.getContext());
        AutoFitTextView autoFitTextView = new AutoFitTextView(myRelativeLayout.getContext());
        this._text = autoFitTextView;
        autoFitTextView.setSizeToFit(true);
        initSizeFlat();
        String str = treeNode.get("visibile.field");
        this._hidden_field = str;
        if (str.isEmpty()) {
            this._hidden_field = treeNode.get("field");
        }
        if (f < 0.1d) {
            f = 0.33f;
        }
        styleLabel(this._label);
        styleFieldLabel(this._text);
        styleListBackground(this._layout, rect);
        styleSeparator(this._layout, rect);
        addListIcon(this._layout, rect);
        addListArrow(this._layout, rect);
        setListLabelLayoutParams(this._layout, this._label, rect, 1.0f);
        setListTextLayoutParams(this._layout, this._text, rect, f);
        this._layout.setClickable(true);
        this._layout.setOnClickListener(this.onClick);
        if (!Lang.get(treeNode, "html").isEmpty()) {
            this._label.setText(Html.fromHtml(Lang.get(treeNode, "html")));
        } else {
            this._label.setText(Lang.get(treeNode, "label"));
        }
        RelativeLayout.LayoutParams layoutParams = new RelativeLayout.LayoutParams(-1, -1);
        layoutParams.leftMargin = rect.left;
        layoutParams.topMargin = rect.top;
        layoutParams.width = rect.width();
        layoutParams.height = rect.height();
        String str2 = this._node.get("text");
        if (str2.isEmpty()) {
            str2 = this._node.get(SocialConstants.PARAM_APP_DESC);
        }
        if (str2.isEmpty() && this._node.get("field").isEmpty()) {
            str2 = " ";
        }
        if (str2.isEmpty()) {
            TreeNode treeNode2 = new TreeNode();
            if (ViewHelper.hasBind(this._node)) {
                treeNode2.set(this._node.get("field"), ViewHelper.getBind(this._node));
            }
            this._text.setText(FormatterHelper.get(this._node, treeNode2));
        } else if (this._node.get("version").equals("1")) {
            this._text.setText(Distribute.getAppVersion());
        } else {
            this._text.setText(Lang.get(str2));
        }
        myRelativeLayout.addView(this._layout, layoutParams);
        this._mode = this._node.get(UnLockController.MODE);
        updateInfo();
        if (this._node.get("hide").equals("1")) {
            this._layout.setVisibility(8);
            return 0;
        }
        return rect.height();
    }

    private void updateInfo() {
        String str = this._mode;
        if (str == null || str.isEmpty()) {
            return;
        }
        if (this._mode.equals("btpower")) {
            if (BluetoothControl.isBLEOK(this._text.getContext()) < 0) {
                this._text.setText(Lang.get("lang.device.dict.openclose_nor.default"));
                return;
            } else {
                this._text.setText(Lang.get("lang.device.dict.openclose_nor.1"));
                return;
            }
        }
        if (this._mode.equals("gpspwoer")) {
            if (!Utils.isLocationEnabled()) {
                this._text.setText(Lang.get("lang.device.dict.openclose_nor.default"));
                return;
            } else {
                this._text.setText(Lang.get("lang.device.dict.openclose_nor.1"));
                return;
            }
        }
        if (this._mode.equals("authgps")) {
            if (BluetoothControl.isBLEOK(this._text.getContext()) < 0) {
                this._text.setText(Lang.get("lang.device.dict.auth.default"));
            } else {
                this._text.setText(Lang.get("lang.device.dict.auth.1"));
            }
        }
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public boolean setField(TreeNode treeNode) {
        AutoFitTextView autoFitTextView;
        String str = this._node.get("field");
        if (treeNode != null && !str.isEmpty() && (autoFitTextView = this._text) != null) {
            treeNode.set(this._node.get("field"), autoFitTextView.getText().toString());
        }
        return true;
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public boolean updateField(TreeNode treeNode) {
        String str = this._node.get("field");
        TreeNode treeNodeNode = this._node.node("visibile");
        if (treeNode == null || str.isEmpty()) {
            return true;
        }
        if (!this._hidden_field.isEmpty()) {
            String bind = treeNode.get(this._hidden_field);
            if (bind.isEmpty() && ViewHelper.hasBind(this._node)) {
                bind = ViewHelper.getBind(this._node);
            }
            if (bind.isEmpty()) {
                bind = !treeNodeNode.get("empty").isEmpty() ? "empty" : "default";
            }
            String str2 = treeNodeNode.get(bind);
            if (str2.isEmpty()) {
                str2 = treeNodeNode.get("default");
            }
            if (str2.equals("1") || str2.equals("true")) {
                if (this._layout.getVisibility() == 8) {
                    this._layout.setVisibility(0);
                }
            } else if (!str2.isEmpty()) {
                if (this._layout.getVisibility() == 0) {
                    this._layout.setVisibility(8);
                }
                return true;
            }
        }
        if (this._text != null) {
            if (ViewHelper.hasBind(this._node)) {
                treeNode.set(this._node.get("field"), ViewHelper.getBind(this._node));
            }
            this._text.setText((Lang.get(this._node, "field_prefix") + FormatterHelper.get(this._node, treeNode)) + Lang.get(this._node, "field_subfix"));
            if (!this._node.get("stylefield").isEmpty()) {
                String str3 = treeNode.get(this._node.get("stylefield"));
                if (str3.isEmpty()) {
                    str3 = this._node.get("style.defclr");
                }
                if (str3.isEmpty()) {
                    str3 = "def";
                }
                String str4 = this._node.get("style." + str3 + ".color");
                if (str4.isEmpty()) {
                    str4 = this._node.get("style.def.color");
                }
                if (!str4.isEmpty()) {
                    this._text.setTextColor(DensityUtil.getRgb(str4));
                }
            }
        }
        return true;
    }
}
