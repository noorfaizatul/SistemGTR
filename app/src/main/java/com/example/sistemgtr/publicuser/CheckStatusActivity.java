package com.example.sistemgtr.publicuser;

import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.LinearLayout;

import androidx.appcompat.app.AppCompatActivity;
import androidx.drawerlayout.widget.DrawerLayout;

import com.example.sistemgtr.AboutActivity;
import com.example.sistemgtr.admin.AdminLoginActivity;
import com.example.sistemgtr.publicuser.CategoryActivity;
import com.example.sistemgtr.MainActivity;
import com.example.sistemgtr.R;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class CheckStatusActivity extends AppCompatActivity {

    private EditText edtReferenceNumber, edtApplicantEmail;
    private Button btnCheckStatus;
    private LinearLayout layoutStatusResult;
    private TextView txtApplicationStatus;

    private DrawerLayout drawerLayout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_check_status);

        drawerLayout = findViewById(R.id.drawerLayout);

        // Hamburger Button
        TextView btnMenu = findViewById(R.id.btnMenu);

        btnMenu.setOnClickListener(v ->
                drawerLayout.openDrawer(Gravity.START)
        );

        // Sidebar Menu

        TextView menuHome = findViewById(R.id.menuHome);
        menuHome.setOnClickListener(v -> {
            drawerLayout.closeDrawer(Gravity.START);
            navigateTo(MainActivity.class);
        });

        TextView menuPermohonan = findViewById(R.id.menuPermohonan);
        menuPermohonan.setOnClickListener(v -> {
            drawerLayout.closeDrawer(Gravity.START);
            navigateTo(CategoryActivity.class);
        });

        TextView menuStatus = findViewById(R.id.menuStatus);
        menuStatus.setOnClickListener(v ->
                drawerLayout.closeDrawer(Gravity.START)
        );

        TextView menuMaklumatSistem =
                findViewById(R.id.menuMaklumatSistem);
        menuMaklumatSistem.setOnClickListener(v -> {
            drawerLayout.closeDrawer(Gravity.START);
            navigateTo(MainActivity.class);
        });

        TextView menuAbout = findViewById(R.id.menuAbout);
        menuAbout.setOnClickListener(v -> {
            drawerLayout.closeDrawer(Gravity.START);
            navigateTo(AboutActivity.class);
        });

        TextView menuAdminLogin = findViewById(R.id.menuAdminLogin);
        menuAdminLogin.setOnClickListener(v -> {
            drawerLayout.closeDrawer(Gravity.START);
            navigateTo(AdminLoginActivity.class);
        });

        // Bottom Navigation

        LinearLayout navHome = findViewById(R.id.navHome);
        LinearLayout navPermohonan = findViewById(R.id.navPermohonan);
        LinearLayout navStatus = findViewById(R.id.navStatus);
        LinearLayout navMaklumat = findViewById(R.id.navMaklumat);

        navHome.setOnClickListener(v ->
                navigateTo(MainActivity.class)
        );

        navPermohonan.setOnClickListener(v ->
                navigateTo(CategoryActivity.class)
        );

        navStatus.setOnClickListener(v -> {
            // Kekal di halaman Semak Status
        });

        navMaklumat.setOnClickListener(v ->
                navigateTo(AboutActivity.class)
        );

        // Input Fields
        edtReferenceNumber = findViewById(R.id.edtReferenceNumber);
        edtApplicantEmail = findViewById(R.id.edtApplicantEmail);
        btnCheckStatus = findViewById(R.id.btnCheckStatus);
        layoutStatusResult = findViewById(R.id.layoutStatusResult);
        txtApplicationStatus = findViewById(R.id.txtApplicationStatus);

        // Check Status Button
        btnCheckStatus.setOnClickListener(v -> {

            String referenceNumber =
                    edtReferenceNumber.getText().toString().trim();

            String email =
                    edtApplicantEmail.getText().toString().trim();

            if (referenceNumber.isEmpty()) {
                edtReferenceNumber.setError(
                        "Sila masukkan nombor rujukan");
                return;
            }

            if (email.isEmpty()) {
                edtApplicantEmail.setError(
                        "Sila masukkan email");
                return;
            }

            if (!android.util.Patterns.EMAIL_ADDRESS
                    .matcher(email).matches()) {
                edtApplicantEmail.setError(
                        "Format email tidak sah");
                return;
            }

            // Check existing Anonymous User
            if (FirebaseAuth.getInstance().getCurrentUser() == null) {
                Toast.makeText(this,
                        "Sila gunakan aplikasi pada peranti yang sama semasa menghantar permohonan.",
                        Toast.LENGTH_LONG).show();
                return;
            }

            String currentUid = FirebaseAuth.getInstance()
                    .getCurrentUser().getUid();

            btnCheckStatus.setEnabled(false);

            DatabaseReference statusRef =
                    FirebaseDatabase.getInstance()
                            .getReference("statusLookup")
                            .child(referenceNumber);

            statusRef.get().addOnCompleteListener(task -> {

                btnCheckStatus.setEnabled(true);

                if (task.isSuccessful()) {

                    if (!task.getResult().exists()) {
                        Toast.makeText(this,
                                "Rekod permohonan tidak ditemui.",
                                Toast.LENGTH_LONG).show();

                        layoutStatusResult.setVisibility(View.GONE);
                        return;
                    }

                    String savedUid = task.getResult()
                            .child("createdBy").getValue(String.class);

                    String savedEmail = task.getResult()
                            .child("email").getValue(String.class);

                    String status = task.getResult()
                            .child("status").getValue(String.class);

                    // Verify UID and Email
                    if (savedUid == null || !savedUid.equals(currentUid)
                            || savedEmail == null
                            || !savedEmail.equalsIgnoreCase(email)) {

                        Toast.makeText(this,
                                "Maklumat permohonan tidak sepadan.",
                                Toast.LENGTH_LONG).show();

                        layoutStatusResult.setVisibility(View.GONE);
                        return;
                    }

                    // Display Application Status
                    String displayStatus;

                    if ("Selesai".equals(status)) {
                        displayStatus = "Diluluskan";
                    } else if ("Batal".equals(status)) {
                        displayStatus = "Ditolak";
                    } else {
                        displayStatus = status != null
                                ? status
                                : "Tidak diketahui";
                    }

                    txtApplicationStatus.setText(displayStatus);

                    layoutStatusResult.setVisibility(View.VISIBLE);

                    Toast.makeText(this,
                            "Rekod permohonan berjaya ditemui!",
                            Toast.LENGTH_SHORT).show();

                } else {

                    Toast.makeText(this,
                            "Tidak dapat menyemak permohonan. Sila cuba lagi.",
                            Toast.LENGTH_LONG).show();
                }
            });
        });
    }

    private void navigateTo(Class<?> activityClass) {
        Intent intent = new Intent(CheckStatusActivity.this, activityClass);
        startActivity(intent);
        finish();
    }

    @Override
    public void onBackPressed() {
        if (drawerLayout != null &&
                drawerLayout.isDrawerOpen(Gravity.START)) {
            drawerLayout.closeDrawer(Gravity.START);
        } else {
            super.onBackPressed();
        }
    }
}