package com.example.sistemgtr.publicuser;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

import com.example.sistemgtr.R;
import com.example.sistemgtr.MainActivity;

public class ConfirmationActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_confirmation);

        // Paparkan nombor rujukan
        TextView txtReferenceNumber =
                findViewById(R.id.txtReferenceNumber);

        String referenceNumber =
                getIntent().getStringExtra("referenceNumber");

        txtReferenceNumber.setText(referenceNumber);

        // Butang kembali ke halaman utama
        Button btnBackHome = findViewById(R.id.btnBackHome);

        btnBackHome.setOnClickListener(v -> {
            Intent homeIntent = new Intent(
                    ConfirmationActivity.this,
                    MainActivity.class
            );

            homeIntent.addFlags(
                    Intent.FLAG_ACTIVITY_CLEAR_TOP |
                            Intent.FLAG_ACTIVITY_NEW_TASK
            );

            startActivity(homeIntent);
            finish();
        });
    }
}
