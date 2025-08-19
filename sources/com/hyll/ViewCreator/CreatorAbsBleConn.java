package com.hyll.ViewCreator;

import android.R;
import android.app.AlertDialog;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.content.DialogInterface;
import android.graphics.Rect;
import android.graphics.drawable.ColorDrawable;
import android.os.Handler;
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
import com.hyll.Activity.MainActivity;
import com.hyll.Cmd.ActionMngInput;
import com.hyll.Controller.ConfigActivity;
import com.hyll.Controller.UnLockController;
import com.hyll.Utils.Hex;
import com.hyll.Utils.Lang;
import com.hyll.Utils.MyApplication;
import com.hyll.Utils.SpUtil;
import com.hyll.Utils.TreeNode;
import com.hyll.Utils.UtilsApp;
import com.hyll.Utils.UtilsBt;
import com.hyll.Utils.UtilsField;
import com.hyll.View.MyRelativeLayout;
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
public class CreatorAbsBleConn extends IViewCreator implements MyApplication.BleCallback {
    private LeDeviceListAdapter _adapter;
    protected String _btmac;
    protected String _btname;
    int _idx;
    ListView _view;
    protected boolean _setbg = false;
    protected String _tcolor = "";
    protected String _prefix = "";

    @Override // com.hyll.ViewCreator.IViewCreator
    public String getLabel() {
        return null;
    }

    public void refreshData(int i, TreeNode treeNode) {
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public boolean setField(TreeNode treeNode) {
        return true;
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public boolean updateField(TreeNode treeNode) {
        return true;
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

    @Override // com.hyll.ViewCreator.IViewCreator
    public int create(int i, MyRelativeLayout myRelativeLayout, TreeNode treeNode, Rect rect, float f) {
        super.create(i, myRelativeLayout, treeNode, rect, f);
        this._idx = i;
        ListView listView = new ListView(myRelativeLayout.getContext());
        this._view = listView;
        this._gv = listView;
        this._prect = new Rect(rect);
        this._node = treeNode;
        this._parent = myRelativeLayout;
        initSize();
        RelativeLayout.LayoutParams layoutParams = new RelativeLayout.LayoutParams(-1, -1);
        layoutParams.leftMargin = (int) this.il;
        layoutParams.topMargin = (int) this.it;
        layoutParams.width = (int) this.iw;
        layoutParams.height = (int) this.ih;
        if (!treeNode.get("visibile.default").equals("1")) {
            this._view.setVisibility(8);
        }
        styleListBackground(this._view, null);
        this._view.setPadding(5, 5, 5, 5);
        this._view.setDivider(new ColorDrawable(0));
        LeDeviceListAdapter leDeviceListAdapter = new LeDeviceListAdapter();
        this._adapter = leDeviceListAdapter;
        this._view.setAdapter((ListAdapter) leDeviceListAdapter);
        if (!this._node.get("bindid").equals("1")) {
            this._view.setOnItemClickListener(new OnItemClickListenerImpl());
        }
        myRelativeLayout.addView(this._view, layoutParams);
        MyApplication.getInstance().setBleCallback(this);
        return 0;
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public void viewDidAppear() throws NoSuchMethodException, SecurityException {
        super.viewDidAppear();
        MyApplication.getInstance().setBleCallback(this);
        if (BLESend.isConnected() || BLESend.isValid()) {
            addBle(UtilsApp.gsBtCtrl().mBluetoothLeService.mTid, UtilsApp.gsBtCtrl().mBluetoothLeService.mAddr, 0);
        }
        checkClassic();
    }

    @Override // com.hyll.ViewCreator.IViewCreator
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
            ConfigActivity.topActivity().runOnUiThread(new Runnable() { // from class: com.hyll.ViewCreator.CreatorAbsBleConn.1
                @Override // java.lang.Runnable
                public void run() throws NoSuchMethodException, SecurityException {
                    try {
                        CreatorAbsBleConn.this._adapter.addDevice(str, str2);
                    } catch (Exception unused) {
                    }
                    CreatorAbsBleConn.this.checkClassic();
                    CreatorAbsBleConn.this._adapter.notifyDataSetChanged();
                }
            });
        }
    }

    private class OnItemClickListenerImpl implements AdapterView.OnItemClickListener {
        private OnItemClickListenerImpl() {
        }

        @Override // android.widget.AdapterView.OnItemClickListener
        public void onItemClick(AdapterView<?> adapterView, View view, int i, long j) {
            CreatorAbsBleConn.this.onClickBle(i);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onClickBle(int i) {
        TreeNode treeNodeCurdev = UtilsField.curdev();
        LeDeviceListAdapter.Item device = this._adapter.getDevice(i);
        if (device == null || treeNodeCurdev == null) {
            return;
        }
        UtilsField.getDevType(treeNodeCurdev);
        this._btname = device.display;
        this._btmac = device.mac;
        final EditText editText = new EditText(this._parent.getContext());
        editText.setInputType(TreeNode.stringValue);
        if (this._node.get(UnLockController.MODE).equals("scan")) {
            AlertDialog.Builder builder = new AlertDialog.Builder(this._parent.getContext());
            builder.setTitle(Lang.get("lang.ble.alert.blesconn.message")).setIcon(R.drawable.ic_dialog_info).setNegativeButton(Lang.get("lang.common.keys.cancel"), (DialogInterface.OnClickListener) null);
            builder.setPositiveButton(Lang.get("lang.ble.alert.blesconn.button1"), new DialogInterface.OnClickListener() { // from class: com.hyll.ViewCreator.CreatorAbsBleConn.2
                @Override // android.content.DialogInterface.OnClickListener
                public void onClick(DialogInterface dialogInterface, int i2) {
                    BluetoothControl.connect(CreatorAbsBleConn.this._btmac);
                    ActionMngInput.closeWnd();
                }
            });
            builder.show();
            return;
        }
        if (UtilsApp.gsAppCfg().get("application.sys.ble_paswd").equals("0")) {
            TreeNode treeNodeNode = UtilsField.devices().node(this._btmac);
            if (this._btname.isEmpty()) {
                this._btname = this._btmac;
            }
            treeNodeNode.set("tname", this._btname);
            treeNodeNode.set("dev_name", this._btname);
            treeNodeNode.set("tid", this._btmac);
            treeNodeNode.set("mac", this._btmac);
            treeNodeNode.set("dtype", UtilsApp.gsAppCfg().get("application.sys.ble_dtype"));
            Log.e("zwm", "CreatorAbsBleConn set dtype");
            UtilsField.updateSelMac(this._btmac);
            UtilsField.saveDevs();
            UtilsApp.getCfg().set("tid", this._btmac);
            UtilsApp.getCfg().set("tname", this._btname);
            BluetoothControl.disconnect();
            BLESend.setConnect(false);
            MyApplication.getInstance().setBleCallback(null);
            ActionMngInput.closeWnd();
            return;
        }
        AlertDialog.Builder builder2 = new AlertDialog.Builder(this._parent.getContext());
        builder2.setTitle(Lang.get("lang.ble.conn.setmsg")).setIcon(R.drawable.ic_dialog_info).setView(editText).setNegativeButton(Lang.get("lang.common.keys.cancel"), (DialogInterface.OnClickListener) null);
        builder2.setPositiveButton(Lang.get("lang.common.keys.ok"), new DialogInterface.OnClickListener() { // from class: com.hyll.ViewCreator.CreatorAbsBleConn.3
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialogInterface, int i2) throws NoSuchPaddingException, NoSuchAlgorithmException, InvalidKeyException, NumberFormatException {
                String string = editText.getText().toString();
                if (string.length() < 6) {
                    UtilsDialog.showAlert("lang.ble.alert.paswd_les6", (Handler) null);
                    return;
                }
                long jCurrentTimeMillis = System.currentTimeMillis() / 1000;
                if (string.length() == 64) {
                    SpUtil.getInstance().setBtKey(Hex.bytesToHexString((CreatorAbsBleConn.this._btname + "0000000000000000").getBytes()).substring(0, 32));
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
                    TreeNode treeNodeNode2 = treeNodeDevices.node(CreatorAbsBleConn.this._btmac);
                    if (CreatorAbsBleConn.this._btname.isEmpty()) {
                        CreatorAbsBleConn creatorAbsBleConn = CreatorAbsBleConn.this;
                        creatorAbsBleConn._btname = creatorAbsBleConn._btmac;
                    }
                    treeNodeNode2.set("ble_name", CreatorAbsBleConn.this._btname);
                    treeNodeNode2.set("dev_name", CreatorAbsBleConn.this._btname);
                    treeNodeNode2.set("tid", CreatorAbsBleConn.this._btmac);
                    treeNodeNode2.set("ble_mac", CreatorAbsBleConn.this._btmac);
                    treeNodeNode2.set("mrole", "OgAPAD4A/wH+AP8HDgD/A/8BBwA/5AAAPwC9AgcADwAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA==");
                    treeNodeNode2.set("drole", "fqDAEADAChXSDAwAAAAAAAAAAABMABEoAAAFABAAmQMAAAAAPwAyAAwAMgAAAAAAAAAAAAAAAAAAAAAAAAAAAA==");
                    treeNodeNode2.set("dtype", UtilsApp.gsAppCfg().get("application.sys.ble_dtype"));
                    Log.e("zwm", "CreatorAbsBleConn set dtype");
                    UtilsField.updateSelMac(CreatorAbsBleConn.this._btmac);
                    if (UtilsApp.gsAppCfg().get("application.sys.ble_output").equals("none")) {
                        treeNodeNode2.set("bld_paswd", string);
                    } else {
                        UtilsBt.setPaswd(string);
                        treeNodeNode2.set("bld_paswd", UtilsBt.getPaswd(string));
                    }
                    UtilsField.saveDevs();
                    UtilsApp.getCfg().set("tid", CreatorAbsBleConn.this._btmac);
                    UtilsApp.getCfg().set("tname", CreatorAbsBleConn.this._btname);
                    BluetoothControl.disconnect();
                    BLESend.setConnect(false);
                    MyApplication.getInstance().setBleCallback(null);
                }
                ActionMngInput.closeWnd();
            }
        });
        builder2.show();
    }

    static class ViewHolder {
        TextView deviceAddress;
        TextView deviceName;
        public MyRelativeLayout layout;
        public int vid = -1;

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
                java.util.ArrayList<com.hyll.ViewCreator.CreatorAbsBleConn$LeDeviceListAdapter$Item> r0 = r3.mLeDevices
                java.util.Iterator r0 = r0.iterator()
            L9:
                boolean r1 = r0.hasNext()
                if (r1 == 0) goto L22
                java.lang.Object r1 = r0.next()
                com.hyll.ViewCreator.CreatorAbsBleConn$LeDeviceListAdapter$Item r1 = (com.hyll.ViewCreator.CreatorAbsBleConn.LeDeviceListAdapter.Item) r1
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
                java.util.ArrayList<com.hyll.ViewCreator.CreatorAbsBleConn$LeDeviceListAdapter$Item> r1 = r3.mLeDevices
                com.hyll.ViewCreator.CreatorAbsBleConn$LeDeviceListAdapter$Item r2 = new com.hyll.ViewCreator.CreatorAbsBleConn$LeDeviceListAdapter$Item
                r2.<init>(r0, r5, r4)
                r1.add(r2)
                return
            */
            throw new UnsupportedOperationException("Method not decompiled: com.hyll.ViewCreator.CreatorAbsBleConn.LeDeviceListAdapter.addDevice(java.lang.String, java.lang.String):void");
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
            Rect rect = new Rect();
            if (view == null) {
                String str = CreatorAbsBleConn.this._node.get("cell_widget");
                if (str.isEmpty()) {
                    return this.mInflator.inflate(com.hyll.cyhy2.R.layout.fragment_table_panel, (ViewGroup) null);
                }
                TreeNode treeNodeNode = CreatorAbsBleConn.this._widget.node(str);
                viewHolder = new ViewHolder();
                View viewInflate = this.mInflator.inflate(com.hyll.cyhy2.R.layout.fragment_table_panel, (ViewGroup) null);
                viewHolder.layout = (MyRelativeLayout) viewInflate.findViewById(com.hyll.cyhy2.R.id.layout);
                viewHolder.layout._iw = ConfigActivity._width;
                viewHolder.layout._iw = MainActivity._mainAct.pushRect().width();
                if (treeNodeNode.getInt("width") == 0 || treeNodeNode.getInt("width") == 0) {
                    viewHolder.layout._vw = 750.0f;
                    viewHolder.layout._vh = 300.0f;
                    viewHolder.layout._ih = (int) ((viewHolder.layout._vh * viewHolder.layout._iw) / viewHolder.layout._vw);
                } else {
                    viewHolder.layout._vw = treeNodeNode.getInt("width");
                    viewHolder.layout._vh = treeNodeNode.getInt("height");
                    viewHolder.layout._ih = (int) ((viewHolder.layout._vh * viewHolder.layout._iw) / viewHolder.layout._vw);
                }
                viewHolder.vid = ViewHelper.create(CreatorAbsBleConn.this._widget, treeNodeNode, viewHolder.layout, rect);
                viewInflate.setTag(viewHolder);
                IViewCreator creator = ViewHelper.getCreator(viewHolder.vid, "conn");
                if (creator != null) {
                    View view2 = creator.getView();
                    view2.setClickable(true);
                    view2.setOnClickListener(CreatorAbsBleConn.this.new MyOnClickListener(i));
                }
                IViewCreator creator2 = ViewHelper.getCreator(viewHolder.vid, "name");
                if (creator2 != null) {
                    viewHolder.deviceName = (TextView) creator2.getView();
                }
                IViewCreator creator3 = ViewHelper.getCreator(viewHolder.vid, "addr");
                if (creator3 != null) {
                    viewHolder.deviceAddress = (TextView) creator3.getView();
                }
                view = viewInflate;
            } else {
                viewHolder = (ViewHolder) view.getTag();
            }
            IViewCreator creator4 = ViewHelper.getCreator(viewHolder.vid, "conn");
            if (creator4 != null) {
                View view3 = creator4.getView();
                view3.setClickable(true);
                view3.setOnClickListener(CreatorAbsBleConn.this.new MyOnClickListener(i));
            }
            Item item = this.mLeDevices.get(i);
            String str2 = item.name;
            if (viewHolder.deviceName != null) {
                if (str2 != null && str2.length() > 0) {
                    viewHolder.deviceName.setText(str2);
                } else {
                    viewHolder.deviceName.setText(com.hyll.cyhy2.R.string.unknown_device);
                }
            }
            if (viewHolder.deviceAddress != null) {
                viewHolder.deviceAddress.setText(item.mac);
            }
            return view;
        }
    }

    class MyOnClickListener implements View.OnClickListener {
        public int sidx;

        MyOnClickListener(int i) {
            this.sidx = i;
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            CreatorAbsBleConn.this.onClickBle(this.sidx);
        }
    }
}
