package com.hyll.ViewCreator;

import android.graphics.Rect;
import android.view.View;
import android.widget.RelativeLayout;
import android.widget.ScrollView;
import com.hyll.Activity.MainActivity;
import com.hyll.Utils.DensityUtil;
import com.hyll.Utils.ImageLoader;
import com.hyll.Utils.TreeNode;
import com.hyll.Utils.UtilsApp;
import com.hyll.View.MyRelativeLayout;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/* loaded from: classes2.dex */
public class CreatorAbsTabtrip extends IViewCreator {
    List<ChildItem> _childitem = new ArrayList();
    ChildItem _lastsel;
    MyRelativeLayout _layout;
    Rect _rect;
    protected ScrollView _scroll;
    float ch;
    float chs;
    float cvs;
    float cw;
    int ncel;

    @Override // com.hyll.ViewCreator.IViewCreator
    public void changeLang(TreeNode treeNode) {
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public String getLabel() {
        return "";
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public boolean setField(TreeNode treeNode) {
        return true;
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public boolean verify() {
        return false;
    }

    class ChildItem {
        public TreeNode _cfg;
        public IViewCreator _creator;
        public int _hide = 8;
        public int _idx;

        public ChildItem(IViewCreator iViewCreator) {
            this._creator = iViewCreator;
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
        this._vidx = i;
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
        this._layout._iw = (int) this.iw;
        this._layout._ih = (int) this.ih;
        this._layout._vw = this._node.getInt("logic_width") > 0 ? this._node.getInt("logic_width") : this.w;
        this._layout._vh = this._node.getInt("logic_height") > 0 ? this._node.getInt("logic_height") : this.h;
        this._rect.left = 0;
        this._rect.top = 0;
        this._rect.right = (int) this.iw;
        this._rect.bottom = (int) this.ih;
        styleLayout(this._layout);
        int i2 = this._node.getInt("cell");
        this.ncel = i2;
        if (i2 <= 0) {
            this.ncel = 1;
        }
        this.cw = myRelativeLayout.getX(this._node.getInt("iw"));
        this.ch = myRelativeLayout.getYofX(this._node.getInt("ih"));
        if (this.ncel > 1) {
            this.chs = (this.iw - (this.cw * this.ncel)) / (r4 - 1);
        } else {
            this.chs = 0.0f;
        }
        if (this._node.getInt("vspace") > 0) {
            this.cvs = myRelativeLayout.getYofX(this._node.getInt("vspace"));
        } else {
            this.cvs = this.chs;
        }
        createChild(treeNode);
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

    protected void createChild(TreeNode treeNode) {
        int i;
        Rect rect = new Rect();
        TreeNode treeNodeNode = treeNode.node("items");
        float f = treeNode.getFloat("rate");
        List<IViewCreator> viewList = ViewHelper.getViewList(this._vidx);
        Iterator<String> it = treeNodeNode.enumerator(-14).iterator();
        int size = viewList.size();
        if (size > 0) {
            size--;
        }
        int i2 = size;
        while (true) {
            if (!it.hasNext()) {
                break;
            }
            TreeNode treeNodeNode2 = treeNodeNode.node(it.next());
            IViewCreator iViewCreatorNewViewCreator = ViewHelper.newViewCreator(treeNodeNode2.get("type"), this._widget);
            if (iViewCreatorNewViewCreator != null) {
                iViewCreatorNewViewCreator.setId(treeNodeNode2.get("id"));
                rect.set(0, 0, (int) this.cw, (int) this.ch);
                viewList.add(i2, iViewCreatorNewViewCreator);
                ChildItem childItem = new ChildItem(iViewCreatorNewViewCreator);
                childItem._cfg = treeNodeNode2;
                childItem._idx = this._childitem.size();
                this._childitem.add(childItem);
                iViewCreatorNewViewCreator.setTrans(this._layout.trans());
                iViewCreatorNewViewCreator.create(this._vidx, this._layout, treeNodeNode2, rect, f);
                i2++;
                iViewCreatorNewViewCreator.getView().setTag(Integer.valueOf(childItem._idx));
                iViewCreatorNewViewCreator.getView().setClickable(true);
                View view = iViewCreatorNewViewCreator.getView();
                view.setBackground(ImageLoader.getDrawable(view.getContext(), treeNodeNode2.get("style.background.normal")));
                iViewCreatorNewViewCreator.getView().setOnClickListener(new View.OnClickListener() { // from class: com.hyll.ViewCreator.CreatorAbsTabtrip.1
                    @Override // android.view.View.OnClickListener
                    public void onClick(View view2) {
                        int iIntValue = ((Integer) view2.getTag()).intValue();
                        CreatorAbsTabtrip creatorAbsTabtrip = CreatorAbsTabtrip.this;
                        creatorAbsTabtrip.setSelect(creatorAbsTabtrip._childitem.get(iIntValue), true);
                    }
                });
            }
        }
        if (this._node.getInt("iw") > 0) {
            int i3 = 0;
            for (i = 0; i < this._childitem.size(); i++) {
                ChildItem childItem2 = this._childitem.get(i);
                View view2 = childItem2._creator.getView();
                if (view2.getVisibility() == 0) {
                    RelativeLayout.LayoutParams layoutParams = new RelativeLayout.LayoutParams(-1, -1);
                    layoutParams.leftMargin = (int) ((i3 * this.cw) + 0.0f + ((i3 % this.ncel) * this.chs));
                    layoutParams.topMargin = (int) (((i3 / this.ncel) * this.cvs) + 0.0f);
                    layoutParams.width = (int) this.cw;
                    layoutParams.height = (int) this.ch;
                    view2.setLayoutParams(layoutParams);
                    i3++;
                }
                childItem2._hide = view2.getVisibility();
            }
        }
        if (this._childitem.size() > 0) {
            setSelect(this._childitem.get(this._node.getInt("defidx")), true);
        }
    }

    public void setSelect(ChildItem childItem, boolean z) {
        ChildItem childItem2 = this._lastsel;
        if (childItem2 != null) {
            View view = childItem2._creator.getView();
            view.setBackground(ImageLoader.getDrawable(view.getContext(), this._lastsel._cfg.get("style.background.normal")));
        }
        View view2 = childItem._creator.getView();
        view2.setBackground(ImageLoader.getDrawable(view2.getContext(), childItem._cfg.get("style.background.selected")));
        this._lastsel = childItem;
        if (z) {
            if (!this._node.get("bind").isEmpty()) {
                IViewCreator creator = ViewHelper.getCreator(this._vidx, this._node.get("bind"));
                if (creator != null) {
                    TreeNode treeNode = new TreeNode();
                    treeNode.set("sys_tabidx", childItem._idx + "");
                    creator.updateField(treeNode);
                    return;
                }
                return;
            }
            if (this._node.get("apptab").equals("1")) {
                MainActivity._mainAct.setTabItem(childItem._idx);
            }
        }
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public boolean updateField(TreeNode treeNode) {
        int i;
        if (this.ncel != 0 && this._layout != null && !treeNode.get("sys_tabidx").isEmpty() && (i = treeNode.getInt("sys_tabidx")) < this._childitem.size()) {
            setSelect(this._childitem.get(i), false);
        }
        return true;
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public View getView() {
        return this._layout;
    }
}
