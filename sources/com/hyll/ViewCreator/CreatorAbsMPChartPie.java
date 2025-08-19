package com.hyll.ViewCreator;

import android.graphics.Rect;
import android.widget.RelativeLayout;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.components.AxisBase;
import com.github.mikephil.charting.components.Description;
import com.github.mikephil.charting.components.Legend;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.formatter.ValueFormatter;
import com.hyll.Utils.DateTime;
import com.hyll.Utils.DensityUtil;
import com.hyll.Utils.Lang;
import com.hyll.Utils.TreeNode;
import com.hyll.View.MyRelativeLayout;
import java.util.ArrayList;
import java.util.Set;

/* loaded from: classes2.dex */
public class CreatorAbsMPChartPie extends IViewCreator {
    TreeNode _act;
    long _lsupd = 1;
    TreeNode _node;
    PieChart _pieChart;

    @Override // com.hyll.ViewCreator.IViewCreator
    public String getLabel() {
        return null;
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public boolean setField(TreeNode treeNode) {
        return true;
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public boolean verify() {
        return false;
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public void onResize() {
        initSize();
        RelativeLayout.LayoutParams layoutParams = new RelativeLayout.LayoutParams(-1, -1);
        layoutParams.leftMargin = (int) this.il;
        layoutParams.topMargin = (int) this.it;
        layoutParams.width = (int) this.iw;
        layoutParams.height = (int) this.ih;
        this._pieChart.setLayoutParams(layoutParams);
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public int create(int i, MyRelativeLayout myRelativeLayout, TreeNode treeNode, Rect rect, float f) {
        super.create(i, myRelativeLayout, treeNode, rect, f);
        PieChart pieChart = new PieChart(myRelativeLayout.getContext());
        this._pieChart = pieChart;
        pieChart.setHoleRadius(0.0f);
        this._vidx = i;
        this._trans = myRelativeLayout.trans();
        this._prect = new Rect(rect);
        this._node = treeNode;
        this._parent = myRelativeLayout;
        initSize();
        RelativeLayout.LayoutParams layoutParams = new RelativeLayout.LayoutParams(-1, -1);
        layoutParams.leftMargin = (int) this.il;
        layoutParams.topMargin = (int) this.it;
        layoutParams.width = (int) this.iw;
        layoutParams.height = (int) this.ih;
        this._act = this._node.node("status.default");
        if (!treeNode.get("visibile.default").equals("1")) {
            this._pieChart.setVisibility(8);
        }
        myRelativeLayout.addView(this._pieChart, layoutParams);
        Description description = new Description();
        description.setEnabled(false);
        this._pieChart.setDescription(description);
        this._pieChart.setTransparentCircleRadius(0.0f);
        this._pieChart.setRotationAngle(-15.0f);
        this._pieChart.getLegend().setEnabled(false);
        this._pieChart.setExtraOffsets(26.0f, 5.0f, 26.0f, 5.0f);
        this._pieChart.setRotationEnabled(false);
        this._pieChart.setHighlightPerTapEnabled(true);
        this._pieChart.setDrawEntryLabels(true);
        this._pieChart.setDrawCenterText(false);
        Legend legend = this._pieChart.getLegend();
        legend.setTextSize(10.0f);
        legend.setFormSize(10.0f);
        legend.setWordWrapEnabled(true);
        legend.setFormLineWidth(10.0f);
        return 0;
    }

    public class DecimalFormatter extends ValueFormatter {
        public DecimalFormatter() {
        }

        @Override // com.github.mikephil.charting.formatter.ValueFormatter, com.github.mikephil.charting.formatter.IAxisValueFormatter
        public String getFormattedValue(float f, AxisBase axisBase) {
            return DateTime.format(f + "", "Ymd his", 0);
        }
    }

    @Override // com.hyll.ViewCreator.IViewCreator
    public boolean updateField(TreeNode treeNode) {
        boolean z;
        TreeNode treeNodeNode = this._node.node("visibile");
        String str = this._node.get("field");
        int i = 0;
        if (str.isEmpty()) {
            z = false;
        } else {
            String str2 = treeNode.get(str);
            if (str2.isEmpty()) {
                str2 = "default";
            }
            String str3 = treeNodeNode.get(str2);
            if (str3.isEmpty()) {
                str3 = treeNodeNode.get("default");
            }
            if (str3.equals("1") || str3.equalsIgnoreCase("true")) {
                this._pieChart.setVisibility(0);
                z = true;
            } else {
                this._pieChart.setVisibility(8);
                z = false;
            }
        }
        if (!z || !treeNode.has(str)) {
            return true;
        }
        long jCurrentTimeMillis = System.currentTimeMillis() / 1000;
        TreeNode treeNodeNode2 = treeNode.node(str);
        Set<String> setEnumerator = treeNodeNode2.enumerator(-1);
        String str4 = this._node.get("dict_color");
        String str5 = this._node.get("dict_name");
        ArrayList arrayList = new ArrayList();
        ArrayList arrayList2 = new ArrayList();
        for (String str6 : setEnumerator) {
            arrayList.add(new PieEntry(treeNodeNode2.getFloat(str6), Lang.get(str5 + str6)));
            arrayList2.add(Integer.valueOf(DensityUtil.getRgb(Lang.get(str4 + i))));
            i++;
        }
        PieDataSet pieDataSet = new PieDataSet(arrayList, "");
        pieDataSet.setColors(arrayList2);
        pieDataSet.setValueLinePart1OffsetPercentage(80.0f);
        pieDataSet.setValueLineColor(-3355444);
        pieDataSet.setYValuePosition(PieDataSet.ValuePosition.OUTSIDE_SLICE);
        pieDataSet.setSliceSpace(1.0f);
        pieDataSet.setHighlightEnabled(true);
        PieData pieData = new PieData(pieDataSet);
        pieData.setDrawValues(true);
        pieData.setValueTextSize(10.0f);
        pieData.setValueTextColor(-12303292);
        this._pieChart.setData(pieData);
        this._pieChart.invalidate();
        return true;
    }
}
