package com.example.individual_assignment1;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    public DatabaseHelper(Context context) {
        super(context, "electricity_bills.db", null, 1);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE bills (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "month INTEGER NOT NULL, " +
                "units INTEGER NOT NULL, " +
                "rebate INTEGER NOT NULL, " +
                "total_mills INTEGER NOT NULL, " +
                "final_sen INTEGER NOT NULL)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        throw new IllegalStateException("Database upgrade not defined.");
    }

    public boolean saveBill(long billId, int month, int units, int rebate) {
        long total = BillCalculator.totalMills(units);
        long finalCost = BillCalculator.finalSen(total, rebate);

        ContentValues values = new ContentValues();
        values.put("month", month);
        values.put("units", units);
        values.put("rebate", rebate);
        values.put("total_mills", total);
        values.put("final_sen", finalCost);

        SQLiteDatabase db = getWritableDatabase();

        if (billId == -1) {
            return db.insert("bills", null, values) != -1;
        }

        return db.update(
                "bills",
                values,
                "id = ?",
                new String[]{String.valueOf(billId)}
        ) == 1;
    }

    public Cursor getAllBills() {
        return getReadableDatabase().rawQuery(
                "SELECT id, month, final_sen FROM bills " +
                        "ORDER BY month ASC, id DESC",
                null
        );
    }

    public Cursor getBill(long billId) {
        return getReadableDatabase().rawQuery(
                "SELECT month, units, rebate, total_mills, final_sen " +
                        "FROM bills WHERE id = ?",
                new String[]{String.valueOf(billId)}
        );
    }

    public boolean deleteBill(long billId) {
        return getWritableDatabase().delete(
                "bills",
                "id = ?",
                new String[]{String.valueOf(billId)}
        ) == 1;
    }
}