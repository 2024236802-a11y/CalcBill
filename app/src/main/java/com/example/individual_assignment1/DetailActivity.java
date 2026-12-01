package com.example.individual_assignment1;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

public class DetailActivity extends Activity {

    private DatabaseHelper database;
    private long billId;
    private TextView billDetails;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_detail);

        if (getActionBar() != null) {
            getActionBar().setSubtitle("Bill details");
        }

        database = new DatabaseHelper(this);
        billId = getIntent().getLongExtra("bill_id", -1);

        billDetails = findViewById(R.id.billDetails);
        Button editBill = findViewById(R.id.editBill);
        Button deleteBill = findViewById(R.id.deleteBill);

        editBill.setOnClickListener(v -> {
            Intent intent = new Intent(this, MainActivity.class);
            intent.putExtra("bill_id", billId);
            startActivity(intent);
        });

        deleteBill.setOnClickListener(v -> confirmDelete());
    }

    @Override
    protected void onResume() {
        super.onResume();
        showBill();
    }

    private void showBill() {
        try (Cursor cursor = database.getBill(billId)) {
            if (!cursor.moveToFirst()) {
                finish();
                return;
            }

            String month = BillCalculator.MONTHS[cursor.getInt(0)];
            int units = cursor.getInt(1);
            int rebate = cursor.getInt(2);
            long total = cursor.getLong(3);
            long finalCost = cursor.getLong(4);

            billDetails.setText(
                    month
                            + "\n\nElectricity usage: " + units + " kWh"
                            + "\n\nTotal charges: " + BillCalculator.formatTotal(total)
                            + "\n\nRebate: " + BillCalculator.formatRebate(rebate)
                            + "\n\nFinal cost: " + BillCalculator.formatFinal(finalCost)
            );
        }
    }

    private void confirmDelete() {
        new AlertDialog.Builder(this)
                .setTitle("Delete this bill?")
                .setMessage("This removes the saved bill from your device.")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Delete", (dialog, which) -> {
                    if (database.deleteBill(billId)) {
                        Toast.makeText(this, "Bill deleted", Toast.LENGTH_SHORT).show();
                        finish();
                    } else {
                        Toast.makeText(this, "Unable to delete bill",
                                Toast.LENGTH_SHORT).show();
                    }
                })
                .show();
    }

    @Override
    protected void onDestroy() {
        database.close();
        super.onDestroy();
    }
}