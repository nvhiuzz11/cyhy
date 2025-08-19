package com.hyll.Cmd;

import android.os.Handler;
import android.os.Looper;
import android.os.Message;

/* loaded from: classes2.dex */
public class SendTcp extends SendJson {
    Handler hBt = new Handler(Looper.getMainLooper()) { // from class: com.hyll.Cmd.SendTcp.1
        @Override // android.os.Handler
        public void handleMessage(Message message) {
            SendTcp.this.setCheck();
            ConnTcp.putRequest(SendTcp.this._req, SendTcp.this);
        }
    };
    Handler hBs = new Handler(Looper.getMainLooper()) { // from class: com.hyll.Cmd.SendTcp.2
        @Override // android.os.Handler
        public void handleMessage(Message message) {
            SendTcp.this.clearCheck();
        }
    };

    @Override // com.hyll.Cmd.SendJson, com.hyll.Cmd.ICommand, com.hyll.Cmd.IAction
    public String type() {
        return "cmdtcp";
    }

    /* JADX WARN: Removed duplicated region for block: B:100:0x03d8  */
    /* JADX WARN: Removed duplicated region for block: B:109:0x0411  */
    /* JADX WARN: Removed duplicated region for block: B:126:0x0478  */
    /* JADX WARN: Removed duplicated region for block: B:132:? A[RETURN, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:45:0x01bd  */
    /* JADX WARN: Removed duplicated region for block: B:62:0x0299  */
    /* JADX WARN: Removed duplicated region for block: B:65:0x02aa  */
    /* JADX WARN: Removed duplicated region for block: B:66:0x02e6  */
    /* JADX WARN: Removed duplicated region for block: B:71:0x0323  */
    /* JADX WARN: Removed duplicated region for block: B:78:0x036d  */
    /* JADX WARN: Removed duplicated region for block: B:98:0x03d0  */
    @Override // com.hyll.Cmd.ICommand
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public int send(java.lang.String r18, com.hyll.Utils.TreeNode r19, com.hyll.Utils.TreeNode r20, int r21, int r22, int r23) {
        /*
            Method dump skipped, instructions count: 1176
            To view this dump change 'Code comments level' option to 'DEBUG'
        */
        throw new UnsupportedOperationException("Method not decompiled: com.hyll.Cmd.SendTcp.send(java.lang.String, com.hyll.Utils.TreeNode, com.hyll.Utils.TreeNode, int, int, int):int");
    }
}
