package com.example.sanojtodoapp;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "TodoDB";
    private static final int DB_VERSION = 1;
    private static final String TABLE = "tasks";

    private static final String COL_ID          = "id";
    private static final String COL_TITLE        = "title";
    private static final String COL_DESC         = "description";
    private static final String COL_PRIORITY     = "priority";
    private static final String COL_CATEGORY     = "category";
    private static final String COL_COMPLETED    = "is_completed";
    private static final String COL_DATE         = "date_created";

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createTable = "CREATE TABLE " + TABLE + " (" +
                COL_ID       + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_TITLE    + " TEXT NOT NULL, " +
                COL_DESC     + " TEXT, " +
                COL_PRIORITY + " TEXT, " +
                COL_CATEGORY + " TEXT, " +
                COL_COMPLETED+ " INTEGER DEFAULT 0, " +
                COL_DATE     + " TEXT)";
        db.execSQL(createTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE);
        onCreate(db);
    }

    // INSERT
    public boolean addTask(Task task) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_TITLE,     task.getTitle());
        cv.put(COL_DESC,      task.getDescription());
        cv.put(COL_PRIORITY,  task.getPriority());
        cv.put(COL_CATEGORY,  task.getCategory());
        cv.put(COL_COMPLETED, task.isCompleted() ? 1 : 0);
        cv.put(COL_DATE,      task.getDateCreated());
        long result = db.insert(TABLE, null, cv);
        db.close();
        return result != -1;
    }

    // READ ALL
    public List<Task> getAllTasks() {
        List<Task> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + TABLE + " ORDER BY " +
                        "CASE priority WHEN 'High' THEN 1 WHEN 'Medium' THEN 2 ELSE 3 END, " +
                        COL_DATE + " DESC", null);
        if (cursor.moveToFirst()) {
            do {
                Task t = cursorToTask(cursor);
                list.add(t);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return list;
    }

    // SEARCH
    public List<Task> searchTasks(String query) {
        List<Task> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + TABLE + " WHERE " + COL_TITLE +
                        " LIKE ? OR " + COL_DESC + " LIKE ?",
                new String[]{"%" + query + "%", "%" + query + "%"});
        if (cursor.moveToFirst()) {
            do { list.add(cursorToTask(cursor)); } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return list;
    }

    // FILTER by category
    public List<Task> getTasksByCategory(String category) {
        List<Task> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + TABLE + " WHERE " + COL_CATEGORY + "=?",
                new String[]{category});
        if (cursor.moveToFirst()) {
            do { list.add(cursorToTask(cursor)); } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return list;
    }

    // UPDATE
    public boolean updateTask(Task task) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_TITLE,     task.getTitle());
        cv.put(COL_DESC,      task.getDescription());
        cv.put(COL_PRIORITY,  task.getPriority());
        cv.put(COL_CATEGORY,  task.getCategory());
        cv.put(COL_COMPLETED, task.isCompleted() ? 1 : 0);
        int rows = db.update(TABLE, cv, COL_ID + "=?",
                new String[]{String.valueOf(task.getId())});
        db.close();
        return rows > 0;
    }

    // UPDATE completion only
    public void updateCompletion(int id, boolean completed) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_COMPLETED, completed ? 1 : 0);
        db.update(TABLE, cv, COL_ID + "=?", new String[]{String.valueOf(id)});
        db.close();
    }

    // DELETE
    public boolean deleteTask(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rows = db.delete(TABLE, COL_ID + "=?", new String[]{String.valueOf(id)});
        db.close();
        return rows > 0;
    }

    // DELETE all completed
    public void deleteCompletedTasks() {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE, COL_COMPLETED + "=1", null);
        db.close();
    }

    // Stats
    public int getTotalCount()     { return getCount("SELECT COUNT(*) FROM " + TABLE); }
    public int getCompletedCount() { return getCount("SELECT COUNT(*) FROM " + TABLE + " WHERE " + COL_COMPLETED + "=1"); }
    public int getPendingCount()   { return getCount("SELECT COUNT(*) FROM " + TABLE + " WHERE " + COL_COMPLETED + "=0"); }

    private int getCount(String query) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery(query, null);
        c.moveToFirst();
        int count = c.getInt(0);
        c.close();
        db.close();
        return count;
    }

    private Task cursorToTask(Cursor cursor) {
        Task t = new Task();
        t.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID)));
        t.setTitle(cursor.getString(cursor.getColumnIndexOrThrow(COL_TITLE)));
        t.setDescription(cursor.getString(cursor.getColumnIndexOrThrow(COL_DESC)));
        t.setPriority(cursor.getString(cursor.getColumnIndexOrThrow(COL_PRIORITY)));
        t.setCategory(cursor.getString(cursor.getColumnIndexOrThrow(COL_CATEGORY)));
        t.setCompleted(cursor.getInt(cursor.getColumnIndexOrThrow(COL_COMPLETED)) == 1);
        t.setDateCreated(cursor.getString(cursor.getColumnIndexOrThrow(COL_DATE)));
        return t;
    }
}