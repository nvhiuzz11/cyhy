package com.hyll.Cmd;

import android.os.Handler;
import com.hyll.Cmd.IAction;
import com.hyll.Utils.Callback;
import com.hyll.Utils.TreeNode;

/* loaded from: classes2.dex */
public class ActionMngCheckUpdate implements IAction, IAction.Delegate {
    static boolean _first = true;
    static long _lastqry;
    static Callback.Alert alertCallback = new Callback.Alert() { // from class: com.hyll.Cmd.ActionMngCheckUpdate.1
        @Override // com.hyll.Utils.Callback.Alert
        public void execute(int i) {
        }
    };
    TreeNode _cfg;
    int _slot;
    int _vid;
    TreeNode _widget;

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
        return "fldcmp";
    }

    public class LoadJson extends Thread {
        public static final int ERROR = 404;
        public static final int SUCCESS = 200;
        private Handler handler;
        private String httpUrl;
        private int mWhat;
        private String result = "";
        private String uid;

        public LoadJson() {
        }

        /* JADX WARN: Multi-variable type inference failed */
        /* JADX WARN: Removed duplicated region for block: B:33:0x009f  */
        /* JADX WARN: Removed duplicated region for block: B:37:0x00ef  */
        /* JADX WARN: Removed duplicated region for block: B:41:0x00f6  */
        /* JADX WARN: Type inference failed for: r0v3, types: [java.lang.StringBuilder] */
        /* JADX WARN: Type inference failed for: r1v3, types: [long] */
        /* JADX WARN: Type inference failed for: r1v5 */
        /* JADX WARN: Type inference failed for: r1v8, types: [java.net.HttpURLConnection] */
        @Override // java.lang.Thread, java.lang.Runnable
        /*
            Code decompiled incorrectly, please refer to instructions dump.
            To view partially-correct code enable 'Show inconsistent code' option in preferences
        */
        public void run() throws java.lang.Throwable {
            /*
                Method dump skipped, instructions count: 250
                To view this dump change 'Code comments level' option to 'DEBUG'
            */
            throw new UnsupportedOperationException("Method not decompiled: com.hyll.Cmd.ActionMngCheckUpdate.LoadJson.run():void");
        }
    }

    @Override // com.hyll.Cmd.IAction
    public int execute(TreeNode treeNode, TreeNode treeNode2, TreeNode treeNode3, int i, int i2) {
        this._cfg = treeNode2;
        this._slot = i;
        this._vid = i2;
        this._widget = treeNode;
        new LoadJson().start();
        return 0;
    }
}
