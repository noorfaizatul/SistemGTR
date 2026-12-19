package com.example.sistemgtr.admin;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.sistemgtr.R;
import com.google.firebase.auth.FirebaseAuth;

public class AdminLoginActivity extends AppCompatActivity {

    private EditText edtAdminEmail, edtAdminPassword;
    private Button btnAdminLogin;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_login);

        mAuth = FirebaseAuth.getInstance();

        edtAdminEmail = findViewById(R.id.edtAdminEmail);
        edtAdminPassword = findViewById(R.id.edtAdminPassword);
        btnAdminLogin = findViewById(R.id.btnAdminLogin);

        btnAdminLogin.setOnClickListener(v -> {

            String email = edtAdminEmail.getText().toString().trim();
            String password = edtAdminPassword.getText().toString().trim();

            if (email.isEmpty()) {
                edtAdminEmail.setError("Sila masukkan email");
                return;
            }

            if (password.isEmpty()) {
                edtAdminPassword.setError("Sila masukkan kata laluan");
                return;
            }

            btnAdminLogin.setEnabled(false);

            mAuth.signInWithEmailAndPassword(email, password)
                    .addOnCompleteListener(task -> {

                        btnAdminLogin.setEnabled(true);


                        if (task.isSuccessful()) {

                            String adminUid = "EwpHsIFeIEar3nKVamtgoN7xVp43";

                            String currentUid = FirebaseAuth.getInstance()
                                    .getCurrentUser().getUid();

                            if (currentUid.equals(adminUid)) {

                                Intent intent = new Intent(
                                        AdminLoginActivity.this,
                                        AdminDashboardActivity.class
                                );

                                startActivity(intent);
                                finish();

                            } else {

                                FirebaseAuth.getInstance().signOut();

                                Toast.makeText(this,
                                        "Akses ditolak. Akaun ini bukan admin.",
                                        Toast.LENGTH_LONG).show();
                            }

                        } else {

                            Toast.makeText(this,
                                    "Email atau kata laluan tidak sah.",
                                    Toast.LENGTH_LONG).show();
                        }

                    });
        });
    }
}
