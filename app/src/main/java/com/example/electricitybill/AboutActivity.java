package com.example.electricitybill;

import android.os.Bundle;
import android.content.Intent;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;

public class AboutActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about);

        Button btnGoCalculator = findViewById(R.id.btnGoCalculator);
        Button btnBackHome = findViewById(R.id.btnBackHome);

        // Go to Calculator Page
        btnGoCalculator.setOnClickListener(v -> {

            Intent intent = new Intent(
                    AboutActivity.this,
                    MainActivity.class
            );

            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP |
                    Intent.FLAG_ACTIVITY_SINGLE_TOP);

            startActivity(intent);
            finish();
        });

        // Go to Home Page
        btnBackHome.setOnClickListener(v -> {

            Intent intent = new Intent(
                    AboutActivity.this,
                    HomeActivity.class
            );

            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP |
                    Intent.FLAG_ACTIVITY_SINGLE_TOP);

            startActivity(intent);
            finish();
        });
    }
}