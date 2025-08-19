package com.hyll.Controller;

import android.R;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.res.Resources;
import android.os.Build;
import android.os.Handler;
import android.util.Log;
import com.hyll.Activity.MainActivity;
import com.hyll.Activity.PushActivity;
import com.hyll.Cmd.CmdHelper;
import com.hyll.Utils.DateTime;
import com.hyll.Utils.MyApplication;
import com.hyll.Utils.TreeNode;
import com.hyll.Utils.UtilsApp;
import com.hyll.Utils.UtilsField;
import com.hyll.Utils.UtilsTips;
import com.hyll.ble.BluetoothControl;
import com.hyll.export.UtilsVar;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import kotlinx.coroutines.DebugKt;

/* loaded from: classes2.dex */
public class ControllerHelper {
    public static String _skin;
    public static TreeMap<String, CfgCreator> _creators = new TreeMap<>();
    public static Set<ConfigController> _update = new HashSet();
    public static Set<ConfigController> _notify = new HashSet();
    public static List<ConfigActivity> _stack = new ArrayList();
    public static ControllerHelper gsch = new ControllerHelper();
    public static long _devwakeup = 0;
    public static long _sendwakeup = 0;
    private static Map<Integer, TreeNode> _vwidgets = new TreeMap();

    public interface CfgCreator {
        ConfigController newObject(Context context);
    }

    public static void checkWakeUp() {
    }

    public static void resetStack(ConfigActivity configActivity) {
        _stack.clear();
        _stack.add(configActivity);
        ConfigActivity._topActivity = _stack.get(r1.size() - 1);
    }

    public static void checkTop(ConfigActivity configActivity) {
        if (_stack.size() > 0) {
            if (_stack.get(r0.size() - 1).equals(configActivity)) {
                return;
            }
            showActivity(configActivity);
        }
    }

    public static void showActivity(ConfigActivity configActivity) {
        _stack.add(configActivity);
        ConfigActivity._topActivity = _stack.get(r1.size() - 1);
    }

    public static void finishActivity(ConfigActivity configActivity) {
        int size = _stack.size() - 1;
        while (size >= 0 && !_stack.get(size).equals(configActivity)) {
            size--;
        }
        if (size > 0) {
            int size2 = _stack.size() - 1;
            while (true) {
                if (size2 < 0) {
                    break;
                }
                unregNotify(_stack.get(size2)._ctrl);
                unregUpdate(_stack.get(size2)._ctrl);
                if (_stack.get(size2).equals(configActivity)) {
                    _stack.remove(size2);
                    break;
                } else {
                    _stack.remove(size2);
                    size2--;
                }
            }
        }
        if (_stack.size() > 0) {
            ConfigActivity._topActivity = _stack.get(r2.size() - 1);
        } else {
            ConfigActivity._topActivity = MainActivity._mainAct;
        }
    }

    public static void showMain() throws Resources.NotFoundException {
        if (_stack.size() > 0) {
            _stack.get(r0.size() - 1).showMain();
        }
    }

    public static void onLogin() throws Resources.NotFoundException {
        if (ConfigActivity._topActivity != null) {
            ConfigActivity._topActivity.removeWidget();
        }
    }

    public static void setWidget(int i, TreeNode treeNode) {
        _vwidgets.put(Integer.valueOf(i), treeNode);
    }

    public static TreeNode getWidget(int i) {
        if (_vwidgets.get(Integer.valueOf(i)) != null) {
            return _vwidgets.get(Integer.valueOf(i));
        }
        return null;
    }

    static void init() {
        if (_creators.isEmpty()) {
            _creators.put("AddressController", new CfgCreator() { // from class: com.hyll.Controller.ControllerHelper.1
                @Override // com.hyll.Controller.ControllerHelper.CfgCreator
                public ConfigController newObject(Context context) {
                    return new AddressController(context);
                }
            });
            _creators.put("VeclListController", new CfgCreator() { // from class: com.hyll.Controller.ControllerHelper.2
                @Override // com.hyll.Controller.ControllerHelper.CfgCreator
                public ConfigController newObject(Context context) {
                    return new VeclListController(context);
                }
            });
            _creators.put("TabAcctController", new CfgCreator() { // from class: com.hyll.Controller.ControllerHelper.3
                @Override // com.hyll.Controller.ControllerHelper.CfgCreator
                public ConfigController newObject(Context context) {
                    return new TabAcctController(context);
                }
            });
            _creators.put("FormAcctController", new CfgCreator() { // from class: com.hyll.Controller.ControllerHelper.4
                @Override // com.hyll.Controller.ControllerHelper.CfgCreator
                public ConfigController newObject(Context context) {
                    return new FormAcctController(context);
                }
            });
            _creators.put("TabItemController", new CfgCreator() { // from class: com.hyll.Controller.ControllerHelper.5
                @Override // com.hyll.Controller.ControllerHelper.CfgCreator
                public ConfigController newObject(Context context) {
                    return new TabItemController(context);
                }
            });
            _creators.put("DebugController", new CfgCreator() { // from class: com.hyll.Controller.ControllerHelper.6
                @Override // com.hyll.Controller.ControllerHelper.CfgCreator
                public ConfigController newObject(Context context) {
                    return new FormController(context);
                }
            });
            _creators.put("AnionController", new CfgCreator() { // from class: com.hyll.Controller.ControllerHelper.7
                @Override // com.hyll.Controller.ControllerHelper.CfgCreator
                public ConfigController newObject(Context context) {
                    return new AnionController(context);
                }
            });
            _creators.put("BleConAnionController", new CfgCreator() { // from class: com.hyll.Controller.ControllerHelper.8
                @Override // com.hyll.Controller.ControllerHelper.CfgCreator
                public ConfigController newObject(Context context) {
                    return new BleConAnionController(context);
                }
            });
            _creators.put("FormController", new CfgCreator() { // from class: com.hyll.Controller.ControllerHelper.9
                @Override // com.hyll.Controller.ControllerHelper.CfgCreator
                public ConfigController newObject(Context context) {
                    return new FormController(context);
                }
            });
            _creators.put("PayController", new CfgCreator() { // from class: com.hyll.Controller.ControllerHelper.10
                @Override // com.hyll.Controller.ControllerHelper.CfgCreator
                public ConfigController newObject(Context context) {
                    return new PayController(context);
                }
            });
            _creators.put("FormBtController", new CfgCreator() { // from class: com.hyll.Controller.ControllerHelper.11
                @Override // com.hyll.Controller.ControllerHelper.CfgCreator
                public ConfigController newObject(Context context) {
                    return new FormBtController(context);
                }
            });
            _creators.put("TitleController", new CfgCreator() { // from class: com.hyll.Controller.ControllerHelper.12
                @Override // com.hyll.Controller.ControllerHelper.CfgCreator
                public ConfigController newObject(Context context) {
                    return new TitleController(context);
                }
            });
            _creators.put("PopController", new CfgCreator() { // from class: com.hyll.Controller.ControllerHelper.13
                @Override // com.hyll.Controller.ControllerHelper.CfgCreator
                public ConfigController newObject(Context context) {
                    return new PopController(context);
                }
            });
            _creators.put("FormWebController", new CfgCreator() { // from class: com.hyll.Controller.ControllerHelper.14
                @Override // com.hyll.Controller.ControllerHelper.CfgCreator
                public ConfigController newObject(Context context) {
                    return new FormWebController(context);
                }
            });
            _creators.put("ModelListController", new CfgCreator() { // from class: com.hyll.Controller.ControllerHelper.15
                @Override // com.hyll.Controller.ControllerHelper.CfgCreator
                public ConfigController newObject(Context context) {
                    return new ModelListController(context);
                }
            });
            _creators.put("ModelInfoController", new CfgCreator() { // from class: com.hyll.Controller.ControllerHelper.16
                @Override // com.hyll.Controller.ControllerHelper.CfgCreator
                public ConfigController newObject(Context context) {
                    return new ModelInfoController(context);
                }
            });
            _creators.put("SkinController", new CfgCreator() { // from class: com.hyll.Controller.ControllerHelper.17
                @Override // com.hyll.Controller.ControllerHelper.CfgCreator
                public ConfigController newObject(Context context) {
                    return new SkinController(context);
                }
            });
            _creators.put("TabItemRefreshController", new CfgCreator() { // from class: com.hyll.Controller.ControllerHelper.18
                @Override // com.hyll.Controller.ControllerHelper.CfgCreator
                public ConfigController newObject(Context context) {
                    return new TabItemRefreshController(context);
                }
            });
            _creators.put("MaintainController", new CfgCreator() { // from class: com.hyll.Controller.ControllerHelper.19
                @Override // com.hyll.Controller.ControllerHelper.CfgCreator
                public ConfigController newObject(Context context) {
                    return new MaintainController(context);
                }
            });
            _creators.put("ScheduleController", new CfgCreator() { // from class: com.hyll.Controller.ControllerHelper.20
                @Override // com.hyll.Controller.ControllerHelper.CfgCreator
                public ConfigController newObject(Context context) {
                    return new ScheduleController(context);
                }
            });
            _creators.put("ScheduleSetController", new CfgCreator() { // from class: com.hyll.Controller.ControllerHelper.21
                @Override // com.hyll.Controller.ControllerHelper.CfgCreator
                public ConfigController newObject(Context context) {
                    return new ScheduleSetController(context);
                }
            });
            _creators.put("LoginController", new CfgCreator() { // from class: com.hyll.Controller.ControllerHelper.22
                @Override // com.hyll.Controller.ControllerHelper.CfgCreator
                public ConfigController newObject(Context context) {
                    return new LoginController(context);
                }
            });
            _creators.put("DrawLock", new CfgCreator() { // from class: com.hyll.Controller.ControllerHelper.23
                @Override // com.hyll.Controller.ControllerHelper.CfgCreator
                public ConfigController newObject(Context context) {
                    return new UnLockController(context);
                }
            });
            if (Build.VERSION.SDK_INT >= 23) {
                _creators.put("TouchID", new CfgCreator() { // from class: com.hyll.Controller.ControllerHelper.24
                    @Override // com.hyll.Controller.ControllerHelper.CfgCreator
                    public ConfigController newObject(Context context) {
                        return new TouchIDController(context);
                    }
                });
            }
            _creators.put("NFCBLEController", new CfgCreator() { // from class: com.hyll.Controller.ControllerHelper.25
                @Override // com.hyll.Controller.ControllerHelper.CfgCreator
                public ConfigController newObject(Context context) {
                    return new NFCBLEController(context);
                }
            });
            _creators.put("ReportController", new CfgCreator() { // from class: com.hyll.Controller.ControllerHelper.26
                @Override // com.hyll.Controller.ControllerHelper.CfgCreator
                public ConfigController newObject(Context context) {
                    return new ReportController(context);
                }
            });
            _creators.put("FirmwareController", new CfgCreator() { // from class: com.hyll.Controller.ControllerHelper.27
                @Override // com.hyll.Controller.ControllerHelper.CfgCreator
                public ConfigController newObject(Context context) {
                    return new FirmwareController(context);
                }
            });
            _creators.put("InstAreaController", new CfgCreator() { // from class: com.hyll.Controller.ControllerHelper.28
                @Override // com.hyll.Controller.ControllerHelper.CfgCreator
                public ConfigController newObject(Context context) {
                    return new InstAreaController(context);
                }
            });
            _creators.put("UserRentController", new CfgCreator() { // from class: com.hyll.Controller.ControllerHelper.29
                @Override // com.hyll.Controller.ControllerHelper.CfgCreator
                public ConfigController newObject(Context context) {
                    return new UserRentController(context);
                }
            });
            _creators.put("UserDevsController", new CfgCreator() { // from class: com.hyll.Controller.ControllerHelper.30
                @Override // com.hyll.Controller.ControllerHelper.CfgCreator
                public ConfigController newObject(Context context) {
                    return new UserDevsController(context);
                }
            });
            _creators.put("UserListController", new CfgCreator() { // from class: com.hyll.Controller.ControllerHelper.31
                @Override // com.hyll.Controller.ControllerHelper.CfgCreator
                public ConfigController newObject(Context context) {
                    return new UserListController(context);
                }
            });
            _creators.put("DeviceListController", new CfgCreator() { // from class: com.hyll.Controller.ControllerHelper.32
                @Override // com.hyll.Controller.ControllerHelper.CfgCreator
                public ConfigController newObject(Context context) {
                    return new DeviceListController(context);
                }
            });
            _creators.put("TrackListController", new CfgCreator() { // from class: com.hyll.Controller.ControllerHelper.33
                @Override // com.hyll.Controller.ControllerHelper.CfgCreator
                public ConfigController newObject(Context context) {
                    return new TrackListController(context);
                }
            });
            _creators.put("NFCListController", new CfgCreator() { // from class: com.hyll.Controller.ControllerHelper.34
                @Override // com.hyll.Controller.ControllerHelper.CfgCreator
                public ConfigController newObject(Context context) {
                    return new NFCListController(context);
                }
            });
            _creators.put("AuthController", new CfgCreator() { // from class: com.hyll.Controller.ControllerHelper.35
                @Override // com.hyll.Controller.ControllerHelper.CfgCreator
                public ConfigController newObject(Context context) {
                    return new AuthController(context);
                }
            });
            _creators.put("AuthTxController", new CfgCreator() { // from class: com.hyll.Controller.ControllerHelper.36
                @Override // com.hyll.Controller.ControllerHelper.CfgCreator
                public ConfigController newObject(Context context) {
                    return new AuthTxController(context);
                }
            });
            _creators.put("BleScanController", new CfgCreator() { // from class: com.hyll.Controller.ControllerHelper.37
                @Override // com.hyll.Controller.ControllerHelper.CfgCreator
                public ConfigController newObject(Context context) {
                    return new BleScanController(context);
                }
            });
            _creators.put("BleConnController", new CfgCreator() { // from class: com.hyll.Controller.ControllerHelper.38
                @Override // com.hyll.Controller.ControllerHelper.CfgCreator
                public ConfigController newObject(Context context) {
                    return new BleConnController(context);
                }
            });
            _creators.put("BleNetController", new CfgCreator() { // from class: com.hyll.Controller.ControllerHelper.39
                @Override // com.hyll.Controller.ControllerHelper.CfgCreator
                public ConfigController newObject(Context context) {
                    return new BleNetController(context);
                }
            });
            _creators.put("FormListController", new CfgCreator() { // from class: com.hyll.Controller.ControllerHelper.40
                @Override // com.hyll.Controller.ControllerHelper.CfgCreator
                public ConfigController newObject(Context context) {
                    return new FormListController(context);
                }
            });
            _creators.put("CarModelController", new CfgCreator() { // from class: com.hyll.Controller.ControllerHelper.41
                @Override // com.hyll.Controller.ControllerHelper.CfgCreator
                public ConfigController newObject(Context context) {
                    return new CarModelController(context);
                }
            });
            _creators.put("DataListController", new CfgCreator() { // from class: com.hyll.Controller.ControllerHelper.42
                @Override // com.hyll.Controller.ControllerHelper.CfgCreator
                public ConfigController newObject(Context context) {
                    return new DataListController(context);
                }
            });
            MyApplication.getInstance().initController(_creators);
        }
    }

    public static ConfigController newCtrlCreator(String str, Context context) {
        init();
        CfgCreator cfgCreator = _creators.get(str);
        if (cfgCreator != null) {
            return cfgCreator.newObject(context);
        }
        return null;
    }

    public static boolean showLoginForce(String str) {
        init();
        ConfigController configControllerNewCtrlCreator = newCtrlCreator(str, ConfigActivity.topActivity());
        if (configControllerNewCtrlCreator == null) {
            return false;
        }
        configControllerNewCtrlCreator.setTitle(str);
        configControllerNewCtrlCreator.viewDidLoad();
        configControllerNewCtrlCreator.init();
        List<ConfigActivity> list = _stack;
        list.get(list.size() - 1).showLogin(configControllerNewCtrlCreator, true);
        return true;
    }

    public static boolean showLogin(String str) {
        init();
        ConfigController configController = topController();
        if (configController != null && configController._title != null && (configController._title.equals("ResetPaswdController") || configController._title.equals("RegisgerController") || configController._title.equals("TitleController"))) {
            return true;
        }
        ConfigController configControllerNewCtrlCreator = newCtrlCreator(str, ConfigActivity.topActivity());
        if (configControllerNewCtrlCreator == null) {
            return false;
        }
        configControllerNewCtrlCreator.setTitle(str);
        configControllerNewCtrlCreator.viewDidLoad();
        configControllerNewCtrlCreator.init();
        List<ConfigActivity> list = _stack;
        list.get(list.size() - 1).showLogin(configControllerNewCtrlCreator, true);
        return true;
    }

    public static ConfigController startControler(TreeNode treeNode, boolean z) {
        return startControler(treeNode, -1, z);
    }

    public static ConfigController startControler(TreeNode treeNode, int i, boolean z) throws Resources.NotFoundException {
        String str = treeNode.get("controller");
        String str2 = treeNode.get("mapping");
        String str3 = treeNode.get("widget");
        String str4 = treeNode.get("session_trans");
        if (!treeNode.get("animated").isEmpty()) {
            z = treeNode.getInt("animated") > 0;
        }
        init();
        if (str2.isEmpty()) {
            str2 = str;
        }
        if (str2.equals("LoginController") || str2.equals("RegisgerController") || str2.equals("ResetPaswdController") || str2.equals("DrawLock") || str2.equals("NumberLock") || str2.equals("UnLockController") || str2.equals("UnLockNumberController")) {
            ConfigController configControllerNewCtrlCreator = newCtrlCreator(str, ConfigActivity.topActivity());
            configControllerNewCtrlCreator.init();
            configControllerNewCtrlCreator.setParams(treeNode);
            configControllerNewCtrlCreator.setTitle(str);
            configControllerNewCtrlCreator.setTrans(str4);
            configControllerNewCtrlCreator.setConfig(str3);
            configControllerNewCtrlCreator.viewDidLoad();
            configControllerNewCtrlCreator.setOriVid(i);
            List<ConfigActivity> list = _stack;
            list.get(list.size() - 1).showLogin(configControllerNewCtrlCreator, z);
            return configControllerNewCtrlCreator;
        }
        if (str2.equals("HistoryController") || str2.equals("GeoFenceController") || str2.equals("TrackController") || str2.equals("TrackFlowController") || str2.equals("TrackGPSController")) {
            Intent intent = new Intent(ConfigActivity.topActivity(), (Class<?>) PushActivity.class);
            intent.putExtra("controller", str);
            intent.putExtra("widget", str3);
            if (treeNode.has("layout")) {
                intent.putExtra("layout", treeNode.get("layout"));
            }
            intent.putExtra("orivid", i);
            ConfigActivity.topActivity().startActivity(intent);
            ConfigActivity.topActivity().overridePendingTransition(0, R.anim.slide_out_right);
        } else if (_creators.get(str) != null) {
            ConfigController configControllerNewCtrlCreator2 = newCtrlCreator(str, ConfigActivity.topActivity());
            configControllerNewCtrlCreator2.init();
            configControllerNewCtrlCreator2.setOriVid(i);
            configControllerNewCtrlCreator2._activity = ConfigActivity.topActivity();
            configControllerNewCtrlCreator2.setTitle(str);
            configControllerNewCtrlCreator2.setTrans(str4);
            configControllerNewCtrlCreator2.setParams(treeNode);
            if (!configControllerNewCtrlCreator2.setConfig(str3)) {
                UtilsTips.showTips("lang.sys.alert.widget_empty");
                return null;
            }
            configControllerNewCtrlCreator2.viewDidLoad();
            ConfigActivity.topActivity().pushController(configControllerNewCtrlCreator2, z);
            return configControllerNewCtrlCreator2;
        }
        return null;
    }

    public static boolean startAlphaControler(TreeNode treeNode, boolean z) throws Resources.NotFoundException {
        String str = treeNode.get("controller");
        String str2 = treeNode.get("mapping");
        String str3 = treeNode.get("widget");
        String str4 = treeNode.get("session_trans");
        if (!treeNode.get("animated").isEmpty()) {
            z = treeNode.getInt("animated") > 0;
        }
        init();
        ConfigController configControllerNewCtrlCreator = newCtrlCreator(str, ConfigActivity.topActivity());
        if (!str2.isEmpty()) {
            str = str2;
        }
        if (configControllerNewCtrlCreator == null) {
            return false;
        }
        configControllerNewCtrlCreator.init();
        configControllerNewCtrlCreator.setTitle(str);
        configControllerNewCtrlCreator.setTrans(str4);
        configControllerNewCtrlCreator.setConfig(str3);
        configControllerNewCtrlCreator.viewDidLoad();
        List<ConfigActivity> list = _stack;
        list.get(list.size() - 1).addWidget(configControllerNewCtrlCreator, z);
        return true;
    }

    public static boolean startAlphaControler(TreeNode treeNode) {
        return startAlphaControler(treeNode, true);
    }

    public static ConfigController createControler(String str, String str2, ConfigActivity configActivity) {
        init();
        if (str.isEmpty()) {
            str = "FormController";
        }
        ConfigController configControllerNewCtrlCreator = newCtrlCreator(str, configActivity);
        if (configControllerNewCtrlCreator != null) {
            configControllerNewCtrlCreator._activity = configActivity;
            configControllerNewCtrlCreator.init();
            configControllerNewCtrlCreator.setConfig(str2);
            configControllerNewCtrlCreator.viewDidLoad();
            configControllerNewCtrlCreator.setTitle(str);
        }
        return configControllerNewCtrlCreator;
    }

    public static ConfigController createTabControler(TreeNode treeNode) {
        String str = treeNode.get("widget");
        init();
        if (str.isEmpty()) {
            return null;
        }
        ConfigController configControllerNewCtrlCreator = newCtrlCreator(treeNode.get("controller"), ConfigActivity.topActivity());
        if (configControllerNewCtrlCreator != null) {
            configControllerNewCtrlCreator.init();
            configControllerNewCtrlCreator.setConfig(treeNode);
            configControllerNewCtrlCreator.setTitle(treeNode.get("controller"));
        }
        return configControllerNewCtrlCreator;
    }

    public static boolean finishControler(Activity activity) {
        if (activity != null) {
            activity.finish();
            return true;
        }
        ConfigActivity.topActivity().finish();
        finishActivity(ConfigActivity.topActivity());
        return true;
    }

    public static boolean popControler(ConfigController configController, boolean z) {
        if (!ConfigActivity.topActivity().equals(ConfigActivity._mainAct)) {
            popControler(true);
        } else {
            ConfigActivity._mainAct.popController(z);
        }
        return true;
    }

    public static boolean popControler(boolean z) {
        ConfigActivity.topActivity().popController(z);
        return true;
    }

    public static ConfigController topController() {
        return ConfigActivity.topActivity().topController();
    }

    public static void updateControl(TreeNode treeNode) {
        Iterator<ConfigController> it = _update.iterator();
        while (it.hasNext()) {
            it.next().refreshData(0, treeNode);
        }
    }

    public static void execute(TreeNode treeNode, TreeNode treeNode2, String str) {
        TreeNode treeNodeNode;
        TreeNode treeNodeNode2;
        if (treeNode2 == null) {
            return;
        }
        if (treeNode2.get("action").isEmpty()) {
            treeNodeNode = treeNode2.node("action");
            treeNodeNode2 = treeNodeNode.node("steps");
        } else {
            treeNodeNode = UtilsApp.gsAppCfg().node(treeNode2.get("action"));
            treeNodeNode2 = treeNodeNode.node("steps");
        }
        if (treeNodeNode.get("type").equals("actions")) {
            CmdHelper.execute(treeNode, treeNodeNode, false, str);
            return;
        }
        Iterator<String> it = treeNodeNode2.enumerator(-1).iterator();
        while (it.hasNext()) {
            TreeNode treeNodeNode3 = treeNodeNode2.node(it.next());
            String str2 = treeNodeNode3.get("type");
            if (str2.equals("controller")) {
                if (!treeNodeNode3.get("controller").isEmpty()) {
                    startControler(treeNodeNode3, true);
                }
            } else if (str2.equals("ctrlalpha") && !treeNodeNode3.get("controller").isEmpty()) {
                startAlphaControler(treeNodeNode3);
            }
        }
    }

    public static void showTips(String str, Handler handler, int i) {
        ConfigActivity.topActivity().showTips(str, handler, i);
    }

    public static void hideTips(boolean z, int i) {
        ConfigActivity.topActivity().hideTips(z, i);
    }

    public static boolean widgetControler(TreeNode treeNode, int i, boolean z) throws Resources.NotFoundException {
        String str = treeNode.get("controller");
        String str2 = treeNode.get("mapping");
        String str3 = treeNode.get("widget");
        if (!treeNode.get("animated").isEmpty()) {
            z = treeNode.getInt("animated") > 0;
        }
        init();
        str2.isEmpty();
        if (_creators.get(str) == null) {
            return false;
        }
        ConfigController configControllerNewCtrlCreator = newCtrlCreator(str, ConfigActivity.topActivity());
        configControllerNewCtrlCreator.init();
        configControllerNewCtrlCreator.setOriVid(i);
        configControllerNewCtrlCreator._activity = ConfigActivity.topActivity();
        configControllerNewCtrlCreator.setTitle(str);
        configControllerNewCtrlCreator.setConfig(str3);
        configControllerNewCtrlCreator.viewDidLoad();
        ConfigActivity.topActivity().addWidget(configControllerNewCtrlCreator, z);
        return true;
    }

    public static void addWidget(ConfigController configController, boolean z) throws Resources.NotFoundException {
        ConfigActivity.topActivity().addWidget(configController, z);
    }

    public static void removeWidget() throws Resources.NotFoundException {
        ConfigActivity.topActivity().removeWidget();
    }

    public static void showLogin(ConfigController configController, boolean z) throws Resources.NotFoundException {
        ConfigActivity.topActivity().showLogin(configController, z);
    }

    public static void regUpdate(ConfigController configController) {
        synchronized (gsch) {
            _update.add(configController);
            configController.refreshData(-1, null);
        }
    }

    public static void clearUpdate() {
        synchronized (gsch) {
            _update.clear();
        }
    }

    public static void unregUpdate(ConfigController configController) {
        synchronized (gsch) {
            _update.remove(configController);
        }
    }

    public static void sendTrigger(final int i, final TreeNode treeNode) {
        synchronized (gsch) {
            if (ConfigActivity._mainAct != null) {
                ConfigActivity._mainAct.onUpdateStatus();
                ConfigActivity._mainAct.runOnUiThread(new Runnable() { // from class: com.hyll.Controller.ControllerHelper.43
                    @Override // java.lang.Runnable
                    public void run() {
                        Iterator<ConfigController> it = ControllerHelper._update.iterator();
                        while (it.hasNext()) {
                            it.next().onTrigger(i, treeNode);
                        }
                    }
                });
            }
        }
    }

    public static void sendUpdate(final int i, final TreeNode treeNode) {
        synchronized (gsch) {
            if (ConfigActivity._mainAct != null) {
                ConfigActivity._mainAct.onUpdateStatus();
                ConfigActivity._mainAct.runOnUiThread(new Runnable() { // from class: com.hyll.Controller.ControllerHelper.44
                    @Override // java.lang.Runnable
                    public void run() {
                        Iterator<ConfigController> it = ControllerHelper._update.iterator();
                        while (it.hasNext()) {
                            it.next().refreshData(i, treeNode);
                        }
                    }
                });
            }
        }
    }

    public static void onNotify(TreeNode treeNode, TreeNode treeNode2) {
        Iterator<ConfigController> it = _notify.iterator();
        treeNode2.node("body");
        treeNode.get("code");
        onNotifyData(treeNode, treeNode2);
        while (it.hasNext()) {
            it.next().onNotify(treeNode, treeNode2);
        }
    }

    public static void onNotifyData(TreeNode treeNode, TreeNode treeNode2) throws IllegalAccessException, IllegalArgumentException, InvocationTargetException {
        boolean z;
        TreeNode treeNodeCurdev;
        TreeNode device;
        _notify.iterator();
        TreeNode treeNodeNode = treeNode2.node("body");
        String str = treeNode.get("code");
        if (str.equals("203201")) {
            String str2 = treeNodeNode.get("addr");
            if (str2.isEmpty()) {
                return;
            }
            TreeNode treeNodeCurdev2 = UtilsField.curdev();
            if (UtilsField.tid().equals(treeNodeNode.get("tid"))) {
                treeNodeCurdev2.set("alat", treeNodeNode.get("lat"));
                treeNodeCurdev2.set("alng", treeNodeNode.get("lng"));
                treeNodeCurdev2.set("lloc.addr", str2);
                UtilsField.sendUpdate(0, null);
                return;
            }
            return;
        }
        if (str.equals("203205")) {
            String str3 = treeNodeNode.get("addr");
            if (str3.isEmpty()) {
                return;
            }
            TreeNode treeNodeCurdev3 = UtilsField.curdev();
            if (UtilsField.tid().equals(treeNodeNode.get("tid"))) {
                treeNodeCurdev3.set("mcc", treeNodeNode.get("mcc"));
                treeNodeCurdev3.set("mnc", treeNodeNode.get("mnc"));
                treeNodeCurdev3.set("lac", treeNodeNode.get("lac"));
                treeNodeCurdev3.set("cellid", treeNodeNode.get("cellid"));
                treeNodeCurdev3.set("lloc.addr", str3);
                UtilsField.sendUpdate(0, null);
                return;
            }
            return;
        }
        if (str.equals("203202") || str.equals("203203")) {
            String str4 = treeNodeNode.get("tid");
            if (str4.isEmpty()) {
                return;
            }
            TreeNode device2 = UtilsField.getDevice(str4);
            try {
                device2.node("lloc.weather").copy(treeNodeNode.node("weather"));
                device2.set("lloc.weather.txndate", DateTime.format("Ymd"));
            } catch (Exception unused) {
            }
            if (UtilsField.tid().equals(str4)) {
                UtilsField.sendUpdate(0, null);
                return;
            }
            return;
        }
        if (str.equals("203211")) {
            String str5 = treeNodeNode.get("tid");
            if (str5.isEmpty()) {
                return;
            }
            TreeNode device3 = UtilsField.getDevice(str5);
            try {
                device3.node("lloc.trip").copy(treeNodeNode.node("trip"));
                device3.set("lloc.trip.qryflag", "1");
            } catch (Exception unused2) {
            }
            if (UtilsField.tid().equals(str5)) {
                UtilsField.sendUpdate(0, null);
                return;
            }
            return;
        }
        if (str.equals("601810")) {
            TreeNode treeNodeNode2 = treeNodeNode.node("acct");
            if (treeNodeNode2.size() > 0) {
                UtilsField.runtime().node("acct").replace(treeNodeNode2);
                UtilsField.runtime().set("acct_qryflag", "1");
                return;
            }
            return;
        }
        if (str.equals("203105") || treeNodeNode.get("rspcode").equals("203105")) {
            String str6 = treeNodeNode.get("tid");
            TreeNode device4 = UtilsField.getDevice(str6);
            if (device4 != null) {
                if (!treeNodeNode.get("dinfo").isEmpty() && !device4.get("lloc.dinfo").equals(treeNodeNode.get("dinfo"))) {
                    try {
                        device4.set("lloc.dinfo", treeNodeNode.get("dinfo"));
                        UtilsField.save();
                        Log.e("dinfo", treeNodeNode.get("dinfo"));
                    } catch (Exception unused3) {
                    }
                }
                if (!treeNodeNode.get("drole").isEmpty() && !device4.get("drole").equals(treeNodeNode.get("drole"))) {
                    try {
                        device4.set("drole", treeNodeNode.get("drole"));
                        UtilsField.save();
                    } catch (Exception unused4) {
                    }
                }
                if (treeNodeNode.get("aircond").isEmpty()) {
                    z = false;
                } else {
                    try {
                        device4.set("lloc.aircond", treeNodeNode.get("aircond"));
                    } catch (Exception unused5) {
                    }
                    z = true;
                }
                if (z && UtilsField.tid().equals(str6)) {
                    UtilsField.sendUpdate(0, null);
                }
                if (treeNodeNode.get("drole").isEmpty()) {
                    return;
                }
                device4.set("drole", treeNodeNode.get("drole"));
                if (!treeNodeNode.get("mrole").isEmpty()) {
                    device4.set("mrole", treeNodeNode.get("mrole"));
                }
                UtilsField.saveDevs();
                return;
            }
            return;
        }
        if (str.equals("303438")) {
            String str7 = treeNodeNode.get("txn_req.gearbox");
            TreeNode treeNodeCurdev4 = UtilsField.curdev();
            if (str7.isEmpty() || treeNodeCurdev4 == null) {
                return;
            }
            treeNodeCurdev4.set("lloc.gearbox", str7);
            UtilsField.sendUpdate(0, null);
            return;
        }
        if (str.equals("203101")) {
            TreeNode treeNodeNode3 = treeNodeNode.node("rows");
            if (treeNodeNode3.size() > 0) {
                UtilsField.updateDevST(treeNodeNode3);
            }
            UtilsVar.setLong("203101", System.currentTimeMillis() / 1000);
            return;
        }
        if (str.equals("203100")) {
            TreeNode device5 = UtilsField.getDevice(treeNodeNode.get("tid"));
            if (device5 != null && !treeNodeNode.get("dinfo").isEmpty()) {
                try {
                    device5.set("lloc.dinfo", treeNodeNode.get("dinfo"));
                } catch (Exception unused6) {
                }
            }
            if (treeNodeNode.has("devinf")) {
                device5.copy(treeNodeNode.node("devinf"));
                treeNodeNode.erase("devinf");
            }
            UtilsVar.setLong("203100", System.currentTimeMillis() / 1000);
            return;
        }
        if (str.equals("303599")) {
            _devwakeup = System.currentTimeMillis();
            return;
        }
        if (str.equals("100091") || str.equals("100291")) {
            if (treeNodeNode.has("acct")) {
                UtilsApp.getAcct().copy(treeNodeNode.node("acct"));
                UtilsField.saveacct();
                return;
            }
            return;
        }
        if (str.equals("100071")) {
            UtilsVar.setAppSave("0");
            return;
        }
        if (str.equals("100031")) {
            UtilsVar.setString("save_usrinf", "0");
            return;
        }
        if (str.equals("103012")) {
            UtilsVar.setString("save_devinf", "0");
            return;
        }
        if (str.equals("20101010")) {
            if (treeNode.get(DebugKt.DEBUG_PROPERTY_VALUE_AUTO).equals("1")) {
                UtilsField.updateDevs(treeNodeNode.node("rows"));
                UtilsVar.setString("sys.qrydevs", System.currentTimeMillis() + "");
                return;
            }
            return;
        }
        if (str.equals("800223")) {
            if (!treeNodeNode.has("drole") || treeNodeNode.get("drole").length() <= 0 || !treeNodeNode.has("tid") || (device = UtilsField.getDevice(treeNodeNode.get("tid"))) == null) {
                return;
            }
            device.set("drole", treeNodeNode.get("drole"));
            UtilsField.saveDevs();
            return;
        }
        if (str.equals("100106")) {
            if (treeNodeNode.has("bt_name") && treeNodeNode.get("bt_name").length() > 0 && treeNodeNode.has("tid")) {
                String str8 = treeNodeNode.get("tid");
                TreeNode device6 = UtilsField.getDevice(treeNodeNode.get("tid"));
                if (treeNodeNode.get("dtype").equals("BLKD1")) {
                    UtilsField.addDev(treeNodeNode);
                    popControler(true);
                    UtilsField.updateSelDev(str8);
                    MainActivity._mainAct.reshowMain();
                    return;
                }
                if (device6 != null) {
                    device6.set("bt_name", treeNodeNode.get("bt_name"));
                    device6.set("bt_mac", treeNodeNode.get("bt_mac"));
                    BluetoothControl.disconnect();
                    TreeNode treeNodeNode4 = UtilsField.devices().node(treeNodeNode.get("bt_name"));
                    treeNodeNode4.set("tid", treeNodeNode.get("bt_name"));
                    treeNodeNode4.set("dev_name", treeNodeNode.get("bt_name"));
                    Log.e("zwm", "ControllerHelper set dtype");
                    if (!treeNodeNode.get("dtype").isEmpty()) {
                        treeNodeNode4.set("dtype", treeNodeNode.get("dtype"));
                    } else {
                        treeNodeNode4.set("dtype", "BLEBI");
                    }
                    UtilsField.saveDevs();
                    return;
                }
                if (treeNodeNode.get("dtype").equals("BLEBI")) {
                    return;
                }
                TreeNode treeNode3 = new TreeNode();
                TreeNode treeNodeNode5 = treeNode3.node(treeNodeNode.get("bt_name"));
                treeNodeNode5.set("tid", treeNodeNode.get("bt_name"));
                treeNodeNode5.set("dev_name", treeNodeNode.get("bt_name"));
                treeNodeNode5.copy(treeNodeNode);
                if (UtilsField.devices().size() == 0) {
                    UtilsField.saveDevs(treeNode3);
                } else {
                    UtilsField.updateDevs(treeNode3);
                }
                UtilsField.setDefaultTid();
                BluetoothControl.disconnect();
                return;
            }
            return;
        }
        if (str.equals("100103")) {
            if (treeNodeNode.node("rows").size() > 0) {
                UtilsField.updateDevList(treeNodeNode.node("rows"));
                return;
            }
            return;
        }
        if (str.equals("100104")) {
            TreeNode device7 = UtilsField.getDevice(treeNodeNode.get("tid"));
            if (device7 != null && !device7.get("bt_name").isEmpty()) {
                device7.set("bt_name", "");
                device7.set("bt_mac", "");
                UtilsField.saveDevs();
                BluetoothControl.disconnect();
            }
            UtilsApp.gsBtCtrl().unBond(treeNodeNode.get("tid"));
            return;
        }
        if (!str.equals("303710") || (treeNodeCurdev = UtilsField.curdev()) == null || treeNodeNode.get("url").isEmpty()) {
            return;
        }
        treeNodeCurdev.set("video_uri", treeNodeNode.get("url"));
    }

    public static void regNotify(ConfigController configController) {
        Log.e("regNotify", configController.toString());
        if (_notify.contains(configController)) {
            return;
        }
        Log.e("regNotify_add", configController.toString());
        _notify.add(configController);
    }

    public static void unregNotify(ConfigController configController) {
        Log.e("unregNotify", configController.toString());
        if (_notify.contains(configController)) {
            Log.e("unregNotify_del", configController.toString());
            _notify.remove(configController);
        }
    }

    public static void addLoadingText(String str) {
        if (ConfigActivity.topActivity() != null) {
            ConfigActivity.topActivity().addText(str);
        }
    }

    public static void initLoading() {
        if (ConfigActivity.topActivity() != null) {
            ConfigActivity.topActivity().initFlag();
        }
    }

    public static void startWakeUp() {
        _devwakeup = 0L;
        MyApplication.getInstance().checkThread();
    }

    public static void stopWakeUp() {
        _devwakeup = System.currentTimeMillis() + 3600000;
    }
}
