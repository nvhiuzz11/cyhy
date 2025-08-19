package com.hyll.ViewCreator;

import android.graphics.Rect;
import android.graphics.Typeface;
import android.view.View;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.exifinterface.media.ExifInterface;
import com.hyll.Cmd.CmdHelper;
import com.hyll.Controller.ConfigActivity;
import com.hyll.Controller.UnLockController;
import com.hyll.Utils.DensityUtil;
import com.hyll.Utils.Distribute;
import com.hyll.Utils.FontUtil;
import com.hyll.Utils.ImageLoader;
import com.hyll.Utils.TreeNode;
import com.hyll.Utils.UtilsField;
import com.hyll.View.MyRelativeLayout;
import com.hyll.cyhy2.R;

/* loaded from: classes2.dex */
public class CreatorVersion extends IViewCreator {
    TextView _button;
    int _idx;
    int _input;
    TreeNode _node;

    @Override // com.hyll.ViewCreator.IViewCreator
    public String getLabel() {
        return null;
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
    public int create(int i, MyRelativeLayout myRelativeLayout, TreeNode treeNode, Rect rect, float f) {
        Typeface font;
        treeNode.getFloat("scale");
        this._node = treeNode;
        this._idx = i;
        TextView textView = new TextView(myRelativeLayout.getContext());
        this._button = textView;
        textView.setText(ExifInterface.GPS_MEASUREMENT_INTERRUPTED + Distribute.getAppVersion());
        this._button.setTextSize((float) (DensityUtil.px2dip(myRelativeLayout.getContext(), rect.height()) * 0.4d));
        this._button.setTextColor(DensityUtil.getRgb("ffa500"));
        this._button.setGravity(UtilsField.getTextAlignment(this._node.node("style.button")));
        RelativeLayout.LayoutParams layoutParams = new RelativeLayout.LayoutParams(-1, -1);
        layoutParams.topMargin = rect.top;
        layoutParams.leftMargin += rect.left;
        resetRect(treeNode, myRelativeLayout, rect, layoutParams);
        myRelativeLayout.addView(this._button, layoutParams);
        if (this._node.has("longclick")) {
            this._button.setLongClickable(true);
            this._button.setOnLongClickListener(new View.OnLongClickListener() { // from class: com.hyll.ViewCreator.CreatorVersion.1
                @Override // android.view.View.OnLongClickListener
                public boolean onLongClick(View view) {
                    CmdHelper.viewAction(CreatorVersion.this._vidx, CreatorVersion.this._widget, CreatorVersion.this._node.node("longclick"), null, CreatorVersion.this._trans);
                    return false;
                }
            });
        } else {
            this._button.setClickable(false);
        }
        if (this._node.has("style.text")) {
            float f2 = this._node.getFloat("style.text.scale");
            if (f2 > 0.01d) {
                this._button.setTextSize(DensityUtil.px2dip(myRelativeLayout.getContext(), rect.height()) * f2);
            }
            String str = this._node.get("style.text.color");
            if (!str.isEmpty()) {
                this._button.setTextColor(DensityUtil.getRgb(str));
            }
            String str2 = this._node.get("style.text.background");
            if (str2.equalsIgnoreCase("transparent")) {
                this._button.setBackgroundResource(R.drawable.transparent);
            } else if (!str2.isEmpty()) {
                this._button.setBackground(ImageLoader.getDrawable(ConfigActivity.topActivity(), str2));
            }
            String str3 = this._node.get("style.text.font");
            if (!str3.isEmpty() && (font = FontUtil.getFont(myRelativeLayout.getContext(), str3)) != null) {
                this._button.setTypeface(font);
            }
        }
        if (this._node.has("return")) {
            return this._node.getInt("return");
        }
        return layoutParams.height;
    }

    private void resetRect(TreeNode treeNode, MyRelativeLayout myRelativeLayout, Rect rect, RelativeLayout.LayoutParams layoutParams) {
        int i = myRelativeLayout._ih;
        int i2 = myRelativeLayout._iw;
        float fWidth = treeNode.getFloat("offset");
        TreeNode treeNodeNode = treeNode.node("align");
        String str = treeNodeNode.get(UnLockController.MODE);
        if (fWidth < 0.001d) {
            fWidth = rect.width() * 0.15f;
        }
        if (str.isEmpty()) {
            layoutParams.leftMargin = (int) (rect.left + fWidth);
            layoutParams.topMargin = rect.top;
            layoutParams.width = (int) (rect.width() - (fWidth * 2.0f));
            layoutParams.height = rect.height();
            return;
        }
        if (str.equals("left")) {
            if (treeNodeNode.getFloat("height") < 0.1d) {
                int i3 = rect.bottom;
            }
            float f = treeNodeNode.getFloat("scale");
            DensityUtil.dip2px(myRelativeLayout.getContext(), treeNodeNode.getFloat("marginTop"));
            layoutParams.leftMargin = DensityUtil.dip2px(myRelativeLayout.getContext(), treeNodeNode.getFloat("marginLeft"));
            layoutParams.rightMargin = DensityUtil.dip2px(myRelativeLayout.getContext(), treeNodeNode.getInt("marginRight"));
            layoutParams.topMargin = rect.top;
            layoutParams.width = (int) (rect.width() * f);
            layoutParams.height = rect.height();
            return;
        }
        if (str.equals("right")) {
            if (DensityUtil.dip2px(myRelativeLayout.getContext(), treeNodeNode.getFloat("height")) < 0.1d) {
                int i4 = rect.bottom;
            }
            float f2 = treeNodeNode.getFloat("scale");
            DensityUtil.dip2px(myRelativeLayout.getContext(), treeNodeNode.getFloat("marginTop"));
            layoutParams.leftMargin = (int) ((i2 - DensityUtil.dip2px(myRelativeLayout.getContext(), treeNodeNode.getFloat("marginRight"))) - (rect.width() * f2));
            layoutParams.rightMargin = DensityUtil.dip2px(myRelativeLayout.getContext(), treeNodeNode.getInt("marginRight"));
            layoutParams.topMargin = rect.top;
            layoutParams.width = (int) (rect.right * f2);
            layoutParams.height = rect.height();
            return;
        }
        if (str.equals("leftBottom")) {
            if (treeNodeNode.getFloat("height") < 0.1d) {
                int i5 = rect.bottom;
            }
            float f3 = treeNodeNode.getFloat("scale");
            float fDip2px = (i - DensityUtil.dip2px(myRelativeLayout.getContext(), treeNodeNode.getFloat("marginBottom"))) - rect.height();
            layoutParams.leftMargin = DensityUtil.dip2px(myRelativeLayout.getContext(), treeNodeNode.getFloat("marginLeft"));
            layoutParams.rightMargin = DensityUtil.dip2px(myRelativeLayout.getContext(), treeNodeNode.getInt("marginRight"));
            layoutParams.topMargin = (int) fDip2px;
            layoutParams.width = (int) (rect.width() * f3);
            layoutParams.height = rect.height();
            return;
        }
        if (str.equals("rightBotton")) {
            if (treeNodeNode.getFloat("height") < 0.1d) {
                int i6 = rect.bottom;
            }
            float f4 = treeNodeNode.getFloat("scale");
            float fDip2px2 = (i - DensityUtil.dip2px(myRelativeLayout.getContext(), treeNodeNode.getFloat("marginBottom"))) - rect.height();
            layoutParams.leftMargin = (int) ((i2 - DensityUtil.dip2px(myRelativeLayout.getContext(), treeNodeNode.getFloat("marginRight"))) - (rect.width() * f4));
            layoutParams.rightMargin = DensityUtil.dip2px(myRelativeLayout.getContext(), treeNodeNode.getInt("marginRight"));
            layoutParams.topMargin = (int) fDip2px2;
            layoutParams.width = (int) (rect.right * f4);
            layoutParams.height = rect.height();
        }
    }
}
