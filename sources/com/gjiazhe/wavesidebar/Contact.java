package com.gjiazhe.wavesidebar;

import androidx.exifinterface.media.ExifInterface;
import java.util.ArrayList;
import java.util.List;

/* loaded from: classes.dex */
public class Contact {
    private String index;
    private String name;

    public Contact(String str, String str2) {
        this.index = str;
        this.name = str2;
    }

    public String getIndex() {
        return this.index;
    }

    public String getName() {
        return this.name;
    }

    public static List<Contact> getEnglishContacts() {
        ArrayList arrayList = new ArrayList();
        arrayList.add(new Contact(ExifInterface.GPS_MEASUREMENT_IN_PROGRESS, "Abbey"));
        arrayList.add(new Contact(ExifInterface.GPS_MEASUREMENT_IN_PROGRESS, "Alex"));
        arrayList.add(new Contact(ExifInterface.GPS_MEASUREMENT_IN_PROGRESS, "Amy"));
        arrayList.add(new Contact(ExifInterface.GPS_MEASUREMENT_IN_PROGRESS, "Anne"));
        arrayList.add(new Contact("B", "Betty"));
        arrayList.add(new Contact("B", "Bob"));
        arrayList.add(new Contact("B", "Brian"));
        arrayList.add(new Contact("C", "Carl"));
        arrayList.add(new Contact("C", "Candy"));
        arrayList.add(new Contact("C", "Carlos"));
        arrayList.add(new Contact("C", "Charles"));
        arrayList.add(new Contact("C", "Christina"));
        arrayList.add(new Contact("D", "David"));
        arrayList.add(new Contact("D", "Daniel"));
        arrayList.add(new Contact(ExifInterface.LONGITUDE_EAST, "Elizabeth"));
        arrayList.add(new Contact(ExifInterface.LONGITUDE_EAST, "Eric"));
        arrayList.add(new Contact(ExifInterface.LONGITUDE_EAST, "Eva"));
        arrayList.add(new Contact("F", "Frances"));
        arrayList.add(new Contact("F", "Frank"));
        arrayList.add(new Contact("I", "Ivy"));
        arrayList.add(new Contact("J", "James"));
        arrayList.add(new Contact("J", "John"));
        arrayList.add(new Contact("J", "Jessica"));
        arrayList.add(new Contact("K", "Karen"));
        arrayList.add(new Contact("K", "Karl"));
        arrayList.add(new Contact("K", "Kim"));
        arrayList.add(new Contact("L", "Leon"));
        arrayList.add(new Contact("L", "Lisa"));
        arrayList.add(new Contact("P", "Paul"));
        arrayList.add(new Contact("P", "Peter"));
        arrayList.add(new Contact(ExifInterface.LATITUDE_SOUTH, "Sarah"));
        arrayList.add(new Contact(ExifInterface.LATITUDE_SOUTH, "Steven"));
        arrayList.add(new Contact("R", "Robert"));
        arrayList.add(new Contact("R", "Ryan"));
        arrayList.add(new Contact(ExifInterface.GPS_DIRECTION_TRUE, "Tom"));
        arrayList.add(new Contact(ExifInterface.GPS_DIRECTION_TRUE, "Tony"));
        arrayList.add(new Contact(ExifInterface.LONGITUDE_WEST, "Wendy"));
        arrayList.add(new Contact(ExifInterface.LONGITUDE_WEST, "Will"));
        arrayList.add(new Contact(ExifInterface.LONGITUDE_WEST, "William"));
        arrayList.add(new Contact("Z", "Zoe"));
        return arrayList;
    }

    public static List<Contact> getChineseContacts() {
        ArrayList arrayList = new ArrayList();
        arrayList.add(new Contact("B", "白虎"));
        arrayList.add(new Contact("C", "常羲"));
        arrayList.add(new Contact("C", "嫦娥"));
        arrayList.add(new Contact(ExifInterface.LONGITUDE_EAST, "二郎神"));
        arrayList.add(new Contact("F", "伏羲"));
        arrayList.add(new Contact("G", "观世音"));
        arrayList.add(new Contact("J", "精卫"));
        arrayList.add(new Contact("K", "夸父"));
        arrayList.add(new Contact("N", "女娲"));
        arrayList.add(new Contact("N", "哪吒"));
        arrayList.add(new Contact("P", "盘古"));
        arrayList.add(new Contact("Q", "青龙"));
        arrayList.add(new Contact("R", "如来"));
        arrayList.add(new Contact(ExifInterface.LATITUDE_SOUTH, "孙悟空"));
        arrayList.add(new Contact(ExifInterface.LATITUDE_SOUTH, "沙僧"));
        arrayList.add(new Contact(ExifInterface.LATITUDE_SOUTH, "顺风耳"));
        arrayList.add(new Contact(ExifInterface.GPS_DIRECTION_TRUE, "太白金星"));
        arrayList.add(new Contact(ExifInterface.GPS_DIRECTION_TRUE, "太上老君"));
        arrayList.add(new Contact("X", "羲和"));
        arrayList.add(new Contact("X", "玄武"));
        arrayList.add(new Contact("Z", "猪八戒"));
        arrayList.add(new Contact("Z", "朱雀"));
        arrayList.add(new Contact("Z", "祝融"));
        return arrayList;
    }

    public static List<Contact> getJapaneseContacts() {
        ArrayList arrayList = new ArrayList();
        arrayList.add(new Contact("あ", "江户川コナン"));
        arrayList.add(new Contact("あ", "油女シノ"));
        arrayList.add(new Contact("あ", "犬夜叉"));
        arrayList.add(new Contact("か", "旗木カカシ"));
        arrayList.add(new Contact("か", "神楽"));
        arrayList.add(new Contact("か", "黒崎一護"));
        arrayList.add(new Contact("さ", "桜木花道"));
        arrayList.add(new Contact("さ", "坂田銀時"));
        arrayList.add(new Contact("さ", "殺生丸"));
        arrayList.add(new Contact("な", "奈良シカマル"));
        arrayList.add(new Contact("は", "旗木カカシ"));
        arrayList.add(new Contact("は", "日向ネジ"));
        arrayList.add(new Contact("や", "越前リョーマ"));
        arrayList.add(new Contact("や", "野比のび太"));
        arrayList.add(new Contact("や", "野原しんのすけ"));
        arrayList.add(new Contact("ら", "流川楓"));
        return arrayList;
    }
}
