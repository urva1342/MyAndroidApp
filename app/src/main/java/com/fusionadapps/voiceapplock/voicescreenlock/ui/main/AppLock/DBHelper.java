package com.fusionadapps.voiceapplock.voicescreenlock.ui.main.AppLock;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;
import java.util.ArrayList;

public class DBHelper extends SQLiteOpenHelper {
    private static final String DB_NAME = "voiceapplock_app.db";
    private static final String KEY1 = "pos";
    private static final String KEY2 = "p_name";
    private static final String KEY3 = "checkk";
    private static final String KEY_ID = "id";
    private static final String TABLE_NAME = "application";

    public DBHelper(Context context) {
        super(context, DB_NAME, (SQLiteDatabase.CursorFactory) null, 1);
    }

    @Override
    public void onCreate(SQLiteDatabase sQLiteDatabase) {
        sQLiteDatabase.execSQL("CREATE TABLE application(id INTEGER PRIMARY KEY AUTOINCREMENT,pos TEXT,p_name TEXT,checkk TEXT)");
    }

    public void insertData(DB_Model dB_Model) {
        SQLiteDatabase writableDatabase = getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put(KEY1, dB_Model.pos);
        contentValues.put(KEY2, dB_Model.p_name);
        contentValues.put(KEY3, dB_Model.checkk);
        writableDatabase.insert(TABLE_NAME, null, contentValues);
        writableDatabase.close();
    }

    public ArrayList<DB_Model> getData() {
        ArrayList<DB_Model> arrayList = new ArrayList<>();
        SQLiteDatabase writableDatabase = getWritableDatabase();
        Cursor rawQuery = writableDatabase.rawQuery("select * from application", null);
        if (rawQuery.moveToFirst()) {
            while (!rawQuery.isAfterLast()) {
                DB_Model dB_Model = new DB_Model();
                dB_Model.id = rawQuery.getInt(rawQuery.getColumnIndex(KEY_ID));
                dB_Model.pos = rawQuery.getString(rawQuery.getColumnIndex(KEY1));
                dB_Model.p_name = rawQuery.getString(rawQuery.getColumnIndex(KEY2));
                dB_Model.checkk = rawQuery.getString(rawQuery.getColumnIndex(KEY3));
                arrayList.add(dB_Model);
                rawQuery.moveToNext();
            }
        }
        rawQuery.close();
        writableDatabase.close();
        return arrayList;
    }

    public void delete_Data(String str) {
        SQLiteDatabase writableDatabase = getWritableDatabase();
        writableDatabase.execSQL("DELETE FROM application WHERE p_name='" + str + "'");
        writableDatabase.close();
    }

    public void updateData(int i, String str) {
        SQLiteDatabase writableDatabase = getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put(KEY3, str);
        writableDatabase.update(TABLE_NAME, contentValues, "id = ? ", new String[]{String.valueOf(i)});
    }

    public boolean checkIfRecordExist(String str) {
        try {
            SQLiteDatabase readableDatabase = getReadableDatabase();
            Log.d("sql", "");
            Cursor rawQuery = readableDatabase.rawQuery("SELECT * FROM add_clock WHERE p_name='" + str + "'", null);
            if (rawQuery.moveToFirst()) {
                readableDatabase.close();
                Log.d("Record  Already Exists", "Table is:collection_shortcut ColumnName:p_name");
                return true;
            }
            Log.d("New Record  ", "Table is:collection_shortcut ColumnName:p_name Column Value:" + str);
            rawQuery.close();
            readableDatabase.close();
            return false;
        } catch (Exception e) {
            Log.d("Exception occured", "Exception occured " + e);
            return false;
        }
    }

    @Override
    public void onUpgrade(SQLiteDatabase sQLiteDatabase, int i, int i2) {
        if (i2 > i) {
            Log.v("Database Upgrade", "Database version higher than old.");
        }
    }
}
