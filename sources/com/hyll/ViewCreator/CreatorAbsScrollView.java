package com.hyll.ViewCreator;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.Rect;
import android.util.AttributeSet;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RelativeLayout;
import androidx.viewpager.widget.PagerAdapter;
import androidx.viewpager.widget.ViewPager;
import com.flyco.tablayout.SlidingTabLayout;
import com.hyll.Activity.MainActivity;
import com.hyll.Cmd.CmdHelper;
import com.hyll.Controller.ConfigActivity;
import com.hyll.Utils.DensityUtil;
import com.hyll.Utils.Lang;
import com.hyll.Utils.TreeNode;
import com.hyll.Utils.UtilsField;
import com.hyll.View.MyRelativeLayout;
import com.hyll.cyhy2.R;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/* loaded from: classes2.dex */
public class CreatorAbsScrollView extends IViewCreator {
    ViewPager _pager;
    PagerAdapter _pagerAdapter;
    int _paperstatus;
    SlidingTabLayout _tabs;
    boolean _touch;
    ArrayList<MyRelativeLayout> pageview;
    View _baseView = null;
    boolean _canscroll = true;
    ArrayList<TreeNode> pageitems = new ArrayList<>();
    ArrayList<Integer> pagevid = new ArrayList<>();
    public String steng = "";
    public String sttrunk = "";
    public String stdor = "";
    public String stdorl = "";
    public String stdorr = "";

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
        RelativeLayout.LayoutParams layoutParams;
        float fDip2px;
        initSize();
        if (this._baseView != null) {
            fDip2px = DensityUtil.dip2px(this._parent.getContext(), 42.0f);
            RelativeLayout.LayoutParams layoutParams2 = new RelativeLayout.LayoutParams(-1, -1);
            layoutParams2.leftMargin = (int) this.il;
            layoutParams2.topMargin = (int) this.it;
            layoutParams2.width = (int) this.iw;
            layoutParams2.height = (int) fDip2px;
            layoutParams = new RelativeLayout.LayoutParams(-1, -1);
            layoutParams.leftMargin = (int) this.il;
            layoutParams.topMargin = (int) (this.it + fDip2px);
            layoutParams.width = (int) this.iw;
            layoutParams.height = (int) (this.ih - fDip2px);
            this._baseView.setLayoutParams(layoutParams2);
        } else {
            layoutParams = new RelativeLayout.LayoutParams(-1, -1);
            layoutParams.leftMargin = (int) this.il;
            layoutParams.topMargin = (int) this.it;
            layoutParams.width = (int) this.iw;
            layoutParams.height = (int) this.ih;
            fDip2px = 0.0f;
        }
        this._pager.setLayoutParams(layoutParams);
        Iterator<MyRelativeLayout> it = this.pageview.iterator();
        while (it.hasNext()) {
            MyRelativeLayout next = it.next();
            next._iw = (int) this.iw;
            next._ih = (int) (this.ih - fDip2px);
            next._vw = this.w;
            next._vh = this.h;
        }
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public int create(int i, MyRelativeLayout myRelativeLayout, TreeNode treeNode, Rect rect, float f) throws Resources.NotFoundException {
        RelativeLayout.LayoutParams layoutParams;
        float fDip2px;
        int viewId;
        List<IViewCreator> viewList;
        TreeNode treeNodeNode = treeNode.node("items");
        new ArrayList();
        Rect rect2 = new Rect();
        RelativeLayout.LayoutParams layoutParams2 = null;
        this._baseView = null;
        super.create(i, myRelativeLayout, treeNode, rect, f);
        this._vidx = i;
        this._trans = myRelativeLayout.trans();
        this._prect = new Rect(rect);
        this._node = treeNode;
        this._parent = myRelativeLayout;
        initSize();
        this._pager = new MyViewPager(myRelativeLayout.getContext());
        if (!this._node.get("canscroll").isEmpty()) {
            this._touch = !this._node.get("canscroll").equals("0");
        } else {
            this._touch = false;
        }
        int i2 = -1;
        if (!this._node.get("tabs").isEmpty()) {
            View viewInflate = ConfigActivity.topActivity().getLayoutInflater().inflate(R.layout.layout_tab_sliding, (ViewGroup) null);
            this._baseView = viewInflate;
            this._tabs = (SlidingTabLayout) viewInflate.findViewById(R.id.tl_1);
            if (this._node.get("spaceequal").equals("0")) {
                this._tabs.setTabSpaceEqual(false);
            } else {
                this._tabs.setTabSpaceEqual(true);
            }
            fDip2px = DensityUtil.dip2px(myRelativeLayout.getContext(), 42.0f);
            layoutParams2 = new RelativeLayout.LayoutParams(-1, -1);
            layoutParams2.leftMargin = (int) this.il;
            layoutParams2.topMargin = (int) this.it;
            layoutParams2.width = (int) this.iw;
            layoutParams2.height = (int) fDip2px;
            layoutParams = new RelativeLayout.LayoutParams(-1, -1);
            layoutParams.leftMargin = (int) this.il;
            layoutParams.topMargin = (int) (this.it + fDip2px);
            layoutParams.width = (int) this.iw;
            layoutParams.height = (int) (this.ih - fDip2px);
        } else {
            layoutParams = new RelativeLayout.LayoutParams(-1, -1);
            layoutParams.leftMargin = (int) this.il;
            layoutParams.topMargin = (int) this.it;
            layoutParams.width = (int) this.iw;
            layoutParams.height = (int) this.ih;
            fDip2px = 0.0f;
        }
        RelativeLayout.LayoutParams layoutParams3 = layoutParams2;
        RelativeLayout.LayoutParams layoutParams4 = layoutParams;
        this.pageview = new ArrayList<>();
        ViewHelper.getViewList(this._vidx);
        Iterator<String> it = treeNodeNode.enumerator(-14).iterator();
        int i3 = this._vidx;
        int size = -1;
        while (it.hasNext()) {
            TreeNode treeNodeNode2 = treeNodeNode.node(it.next());
            IViewCreator iViewCreatorNewViewCreator = ViewHelper.newViewCreator(treeNodeNode2.get("type"), this._widget);
            if (iViewCreatorNewViewCreator != null) {
                iViewCreatorNewViewCreator.setId(treeNodeNode2.get("id"));
                if (treeNodeNode2.get("new_vid").equals("1")) {
                    viewId = ViewHelper.getViewId();
                    viewList = ViewHelper.geViewListForce(viewId);
                    this.pagevid.add(Integer.valueOf(viewId));
                } else {
                    viewId = this._vidx;
                    viewList = ViewHelper.getViewList(this._vidx);
                }
                if (size < 0 && treeNodeNode2.has("didAppear")) {
                    size = this.pageitems.size();
                }
                int i4 = size;
                treeNodeNode2.set("sys_page_load", "0");
                MyRelativeLayout myRelativeLayout2 = new MyRelativeLayout(myRelativeLayout.getContext());
                myRelativeLayout2._iw = (int) this.iw;
                myRelativeLayout2._ih = (int) (this.ih - fDip2px);
                myRelativeLayout2._vw = this.w;
                myRelativeLayout2._vh = this.h;
                myRelativeLayout2._ctrl = this._parent._ctrl;
                RelativeLayout.LayoutParams layoutParams5 = new RelativeLayout.LayoutParams(i2, i2);
                layoutParams5.leftMargin = 0;
                layoutParams5.topMargin = 0;
                layoutParams5.width = (int) this.iw;
                layoutParams5.height = (int) (this.ih - fDip2px);
                myRelativeLayout2.setLayoutParams(layoutParams5);
                rect2.set(0, 0, (int) myRelativeLayout2._vw, (int) myRelativeLayout2._vh);
                viewList.add(iViewCreatorNewViewCreator);
                iViewCreatorNewViewCreator.create(viewId, myRelativeLayout2, treeNodeNode2, rect2, f);
                myRelativeLayout2.setTitle(Lang.get(treeNodeNode2.get("title")));
                this.pageview.add(myRelativeLayout2);
                this.pageitems.add(treeNodeNode2);
                fDip2px = fDip2px;
                size = i4;
                i2 = -1;
            }
        }
        PagerAdapter pagerAdapter = new PagerAdapter() { // from class: com.hyll.ViewCreator.CreatorAbsScrollView.1
            @Override // androidx.viewpager.widget.PagerAdapter
            public void destroyItem(ViewGroup viewGroup, int i5, Object obj) {
            }

            @Override // androidx.viewpager.widget.PagerAdapter
            public boolean isViewFromObject(View view, Object obj) {
                return view == obj;
            }

            @Override // androidx.viewpager.widget.PagerAdapter
            public int getCount() {
                return CreatorAbsScrollView.this.pageview.size();
            }

            @Override // androidx.viewpager.widget.PagerAdapter
            public float getPageWidth(int i5) {
                if (i5 >= CreatorAbsScrollView.this.pageitems.size()) {
                    return 1.0f;
                }
                float f2 = CreatorAbsScrollView.this.pageitems.get(i5).getFloat("rate");
                if (f2 > 0.001d) {
                    return f2;
                }
                return 1.0f;
            }

            @Override // androidx.viewpager.widget.PagerAdapter
            public Object instantiateItem(ViewGroup viewGroup, int i5) {
                if (CreatorAbsScrollView.this.pageview.get(i5).getParent() == null) {
                    ((ViewPager) viewGroup).addView(CreatorAbsScrollView.this.pageview.get(i5));
                }
                return CreatorAbsScrollView.this.pageview.get(i5);
            }

            @Override // androidx.viewpager.widget.PagerAdapter
            public CharSequence getPageTitle(int i5) {
                return CreatorAbsScrollView.this.pageview.get(i5).title();
            }
        };
        this._pagerAdapter = pagerAdapter;
        this._pager.setAdapter(pagerAdapter);
        if (size >= 0) {
            checkLoad(size);
        }
        if (this._node.getInt("defidx") > 0) {
            this._pager.setCurrentItem(this._node.getInt("defidx"));
        } else if (!this._parent._ctrl.getParms("tabidx").isEmpty()) {
            this._pager.setCurrentItem(this._parent._ctrl.getParmsInt("tabidx"));
        }
        if (this._baseView != null) {
            this._tabs.setViewPager(this._pager);
            myRelativeLayout.addView(this._baseView, layoutParams3);
        }
        this._pager.addOnPageChangeListener(new ViewPager.OnPageChangeListener() { // from class: com.hyll.ViewCreator.CreatorAbsScrollView.2
            @Override // androidx.viewpager.widget.ViewPager.OnPageChangeListener
            public void onPageScrolled(int i5, float f2, int i6) {
            }

            @Override // androidx.viewpager.widget.ViewPager.OnPageChangeListener
            public void onPageSelected(int i5) {
                IViewCreator creator;
                CreatorAbsScrollView.this.checkLoad(CreatorAbsScrollView.this._pager.getCurrentItem());
                if (CreatorAbsScrollView.this._node.get("bind").isEmpty() || (creator = ViewHelper.getCreator(CreatorAbsScrollView.this._vidx, CreatorAbsScrollView.this._node.get("bind"))) == null) {
                    return;
                }
                TreeNode treeNode2 = new TreeNode();
                treeNode2.set("sys_tabidx", i5 + "");
                creator.updateField(treeNode2);
            }

            @Override // androidx.viewpager.widget.ViewPager.OnPageChangeListener
            public void onPageScrollStateChanged(int i5) {
                if (i5 != 0) {
                    if (i5 == 1) {
                        CreatorAbsScrollView.this._paperstatus = 1;
                        MainActivity._mainAct.closeMenu();
                        return;
                    } else {
                        if (i5 != 2) {
                            return;
                        }
                        CreatorAbsScrollView.this._paperstatus = 2;
                        return;
                    }
                }
                if (CreatorAbsScrollView.this._paperstatus != 2 && CreatorAbsScrollView.this._paperstatus == 1) {
                    if (CreatorAbsScrollView.this._pager.getCurrentItem() == CreatorAbsScrollView.this._pagerAdapter.getCount() - 1 && CreatorAbsScrollView.this._node.get("rightPush").equals("1")) {
                        CmdHelper.viewAction(CreatorAbsScrollView.this._vidx, CreatorAbsScrollView.this._widget, CreatorAbsScrollView.this._node.node("rightAction"), null, CreatorAbsScrollView.this._trans);
                    } else if (CreatorAbsScrollView.this._pager.getCurrentItem() == 0 && CreatorAbsScrollView.this._pagerAdapter.getCount() > 1) {
                        if (CreatorAbsScrollView.this._node.get("leftPush").equals("1")) {
                            CmdHelper.viewAction(CreatorAbsScrollView.this._vidx, CreatorAbsScrollView.this._widget, CreatorAbsScrollView.this._node.node("leftAction"), null, CreatorAbsScrollView.this._trans);
                        } else if (CreatorAbsScrollView.this._node.get("leftMenu").equals("1")) {
                            ConfigActivity._mainAct.openMenu();
                        }
                    }
                }
                CreatorAbsScrollView.this._paperstatus = 0;
            }
        });
        myRelativeLayout.addView(this._pager, layoutParams4);
        return (int) this.ih;
    }

    protected void checkLoad(int i) {
        if (this.pageitems.get(i).has("didAppear") && this.pageitems.get(i).get("sys_page_load").equals("0") && this.pageitems.size() > i) {
            this.pageitems.get(i).set("sys_page_load", "1");
            String str = this.pageitems.get(i).get("didAppear");
            if (str.isEmpty()) {
                return;
            }
            CmdHelper.ctrlAction(this._widget, str, this.pagevid.get(i).intValue(), "");
        }
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public boolean updateField(TreeNode treeNode) throws Resources.NotFoundException {
        String bind;
        TreeNode treeNodeNode = this._node.node("visibile");
        String str = this._node.get("field");
        if (this._pager == null) {
            return true;
        }
        if (ViewHelper.checkRole(this._node)) {
            if (!this._node.has("field")) {
                if (this._pager.getVisibility() == 8) {
                    this._pager.setVisibility(0);
                }
                return true;
            }
            if (!str.isEmpty()) {
                bind = treeNode.get(str);
            } else {
                bind = ViewHelper.hasBind(this._node) ? ViewHelper.getBind(this._node) : null;
            }
            String str2 = "1";
            if (bind != null) {
                if (bind.isEmpty()) {
                    bind = !treeNodeNode.get("empty").isEmpty() ? "empty" : "default";
                }
                String str3 = treeNodeNode.get(bind);
                if (str3.isEmpty()) {
                    str3 = treeNodeNode.get("default");
                }
                if (str3.equals("1") || str3.equalsIgnoreCase("true")) {
                    if (this._pager.getVisibility() != 0) {
                        this._pager.setVisibility(0);
                    }
                } else {
                    this._pager.setVisibility(8);
                }
            }
            TreeNode treeNodeCurdev = UtilsField.curdev();
            if (treeNodeCurdev == null) {
                return true;
            }
            if (!this._node.get("dorlock").isEmpty() && treeNodeCurdev.get("lloc.dorst").equals("1") && !this.stdor.equals("1") && this._pager.getCurrentItem() != this._node.getInt("dorlock")) {
                this._pager.setCurrentItem(this._node.getInt("dorlock"));
            }
            if (!this._node.get("engon").isEmpty()) {
                if (treeNodeCurdev.get("lloc.eng").equals("1") && !this.steng.equals("1")) {
                    if (this._pager.getCurrentItem() != this._node.getInt("engon")) {
                        this._pager.setCurrentItem(this._node.getInt("engon"));
                    }
                } else if (treeNodeCurdev.get("lloc.eng").equals("0") && this.steng.equals("1") && this._pager.getCurrentItem() != this._node.getInt("engoff")) {
                    this._pager.setCurrentItem(this._node.getInt("engoff"));
                }
            }
            if (!this._node.get("trunkidx").isEmpty() && treeNodeCurdev.get("lloc.trunk").equals("1") && !this.sttrunk.equals("1") && this._pager.getCurrentItem() != this._node.getInt("trunkidx")) {
                this._pager.setCurrentItem(this._node.getInt("trunkidx"));
            }
            if (!this._node.get("dor_l").isEmpty() && ((treeNodeCurdev.get("lloc.dor_lf").equals("1") || treeNodeCurdev.get("lloc.dor_lb").equals("1")) && !this.stdorl.equals("1") && this._pager.getCurrentItem() != this._node.getInt("dor_l"))) {
                this._pager.setCurrentItem(this._node.getInt("dor_l"));
            }
            if (!this._node.get("dor_r").isEmpty() && ((treeNodeCurdev.get("lloc.dor_rf").equals("1") || treeNodeCurdev.get("lloc.dor_rb").equals("1")) && !this.stdorr.equals("1") && this._pager.getCurrentItem() != this._node.getInt("dor_r"))) {
                this._pager.setCurrentItem(this._node.getInt("dor_r"));
            }
            this.sttrunk = treeNodeCurdev.get("lloc.trunk");
            this.steng = treeNodeCurdev.get("lloc.eng");
            this.stdor = treeNodeCurdev.get("lloc.dorst");
            this.stdorl = (treeNodeCurdev.get("lloc.dor_lf").equals("1") || treeNodeCurdev.get("lloc.dor_lb").equals("1")) ? "1" : "0";
            if (!treeNodeCurdev.get("lloc.dor_rf").equals("1") && !treeNodeCurdev.get("lloc.dor_rb").equals("1")) {
                str2 = "0";
            }
            this.stdorr = str2;
            if (!treeNode.get("sys_tabidx").isEmpty()) {
                this._pager.setCurrentItem(treeNode.getInt("sys_tabidx"));
            }
            return true;
        }
        if (this._pager.getVisibility() == 0) {
            this._pager.setVisibility(8);
        }
        return true;
    }

    public class MyViewPager extends ViewPager {
        public MyViewPager(Context context) {
            super(context);
        }

        public MyViewPager(Context context, AttributeSet attributeSet) {
            super(context, attributeSet);
        }

        @Override // android.view.ViewGroup, android.view.View
        public boolean dispatchTouchEvent(MotionEvent motionEvent) {
            return super.dispatchTouchEvent(motionEvent);
        }

        @Override // androidx.viewpager.widget.ViewPager
        protected boolean canScroll(View view, boolean z, int i, int i2, int i3) {
            Log.i("viewpager", view.getClass().getName());
            if (view.getClass().getName().equals("com.baidu.mapapi.map.MapView")) {
                return true;
            }
            if (view.getClass().getName().equals("com.hyll.ViewCreator.CreatorAbsScrollView$MyViewPager")) {
                return CreatorAbsScrollView.this._touch;
            }
            return view.getClass().getName().equals("com.amap.api.maps.MapView") || view.getClass().getName().equals("com.amap.api.maps.SupportMapFragment") || view.getClass().getName().equals("com.google.android.gms.maps.MapView") || view.getClass().getName().equals("com.google.android.gms.maps.SupportMapFragment") || view.getClass().getName().equals("com.hyll.ViewCreator.CreatorAbsScrollView2$MyViewPager");
        }

        @Override // androidx.viewpager.widget.ViewPager, android.view.View
        public boolean onTouchEvent(MotionEvent motionEvent) {
            if (CreatorAbsScrollView.this._touch) {
                return false;
            }
            return super.onTouchEvent(motionEvent);
        }
    }
}
