package com.example.electricitybill;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

public class HomeActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        Button btnCalculator = findViewById(R.id.btnOpenCalculator);
        Button btnAbout = findViewById(R.id.btnOpenAbout);

        btnCalculator.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this,
                    MainActivity.class);
            startActivity(intent);
        });

        btnAbout.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this,
                    AboutActivity.class);
            startActivity(intent);
        });
    }
}