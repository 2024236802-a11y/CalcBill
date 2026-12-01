package com.example.individual_assignment1;


import android.app.Activity;
import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;

import java.util.ArrayList;

public class HistoryActivity extends Activity {

    private DatabaseHelper database;
    private ListView billList;
    private TextView historyNotice;
    private final ArrayList<Long> billIds = new ArrayList<>();

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_history);

        if (getActionBar() != null) {
            getActionBar().setSubtitle("Bill history");
        }

        database = new DatabaseHelper(this);
        billList = findViewById(R.id.billList);
        historyNotice = findViewById(R.id.historyNotice);

        billList.setOnItemClickListener((parent, view, position, rowId) -> {
            long selectedId = billIds.get(position);

            Intent intent = new Intent(this, DetailActivity.class);
            intent.putExtra("bill_id", selectedId);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshList();
    }

    private void refreshList() {
        billIds.clear();
        ArrayList<String> rows = new ArrayList<>();

        try (Cursor cursor = database.getAllBills()) {
            while (cursor.moveToNext()) {
                long id = cursor.getLong(0);
                String month = BillCalculator.MONTHS[cursor.getInt(1)];
                String finalCost = BillCalculator.formatFinal(cursor.getLong(2));

                billIds.add(id);
                rows.add(month + "     " + finalCost);
            }
        }

        if (rows.isEmpty()) {
            historyNotice.setText("No saved bills yet. Return to the calculator to add one.");
        } else {
            historyNotice.setText("Tap a bill to view, edit or delete it.");
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                rows
        );

        billList.setAdapter(adapter);
    }

    @Override
    protected void onDestroy() {
        database.close();
        super.onDestroy();
    }
}
