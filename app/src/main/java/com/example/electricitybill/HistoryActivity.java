package com.example.electricitybill;

import android.database.Cursor;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class HistoryActivity extends AppCompatActivity {

    ListView listViewBills;
    TextView tvEmpty;
    Button btnBack;

    DatabaseHelper dbHelper;
    BillAdapter billAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        // Connect XML components
        listViewBills = findViewById(R.id.listViewBills);
        tvEmpty = findViewById(R.id.tvEmpty);
        btnBack = findViewById(R.id.btnBack);

        // Initialize database
        dbHelper = new DatabaseHelper(this);

        // Back button
        btnBack.setOnClickListener(v -> finish());
    }

    // Refresh bill history
    @Override
    protected void onResume() {
        super.onResume();
        loadBillHistory();
    }

    private void loadBillHistory() {

        Cursor cursor = dbHelper.getAllBills();

        if (cursor != null && cursor.getCount() > 0) {

            tvEmpty.setVisibility(View.GONE);
            listViewBills.setVisibility(View.VISIBLE);

            if (billAdapter == null) {
                billAdapter = new BillAdapter(this, cursor);
                listViewBills.setAdapter(billAdapter);
            } else {
                billAdapter.changeCursor(cursor);
            }

            listViewBills.setOnItemClickListener((parent, view, position, id) -> {

                Cursor selectedCursor = (Cursor) parent.getItemAtPosition(position);

                String month = selectedCursor.getString(
                        selectedCursor.getColumnIndexOrThrow("month"));

                int billId = selectedCursor.getInt(
                        selectedCursor.getColumnIndexOrThrow("id"));

                int units = selectedCursor.getInt(
                        selectedCursor.getColumnIndexOrThrow("units"));

                double totalCharges = selectedCursor.getDouble(
                        selectedCursor.getColumnIndexOrThrow("totalCharges"));

                double rebatePercent = selectedCursor.getDouble(
                        selectedCursor.getColumnIndexOrThrow("rebatePercent"));

                double rebateAmount = selectedCursor.getDouble(
                        selectedCursor.getColumnIndexOrThrow("rebateAmount"));

                double finalCost = selectedCursor.getDouble(
                        selectedCursor.getColumnIndexOrThrow("finalCost"));

                Intent intent = new Intent(
                        HistoryActivity.this,
                        BillDetailActivity.class
                );

                intent.putExtra("month", month);
                intent.putExtra("billId", billId);
                intent.putExtra("units", units);
                intent.putExtra("totalCharges", totalCharges);
                intent.putExtra("rebatePercent", rebatePercent);
                intent.putExtra("rebateAmount", rebateAmount);
                intent.putExtra("finalCost", finalCost);

                startActivity(intent);
            });

        } else {

            if (billAdapter != null) {
                billAdapter.changeCursor(null);
                billAdapter = null;
            }

            tvEmpty.setVisibility(View.VISIBLE);
            listViewBills.setVisibility(View.GONE);

            if (cursor != null) {
                cursor.close();
            }
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        if (billAdapter != null) {
            billAdapter.changeCursor(null);
        }

        if (dbHelper != null) {
            dbHelper.close();
        }
    }
}