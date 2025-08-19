package com.hyll.ViewCreator;

import android.graphics.Rect;
import android.view.View;
import android.widget.RelativeLayout;
import android.widget.ScrollView;
import com.hyll.Cmd.CmdHelper;
import com.hyll.Controller.ConfigActivity;
import com.hyll.Utils.DensityUtil;
import com.hyll.Utils.FileUtils;
import com.hyll.Utils.TreeNode;
import com.hyll.Utils.UtilsApp;
import com.hyll.View.MyRelativeLayout;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

/* loaded from: classes2.dex */
public class CreatorAbsGroupDataList extends IViewCreator {
    List<String> _dlst;
    String _key;
    MyRelativeLayout _layout;
    Rect _rect;
    String _row;
    protected ScrollView _scroll;
    String _wnd;
    float ch;
    float chs;
    float cvs;
    float cw;
    int ncel;
    TreeNode updswap = new TreeNode();
    List<ChildItem> _childitem = new ArrayList();

    @Override // com.hyll.ViewCreator.IViewCreator
    public String getLabel() {
        return "";
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public boolean setField(TreeNode treeNode) {
        return true;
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
        public int _vid;

        public ChildItem() {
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
        this._prect = new Rect(rect);
        this._node = treeNode;
        this._parent = myRelativeLayout;
        initSize();
        this._vidx = i;
        MyRelativeLayout myRelativeLayout2 = new MyRelativeLayout(myRelativeLayout.getContext());
        this._layout = myRelativeLayout2;
        myRelativeLayout2._title_height = myRelativeLayout._title_height;
        this._row = this._node.get("rows");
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
        this._layout._trans = myRelativeLayout.trans();
        this._rect.left = 0;
        this._rect.top = 0;
        this._rect.right = (int) this.iw;
        this._rect.bottom = (int) this.ih;
        int i2 = this._node.getInt("cell");
        this.ncel = i2;
        if (i2 <= 0) {
            this.ncel = 1;
        }
        this.cw = myRelativeLayout.getX(this._node.getInt("iw"));
        this.ch = myRelativeLayout.getYofX(this._node.getInt("ih"));
        this.chs = (this.iw - (this.cw * this.ncel)) / (r3 + 1);
        if (this._node.getInt("vspace") > 0) {
            this.cvs = myRelativeLayout.getYofX(this._node.getInt("vspace"));
        } else {
            this.cvs = 0.0f;
        }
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
            this._layout.setOnClickListener(new View.OnClickListener() { // from class: com.hyll.ViewCreator.CreatorAbsGroupDataList.1
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    if (CreatorAbsGroupDataList.this._node.has("acviewtion")) {
                        if (CreatorAbsGroupDataList.this._node.get("saveswap").equals("1")) {
                            UtilsApp.gsSwap().node("cmd").copy(CreatorAbsGroupDataList.this.updswap);
                        }
                        CmdHelper.viewAction(CreatorAbsGroupDataList.this._vidx, CreatorAbsGroupDataList.this._widget, CreatorAbsGroupDataList.this._node, null, CreatorAbsGroupDataList.this._trans);
                    }
                }
            });
        }
        this._wnd = this._node.get("widget");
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

    protected void checkChild(TreeNode treeNode) {
        Rect rect = new Rect();
        TreeNode treeNodeNode = this._node.node("items");
        float f = this._node.getFloat("rate");
        if (!this._row.isEmpty()) {
            treeNode = treeNode.node(this._row);
        }
        Set<String> setEnumerator = treeNode.enumerator(-1);
        if (setEnumerator.size() > this._childitem.size()) {
            for (int size = setEnumerator.size() - this._childitem.size(); size > 0; size--) {
                ArrayList arrayList = new ArrayList();
                ChildItem childItem = new ChildItem();
                childItem._vid = ViewHelper.getViewId();
                ViewHelper.setViewList(childItem._vid, arrayList);
                Iterator<String> it = treeNodeNode.enumerator(-14).iterator();
                while (it.hasNext()) {
                    TreeNode treeNodeNode2 = treeNodeNode.node(it.next());
                    IViewCreator iViewCreatorNewViewCreator = ViewHelper.newViewCreator(treeNodeNode2.get("type"), this._widget);
                    if (iViewCreatorNewViewCreator != null) {
                        iViewCreatorNewViewCreator.setId(treeNodeNode2.get("id"));
                        rect.set(0, 0, (int) this.cw, (int) this.ch);
                        arrayList.add(iViewCreatorNewViewCreator);
                        childItem._creator = iViewCreatorNewViewCreator;
                        this._childitem.add(childItem);
                        iViewCreatorNewViewCreator.setTrans(this._trans);
                        iViewCreatorNewViewCreator.create(childItem._vid, this._layout, treeNodeNode2, rect, f);
                    }
                }
            }
            return;
        }
        if (setEnumerator.size() < this._childitem.size()) {
            for (int size2 = setEnumerator.size(); size2 < this._childitem.size(); size2++) {
                this._childitem.get(size2)._creator.getView().setVisibility(8);
            }
        }
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public boolean updateField(TreeNode treeNode) {
        if (this.ncel != 0 && this._layout != null) {
            String str = this._node.get("field");
            TreeNode treeNodeNode = treeNode.node(str);
            checkChild(treeNodeNode);
            boolean z = false;
            int i = 0;
            for (int i2 = 0; i2 < this._childitem.size(); i2++) {
                ChildItem childItem = this._childitem.get(i2);
                View view = childItem._creator.getView();
                if (z) {
                    if (view.getVisibility() == 0) {
                        RelativeLayout.LayoutParams layoutParams = new RelativeLayout.LayoutParams(-1, -1);
                        int i3 = this.ncel;
                        layoutParams.leftMargin = (int) (((i % i3) * this.cw) + 0.0f + (((i % i3) + 1) * this.chs));
                        int i4 = this.ncel;
                        layoutParams.topMargin = (int) (((i / i4) * this.ch) + 0.0f + (((i / i4) + 1) * this.cvs));
                        layoutParams.width = (int) this.cw;
                        layoutParams.height = (int) this.ch;
                        view.setLayoutParams(layoutParams);
                        i++;
                    }
                    childItem._hide = view.getVisibility();
                } else if (childItem._hide != view.getVisibility()) {
                    if (view.getVisibility() == 0) {
                        RelativeLayout.LayoutParams layoutParams2 = new RelativeLayout.LayoutParams(-1, -1);
                        int i5 = this.ncel;
                        layoutParams2.leftMargin = (int) (((i % i5) * this.cw) + 0.0f + (((i % i5) + 1) * this.chs));
                        int i6 = this.ncel;
                        layoutParams2.topMargin = (int) (((i / i6) * this.ch) + 0.0f + (((i / i6) + 1) * this.cvs));
                        layoutParams2.width = (int) this.cw;
                        layoutParams2.height = (int) this.ch;
                        view.setLayoutParams(layoutParams2);
                        i++;
                    }
                    childItem._hide = view.getVisibility();
                    z = true;
                } else if (view.getVisibility() == 0) {
                    i++;
                }
            }
            if (this._row.isEmpty()) {
                this._trans = str;
            } else {
                treeNodeNode = treeNodeNode.node(this._row);
                this._trans = str + FileUtils.FILE_EXTENSION_SEPARATOR + this._row;
            }
            Iterator<String> it = treeNodeNode.enumerator(-1).iterator();
            for (int i7 = 0; it.hasNext() && i7 < this._childitem.size(); i7++) {
                String next = it.next();
                TreeNode treeNodeNode2 = treeNodeNode.node(next);
                ViewHelper.setTrans(this._childitem.get(i7)._vid, this._trans + FileUtils.FILE_EXTENSION_SEPARATOR + next);
                ViewHelper.updateField(this._childitem.get(i7)._vid, treeNodeNode2);
            }
        }
        return true;
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public View getView() {
        return this._layout;
    }
}
