package com.hyll.Controller;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.Rect;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import com.hyll.Activity.MainActivity;
import com.hyll.Cmd.CmdHelper;
import com.hyll.Utils.DateTime;
import com.hyll.Utils.DensityUtil;
import com.hyll.Utils.ImageLoader;
import com.hyll.Utils.Lang;
import com.hyll.Utils.MyApplication;
import com.hyll.Utils.ScreenUtil;
import com.hyll.Utils.TreeNode;
import com.hyll.Utils.UtilsField;
import com.hyll.View.TitleBarView;
import com.hyll.cyhy2.R;
import com.hyll.export.UtilsVar;
import java.util.ArrayList;
import java.util.List;

/* loaded from: classes2.dex */
public class VeclListController extends ConfigController {
    public static OnVeclChange mChange;
    protected MyAdapter _adapter;
    protected Button _all;
    private MyApplication _app;
    private View _baseView;
    protected Context _context;
    protected Button _cur;
    protected Button _idle;
    protected ImageView _img;
    private List<String> _lidl;
    private List<String> _list;
    protected ListView _listView;
    private List<String> _lofl;
    private List<String> _lonl;
    private List<String> _lqry;
    int _nall;
    int _nidl;
    int _nofl;
    int _nonl;
    protected Button _ofl;
    protected Button _onl;
    protected Button _qbtn;
    protected EditText _query;
    private TreeNode _rows;
    private RelativeLayout mBg;

    public interface OnVeclChange {
        void onChange();
    }

    public VeclListController(Context context) {
        super(context);
        this._rows = null;
        this._list = new ArrayList();
        this._lonl = new ArrayList();
        this._lofl = new ArrayList();
        this._lidl = new ArrayList();
        this._lqry = new ArrayList();
        this._context = context;
    }

    @Override // com.hyll.Controller.ConfigController
    public String getName() {
        return getClass().getSimpleName();
    }

    @Override // com.hyll.Controller.ConfigController
    public void viewDidLoad() {
        findView();
        checkView();
        showList();
        this._listView.startAnimation(ConfigActivity.getPopDownAnimation());
    }

    @Override // com.hyll.Controller.ConfigController
    protected void findView() {
        View viewInflate = ConfigActivity.topActivity().getLayoutInflater().inflate(R.layout.fragment_vecl_list, (ViewGroup) null);
        this._baseView = viewInflate;
        this._titleView = (TitleBarView) viewInflate.findViewById(R.id.title_bar);
        this._listView = (ListView) this._baseView.findViewById(R.id.vecl_list);
        this._query = (EditText) this._baseView.findViewById(R.id.text);
        this._img = (ImageView) this._baseView.findViewById(R.id.image);
        this._qbtn = (Button) this._baseView.findViewById(R.id.query);
        this._all = (Button) this._baseView.findViewById(R.id.all);
        this._onl = (Button) this._baseView.findViewById(R.id.onl);
        this._ofl = (Button) this._baseView.findViewById(R.id.ofl);
        this._idle = (Button) this._baseView.findViewById(R.id.idle);
        this.mBg = (RelativeLayout) this._baseView.findViewById(R.id.vecl_list_lay);
        this._listView.setAlpha(0.8f);
        if (UtilsField.bleMode()) {
            ((LinearLayout) this._baseView.findViewById(R.id.calc)).setVisibility(8);
        }
        this._listView.setOnItemClickListener(new AdapterView.OnItemClickListener() { // from class: com.hyll.Controller.VeclListController.1
            @Override // android.widget.AdapterView.OnItemClickListener
            public void onItemClick(AdapterView<?> adapterView, View view, int i, long j) throws Resources.NotFoundException {
                ConfigActivity.topActivity().removeWidget();
                TreeNode treeNodeNode = VeclListController.this._rows.node((String) VeclListController.this._list.get(i));
                TreeNode treeNodeCurdev = UtilsField.curdev();
                if (treeNodeCurdev == null || !UtilsField.getDevType(treeNodeCurdev).startsWith("ASD")) {
                    UtilsField.updateSelDev(treeNodeNode);
                    UtilsVar.setLong("203100_get", System.currentTimeMillis() / 1000);
                    MainActivity._mainAct.reshowMain();
                }
            }
        });
        this._img.setBackground(ImageLoader.getDrawable(MyApplication.getInstance(), "images/search.png"));
        this._query.setPadding(DensityUtil.dip2px(getContext(), 36.0f), 0, 0, 0);
        this._qbtn.setText(Lang.get("lang.common.keys.finish"));
        this._query.setHint(Lang.get("lang.device.info.qryhint"));
        Button button = this._all;
        this._cur = button;
        button.setTextColor(getResources().getColor(R.color.white));
        this._cur.setBackgroundColor(getResources().getColor(R.color.hp_blue));
        this._query.setOnFocusChangeListener(new View.OnFocusChangeListener() { // from class: com.hyll.Controller.VeclListController.2
            @Override // android.view.View.OnFocusChangeListener
            public void onFocusChange(View view, boolean z) {
                if (z) {
                    VeclListController.this._query.setText("");
                }
            }
        });
        this._query.addTextChangedListener(new TextWatcher() { // from class: com.hyll.Controller.VeclListController.3
            @Override // android.text.TextWatcher
            public void afterTextChanged(Editable editable) {
            }

            @Override // android.text.TextWatcher
            public void beforeTextChanged(CharSequence charSequence, int i, int i2, int i3) {
            }

            @Override // android.text.TextWatcher
            public void onTextChanged(CharSequence charSequence, int i, int i2, int i3) {
                if (charSequence.toString().length() > 0) {
                    VeclListController.this.initQuery(charSequence.toString());
                }
                VeclListController.this.updateData();
            }
        });
        this._all.setOnClickListener(new View.OnClickListener() { // from class: com.hyll.Controller.VeclListController.4
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                VeclListController.this._cur.setPressed(false);
                VeclListController.this._cur.setTextColor(VeclListController.this.getResources().getColor(R.color.hp_blue));
                VeclListController.this._cur.setBackgroundResource(R.drawable.relative_layout_tab_selector);
                VeclListController veclListController = VeclListController.this;
                veclListController._cur = veclListController._all;
                VeclListController.this._cur.setPressed(true);
                VeclListController.this._cur.setTextColor(VeclListController.this.getResources().getColor(R.color.white));
                VeclListController.this._cur.setBackgroundColor(VeclListController.this.getResources().getColor(R.color.hp_blue));
                VeclListController.this.updateData();
            }
        });
        this._onl.setOnClickListener(new View.OnClickListener() { // from class: com.hyll.Controller.VeclListController.5
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                VeclListController.this._cur.setPressed(false);
                VeclListController.this._cur.setTextColor(VeclListController.this.getResources().getColor(R.color.hp_blue));
                VeclListController.this._cur.setBackgroundResource(R.drawable.relative_layout_tab_selector);
                VeclListController veclListController = VeclListController.this;
                veclListController._cur = veclListController._onl;
                VeclListController.this._cur.setPressed(true);
                VeclListController.this._cur.setTextColor(VeclListController.this.getResources().getColor(R.color.white));
                VeclListController.this._cur.setBackgroundColor(VeclListController.this.getResources().getColor(R.color.hp_blue));
                VeclListController.this.updateData();
            }
        });
        this._ofl.setOnClickListener(new View.OnClickListener() { // from class: com.hyll.Controller.VeclListController.6
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                VeclListController.this._cur.setPressed(false);
                VeclListController.this._cur.setTextColor(VeclListController.this.getResources().getColor(R.color.hp_blue));
                VeclListController.this._cur.setBackgroundResource(R.drawable.relative_layout_tab_selector);
                VeclListController veclListController = VeclListController.this;
                veclListController._cur = veclListController._ofl;
                VeclListController.this._cur.setPressed(true);
                VeclListController.this._cur.setTextColor(VeclListController.this.getResources().getColor(R.color.white));
                VeclListController.this._cur.setBackgroundColor(VeclListController.this.getResources().getColor(R.color.hp_blue));
                VeclListController.this.updateData();
            }
        });
        this._idle.setOnClickListener(new View.OnClickListener() { // from class: com.hyll.Controller.VeclListController.7
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                VeclListController.this._cur.setPressed(false);
                VeclListController.this._cur.setTextColor(VeclListController.this.getResources().getColor(R.color.hp_blue));
                VeclListController.this._cur.setBackgroundResource(R.drawable.relative_layout_tab_selector);
                VeclListController veclListController = VeclListController.this;
                veclListController._cur = veclListController._idle;
                VeclListController.this._cur.setPressed(true);
                VeclListController.this._cur.setTextColor(VeclListController.this.getResources().getColor(R.color.white));
                VeclListController.this._cur.setBackgroundColor(VeclListController.this.getResources().getColor(R.color.hp_blue));
                VeclListController.this.updateData();
            }
        });
        this._qbtn.setOnTouchListener(new View.OnTouchListener() { // from class: com.hyll.Controller.VeclListController.8
            @Override // android.view.View.OnTouchListener
            public boolean onTouch(View view, MotionEvent motionEvent) throws Resources.NotFoundException {
                ConfigActivity.topActivity().removeWidget();
                return false;
            }
        });
        RelativeLayout.LayoutParams layoutParams = new RelativeLayout.LayoutParams(-1, -1);
        layoutParams.leftMargin = 0;
        layoutParams.topMargin = ConfigActivity._sttop;
        layoutParams.width = ConfigActivity._width;
        if (ConfigActivity.topActivity() == ConfigActivity._mainAct) {
            layoutParams.height = (int) (ConfigActivity.appheight() - UtilsField.mainTabHeight(this._context, null));
        } else {
            layoutParams.height = ConfigActivity.appheight();
        }
        addView(this._baseView, layoutParams);
    }

    public void showList() {
        this._list.clear();
        this.mBg.setVisibility(0);
        initList();
        updateData();
    }

    protected void checkView() {
        int iDip2px;
        Rect rect = new Rect();
        int dimension = (int) getResources().getDimension(R.dimen.fragment_title_head);
        if (this._context == null) {
            Log.i("lzhTrackFragment", "null");
            return;
        }
        if (this._cfg != null && this._vid == -1) {
            if (this._vcfg.has("titlebar.layout.height") && (iDip2px = DensityUtil.dip2px(getContext(), this._vcfg.getInt("titlebar.layout.height"))) > dimension) {
                dimension = iDip2px;
            }
            RelativeLayout.LayoutParams layoutParams = new RelativeLayout.LayoutParams(-1, -1);
            if (ScreenUtil.showFullScreen()) {
                layoutParams.leftMargin = 0;
                layoutParams.topMargin = 0;
                layoutParams.width = ConfigActivity._width;
                layoutParams.height = ConfigActivity._sttop + dimension;
            } else {
                layoutParams.leftMargin = 0;
                layoutParams.topMargin = 0;
                layoutParams.width = ConfigActivity._width;
                layoutParams.height = dimension;
            }
            this._titleView.setLayoutParams(layoutParams);
            rect.left = 0;
            rect.top = 0;
            rect.right = ConfigActivity._width;
            rect.bottom = dimension;
            this._titleView.initView(rect);
        }
    }

    public void initQuery(String str) {
        this._lqry.clear();
        for (String str2 : this._rows.enumerator(-1)) {
            TreeNode treeNodeNode = this._rows.node(str2);
            if (UtilsField.getTName(treeNodeNode).indexOf(str) >= 0) {
                this._lqry.add(str2);
            } else if (UtilsField.getTid(treeNodeNode).indexOf(str) >= 0) {
                this._lqry.add(str2);
            }
        }
    }

    public void initList() {
        TreeNode treeNodeDevices = UtilsField.devices();
        this._rows = treeNodeDevices;
        for (String str : treeNodeDevices.enumerator(-1)) {
            TreeNode treeNodeNode = this._rows.node(str);
            this._list.add(str);
            this._nall++;
            int i = treeNodeNode.getInt("lloc.devst");
            if (i == 0) {
                this._nofl++;
                this._lofl.add(str);
            } else if (i == 1 || i == 2) {
                this._lonl.add(str);
                this._nonl++;
            } else {
                this._lidl.add(str);
                this._nidl++;
            }
        }
        this._all.setText(Lang.get("lang.device.dict.devst.all") + "(" + this._nall + ")");
        this._onl.setText(Lang.get("lang.device.dict.devst.onl") + "(" + this._nonl + ")");
        this._ofl.setText(Lang.get("lang.device.dict.devst.ofl") + "(" + this._nofl + ")");
        this._idle.setText(Lang.get("lang.device.dict.devst.idl") + "(" + this._nidl + ")");
    }

    public void updateData() {
        if (this._adapter == null) {
            MyAdapter myAdapter = new MyAdapter(this._context);
            this._adapter = myAdapter;
            this._listView.setAdapter((ListAdapter) myAdapter);
        }
        MainActivity.runUiThread(new Runnable() { // from class: com.hyll.Controller.VeclListController.9
            @Override // java.lang.Runnable
            public void run() {
                VeclListController.this._adapter.notifyDataSetChanged();
            }
        });
    }

    public class MyAdapter extends BaseAdapter {
        private LayoutInflater mInflater;

        @Override // android.widget.Adapter
        public Object getItem(int i) {
            return null;
        }

        @Override // android.widget.Adapter
        public long getItemId(int i) {
            return 0L;
        }

        public MyAdapter(Context context) {
            this.mInflater = LayoutInflater.from(context);
        }

        @Override // android.widget.Adapter
        public int getCount() {
            if (!VeclListController.this._query.getText().toString().isEmpty()) {
                return VeclListController.this._lqry.size();
            }
            if (VeclListController.this._cur == VeclListController.this._all) {
                return VeclListController.this._list.size();
            }
            if (VeclListController.this._cur == VeclListController.this._onl) {
                return VeclListController.this._lonl.size();
            }
            if (VeclListController.this._cur == VeclListController.this._ofl) {
                return VeclListController.this._lofl.size();
            }
            return VeclListController.this._cur == VeclListController.this._idle ? VeclListController.this._lidl.size() : VeclListController.this._list.size();
        }

        @Override // android.widget.Adapter
        public View getView(int i, View view, ViewGroup viewGroup) {
            return VeclListController.this.getListView(i, view, viewGroup, this.mInflater);
        }
    }

    public final class ViewHolder {
        public ImageView icon;
        public TextView info1;
        public TextView info2;
        public RelativeLayout layout;
        public TextView st;
        public TextView st2;

        public ViewHolder() {
        }
    }

    public View getListView(int i, View view, ViewGroup viewGroup, LayoutInflater layoutInflater) {
        View viewInflate;
        ViewHolder viewHolder;
        TreeNode treeNodeNode;
        if (view == null) {
            viewHolder = new ViewHolder();
            viewInflate = layoutInflater.inflate(R.layout.fragment_vecl_list_item, (ViewGroup) null);
            viewHolder.icon = (ImageView) viewInflate.findViewById(R.id.image);
            viewHolder.layout = (RelativeLayout) viewInflate.findViewById(R.id.layout);
            viewHolder.info1 = (TextView) viewInflate.findViewById(R.id.info1);
            viewHolder.info2 = (TextView) viewInflate.findViewById(R.id.info2);
            viewHolder.st = (TextView) viewInflate.findViewById(R.id.st1);
            viewHolder.st2 = (TextView) viewInflate.findViewById(R.id.st2);
            viewInflate.setTag(viewHolder);
        } else {
            viewInflate = view;
            viewHolder = (ViewHolder) view.getTag();
        }
        if (!this._query.getText().toString().isEmpty()) {
            treeNodeNode = this._rows.node(this._lqry.get(i));
        } else {
            Button button = this._cur;
            if (button == this._all) {
                treeNodeNode = this._rows.node(this._list.get(i));
            } else if (button == this._onl) {
                treeNodeNode = this._rows.node(this._lonl.get(i));
            } else if (button == this._ofl) {
                treeNodeNode = this._rows.node(this._lofl.get(i));
            } else if (button == this._idle) {
                treeNodeNode = this._rows.node(this._lidl.get(i));
            } else {
                treeNodeNode = this._rows.node(this._list.get(i));
            }
        }
        viewHolder.layout.setOnClickListener(new MyOnClickListener(i));
        viewHolder.icon.setBackground(ImageLoader.getIconCar(this._widget, treeNodeNode));
        viewHolder.info1.setText(UtilsField.getTName(treeNodeNode) + "(IMIE:" + UtilsField.getTid(treeNodeNode) + ")");
        if (treeNodeNode.getFloat("expire_date") > 1.0E9f) {
            viewHolder.info2.setText(Lang.get("lang.device.sim.sim_expire") + ": " + DateTime.format(treeNodeNode.getLong("expire_date"), "Y-m-d", 0));
        } else {
            viewHolder.info2.setText("");
        }
        if (!UtilsField.bleMode()) {
            viewHolder.st.setText(Lang.getDict("lang.device.dict.devst", treeNodeNode.get("lloc.devst")));
            UtilsField.updateOnline(treeNodeNode.node("lloc"));
            viewHolder.st2.setText(treeNodeNode.get("lloc.devst_info"));
        }
        return viewInflate;
    }

    class MyOnClickListener implements View.OnClickListener {
        int _pos;

        MyOnClickListener(int i) {
            this._pos = i;
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) throws Resources.NotFoundException {
            TreeNode treeNodeNode;
            ConfigActivity.topActivity().removeWidget();
            if (UtilsField.curdev() != null) {
                UtilsField.curdev().set("track_info", "0");
            }
            if (!VeclListController.this._query.getText().toString().isEmpty() && VeclListController.this._lqry.size() > this._pos) {
                treeNodeNode = VeclListController.this._rows.node((String) VeclListController.this._lqry.get(this._pos));
            } else if (VeclListController.this._cur == VeclListController.this._all && VeclListController.this._list.size() > this._pos) {
                treeNodeNode = VeclListController.this._rows.node((String) VeclListController.this._list.get(this._pos));
            } else if (VeclListController.this._cur == VeclListController.this._onl && VeclListController.this._lonl.size() > this._pos) {
                treeNodeNode = VeclListController.this._rows.node((String) VeclListController.this._lonl.get(this._pos));
            } else if (VeclListController.this._cur == VeclListController.this._ofl && VeclListController.this._lofl.size() > this._pos) {
                treeNodeNode = VeclListController.this._rows.node((String) VeclListController.this._lofl.get(this._pos));
            } else if (VeclListController.this._cur != VeclListController.this._idle || VeclListController.this._lidl.size() <= this._pos) {
                if (VeclListController.this._list.size() <= this._pos) {
                    return;
                } else {
                    treeNodeNode = VeclListController.this._rows.node((String) VeclListController.this._list.get(this._pos));
                }
            } else {
                treeNodeNode = VeclListController.this._rows.node((String) VeclListController.this._lidl.get(this._pos));
            }
            if (treeNodeNode != null) {
                TreeNode treeNodeCurdev = UtilsField.curdev();
                if (treeNodeCurdev == null || !UtilsField.getDevType(treeNodeCurdev).startsWith("ASD")) {
                    if (UtilsField.bleMode()) {
                        UtilsField.updateSelDev(treeNodeNode.get("mac"));
                        return;
                    }
                    treeNodeNode.set("track_info", "1");
                    treeNodeNode.set("ontrack", "1");
                    UtilsField.updateSelDev(treeNodeNode);
                    UtilsField.save();
                    CmdHelper.runUpdateState();
                    ControllerHelper.sendUpdate(0, null);
                    MainActivity._mainAct.reshowMain();
                }
            }
        }
    }
}
