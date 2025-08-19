package com.hyll.payment;

import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.util.Log;
import com.alipay.sdk.m.m.a;
import com.hyll.Cmd.SendAction;
import com.hyll.Controller.ConfigActivity;
import com.hyll.Utils.DateTime;
import com.hyll.Utils.TreeNode;
import com.hyll.Utils.TreeUtils;
import com.hyll.Utils.UtilsApp;
import com.hyll.Utils.UtilsField;
import com.hyll.export.UtilsVar;
import com.hyll.speech.Constant;
import java.util.Iterator;

/* loaded from: classes2.dex */
public class PayUtils {
    static final long _alert = 259200;
    static final long _daysec = 86400;
    static long _delay = 0;
    static Handler _h = new Handler(Looper.getMainLooper()) { // from class: com.hyll.payment.PayUtils.1
        @Override // android.os.Handler
        public void handleMessage(Message message) {
            if (message.what == 0 && !PayUtils._tid.isEmpty()) {
                UtilsField.updateSelDev(PayUtils._tid);
                if (PayUtils._delay < PayUtils._alert && PayUtils._delay >= 0) {
                    SendAction.payController(null);
                } else if (PayUtils._delay < 0) {
                    SendAction.payExpireController(null);
                }
            }
        }
    };
    static final long _show = 604800;
    static String _tid = "";
    static long alert = 259200;
    static final long line = 93312000;
    static long show = 604800;

    public static void initDate() {
        if (UtilsApp.gsAppCfg().getInt("application.payment.payshow") > 0) {
            show = UtilsApp.gsAppCfg().getInt("application.payment.show") * 86400;
        } else {
            show = _show;
        }
        if (UtilsApp.gsAppCfg().getInt("application.payment.payalert") > 0) {
            alert = UtilsApp.gsAppCfg().getInt("application.payment.alert") * 86400;
        } else {
            alert = _alert;
        }
    }

    public static void checkExpire() {
        TreeNode treeNodeDevices = UtilsField.devices();
        long j = show;
        long jCurrentTimeMillis = System.currentTimeMillis() / 1000;
        if (UtilsField.runtime().get("roleid").startsWith("R02")) {
            String curDateTime = DateTime.getCurDateTime();
            initDate();
            if (!curDateTime.equalsIgnoreCase(UtilsVar.payDate()) && treeNodeDevices != null) {
                Iterator<String> it = treeNodeDevices.enumerator(-1).iterator();
                while (it.hasNext()) {
                    TreeNode treeNodeNode = treeNodeDevices.node(it.next());
                    _tid = treeNodeNode.get("tid");
                    long j2 = treeNodeNode.getLong("expire_date");
                    if (j2 > 1014736000) {
                        long j3 = j2 - jCurrentTimeMillis;
                        _delay = j3;
                        TreeNode treeNode = treeNodeDevices;
                        long j4 = j;
                        long j5 = jCurrentTimeMillis;
                        Iterator<String> it2 = it;
                        if (j3 < j && j3 > alert) {
                            if (!curDateTime.equalsIgnoreCase(UtilsVar.getString("pay.aldate"))) {
                                UtilsVar.setString("pay.aldate", curDateTime);
                                UtilsApp.gsSwap().clear();
                                UtilsApp.gsSwap().set("day", ((int) (j3 / 86400)) + "");
                                UtilsApp.gsSwap().set("tname", treeNodeNode.get("dev_name"));
                                ConfigActivity.topActivity().showTips(TreeUtils.formatLang(UtilsApp.gsSwap(), "lang.device.tooltip.charge"), _h, Constant.SAMPLE_8K);
                                return;
                            }
                            if (treeNodeNode.has("module.2B")) {
                                int i = treeNodeNode.getInt("module.2B.has_times");
                                Log.e("timess", i + "");
                                if (i < 5) {
                                    UtilsApp.gsSwap().set("times", i + "");
                                    UtilsApp.gsSwap().set("tname", treeNodeNode.get("dev_name"));
                                    ConfigActivity.topActivity().showTips(TreeUtils.formatLang(UtilsApp.gsSwap(), "lang.device.tooltip.ttssms"), _h, 15000);
                                    return;
                                } else {
                                    if (i < 10) {
                                        UtilsApp.gsSwap().set("times", i + "");
                                        UtilsApp.gsSwap().set("tname", treeNodeNode.get("dev_name"));
                                        ConfigActivity.topActivity().showTips(TreeUtils.formatLang(UtilsApp.gsSwap(), "lang.device.tooltip.ttssms"), _h, a.B);
                                        return;
                                    }
                                    return;
                                }
                            }
                            return;
                        }
                        if (j3 < alert && j3 >= 0) {
                            UtilsVar.setString("pay.aldate", "");
                            UtilsApp.gsSwap().set("day", ((int) (j3 / 86400)) + "");
                            UtilsApp.gsSwap().set("tname", treeNodeNode.get("dev_name"));
                            ConfigActivity.topActivity().showTips(TreeUtils.formatLang(UtilsApp.gsSwap(), "lang.device.tooltip.charge"), _h, a.B);
                            return;
                        }
                        if (j3 < 0) {
                            UtilsVar.setString("pay.aldate", "");
                            UtilsApp.gsSwap().set("day", ((int) ((-j3) / 86400)) + "");
                            UtilsApp.gsSwap().set("tname", treeNodeNode.get("dev_name"));
                            ConfigActivity.topActivity().showTips(TreeUtils.formatLang(UtilsApp.gsSwap(), "lang.device.tooltip.expire"), _h, 15000);
                            return;
                        }
                        if (treeNodeNode.has("module.2B")) {
                            int i2 = treeNodeNode.getInt("module.2B.has_times");
                            Log.e("timess", i2 + "");
                            if (i2 < 5) {
                                UtilsApp.gsSwap().set("times", i2 + "");
                                UtilsApp.gsSwap().set("tname", treeNodeNode.get("dev_name"));
                                ConfigActivity.topActivity().showTips(TreeUtils.formatLang(UtilsApp.gsSwap(), "lang.device.tooltip.ttssms"), _h, 15000);
                                return;
                            } else if (i2 < 10) {
                                UtilsApp.gsSwap().set("times", i2 + "");
                                UtilsApp.gsSwap().set("tname", treeNodeNode.get("dev_name"));
                                ConfigActivity.topActivity().showTips(TreeUtils.formatLang(UtilsApp.gsSwap(), "lang.device.tooltip.ttssms"), _h, a.B);
                                return;
                            }
                        }
                        treeNodeDevices = treeNode;
                        j = j4;
                        jCurrentTimeMillis = j5;
                        it = it2;
                    }
                }
            }
            _tid = "";
            _delay = 0L;
            ConfigActivity.topActivity().hideTips(false, -1);
        }
    }

    public static boolean checkExpireForce(String str) {
        TreeNode device = UtilsField.getDevice(str);
        long jCurrentTimeMillis = System.currentTimeMillis() / 1000;
        if (!UtilsField.roleid().startsWith("R02")) {
            return false;
        }
        DateTime.getCurDateTime();
        initDate();
        if (device == null) {
            return false;
        }
        _tid = device.get("tid");
        long j = device.getLong("expire_date");
        if (j > 1514736000) {
            long j2 = j - jCurrentTimeMillis;
            if (j2 < 0) {
                UtilsVar.setString("pay.aldate", "");
                UtilsApp.gsSwap().set("day", ((int) ((-j2) / 86400)) + "");
                UtilsApp.gsSwap().set("tname", device.get("dev_name"));
                ConfigActivity.topActivity().showTips(TreeUtils.formatLang(UtilsApp.gsSwap(), "lang.device.tooltip.charge"), _h, 15000);
                return true;
            }
        }
        long j3 = device.getLong("auth_end");
        if (j3 > 1514736000) {
            long j4 = j3 - jCurrentTimeMillis;
            if (j4 < 0) {
                UtilsVar.setString("pay.aldate", "");
                UtilsApp.gsSwap().set("day", ((int) ((-j4) / 86400)) + "");
                UtilsApp.gsSwap().set("tname", device.get("dev_name"));
                ConfigActivity.topActivity().showTips(TreeUtils.formatLang(UtilsApp.gsSwap(), "lang.device.tooltip.charge"), _h, 15000);
                return true;
            }
        }
        return false;
    }
}
