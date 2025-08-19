package com.hyll.Controller;

import android.R;
import android.app.AlertDialog;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.content.Context;
import android.content.DialogInterface;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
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
import com.alipay.sdk.m.l.c;
import com.hyll.Activity.MainActivity;
import com.hyll.Utils.DensityUtil;
import com.hyll.Utils.Hex;
import com.hyll.Utils.Lang;
import com.hyll.Utils.MyApplication;
import com.hyll.Utils.SpUtil;
import com.hyll.Utils.TreeNode;
import com.hyll.Utils.Utils;
import com.hyll.Utils.UtilsApp;
import com.hyll.Utils.UtilsBt;
import com.hyll.Utils.UtilsField;
import com.hyll.ViewCreator.IViewCreator;
import com.hyll.ViewCreator.ViewHelper;
import com.hyll.ble.BLESend;
import com.hyll.ble.BleHelper;
import com.hyll.ble.BluetoothControl;
import com.hyll.export.UtilsDialog;
import java.lang.reflect.Method;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import javax.crypto.NoSuchPaddingException;

/* loaded from: classes2.dex */
public class BleConnController extends ConfigController implements MyApplication.BleCallback {
    private LeDeviceListAdapter _adapter;
    protected MyApplication _app;
    protected View _baseView;
    protected String _btmac;
    protected String _btname;
    protected String _btpaswd;
    protected Context _context;
    protected String _prefix;
    protected RelativeLayout _root;
    protected boolean _setbg;
    protected String _tcolor;
    protected TreeNode _tnode;
    Handler h;
    protected ListView mListView;

    @Override // com.hyll.Controller.ConfigController
    public void refreshData(int i, TreeNode treeNode) {
    }

    public BleConnController(Context context) {
        super(context);
        this._setbg = false;
        this._tcolor = "";
        this._btpaswd = "";
        this._prefix = "";
        this.h = new Handler(Looper.getMainLooper());
        this._context = context;
        if (Build.VERSION.SDK_INT >= 23 && context.checkSelfPermission("android.permission.ACCESS_COARSE_LOCATION") != 0) {
            ConfigActivity.topActivity().requestPermissions(new String[]{"android.permission.ACCESS_COARSE_LOCATION"}, ConfigActivity.RESULT_LOAC);
        }
        BluetoothControl.enableBLE(context);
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
        TreeNode treeNodeCurdev;
        findView();
        initView();
        initFormTitleView();
        setBackground(c.c);
        setTouchBack(this.mListView, false);
        this._prefix = UtilsApp.gsAppCfg().get("application.sys.ble_prefix");
        Utils.canBle(true);
        if ((BLESend.isConnected() || BLESend.isValid()) && (treeNodeCurdev = UtilsField.curdev()) != null) {
            String str = treeNodeCurdev.get("ble_name");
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
    public void viewDidAppear() throws NoSuchMethodException, SecurityException {
        super.viewDidAppear();
        MyApplication.getInstance().setBleCallback(this);
        ViewHelper.updateField(this._vid, UtilsApp.gsSwap().node("nil"));
        UtilsField.setBtOffline(1);
        BluetoothControl.disconnect();
        BLESend.setConnect(false);
        if (BLESend.isConnected() || BLESend.isValid()) {
            addBle(UtilsApp.gsBtCtrl().mBluetoothLeService.mTid, UtilsApp.gsBtCtrl().mBluetoothLeService.mAddr, 0);
        }
        checkClassic();
    }

    @Override // com.hyll.Controller.ConfigController
    public void viewDidDisappear() {
        super.viewDidDisappear();
        MyApplication.getInstance().setBleCallback(null);
        UtilsField.setBtOffline(1);
    }

    public void checkClassic() throws NoSuchMethodException, SecurityException {
        UtilsField.devices().enumerator(-1);
        BluetoothAdapter defaultAdapter = BluetoothAdapter.getDefaultAdapter();
        try {
            Method declaredMethod = BluetoothAdapter.class.getDeclaredMethod("getConnectionState", null);
            declaredMethod.setAccessible(true);
            if (((Integer) declaredMethod.invoke(defaultAdapter, null)).intValue() == 2) {
                for (BluetoothDevice bluetoothDevice : defaultAdapter.getBondedDevices()) {
                    if (bluetoothDevice.getName() != null) {
                        Method declaredMethod2 = BluetoothDevice.class.getDeclaredMethod("isConnected", null);
                        declaredMethod.setAccessible(true);
                        if (((Boolean) declaredMethod2.invoke(bluetoothDevice, null)).booleanValue()) {
                            this._adapter.addDevice(bluetoothDevice.getName(), bluetoothDevice.getAddress());
                        }
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override // com.hyll.Utils.MyApplication.BleCallback
    public void addBle(final String str, final String str2, int i) {
        if (str == null || str.isEmpty()) {
            return;
        }
        if (this._prefix.isEmpty() || str.startsWith(this._prefix)) {
            ConfigActivity.topActivity().runOnUiThread(new Runnable() { // from class: com.hyll.Controller.BleConnController.1
                @Override // java.lang.Runnable
                public void run() throws NoSuchMethodException, SecurityException {
                    try {
                        BleConnController.this._adapter.addDevice(str, str2);
                    } catch (Exception unused) {
                    }
                    BleConnController.this.checkClassic();
                    MainActivity.runUiThread(new Runnable() { // from class: com.hyll.Controller.BleConnController.1.1
                        @Override // java.lang.Runnable
                        public void run() {
                            BleConnController.this._adapter.notifyDataSetChanged();
                        }
                    });
                }
            });
        }
    }

    private class OnItemClickListenerImpl implements AdapterView.OnItemClickListener {
        private OnItemClickListenerImpl() {
        }

        @Override // android.widget.AdapterView.OnItemClickListener
        public void onItemClick(AdapterView<?> adapterView, View view, int i, long j) {
            BluetoothDevice remoteDevice;
            LeDeviceListAdapter.Item device = BleConnController.this._adapter.getDevice(i);
            if (device == null) {
                return;
            }
            BleConnController.this._btname = device.display;
            BleConnController.this._btmac = device.mac;
            final EditText editText = new EditText(BleConnController.this.getContext());
            editText.setInputType(TreeNode.stringValue);
            if (UtilsApp.gsAppCfg().get("application.sys.ble_paswd").equals("0")) {
                TreeNode treeNodeNode = UtilsField.devices().node(BleConnController.this._btmac);
                if (BleConnController.this._btname.isEmpty()) {
                    BleConnController bleConnController = BleConnController.this;
                    bleConnController._btname = bleConnController._btmac;
                }
                treeNodeNode.set("tname", BleConnController.this._btname);
                treeNodeNode.set("dev_name", BleConnController.this._btname);
                treeNodeNode.set("tid", BleConnController.this._btmac);
                treeNodeNode.set("mac", BleConnController.this._btmac);
                treeNodeNode.set("dtype", UtilsApp.gsAppCfg().get("application.sys.ble_dtype"));
                Log.e("zwm", "set dtype");
                UtilsField.updateSelMac(BleConnController.this._btmac);
                UtilsField.saveDevs();
                UtilsApp.getCfg().set("tid", BleConnController.this._btmac);
                UtilsApp.getCfg().set("tname", BleConnController.this._btname);
                BluetoothControl.disconnect();
                BLESend.setConnect(false);
                MyApplication.getInstance().setBleCallback(null);
                ConfigActivity.topActivity().popController(true);
                return;
            }
            if (UtilsApp.gsAppCfg().get("application.sys.ble_bond").equals("1")) {
                BleConnController.this._btpaswd = "";
                UtilsApp.gsBtCtrl();
                if (!BluetoothControl.isBound(BleConnController.this._btname)) {
                    try {
                        BluetoothControl.disconnect();
                        BluetoothAdapter defaultAdapter = BluetoothAdapter.getDefaultAdapter();
                        if (defaultAdapter != null && (remoteDevice = defaultAdapter.getRemoteDevice(BleConnController.this._btmac)) != null) {
                            remoteDevice.createBond();
                        }
                        BleConnController.this.checkBoud(System.currentTimeMillis());
                        return;
                    } catch (RuntimeException unused) {
                        return;
                    }
                }
            }
            AlertDialog.Builder builder = new AlertDialog.Builder(BleConnController.this.getContext());
            builder.setTitle(Lang.get("lang.ble.conn.setmsg")).setIcon(R.drawable.ic_dialog_info).setView(editText).setNegativeButton(Lang.get("lang.common.keys.cancel"), (DialogInterface.OnClickListener) null);
            builder.setPositiveButton(Lang.get("lang.common.keys.ok"), new DialogInterface.OnClickListener() { // from class: com.hyll.Controller.BleConnController.OnItemClickListenerImpl.1
                @Override // android.content.DialogInterface.OnClickListener
                public void onClick(DialogInterface dialogInterface, int i2) throws NoSuchPaddingException, NoSuchAlgorithmException, InvalidKeyException, NumberFormatException {
                    BluetoothDevice remoteDevice2;
                    String string = editText.getText().toString();
                    if (string.length() < 6) {
                        UtilsDialog.showAlert("lang.ble.alert.paswd_les6", (Handler) null);
                        return;
                    }
                    if (UtilsApp.gsAppCfg().get("application.sys.ble_bond").equals("1")) {
                        BleConnController.this._btpaswd = string;
                        UtilsApp.gsBtCtrl();
                        if (!BluetoothControl.isBound(BleConnController.this._btname)) {
                            try {
                                BluetoothControl.disconnect();
                                BluetoothAdapter defaultAdapter2 = BluetoothAdapter.getDefaultAdapter();
                                if (defaultAdapter2 != null && (remoteDevice2 = defaultAdapter2.getRemoteDevice(BleConnController.this._btmac)) != null) {
                                    remoteDevice2.createBond();
                                }
                                BleConnController.this.checkBoud(System.currentTimeMillis());
                                return;
                            } catch (RuntimeException unused2) {
                                return;
                            }
                        }
                    }
                    long jCurrentTimeMillis = System.currentTimeMillis() / 1000;
                    if (string.length() == 64) {
                        SpUtil.getInstance().setBtKey(Hex.bytesToHexString((BleConnController.this._btname + "0000000000000000").getBytes()).substring(0, 32));
                        String strDecrypt = BleHelper.decrypt(string);
                        if (strDecrypt.substring(0, 8).equals("61757468")) {
                            strDecrypt.substring(8, 36);
                            Long.parseLong(strDecrypt.substring(36, 50), 16);
                            if (jCurrentTimeMillis - Long.parseLong(strDecrypt.substring(50, 64), 16) > 0) {
                                UtilsDialog.showAlert("lang.ble.alert.auth_exp", (Handler) null);
                                return;
                            }
                        }
                    } else {
                        TreeNode treeNodeDevices = UtilsField.devices();
                        treeNodeDevices.clear();
                        TreeNode treeNodeNode2 = treeNodeDevices.node(BleConnController.this._btmac);
                        if (BleConnController.this._btname.isEmpty()) {
                            BleConnController.this._btname = BleConnController.this._btmac;
                        }
                        treeNodeNode2.set("ble_name", BleConnController.this._btname);
                        treeNodeNode2.set("dev_name", BleConnController.this._btname);
                        treeNodeNode2.set("tid", BleConnController.this._btmac);
                        treeNodeNode2.set("ble_mac", BleConnController.this._btmac);
                        treeNodeNode2.set("mrole", "OgAPAD4A/wH+AP8HDgD/A/8BBwA/5AAAPwC9AgcADwAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA==");
                        treeNodeNode2.set("dtype", UtilsApp.gsAppCfg().get("application.sys.ble_dtype"));
                        Log.e("zwm", "BleConnController set dtype");
                        if (UtilsApp.gsAppCfg().get("application.sys.ble_drole").isEmpty()) {
                            treeNodeNode2.set("drole", "fqDAEADAChXSDAwAAAAAAAAAAABMABEoAAAFABAAmQMAAAAAPwAyAAwAMgAAAAAAAAAAAAAAAAAAAAAAAAAAAA==");
                        } else {
                            treeNodeNode2.set("drole", UtilsApp.gsAppCfg().get("application.sys.ble_drole"));
                        }
                        UtilsField.updateSelMac(BleConnController.this._btmac);
                        if (UtilsApp.gsAppCfg().get("application.sys.ble_output").equals("none")) {
                            treeNodeNode2.set("bld_paswd", string);
                            UtilsBt.setString("paswd", string);
                        } else {
                            UtilsBt.setPaswd(string);
                            treeNodeNode2.set("bld_paswd", UtilsBt.getPaswd(string));
                            UtilsBt.setString("paswd", UtilsBt.getPaswd(string));
                        }
                        UtilsBt.setBTName(BleConnController.this._btname);
                        UtilsBt.setBTMac(BleConnController.this._btmac);
                        UtilsField.saveDevs();
                        UtilsApp.getCfg().set("tid", BleConnController.this._btmac);
                        UtilsApp.getCfg().set("tname", BleConnController.this._btname);
                        BluetoothControl.disconnect();
                        BLESend.setConnect(false);
                        MyApplication.getInstance().setBleCallback(null);
                    }
                    ConfigActivity.topActivity().popController(true);
                }
            });
            builder.show();
        }
    }

    static class ViewHolder {
        TextView deviceAddress;
        TextView deviceName;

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
                java.util.ArrayList<com.hyll.Controller.BleConnController$LeDeviceListAdapter$Item> r0 = r3.mLeDevices
                java.util.Iterator r0 = r0.iterator()
            L9:
                boolean r1 = r0.hasNext()
                if (r1 == 0) goto L22
                java.lang.Object r1 = r0.next()
                com.hyll.Controller.BleConnController$LeDeviceListAdapter$Item r1 = (com.hyll.Controller.BleConnController.LeDeviceListAdapter.Item) r1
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
                java.util.ArrayList<com.hyll.Controller.BleConnController$LeDeviceListAdapter$Item> r1 = r3.mLeDevices
                com.hyll.Controller.BleConnController$LeDeviceListAdapter$Item r2 = new com.hyll.Controller.BleConnController$LeDeviceListAdapter$Item
                r2.<init>(r0, r5, r4)
                r1.add(r2)
                return
            */
            throw new UnsupportedOperationException("Method not decompiled: com.hyll.Controller.BleConnController.LeDeviceListAdapter.addDevice(java.lang.String, java.lang.String):void");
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
                TextView textView = (TextView) view.findViewById(com.hyll.cyhy2.R.id.textView1);
                TextView textView2 = (TextView) view.findViewById(com.hyll.cyhy2.R.id.textView2);
                textView.setText(Lang.get("lang.ble.info.name"));
                textView2.setText(Lang.get("lang.ble.info.addr"));
                view.setTag(viewHolder);
                if (BleConnController.this._tcolor != null && !BleConnController.this._tcolor.isEmpty()) {
                    viewHolder.deviceAddress.setTextColor(DensityUtil.getArgb(BleConnController.this._tcolor));
                    viewHolder.deviceName.setTextColor(DensityUtil.getArgb(BleConnController.this._tcolor));
                    ((TextView) view.findViewById(com.hyll.cyhy2.R.id.textView1)).setTextColor(DensityUtil.getArgb(BleConnController.this._tcolor));
                    ((TextView) view.findViewById(com.hyll.cyhy2.R.id.textView2)).setTextColor(DensityUtil.getArgb(BleConnController.this._tcolor));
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

    void checkBoud(final long j) {
        UtilsApp.gsBtCtrl();
        if (BluetoothControl.isBound(this._btname)) {
            bindBle();
            ControllerHelper.popControler(true);
        } else if (System.currentTimeMillis() - j < 38000) {
            this.h.postDelayed(new Runnable() { // from class: com.hyll.Controller.BleConnController.2
                @Override // java.lang.Runnable
                public void run() {
                    BleConnController.this.checkBoud(j);
                }
            }, 1000L);
        }
    }

    void bindBle() {
        TreeNode treeNodeDevices = UtilsField.devices();
        treeNodeDevices.clear();
        TreeNode treeNodeNode = treeNodeDevices.node(this._btmac);
        if (this._btname.isEmpty()) {
            this._btname = this._btmac;
        }
        treeNodeNode.set("ble_name", this._btname);
        treeNodeNode.set("dev_name", this._btname);
        treeNodeNode.set("tid", this._btmac);
        treeNodeNode.set("ble_mac", this._btmac);
        treeNodeNode.set("mrole", "OgAPAD4A/wH+AP8HDgD/A/8BBwA/5AAAPwC9AgcADwAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA==");
        treeNodeNode.set("dtype", UtilsApp.gsAppCfg().get("application.sys.ble_dtype"));
        Log.e("zwm", "BleConnController set dtype");
        if (UtilsApp.gsAppCfg().get("application.sys.ble_drole").isEmpty()) {
            treeNodeNode.set("drole", "fqDAEADAChXSDAwAAAAAAAAAAABMABEoAAAFABAAmQMAAAAAPwAyAAwAMgAAAAAAAAAAAAAAAAAAAAAAAAAAAA==");
        } else {
            treeNodeNode.set("drole", UtilsApp.gsAppCfg().get("application.sys.ble_drole"));
        }
        UtilsField.updateSelMac(this._btmac);
        if (UtilsApp.gsAppCfg().get("application.sys.ble_output").equals("none")) {
            treeNodeNode.set("bld_paswd", this._btpaswd);
            UtilsBt.setString("paswd", this._btpaswd);
        } else {
            UtilsBt.setPaswd(this._btpaswd);
            treeNodeNode.set("bld_paswd", UtilsBt.getPaswd(this._btpaswd));
            UtilsBt.setString("paswd", UtilsBt.getPaswd(this._btpaswd));
        }
        UtilsBt.setBTName(this._btname);
        UtilsBt.setBTMac(this._btmac);
        UtilsField.saveDevs();
        UtilsApp.getCfg().set("tid", this._btmac);
        UtilsApp.getCfg().set("tname", this._btname);
        BluetoothControl.disconnect();
        BLESend.setConnect(false);
        MyApplication.getInstance().setBleCallback(null);
    }
}
