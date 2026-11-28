package com.example.electricitybill;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "ElectricityBill.db";
    private static final int DATABASE_VERSION = 1;

    private static final String TABLE_BILLS = "bills";

    private static final String COL_ID = "id";
    private static final String COL_MONTH = "month";
    private static final String COL_UNITS = "units";
    private static final String COL_TOTAL = "totalCharges";
    private static final String COL_REBATE_PERCENT = "rebatePercent";
    private static final String COL_REBATE_AMOUNT = "rebateAmount";
    private static final String COL_FINAL_COST = "finalCost";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    // Create database table
    @Override
    public void onCreate(SQLiteDatabase db) {

        String CREATE_TABLE = "CREATE TABLE " + TABLE_BILLS + " ("
                + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_MONTH + " TEXT, "
                + COL_UNITS + " INTEGER, "
                + COL_TOTAL + " REAL, "
                + COL_REBATE_PERCENT + " REAL, "
                + COL_REBATE_AMOUNT + " REAL, "
                + COL_FINAL_COST + " REAL)";

        db.execSQL(CREATE_TABLE);
    }

    // Upgrade database
    @Override
    public void onUpgrade(SQLiteDatabase db,
                          int oldVersion, int newVersion) {

        db.execSQL("DROP TABLE IF EXISTS " + TABLE_BILLS);
        onCreate(db);
    }

    // Insert bill record
    public long insertBill(String month, int units,
                           double totalCharges,
                           double rebatePercent,
                           double rebateAmount,
                           double finalCost) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();

        values.put(COL_MONTH, month);
        values.put(COL_UNITS, units);
        values.put(COL_TOTAL, totalCharges);
        values.put(COL_REBATE_PERCENT, rebatePercent);
        values.put(COL_REBATE_AMOUNT, rebateAmount);
        values.put(COL_FINAL_COST, finalCost);

        long result = db.insert(TABLE_BILLS, null, values);

        db.close();

        return result;
    }

    // Retrieve all bill records
    public Cursor getAllBills() {

        SQLiteDatabase db = this.getReadableDatabase();

        return db.rawQuery(
                "SELECT *, id AS _id FROM bills ORDER BY id DESC",
                null
        );
    }

    // Retrieve one bill record
    public Cursor getBillById(int id) {

        SQLiteDatabase db = this.getReadableDatabase();

        return db.query(
                TABLE_BILLS,
                null,
                COL_ID + "=?",
                new String[]{String.valueOf(id)},
                null,
                null,
                null
        );
    }

    // Update bill record
    public int updateBill(int id, String month, int units,
                          double totalCharges,
                          double rebatePercent,
                          double rebateAmount,
                          double finalCost) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();

        values.put(COL_MONTH, month);
        values.put(COL_UNITS, units);
        values.put(COL_TOTAL, totalCharges);
        values.put(COL_REBATE_PERCENT, rebatePercent);
        values.put(COL_REBATE_AMOUNT, rebateAmount);
        values.put(COL_FINAL_COST, finalCost);

        int result = db.update(
                TABLE_BILLS,
                values,
                COL_ID + "=?",
                new String[]{String.valueOf(id)}
        );

        db.close();

        return result;
    }

    // Delete bill record
    public int deleteBill(int id) {

        SQLiteDatabase db = this.getWritableDatabase();

        int result = db.delete(
                TABLE_BILLS,
                COL_ID + "=?",
                new String[]{String.valueOf(id)}
        );

        db.close();

        return result;
    }
}
