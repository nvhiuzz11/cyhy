package com.hyll.ViewCreator;

import android.graphics.Rect;
import android.view.View;
import android.widget.RelativeLayout;
import android.widget.ScrollView;
import com.alipay.sdk.m.p0.b;
import com.hyll.Cmd.CmdHelper;
import com.hyll.Controller.ConfigActivity;
import com.hyll.Controller.UnLockController;
import com.hyll.Utils.DensityUtil;
import com.hyll.Utils.ImageLoader;
import com.hyll.Utils.TreeNode;
import com.hyll.Utils.UtilsApp;
import com.hyll.View.MyRelativeLayout;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/* loaded from: classes2.dex */
public class CreatorAbsGroupList extends IViewCreator {
    int _idx;
    MyRelativeLayout _layout;
    Rect _rect;
    protected ScrollView _scroll;
    float ch;
    float chs;
    float cvs;
    float cw;
    int ncel;
    int nrow;
    TreeNode updswap = new TreeNode();
    float acvs = 0.0f;
    boolean adjusted = false;
    List<ChildItem> _childitem = new ArrayList();
    int _lastidx = -1;

    @Override // com.hyll.ViewCreator.IViewCreator
    public void changeLang(TreeNode treeNode) {
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public String getLabel() {
        return "";
    }

    public void updateStyle(String str) {
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public boolean verify() {
        return false;
    }

    class ChildItem {
        public IViewCreator _creator;
        public int _hide = 8;
        public String _txt;
        public String _val;

        public ChildItem(IViewCreator iViewCreator, String str, String str2) {
            this._creator = iViewCreator;
            this._val = str;
            this._txt = str2;
        }
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public void onResize() {
        initSize();
        RelativeLayout.LayoutParams layoutParams = new RelativeLayout.LayoutParams(-1, -1);
        layoutParams.leftMargin = (int) this.il;
        layoutParams.topMargin = (int) this.it;
        layoutParams.width = (int) this.iw;
        layoutParams.height = (int) this.ih;
        this._layout._iw = (int) this.iw;
        this._layout._ih = (int) this.ih;
        if (this._node.get("scroll").equals("1")) {
            RelativeLayout.LayoutParams layoutParams2 = new RelativeLayout.LayoutParams(-1, -1);
            layoutParams2.leftMargin = layoutParams.leftMargin;
            layoutParams2.topMargin = layoutParams.topMargin;
            layoutParams2.width = (int) this.iw;
            layoutParams2.height = (int) this.ih;
            this._scroll.removeAllViews();
            this._scroll.setLayoutParams(layoutParams2);
            layoutParams.topMargin = 0;
            layoutParams.leftMargin = 0;
            this._scroll.addView(this._layout, layoutParams);
        } else {
            this._layout.setLayoutParams(layoutParams);
        }
        updateField(UtilsApp.gsTxnCache());
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public int create(int i, MyRelativeLayout myRelativeLayout, TreeNode treeNode, Rect rect, float f) {
        this._rect = new Rect();
        super.create(i, myRelativeLayout, treeNode, rect, f);
        this._idx = i;
        MyRelativeLayout myRelativeLayout2 = new MyRelativeLayout(myRelativeLayout.getContext());
        this._layout = myRelativeLayout2;
        myRelativeLayout2._trans = myRelativeLayout.trans();
        this._layout._title_height = myRelativeLayout._title_height;
        this._prect = new Rect(rect);
        this._node = treeNode;
        this._parent = myRelativeLayout;
        initSize();
        RelativeLayout.LayoutParams layoutParams = new RelativeLayout.LayoutParams(-1, -1);
        layoutParams.leftMargin = (int) this.il;
        layoutParams.topMargin = (int) this.it;
        layoutParams.width = (int) this.iw;
        layoutParams.height = (int) this.ih;
        this._layout._ctrl = this._parent._ctrl;
        this._layout._iw = (int) this.iw;
        this._layout._ih = (int) this.ih;
        this._layout._vw = this._node.getInt("logic_width") > 0 ? this._node.getInt("logic_width") : this.w;
        this._layout._vh = this._node.getInt("logic_height") > 0 ? this._node.getInt("logic_height") : this.h;
        this._rect.left = 0;
        this._rect.top = 0;
        this._rect.right = (int) this.iw;
        this._rect.bottom = (int) this.ih;
        int i2 = this._node.getInt("cell");
        this.ncel = i2;
        if (i2 <= 0) {
            this.ncel = 1;
        }
        this.nrow = this._node.getInt("rows");
        this.cw = myRelativeLayout.getX(this._node.getInt("iw"));
        this.ch = myRelativeLayout.getYofX(this._node.getInt("ih"));
        if (this.ncel > 1) {
            this.chs = (this.iw - (this.cw * this.ncel)) / (r5 - 1);
        } else {
            this.chs = 0.0f;
        }
        if (this._node.getInt("vspace") > 0) {
            this.cvs = myRelativeLayout.getYofX(this._node.getInt("vspace"));
        } else if (this._node.get("vspace_auto").equals("1")) {
            this.cvs = 0.0f;
            this.acvs = (this.ih - (this.nrow * this.ch)) / (r3 + 1);
        } else if (this._node.get("vspace").isEmpty()) {
            this.cvs = this.chs;
        }
        createChild(treeNode);
        onShowLayout();
        if (this._node.get("visibile.default").equals("0")) {
            this._layout.setVisibility(8);
        }
        if (!this._node.get("style.background.color").isEmpty()) {
            this._layout.setBackgroundColor(DensityUtil.getArgb(this._node.get("style.background.color")));
        } else if (this._node.has("style.layer")) {
            this._layout.setBackground(DensityUtil.getLayer(this._node.node("style.layer")));
        }
        if (this._node.has("style.alpha")) {
            this._layout.setAlpha(this._node.getFloat("style.alpha"));
        }
        if (this._node.get("clickable").equals("1")) {
            this._layout.setOnClickListener(new View.OnClickListener() { // from class: com.hyll.ViewCreator.CreatorAbsGroupList.1
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    if (CreatorAbsGroupList.this._node.has("action")) {
                        if (CreatorAbsGroupList.this._node.get("saveswap").equals("1")) {
                            UtilsApp.gsSwap().node("cmd").copy(CreatorAbsGroupList.this.updswap);
                        }
                        CmdHelper.viewAction(CreatorAbsGroupList.this._idx, CreatorAbsGroupList.this._widget, CreatorAbsGroupList.this._node, null, CreatorAbsGroupList.this._trans);
                    }
                }
            });
        }
        updateField(UtilsApp.gsSwap());
        if (this._node.get("hasspace").equals("1")) {
            layoutParams.topMargin = rect.top;
            myRelativeLayout.addView(this._layout, layoutParams);
            return layoutParams.height;
        }
        if (this._node.get("scroll").equals("1")) {
            this._scroll = new ScrollView(myRelativeLayout.getContext());
            RelativeLayout.LayoutParams layoutParams2 = new RelativeLayout.LayoutParams(-1, -1);
            layoutParams2.leftMargin = layoutParams.leftMargin;
            layoutParams2.topMargin = layoutParams.topMargin;
            layoutParams2.width = (int) this.iw;
            layoutParams2.height = (int) this.ih;
            this._scroll.setLayoutParams(layoutParams2);
            layoutParams.topMargin = 0;
            layoutParams.leftMargin = 0;
            myRelativeLayout.addView(this._scroll, layoutParams2);
            this._scroll.addView(this._layout, layoutParams);
        } else {
            myRelativeLayout.addView(this._layout, layoutParams);
        }
        return 0;
    }

    private void onShowLayout() {
        String str = this._node.get("showmode");
        str.hashCode();
        switch (str) {
            case "popdown":
                this._layout.setAnimation(ConfigActivity.getPopDownAnimation());
                break;
            case "hide":
                this._layout.setAnimation(ConfigActivity.getHideAnimation());
                break;
            case "show":
                this._layout.setAnimation(ConfigActivity.getShowAnimation());
                break;
            case "popup":
                this._layout.setAnimation(ConfigActivity.getPopUpAnimation());
                break;
        }
    }

    protected void createChild(TreeNode treeNode) {
        Rect rect = new Rect();
        TreeNode treeNodeNode = treeNode.node("items");
        float f = treeNode.getFloat("rate");
        List<IViewCreator> viewList = ViewHelper.getViewList(this._idx);
        Iterator<String> it = treeNodeNode.enumerator(-14).iterator();
        int size = viewList.size();
        View view = null;
        if (size > 0) {
            size--;
        }
        int i = size;
        loop0: while (true) {
            View view2 = view;
            while (it.hasNext()) {
                TreeNode treeNodeNode2 = treeNodeNode.node(it.next());
                IViewCreator iViewCreatorNewViewCreator = ViewHelper.newViewCreator(treeNodeNode2.get("type"), this._widget);
                if (iViewCreatorNewViewCreator != null) {
                    iViewCreatorNewViewCreator.setId(treeNodeNode2.get("id"));
                    rect.set(0, 0, (int) this.cw, (int) this.ch);
                    viewList.add(i, iViewCreatorNewViewCreator);
                    this._childitem.add(new ChildItem(iViewCreatorNewViewCreator, treeNodeNode2.get(b.d), treeNodeNode2.get("text")));
                    iViewCreatorNewViewCreator.setTrans(this._layout.trans());
                    iViewCreatorNewViewCreator.create(this._idx, this._layout, treeNodeNode2, rect, f);
                    i++;
                    if (this._node.get(UnLockController.MODE).equals("check")) {
                        view = iViewCreatorNewViewCreator.getView();
                        if (view != null) {
                            view.setClickable(true);
                            view.setOnClickListener(new MyClickable(this._childitem.size() - 1));
                        }
                        if (view2 == null) {
                            break;
                        } else {
                            view.setBackground(DensityUtil.getLayer(this._node.node("check.layer")));
                        }
                    } else {
                        continue;
                    }
                }
            }
        }
        if (this._node.get(UnLockController.MODE).equals("check")) {
            setCurSel(this._node.getInt("def"));
        }
    }

    public void setCurSel(int i) {
        if (i >= this._childitem.size() || i < 0) {
            return;
        }
        int i2 = this._lastidx;
        if (i2 >= 0) {
            View view = this._childitem.get(i2)._creator.getView();
            if (this._node.has("check.layer")) {
                view.setBackground(DensityUtil.getLayer(this._node.node("check.layer")));
            } else if (this._node.has("check.background")) {
                view.setBackground(ImageLoader.getDrawable(this._parent.getContext(), this._node.node("select.background.normal")));
            }
        }
        this._lastidx = i;
        ChildItem childItem = this._childitem.get(i);
        View view2 = childItem._creator.getView();
        if (this._node.has("check.layer")) {
            view2.setBackground(DensityUtil.getLayerPress(this._node.node("check.layer")));
        } else if (this._node.has("check.background")) {
            view2.setBackground(ImageLoader.getDrawable(this._parent.getContext(), this._node.node("check.background.selected")));
        }
        if (this._node.get("updateField").equals("1") && !this._node.get("field").isEmpty()) {
            TreeNode treeNode = new TreeNode();
            treeNode.set(this._node.get("field"), childItem._val);
            ViewHelper.updateField(this._idx, treeNode);
        }
        if (this._node.has("action")) {
            CmdHelper.viewAction(this._idx, this._widget, this._node, null, this._trans);
        }
    }

    class MyClickable implements View.OnClickListener {
        int _idx;

        public MyClickable(int i) {
            this._idx = i;
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            CreatorAbsGroupList.this.setCurSel(this._idx);
        }
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public boolean setField(TreeNode treeNode) {
        int i;
        if (!this._node.get(UnLockController.MODE).equals("check") || this._node.get("field").isEmpty() || (i = this._lastidx) < 0) {
            return true;
        }
        ChildItem childItem = this._childitem.get(i);
        treeNode.set(this._node.get("field"), childItem._val);
        if (this._node.get("field_text").isEmpty()) {
            return true;
        }
        treeNode.set(this._node.get("field_text"), childItem._txt);
        return true;
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public boolean updateField(TreeNode treeNode) {
        String bind;
        int i;
        TreeNode treeNodeNode = this._node.node("visibile");
        String str = this._node.get("field");
        if (!str.isEmpty()) {
            bind = treeNode.get(str);
        } else {
            bind = ViewHelper.hasBind(this._node) ? ViewHelper.getBind(this._node) : null;
        }
        int i2 = 0;
        if (bind != null) {
            if (bind.isEmpty()) {
                bind = !treeNodeNode.get("empty").isEmpty() ? "empty" : "default";
            }
            String str2 = treeNodeNode.get(bind);
            if (str2.isEmpty()) {
                str2 = treeNodeNode.get("default");
            }
            if (str2.equals("1") || str2.equalsIgnoreCase("true")) {
                if (this._layout.getVisibility() != 0) {
                    onShowLayout(this._layout, true);
                    this._layout.setVisibility(0);
                }
            } else {
                this._layout.setVisibility(8);
            }
        }
        if (this.ncel != 0 && this._layout != null) {
            int i3 = 0;
            for (int i4 = 0; i4 < this._childitem.size(); i4++) {
                View view = this._childitem.get(i4)._creator.getView();
                if (view != null && view.getVisibility() == 0) {
                    i3++;
                }
            }
            this.adjusted = true;
            if (this._node.get("style.align").equals("center") && i3 < (i = this.ncel)) {
                int i5 = (int) (((i - i3) * (this.cw + this.chs)) / 2.0f);
                int i6 = 0;
                while (i2 < this._childitem.size()) {
                    ChildItem childItem = this._childitem.get(i2);
                    View view2 = childItem._creator.getView();
                    if (view2 != null) {
                        if (view2.getVisibility() == 0) {
                            RelativeLayout.LayoutParams layoutParams = new RelativeLayout.LayoutParams(-1, -1);
                            int i7 = this.ncel;
                            layoutParams.leftMargin = (int) (i5 + ((i6 % i7) * this.cw) + ((i6 % i7) * this.chs));
                            float f = this.acvs;
                            int i8 = this.ncel;
                            layoutParams.topMargin = (int) ((f * ((i6 / i8) + 1)) + ((i6 / i8) * this.ch) + ((i6 / i8) * this.cvs));
                            layoutParams.width = (int) this.cw;
                            layoutParams.height = (int) this.ch;
                            view2.setLayoutParams(layoutParams);
                            i6++;
                        }
                        childItem._hide = view2.getVisibility();
                    }
                    i2++;
                }
            } else {
                int i9 = 0;
                while (i2 < this._childitem.size()) {
                    ChildItem childItem2 = this._childitem.get(i2);
                    View view3 = childItem2._creator.getView();
                    if (view3 != null) {
                        if (view3.getVisibility() == 0) {
                            RelativeLayout.LayoutParams layoutParams2 = new RelativeLayout.LayoutParams(-1, -1);
                            int i10 = this.ncel;
                            layoutParams2.leftMargin = (int) (((i9 % i10) * this.cw) + 0.0f + ((i9 % i10) * this.chs));
                            float f2 = this.acvs;
                            int i11 = this.ncel;
                            layoutParams2.topMargin = (int) ((f2 * ((i9 / i11) + 1)) + ((i9 / i11) * this.ch) + ((i9 / i11) * this.cvs));
                            layoutParams2.width = (int) this.cw;
                            layoutParams2.height = (int) this.ch;
                            view3.setLayoutParams(layoutParams2);
                            i9++;
                        }
                        childItem2._hide = view3.getVisibility();
                    }
                    i2++;
                }
            }
        }
        return true;
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public View getView() {
        return this._layout;
    }
}
