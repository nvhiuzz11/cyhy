package com.bigkoo.pickerview.utils;

import android.support.v4.media.session.PlaybackStateCompat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.Locale;

/* loaded from: classes.dex */
public class ChinaDate {
    private static final long[] lunarInfo = {19416, 19168, 42352, 21717, 53856, 55632, 91476, 22176, 39632, 21970, 19168, 42422, 42192, 53840, 119381, 46400, 54944, 44450, 38320, 84343, 18800, 42160, 46261, 27216, 27968, 109396, 11104, 38256, 21234, 18800, 25958, 54432, 59984, 28309, 23248, 11104, 100067, 37600, 116951, 51536, 54432, 120998, 46416, 22176, 107956, 9680, 37584, 53938, 43344, 46423, 27808, 46416, 86869, 19872, 42448, 83315, 21200, 43432, 59728, 27296, 44710, 43856, 19296, 43748, 42352, 21088, 62051, 55632, 23383, 22176, 38608, 19925, 19152, 42192, 54484, 53840, 54616, 46400, 46496, 103846, 38320, 18864, 43380, 42160, 45690, 27216, 27968, 44870, 43872, 38256, 19189, 18800, 25776, 29859, 59984, 27480, 21952, 43872, 38613, 37600, 51552, 55636, 54432, 55888, 30034, 22176, 43959, 9680, 37584, 51893, 43344, 46240, 47780, 44368, 21977, 19360, 42416, 86390, 21168, 43312, 31060, 27296, 44368, 23378, 19296, 42726, 42208, 53856, 60005, 54576, 23200, 30371, 38608, 19415, 19152, 42192, 118966, 53840, 54560, 56645, 46496, 22224, 21938, 18864, 42359, 42160, 43600, 111189, 27936, 44448};
    private static final int[] year20 = {1, 4, 1, 2, 1, 2, 1, 1, 2, 1, 2, 1};
    private static final int[] year19 = {0, 3, 0, 1, 0, 1, 0, 0, 1, 0, 1, 0};
    private static final int[] year2000 = {0, 3, 1, 2, 1, 2, 1, 1, 2, 1, 2, 1};
    public static final String[] nStr1 = {"", "正", "二", "三", "四", "五", "六", "七", "八", "九", "十", "冬", "腊"};
    private static final String[] Gan = {"甲", "乙", "丙", "丁", "戊", "己", "庚", "辛", "壬", "癸"};
    private static final String[] Zhi = {"子", "丑", "寅", "卯", "辰", "巳", "午", "未", "申", "酉", "戌", "亥"};
    private static final String[] Animals = {"鼠", "牛", "虎", "兔", "龙", "蛇", "马", "羊", "猴", "鸡", "狗", "猪"};
    private static final String[] solarTerm = {"小寒", "大寒", "立春", "雨水", "惊蛰", "春分", "清明", "谷雨", "立夏", "小满", "芒种", "夏至", "小暑", "大暑", "立秋", "处暑", "白露", "秋分", "寒露", "霜降", "立冬", "小雪", "大雪", "冬至"};
    private static final String[] sFtv = {"0101*元旦", "0214 情人节", "0308 妇女节", "0312 植树节", "0315 消费者权益日", "0401 愚人节", "0501 劳动节", "0504 青年节", "0512 护士节", "0601 儿童节", "0701 建党节", "0801 建军节", "0808 父亲节", "0909 mzd逝世纪念", "0910 教师节", "0928 孔子诞辰", "1001*国庆节", "1006 老人节", "1024 联合国日", "1112 孙中山诞辰", "1220 澳门回归", "1225 圣诞节", "1226 mzd诞辰"};
    private static final String[] lFtv = {"0101*农历春节", "0115 元宵节", "0505 端午节", "0707 七夕情人节", "0815 中秋节", "0909 重阳节", "1208 腊八节", "1224 小年", "0100*除夕"};
    private static final int[] dayArr = {20, 19, 21, 20, 21, 22, 23, 23, 23, 24, 23, 22};
    private static final String[] constellationArr = {"摩羯座", "水瓶座", "双鱼座", "白羊座", "金牛座", "双子座", "巨蟹座", "狮子座", "处女座", "天秤座", "天蝎座", "射手座", "摩羯座"};
    private static SimpleDateFormat sdf = new SimpleDateFormat("yyyy年M月d日 EEEEE");

    private static final int lYearDays(int i) {
        int i2 = 348;
        for (int i3 = 32768; i3 > 8; i3 >>= 1) {
            if ((lunarInfo[i - 1900] & i3) != 0) {
                i2++;
            }
        }
        return i2 + leapDays(i);
    }

    public static final int leapDays(int i) {
        if (leapMonth(i) != 0) {
            return (lunarInfo[i + (-1900)] & PlaybackStateCompat.ACTION_PREPARE_FROM_SEARCH) != 0 ? 30 : 29;
        }
        return 0;
    }

    public static final int leapMonth(int i) {
        return (int) (lunarInfo[i - 1900] & 15);
    }

    public static final int monthDays(int i, int i2) {
        return (((long) (65536 >> i2)) & lunarInfo[i + (-1900)]) == 0 ? 29 : 30;
    }

    public static final String AnimalsYear(int i) {
        return Animals[(i - 4) % 12];
    }

    private static final String cyclicalm(int i) {
        return Gan[i % 10] + Zhi[i % 12];
    }

    public static final String cyclical(int i) {
        return cyclicalm((i - 1900) + 36);
    }

    private final long[] Lunar(int i, int i2) {
        char c;
        long j;
        int iMonthDays;
        long[] jArr = new long[7];
        long time = (new GregorianCalendar(i + 1900, i2, 1).getTime().getTime() - new GregorianCalendar(3800, 1, 31).getTime().getTime()) / 86400000;
        if (i < 2000) {
            time += year19[i2 - 1];
        }
        if (i > 2000) {
            time += year20[i2 - 1];
        }
        if (i == 2000) {
            time += year2000[i2 - 1];
        }
        jArr[5] = 40 + time;
        jArr[4] = 14;
        int i3 = 1900;
        int iLYearDays = 0;
        while (i3 < 2050 && time > 0) {
            iLYearDays = lYearDays(i3);
            time -= iLYearDays;
            jArr[4] = jArr[4] + 12;
            i3++;
        }
        if (time < 0) {
            time += iLYearDays;
            i3--;
            jArr[4] = jArr[4] - 12;
        }
        jArr[0] = i3;
        jArr[3] = i3 - 1864;
        int iLeapMonth = leapMonth(i3);
        jArr[6] = 0;
        int i4 = 1;
        while (i4 < 13 && time > 0) {
            if (iLeapMonth > 0 && i4 == iLeapMonth + 1 && jArr[6] == 0) {
                i4--;
                jArr[6] = 1;
                iMonthDays = leapDays((int) jArr[0]);
            } else {
                iMonthDays = monthDays((int) jArr[0], i4);
            }
            iLYearDays = iMonthDays;
            if (jArr[6] == 1 && i4 == iLeapMonth + 1) {
                jArr[6] = 0;
            }
            time -= iLYearDays;
            if (jArr[6] == 0) {
                jArr[4] = jArr[4] + 1;
            }
            i4++;
        }
        if (time != 0 || iLeapMonth <= 0 || i4 != iLeapMonth + 1) {
            c = 4;
        } else if (jArr[6] == 1) {
            jArr[6] = 0;
            c = 4;
        } else {
            jArr[6] = 1;
            i4--;
            c = 4;
            jArr[4] = jArr[4] - 1;
        }
        if (time < 0) {
            time += iLYearDays;
            i4--;
            j = 1;
            jArr[c] = jArr[c] - 1;
        } else {
            j = 1;
        }
        jArr[1] = i4;
        jArr[2] = time + j;
        return jArr;
    }

    public static final long[] calElement(int i, int i2, int i3) {
        long j;
        long j2;
        long[] jArr = new long[7];
        int i4 = 1900;
        long time = (new GregorianCalendar(i, i2 - 1, i3).getTime().getTime() - new GregorianCalendar(1900, 0, 31).getTime().getTime()) / 86400000;
        jArr[5] = 40 + time;
        jArr[4] = 14;
        int iMonthDays = 0;
        while (i4 < 2050 && time > 0) {
            iMonthDays = lYearDays(i4);
            time -= iMonthDays;
            jArr[4] = jArr[4] + 12;
            i4++;
        }
        if (time < 0) {
            time += iMonthDays;
            i4--;
            jArr[4] = jArr[4] - 12;
        }
        jArr[0] = i4;
        jArr[3] = i4 - 1864;
        int iLeapMonth = leapMonth(i4);
        jArr[6] = 0;
        int i5 = 1;
        while (i5 < 13 && time > 0) {
            if (iLeapMonth > 0 && i5 == iLeapMonth + 1 && jArr[6] == 0) {
                i5--;
                jArr[6] = 1;
                j2 = time;
                iMonthDays = leapDays((int) jArr[0]);
            } else {
                j2 = time;
                iMonthDays = monthDays((int) jArr[0], i5);
            }
            if (jArr[6] == 1 && i5 == iLeapMonth + 1) {
                jArr[6] = 0;
            }
            time = j2 - iMonthDays;
            if (jArr[6] == 0) {
                jArr[4] = jArr[4] + 1;
            }
            i5++;
        }
        long j3 = time;
        if (j3 == 0 && iLeapMonth > 0 && i5 == iLeapMonth + 1) {
            if (jArr[6] == 1) {
                jArr[6] = 0;
            } else {
                jArr[6] = 1;
                i5--;
                jArr[4] = jArr[4] - 1;
            }
        }
        if (j3 < 0) {
            j = j3 + iMonthDays;
            i5--;
            jArr[4] = jArr[4] - 1;
        } else {
            j = j3;
        }
        jArr[1] = i5;
        jArr[2] = j + 1;
        return jArr;
    }

    public static final String getChinaDate(int i) {
        if (i == 10) {
            return "初十";
        }
        if (i == 20) {
            return "二十";
        }
        if (i == 30) {
            return "三十";
        }
        int i2 = i / 10;
        String str = i2 == 0 ? "初" : "";
        if (i2 == 1) {
            str = "十";
        }
        if (i2 == 2) {
            str = "廿";
        }
        if (i2 == 3) {
            str = "三";
        }
        switch (i % 10) {
            case 1:
                return str + "一";
            case 2:
                return str + "二";
            case 3:
                return str + "三";
            case 4:
                return str + "四";
            case 5:
                return str + "五";
            case 6:
                return str + "六";
            case 7:
                return str + "七";
            case 8:
                return str + "八";
            case 9:
                return str + "九";
            default:
                return str;
        }
    }

    public static String today() {
        Calendar calendar = Calendar.getInstance(Locale.SIMPLIFIED_CHINESE);
        int i = calendar.get(1);
        long[] jArrCalElement = calElement(i, calendar.get(2) + 1, calendar.get(5));
        StringBuffer stringBuffer = new StringBuffer();
        stringBuffer.append(sdf.format(calendar.getTime()));
        stringBuffer.append(" 农历");
        stringBuffer.append(cyclical(i));
        stringBuffer.append('(');
        stringBuffer.append(AnimalsYear(i));
        stringBuffer.append(")年");
        stringBuffer.append(nStr1[(int) jArrCalElement[1]]);
        stringBuffer.append("月");
        stringBuffer.append(getChinaDate((int) jArrCalElement[2]));
        return stringBuffer.toString();
    }

    public static String oneDay(int i, int i2, int i3) {
        long[] jArrCalElement = calElement(i, i2, i3);
        StringBuffer stringBuffer = new StringBuffer();
        stringBuffer.append(" 农历");
        stringBuffer.append(cyclical(i));
        stringBuffer.append('(');
        stringBuffer.append(AnimalsYear(i));
        stringBuffer.append(")年");
        stringBuffer.append(nStr1[(int) jArrCalElement[1]]);
        stringBuffer.append("月");
        stringBuffer.append(getChinaDate((int) jArrCalElement[2]));
        return stringBuffer.toString();
    }

    public static String getConstellation(int i, int i2) {
        int i3 = i - 1;
        return i2 < dayArr[i3] ? constellationArr[i3] : constellationArr[i];
    }

    public static int getMonthByYear(int i) {
        return leapMonth(i) == 0 ? 12 : 13;
    }

    public static String getLunarYearText(int i) {
        int i2 = i - 4;
        return Gan[i2 % 10] + Zhi[i2 % 12] + "年";
    }

    public static ArrayList<String> getYears(int i, int i2) {
        ArrayList<String> arrayList = new ArrayList<>();
        while (i < i2) {
            arrayList.add(String.format("%s(%d)", getLunarYearText(i), Integer.valueOf(i)));
            i++;
        }
        return arrayList;
    }

    public static ArrayList<String> getMonths(int i) {
        String[] strArr;
        ArrayList<String> arrayList = new ArrayList<>();
        int i2 = 1;
        while (true) {
            strArr = nStr1;
            if (i2 >= strArr.length) {
                break;
            }
            arrayList.add(strArr[i2] + "月");
            i2++;
        }
        if (leapMonth(i) != 0) {
            arrayList.add(leapMonth(i), "闰" + strArr[leapMonth(i)] + "月");
        }
        return arrayList;
    }

    public static ArrayList<String> getLunarDays(int i) {
        ArrayList<String> arrayList = new ArrayList<>();
        for (int i2 = 1; i2 <= i; i2++) {
            arrayList.add(getChinaDate(i2));
        }
        return arrayList;
    }
}
