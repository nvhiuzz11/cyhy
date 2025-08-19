package com.hyll.Controller;

import android.R;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.os.Handler;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.EditText;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.appcompat.app.AlertDialog;
import com.alipay.sdk.m.l.c;
import com.hyll.Cmd.CmdHelper;
import com.hyll.Utils.DensityUtil;
import com.hyll.Utils.Distribute;
import com.hyll.Utils.Lang;
import com.hyll.Utils.MyApplication;
import com.hyll.Utils.TreeNode;
import com.hyll.Utils.Utils;
import com.hyll.Utils.UtilsApp;
import com.hyll.Utils.UtilsBt;
import com.hyll.Utils.UtilsField;
import com.hyll.ViewCreator.IViewCreator;
import com.hyll.ViewCreator.ViewHelper;
import com.hyll.ble.BLESend;
import com.hyll.ble.BluetoothControl;
import com.hyll.export.UtilsDialog;
import com.hyll.export.UtilsVar;
import java.util.ArrayList;

/* loaded from: classes2.dex */
public class BleScanController extends ConfigController implements MyApplication.BleCallback {
    private LeDeviceListAdapter _adapter;
    protected View _baseView;
    protected String _prefix;
    protected RelativeLayout _root;
    protected boolean _setbg;
    protected String _tcolor;
    protected TreeNode _tnode;
    protected ListView mListView;

    @Override // com.hyll.Controller.ConfigController
    public void refreshData(int i, TreeNode treeNode) {
    }

    public BleScanController(Context context) {
        super(context);
        this._setbg = false;
        this._tcolor = "";
        this._prefix = "";
        this._context = context;
        Utils.canBle(false);
    }

    @Override // com.hyll.Controller.ConfigController
    public String getName() {
        return getClass().getSimpleName();
    }

    @Override // com.hyll.Controller.ConfigController
    protected void findView() {
        super.findView();
        this._root = this;
    }

    protected void initTitleView() {
        this._titleView.setBtnLeftOnclickListener(new View.OnClickListener() { // from class: com.hyll.Controller.BleScanController.1
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                ControllerHelper.popControler(true);
            }
        });
    }

    private void initView() {
        IViewCreator creator;
        if (loadView(0) == 0 && (creator = ViewHelper.getCreator(this._vid, "listview")) != null) {
            ListView listView = (ListView) creator.getView();
            this.mListView = listView;
            if (listView != null) {
                this._tnode = creator._node;
                if (!UtilsApp.gsAppCfg().get("widget.root.style.tablecell_label.style.label.color").isEmpty()) {
                    this._tcolor = UtilsApp.gsAppCfg().get("widget.root.style.tablecell_label.style.label.color");
                } else {
                    TreeNode treeNode = this._tnode;
                    if (treeNode != null && !treeNode.get("style.label.color").isEmpty()) {
                        this._tcolor = this._tnode.get("style.label.color");
                    }
                }
                LeDeviceListAdapter leDeviceListAdapter = new LeDeviceListAdapter();
                this._adapter = leDeviceListAdapter;
                this.mListView.setAdapter((ListAdapter) leDeviceListAdapter);
                this.mListView.setOnItemClickListener(new OnItemClickListenerImpl());
            }
        }
    }

    protected void release() {
        if (this._vid != -1) {
            return;
        }
        ViewHelper.release(this._vid);
        this._vid = -1;
    }

    @Override // com.hyll.Controller.ConfigController
    public void viewDidLoad() {
        TreeNode treeNodeCurdev = UtilsField.curdev();
        findView();
        initView();
        initTitleView();
        setBackground(c.c);
        setTouchBack(this.mListView, false);
        this._prefix = UtilsApp.gsAppCfg().get("application.sys.ble_prefix");
        Utils.canBle(true);
        if ((BLESend.isConnected() || BLESend.isValid()) && treeNodeCurdev != null) {
            String str = treeNodeCurdev.get("ble_name");
            if (str.isEmpty()) {
                str = treeNodeCurdev.get("bt_name");
            }
            if (str.isEmpty()) {
                str = treeNodeCurdev.get("dev_name");
            }
            if (str.isEmpty()) {
                str = treeNodeCurdev.get("tname");
            }
            if (str.isEmpty()) {
                str = treeNodeCurdev.get("tid");
            }
            addBle(str, treeNodeCurdev.get("tid"), 0);
        }
    }

    @Override // com.hyll.Controller.ConfigController
    public void viewDidAppear() {
        super.viewDidAppear();
        MyApplication.getInstance().setBleCallback(this);
        ViewHelper.updateField(this._vid, UtilsApp.gsSwap().node("nil"));
    }

    @Override // com.hyll.Controller.ConfigController
    public void viewDidDisappear() {
        super.viewDidDisappear();
        MyApplication.getInstance().setBleCallback(null);
    }

    @Override // com.hyll.Utils.MyApplication.BleCallback
    public void addBle(final String str, final String str2, int i) {
        if (this._prefix.isEmpty() || str.startsWith(this._prefix)) {
            ConfigActivity.topActivity().runOnUiThread(new Runnable() { // from class: com.hyll.Controller.BleScanController.2
                @Override // java.lang.Runnable
                public void run() {
                    try {
                        BleScanController.this._adapter.addDevice(str, str2);
                    } catch (Exception unused) {
                    }
                    BleScanController.this._adapter.notifyDataSetChanged();
                }
            });
        }
    }

    private class OnItemClickListenerImpl implements AdapterView.OnItemClickListener {
        private OnItemClickListenerImpl() {
        }

        @Override // android.widget.AdapterView.OnItemClickListener
        public void onItemClick(AdapterView<?> adapterView, View view, int i, long j) {
            final LeDeviceListAdapter.Item device = BleScanController.this._adapter.getDevice(i);
            TreeNode treeNodeCurdev = UtilsField.curdev();
            if (BLESend.isConnected()) {
                return;
            }
            if (!UtilsApp.gsAppCfg().get("application.sys.ble_bind").equals("1")) {
                if (!UtilsApp.gsAppCfg().get("application.sys.ble_manual").equals("1")) {
                    if (treeNodeCurdev == null) {
                        return;
                    }
                    AlertDialog.Builder builder = new AlertDialog.Builder(BleScanController.this.getContext());
                    builder.setIcon(R.drawable.ic_dialog_info).setTitle(Lang.get("lang.sys.code.EC0182")).setNegativeButton(Lang.get("lang.common.keys.cancel"), (DialogInterface.OnClickListener) null);
                    builder.setPositiveButton(Lang.get("lang.common.keys.connect"), new DialogInterface.OnClickListener() { // from class: com.hyll.Controller.BleScanController.OnItemClickListenerImpl.2
                        @Override // android.content.DialogInterface.OnClickListener
                        public void onClick(DialogInterface dialogInterface, int i2) {
                            BluetoothControl.disconnect();
                            BLESend.setConnect(false);
                            UtilsVar.setBTMac(UtilsField.tid(), device.mac);
                            BluetoothControl.connect(device.mac);
                            MyApplication.getInstance().setBleCallback(null);
                            ControllerHelper.popControler(true);
                        }
                    });
                    builder.show();
                    return;
                }
                if (treeNodeCurdev == null) {
                    return;
                }
                final EditText editText = new EditText(BleScanController.this.getContext());
                editText.setInputType(TreeNode.stringValue);
                AlertDialog.Builder builder2 = new AlertDialog.Builder(BleScanController.this.getContext());
                builder2.setTitle(Lang.get("lang.ble.conn.setmsg")).setIcon(R.drawable.ic_dialog_info).setView(editText).setNegativeButton(Lang.get("lang.common.keys.cancel"), (DialogInterface.OnClickListener) null);
                builder2.setPositiveButton(Lang.get("lang.common.keys.ok"), new DialogInterface.OnClickListener() { // from class: com.hyll.Controller.BleScanController.OnItemClickListenerImpl.1
                    @Override // android.content.DialogInterface.OnClickListener
                    public void onClick(DialogInterface dialogInterface, int i2) {
                        String string = editText.getText().toString();
                        String str = device.display;
                        String str2 = device.mac;
                        if (string.length() < 6) {
                            UtilsDialog.showAlert("lang.ble.alert.paswd_les6", (Handler) null);
                            return;
                        }
                        long jCurrentTimeMillis = System.currentTimeMillis() / 1000;
                        TreeNode treeNodeCurdev2 = UtilsField.curdev();
                        treeNodeCurdev2.set("ble_mac", str2);
                        if (UtilsApp.gsAppCfg().get("application.sys.ble_output").equals("none")) {
                            treeNodeCurdev2.set("bld_paswd", string);
                        } else {
                            treeNodeCurdev2.set("bld_paswd", UtilsBt.getPaswd(string));
                        }
                        UtilsField.saveDevs();
                        BluetoothControl.disconnect();
                        BLESend.setConnect(false);
                        MyApplication.getInstance().setBleCallback(null);
                        ConfigActivity.topActivity().popController(true);
                    }
                });
                builder2.show();
                return;
            }
            if (device == null) {
                if (UtilsApp.gsAppCfg().get("application.sys.ofble_dtype").isEmpty()) {
                    return;
                }
                String str = device.display;
                String str2 = device.mac;
                UtilsApp.gsSwap().set("ble.bt_name", str);
                UtilsApp.gsSwap().set("ble.bt_mac", str2);
                UtilsApp.gsSwap().set("ble.bt_dtype", UtilsApp.gsAppCfg().get("application.sys.ofble_dtype"));
                CmdHelper.callAction("actions.ble.bind_ble", -1, "");
                return;
            }
            String devType = UtilsField.getDevType(treeNodeCurdev);
            if (devType.startsWith("ASD")) {
                String str3 = device.display;
                String str4 = device.mac;
                UtilsApp.gsSwap().set("ble.bt_name", str3);
                UtilsApp.gsSwap().set("ble.bt_mac", str4);
                CmdHelper.callAction("actions.ble.bind_ble", -1, "");
                return;
            }
            if (Distribute.isJBS() && devType.startsWith("YZ")) {
                String str5 = device.display;
                String str6 = device.mac;
                UtilsApp.gsSwap().set("ble.bt_name", str5);
                UtilsApp.gsSwap().set("ble.bt_mac", str6);
                CmdHelper.callAction("actions.ble.bind_ble", -1, "");
            }
        }
    }

    static class ViewHolder {
        TextView deviceAddress;
        TextView deviceName;
        TextView textView1;
        TextView textView2;

        ViewHolder() {
        }
    }

    private class LeDeviceListAdapter extends BaseAdapter {
        private ArrayList<Item> mLeDevices = new ArrayList<>();
        private LayoutInflater mInflator = ConfigActivity.topActivity().getLayoutInflater();

        @Override // android.widget.Adapter
        public long getItemId(int i) {
            return i;
        }

        class Item {
            String display;
            String mac;
            String name;

            public Item(String str, String str2, String str3) {
                this.name = str;
                this.display = str3;
                this.mac = str2;
            }
        }

        public LeDeviceListAdapter() {
        }

        /* JADX WARN: Removed duplicated region for block: B:22:0x0086  */
        /*
            Code decompiled incorrectly, please refer to instructions dump.
            To view partially-correct code enable 'Show inconsistent code' option in preferences
        */
        public void addDevice(java.lang.String r4, java.lang.String r5) {
            /*
                r3 = this;
                if (r4 != 0) goto L3
                return
            L3:
                java.util.ArrayList<com.hyll.Controller.BleScanController$LeDeviceListAdapter$Item> r0 = r3.mLeDevices
                java.util.Iterator r0 = r0.iterator()
            L9:
                boolean r1 = r0.hasNext()
                if (r1 == 0) goto L22
                java.lang.Object r1 = r0.next()
                com.hyll.Controller.BleScanController$LeDeviceListAdapter$Item r1 = (com.hyll.Controller.BleScanController.LeDeviceListAdapter.Item) r1
                java.lang.String r2 = r1.mac
                if (r2 == 0) goto L9
                java.lang.String r1 = r1.mac
                boolean r1 = r1.equals(r5)
                if (r1 == 0) goto L9
                return
            L22:
                java.lang.String r0 = com.hyll.Utils.UtilsField.tid()
                boolean r0 = r4.equals(r0)
                if (r0 != 0) goto L36
                java.lang.String r0 = com.hyll.Utils.UtilsField.mac()
                boolean r0 = r5.equals(r0)
                if (r0 == 0) goto L86
            L36:
                boolean r0 = com.hyll.ble.BLESend.isValid()
                java.lang.String r1 = ")"
                java.lang.String r2 = "("
                if (r0 == 0) goto L60
                java.lang.StringBuilder r0 = new java.lang.StringBuilder
                r0.<init>()
                java.lang.StringBuilder r0 = r0.append(r4)
                java.lang.StringBuilder r0 = r0.append(r2)
                java.lang.String r2 = "lang.device.dict.bt.1"
                java.lang.String r2 = com.hyll.Utils.Lang.get(r2)
                java.lang.StringBuilder r0 = r0.append(r2)
                java.lang.StringBuilder r0 = r0.append(r1)
                java.lang.String r0 = r0.toString()
                goto L87
            L60:
                boolean r0 = com.hyll.ble.BLESend.isConnected()
                if (r0 == 0) goto L86
                java.lang.StringBuilder r0 = new java.lang.StringBuilder
                r0.<init>()
                java.lang.StringBuilder r0 = r0.append(r4)
                java.lang.StringBuilder r0 = r0.append(r2)
                java.lang.String r2 = "lang.device.dict.bt.2"
                java.lang.String r2 = com.hyll.Utils.Lang.get(r2)
                java.lang.StringBuilder r0 = r0.append(r2)
                java.lang.StringBuilder r0 = r0.append(r1)
                java.lang.String r0 = r0.toString()
                goto L87
            L86:
                r0 = r4
            L87:
                java.util.ArrayList<com.hyll.Controller.BleScanController$LeDeviceListAdapter$Item> r1 = r3.mLeDevices
                com.hyll.Controller.BleScanController$LeDeviceListAdapter$Item r2 = new com.hyll.Controller.BleScanController$LeDeviceListAdapter$Item
                r2.<init>(r0, r5, r4)
                r1.add(r2)
                return
            */
            throw new UnsupportedOperationException("Method not decompiled: com.hyll.Controller.BleScanController.LeDeviceListAdapter.addDevice(java.lang.String, java.lang.String):void");
        }

        public Item getDevice(int i) {
            return this.mLeDevices.get(i);
        }

        public void clear() {
            this.mLeDevices.clear();
        }

        @Override // android.widget.Adapter
        public int getCount() {
            return this.mLeDevices.size();
        }

        @Override // android.widget.Adapter
        public Object getItem(int i) {
            return this.mLeDevices.get(i);
        }

        @Override // android.widget.Adapter
        public View getView(int i, View view, ViewGroup viewGroup) {
            ViewHolder viewHolder;
            if (view == null) {
                view = this.mInflator.inflate(com.hyll.cyhy2.R.layout.listitem_device, (ViewGroup) null);
                viewHolder = new ViewHolder();
                viewHolder.deviceAddress = (TextView) view.findViewById(com.hyll.cyhy2.R.id.device_address);
                viewHolder.deviceName = (TextView) view.findViewById(com.hyll.cyhy2.R.id.device_name);
                viewHolder.textView1 = (TextView) view.findViewById(com.hyll.cyhy2.R.id.textView1);
                viewHolder.textView2 = (TextView) view.findViewById(com.hyll.cyhy2.R.id.textView2);
                view.setTag(viewHolder);
                viewHolder.textView1.setText(Lang.get("lang.ble.info.name"));
                viewHolder.textView2.setText(Lang.get("lang.ble.info.addr"));
                if (BleScanController.this._tcolor != null && !BleScanController.this._tcolor.isEmpty()) {
                    viewHolder.deviceAddress.setTextColor(DensityUtil.getArgb(BleScanController.this._tcolor));
                    viewHolder.deviceName.setTextColor(DensityUtil.getArgb(BleScanController.this._tcolor));
                    viewHolder.deviceName.setText("");
                    viewHolder.deviceAddress.setText("");
                    ((TextView) view.findViewById(com.hyll.cyhy2.R.id.textView1)).setTextColor(DensityUtil.getArgb(BleScanController.this._tcolor));
                    ((TextView) view.findViewById(com.hyll.cyhy2.R.id.textView2)).setTextColor(DensityUtil.getArgb(BleScanController.this._tcolor));
                }
            } else {
                viewHolder = (ViewHolder) view.getTag();
            }
            Item item = this.mLeDevices.get(i);
            String str = item.name;
            if (str != null && str.length() > 0) {
                viewHolder.deviceName.setText(str);
            } else {
                viewHolder.deviceName.setText(com.hyll.cyhy2.R.string.unknown_device);
            }
            viewHolder.deviceAddress.setText(item.mac);
            return view;
        }
    }
}
