package com.example.electricitybill;

import android.content.Context;
import android.database.Cursor;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CursorAdapter;
import android.widget.TextView;

import java.util.Locale;

public class BillAdapter extends CursorAdapter {

    public BillAdapter(Context context, Cursor cursor) {
        super(context, cursor, 0);
    }

    @Override
    public View newView(Context context, Cursor cursor, ViewGroup parent) {

        return LayoutInflater.from(context).inflate(
                R.layout.item_bill,
                parent,
                false
        );
    }

    @Override
    public void bindView(View view, Context context, Cursor cursor) {

        TextView tvBillMonth = view.findViewById(R.id.tvBillMonth);
        TextView tvBillCost = view.findViewById(R.id.tvBillCost);

        String month = cursor.getString(
                cursor.getColumnIndexOrThrow("month")
        );

        double finalCost = cursor.getDouble(
                cursor.getColumnIndexOrThrow("finalCost")
        );

        tvBillMonth.setText(month);

        tvBillCost.setText(
                String.format(Locale.US, "RM %.2f", finalCost)
        );
    }
}
