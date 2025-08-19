package com.hyll.Utils;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.SQLException;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

/* loaded from: classes2.dex */
public class MyDatabaseHelper extends SQLiteOpenHelper {
    public static final String CREATE_GPSLOG = "create table if not exists gpslog (skey text primary key, val text)";
    public static final String CREATE_KeyVal = "CREATE TABLE if not exists keyval (key text primary key,val text )";
    public static final String CREATE_TRSLOG = "create table if not exists bletrs (skey text primary key, val text)";
    public static final String CREATE_VoiceLOG = "create table if not exists voice_log (skey text primary key, sdt text, recsec text, uri text)";
    public static final String TABLE = "keyval";
    public static final String TABLE_GPSLOG = "gpslog";
    public static final String TABLE_TRSLOG = "bletrs";
    public static final String TABLE_VoiceLOG = "voice_log";
    private Context myContent;
    public static final String[] columns_VoiceLOG = {"sdt", "recsec", "uri"};
    public static final String[] columns = {"val"};

    public MyDatabaseHelper(Context context, String str, SQLiteDatabase.CursorFactory cursorFactory, int i) {
        super(context, str, cursorFactory, i);
        this.myContent = context;
    }

    @Override // android.database.sqlite.SQLiteOpenHelper
    public void onCreate(SQLiteDatabase sQLiteDatabase) throws SQLException {
        try {
            sQLiteDatabase.execSQL(CREATE_KeyVal);
            sQLiteDatabase.execSQL(CREATE_TRSLOG);
            sQLiteDatabase.execSQL(CREATE_VoiceLOG);
            sQLiteDatabase.execSQL(CREATE_GPSLOG);
        } catch (SQLException e) {
            e.printStackTrace();
        } catch (Exception e2) {
            e2.printStackTrace();
        }
    }

    @Override // android.database.sqlite.SQLiteOpenHelper
    public void onUpgrade(SQLiteDatabase sQLiteDatabase, int i, int i2) throws SQLException {
        try {
            sQLiteDatabase.execSQL(CREATE_KeyVal);
            sQLiteDatabase.execSQL(CREATE_TRSLOG);
            sQLiteDatabase.execSQL(CREATE_VoiceLOG);
            sQLiteDatabase.execSQL(CREATE_GPSLOG);
        } catch (SQLException e) {
            e.printStackTrace();
        } catch (Exception e2) {
            e2.printStackTrace();
        }
    }

    public String getValue(String str, String str2) {
        String value;
        try {
            value = getValue(str);
        } catch (Exception e) {
            e.printStackTrace();
            value = "";
        }
        return value.isEmpty() ? str2 : value;
    }

    public String getValue(String str) {
        Cursor cursorQuery = getReadableDatabase().query(TABLE, columns, "key = ?", new String[]{str}, null, null, null, null);
        if (cursorQuery == null) {
            return "";
        }
        if (cursorQuery.getCount() > 0 && cursorQuery.moveToNext()) {
            String string = cursorQuery.getString(cursorQuery.getColumnIndex("val"));
            cursorQuery.close();
            return string;
        }
        cursorQuery.close();
        return "";
    }

    public void setValue(String str, String str2) {
        SQLiteDatabase writableDatabase = getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put("val", str2);
        if (writableDatabase.update(TABLE, contentValues, "key=?", new String[]{str}) == 0) {
            addValue(str, str2);
        }
    }

    public void addValue(String str, String str2) {
        SQLiteDatabase writableDatabase = getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put("key", str);
        contentValues.put("val", str2);
        writableDatabase.insert(TABLE, null, contentValues);
    }

    public int addGpsLog(String str, String str2) {
        SQLiteDatabase writableDatabase = getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put("skey", str);
        contentValues.put("val", str2);
        return (int) writableDatabase.insert(TABLE_GPSLOG, null, contentValues);
    }

    public int addCtrl(String str, String str2) {
        SQLiteDatabase writableDatabase = getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put("skey", str);
        contentValues.put("val", str2);
        return (int) writableDatabase.insert(TABLE_TRSLOG, null, contentValues);
    }

    public int delGpsLog(String str) {
        try {
            return getWritableDatabase().delete(TABLE_GPSLOG, String.format("skey='%s'", str), null);
        } catch (SQLException e) {
            e.printStackTrace();
            return -1;
        } catch (Exception unused) {
            return -1;
        }
    }

    public int delBleCtrl(String str) {
        try {
            return getWritableDatabase().delete(TABLE_TRSLOG, String.format("skey='%s'", str), null);
        } catch (SQLException e) {
            e.printStackTrace();
            return -1;
        } catch (Exception unused) {
            return -1;
        }
    }

    public Cursor query(String str, String[] strArr, String str2, String[] strArr2, String str3, String str4, String str5, String str6) {
        return getWritableDatabase().query(str, strArr, str2, strArr2, str3, str4, str5, str6);
    }

    public TreeNode getVoice(String str) {
        TreeNode treeNodeNode = UtilsApp.gsSwap().node("voices");
        treeNodeNode.clear();
        Cursor cursorQuery = getReadableDatabase().query(TABLE_VoiceLOG, columns_VoiceLOG, " skey < ?", new String[]{str}, null, null, "skey desc", "5");
        if (cursorQuery == null) {
            return treeNodeNode;
        }
        if (cursorQuery.getCount() > 0) {
            int i = 0;
            while (cursorQuery.moveToNext()) {
                int i2 = i + 1;
                TreeNode treeNodeNode2 = treeNodeNode.node(String.format("[%04X]", Integer.valueOf(i)));
                treeNodeNode2.set("sdt", cursorQuery.getString(cursorQuery.getColumnIndex("sdt")));
                treeNodeNode2.set("recsec", cursorQuery.getString(cursorQuery.getColumnIndex("recsec")));
                treeNodeNode2.set("uri", cursorQuery.getString(cursorQuery.getColumnIndex("uri")));
                i = i2;
            }
        }
        cursorQuery.close();
        return treeNodeNode;
    }

    public TreeNode getVoice(String str, String str2) {
        TreeNode treeNodeNode = UtilsApp.gsSwap().node("voices");
        treeNodeNode.clear();
        Cursor cursorQuery = getReadableDatabase().query(TABLE_VoiceLOG, columns_VoiceLOG, "skey > ? and skey < ?", new String[]{str, str2}, null, null, "skey asc", "5");
        if (cursorQuery == null) {
            return treeNodeNode;
        }
        if (cursorQuery.getCount() > 0) {
            int i = 0;
            while (cursorQuery.moveToNext()) {
                int i2 = i + 1;
                TreeNode treeNodeNode2 = treeNodeNode.node(String.format("[%04X]", Integer.valueOf(i)));
                treeNodeNode2.set("sdt", cursorQuery.getString(cursorQuery.getColumnIndex("sdt")));
                treeNodeNode2.set("recsec", cursorQuery.getString(cursorQuery.getColumnIndex("recsec")));
                treeNodeNode2.set("uri", cursorQuery.getString(cursorQuery.getColumnIndex("uri")));
                i = i2;
            }
        }
        cursorQuery.close();
        return treeNodeNode;
    }

    public int setVoice(String str, String str2, String str3, String str4) {
        SQLiteDatabase writableDatabase = getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put("skey", str);
        contentValues.put("sdt", str3);
        contentValues.put("recsec", str2);
        contentValues.put("uri", str4);
        return (int) writableDatabase.insert(TABLE_VoiceLOG, null, contentValues);
    }
}
