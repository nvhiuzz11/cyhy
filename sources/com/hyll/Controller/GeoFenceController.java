package com.hyll.Controller;

import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.res.Resources;
import android.graphics.Rect;
import android.os.Bundle;
import android.util.Log;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.RelativeLayout;
import android.widget.SeekBar;
import android.widget.TextView;
import com.alipay.sdk.m.l.c;
import com.hyll.Activity.MainActivity;
import com.hyll.Cmd.CmdHelper;
import com.hyll.Controller.ConfigController;
import com.hyll.Data.DataHelper;
import com.hyll.Utils.DensityUtil;
import com.hyll.Utils.FileUtils;
import com.hyll.Utils.ImageLoader;
import com.hyll.Utils.Lang;
import com.hyll.Utils.ResUtil;
import com.hyll.Utils.TreeNode;
import com.hyll.Utils.Utils;
import com.hyll.Utils.UtilsApp;
import com.hyll.Utils.UtilsField;
import com.hyll.Utils.UtilsUUID;
import com.hyll.View.LImageButton;
import com.hyll.View.LImageView;
import com.hyll.View.MyRelativeLayout;
import com.hyll.ViewCreator.IViewCreator;
import com.hyll.ViewCreator.ViewHelper;
import com.hyll.cyhy2.R;
import com.hyll.map.IMap;
import com.hyll.map.MapUtils;
import com.tencent.connect.common.Constants;
import java.util.ArrayList;
import java.util.List;

/* loaded from: classes2.dex */
public class GeoFenceController extends ConfigController {
    private MyListAdapter _adapter;
    View _car;
    View _commit;
    TreeNode _lcfg;
    private List<String> _list;
    private ListView _listview;
    public IMap _map;
    protected MyRelativeLayout _mapctrl;
    protected MyRelativeLayout _maplayout;
    public View _mapview;
    View _phone;
    protected TreeNode _rows;
    protected Button _save;
    SeekBar _slider;
    protected Button _swlist;
    String _tid;
    long _tshow;
    TextView _vdis;
    DialogInterface.OnKeyListener dlbBack;
    EditText edit;
    Dialog loadingDialog;

    @Override // com.hyll.Controller.ConfigController
    public void onCreate(Bundle bundle) {
    }

    public GeoFenceController(Context context) {
        super(context);
        this._rows = new TreeNode();
        this._list = new ArrayList();
        this.dlbBack = new DialogInterface.OnKeyListener() { // from class: com.hyll.Controller.GeoFenceController.15
            @Override // android.content.DialogInterface.OnKeyListener
            public boolean onKey(DialogInterface dialogInterface, int i, KeyEvent keyEvent) {
                GeoFenceController.this.loadingDialog.dismiss();
                return true;
            }
        };
        this._tshow = 0L;
        this._tid = "";
        this._context = context;
        this._trans = "geofences";
    }

    @Override // com.hyll.Controller.ConfigController
    public String getName() {
        return getClass().getSimpleName();
    }

    @Override // com.hyll.Controller.ConfigController
    public void viewDidLoad() throws Resources.NotFoundException {
        this._trans = "geofences";
        this._vcfg = this._widget.node("widget.map.geofence_set");
        this._lcfg = this._widget.node("widget.map.geofence_list");
        ControllerHelper.regNotify(this);
        this._rows = UtilsApp.gsTrans().node(this._trans);
        findView();
        initView();
        initTitleView();
        IMap mapView = MapUtils.getMapView(this._widget, UtilsField.getMapType(), this._mapview);
        this._map = mapView;
        mapView.onCreate(this._activity._savedInstanceState);
        this._map.setMode(5);
        Utils.canLocal(true);
    }

    @Override // com.hyll.Controller.ConfigController
    protected void findView() {
        super.findView();
        this._root = this;
        new Rect();
        this._listview = new ListView(getContext());
        this._maplayout = new MyRelativeLayout(getContext());
        this._mapctrl = new MyRelativeLayout(getContext());
        removeView(this._titleView);
        addView(this._maplayout);
        addView(this._mapctrl);
        addView(this._listview);
        addView(this._titleView);
    }

    private void initView() {
        LImageView lImageView;
        int iDip2px;
        Rect rect = new Rect();
        int i = ConfigActivity._width;
        int i2 = (int) this._titleView._title_height;
        if (this._context == null) {
            return;
        }
        if (this._vcfg.has("titlebar.layout.height") && (iDip2px = DensityUtil.dip2px(getContext(), this._vcfg.getInt("titlebar.layout.height"))) > i2) {
            i2 = iDip2px;
        }
        RelativeLayout.LayoutParams layoutParams = new RelativeLayout.LayoutParams(-2, -2);
        layoutParams.leftMargin = 0;
        layoutParams.topMargin = 0;
        layoutParams.width = ConfigActivity._width;
        layoutParams.height = (int) this._titleView._title_height;
        this._titleView.setLayoutParams(layoutParams);
        rect.left = 0;
        rect.top = 0;
        rect.right = ConfigActivity._width;
        rect.bottom = this._titleView._ih;
        this._titleView.initView(rect);
        RelativeLayout.LayoutParams layoutParams2 = new RelativeLayout.LayoutParams(-1, -1);
        if (this._vcfg.get("fullstate").equals("1")) {
            layoutParams2.leftMargin = 0;
            layoutParams2.width = ConfigActivity._width;
            layoutParams2.topMargin = 0;
            layoutParams2.height = ConfigActivity._screen_height - 0;
        } else if (this._vcfg.get("full").equals("1")) {
            layoutParams2.leftMargin = 0;
            layoutParams2.width = ConfigActivity._width;
            layoutParams2.topMargin = ConfigActivity._sttop;
            layoutParams2.height = (ConfigActivity._screen_height - ConfigActivity._sttop) - 0;
        } else {
            layoutParams2.leftMargin = 0;
            layoutParams2.topMargin = i2;
            layoutParams2.width = ConfigActivity._width;
            layoutParams2.height = (ConfigActivity._screen_height - i2) - 0;
        }
        this._layout._ih = layoutParams2.height;
        this._layout._iw = i;
        this._layout._vw = this._vcfg.getInt("width");
        this._layout._vh = this._vcfg.getInt("height");
        this._layout._title_height = layoutParams.height;
        Rect rectPushRect = MainActivity._mainAct.pushRect();
        if (rectPushRect.width() > 0) {
            MyRelativeLayout myRelativeLayout = this._layout;
            int iWidth = rectPushRect.width();
            myRelativeLayout._iw = iWidth;
            layoutParams2.width = iWidth;
            MyRelativeLayout myRelativeLayout2 = this._layout;
            int iHeight = (rectPushRect.height() - 0) - i2;
            myRelativeLayout2._ih = iHeight;
            layoutParams2.height = iHeight;
        }
        this._listview.setLayoutParams(layoutParams2);
        this._mapctrl.setLayoutParams(layoutParams2);
        MyListAdapter myListAdapter = new MyListAdapter(this._context);
        this._adapter = myListAdapter;
        this._listview.setAdapter((ListAdapter) myListAdapter);
        this._listview.setDividerHeight(0);
        this._listview.setBackgroundColor(getResources().getColor(R.color.transparent));
        this._listview.setOnItemClickListener(new AdapterView.OnItemClickListener() { // from class: com.hyll.Controller.GeoFenceController.1
            @Override // android.widget.AdapterView.OnItemClickListener
            public void onItemClick(AdapterView<?> adapterView, View view, int i3, long j) {
                String str;
                TreeNode treeNodeNode = GeoFenceController.this._rows.node((String) GeoFenceController.this._list.get(i3));
                UtilsApp.gsSwap().set("geo.circle.radius", treeNodeNode.get("radius"));
                UtilsApp.gsSwap().set("geo.add", "0");
                UtilsApp.gsSwap().set("geo.circle.lat", treeNodeNode.get("lat"));
                UtilsApp.gsSwap().set("geo.circle.lng", treeNodeNode.get("lng"));
                UtilsApp.gsSwap().set("geo.geoname", treeNodeNode.get("gis_name"));
                UtilsApp.gsSwap().set("geo.gis_id", treeNodeNode.get("gis_uuid"));
                UtilsApp.gsSwap().set("geo.id", treeNodeNode.get("id"));
                UtilsApp.gsSwap().set("geo.circle.reset", "1");
                String str2 = treeNodeNode.get("gis_type");
                if (str2.length() == 2) {
                    UtilsApp.gsSwap().set("geo.301503", str2.substring(0, 1));
                    UtilsApp.gsSwap().set("geo.301502", str2.substring(1));
                } else {
                    UtilsApp.gsSwap().set("geo.301502", "1");
                    UtilsApp.gsSwap().set("geo.301503", "1");
                }
                GeoFenceController.this._listview.setVisibility(8);
                GeoFenceController.this._mapctrl.setVisibility(0);
                GeoFenceController.this._listview.setAnimation(ConfigActivity.getHideAnimation());
                ViewHelper.updateField(GeoFenceController.this._vid, treeNodeNode);
                GeoFenceController.this._map.setMode(5);
                GeoFenceController.this._slider.setProgress((treeNodeNode.getInt("radius") - 500) / 100);
                if (DataHelper.getcfg("role.devrole.303624").equals("1")) {
                    str = ((UtilsApp.gsSwap().getFloat("geo.circle.radius") / 1000.0f) * 0.62d) + "mi";
                } else {
                    str = (UtilsApp.gsSwap().getFloat("geo.circle.radius") / 1000.0f) + Lang.get("lang.common.unit.km");
                }
                GeoFenceController.this._vdis.setText(str);
            }
        });
        this._mapctrl._iw = layoutParams2.width;
        this._mapctrl._ih = layoutParams2.height;
        this._mapctrl._vw = this._vcfg.getInt("width");
        this._mapctrl._vh = this._vcfg.getInt("height");
        rect.set(0, 0, layoutParams2.width, layoutParams2.height);
        this._vid = ViewHelper.create(this._widget, this._vcfg, this._mapctrl, rect);
        ViewHelper.setTrans(this._vid, this._trans);
        this._titleView._vid = this._vid;
        this._titleView.setConfig(this, this._vcfg);
        IViewCreator creator = ViewHelper.getCreator(this._vid, "onphone");
        if (creator != null) {
            View view = creator.getView();
            this._phone = view;
            if (view != null) {
                view.setOnClickListener(new View.OnClickListener() { // from class: com.hyll.Controller.GeoFenceController.2
                    @Override // android.view.View.OnClickListener
                    public void onClick(View view2) {
                        if (GeoFenceController.this._map != null) {
                            GeoFenceController.this._map.onPhone(true);
                        }
                    }
                });
            }
        }
        IViewCreator creator2 = ViewHelper.getCreator(this._vid, "oncar");
        if (creator2 != null) {
            View view2 = creator2.getView();
            this._car = view2;
            if (view2 != null) {
                view2.setOnClickListener(new View.OnClickListener() { // from class: com.hyll.Controller.GeoFenceController.3
                    @Override // android.view.View.OnClickListener
                    public void onClick(View view3) {
                        if (GeoFenceController.this._map != null) {
                            GeoFenceController.this._map.onCar();
                        }
                    }
                });
            }
        }
        IViewCreator creator3 = ViewHelper.getCreator(this._vid, "submit");
        if (creator3 != null) {
            Button button = (Button) creator3.getView();
            this._save = button;
            if (button != null) {
                button.setOnClickListener(new View.OnClickListener() { // from class: com.hyll.Controller.GeoFenceController.4
                    @Override // android.view.View.OnClickListener
                    public void onClick(View view3) {
                        GeoFenceController.this.onSaveGeo();
                        if (UtilsApp.gsSwap().get("geo.add").equals("1")) {
                            CmdHelper.viewAction(GeoFenceController.this._vid, GeoFenceController.this._widget, GeoFenceController.this._vcfg.node("add"), null, GeoFenceController.this._trans);
                        } else {
                            CmdHelper.viewAction(GeoFenceController.this._vid, GeoFenceController.this._widget, GeoFenceController.this._vcfg.node("save"), null, GeoFenceController.this._trans);
                        }
                    }
                });
            }
        }
        IViewCreator creator4 = ViewHelper.getCreator(this._vid, "swlist");
        if (creator4 != null) {
            Button button2 = (Button) creator4.getView();
            this._swlist = button2;
            button2.setOnClickListener(new View.OnClickListener() { // from class: com.hyll.Controller.GeoFenceController.5
                @Override // android.view.View.OnClickListener
                public void onClick(View view3) {
                    if (GeoFenceController.this._listview.getVisibility() == 8) {
                        GeoFenceController.this._listview.setVisibility(0);
                        GeoFenceController.this._mapctrl.setVisibility(8);
                    }
                }
            });
        }
        IViewCreator creator5 = ViewHelper.getCreator(this._vid, "slider");
        if (creator5 != null) {
            SeekBar seekBar = (SeekBar) creator5.getView();
            this._slider = seekBar;
            seekBar.setMax(95);
            this._slider.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() { // from class: com.hyll.Controller.GeoFenceController.6
                @Override // android.widget.SeekBar.OnSeekBarChangeListener
                public void onStartTrackingTouch(SeekBar seekBar2) {
                }

                @Override // android.widget.SeekBar.OnSeekBarChangeListener
                public void onStopTrackingTouch(SeekBar seekBar2) {
                }

                @Override // android.widget.SeekBar.OnSeekBarChangeListener
                public void onProgressChanged(SeekBar seekBar2, int i3, boolean z) {
                    String str;
                    UtilsApp.gsSwap().set("geo.circle.radius", ((i3 * 100) + 500) + "");
                    UtilsApp.gsSwap().set("geo.circle.reset", "1");
                    UtilsApp.gsSwap().set("geo.circle.resetsg", "1");
                    if (DataHelper.getcfg("role.devrole.303624").equals("1")) {
                        str = ((UtilsApp.gsSwap().getFloat("geo.circle.radius") / 1000.0f) * 0.62d) + "mi";
                    } else {
                        str = (UtilsApp.gsSwap().getFloat("geo.circle.radius") / 1000.0f) + Lang.get("lang.common.unit.km");
                    }
                    GeoFenceController.this._vdis.setText(str);
                    Log.e("onCamera", "onProgressChanged");
                    GeoFenceController.this._map.onGeoFence(2);
                }
            });
        }
        IViewCreator creator6 = ViewHelper.getCreator(this._vid, "meter");
        if (creator6 != null) {
            TextView textView = (TextView) creator6.getView();
            this._vdis = textView;
            textView.setOnClickListener(new View.OnClickListener() { // from class: com.hyll.Controller.GeoFenceController.7
                @Override // android.view.View.OnClickListener
                public void onClick(View view3) {
                    GeoFenceController.this.createLoadingDialog("lang.input.map.101321_radius");
                }
            });
        }
        IViewCreator creator7 = ViewHelper.getCreator(this._vid, "mapview");
        if (creator7 != null) {
            this._mapview = creator7.getView();
        }
        IViewCreator creator8 = ViewHelper.getCreator(this._vid, "title_back");
        if (creator8 != null && (lImageView = (LImageView) creator8.getView()) != null) {
            lImageView.setOnClickListener(new View.OnClickListener() { // from class: com.hyll.Controller.GeoFenceController.8
                @Override // android.view.View.OnClickListener
                public void onClick(View view3) {
                    GeoFenceController.this.onLeftClick();
                }
            });
        }
        IViewCreator creator9 = ViewHelper.getCreator(this._vid, "geo_add");
        if (creator9 != null) {
            ((LImageButton) creator9.getView()).setOnClickListener(new View.OnClickListener() { // from class: com.hyll.Controller.GeoFenceController.9
                @Override // android.view.View.OnClickListener
                public void onClick(View view3) {
                    GeoFenceController.this.onRightClick();
                }
            });
        }
        this._mapctrl.setVisibility(8);
        setBackground(this._vcfg, this._layout, c.c);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onLeftClick() {
        if (this._listview.getVisibility() == 8) {
            this._widget.get("widget.map.config.geofence.titlebar.icon.add");
            this._widget.get("widget.map.config.geofence.titlebar.icon.add_sel");
            this._mapctrl.setVisibility(8);
            this._listview.setVisibility(0);
            this._listview.setAnimation(ConfigActivity.getShowAnimation());
            return;
        }
        ControllerHelper.finishControler(this._activity);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onRightClick() {
        String str;
        UtilsApp.gsSwap().set("geo.circle.radius", Constants.DEFAULT_UIN);
        UtilsApp.gsSwap().set("geo.301502", "1");
        UtilsApp.gsSwap().set("geo.301503", "1");
        UtilsApp.gsSwap().set("geo.add", "1");
        UtilsApp.gsSwap().set("geo.geoname", "");
        UtilsApp.gsSwap().set("geo.gis_id", UtilsUUID.getUUID());
        UtilsApp.gsSwap().set("geo.circle.lat", "0");
        UtilsApp.gsSwap().set("geo.circle.lng", "0");
        UtilsApp.gsSwap().set("geo.circle.reset", "1");
        if (this._listview.getVisibility() == 0) {
            this._listview.setVisibility(8);
            this._listview.setAnimation(ConfigActivity.getHideAnimation());
        }
        this._mapctrl.setVisibility(0);
        ViewHelper.updateField(this._vid, UtilsApp.gsSwap());
        this._map.setMode(5);
        if (DataHelper.getcfg("role.devrole.303624").equals("1")) {
            str = ((UtilsApp.gsSwap().getFloat("geo.circle.radius") / 1000.0f) * 0.62d) + "mi";
        } else {
            str = (UtilsApp.gsSwap().getFloat("geo.circle.radius") / 1000.0f) + Lang.get("lang.common.unit.km");
        }
        this._vdis.setText(str);
        this._slider.setProgress(5);
        this._map.onCar();
        this._map.onGeoFence(0);
    }

    protected void initTitleView() {
        this._titleView.setCommonTitle(0, 0, 8, 0);
        this._titleView.setBtnLeftOnclickListener(new View.OnClickListener() { // from class: com.hyll.Controller.GeoFenceController.10
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                GeoFenceController.this.onLeftClick();
            }
        });
        this._titleView.setRightImage(this._widget.get("widget.map.config.geofence.titlebar.icon.add"), this._widget.get("widget.map.config.geofence.titlebar.icon.add_sel"));
        this._titleView.setBtnRightOnclickListener(new View.OnClickListener() { // from class: com.hyll.Controller.GeoFenceController.11
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                GeoFenceController.this.onRightClick();
            }
        });
    }

    public Dialog createLoadingDialog(final String str) {
        View viewInflate = LayoutInflater.from(ConfigActivity.topActivity()).inflate(R.layout.dialog_input, (ViewGroup) null);
        RelativeLayout relativeLayout = (RelativeLayout) viewInflate.findViewById(R.id.dialog_view);
        Button button = (Button) viewInflate.findViewById(R.id.ok);
        Button button2 = (Button) viewInflate.findViewById(R.id.cancel);
        TextView textView = (TextView) viewInflate.findViewById(R.id.label);
        TextView textView2 = (TextView) viewInflate.findViewById(R.id.unit);
        TextView textView3 = (TextView) viewInflate.findViewById(R.id.title);
        EditText editText = (EditText) viewInflate.findViewById(R.id.editText);
        this.edit = editText;
        editText.setInputType(2);
        button.setText(Lang.get(str + ".ok"));
        button2.setText(Lang.get(str + ".cancel"));
        textView2.setText(Lang.get(str + ".unit"));
        textView3.setText(Lang.get(str + ".title"));
        textView.setText(Lang.get(str + ".label"));
        Dialog dialog = new Dialog(ConfigActivity.topActivity(), R.style.loading_dialog);
        this.loadingDialog = dialog;
        dialog.setCancelable(false);
        this.loadingDialog.setCanceledOnTouchOutside(false);
        this.loadingDialog.setContentView(relativeLayout, new RelativeLayout.LayoutParams(-1, -1));
        Window window = this.loadingDialog.getWindow();
        WindowManager.LayoutParams attributes = window.getAttributes();
        attributes.width = -1;
        attributes.height = -2;
        window.setGravity(17);
        window.setAttributes(attributes);
        window.setWindowAnimations(R.style.PopWindowAnimStyle);
        button.setOnClickListener(new View.OnClickListener() { // from class: com.hyll.Controller.GeoFenceController.12
            @Override // android.view.View.OnClickListener
            public void onClick(View view) throws NumberFormatException {
                String str2;
                GeoFenceController.this.loadingDialog.dismiss();
                if (GeoFenceController.this.edit.getText().toString().isEmpty()) {
                    return;
                }
                Lang.get(str + ".field");
                String string = GeoFenceController.this.edit.getText().toString();
                if (string.isEmpty()) {
                    return;
                }
                try {
                    UtilsApp.gsSwap().set("geo.circle.radius", (Integer.parseInt(string) * 1000) + "");
                    UtilsApp.gsSwap().set("geo.circle.reset", "1");
                    if (DataHelper.getcfg("role.devrole.303624").equals("1")) {
                        str2 = ((UtilsApp.gsSwap().getFloat("geo.circle.radius") / 1000.0f) * 0.62d) + "mi";
                    } else {
                        str2 = (UtilsApp.gsSwap().getFloat("geo.circle.radius") / 1000.0f) + Lang.get("lang.common.unit.km");
                    }
                    GeoFenceController.this._vdis.setText(str2);
                    GeoFenceController.this._map.onGeoFence(1);
                } catch (Exception unused) {
                }
            }
        });
        button2.setOnClickListener(new View.OnClickListener() { // from class: com.hyll.Controller.GeoFenceController.13
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                GeoFenceController.this.loadingDialog.dismiss();
            }
        });
        this.loadingDialog.setOnKeyListener(this.dlbBack);
        ConfigActivity.topActivity().runOnUiThread(new Runnable() { // from class: com.hyll.Controller.GeoFenceController.14
            @Override // java.lang.Runnable
            public void run() {
                GeoFenceController.this.loadingDialog.show();
            }
        });
        return this.loadingDialog;
    }

    public void onSaveGeo() {
        ViewHelper.setField(this._vid, UtilsApp.gsSwap());
        String str = UtilsApp.gsSwap().get("geo.circle.lat");
        String str2 = UtilsApp.gsSwap().get("geo.circle.lng");
        if (UtilsApp.gsSwap().getFloat("geo.circle.radius") <= 0.001d) {
            UtilsApp.gsSwap().set("geo.circle.radius", "5000");
        }
        UtilsApp.gsSwap().set("geo.path", str.replace(",", FileUtils.FILE_EXTENSION_SEPARATOR) + "," + str2.replace(",", FileUtils.FILE_EXTENSION_SEPARATOR) + "," + UtilsApp.gsSwap().get("geo.circle.radius"));
        UtilsApp.gsSwap().set("geo.type", UtilsApp.gsSwap().get("geo.301503") + UtilsApp.gsSwap().get("geo.301502"));
    }

    public final class ListHolder {
        public RelativeLayout _root;
        public MyRelativeLayout layout;
        public int vid = -1;

        public ListHolder() {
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
            if (GeoFenceController.this._list == null) {
                return 0;
            }
            return GeoFenceController.this._list.size();
        }

        @Override // android.widget.Adapter
        public View getView(int i, View view, ViewGroup viewGroup) {
            ListHolder listHolder;
            View viewInflate;
            TreeNode treeNodeNode = GeoFenceController.this._rows.node((String) GeoFenceController.this._list.get(i));
            Rect rect = new Rect();
            if (view == null) {
                String str = GeoFenceController.this._vcfg.get("cell_widget");
                if (str.isEmpty()) {
                    return null;
                }
                TreeNode treeNodeNode2 = GeoFenceController.this._widget.node(str);
                listHolder = GeoFenceController.this.new ListHolder();
                viewInflate = this.mInflater.inflate(R.layout.fragment_table_panel, (ViewGroup) null);
                listHolder.layout = (MyRelativeLayout) viewInflate.findViewById(R.id.layout);
                listHolder.layout._iw = ConfigActivity._width;
                listHolder.layout._ih = (treeNodeNode2.getInt("height") * ConfigActivity._width) / treeNodeNode2.getInt("width");
                listHolder.layout._vw = treeNodeNode2.getInt("width");
                listHolder.layout._vh = treeNodeNode2.getInt("height");
                listHolder.vid = ViewHelper.create(GeoFenceController.this._widget, treeNodeNode2, listHolder.layout, rect);
                viewInflate.setTag(listHolder);
                String str2 = GeoFenceController.this._cfg.get("background.image");
                if (str2.equalsIgnoreCase("transparent")) {
                    listHolder.layout.setBackgroundResource(R.drawable.transparent);
                } else if (!str2.isEmpty()) {
                    listHolder.layout.setBackgroundResource(0);
                    if (str2.charAt(0) == '@') {
                        int draw = ResUtil.getDraw(str2);
                        if (draw > 0) {
                            listHolder.layout.setBackgroundResource(draw);
                        }
                    } else {
                        listHolder.layout.setBackground(ImageLoader.getDrawable(ConfigActivity.topActivity(), str2));
                    }
                }
            } else {
                listHolder = (ListHolder) view.getTag();
                if (listHolder.vid == -1) {
                    ViewHelper.release(listHolder.vid);
                }
                viewInflate = view;
            }
            String[] strArrSplit = treeNodeNode.get("gis_path").split(",");
            if (strArrSplit.length == 3) {
                treeNodeNode.set("lat", strArrSplit[0]);
                treeNodeNode.set("lng", strArrSplit[1]);
                treeNodeNode.set("radius", strArrSplit[2]);
                treeNodeNode.set("fmtradius", Lang.get("lang.map.geofence.radius") + ":" + (treeNodeNode.getFloat("radius") / 1000.0f) + Lang.get("lang.common.unit.km"));
                if (!treeNodeNode.get("addr").isEmpty()) {
                    treeNodeNode.set("fmtaddr", Lang.get("lang.map.geofence.addr") + ":" + treeNodeNode.get("addr"));
                } else {
                    treeNodeNode.set("fmtaddr", Lang.get("lang.map.geofence.latlng") + ":" + strArrSplit[0] + new String(",") + strArrSplit[1]);
                }
            }
            treeNodeNode.set("fmtname", Lang.get("lang.map.geofence.gen_name") + ":" + treeNodeNode.get("gis_name"));
            ViewHelper.setTrans(listHolder.vid, GeoFenceController.this._trans + FileUtils.FILE_EXTENSION_SEPARATOR + ((String) GeoFenceController.this._list.get(i)));
            ViewHelper.updateField(listHolder.vid, treeNodeNode);
            IViewCreator creator = ViewHelper.getCreator(listHolder.vid, "delete");
            if (creator != null) {
                View view2 = creator.getView();
                view2.setClickable(true);
                view2.setOnClickListener(new ConfigController.ListDeleteOnClickListener(listHolder.vid, i, creator._node, GeoFenceController.this._trans + FileUtils.FILE_EXTENSION_SEPARATOR + ((String) GeoFenceController.this._list.get(i))));
            }
            return viewInflate;
        }
    }

    @Override // com.hyll.Controller.ConfigController
    public void viewDidAppear() {
        long jCurrentTimeMillis = System.currentTimeMillis();
        ControllerHelper.regUpdate(this);
        this._map.setMode(5);
        if (this._lcfg == null || this._loaded != 0 || jCurrentTimeMillis - this._tshow <= 1000) {
            return;
        }
        this._tshow = jCurrentTimeMillis;
        if (this._listview.getVisibility() == 8) {
            ViewHelper.updateField(this._vid, UtilsApp.gsSwap());
            this._map.onGeoFence(0);
        } else {
            String str = this._lcfg.get("action");
            if (str.isEmpty()) {
                return;
            }
            CmdHelper.ctrlAction(this._widget, str, this._vid, this._trans);
        }
    }

    @Override // com.hyll.Controller.ConfigController
    public void viewDidDisappear() {
        ControllerHelper.unregUpdate(this);
    }

    @Override // com.hyll.Controller.ConfigController
    public void onSaveInstanceState(Bundle bundle) {
        IMap iMap = this._map;
        if (iMap != null) {
            iMap.onSaveInstanceState(bundle);
        }
    }

    @Override // com.hyll.Controller.ConfigController
    public void onResume() {
        IMap iMap = this._map;
        if (iMap != null) {
            iMap.onResume();
        }
    }

    @Override // com.hyll.Controller.ConfigController
    public void onPause() {
        IMap iMap = this._map;
        if (iMap != null) {
            iMap.onPause();
        }
    }

    @Override // com.hyll.Controller.ConfigController
    public void onDestroy() {
        IMap iMap = this._map;
        if (iMap != null) {
            iMap.onDestroy();
        }
    }

    @Override // com.hyll.Controller.ConfigController
    public void refreshData(int i, TreeNode treeNode) {
        if (this._tid.equals(UtilsField.tid())) {
            return;
        }
        this._tid = UtilsField.tid();
        this._map.onCar();
    }

    @Override // com.hyll.Controller.ConfigController
    public void onNotify(TreeNode treeNode, TreeNode treeNode2) {
        TreeNode treeNodeNode = treeNode2.node("body");
        if (treeNode2 == null) {
            return;
        }
        String str = treeNode.get("code");
        if (str.equals("101322")) {
            if (this._delrow < this._list.size()) {
                this._rows.erase(this._list.get(this._delrow));
                this._list.remove(this._delrow);
                this._delrow = this._list.size();
                this._activity.runOnUiThread(new Runnable() { // from class: com.hyll.Controller.GeoFenceController.16
                    @Override // java.lang.Runnable
                    public void run() {
                        GeoFenceController.this._adapter.notifyDataSetChanged();
                    }
                });
                return;
            }
            return;
        }
        if (str.equals("101324")) {
            this._loaded = 1;
            this._listview.setVisibility(0);
            this._mapctrl.setVisibility(8);
            this._listview.setAnimation(ConfigActivity.getShowAlphaAnimation());
            this._rows.clear();
            ArrayList arrayList = new ArrayList();
            TreeNode treeNodeNode2 = treeNodeNode.node("rows");
            arrayList.addAll(treeNodeNode2.enumerator(-1));
            int size = arrayList.size();
            for (int i = 0; i < size; i++) {
                TreeNode treeNodeNode3 = treeNodeNode2.node((String) arrayList.get(i));
                if (!treeNodeNode3.get("id").isEmpty()) {
                    this._rows.node(treeNodeNode3.get("id")).copy(treeNodeNode3);
                }
            }
            this._list.clear();
            this._list.addAll(this._rows.enumerator(-1));
            this._activity.runOnUiThread(new Runnable() { // from class: com.hyll.Controller.GeoFenceController.17
                @Override // java.lang.Runnable
                public void run() {
                    GeoFenceController.this._adapter.notifyDataSetChanged();
                }
            });
            return;
        }
        if (str.equals("101323")) {
            this._list.size();
            String str2 = treeNodeNode.get("id");
            if (str2.isEmpty()) {
                return;
            }
            TreeNode treeNodeNode4 = this._rows.node(str2);
            treeNodeNode.erase("rows");
            treeNodeNode.erase("total");
            treeNodeNode4.copy(treeNodeNode);
            this._list.clear();
            this._list.addAll(this._rows.enumerator(-1));
            this._activity.runOnUiThread(new Runnable() { // from class: com.hyll.Controller.GeoFenceController.18
                @Override // java.lang.Runnable
                public void run() {
                    GeoFenceController.this._listview.setVisibility(0);
                    GeoFenceController.this._mapctrl.setVisibility(8);
                    GeoFenceController.this._adapter.notifyDataSetChanged();
                }
            });
            return;
        }
        if (str.equals("101321")) {
            String str3 = treeNodeNode.get("id");
            if (str3.isEmpty()) {
                return;
            }
            TreeNode treeNodeNode5 = this._rows.node(str3);
            treeNodeNode.erase("rows");
            treeNodeNode.erase("total");
            treeNodeNode5.copy(treeNodeNode);
            this._list.clear();
            this._list.addAll(this._rows.enumerator(-1));
            this._activity.runOnUiThread(new Runnable() { // from class: com.hyll.Controller.GeoFenceController.19
                @Override // java.lang.Runnable
                public void run() {
                    GeoFenceController.this._listview.setVisibility(0);
                    GeoFenceController.this._mapctrl.setVisibility(8);
                    GeoFenceController.this._adapter.notifyDataSetChanged();
                }
            });
        }
    }
}
