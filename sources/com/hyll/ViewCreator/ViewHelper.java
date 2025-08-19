package com.hyll.ViewCreator;

import android.graphics.Rect;
import android.view.View;
import android.widget.Button;
import android.widget.RelativeLayout;
import com.baidu.speech.asr.SpeechConstant;
import com.hyll.Activity.MainActivity;
import com.hyll.Controller.ConfigActivity;
import com.hyll.Data.DataHelper;
import com.hyll.Utils.DbUtil;
import com.hyll.Utils.DensityUtil;
import com.hyll.Utils.Distribute;
import com.hyll.Utils.MyApplication;
import com.hyll.Utils.TreeNode;
import com.hyll.Utils.UtilsApp;
import com.hyll.Utils.UtilsField;
import com.hyll.View.MyRelativeLayout;
import com.tencent.connect.common.Constants;
import com.touchid.fingerprint.FingerprintVerifyManager;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/* loaded from: classes2.dex */
public class ViewHelper {
    static int _idx = 1;
    static String _strLang;
    static Map<String, Class> _creators = new TreeMap();
    static Map<Integer, List<IViewCreator>> _views = new TreeMap();
    static Map<String, View> _vlist = new TreeMap();
    static Map<Integer, View> _responder = new TreeMap();
    static List<Btn> _btns = new ArrayList();

    static class Btn {
        public RelativeLayout.LayoutParams p;
        public View v;
    }

    public static int createVertical(int i, TreeNode treeNode, View view, Rect rect) {
        return 0;
    }

    public static View getResponder(int i) {
        return null;
    }

    public static void setResponder(int i, View view) {
    }

    static void init() {
        if (_creators.isEmpty()) {
            _creators.put("space", CreatorSpace.class);
            _creators.put("absslider", CreatorAbsSlider.class);
            _creators.put("absstepslider", CreatorAbsSliderStep.class);
            _creators.put("absimg", CreatorAbsImg.class);
            _creators.put("absimglocal", CreatorAbsImgLocal.class);
            _creators.put("absimgpicker", CreatorAbsImgPicker.class);
            _creators.put("absprocess", CreatorAbsProcess.class);
            _creators.put("absimglab", CreatorAbsImgLab.class);
            _creators.put("absswitch", CreatorAbsSwitch.class);
            _creators.put("absbtn", CreatorAbsBtn.class);
            _creators.put("absbtnscan", CreatorAbsBtnScan.class);
            _creators.put("absver", CreatorAbsVersion.class);
            _creators.put("absimgbtn", CreatorAbsImgBtn.class);
            _creators.put("absimgstbtn", CreatorAbsImgStBtn.class);
            _creators.put("abslabel", CreatorAbsLabel.class);
            _creators.put("abslabvar", CreatorAbsLabelVariant.class);
            _creators.put("abstexthint", CreatorAbsTextHint.class);
            _creators.put("absmline", CreatorAbsMulLabel.class);
            _creators.put("absani", CreatorAbsImgAmi.class);
            _creators.put("absimglstami", CreatorAbsImLstAmi.class);
            _creators.put("absimglst", CreatorAbsImLstAmi.class);
            _creators.put("absimgtimeout", CreatorAbsImgTimeout.class);
            _creators.put("abscircle", CreatorAbsCircle.class);
            _creators.put("absbtnlst", CreatorAbsBtnList.class);
            _creators.put("absimgro", CreatorAbsImgRotate.class);
            _creators.put("absimrandmove", CreatorAbsImgRandMove.class);
            _creators.put("absgrp", CreatorAbsGroupView.class);
            _creators.put("abssscale", CreatorAbsScaleView.class);
            _creators.put("absstretch", CreatorAbsStretchView.class);
            _creators.put("absgrplst", CreatorAbsGroupList.class);
            _creators.put("absgrpdatalst", CreatorAbsGroupDataList.class);
            _creators.put("absscroll", CreatorAbsScrollView.class);
            _creators.put("absscroll2", CreatorAbsScrollView2.class);
            _creators.put("absmapview", CreatorAbsMapView.class);
            _creators.put("absmap", CreatorAbsMap.class);
            _creators.put("absswbtn", CreatorAbsSwBtn.class);
            _creators.put("abssw", CreatorAbsSw.class);
            _creators.put("abstimer", CreatorAbsTimer.class);
            _creators.put("abstimerprog", CreatorAbsTimerProgress.class);
            _creators.put("absweb", CreatorAbsWebview.class);
            _creators.put("absvcode", CreatorAbsValidHint.class);
            _creators.put("absavatar", CreatorAbsAvatar.class);
            _creators.put("absvoice", CreatorAbsVoice.class);
            _creators.put("abslabtips", CreatorAbsLabTips.class);
            _creators.put("absimgslide", CreatorAbsImSlide.class);
            _creators.put("absobdlist", CreatorAbsObdListCode.class);
            _creators.put("absscanami", CreatorAbsObdScan.class);
            _creators.put("absdate", CreatorAbsDate.class);
            _creators.put("absimgstami", CreatorAbsLstStAmi.class);
            _creators.put("abstabstrip", CreatorAbsTabtrip.class);
            _creators.put("absdatalist", CreatorDataList.class);
            _creators.put("absrecyclist", CreatorAbsRecyclerList.class);
            _creators.put("absrecycview", CreatorAbsRecyclerView.class);
            _creators.put("absdatahori", CreatorAbsDataHorizontal.class);
            _creators.put("absradio", CreatorAbsRadio.class);
            _creators.put("absradiogrp", CreatorAbsRadioGroup.class);
            _creators.put("abswheeltime", CreatorAbsWheelTime.class);
            _creators.put("abswheelopt", CreatorAbsWheelOption.class);
            _creators.put("abswheel", CreatorAbsWheel.class);
            _creators.put("scancode", CreatorScanCode.class);
            _creators.put("imglst", CreatorImageScroll.class);
            _creators.put("btnlist", CreatorButtonList.class);
            _creators.put("btnsel", CreatorAbsBtnSelect.class);
            _creators.put("absbtnsel", CreatorAbsBtnSelect.class);
            _creators.put("abscheck", CreatorAbsCheck.class);
            _creators.put("version", CreatorVersion.class);
            _creators.put("listitem", CreatorListItem.class);
            _creators.put("areapicker", CreatorAreaPicker.class);
            _creators.put("listpicker", CreatorListPicker.class);
            _creators.put("pickerdate", CreatorPickerDate.class);
            _creators.put("listswitch", CreatorListSwitch.class);
            _creators.put("listcheck", CreatorListCheck.class);
            _creators.put("labelfield", CreatorLabelField.class);
            _creators.put("textfield", CreatorTextField.class);
            _creators.put("textaddr", CreatorTextAddress.class);
            _creators.put("listrepeat", CreatorListRepeat.class);
            _creators.put("textarea", CreatorTextArea.class);
            _creators.put("image", CreatorImage.class);
            _creators.put("texthint", CreatorTextHint.class);
            _creators.put("texthintpwd", CreatorTextHint.class);
            _creators.put("button", CreatorButton.class);
            _creators.put("valid", CreatorListValid.class);
            _creators.put("validhint", CreatorValidHint.class);
            _creators.put("complex", CreatorComplex.class);
            _creators.put("tblist", CreatorTableList.class);
            _creators.put("listproc", CreatorListProcess.class);
            _creators.put("tbform", CreatorTableSession.class);
            _creators.put("abstbform", CreatorAbsObdListCode.class);
            _creators.put("absmultcheck", CreatorAbsCheckMult.class);
            _creators.put("absmpgrpbar", CreatorAbsMPGroupBars.class);
            _creators.put("absmpcharline", CreatorAbsMPChartLine.class);
            _creators.put("absmpcharpie", CreatorAbsMPChartPie.class);
            _creators.put("absmpcharlines", CreatorAbsMPChartLines.class);
            _creators.put("abslistinfo", CreatorAbsListInfo.class);
            _creators.put("abscirclemenu", CreatorAbsCircle.class);
            _creators.put("absbleconn", CreatorAbsBleConn.class);
            _creators.put("vertical", CreatorAbsVerticalView.class);
            _creators.put("container", CreatorContainer.class);
            _creators.put("daterange", CreatorListDateRange.class);
            _creators.put("abslistview", CreatorAbsListView.class);
            _creators.put("abstreeview", CreatorAbsTreeView.class);
            _creators.put("abstableaddr", CreatorTableAddr.class);
            _creators.put("listaddrpicker", CreatorListAddressPicker.class);
            _creators.put("absrssislider", CreatorAbsBleRSSI.class);
            MyApplication.getInstance().initViewCreateor(_creators);
        }
    }

    public static int getViewId() {
        int i = _idx;
        _idx = i + 1;
        return i;
    }

    public static int initVid() {
        int i = _idx;
        _idx = i + 1;
        _views.put(Integer.valueOf(i), new ArrayList());
        return i;
    }

    public static void addBtn(Button button, RelativeLayout.LayoutParams layoutParams) {
        Btn btn = new Btn();
        btn.p = layoutParams;
        btn.v = button;
        _btns.add(btn);
    }

    public static int create(TreeNode treeNode, TreeNode treeNode2, MyRelativeLayout myRelativeLayout, Rect rect) {
        int i = _idx;
        _idx = i + 1;
        _views.put(Integer.valueOf(i), new ArrayList());
        init();
        return create(treeNode, treeNode2, myRelativeLayout, rect, i);
    }

    public static boolean checkMenuRole(String str) {
        return str.isEmpty() || !DataHelper.getcfg(new StringBuilder().append("role.menurole.").append(str).toString()).equals("0");
    }

    public static boolean checkDevRole(String str) {
        return str.isEmpty() || !DataHelper.getcfg(new StringBuilder().append("role.devrole.").append(str).toString()).equals("0");
    }

    public static boolean checkUserRole(String str) {
        return str.isEmpty() || str.equals("220013") || !DataHelper.getcfg(new StringBuilder().append("role.usrrole.").append(str).toString()).equals("0");
    }

    public static boolean checkRole(TreeNode treeNode) {
        String str = treeNode.get("mrole");
        String str2 = treeNode.get("drole");
        String str3 = treeNode.get("urole");
        treeNode.get("dmenu");
        String str4 = treeNode.get("check");
        treeNode.get("chkmod");
        UtilsField.curdev();
        String str5 = treeNode.get(Constants.PARAM_PLATFORM);
        if (!str5.isEmpty() && (!str5.contains("ads") || str5.contains("android"))) {
            return false;
        }
        String str6 = treeNode.get("showlang");
        if (!str6.isEmpty() && !str6.equals(Distribute.getLanguage())) {
            return false;
        }
        String str7 = treeNode.get("skiplang");
        if (!str7.isEmpty() && str7.equals(Distribute.getLanguage())) {
            return false;
        }
        if (!str2.isEmpty() && DataHelper.getcfg("role.devrole." + str2).equals("0")) {
            return false;
        }
        if (!str3.isEmpty() && !str3.equals("220013") && DataHelper.getcfg("role.usrrole." + str3).equals("0")) {
            return false;
        }
        if (!str.isEmpty() && DataHelper.getcfg("role.menurole." + str).equals("0")) {
            return false;
        }
        if (str4.isEmpty()) {
            return true;
        }
        return checkCond(str4);
    }

    public static boolean checkCond(String str) {
        TreeNode treeNodeCurdev;
        TreeNode treeNodeGsAppCfg = UtilsApp.gsAppCfg();
        if (str.compareToIgnoreCase(DbUtil.touchid) == 0) {
            return FingerprintVerifyManager.canAuthenticate(ConfigActivity.topActivity()) > 0;
        }
        if (str.compareToIgnoreCase("phone_unbind") == 0) {
            return UtilsField.bphone().isEmpty();
        }
        if (str.compareToIgnoreCase("phone_bind") == 0) {
            return !UtilsField.bphone().isEmpty();
        }
        if (str.compareToIgnoreCase("has_wexin") == 0) {
            return !treeNodeGsAppCfg.get("application.third.weixin.appid").isEmpty();
        }
        if (str.compareToIgnoreCase("has_qq") == 0) {
            return !treeNodeGsAppCfg.get("application.third.qq.appid").isEmpty();
        }
        if (str.compareToIgnoreCase("skincolor") == 0) {
            return treeNodeGsAppCfg.has("widget.skin.colors");
        }
        if (str.compareToIgnoreCase("ble_conn") == 0) {
            TreeNode treeNodeCurdev2 = UtilsField.curdev();
            return treeNodeCurdev2 != null && treeNodeCurdev2.get("btol").equals("1");
        }
        if (str.compareToIgnoreCase("ble_unconn") == 0) {
            TreeNode treeNodeCurdev3 = UtilsField.curdev();
            return (treeNodeCurdev3 == null || treeNodeCurdev3.get("btol").equals("1")) ? false : true;
        }
        if (str.compareToIgnoreCase("ble_unbound") == 0 && (treeNodeCurdev = UtilsField.curdev()) != null) {
            treeNodeCurdev.get("btol").equals("1");
        }
        if (str.compareToIgnoreCase("ble_bound") != 0) {
            return true;
        }
        TreeNode treeNodeCurdev4 = UtilsField.curdev();
        return (treeNodeCurdev4 == null || treeNodeCurdev4.get("btol").equals("1")) ? false : true;
    }

    public static int createView(TreeNode treeNode, MyRelativeLayout myRelativeLayout, TreeNode treeNode2, int i) {
        if (treeNode2.get("full").equals("1")) {
            myRelativeLayout._iw = MainActivity._width;
            myRelativeLayout._ih = MainActivity._app_height;
            myRelativeLayout._vw = treeNode2.getInt("width");
            myRelativeLayout._vh = treeNode2.getInt("height");
        } else {
            float f = ConfigActivity._width / treeNode2.getFloat("full_width");
            myRelativeLayout._iw = (int) (treeNode2.getFloat("width") * f);
            myRelativeLayout._ih = (int) (treeNode2.getFloat("height") * f);
            myRelativeLayout._vw = treeNode2.getInt("width");
            myRelativeLayout._vh = treeNode2.getInt("height");
        }
        RelativeLayout.LayoutParams layoutParams = new RelativeLayout.LayoutParams(-1, -1);
        layoutParams.leftMargin = 0;
        layoutParams.topMargin = 0;
        layoutParams.width = myRelativeLayout._iw;
        layoutParams.height = myRelativeLayout._ih;
        myRelativeLayout.setLayoutParams(layoutParams);
        return create(treeNode, treeNode2, myRelativeLayout, new Rect(0, 0, myRelativeLayout._iw, myRelativeLayout._ih), i);
    }

    public static int create(TreeNode treeNode, TreeNode treeNode2, MyRelativeLayout myRelativeLayout, Rect rect, int i) {
        int iDip2px;
        float f;
        float f2;
        long j;
        float f3;
        TreeNode treeNode3;
        IViewCreator iViewCreatorNewViewCreator;
        float f4;
        List<IViewCreator> viewList = getViewList(i);
        Rect rect2 = new Rect();
        float f5 = treeNode2.getFloat("linespace");
        float f6 = treeNode2.getFloat("lineheight");
        float f7 = rect.top;
        float f8 = rect.left;
        TreeNode treeNodeNode = treeNode2.node("items");
        float f9 = treeNode2.getFloat("rate");
        float fDip2px = DensityUtil.dip2px(myRelativeLayout.getContext(), f5);
        init();
        if (treeNode2.getFloat("lineheight_px") > 10.0f) {
            f = treeNode2.getFloat("lineheight_px");
        } else {
            if (f6 < 0.1d) {
                iDip2px = DensityUtil.dip2px(myRelativeLayout.getContext(), 40.0f);
            } else {
                iDip2px = DensityUtil.dip2px(myRelativeLayout.getContext(), f6);
            }
            f = iDip2px;
        }
        float f10 = f;
        long j2 = 4576918229304087675L;
        if (fDip2px < 0.01d) {
            fDip2px = 1.0f;
        }
        float f11 = fDip2px;
        if (f9 < 0.01d) {
            f9 = 0.38f;
        }
        float f12 = f9;
        Iterator<String> it = treeNodeNode.enumerator(-14).iterator();
        int iCreate = 0;
        float fDip2px2 = f7;
        while (it.hasNext()) {
            TreeNode treeNodeNode2 = treeNodeNode.node(it.next());
            if (checkRole(treeNodeNode2) && (iViewCreatorNewViewCreator = newViewCreator(treeNodeNode2.get("type"), treeNode)) != null) {
                float f13 = treeNodeNode2.getFloat("height");
                iViewCreatorNewViewCreator.setId(treeNodeNode2.get("id"));
                if (treeNodeNode2.get("height").equals("match")) {
                    f4 = rect.bottom - rect.top;
                    treeNode3 = treeNodeNode;
                    f2 = f10;
                    j = 4576918229304087675L;
                } else {
                    treeNode3 = treeNodeNode;
                    f2 = f10;
                    j = 4576918229304087675L;
                    f4 = ((double) f13) < 0.01d ? f2 : myRelativeLayout._sx * f13;
                }
                rect2.set((int) f8, (int) fDip2px2, rect.right, (int) (f4 + fDip2px2));
                adjustLayout(rect, rect2, treeNodeNode2);
                viewList.add(iViewCreatorNewViewCreator);
                f3 = fDip2px2;
                iCreate = iViewCreatorNewViewCreator.create(i, myRelativeLayout, treeNodeNode2, rect2, f12);
                if (iCreate >= 0) {
                    fDip2px2 = f3 + iCreate + f11 + DensityUtil.dip2px(myRelativeLayout.getContext(), treeNodeNode2.getFloat("space"));
                    f10 = f2;
                    treeNodeNode = treeNode3;
                    j2 = j;
                } else {
                    fDip2px2 = f3;
                    treeNodeNode = treeNode3;
                    j2 = j;
                    f10 = f2;
                }
            } else {
                f2 = f10;
                j = j2;
                f3 = fDip2px2;
                treeNode3 = treeNodeNode;
                fDip2px2 = f3;
                treeNodeNode = treeNode3;
                j2 = j;
                f10 = f2;
            }
        }
        rect.bottom = (int) fDip2px2;
        if (iCreate < 0) {
            _views.remove(Integer.valueOf(i));
            _btns.clear();
            return -1;
        }
        for (Btn btn : _btns) {
            myRelativeLayout.addView(btn.v, btn.p);
        }
        _btns.clear();
        _views.put(Integer.valueOf(i), viewList);
        return i;
    }

    public static IViewCreator newViewCreator(String str, TreeNode treeNode) {
        IViewCreator iViewCreator;
        init();
        Class cls = _creators.get(str);
        if (cls != null) {
            try {
                iViewCreator = (IViewCreator) cls.newInstance();
            } catch (IllegalAccessException e) {
                e.printStackTrace();
            } catch (InstantiationException e2) {
                e2.printStackTrace();
            }
        } else {
            iViewCreator = null;
        }
        if (iViewCreator != null) {
            iViewCreator._widget = treeNode;
        }
        return iViewCreator;
    }

    public static int createHorizontal(TreeNode treeNode, int i, TreeNode treeNode2, MyRelativeLayout myRelativeLayout, Rect rect) throws NumberFormatException {
        List<IViewCreator> viewList = getViewList(i);
        Rect rect2 = new Rect();
        float f = rect.top;
        float f2 = rect.left;
        treeNode2.getFloat("rate");
        float fDip2px = DensityUtil.dip2px(myRelativeLayout.getContext(), treeNode2.getFloat("space"));
        float f3 = f + fDip2px;
        float fDip2px2 = DensityUtil.dip2px(myRelativeLayout.getContext(), treeNode2.getFloat("lineheight"));
        if (fDip2px2 < 0.1d) {
            fDip2px2 = rect.height();
        }
        float f4 = fDip2px2;
        TreeNode treeNodeNode = treeNode2.node("items");
        Iterator<String> it = treeNodeNode.enumerator(-14).iterator();
        while (it.hasNext()) {
            TreeNode treeNodeNode2 = treeNodeNode.node(it.next());
            IViewCreator iViewCreatorNewViewCreator = newViewCreator(treeNodeNode2.get("type"), treeNode);
            if (iViewCreatorNewViewCreator != null) {
                iViewCreatorNewViewCreator.setId(treeNodeNode2.get("id"));
                float f5 = Float.parseFloat(treeNodeNode2.get("rate"));
                float fWidth = ((rect.width() * f5) / 100.0f) + f2;
                rect2.set((int) f2, (int) f3, (int) fWidth, (int) (f3 + f4));
                viewList.add(iViewCreatorNewViewCreator);
                iViewCreatorNewViewCreator.create(i, myRelativeLayout, treeNodeNode2, rect2, f5);
                f2 = fWidth;
                treeNodeNode = treeNodeNode;
            }
        }
        return (int) (fDip2px + f4);
    }

    public static int convertUnit(int i, String str) {
        if (str.contains("%")) {
            return (i * Integer.parseInt(str)) / 100;
        }
        return Integer.parseInt(str);
    }

    public static void adjustLayout(Rect rect, Rect rect2, TreeNode treeNode) {
        if (treeNode.has("layout")) {
            TreeNode treeNodeNode = treeNode.node("layout");
            String str = treeNodeNode.get("unit");
            int i = treeNodeNode.getInt("width");
            int i2 = treeNodeNode.getInt("height");
            int i3 = treeNodeNode.getInt("margins.top");
            int i4 = treeNodeNode.getInt("margins.left");
            int i5 = treeNodeNode.getInt("margins.right");
            int i6 = treeNodeNode.getInt("margins.bottom");
            if (str.equals("%")) {
                int i7 = rect2.left;
                int i8 = rect2.top;
                int iWidth = rect.width();
                int iHeight = (rect.height() - i8) * (i2 / 100);
                int i9 = i7 + i4;
                int i10 = i8 + i3;
                rect2.set(i9, i10, ((iWidth * (i / 100)) - i5) + i9, (iHeight - i6) + i10);
                return;
            }
            if (str.equals("px")) {
                int i11 = rect2.left + i4;
                int i12 = rect2.top + i3;
                rect2.set(i11, i12, (i - i5) + i11, (i2 - i6) + i12);
                return;
            }
            if (str.equals("dp")) {
                int i13 = rect2.left + i4;
                int i14 = rect2.top + i3;
                rect2.set(i13, i14, (i - i5) + i13, (i2 - i6) + i14);
                return;
            }
            if (str.equals("absolute")) {
                int iConvertUnit = convertUnit(rect.width(), treeNodeNode.get("left"));
                int iConvertUnit2 = convertUnit(rect.height(), treeNodeNode.get("top"));
                int iConvertUnit3 = convertUnit(rect.width(), treeNodeNode.get("width"));
                int iConvertUnit4 = convertUnit(rect.height(), treeNodeNode.get("height"));
                int iConvertUnit5 = convertUnit(rect.height(), treeNodeNode.get("margins.top"));
                int iConvertUnit6 = convertUnit(rect.width(), treeNodeNode.get("margins.left"));
                int i15 = iConvertUnit + iConvertUnit6;
                int i16 = iConvertUnit2 + iConvertUnit5;
                rect2.set(i15, i16, ((iConvertUnit3 - convertUnit(rect.width(), treeNodeNode.get("margins.right"))) - iConvertUnit6) + i15, ((iConvertUnit4 - convertUnit(rect.height(), treeNodeNode.get("margins.bottom"))) - iConvertUnit5) + i16);
            }
        }
    }

    public static void release(int i) {
        try {
            List<IViewCreator> viewList = getViewList(i);
            _views.remove(Integer.valueOf(i));
            for (IViewCreator iViewCreator : viewList) {
            }
        } catch (NullPointerException e) {
            e.printStackTrace();
        }
    }

    public static boolean setField(int i, TreeNode treeNode) {
        List<IViewCreator> list = _views.get(Integer.valueOf(i));
        if (list == null) {
            return false;
        }
        Iterator<IViewCreator> it = list.iterator();
        while (it.hasNext()) {
            if (!it.next().setField(treeNode)) {
                return false;
            }
        }
        return true;
    }

    public static boolean setTrans(int i, String str) {
        List<IViewCreator> list = _views.get(Integer.valueOf(i));
        if (list == null) {
            return false;
        }
        Iterator<IViewCreator> it = list.iterator();
        while (it.hasNext()) {
            it.next().setTrans(str);
        }
        return true;
    }

    public static IViewCreator getCreator(int i, String str) {
        List<IViewCreator> list = _views.get(Integer.valueOf(i));
        if (list != null && !str.isEmpty()) {
            for (IViewCreator iViewCreator : list) {
                if (iViewCreator.getId().equals(str)) {
                    return iViewCreator;
                }
            }
        }
        return null;
    }

    public static List<IViewCreator> getCreator2(int i, String str) {
        ArrayList arrayList = new ArrayList();
        List<IViewCreator> list = _views.get(Integer.valueOf(i));
        if (list == null || str.isEmpty()) {
            return null;
        }
        for (IViewCreator iViewCreator : list) {
            if (iViewCreator.getId().equals(str)) {
                arrayList.add(iViewCreator);
            }
        }
        return arrayList;
    }

    public static boolean saveBindField(int i) {
        List<IViewCreator> list = _views.get(Integer.valueOf(i));
        if (list == null) {
            return false;
        }
        Iterator<IViewCreator> it = list.iterator();
        while (it.hasNext()) {
            it.next().saveField();
        }
        return true;
    }

    public static boolean onResize(int i) {
        List<IViewCreator> list = _views.get(Integer.valueOf(i));
        if (list == null) {
            return false;
        }
        Iterator<IViewCreator> it = list.iterator();
        while (it.hasNext()) {
            try {
                it.next().onResize();
            } catch (Exception unused) {
            }
        }
        return true;
    }

    public static boolean changeLang(int i, TreeNode treeNode) {
        List<IViewCreator> list = _views.get(Integer.valueOf(i));
        if (list == null) {
            return false;
        }
        Iterator<IViewCreator> it = list.iterator();
        while (it.hasNext()) {
            try {
                it.next().changeLang(treeNode);
            } catch (Exception unused) {
            }
        }
        return true;
    }

    public static boolean sendTrigger(int i, String str, int i2, TreeNode treeNode) {
        List<IViewCreator> list = _views.get(Integer.valueOf(i));
        if (list == null) {
            return false;
        }
        for (IViewCreator iViewCreator : list) {
            try {
                if (iViewCreator.getId().equals(str)) {
                    iViewCreator.onTrigger(i2, treeNode);
                }
            } catch (Exception unused) {
            }
        }
        return true;
    }

    public static boolean sendTrigger(int i, int i2, TreeNode treeNode) {
        List<IViewCreator> list = _views.get(Integer.valueOf(i));
        if (list == null) {
            return false;
        }
        Iterator<IViewCreator> it = list.iterator();
        while (it.hasNext()) {
            try {
                it.next().onTrigger(i2, treeNode);
            } catch (Exception unused) {
            }
        }
        return true;
    }

    public static boolean updateField(int i, TreeNode treeNode) {
        List<IViewCreator> list = _views.get(Integer.valueOf(i));
        if (list == null) {
            return false;
        }
        Iterator<IViewCreator> it = list.iterator();
        while (it.hasNext()) {
            try {
                it.next().updateField(treeNode);
            } catch (Exception unused) {
            }
        }
        return true;
    }

    public static boolean viewDidAppear(int i) {
        List<IViewCreator> list = _views.get(Integer.valueOf(i));
        if (list == null) {
            return false;
        }
        Iterator<IViewCreator> it = list.iterator();
        while (it.hasNext()) {
            it.next().viewDidAppear();
        }
        return true;
    }

    public static boolean viewDidDisappear(int i) {
        List<IViewCreator> list = _views.get(Integer.valueOf(i));
        if (list == null) {
            return false;
        }
        Iterator<IViewCreator> it = list.iterator();
        while (it.hasNext()) {
            it.next().viewDidDisappear();
        }
        return true;
    }

    public static List<IViewCreator> getViewList(int i) {
        List<IViewCreator> list = _views.get(Integer.valueOf(i));
        if (list == null) {
            return null;
        }
        return list;
    }

    public static void setViewList(int i, List<IViewCreator> list) {
        _views.put(Integer.valueOf(i), list);
    }

    public static List<IViewCreator> geViewListForce(int i) {
        List<IViewCreator> list = _views.get(Integer.valueOf(i));
        if (list != null) {
            return list;
        }
        ArrayList arrayList = new ArrayList();
        _views.put(Integer.valueOf(i), arrayList);
        return arrayList;
    }

    public static boolean hasBind(TreeNode treeNode) {
        return !treeNode.get("databind.type").isEmpty();
    }

    /* JADX WARN: Removed duplicated region for block: B:44:0x0100  */
    /* JADX WARN: Removed duplicated region for block: B:45:0x0102  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public static java.lang.String getBind(com.hyll.Utils.TreeNode r5) {
        /*
            Method dump skipped, instructions count: 360
            To view this dump change 'Code comments level' option to 'DEBUG'
        */
        throw new UnsupportedOperationException("Method not decompiled: com.hyll.ViewCreator.ViewHelper.getBind(com.hyll.Utils.TreeNode):java.lang.String");
    }

    /* JADX WARN: Removed duplicated region for block: B:44:0x00fe  */
    /* JADX WARN: Removed duplicated region for block: B:45:0x0100  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public static java.lang.String getBind2(com.hyll.Utils.TreeNode r5) {
        /*
            Method dump skipped, instructions count: 358
            To view this dump change 'Code comments level' option to 'DEBUG'
        */
        throw new UnsupportedOperationException("Method not decompiled: com.hyll.ViewCreator.ViewHelper.getBind2(com.hyll.Utils.TreeNode):java.lang.String");
    }

    public static int getBindInt(TreeNode treeNode) {
        try {
            return Integer.parseInt(getBind(treeNode));
        } catch (NumberFormatException unused) {
            return 0;
        }
    }

    public static void setBind(int i, TreeNode treeNode, TreeNode treeNode2) {
        String str = treeNode.get("databind.config");
        if (treeNode2 == null || str.isEmpty()) {
            return;
        }
        setBind(i, treeNode, treeNode2.get(str));
    }

    /* JADX WARN: Removed duplicated region for block: B:15:0x005e  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public static void setBind(int r3, com.hyll.Utils.TreeNode r4, java.lang.String r5) {
        /*
            Method dump skipped, instructions count: 363
            To view this dump change 'Code comments level' option to 'DEBUG'
        */
        throw new UnsupportedOperationException("Method not decompiled: com.hyll.ViewCreator.ViewHelper.setBind(int, com.hyll.Utils.TreeNode, java.lang.String):void");
    }

    public static void setBind(TreeNode treeNode, long j) {
        TreeNode treeNode2;
        String str = treeNode.get("databind.type");
        String str2 = treeNode.get("databind.config");
        if (str2.isEmpty()) {
            return;
        }
        if (str.equals("config")) {
            UtilsApp.getCfg().set(str2, j + "");
            return;
        }
        if (str.equals(SpeechConstant.DEV)) {
            TreeNode treeNodeCurdev = UtilsField.curdev();
            if (treeNodeCurdev != null) {
                treeNodeCurdev.set(str2, j + "");
                return;
            }
            return;
        }
        if (!str.equals("editdev") || (treeNode2 = TreeNode.gsEditDev) == null) {
            return;
        }
        treeNode2.set(str2, j + "");
    }
}
