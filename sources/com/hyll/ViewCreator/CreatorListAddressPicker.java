package com.hyll.ViewCreator;

import android.graphics.Rect;
import android.view.View;
import android.widget.RelativeLayout;
import android.widget.TextView;
import com.github.gzuliyujiang.wheelpicker.AddressPicker;
import com.github.gzuliyujiang.wheelpicker.contract.OnAddressPickedListener;
import com.github.gzuliyujiang.wheelpicker.entity.CityEntity;
import com.github.gzuliyujiang.wheelpicker.entity.CountyEntity;
import com.github.gzuliyujiang.wheelpicker.entity.ProvinceEntity;
import com.hyll.Activity.MainActivity;
import com.hyll.Cmd.CmdHelper;
import com.hyll.Utils.Lang;
import com.hyll.Utils.TreeNode;
import com.hyll.View.MyRelativeLayout;

/* loaded from: classes2.dex */
public class CreatorListAddressPicker extends IViewCreator {
    String _field;
    TextView _label;
    RelativeLayout _layout;
    TextView _picker;
    String _fprovince = "";
    String _fcity = "";
    String _fcounty = "";
    String _province = "";
    String _city = "";
    String _county = "";

    @Override // com.hyll.ViewCreator.IViewCreator
    public String getLabel() {
        return null;
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public void saveField() {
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
        this._vidx = i;
        this._trans = myRelativeLayout.trans();
        this._prect = new Rect(rect);
        this._node = treeNode;
        this._parent = myRelativeLayout;
        initSizeFlat();
        this._label = new TextView(myRelativeLayout.getContext());
        this._layout = new RelativeLayout(myRelativeLayout.getContext());
        this._picker = new TextView(myRelativeLayout.getContext());
        this._fprovince = this._node.get("province");
        this._fcity = this._node.get("city");
        this._fcounty = this._node.get("district");
        if (this._fprovince.isEmpty()) {
            this._fprovince = "province";
        }
        if (this._fcity.isEmpty()) {
            this._fcity = "city";
        }
        if (this._fcounty.isEmpty()) {
            this._fcounty = "district";
        }
        this._field = this._node.get("field");
        styleLabel(this._label);
        styleFieldLabel(this._picker);
        styleListBackground(this._layout, rect);
        styleSeparator(this._layout, rect);
        addListIcon(this._layout, rect);
        setListLabelLayoutParams(this._layout, this._label, rect, f);
        setListTextLayoutParams(this._layout, this._picker, rect, f);
        addListArrow(this._layout, rect);
        if (this._arrow != null && this._node.has("datasource")) {
            this._arrow.setClickable(true);
            this._arrow.setOnClickListener(new View.OnClickListener() { // from class: com.hyll.ViewCreator.CreatorListAddressPicker.1
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    CmdHelper.viewAction(CreatorListAddressPicker.this._vidx, CreatorListAddressPicker.this._widget, CreatorListAddressPicker.this._node.node("datasource.action"), null, CreatorListAddressPicker.this._trans);
                }
            });
        }
        this._label.setText(Lang.get(treeNode, "label"));
        this._layout.setClickable(true);
        this._picker.setPadding(5, 0, 0, 0);
        if (!treeNode.get("disabled").equals("1")) {
            this._picker.setOnClickListener(new View.OnClickListener() { // from class: com.hyll.ViewCreator.CreatorListAddressPicker.2
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    final AddressPicker addressPicker = new AddressPicker(MainActivity.topActivity());
                    addressPicker.setAddressMode(0);
                    TreeNode treeNode2 = new TreeNode();
                    ViewHelper.setField(CreatorListAddressPicker.this._vidx, treeNode2);
                    addressPicker.setDefaultValue(treeNode2.get("province"), treeNode2.get("city"), treeNode2.get("district"));
                    addressPicker.setOnAddressPickedListener(new OnAddressPickedListener() { // from class: com.hyll.ViewCreator.CreatorListAddressPicker.2.1
                        @Override // com.github.gzuliyujiang.wheelpicker.contract.OnAddressPickedListener
                        public void onAddressPicked(ProvinceEntity provinceEntity, CityEntity cityEntity, CountyEntity countyEntity) {
                            CreatorListAddressPicker.this._province = addressPicker.getFirstWheelView().formatItem(provinceEntity);
                            CreatorListAddressPicker.this._city = addressPicker.getFirstWheelView().formatItem(cityEntity);
                            CreatorListAddressPicker.this._county = addressPicker.getFirstWheelView().formatItem(countyEntity);
                            TreeNode treeNode3 = new TreeNode();
                            ViewHelper.setField(CreatorListAddressPicker.this._vidx, treeNode3);
                            if (CreatorListAddressPicker.this._field.equals("province")) {
                                CreatorListAddressPicker.this._picker.setText(CreatorListAddressPicker.this._province);
                            }
                            if (CreatorListAddressPicker.this._field.equals("city")) {
                                CreatorListAddressPicker.this._picker.setText(CreatorListAddressPicker.this._city);
                            }
                            if (CreatorListAddressPicker.this._field.equals("district")) {
                                CreatorListAddressPicker.this._picker.setText(CreatorListAddressPicker.this._county);
                            }
                            treeNode3.set(CreatorListAddressPicker.this._fprovince, CreatorListAddressPicker.this._province);
                            treeNode3.set(CreatorListAddressPicker.this._fcity, CreatorListAddressPicker.this._city);
                            treeNode3.set(CreatorListAddressPicker.this._fcounty, CreatorListAddressPicker.this._county);
                            ViewHelper.updateField(CreatorListAddressPicker.this._vidx, treeNode3);
                        }
                    });
                    addressPicker.show();
                }
            });
        }
        RelativeLayout.LayoutParams layoutParams = new RelativeLayout.LayoutParams(-1, -1);
        layoutParams.leftMargin = rect.left;
        layoutParams.topMargin = rect.top;
        layoutParams.width = rect.width();
        layoutParams.height = rect.height();
        myRelativeLayout.addView(this._layout, layoutParams);
        return rect.height();
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public boolean setField(TreeNode treeNode) {
        if (this._picker == null || treeNode == null) {
            return false;
        }
        treeNode.set(this._fprovince, this._province);
        treeNode.set(this._fcity, this._city);
        treeNode.set(this._fcounty, this._county);
        return true;
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public boolean updateField(TreeNode treeNode) {
        String str = this._node.get("field");
        if (this._picker != null && treeNode.has(this._fprovince) && treeNode.has(this._fcity) && treeNode.has(this._fcounty)) {
            this._province = treeNode.get(this._fprovince);
            this._city = treeNode.get(this._fcity);
            this._county = treeNode.get(this._fcounty);
            this._picker.setText(treeNode.get(str));
        }
        return true;
    }
}
