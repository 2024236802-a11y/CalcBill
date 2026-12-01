package com.example.individual_assignment1;

import android.app.Activity;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteException;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {

    private Spinner spinnerMonth;
    private EditText editUnits;
    private SeekBar seekRebate;
    private TextView textRebate;
    private TextView textResult;
    private DatabaseHelper database;
    private long billId;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_main);

        database = new DatabaseHelper(this);
        billId = getIntent().getLongExtra("bill_id", -1);

        spinnerMonth = findViewById(R.id.spinnerMonth);
        editUnits = findViewById(R.id.editUnits);
        seekRebate = findViewById(R.id.seekRebate);
        textRebate = findViewById(R.id.textRebate);
        textResult = findViewById(R.id.textResult);

        Button btnCalculate = findViewById(R.id.btnCalculate);
        Button btnHistory = findViewById(R.id.btnHistory);
        Button btnAbout = findViewById(R.id.btnAbout);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                BillCalculator.MONTHS
        );
        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );
        spinnerMonth.setAdapter(adapter);

        seekRebate.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar bar, int progress, boolean fromUser) {
                textRebate.setText("Rebate: " + BillCalculator.formatRebate(progress));
            }

            @Override
            public void onStartTrackingTouch(SeekBar bar) { }

            @Override
            public void onStopTrackingTouch(SeekBar bar) { }
        });

        if (billId != -1) {
            if (getActionBar() != null) {
                getActionBar().setSubtitle("Edit bill");
            }

            btnCalculate.setText("Save changes");
            btnHistory.setVisibility(View.GONE);
            btnAbout.setVisibility(View.GONE);

            if (state == null) {
                loadBillForEditing();
            }
        }

        if (state != null) {
            textResult.setText(state.getString("last_result", ""));
        }

        btnCalculate.setOnClickListener(v -> calculateAndSave());

        btnHistory.setOnClickListener(v ->
                startActivity(new Intent(this, HistoryActivity.class)));

        btnAbout.setOnClickListener(v ->
                startActivity(new Intent(this, AboutActivity.class)));
    }

    private void loadBillForEditing() {
        try (Cursor cursor = database.getBill(billId)) {
            if (!cursor.moveToFirst()) {
                Toast.makeText(this, "Bill not found", Toast.LENGTH_SHORT).show();
                finish();
                return;
            }

            spinnerMonth.setSelection(cursor.getInt(0));
            editUnits.setText(String.valueOf(cursor.getInt(1)));
            seekRebate.setProgress(cursor.getInt(2));
        }
    }

    private void calculateAndSave() {
        String input = editUnits.getText().toString().trim();
        int units;

        try {
            units = Integer.parseInt(input);
        } catch (NumberFormatException e) {
            editUnits.setError("Enter a whole number from 1 to 1000");
            editUnits.requestFocus();
            return;
        }

        if (units < 1 || units > 1000) {
            editUnits.setError("Electricity usage must be 1–1000 kWh");
            editUnits.requestFocus();
            return;
        }

        int month = spinnerMonth.getSelectedItemPosition();
        int rebate = seekRebate.getProgress();

        try {
            if (!database.saveBill(billId, month, units, rebate)) {
                Toast.makeText(this, "Unable to save bill", Toast.LENGTH_SHORT).show();
                return;
            }
        } catch (SQLiteException e) {
            Toast.makeText(this, "Unable to save bill on this device",
                    Toast.LENGTH_LONG).show();
            return;
        }

        if (billId != -1) {
            Toast.makeText(this, "Bill updated", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        long total = BillCalculator.totalMills(units);
        long finalCost = BillCalculator.finalSen(total, rebate);

        textResult.setText(
                "Saved bill · " + BillCalculator.MONTHS[month]
                        + "\nElectricity usage: " + units + " kWh"
                        + "\nRebate: " + BillCalculator.formatRebate(rebate)
                        + "\nTotal charges: " + BillCalculator.formatTotal(total)
                        + "\nFinal cost: " + BillCalculator.formatFinal(finalCost)
        );
    }

    @Override
    protected void onSaveInstanceState(Bundle state) {
        super.onSaveInstanceState(state);
        state.putString("last_result", textResult.getText().toString());
    }

    @Override
    protected void onDestroy() {
        database.close();
        super.onDestroy();
    }
}