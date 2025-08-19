package com.hyll.Controller;

import android.content.Context;
import android.graphics.Rect;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.RelativeLayout;
import com.alipay.sdk.m.l.c;
import com.hyll.Activity.MainActivity;
import com.hyll.Cmd.CmdHelper;
import com.hyll.Controller.ConfigController;
import com.hyll.Utils.DateTime;
import com.hyll.Utils.FileUtils;
import com.hyll.Utils.ImageLoader;
import com.hyll.Utils.Lang;
import com.hyll.Utils.ResUtil;
import com.hyll.Utils.ToastUtil;
import com.hyll.Utils.TreeNode;
import com.hyll.Utils.UtilsApp;
import com.hyll.View.MyRelativeLayout;
import com.hyll.ViewCreator.CreatorListRepeat;
import com.hyll.ViewCreator.IViewCreator;
import com.hyll.ViewCreator.ViewHelper;
import com.hyll.cyhy2.R;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/* loaded from: classes2.dex */
public class ScheduleController extends ConfigController {
    private MyListAdapter _adapter;
    private List<String> _list;
    protected RelativeLayout _root;
    protected TreeNode _rows;
    private View mAdd;
    private View mBaseView;
    private ListView mListView;
    public long queryTime;

    @Override // com.hyll.Controller.ConfigController
    public void refreshData(int i, TreeNode treeNode) {
    }

    public ScheduleController(Context context) {
        super(context);
        this._list = new ArrayList();
        this.queryTime = 0L;
        this._context = context;
        this._trans = "schedule";
    }

    @Override // com.hyll.Controller.ConfigController
    public String getName() {
        return getClass().getSimpleName();
    }

    @Override // com.hyll.Controller.ConfigController
    public void viewDidLoad() {
        this._loaded = 0;
        TreeNode treeNodeNode = UtilsApp.gsTrans().node("schedule");
        this._rows = treeNodeNode;
        treeNodeNode.clear();
        findView();
        initView();
        initTitleView();
        setBackground(c.c);
        this._trans = "schedule";
        setTouchBack(this.mListView, false);
    }

    @Override // com.hyll.Controller.ConfigController
    protected void findView() {
        super.findView();
        this._root = this;
    }

    protected void initTitleView() {
        View view;
        if (!this._vcfg.get("titlebar.hide").equals("1")) {
            this._titleView.setBtnLeftOnclickListener(new View.OnClickListener() { // from class: com.hyll.Controller.ScheduleController.1
                @Override // android.view.View.OnClickListener
                public void onClick(View view2) {
                    ControllerHelper.popControler(true);
                }
            });
        }
        if (ViewHelper.checkMenuRole("auth_add") || (view = this.mAdd) == null) {
            return;
        }
        view.setVisibility(8);
    }

    private void initView() {
        if (loadView(0) != 0) {
            return;
        }
        IViewCreator creator = ViewHelper.getCreator(this._vid, "listview");
        if (creator != null) {
            ListView listView = (ListView) creator.getView();
            this.mListView = listView;
            if (listView != null) {
                MyListAdapter myListAdapter = new MyListAdapter(this._context);
                this._adapter = myListAdapter;
                this.mListView.setAdapter((ListAdapter) myListAdapter);
                this.mListView.setDivider(null);
            }
        }
        IViewCreator creator2 = ViewHelper.getCreator(this._vid, "add");
        if (creator2 != null) {
            try {
                View view = creator2.getView();
                this.mAdd = view;
                view.setOnClickListener(new View.OnClickListener() { // from class: com.hyll.Controller.ScheduleController.2
                    @Override // android.view.View.OnClickListener
                    public void onClick(View view2) {
                        CmdHelper.ctrlAction(ScheduleController.this._widget, "actions.schedule.showAdd", ScheduleController.this._vid, ScheduleController.this._cfg.get("session_trans"));
                    }
                });
            } catch (Exception unused) {
            }
        }
    }

    public void setData() {
        Iterator<String> it;
        String str;
        String str2;
        String str3;
        String str4;
        String string;
        ScheduleController scheduleController = this;
        scheduleController._list.clear();
        Iterator<String> it2 = scheduleController._rows.enumerator(-1).iterator();
        while (it2.hasNext()) {
            String next = it2.next();
            scheduleController._list.add(next);
            TreeNode treeNodeNode = scheduleController._rows.node(next);
            String str5 = "hour";
            String str6 = "min";
            String str7 = String.format("%02d%02d", Integer.valueOf(treeNodeNode.getInt("hour")), Integer.valueOf(treeNodeNode.getInt("min")));
            String str8 = "M";
            if (treeNodeNode.get(UnLockController.MODE).equals("M")) {
                String[] strArrSplit = treeNodeNode.get("params").split(",");
                int i = 0;
                String str9 = "";
                String str10 = str9;
                while (i < strArrSplit.length) {
                    Iterator<String> it3 = it2;
                    String str11 = str6;
                    if (str10.isEmpty()) {
                        str3 = str5;
                        String str12 = (DateTime.format(strArrSplit[i], str8, 0) + Lang.get("lang.common.unit.month") + ":") + DateTime.format(strArrSplit[i], "d", 0);
                        str9 = DateTime.parser(DateTime.format(strArrSplit[i], "YMd", 0) + str7 + "00", "yyyyMMddHHmmss") + "";
                        string = str12;
                        str4 = str8;
                    } else {
                        str3 = str5;
                        StringBuilder sbAppend = new StringBuilder().append(str10).append(",");
                        str4 = str8;
                        string = sbAppend.append(DateTime.format(strArrSplit[i], "d", 0)).toString();
                        str9 = str9 + "," + DateTime.parser(DateTime.format(strArrSplit[i], "YMd", 0) + str7 + "00", "yyyyMMddHHmmss");
                    }
                    i++;
                    str8 = str4;
                    it2 = it3;
                    str6 = str11;
                    str5 = str3;
                    str10 = string;
                }
                it = it2;
                str = str5;
                str2 = str6;
                treeNodeNode.set("run_date", str10);
                treeNodeNode.set("params", str9);
            } else {
                it = it2;
                str = "hour";
                str2 = "min";
                treeNodeNode.set("run_date", CreatorListRepeat.parseRepeat(treeNodeNode.getInt("week"), 0));
            }
            if (!treeNodeNode.get("last_run").isEmpty()) {
                treeNodeNode.set("fmt_last_run", DateTime.fomatGmtDate(treeNodeNode.getLong("last_run"), "yyyy-MM-dd HH:mm:ss"));
            } else {
                treeNodeNode.set("fmt_last_run", Lang.get("lang.schedule.notrun"));
            }
            if (!treeNodeNode.get("next_run").isEmpty()) {
                treeNodeNode.set("fmt_next_run", DateTime.fomatGmtDate(treeNodeNode.getLong("last_run"), "yyyy-MM-dd HH:mm:ss"));
            } else {
                treeNodeNode.set("fmt_next_run", Lang.get("lang.schedule.notrun"));
            }
            treeNodeNode.set("run_time", String.format("%02d:%02d", Integer.valueOf(treeNodeNode.getInt(str)), Integer.valueOf(treeNodeNode.getInt(str2))));
            scheduleController = this;
            it2 = it;
        }
        MainActivity.runUiThread(new Runnable() { // from class: com.hyll.Controller.ScheduleController.3
            @Override // java.lang.Runnable
            public void run() {
                ScheduleController.this._adapter.notifyDataSetChanged();
            }
        });
    }

    static class ViewHolder {
        public MyRelativeLayout layout;
        public int vid = -1;

        ViewHolder() {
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
            Log.e("rows devsls", ScheduleController.this._list.size() + "");
            if (ScheduleController.this._list == null) {
                return 0;
            }
            return ScheduleController.this._list.size();
        }

        @Override // android.widget.Adapter
        public View getView(int i, View view, ViewGroup viewGroup) {
            ViewHolder viewHolder;
            Rect rect = new Rect();
            if (view == null) {
                String str = ScheduleController.this._vcfg.get("cell_widget");
                if (str.isEmpty()) {
                    return null;
                }
                TreeNode treeNodeNode = ScheduleController.this._widget.node(str);
                viewHolder = new ViewHolder();
                View viewInflate = this.mInflater.inflate(R.layout.fragment_table_panel, (ViewGroup) null);
                viewHolder.layout = (MyRelativeLayout) viewInflate.findViewById(R.id.layout);
                viewHolder.layout._iw = MainActivity.width();
                viewHolder.layout._ih = (treeNodeNode.getInt("height") * MainActivity.width()) / treeNodeNode.getInt("width");
                viewHolder.layout._vw = treeNodeNode.getInt("width");
                viewHolder.layout._vh = treeNodeNode.getInt("height");
                Rect rectPushRect = MainActivity._mainAct.pushRect();
                if (rectPushRect.width() > 0) {
                    viewHolder.layout._iw = rectPushRect.width();
                }
                rect.right = (int) viewHolder.layout._vw;
                rect.bottom = (int) viewHolder.layout._vh;
                viewHolder.vid = ViewHelper.create(ScheduleController.this._widget, treeNodeNode, viewHolder.layout, rect);
                viewInflate.setTag(viewHolder);
                String str2 = ScheduleController.this._cfg.get("background.image");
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
            TreeNode treeNodeNode2 = ScheduleController.this._rows.node((String) ScheduleController.this._list.get(i));
            ViewHelper.setTrans(viewHolder.vid, ScheduleController.this._trans + FileUtils.FILE_EXTENSION_SEPARATOR + ((String) ScheduleController.this._list.get(i)));
            ViewHelper.updateField(viewHolder.vid, treeNodeNode2);
            IViewCreator creator = ViewHelper.getCreator(viewHolder.vid, "delete");
            if (creator != null) {
                View view2 = creator.getView();
                view2.setClickable(true);
                view2.setOnClickListener(new ConfigController.ListDeleteOnClickListener(viewHolder.vid, i, creator._node, ScheduleController.this._trans + FileUtils.FILE_EXTENSION_SEPARATOR + ((String) ScheduleController.this._list.get(i))));
            }
            return view;
        }
    }

    @Override // com.hyll.Controller.ConfigController
    public void viewDidAppear() {
        super.viewDidAppear();
        ControllerHelper.regNotify(this);
        if (this._vcfg == null || this._loaded != 0) {
            return;
        }
        String str = this._vcfg.get("tips");
        if (!str.isEmpty()) {
            ToastUtil.makeText(Lang.get(str), 17);
        }
        String str2 = this._vcfg.get("didAppear");
        if (str2.isEmpty()) {
            return;
        }
        CmdHelper.ctrlAction(this._widget, str2, this._vid, this._trans);
        this._loaded = 1;
    }

    @Override // com.hyll.Controller.ConfigController
    public void viewDidDisappear() {
        super.viewDidDisappear();
        ControllerHelper.unregNotify(this);
    }

    /* JADX WARN: Removed duplicated region for block: B:23:0x00d7  */
    @Override // com.hyll.Controller.ConfigController
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public void onNotify(com.hyll.Utils.TreeNode r9, com.hyll.Utils.TreeNode r10) throws java.lang.NumberFormatException {
        /*
            Method dump skipped, instructions count: 311
            To view this dump change 'Code comments level' option to 'DEBUG'
        */
        throw new UnsupportedOperationException("Method not decompiled: com.hyll.Controller.ScheduleController.onNotify(com.hyll.Utils.TreeNode, com.hyll.Utils.TreeNode):void");
    }
}
