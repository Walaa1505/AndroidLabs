package com.example.androidlabs;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

public class TodoDatabaseHelper extends SQLiteOpenHelper {

    public static final String DATABASE_NAME = "TodoDB";
    public static final int DATABASE_VERSION = 1;

    public static final String TABLE_NAME = "TODO_ITEMS";

    public static final String COL_ID = "_id";
    public static final String COL_TASK = "task";
    public static final String COL_URGENT = "urgent";

    public TodoDatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        String createTable = "CREATE TABLE " + TABLE_NAME + " ("
                + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_TASK + " TEXT, "
                + COL_URGENT + " INTEGER"
                + ");";

        db.execSQL(createTable);
        Log.i("DB", "Table created");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {

        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NAME);
        onCreate(db);
    }
}