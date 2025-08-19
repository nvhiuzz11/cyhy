package com.hyll.ViewCreator;

import android.content.Intent;
import android.graphics.Rect;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RelativeLayout;
import android.widget.TextView;
import com.hyll.Cmd.IAction;
import com.hyll.Controller.ConfigActivity;
import com.hyll.Utils.Lang;
import com.hyll.Utils.TreeNode;
import com.hyll.Utils.Utils;
import com.hyll.View.MyRelativeLayout;
import com.karics.library.zxing.android.CaptureActivity;
import com.lzy.okgo.OkGo;
import com.tencent.connect.common.Constants;

/* loaded from: classes2.dex */
public class CreatorScanCode extends IViewCreator {
    private static final int REQUEST_CODE_SCAN = 0;
    Button _button;
    int _input;
    TextView _label;
    RelativeLayout _layout;
    EditText _text;
    long _flag = 0;
    long _timer = 0;
    String chnl_id = "";
    private View.OnClickListener btnClick = new View.OnClickListener() { // from class: com.hyll.ViewCreator.CreatorScanCode.1
        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            if (Utils.canCamera(true)) {
                Intent intent = new Intent(ConfigActivity.topActivity(), (Class<?>) CaptureActivity.class);
                ConfigActivity.topActivity().setCallView(CreatorScanCode.this);
                ConfigActivity.topActivity().startActivityForResult(intent, 0);
            }
        }
    };
    protected Handler handler = new Handler(Looper.getMainLooper());
    protected Runnable runnable = new Runnable() { // from class: com.hyll.ViewCreator.CreatorScanCode.2
        @Override // java.lang.Runnable
        public void run() {
            long jCurrentTimeMillis = System.currentTimeMillis() - CreatorScanCode.this._timer;
            if (CreatorScanCode.this._flag > 0 && jCurrentTimeMillis < OkGo.DEFAULT_MILLISECONDS) {
                CreatorScanCode.this._button.setText(((int) (60 - (jCurrentTimeMillis / 1000))) + "");
                CreatorScanCode.this.handler.postDelayed(this, 1000L);
            } else {
                CreatorScanCode.this._flag = 0L;
                CreatorScanCode.this._button.setText(Lang.get(CreatorScanCode.this._node, "valid"));
            }
        }
    };
    IAction.Delegate hSend = new IAction.Delegate() { // from class: com.hyll.ViewCreator.CreatorScanCode.3
        @Override // com.hyll.Cmd.IAction.Delegate
        public void beginExecute(int i, TreeNode treeNode) {
        }

        @Override // com.hyll.Cmd.IAction.Delegate
        public void endExecute(int i, TreeNode treeNode) {
        }

        @Override // com.hyll.Cmd.IAction.Delegate
        public void finishExecute(int i, TreeNode treeNode) {
            if (i == 0) {
                CreatorScanCode.this.onStart();
            } else {
                CreatorScanCode.this._flag = 0L;
                CreatorScanCode.this._timer = 0L;
            }
        }

        @Override // com.hyll.Cmd.IAction.Delegate
        public void exceptinExecute(int i, TreeNode treeNode) {
            CreatorScanCode.this._flag = 0L;
            CreatorScanCode.this._timer = 0L;
        }
    };

    @Override // com.hyll.ViewCreator.IViewCreator
    public void onDestroy() {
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
    public int create(int i, MyRelativeLayout myRelativeLayout, TreeNode treeNode, Rect rect, float f) {
        if (treeNode.has("rate")) {
            f = treeNode.getFloat("rate");
        }
        float f2 = f;
        this._vidx = i;
        this._trans = myRelativeLayout.trans();
        this._prect = new Rect(rect);
        this._node = treeNode;
        this._parent = myRelativeLayout;
        initSizeFlat();
        this._layout = new RelativeLayout(myRelativeLayout.getContext());
        this._label = new TextView(myRelativeLayout.getContext());
        this._text = new EditText(myRelativeLayout.getContext());
        this._button = new Button(myRelativeLayout.getContext());
        this._label.setText(Lang.get(treeNode, "label"));
        if (!this._node.get("hint").isEmpty()) {
            this._text.setHint(Lang.get(this._node.get("hint")));
        }
        styleLabel(this._label);
        styleFieldLabel(this._text);
        styleSmallButton(this._button);
        styleListBackground(this._layout, rect);
        styleSeparator(this._layout, rect);
        addListIcon(this._layout, rect);
        setListLabelLayoutParams(this._layout, this._label, rect, f2);
        setListTextBottomLayout(this._layout, this._text, this._button, rect, f2);
        this._text.setPadding(5, 0, 0, 0);
        this._text.setGravity(19);
        this._label.setSingleLine();
        RelativeLayout.LayoutParams layoutParams = new RelativeLayout.LayoutParams(-1, -1);
        layoutParams.leftMargin = rect.left;
        layoutParams.topMargin = rect.top;
        layoutParams.width = rect.width();
        layoutParams.height = rect.height();
        myRelativeLayout.addView(this._layout, layoutParams);
        this._button.setOnClickListener(this.btnClick);
        return rect.height();
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public void setField(String str) {
        String[] strArrSplit = str.split(":");
        if ((str.contains("module:") || str.contains("mod:")) && strArrSplit.length == 3) {
            this.chnl_id = strArrSplit[1];
            this._text.setText(strArrSplit[2]);
        } else {
            this._text.setText(str);
        }
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public boolean setField(TreeNode treeNode) {
        if (this._text == null || treeNode == null) {
            return false;
        }
        treeNode.set(this._node.get("field"), this._text.getText().toString());
        if (!this._node.get("field").equals(Constants.JumpUrlConstants.URL_KEY_OPENID)) {
            return true;
        }
        if (!this.chnl_id.isEmpty()) {
            treeNode.set("chnl_id", this.chnl_id);
            return true;
        }
        treeNode.set("chnl_id", this._node.get("chnl_id"));
        return true;
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public String getLabel() {
        return this._node.get("field");
    }

    void onStart() {
        this._timer = System.currentTimeMillis();
        this._flag = 1L;
        this._button.setText("60");
        this.handler.postDelayed(this.runnable, 1000L);
    }
}
