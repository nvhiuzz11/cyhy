package com.hyll.Utils;

import android.os.Handler;
import android.os.Message;
import com.hyll.Cmd.CmdHelper;
import com.hyll.Cmd.CmdRequest;
import com.hyll.Cmd.SendJson;
import com.hyll.Cmd.SendTcpStatus;

/* loaded from: classes2.dex */
public class UtilsMsg {

    public static class HandlerAlert extends Handler {
        int _slot;

        public HandlerAlert(int i) {
            this._slot = i;
        }

        @Override // android.os.Handler
        public void handleMessage(Message message) {
            CmdHelper.sendMessage(this._slot, -1, null);
        }
    }

    public static void status(CmdRequest cmdRequest) {
        try {
            SendTcpStatus.addMsg(cmdRequest);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void process(CmdRequest cmdRequest, SendJson sendJson, int i, String str) {
        if (sendJson == null) {
            if (cmdRequest._h != null) {
                Message message = new Message();
                if (i == 0) {
                    cmdRequest._rsp = str;
                    message.obj = cmdRequest;
                    message.arg1 = 0;
                } else if (i > 0) {
                    message.obj = str;
                    message.arg1 = i;
                } else {
                    message.obj = cmdRequest;
                    message.arg1 = i;
                }
                cmdRequest._h.sendMessage(message);
                return;
            }
            return;
        }
        cmdRequest._rsp = str;
        cmdRequest.sj = sendJson;
        Message message2 = new Message();
        message2.obj = cmdRequest;
        message2.arg1 = 0;
        MyApplication.postMessage(message2);
    }

    public static void response(CmdRequest cmdRequest, int i, String str) {
        if (cmdRequest._h != null) {
            Message message = new Message();
            message.arg1 = i;
            message.obj = str;
            cmdRequest._h.sendMessage(message);
            return;
        }
        TreeNode treeNode = new TreeNode();
        UtilsField.setRetCode(treeNode, str);
        CmdHelper.sendMessage(cmdRequest._slot, 1, treeNode);
    }

    public static void response(int i, int i2, String str) {
        TreeNode treeNode = new TreeNode();
        UtilsField.setRetCode(treeNode, str);
        if (str.equals(ErrorCode.EX_RESET_PASWD)) {
            CmdHelper.sendMessage(i, 0, treeNode);
        } else {
            CmdHelper.sendMessage(i, 0, treeNode);
        }
    }
}
