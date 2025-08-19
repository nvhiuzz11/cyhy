package com.github.gzuliyujiang.calendarpicker.core;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/* loaded from: classes.dex */
public class DateUtils {
    public static Calendar calendar(long timeInMillis) {
        return calendar(new Date(timeInMillis));
    }

    public static Calendar calendar(Date date) {
        Calendar calendar = Calendar.getInstance(Locale.CHINA);
        calendar.setTime(date);
        return calendar;
    }

    public static int maxDaysOfMonth(Date date) {
        return calendar(date).getActualMaximum(5);
    }

    public static int firstDayOfMonthIndex(Date date) {
        Calendar calendar = calendar(date);
        calendar.set(5, 1);
        return calendar.get(7) - 1;
    }

    public static int isTodayOfMonth(Date date) {
        Calendar calendar = calendar(new Date());
        Calendar calendar2 = calendar(date);
        if (diverse(calendar, calendar2, 1) || diverse(calendar, calendar2, 2)) {
            return -1;
        }
        return calendar.get(5) - 1;
    }

    public static boolean diverse(Calendar calendarA, Calendar calendarB, int field) {
        boolean z = false;
        try {
            if (calendarA.get(field) == calendarB.get(field)) {
                z = true;
            }
        } catch (Exception unused) {
        }
        return !z;
    }

    public static int months(Date sDate, Date eDate) {
        Calendar calendar = calendar(min(sDate, eDate));
        Calendar calendar2 = calendar(max(sDate, eDate));
        return ((calendar2.get(1) - calendar.get(1)) * 12) + (calendar2.get(2) - calendar.get(2));
    }

    public static Date max(Date sDate, Date eDate) {
        return sDate.getTime() > eDate.getTime() ? sDate : eDate;
    }

    public static Date min(Date sDate, Date eDate) {
        return sDate.getTime() > eDate.getTime() ? eDate : sDate;
    }

    public static List<Date> fillDates(Date sDate, Date eDate) {
        ArrayList arrayList = new ArrayList();
        if (sDate == null || eDate == null) {
            arrayList.add(new Date());
        } else {
            Calendar calendar = calendar(min(sDate, eDate));
            int iMonths = months(sDate, eDate);
            for (int i = 0; i <= iMonths; i++) {
                arrayList.add(calendar.getTime());
                calendar.add(2, 1);
            }
        }
        return arrayList;
    }

    public static NumInterval daysInterval(Date month, Interval<Date> dateInterval) {
        Date date;
        Date date2;
        NumInterval numInterval = new NumInterval();
        if (month != null && dateInterval != null) {
            int iMaxDaysOfMonth = maxDaysOfMonth(month);
            if (dateInterval.left() == null) {
                Calendar calendar = calendar(month);
                calendar.set(5, 1);
                date = calendar.getTime();
            } else {
                date = new Date(dateInterval.left().getTime());
            }
            if (dateInterval.right() == null) {
                Calendar calendar2 = calendar(max(date, month));
                calendar2.set(5, iMaxDaysOfMonth);
                date2 = calendar2.getTime();
            } else {
                date2 = new Date(dateInterval.right().getTime());
            }
            Date dateMin = min(date, date2);
            Calendar[] calendarArr = {calendar(month), calendar(dateMin), calendar(max(dateMin, date2))};
            Calendar calendar3 = calendarArr[0];
            for (int i = 1; i < 3; i++) {
                if (calendar3.get(1) > calendarArr[i].get(1)) {
                    calendar3 = calendarArr[i];
                }
            }
            long time = calendar3.getTime().getTime();
            long[] jArr = new long[3];
            int i2 = 0;
            for (int i3 = 3; i2 < i3; i3 = 3) {
                Calendar calendar4 = calendar(new Date(time));
                int i4 = calendarArr[i2].get(1) - calendar4.get(1);
                for (int i5 = 0; i5 < i4; i5++) {
                    jArr[i2] = jArr[i2] + calendar4.getActualMaximum(6);
                    calendar4.add(1, 1);
                }
                i2++;
            }
            calendarArr[0].set(5, 1);
            long j = jArr[0] + calendarArr[0].get(6);
            long j2 = jArr[1] + calendarArr[1].get(6);
            long j3 = jArr[2] + calendarArr[2].get(6);
            for (int i6 = 0; i6 < iMaxDaysOfMonth; i6++) {
                long j4 = i6 + j;
                if (j4 >= j2 && j4 <= j3) {
                    if (numInterval.left().intValue() < 0) {
                        numInterval.left(Integer.valueOf(i6));
                    }
                    numInterval.right(Integer.valueOf(i6));
                    if (j2 == j4) {
                        numInterval.lBound(i6);
                    }
                    if (j3 == j4) {
                        numInterval.rBound(i6);
                    }
                }
            }
        }
        return numInterval;
    }

    public static Date specialDayInMonth(Date month, int index) {
        Calendar calendar = calendar(month);
        calendar.set(5, index + 1);
        calendar.set(11, 0);
        calendar.set(12, 0);
        calendar.set(13, 0);
        return calendar.getTime();
    }

    public static Date getLastDayFromMonth(Date date) {
        Calendar calendar = calendar(date);
        calendar.set(5, maxDaysOfMonth(date));
        return calendar.getTime();
    }

    public static Date getDayYearAgo(Date date) {
        Calendar calendar = calendar(date);
        calendar.add(2, -11);
        calendar.set(5, 0);
        return calendar.getTime();
    }
}
