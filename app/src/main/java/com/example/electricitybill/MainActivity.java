package com.example.electricitybill;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    Spinner spinnerMonth;
    EditText etUnits;
    SeekBar seekBarRebate;
    TextView tvRebate, tvTotalCharges, tvFinalCost, tvResultMonth;
    Button btnCalculate;
    Button btnHistory;
    Button btnAbout;

    DatabaseHelper dbHelper;
    int editBillId = -1;

    String selectedMonth;
    int rebatePercentage = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dbHelper = new DatabaseHelper(this);

        // Connect XML components
        spinnerMonth = findViewById(R.id.spinnerMonth);
        etUnits = findViewById(R.id.etUnits);
        seekBarRebate = findViewById(R.id.seekBarRebate);
        tvRebate = findViewById(R.id.tvRebate);
        tvTotalCharges = findViewById(R.id.tvTotalCharges);
        tvFinalCost = findViewById(R.id.tvFinalCost);
        tvResultMonth = findViewById(R.id.tvResultMonth);
        btnCalculate = findViewById(R.id.btnCalculate);
        btnAbout = findViewById(R.id.btnAbout);
        Button btnBackHome = findViewById(R.id.btnBackHome);
        btnHistory = findViewById(R.id.btnHistory);

        btnHistory.setOnClickListener(v -> {

            Intent intent = new Intent(
                    MainActivity.this,
                    HistoryActivity.class
            );

            startActivity(intent);

        });

        btnAbout.setOnClickListener(v -> {
            Intent intent = new Intent(
                    MainActivity.this,
                    AboutActivity.class
            );
            startActivity(intent);
        });

        btnBackHome.setOnClickListener(v -> {
            finish();
        });

        // Month selection
        String[] months = {
                "January", "February", "March",
                "April", "May", "June",
                "July", "August", "September",
                "October", "November", "December"
        };

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                months
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinnerMonth.setAdapter(adapter);

        // Rebate slider
        seekBarRebate.setMax(5);
        seekBarRebate.setProgress(0);

        seekBarRebate.setOnSeekBarChangeListener(
                new SeekBar.OnSeekBarChangeListener() {

                    @Override
                    public void onProgressChanged(
                            SeekBar seekBar,
                            int progress,
                            boolean fromUser) {

                        rebatePercentage = progress;
                        tvRebate.setText("Rebate: " + progress + "%");
                    }

                    @Override
                    public void onStartTrackingTouch(SeekBar seekBar) {
                    }

                    @Override
                    public void onStopTrackingTouch(SeekBar seekBar) {
                    }
                }
        );

        // Check whether user is editing an existing bill
        editBillId = getIntent().getIntExtra("billId", -1);

        if (editBillId != -1) {

            String editMonth = getIntent().getStringExtra("month");
            int editUnits = getIntent().getIntExtra("units", 0);
            double editRebate = getIntent().getDoubleExtra("rebatePercent", 0);

            seekBarRebate.setProgress((int) editRebate);

            spinnerMonth.setSelection(adapter.getPosition(editMonth));

            etUnits.setText(String.valueOf(editUnits));

        }

        // Calculate button
        btnCalculate.setOnClickListener(v -> calculateBill());
    }

    private void calculateBill() {

        String unitsText = etUnits.getText().toString().trim();

        // Check empty input
        if (unitsText.isEmpty()) {
            etUnits.setError("Please enter electricity usage");
            etUnits.requestFocus();
            return;
        }

        int units;

        try {
            units = Integer.parseInt(unitsText);
        } catch (NumberFormatException e) {
            etUnits.setError("Please enter a valid number");
            return;
        }

        // Validate electricity usage
        if (units < 1 || units > 1000) {
            etUnits.setError("Usage must be between 1 and 1000 kWh");
            etUnits.requestFocus();
            return;
        }

        selectedMonth = spinnerMonth.getSelectedItem().toString();

        // Calculate charges using block tariff
        double totalCharges = 0.0;
        int remainingUnits = units;

        // First 200 kWh: RM 0.218 per kWh
        int block1 = Math.min(remainingUnits, 200);
        totalCharges += block1 * 0.218;
        remainingUnits -= block1;

        // Next 100 kWh: RM 0.334 per kWh
        int block2 = Math.min(remainingUnits, 100);
        totalCharges += block2 * 0.334;
        remainingUnits -= block2;

        // Next 300 kWh: RM 0.516 per kWh
        int block3 = Math.min(remainingUnits, 300);
        totalCharges += block3 * 0.516;
        remainingUnits -= block3;

        // Remaining usage up to 1000 kWh: RM 0.546 per kWh
        if (remainingUnits > 0) {
            totalCharges += remainingUnits * 0.546;
        }

        // Calculate rebate
        double rebateAmount =
                totalCharges * rebatePercentage / 100.0;

        double finalCost = totalCharges - rebateAmount;

        // Save or update bill record
        boolean success;

        if (editBillId != -1) {

            success = dbHelper.updateBill(
                    editBillId,
                    selectedMonth,
                    units,
                    totalCharges,
                    rebatePercentage,
                    rebateAmount,
                    finalCost
            ) > 0;

        } else {

            success = dbHelper.insertBill(
                    selectedMonth,
                    units,
                    totalCharges,
                    rebatePercentage,
                    rebateAmount,
                    finalCost
            ) != -1;
        }

        // Display results
        tvResultMonth.setText("Billing Month: " + selectedMonth);

        tvTotalCharges.setText(
                String.format(Locale.US,
                        "Total Charges: RM %.2f", totalCharges)
        );

        tvFinalCost.setText(
                String.format(Locale.US,
                        "Final Cost: RM %.2f", finalCost)
        );

        if (success) {

            Toast.makeText(
                    this,
                    editBillId != -1
                            ? "Bill updated successfully!"
                            : "Bill calculated and saved successfully!",
                    Toast.LENGTH_SHORT
            ).show();

            if (editBillId != -1) {

                finish();

            } else {

                // Reset input fields after successful calculation
                etUnits.setText("");
                spinnerMonth.setSelection(0);
                seekBarRebate.setProgress(0);
                rebatePercentage = 0;
                tvRebate.setText("Rebate: 0%");
                etUnits.clearFocus();

            }
        } else {
            Toast.makeText(
                    this,
                    "Failed to save bill record.",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }
}