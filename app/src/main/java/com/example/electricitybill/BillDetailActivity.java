package com.example.electricitybill;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.app.AlertDialog;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class BillDetailActivity extends AppCompatActivity {

    TextView tvDetailMonth, tvDetailUnits, tvDetailCharges;
    TextView tvDetailRebate, tvDetailRebateAmount, tvDetailFinalCost;
    Button btnEditBill, btnDeleteBill, btnBackHistory, btnBackHome;
    DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bill_detail);

        dbHelper = new DatabaseHelper(this);

        tvDetailMonth = findViewById(R.id.tvDetailMonth);
        tvDetailUnits = findViewById(R.id.tvDetailUnits);
        tvDetailCharges = findViewById(R.id.tvDetailCharges);
        tvDetailRebate = findViewById(R.id.tvDetailRebate);
        tvDetailRebateAmount = findViewById(R.id.tvDetailRebateAmount);
        tvDetailFinalCost = findViewById(R.id.tvDetailFinalCost);

        btnEditBill = findViewById(R.id.btnEditBill);
        btnDeleteBill = findViewById(R.id.btnDeleteBill);
        btnBackHistory = findViewById(R.id.btnBackHistory);
        btnBackHome = findViewById(R.id.btnBackHome);

        String month = getIntent().getStringExtra("month");
        int billId = getIntent().getIntExtra("billId", -1);
        int units = getIntent().getIntExtra("units", 0);
        double totalCharges = getIntent().getDoubleExtra("totalCharges", 0);
        double rebatePercent = getIntent().getDoubleExtra("rebatePercent", 0);
        double rebateAmount = getIntent().getDoubleExtra("rebateAmount", 0);
        double finalCost = getIntent().getDoubleExtra("finalCost", 0);

        tvDetailMonth.setText("Month: " + month);
        tvDetailUnits.setText("Units Used: " + units + " kWh");
        tvDetailCharges.setText(String.format("Total Charges: RM %.2f", totalCharges));
        tvDetailRebate.setText(String.format("Rebate: %.1f%%", rebatePercent));
        tvDetailRebateAmount.setText(String.format("Rebate Amount: RM %.2f", rebateAmount));
        tvDetailFinalCost.setText(String.format("Final Cost: RM %.2f", finalCost));

        btnBackHistory.setOnClickListener(v -> finish());

        btnBackHome.setOnClickListener(v -> {

            Intent intent = new Intent(
                    BillDetailActivity.this,
                    HomeActivity.class
            );

            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP |
                    Intent.FLAG_ACTIVITY_SINGLE_TOP);

            startActivity(intent);
            finish();
        });

        btnEditBill.setOnClickListener(v -> {

            Intent intent = new Intent(
                    BillDetailActivity.this,
                    MainActivity.class
            );

            intent.putExtra("billId", billId);
            intent.putExtra("month", month);
            intent.putExtra("units", units);
            intent.putExtra("rebatePercent", rebatePercent);

            startActivity(intent);
            finish();
        });

        btnDeleteBill.setOnClickListener(v -> {

            new AlertDialog.Builder(BillDetailActivity.this)
                    .setTitle("Delete Bill")
                    .setMessage("Are you sure you want to delete this bill?")
                    .setPositiveButton("Yes", (dialog, which) -> {

                        if (billId != -1) {
                            dbHelper.deleteBill(billId);

                            Toast.makeText(
                                    BillDetailActivity.this,
                                    "Bill deleted successfully",
                                    Toast.LENGTH_SHORT
                            ).show();

                            finish();
                        }

                    })
                    .setNegativeButton("No", null)
                    .show();
        });
    }
}
