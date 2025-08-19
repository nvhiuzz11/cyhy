package com.hyll.Cmd;

import android.R;
import android.app.Dialog;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.text.InputFilter;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RelativeLayout;
import android.widget.TextView;
import com.hyll.Activity.MainActivity;
import com.hyll.Cmd.IAction;
import com.hyll.Controller.ConfigActivity;
import com.hyll.Controller.PushController;
import com.hyll.Controller.UnLockController;
import com.hyll.Utils.DensityUtil;
import com.hyll.Utils.Lang;
import com.hyll.Utils.TreeNode;
import com.hyll.Utils.UtilsApp;
import com.hyll.export.UtilsDialog;
import com.hyll.speech.Constant;
import com.lzy.okgo.model.HttpHeaders;
import java.util.ArrayList;

/* loaded from: classes2.dex */
public class ActionMngInput implements IAction, IAction.Delegate {
    protected static RelativeLayout _root;
    protected static ArrayList<PushController> _wnds = new ArrayList<>();
    private static int lastslot = 0;
    protected TreeNode _cfg;
    protected TreeNode _map;
    protected int _slot;
    EditText edit;
    Handler h1 = new Handler(Looper.getMainLooper()) { // from class: com.hyll.Cmd.ActionMngInput.2
        @Override // android.os.Handler
        public void handleMessage(Message message) {
            CmdHelper.sendMessage(ActionMngInput.this._slot, -1, null);
        }
    };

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

    public static RelativeLayout getRoot() {
        return _root;
    }

    public static synchronized boolean closeWnd() {
        if (_root != null) {
            ((ViewGroup) MainActivity.topActivity().getWindow().getDecorView().findViewById(R.id.content)).removeView(_root);
        }
        if (_wnds.size() == 0) {
            return false;
        }
        ArrayList<PushController> arrayList = _wnds;
        final PushController pushController = arrayList.get(arrayList.size() - 1);
        ArrayList<PushController> arrayList2 = _wnds;
        arrayList2.remove(arrayList2.size() - 1);
        if (pushController != null) {
            MainActivity.runUiThread(new Runnable() { // from class: com.hyll.Cmd.ActionMngInput.1
                @Override // java.lang.Runnable
                public void run() {
                    pushController.viewDidDisappear();
                }
            });
        }
        return true;
    }

    @Override // com.hyll.Cmd.IAction
    public int execute(TreeNode treeNode, final TreeNode treeNode2, TreeNode treeNode3, int i, int i2) {
        final String str = treeNode2.get("info");
        String str2 = treeNode2.get(UnLockController.MODE);
        this._cfg = treeNode2;
        this._slot = i;
        this._map = treeNode3;
        if (str2.equals(HttpHeaders.HEAD_VALUE_CONNECTION_CLOSE)) {
            closeWnd();
            CmdHelper.sendMessage(this._slot, 0, null);
        } else {
            if (treeNode2.get("widget").isEmpty()) {
                ConfigActivity.topActivity().runOnUiThread(new Runnable() { // from class: com.hyll.Cmd.ActionMngInput.3
                    @Override // java.lang.Runnable
                    public void run() {
                        ActionMngInput.this.createLoadingDialog(treeNode2, str);
                    }
                });
            } else {
                createLoadingDialog2(treeNode2, i2);
            }
            lastslot = i;
        }
        return 0;
    }

    public Dialog createLoadingDialog(TreeNode treeNode, final String str) {
        View viewInflate = LayoutInflater.from(ConfigActivity.topActivity()).inflate(com.hyll.cyhy2.R.layout.dialog_input, (ViewGroup) null);
        _root = (RelativeLayout) viewInflate.findViewById(com.hyll.cyhy2.R.id.dialog_view);
        Button button = (Button) viewInflate.findViewById(com.hyll.cyhy2.R.id.ok);
        Button button2 = (Button) viewInflate.findViewById(com.hyll.cyhy2.R.id.cancel);
        TextView textView = (TextView) viewInflate.findViewById(com.hyll.cyhy2.R.id.label);
        TextView textView2 = (TextView) viewInflate.findViewById(com.hyll.cyhy2.R.id.unit);
        TextView textView3 = (TextView) viewInflate.findViewById(com.hyll.cyhy2.R.id.title);
        this.edit = (EditText) viewInflate.findViewById(com.hyll.cyhy2.R.id.editText);
        ViewGroup viewGroup = (ViewGroup) MainActivity.topActivity().getWindow().getDecorView().findViewById(R.id.content);
        button.setText(Lang.get(str + ".ok"));
        button2.setText(Lang.get(str + ".cancel"));
        textView2.setText(Lang.get(str + ".unit"));
        textView3.setText(Lang.get(str + ".title"));
        textView.setText(Lang.get(str + ".label"));
        String str2 = treeNode.get(Constant.VAD_INPUT);
        if (str2.compareToIgnoreCase("phone") == 0) {
            this.edit.setInputType(3);
        } else if (str2.compareToIgnoreCase("number") == 0) {
            this.edit.setInputType(2);
        }
        if (!Lang.get(str + ".max").isEmpty()) {
            try {
                this.edit.setFilters(new InputFilter[]{new InputFilter.LengthFilter(Integer.parseInt(Lang.get(str + ".max")))});
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        button.setOnClickListener(new View.OnClickListener() { // from class: com.hyll.Cmd.ActionMngInput.4
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                ActionMngInput.closeWnd();
                if (!ActionMngInput.this.edit.getText().toString().isEmpty()) {
                    String str3 = Lang.get(str + ".field");
                    String string = ActionMngInput.this.edit.getText().toString();
                    UtilsApp.gsSwap().set(str3, string);
                    if (!Lang.get(str + "multiply").isEmpty()) {
                        if (string.isEmpty()) {
                            ActionMngInput.this._map.set(str3, "0");
                        } else {
                            ActionMngInput.this._map.set(str3, (Float.parseFloat(string) * Float.parseFloat(Lang.get(str + "multiply"))) + "");
                        }
                    } else {
                        ActionMngInput.this._map.set(str3, string);
                    }
                    CmdHelper.sendMessage(ActionMngInput.this._slot, 0, null);
                    return;
                }
                UtilsDialog.hideWaiting();
                CmdHelper.sendMessage(ActionMngInput.this._slot, -1, null);
            }
        });
        button2.setOnClickListener(new View.OnClickListener() { // from class: com.hyll.Cmd.ActionMngInput.5
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                ActionMngInput.closeWnd();
                UtilsDialog.hideWaiting();
                CmdHelper.sendMessage(ActionMngInput.this._slot, -1, null);
            }
        });
        _root.setGravity(17);
        _root.setClickable(true);
        if (treeNode.get("cancelable").equals("1")) {
            _root.setOnClickListener(new View.OnClickListener() { // from class: com.hyll.Cmd.ActionMngInput.6
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    ActionMngInput.closeWnd();
                }
            });
        }
        _root.setBackgroundColor(DensityUtil.getArgb("80000000"));
        _root.setTag(0);
        viewGroup.addView(_root);
        UtilsDialog.hideWaiting();
        return null;
    }

    public Dialog createLoadingDialog2(TreeNode treeNode, int i) {
        PushController pushController = new PushController(MainActivity.topActivity());
        pushController.createView(treeNode, i);
        pushController.viewDidAppear();
        _wnds.add(pushController);
        return null;
    }
}
