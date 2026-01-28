package com.example.smartsaku.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "StudentBudget.db";
    private static final int DATABASE_VERSION = 3; // Version 3 for new changes

    // Table Expenses
    private static final String TABLE_EXPENSES = "expenses";
    private static final String COL_ID = "id";
    private static final String COL_AMOUNT = "amount";
    private static final String COL_CATEGORY = "category";
    private static final String COL_NOTE = "note";
    private static final String COL_DATE = "date";
    // --- NEW: Column to store who owns this expense ---
    private static final String COL_USER_EXPENSE = "username";

    // Table Users
    private static final String TABLE_USERS = "users";
    private static final String COL_USER_ID = "user_id";
    private static final String COL_USERNAME = "username";
    private static final String COL_PASSWORD = "password";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Updated Create Table with 'username' column
        String createExpenses = "CREATE TABLE " + TABLE_EXPENSES + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_AMOUNT + " REAL, " +
                COL_CATEGORY + " TEXT, " +
                COL_NOTE + " TEXT, " +
                COL_DATE + " TEXT, " +
                COL_USER_EXPENSE + " TEXT)"; // <--- Added this
        db.execSQL(createExpenses);

        String createUsers = "CREATE TABLE " + TABLE_USERS + " (" +
                COL_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_USERNAME + " TEXT, " +
                COL_PASSWORD + " TEXT)";
        db.execSQL(createUsers);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_EXPENSES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        onCreate(db);
    }

    // --- UPDATED FUNCTIONS: Now requiring 'currentUsername' ---

    public boolean addExpense(double amount, String category, String note, String currentUsername) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_AMOUNT, amount);
        values.put(COL_CATEGORY, category);
        values.put(COL_NOTE, note);
        values.put(COL_DATE, getTodayDate());
        values.put(COL_USER_EXPENSE, currentUsername); // <--- Save the user!
        long result = db.insert(TABLE_EXPENSES, null, values);
        return result != -1;
    }

    public double getTodayTotal(String currentUsername) {
        SQLiteDatabase db = this.getReadableDatabase();
        String today = getTodayDate();
        double total = 0;
        // Only select expenses for THIS user
        Cursor cursor = db.rawQuery("SELECT SUM(" + COL_AMOUNT + ") FROM " + TABLE_EXPENSES +
                " WHERE " + COL_DATE + " = ? AND " + COL_USER_EXPENSE + " = ?", new String[]{today, currentUsername});

        if (cursor.moveToFirst()) total = cursor.getDouble(0);
        cursor.close();
        return total;
    }

    public Cursor getAllExpenses(String currentUsername) {
        SQLiteDatabase db = this.getWritableDatabase();
        // Only select expenses for THIS user
        return db.rawQuery("SELECT * FROM " + TABLE_EXPENSES +
                " WHERE " + COL_USER_EXPENSE + " = ? ORDER BY " + COL_ID + " DESC", new String[]{currentUsername});
    }

    private String getTodayDate() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        return sdf.format(new Date());
    }

    // --- AUTH FUNCTIONS (Unchanged) ---
    public boolean registerUser(String username, String password) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_USERNAME, username);
        values.put(COL_PASSWORD, password);
        long result = db.insert(TABLE_USERS, null, values);
        return result != -1;
    }

    public boolean checkUser(String username, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_USERS + " WHERE " +
                COL_USERNAME + " = ? AND " + COL_PASSWORD + " = ?", new String[]{username, password});
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        return exists;
    }
}