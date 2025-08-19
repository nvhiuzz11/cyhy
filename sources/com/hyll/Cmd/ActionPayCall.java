package com.hyll.Cmd;

import android.content.Intent;
import android.content.res.Resources;
import android.net.Uri;
import android.util.Log;
import android.widget.Toast;
import com.alipay.sdk.m.t.a;
import com.allure.thirdpay.weixin.WXPay;
import com.hyll.Activity.MainActivity;
import com.hyll.Cmd.IAction;
import com.hyll.Controller.ConfigActivity;
import com.hyll.Utils.DateTime;
import com.hyll.Utils.MyApplication;
import com.hyll.Utils.TreeNode;
import com.hyll.Utils.UtilsField;
import com.hyll.export.UtilsDialog;
import com.hyll.export.UtilsVar;
import com.hyll.payment.AliPayUtil;
import com.tencent.mm.opensdk.modelpay.PayReq;

/* loaded from: classes2.dex */
public class ActionPayCall implements IAction, IAction.Delegate {
    TreeNode _cfg;
    int _slot;
    int _vid;

    @Override // com.hyll.Cmd.IAction.Delegate
    public void beginExecute(int i, TreeNode treeNode) {
    }

    @Override // com.hyll.Cmd.IAction.Delegate
    public void endExecute(int i, TreeNode treeNode) {
    }

    @Override // com.hyll.Cmd.IAction.Delegate
    public void exceptinExecute(int i, TreeNode treeNode) {
    }

    @Override // com.hyll.Cmd.IAction
    public void finish(TreeNode treeNode, TreeNode treeNode2) {
    }

    @Override // com.hyll.Cmd.IAction.Delegate
    public void finishExecute(int i, TreeNode treeNode) {
    }

    @Override // com.hyll.Cmd.IAction
    public String type() {
        return "";
    }

    @Override // com.hyll.Cmd.IAction
    public int execute(TreeNode treeNode, TreeNode treeNode2, TreeNode treeNode3, int i, int i2) {
        long jCurrentTimeMillis = System.currentTimeMillis() / 1000;
        if (treeNode3 == null) {
            return -1;
        }
        String str = treeNode3.get("pay_chnl");
        if (str.equals("alipay") || str.equals("2")) {
            UtilsVar.setPayJump("1");
            UtilsVar.setPaySsn(treeNode3.get("sys_ssn"));
            UtilsVar.setPayDate(DateTime.format("Ymd"));
            if (!treeNode3.get("package").isEmpty()) {
                AliPayUtil.payReq(treeNode3);
                CmdHelper.sendMessage(i, 0, treeNode3);
            } else {
                CmdHelper.sendMessage(i, -1, null);
            }
        } else if (str.equals("wxpay") || str.equals("1")) {
            if (!treeNode3.get("prepayid").isEmpty()) {
                PayReq payReq = new PayReq();
                payReq.appId = treeNode3.get("appid");
                payReq.partnerId = treeNode3.get("partnerid");
                payReq.prepayId = treeNode3.get("prepayid");
                payReq.packageValue = treeNode3.get("package");
                payReq.nonceStr = treeNode3.get("noncestr");
                payReq.timeStamp = treeNode3.get(a.k);
                payReq.sign = treeNode3.get("sign");
                UtilsVar.setPayJump("1");
                UtilsVar.setPaySsn(treeNode3.get("sys_ssn"));
                UtilsVar.setPayDate(DateTime.format("Ymd"));
                WXPay.getInstance().doPay(payReq, treeNode3.get("wxid"), new WXPay.WXPayResultCallBack() { // from class: com.hyll.Cmd.ActionPayCall.1
                    @Override // com.allure.thirdpay.weixin.WXPay.WXPayResultCallBack
                    public void onSuccess() throws Resources.NotFoundException {
                        ConfigActivity.topActivity().removeWidget();
                        UtilsVar.setString("pay.check." + UtilsField.tid(), (System.currentTimeMillis() / 1000) + "");
                    }

                    @Override // com.allure.thirdpay.weixin.WXPay.WXPayResultCallBack
                    public void onError(int i3) {
                        if (i3 == 1) {
                            Toast.makeText(MyApplication.getInstance(), "未安装微信或微信版本过低", 0).show();
                        } else if (i3 == 2) {
                            Toast.makeText(MyApplication.getInstance(), "参数错误", 0).show();
                        } else {
                            if (i3 != 3) {
                                return;
                            }
                            UtilsDialog.showAlert("支付失败", "微信支付失败！！", "确定", null);
                        }
                    }

                    @Override // com.allure.thirdpay.weixin.WXPay.WXPayResultCallBack
                    public void onCancel() {
                        Log.e("微信支付取消", "微信支付取消");
                        UtilsDialog.showAlert("支付取消", "微信支付取消！！", "确定", null);
                    }
                });
                CmdHelper.sendMessage(i, 0, treeNode3);
            } else {
                CmdHelper.sendMessage(i, -1, null);
            }
        } else if (str.equals("3")) {
            UtilsVar.setPayJump("1");
            UtilsVar.setPaySsn(treeNode3.get("sys_ssn"));
            UtilsVar.setPayDate(DateTime.format("Ymd"));
            if (!treeNode3.get("code_url").isEmpty()) {
                MainActivity._mainAct.startActivity(new Intent("android.intent.action.VIEW", Uri.parse(treeNode3.get("code_url"))));
                CmdHelper.sendMessage(i, 0, treeNode3);
            }
        }
        return 0;
    }
}
