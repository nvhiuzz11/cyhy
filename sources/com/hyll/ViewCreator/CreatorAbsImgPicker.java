package com.hyll.ViewCreator;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Rect;
import android.os.Handler;
import android.view.View;
import android.widget.RelativeLayout;
import com.bigkoo.pickerview.OptionsPickerView;
import com.hyll.Cmd.CmdHelper;
import com.hyll.Cmd.IAction;
import com.hyll.Controller.ConfigActivity;
import com.hyll.Formatter.FormatterHelper;
import com.hyll.Utils.DensityUtil;
import com.hyll.Utils.Lang;
import com.hyll.Utils.TreeNode;
import com.hyll.Utils.UtilsField;
import com.hyll.View.LImageView;
import com.hyll.View.MyRelativeLayout;
import com.hyll.export.UtilsVar;
import com.tencent.connect.common.Constants;
import java.net.URL;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/* loaded from: classes2.dex */
public class CreatorAbsImgPicker extends IViewCreator {
    TreeNode _act;
    String _fld;
    int _idx;
    int _max;
    int _min;
    ArrayList<ArrayList<String>> _opts2;
    ArrayList<ArrayList<ArrayList<String>>> _opts3;
    OptionsPickerView _poView;
    String _sbg;
    String _simg;
    LImageView _view;
    Map<String, String> _mkey = new TreeMap();
    Map<String, String> _mval = new TreeMap();
    Map<String, TreeNode> _mvals = new TreeMap();
    List<String> _opts = new ArrayList();
    int _size1 = 0;
    int _size2 = 0;
    int _size3 = 0;
    String _key = "";
    String _val = "";
    String _val2 = "";
    String _dkey = "";
    String _dval = "";
    String _path = "";
    int _selidx = 0;

    @Override // com.hyll.ViewCreator.IViewCreator
    public String getLabel() {
        return null;
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public boolean verify() {
        return false;
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public void onResize() {
        initSize();
        RelativeLayout.LayoutParams layoutParams = new RelativeLayout.LayoutParams(-1, -1);
        layoutParams.leftMargin = (int) this.il;
        layoutParams.topMargin = (int) this.it;
        layoutParams.width = (int) this.iw;
        layoutParams.height = (int) this.ih;
        this._view.setLayoutParams(layoutParams);
    }

    public class LoadImage extends Thread {
        public static final int ERROR = 404;
        public static final int SUCCESS = 200;
        private Handler handler;
        private String httpUrl;
        private int mWhat;
        private String result = "";

        public LoadImage(String str) {
            this.httpUrl = str;
        }

        @Override // java.lang.Thread, java.lang.Runnable
        public void run() {
            try {
                final Bitmap bitmapDecodeStream = BitmapFactory.decodeStream(new URL(this.httpUrl).openStream());
                ConfigActivity.topActivity().runOnUiThread(new Runnable() { // from class: com.hyll.ViewCreator.CreatorAbsImgPicker.LoadImage.1
                    @Override // java.lang.Runnable
                    public void run() {
                        CreatorAbsImgPicker.this._view.setImageBitmap(bitmapDecodeStream);
                    }
                });
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public int create(int i, MyRelativeLayout myRelativeLayout, TreeNode treeNode, Rect rect, float f) {
        super.create(i, myRelativeLayout, treeNode, rect, f);
        LImageView lImageView = new LImageView(myRelativeLayout.getContext());
        this._view = lImageView;
        this._gv = lImageView;
        this._vidx = i;
        this._prect = new Rect(rect);
        this._node = treeNode;
        this._parent = myRelativeLayout;
        initSize();
        this._idx = i;
        this._act = this._node.node("actions");
        this._delay = this._node.getInt("delay");
        RelativeLayout.LayoutParams layoutParams = new RelativeLayout.LayoutParams(-1, -1);
        layoutParams.leftMargin = (int) this.il;
        layoutParams.topMargin = (int) this.it;
        layoutParams.width = (int) this.iw;
        layoutParams.height = (int) this.ih;
        String str = treeNode.get("visibile.default");
        this._simg = str;
        if (!str.equals("1")) {
            this._view.setVisibility(8);
        }
        this._sbg = treeNode.get("image.flush");
        String str2 = treeNode.get("image.default");
        this._simg = str2;
        if (!str2.isEmpty()) {
            this._view.setImage(this._simg);
        } else if (this._node.has("style.layer")) {
            this._view.setBackground(DensityUtil.getLayer(this._node.node("style.layer")));
        } else if (this._node.has("field")) {
            this._fld = this._node.get("field");
        }
        if (this._node.has("style.alhpa")) {
            this._view.setAlpha(this._node.getFloat("style.alpha"));
        }
        if (this._node.getFloat("alpha") >= 0.1d) {
            this._view.setAlpha(this._node.getFloat("alpha"));
        }
        this._poView = new OptionsPickerView.Builder(myRelativeLayout.getContext(), new OptionsPickerView.OnOptionsSelectListener() { // from class: com.hyll.ViewCreator.CreatorAbsImgPicker.1
            @Override // com.bigkoo.pickerview.OptionsPickerView.OnOptionsSelectListener
            public void onOptionsSelect(int i2, int i3, int i4, View view) {
                CreatorAbsImgPicker creatorAbsImgPicker = CreatorAbsImgPicker.this;
                creatorAbsImgPicker._val = creatorAbsImgPicker._mkey.get(CreatorAbsImgPicker.this._opts.get(i2));
                if (CreatorAbsImgPicker.this._node.has("initsave") && !CreatorAbsImgPicker.this._node.get("initsave").isEmpty()) {
                    UtilsVar.setString("field." + CreatorAbsImgPicker.this._node.get("initsave"), CreatorAbsImgPicker.this._val);
                }
                if (CreatorAbsImgPicker.this._node.has("action")) {
                    CreatorAbsImgPicker.this._selidx = i2;
                    CmdHelper.viewAction(CreatorAbsImgPicker.this._vidx, CreatorAbsImgPicker.this._widget, CreatorAbsImgPicker.this._node, new IAction.Delegate() { // from class: com.hyll.ViewCreator.CreatorAbsImgPicker.1.1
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
                            CreatorAbsImgPicker.this._val = CreatorAbsImgPicker.this._mkey.get(CreatorAbsImgPicker.this._opts.get(CreatorAbsImgPicker.this._selidx));
                            if (ViewHelper.hasBind(CreatorAbsImgPicker.this._node)) {
                                ViewHelper.setBind(CreatorAbsImgPicker.this._vidx, CreatorAbsImgPicker.this._node, CreatorAbsImgPicker.this._val);
                            }
                        }
                    }, CreatorAbsImgPicker.this._trans);
                    return;
                }
                CreatorAbsImgPicker creatorAbsImgPicker2 = CreatorAbsImgPicker.this;
                creatorAbsImgPicker2._val = creatorAbsImgPicker2._mkey.get(CreatorAbsImgPicker.this._opts.get(i2));
                if (ViewHelper.hasBind(CreatorAbsImgPicker.this._node)) {
                    ViewHelper.setBind(CreatorAbsImgPicker.this._vidx, CreatorAbsImgPicker.this._node, CreatorAbsImgPicker.this._val);
                }
            }
        }).setLabels(Lang.get(treeNode, "label1"), Lang.get(treeNode, "label2"), Lang.get(treeNode, "label3")).setTitleText(Lang.get(treeNode, "label")).build();
        TreeNode treeNodeNode = this._node.node("option");
        Iterator<String> it = treeNodeNode.enumerator(-14).iterator();
        String str3 = this._node.get("defval");
        this._val = str3;
        this._dval = str3;
        String str4 = Lang.get(this._node, "defkey");
        this._key = str4;
        this._dkey = str4;
        while (it.hasNext()) {
            TreeNode treeNodeNode2 = treeNodeNode.node(it.next());
            if (treeNodeNode2.get(Constants.PARAM_PLATFORM).isEmpty() || treeNodeNode2.get(Constants.PARAM_PLATFORM).contains("ads")) {
                this._opts.add(Lang.get(treeNodeNode2, "key"));
                this._mkey.put(Lang.get(treeNodeNode2, "key"), treeNodeNode2.get("val"));
                this._mval.put(treeNodeNode2.get("val"), Lang.get(treeNodeNode2, "key"));
                if (this._val.isEmpty()) {
                    String str5 = treeNodeNode2.get("val");
                    this._val = str5;
                    this._dval = str5;
                    String str6 = Lang.get(treeNodeNode2, "key");
                    this._key = str6;
                    this._dkey = str6;
                }
            }
        }
        this._size1 = this._opts.size();
        if (this._node.has("option2")) {
            this._opts2 = new ArrayList<>();
            TreeNode treeNodeNode3 = this._node.node("option2");
            Iterator<String> it2 = treeNodeNode3.enumerator(-14).iterator();
            ArrayList<String> arrayList = new ArrayList<>();
            while (it2.hasNext()) {
                arrayList.add(Lang.get(treeNodeNode3.node(it2.next()), "key"));
            }
            this._size2 = arrayList.size();
            for (String str7 : this._opts) {
                this._opts2.add(arrayList);
            }
        }
        if (this._node.has("option3")) {
            this._opts3 = new ArrayList<>();
            TreeNode treeNodeNode4 = this._node.node("option3");
            Iterator<String> it3 = treeNodeNode4.enumerator(-14).iterator();
            ArrayList<String> arrayList2 = new ArrayList<>();
            while (it3.hasNext()) {
                arrayList2.add(Lang.get(treeNodeNode4.node(it3.next()), "key"));
            }
            this._size3 = arrayList2.size();
            for (String str8 : this._opts) {
                Iterator<String> it4 = this._opts2.iterator().next().iterator();
                ArrayList<ArrayList<String>> arrayList3 = new ArrayList<>();
                while (it4.hasNext()) {
                    it4.next();
                    arrayList3.add(arrayList2);
                }
                this._opts3.add(arrayList3);
            }
        }
        this._poView.setPicker(this._opts, this._opts2, this._opts3);
        if (!this._opts.isEmpty()) {
            this._val = this._mkey.get(this._opts.get(0));
        }
        this._view.setOnClickListener(new View.OnClickListener() { // from class: com.hyll.ViewCreator.CreatorAbsImgPicker.2
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                int size = CreatorAbsImgPicker.this._opts.size();
                TreeNode treeNodeCurdev = UtilsField.curdev();
                if (CreatorAbsImgPicker.this._val.isEmpty() && treeNodeCurdev != null) {
                    CreatorAbsImgPicker creatorAbsImgPicker = CreatorAbsImgPicker.this;
                    creatorAbsImgPicker._val = FormatterHelper.get(creatorAbsImgPicker._node, treeNodeCurdev);
                }
                Iterator<String> it5 = CreatorAbsImgPicker.this._mval.keySet().iterator();
                int i2 = 0;
                while (it5.hasNext() && !it5.next().equals(CreatorAbsImgPicker.this._val)) {
                    i2++;
                }
                CreatorAbsImgPicker.this._poView.setSelectOptions(i2 < size ? i2 : 0);
                CreatorAbsImgPicker.this._poView.show();
            }
        });
        myRelativeLayout.addView(this._view, layoutParams);
        if (treeNode.get("hasspace").equals("1")) {
            return (int) this.ih;
        }
        return 0;
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public boolean setField(TreeNode treeNode) {
        String str = this._node.get("field");
        if (str.isEmpty()) {
            return true;
        }
        treeNode.set(str, this._val);
        return true;
    }

    /* JADX WARN: Removed duplicated region for block: B:73:0x01b0 A[RETURN] */
    /* JADX WARN: Removed duplicated region for block: B:74:0x01b1  */
    @Override // com.hyll.ViewCreator.IViewCreator
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public boolean updateField(com.hyll.Utils.TreeNode r12) {
        /*
            Method dump skipped, instructions count: 597
            To view this dump change 'Code comments level' option to 'DEBUG'
        */
        throw new UnsupportedOperationException("Method not decompiled: com.hyll.ViewCreator.CreatorAbsImgPicker.updateField(com.hyll.Utils.TreeNode):boolean");
    }
}
