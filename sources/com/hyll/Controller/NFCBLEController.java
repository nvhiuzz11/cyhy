package com.hyll.Controller;

import android.content.Context;
import android.graphics.Rect;
import android.graphics.drawable.ColorDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ListAdapter;
import android.widget.ListView;
import com.alipay.sdk.m.l.c;
import com.hyll.Activity.MainActivity;
import com.hyll.Cmd.CmdHelper;
import com.hyll.Utils.FileUtils;
import com.hyll.Utils.ImageLoader;
import com.hyll.Utils.ResUtil;
import com.hyll.Utils.TreeNode;
import com.hyll.Utils.UtilsApp;
import com.hyll.Utils.UtilsField;
import com.hyll.View.MyRelativeLayout;
import com.hyll.ViewCreator.IViewCreator;
import com.hyll.ViewCreator.ViewHelper;
import com.hyll.cyhy2.R;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/* loaded from: classes2.dex */
public class NFCBLEController extends ConfigController {
    private MyListAdapter _adapter;
    private List<String> _list;
    protected TreeNode _rows;
    private ListView mListView;
    public long queryTime;

    @Override // com.hyll.Controller.ConfigController
    public void refreshData(int i, TreeNode treeNode) {
    }

    public NFCBLEController(Context context) {
        super(context);
        this._rows = new TreeNode();
        this._list = new ArrayList();
        this.queryTime = 0L;
        this._context = context;
    }

    @Override // com.hyll.Controller.ConfigController
    public String getName() {
        return getClass().getSimpleName();
    }

    @Override // com.hyll.Controller.ConfigController
    public void onResize() {
        onResizeView(0);
        setBackground(c.c);
        ViewHelper.onResize(this._vid);
    }

    @Override // com.hyll.Controller.ConfigController
    public void viewDidLoad() {
        this._trans = "nfcs";
        TreeNode treeNodeNode = UtilsApp.gsTrans().node(this._trans);
        this._rows = treeNodeNode;
        treeNodeNode.clear();
        findView();
        initView();
        initFormTitleView();
        setBackground(c.c);
        ControllerHelper.regNotify(this);
        setTouchBack(this.mListView, false);
    }

    private void initView() {
        loadView(0);
        IViewCreator creator = ViewHelper.getCreator(this._vid, "listview");
        if (creator != null) {
            this.mListView = (ListView) creator.getView();
            MyListAdapter myListAdapter = new MyListAdapter(this._context);
            this._adapter = myListAdapter;
            this.mListView.setAdapter((ListAdapter) myListAdapter);
            this.mListView.setDivider(new ColorDrawable(0));
        }
    }

    public final class ViewHolder {
        public MyRelativeLayout layout;
        public int vid = -1;

        public ViewHolder() {
        }
    }

    public class MyListAdapter extends BaseAdapter {
        private LayoutInflater mInflater;

        @Override // android.widget.Adapter
        public Object getItem(int i) {
            return null;
        }

        @Override // android.widget.Adapter
        public long getItemId(int i) {
            return 0L;
        }

        public MyListAdapter(Context context) {
            this.mInflater = LayoutInflater.from(context);
        }

        @Override // android.widget.Adapter
        public int getCount() {
            if (NFCBLEController.this._list == null) {
                return 0;
            }
            return NFCBLEController.this._list.size();
        }

        @Override // android.widget.Adapter
        public View getView(int i, View view, ViewGroup viewGroup) {
            ViewHolder viewHolder;
            Rect rect = new Rect();
            if (view == null) {
                String str = NFCBLEController.this._vcfg.get("tbcell");
                if (str.isEmpty()) {
                    str = NFCBLEController.this._vcfg.get("cell_widget");
                }
                if (str.isEmpty()) {
                    return null;
                }
                TreeNode treeNodeNode = NFCBLEController.this._widget.node(str);
                viewHolder = NFCBLEController.this.new ViewHolder();
                View viewInflate = this.mInflater.inflate(R.layout.fragment_table_panel, (ViewGroup) null);
                viewHolder.layout = (MyRelativeLayout) viewInflate.findViewById(R.id.layout);
                viewHolder.layout._iw = ConfigActivity._width;
                viewHolder.layout._ih = (treeNodeNode.getInt("height") * ConfigActivity._width) / treeNodeNode.getInt("width");
                viewHolder.layout._vw = treeNodeNode.getInt("width");
                viewHolder.layout._vh = treeNodeNode.getInt("height");
                viewHolder.vid = ViewHelper.create(NFCBLEController.this._widget, treeNodeNode, viewHolder.layout, rect);
                viewInflate.setTag(viewHolder);
                String str2 = NFCBLEController.this._cfg.get("background.image");
                if (str2.equalsIgnoreCase("transparent")) {
                    viewHolder.layout.setBackgroundResource(R.drawable.transparent);
                } else if (!str2.isEmpty()) {
                    viewHolder.layout.setBackgroundResource(0);
                    if (str2.charAt(0) == '@') {
                        int draw = ResUtil.getDraw(str2);
                        if (draw > 0) {
                            viewHolder.layout.setBackgroundResource(draw);
                        }
                    } else {
                        viewHolder.layout.setBackground(ImageLoader.getDrawable(ConfigActivity.topActivity(), str2));
                    }
                }
                view = viewInflate;
            } else {
                viewHolder = (ViewHolder) view.getTag();
                if (viewHolder.vid == -1) {
                    ViewHelper.release(viewHolder.vid);
                }
            }
            TreeNode treeNodeNode2 = NFCBLEController.this._rows.node((String) NFCBLEController.this._list.get(i));
            ViewHelper.setTrans(viewHolder.vid, NFCBLEController.this._trans + FileUtils.FILE_EXTENSION_SEPARATOR + ((String) NFCBLEController.this._list.get(i)));
            ViewHelper.updateField(viewHolder.vid, treeNodeNode2);
            return view;
        }
    }

    @Override // com.hyll.Controller.ConfigController
    public void viewDidAppear() {
        NFCBLEController nFCBLEController;
        String str;
        int i;
        String str2;
        int i2;
        if (this._vcfg != null) {
            TreeNode treeNodeCurdev = UtilsField.curdev();
            long jCurrentTimeMillis = System.currentTimeMillis();
            if (treeNodeCurdev != null) {
                TreeNode treeNodeNode = treeNodeCurdev.node("nfcs");
                if (treeNodeNode.size() == 0) {
                    int i3 = 0;
                    while (true) {
                        str = "].create_date";
                        i = 5;
                        str2 = "%04X";
                        i2 = 1;
                        if (i3 >= 5) {
                            break;
                        }
                        treeNodeNode.set("[" + String.format("%04X", Integer.valueOf(i3)) + "].idx", String.format("%02X", Integer.valueOf(i3)));
                        treeNodeNode.set("[" + String.format("%04X", Integer.valueOf(i3)) + "].status", "0");
                        treeNodeNode.set("[" + String.format("%04X", Integer.valueOf(i3)) + "].nfc_name", String.format("Android %02X", Integer.valueOf(i3)));
                        treeNodeNode.set("[" + String.format("%04X", Integer.valueOf(i3)) + "].create_date", (jCurrentTimeMillis / 1000) + "");
                        i3++;
                        treeNodeCurdev = treeNodeCurdev;
                    }
                    TreeNode treeNode = treeNodeCurdev;
                    while (i < 7) {
                        StringBuilder sbAppend = new StringBuilder().append("[");
                        Object[] objArr = new Object[i2];
                        objArr[0] = Integer.valueOf(i);
                        String string = sbAppend.append(String.format(str2, objArr)).append("].idx").toString();
                        Object[] objArr2 = new Object[i2];
                        objArr2[0] = Integer.valueOf(i);
                        treeNodeNode.set(string, String.format("%02X", objArr2));
                        StringBuilder sbAppend2 = new StringBuilder().append("[");
                        Object[] objArr3 = new Object[i2];
                        objArr3[0] = Integer.valueOf(i);
                        treeNodeNode.set(sbAppend2.append(String.format(str2, objArr3)).append("].status").toString(), "0");
                        StringBuilder sbAppend3 = new StringBuilder().append("[");
                        Object[] objArr4 = new Object[i2];
                        objArr4[0] = Integer.valueOf(i);
                        String string2 = sbAppend3.append(String.format(str2, objArr4)).append("].nfc_name").toString();
                        Object[] objArr5 = new Object[i2];
                        objArr5[0] = Integer.valueOf(i);
                        treeNodeNode.set(string2, String.format("Apple %02X", objArr5));
                        treeNodeNode.set("[" + String.format(str2, Integer.valueOf(i)) + str, (jCurrentTimeMillis / 1000) + "");
                        i++;
                        i2 = 1;
                        str2 = str2;
                        str = str;
                    }
                    nFCBLEController = this;
                    treeNodeCurdev = treeNode;
                } else {
                    nFCBLEController = this;
                }
                nFCBLEController.setData(treeNodeCurdev);
                nFCBLEController._loaded = 0;
                CmdHelper.ctrlAction(nFCBLEController._widget, "actions.device.303169", nFCBLEController._vid, nFCBLEController._trans);
            }
        }
        super.viewDidAppear();
    }

    @Override // com.hyll.Controller.ConfigController
    public void viewDidDisappear() {
        super.viewDidDisappear();
    }

    @Override // com.hyll.Controller.ConfigController
    public void onNotify(TreeNode treeNode, TreeNode treeNode2) {
        int i;
        treeNode2.node("body");
        String str = treeNode2.get("sys_head.code");
        if (str.equals("303169")) {
            this._loaded = 1;
            TreeNode treeNodeCurdev = UtilsField.curdev();
            if (treeNodeCurdev != null) {
                treeNodeCurdev.node("nfcs").copy(treeNode2.node("body.nfcs"));
                setData(treeNodeCurdev);
                return;
            }
            return;
        }
        if (str.equals(this._vcfg.get("txncode"))) {
            TreeNode treeNodeCurdev2 = UtilsField.curdev();
            System.currentTimeMillis();
            if (treeNodeCurdev2 != null) {
                treeNodeCurdev2.node("nfcs").copy(treeNode2.node("body.rows"));
                setData(treeNodeCurdev2);
                return;
            }
            return;
        }
        if (str.equals(this._vcfg.get("updcode")) || str.equals(this._vcfg.get("updcode2")) || str.equals(this._vcfg.get("updcode3"))) {
            if (treeNode2.get("body.idx").isEmpty() || this._list.size() <= (i = treeNode2.getInt("body.idx"))) {
                return;
            }
            this._rows.node(this._list.get(i)).copy(treeNode2.node("body"));
            MainActivity.topActivity().runOnUiThread(new Runnable() { // from class: com.hyll.Controller.NFCBLEController.1
                @Override // java.lang.Runnable
                public void run() {
                    NFCBLEController.this._adapter.notifyDataSetChanged();
                }
            });
            return;
        }
        if (str.equals(this._vcfg.get("addcode"))) {
            return;
        }
        str.equals(this._vcfg.get("delcode"));
    }

    public void setData(TreeNode treeNode) {
        TreeNode treeNodeCurdev = UtilsField.curdev();
        this._list.clear();
        this._rows.clear();
        if (treeNodeCurdev != null) {
            this._rows.copy(treeNodeCurdev.node("nfcs"));
        }
        Iterator<String> it = this._rows.enumerator(-1).iterator();
        while (it.hasNext()) {
            this._list.add(it.next());
        }
        if (this._list.size() > 8) {
            this._list.size();
        }
        MainActivity.topActivity().runOnUiThread(new Runnable() { // from class: com.hyll.Controller.NFCBLEController.2
            @Override // java.lang.Runnable
            public void run() {
                NFCBLEController.this._adapter.notifyDataSetChanged();
            }
        });
    }
}
