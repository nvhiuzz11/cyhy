package com.hyll.ViewCreator;

import android.graphics.Rect;
import android.util.Log;
import android.view.View;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.exifinterface.media.ExifInterface;
import com.bigkoo.pickerview.TimePickerView;
import com.hyll.Controller.UnLockController;
import com.hyll.Utils.DateTime;
import com.hyll.Utils.Lang;
import com.hyll.Utils.TreeNode;
import com.hyll.Utils.UtilsApp;
import com.hyll.Utils.UtilsField;
import com.hyll.View.MyRelativeLayout;
import java.util.Calendar;
import java.util.Date;

/* loaded from: classes2.dex */
public class CreatorAbsDate extends IViewCreator {
    Date _date;
    TextView _picker;
    TimePickerView _pvTime;
    String _val = "";
    String _fmt = "Y-m-d";
    Calendar dateAndTime = Calendar.getInstance();

    @Override // com.hyll.ViewCreator.IViewCreator
    public void changeLang(TreeNode treeNode) {
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public boolean verify() {
        return false;
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public void setTrans(String str) {
        this._trans = str;
        if (this._node.get("init_trans").isEmpty()) {
            return;
        }
        TreeNode treeNodeNode = UtilsApp.gsTrans().node(this._trans);
        String str2 = this._node.get("init_trans");
        String str3 = this._node.get("init_mode");
        String str4 = treeNodeNode.get(str2);
        if (str4.length() != 8) {
            if (str4.length() == 6) {
                str4 = str3.equals("min") ? str4 + "01" : str4 + "31";
            } else if (str4.length() == 4) {
                str4 = str3.equals("min") ? str4 + "0101" : str4 + "1231";
            }
        }
        this._date.setTime(DateTime.parser(str4, "yyyyMMdd") * 1000);
        if (str3.equals("min")) {
            this._date.setHours(0);
            this._date.setMinutes(0);
            this._date.setSeconds(0);
        } else {
            this._date.setHours(23);
            this._date.setMinutes(59);
            this._date.setSeconds(59);
        }
        this.dateAndTime.setTime(this._date);
        this._pvTime.setDate(this.dateAndTime);
        String strFmtVal = fmtVal();
        this._val = strFmtVal;
        this._picker.setText(strFmtVal);
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public int create(int i, MyRelativeLayout myRelativeLayout, TreeNode treeNode, Rect rect, float f) throws NumberFormatException {
        this._picker = new TextView(myRelativeLayout.getContext());
        this._vidx = i;
        this._gv = this._picker;
        this._prect = new Rect(rect);
        this._node = treeNode;
        this._parent = myRelativeLayout;
        initSize();
        String str = this._trans;
        styleLabel(this._picker);
        if (!this._node.get("fmt").isEmpty()) {
            this._fmt = this._node.get("fmt");
        }
        this._date = this.dateAndTime.getTime();
        RelativeLayout.LayoutParams layoutParams = new RelativeLayout.LayoutParams(-1, -1);
        layoutParams.leftMargin = (int) this.il;
        layoutParams.topMargin = (int) this.it;
        layoutParams.width = (int) this.iw;
        layoutParams.height = (int) this.ih;
        TimePickerView.Builder builder = new TimePickerView.Builder(myRelativeLayout.getContext(), new TimePickerView.OnTimeSelectListener() { // from class: com.hyll.ViewCreator.CreatorAbsDate.1
            @Override // com.bigkoo.pickerview.TimePickerView.OnTimeSelectListener
            public void onCancel() {
            }

            @Override // com.bigkoo.pickerview.TimePickerView.OnTimeSelectListener
            public void onTimeSelect(Date date, View view) {
                CreatorAbsDate.this._date = date;
                CreatorAbsDate.this.dateAndTime.setTime(CreatorAbsDate.this._date);
                CreatorAbsDate creatorAbsDate = CreatorAbsDate.this;
                creatorAbsDate._val = creatorAbsDate.fmtVal();
                CreatorAbsDate.this._picker.setText(CreatorAbsDate.this._val);
                if (CreatorAbsDate.this._node.get("field").isEmpty()) {
                    return;
                }
                if (CreatorAbsDate.this._node.get("updateField").equals("1")) {
                    TreeNode treeNode2 = new TreeNode();
                    treeNode2.set(CreatorAbsDate.this._node.get("field"), CreatorAbsDate.this._date.getTime() / 1000);
                    ViewHelper.updateField(CreatorAbsDate.this._vidx, treeNode2);
                } else {
                    if (CreatorAbsDate.this._node.get("updateField").isEmpty()) {
                        return;
                    }
                    IViewCreator creator = ViewHelper.getCreator(CreatorAbsDate.this._vidx, CreatorAbsDate.this._node.get("updateField"));
                    TreeNode treeNode3 = new TreeNode();
                    treeNode3.set(CreatorAbsDate.this._node.get("field"), CreatorAbsDate.this._date.getTime() / 1000);
                    if (creator != null) {
                        creator.onTrigger(0, treeNode3);
                    }
                }
            }
        });
        if (this._node.get(UnLockController.MODE).equals("datetime")) {
            builder.setType(new boolean[]{true, true, true, true, true, true});
        } else if (this._node.get(UnLockController.MODE).equals("month")) {
            builder.setType(new boolean[]{true, true, false, false, false, false});
        } else if (this._node.get(UnLockController.MODE).equals("year")) {
            builder.setType(new boolean[]{true, false, false, false, false, false});
        } else {
            builder.setType(new boolean[]{true, true, true, false, false, false});
        }
        this._pvTime = builder.build();
        String str2 = this._node.get("offset");
        try {
            if (!str2.isEmpty()) {
                char cCharAt = str2.charAt(0);
                if (cCharAt == 'd') {
                    this.dateAndTime.setTimeInMillis(this._date.getTime() + (Long.parseLong(str2.substring(1)) * 60 * 60 * 24 * 1000));
                } else if (cCharAt == 'h') {
                    this.dateAndTime.setTimeInMillis(this._date.getTime() + (Long.parseLong(str2.substring(1)) * 60 * 60 * 1000));
                } else if (cCharAt == 'm') {
                    this.dateAndTime.setTimeInMillis(this._date.getTime() + (Long.parseLong(str2.substring(1)) * 60 * 1000));
                } else if (cCharAt == 's') {
                    this.dateAndTime.setTimeInMillis(this._date.getTime() + (Long.parseLong(str2.substring(1)) * 1000));
                }
            }
        } catch (Exception unused) {
        }
        this._date = this.dateAndTime.getTime();
        String strFmtVal = fmtVal();
        this._val = strFmtVal;
        this._picker.setText(strFmtVal);
        if (this._node.get("field").startsWith("sysrun")) {
            UtilsField.config().set(this._node.get("field"), this._date.getTime() / 1000);
            Log.e("lllswap set2", this._node.get("field") + " " + (this._date.getTime() / 1000));
            Log.e("lllswap", UtilsApp.gsSwap().get("sysrun.inst_member.date"));
        } else if (this._node.get("updateField").equals("1") && !this._node.get("field").isEmpty()) {
            TreeNode treeNode2 = new TreeNode();
            treeNode2.set(this._node.get("field"), this._date.getTime() / 1000);
            ViewHelper.updateField(this._vidx, treeNode2);
        }
        if (!treeNode.get("disabled").equals("1")) {
            this._picker.setOnClickListener(new View.OnClickListener() { // from class: com.hyll.ViewCreator.CreatorAbsDate.2
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    CreatorAbsDate.this._pvTime.show();
                }
            });
        }
        myRelativeLayout.addView(this._picker, layoutParams);
        if (ViewHelper.hasBind(treeNode)) {
            TreeNode treeNode3 = new TreeNode();
            treeNode3.set(this._node.get("field"), ViewHelper.getBind(treeNode));
            updateField(treeNode3);
        }
        return rect.height();
    }

    public String fmtVal() {
        String str = this._fmt;
        if (!this._node.get("formatField").isEmpty()) {
            String str2 = UtilsApp.gsSwap().get(this._node.get("formatField"));
            if (str2.equals("Y")) {
                str = "Y";
            } else {
                str = (str2.equals("M") || str2.equals(ExifInterface.LONGITUDE_WEST)) ? "Y-M" : "Y-M-D";
            }
        }
        return DateTime.format(this.dateAndTime.getTimeInMillis(), str, 0);
    }

    public String fmtField() {
        String str = this._node.get("fldfmt");
        if (str.isEmpty()) {
            return (this.dateAndTime.getTime().getTime() / 1000) + "";
        }
        return DateTime.format(this.dateAndTime.getTimeInMillis(), str, 0);
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public boolean setField(TreeNode treeNode) {
        if (this._picker == null) {
            return false;
        }
        if (treeNode == null) {
            return true;
        }
        treeNode.set(this._node.get("field"), fmtField());
        return true;
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public void saveField() {
        if (ViewHelper.hasBind(this._node)) {
            ViewHelper.setBind(this._vidx, this._node, (this.dateAndTime.getTime().getTime() / 1000) + "");
        }
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public boolean updateField(TreeNode treeNode) throws NumberFormatException {
        if (this._picker == null) {
            return false;
        }
        updateValue(treeNode.get(this._node.get("field")));
        this._picker.setText((Lang.get(this._node, "field_prefix") + this._val) + Lang.get(this._node, "field_subfix"));
        return true;
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public String getLabel() {
        return this._node.get("field");
    }

    public void updateValue(String str) throws NumberFormatException {
        long time;
        if (str.isEmpty()) {
            time = this._date.getTime();
        } else if (str.length() == 10) {
            time = Long.parseLong(str) * 1000;
        } else if (str.length() != 13) {
            return;
        } else {
            time = Long.parseLong(str);
        }
        this._date.setTime(time);
        this.dateAndTime.setTime(this._date);
        this._pvTime.setDate(this.dateAndTime);
        this._val = fmtVal();
    }
}
