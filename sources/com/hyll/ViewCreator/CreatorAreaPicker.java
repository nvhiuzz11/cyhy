package com.hyll.ViewCreator;

import android.graphics.Rect;
import android.view.View;
import android.widget.RelativeLayout;
import android.widget.TextView;
import com.bigkoo.pickerview.OptionsPickerView;
import com.hyll.Cmd.CmdHelper;
import com.hyll.Cmd.IAction;
import com.hyll.Utils.FileUtils;
import com.hyll.Utils.Lang;
import com.hyll.Utils.TreeNode;
import com.hyll.View.AutoFitTextView;
import com.hyll.View.MyRelativeLayout;
import com.hyll.export.UtilsVar;
import com.kyleduo.switchbutton.SwitchButton;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/* loaded from: classes2.dex */
public class CreatorAreaPicker extends IViewCreator {
    AutoFitTextView _label;
    RelativeLayout _layout;
    String _mode;
    ArrayList<ArrayList<ArrayList<String>>> _opts3;
    TextView _picker;
    OptionsPickerView _poView;
    SwitchButton _switch;
    int _task_time;
    TreeNode ptree;
    String _lastval = null;
    List<String> _opts = new ArrayList();
    ArrayList<ArrayList<String>> _opts2 = new ArrayList<>();
    int _size1 = 0;
    int _size2 = 0;
    int _size3 = 0;
    String _val = "";
    String _val2 = "";
    String _val3 = "";
    int _selidx = 0;
    IAction.Delegate delegate = new IAction.Delegate() { // from class: com.hyll.ViewCreator.CreatorAreaPicker.1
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
    public void changeLang(TreeNode treeNode) {
        this._label.setText(Lang.get(this._node, "label"));
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public int create(int i, MyRelativeLayout myRelativeLayout, TreeNode treeNode, Rect rect, float f) {
        new TreeNode();
        this._vidx = i;
        this._trans = myRelativeLayout.trans();
        this._prect = new Rect(rect);
        this._node = treeNode;
        this._parent = myRelativeLayout;
        initSizeFlat();
        this._label = new AutoFitTextView(myRelativeLayout.getContext());
        this._layout = new RelativeLayout(myRelativeLayout.getContext());
        this._picker = new TextView(myRelativeLayout.getContext());
        styleLabel(this._label);
        styleFieldLabel(this._picker);
        styleListBackground(this._layout, rect);
        styleSeparator(this._layout, rect);
        addListIcon(this._layout, rect);
        setListLabelLayoutParams(this._layout, this._label, rect, f);
        setListTextLayoutParams(this._layout, this._picker, rect, f);
        this._label.setText(Lang.get(treeNode, "label"));
        this._label.setSingleLine();
        this._poView = new OptionsPickerView.Builder(myRelativeLayout.getContext(), new OptionsPickerView.OnOptionsSelectListener() { // from class: com.hyll.ViewCreator.CreatorAreaPicker.2
            @Override // com.bigkoo.pickerview.OptionsPickerView.OnOptionsSelectListener
            public void onOptionsSelect(int i2, int i3, int i4, View view) {
                CreatorAreaPicker creatorAreaPicker = CreatorAreaPicker.this;
                creatorAreaPicker._val = creatorAreaPicker._opts.get(i2);
                CreatorAreaPicker.this._val2 = "";
                CreatorAreaPicker.this._val3 = "";
                if (CreatorAreaPicker.this._mode.equals("2")) {
                    if (CreatorAreaPicker.this._opts2 != null && CreatorAreaPicker.this._opts2.size() > 0) {
                        CreatorAreaPicker creatorAreaPicker2 = CreatorAreaPicker.this;
                        creatorAreaPicker2._val2 = creatorAreaPicker2._opts2.get(i2).get(i3);
                    } else {
                        CreatorAreaPicker.this._val2 = "";
                    }
                } else if (CreatorAreaPicker.this._mode.equals("3")) {
                    if (CreatorAreaPicker.this._opts2 != null && CreatorAreaPicker.this._opts2.size() > 0) {
                        CreatorAreaPicker creatorAreaPicker3 = CreatorAreaPicker.this;
                        creatorAreaPicker3._val2 = creatorAreaPicker3._opts2.get(i2).get(i3);
                    } else {
                        CreatorAreaPicker.this._val2 = "";
                    }
                    if (CreatorAreaPicker.this._opts3 != null && CreatorAreaPicker.this._opts3.size() > 0) {
                        CreatorAreaPicker creatorAreaPicker4 = CreatorAreaPicker.this;
                        creatorAreaPicker4._val3 = creatorAreaPicker4._opts3.get(i2).get(i3).get(i4);
                    } else {
                        CreatorAreaPicker.this._val3 = "";
                    }
                }
                if (CreatorAreaPicker.this._node.has("action")) {
                    CreatorAreaPicker.this._selidx = i2;
                    CmdHelper.viewAction(CreatorAreaPicker.this._vidx, CreatorAreaPicker.this._widget, CreatorAreaPicker.this._node, new IAction.Delegate() { // from class: com.hyll.ViewCreator.CreatorAreaPicker.2.1
                        @Override // com.hyll.Cmd.IAction.Delegate
                        public void beginExecute(int i5, TreeNode treeNode2) {
                        }

                        @Override // com.hyll.Cmd.IAction.Delegate
                        public void endExecute(int i5, TreeNode treeNode2) {
                        }

                        @Override // com.hyll.Cmd.IAction.Delegate
                        public void exceptinExecute(int i5, TreeNode treeNode2) {
                        }

                        @Override // com.hyll.Cmd.IAction.Delegate
                        public void finishExecute(int i5, TreeNode treeNode2) {
                            CreatorAreaPicker.this._picker.setText(CreatorAreaPicker.this._opts.get(CreatorAreaPicker.this._selidx));
                            CreatorAreaPicker.this._val = CreatorAreaPicker.this._opts.get(CreatorAreaPicker.this._selidx);
                            if (ViewHelper.hasBind(CreatorAreaPicker.this._node)) {
                                ViewHelper.setBind(CreatorAreaPicker.this._vidx, CreatorAreaPicker.this._node, CreatorAreaPicker.this._val);
                            }
                            if (CreatorAreaPicker.this._node.getInt("notifyupdate") > 0) {
                                TreeNode treeNode3 = new TreeNode();
                                treeNode3.set(CreatorAreaPicker.this._node.get("field"), CreatorAreaPicker.this._val);
                                ViewHelper.updateField(CreatorAreaPicker.this._vidx, treeNode3);
                            }
                        }
                    }, CreatorAreaPicker.this._trans);
                    return;
                }
                CreatorAreaPicker.this._picker.setText(CreatorAreaPicker.this._val + CreatorAreaPicker.this._val2 + CreatorAreaPicker.this._val3);
                if (CreatorAreaPicker.this._node.getInt("notifyupdate") > 0) {
                    TreeNode treeNode2 = new TreeNode();
                    treeNode2.set(CreatorAreaPicker.this._node.get("field"), CreatorAreaPicker.this._val);
                    ViewHelper.updateField(CreatorAreaPicker.this._vidx, treeNode2);
                }
            }
        }).setLabels(Lang.get(treeNode, "label1"), Lang.get(treeNode, "label2"), Lang.get(treeNode, "label3")).build();
        TreeNode treeNodeNode = Lang.node("lang.city");
        for (String str : treeNodeNode.enumerator(-1)) {
            ArrayList<String> arrayList = new ArrayList<>();
            this._opts.add(str);
            Iterator<String> it = treeNodeNode.node(str).enumerator(-1).iterator();
            while (it.hasNext()) {
                arrayList.add(it.next());
            }
            this._opts2.add(arrayList);
        }
        this._poView.setPicker(this._opts, this._opts2, this._opts3);
        if (!this._opts.isEmpty()) {
            this._picker.setText(this._opts.get(0));
            this._val = this._opts.get(0);
        }
        this._layout.setClickable(true);
        this._picker.setPadding(5, 0, 0, 0);
        this._picker.setOnClickListener(new View.OnClickListener() { // from class: com.hyll.ViewCreator.CreatorAreaPicker.3
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                TreeNode treeNode2 = new TreeNode();
                ViewHelper.setField(CreatorAreaPicker.this._vidx, treeNode2);
                CreatorAreaPicker.this._mode = treeNode2.get("area_mode");
                if (CreatorAreaPicker.this._mode.equals("1")) {
                    CreatorAreaPicker.this._poView.setPicker(CreatorAreaPicker.this._opts, null, null);
                } else {
                    CreatorAreaPicker.this._poView.setPicker(CreatorAreaPicker.this._opts, CreatorAreaPicker.this._opts2, null);
                }
                CreatorAreaPicker.this._poView.show();
            }
        });
        this._layout.setOnClickListener(new View.OnClickListener() { // from class: com.hyll.ViewCreator.CreatorAreaPicker.4
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                TreeNode treeNode2 = new TreeNode();
                ViewHelper.setField(CreatorAreaPicker.this._vidx, treeNode2);
                CreatorAreaPicker.this._mode = treeNode2.get("area_mode");
                if (CreatorAreaPicker.this._mode.equals("1")) {
                    CreatorAreaPicker.this._poView.setPicker(CreatorAreaPicker.this._opts, null, null);
                } else {
                    CreatorAreaPicker.this._poView.setPicker(CreatorAreaPicker.this._opts, CreatorAreaPicker.this._opts2, null);
                }
                CreatorAreaPicker.this._poView.show();
            }
        });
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
        String str;
        String str2 = this._node.get("field");
        if (!this._node.get("initsave").isEmpty()) {
            UtilsVar.setString("field." + this._node.get("initsave"), this._val);
        }
        if (this._picker == null || treeNode == null || str2.isEmpty()) {
            return false;
        }
        if (!treeNode.get("area_mode").isEmpty()) {
            this._mode = treeNode.get("area_mode");
        }
        if (this._mode.equals("2")) {
            str = Lang.get("lang.city." + this._val + FileUtils.FILE_EXTENSION_SEPARATOR + this._val2);
        } else {
            str = Lang.get("lang.province." + this._val);
        }
        treeNode.set(str2, str);
        return true;
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public void saveField() {
        if (ViewHelper.hasBind(this._node)) {
            ViewHelper.setBind(this._vidx, this._node, this._val);
        }
        if (this._node.get("initsave").isEmpty()) {
            return;
        }
        UtilsVar.setString("field." + this._node.get("initsave"), this._val);
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public boolean updateField(TreeNode treeNode) {
        String str = this._node.get("field");
        if (this._picker != null) {
            str.isEmpty();
        }
        return true;
    }
}
