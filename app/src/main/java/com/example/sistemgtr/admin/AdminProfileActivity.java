package com.example.sistemgtr.admin;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import com.example.sistemgtr.R;
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.EmailAuthProvider;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class AdminProfileActivity extends AppCompatActivity {

    private EditText etEmail;
    private EditText etCurrentPassword;
    private EditText etNewPassword;
    private EditText etConfirmPassword;

    private Button btnUpdate;
    private Button btnCancel;

    private FirebaseAuth mAuth;
    private FirebaseUser currentUser;

    private DrawerLayout profileDrawer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_profile);

        mAuth = FirebaseAuth.getInstance();
        currentUser = mAuth.getCurrentUser();

        // Drawer
        profileDrawer = findViewById(R.id.profileDrawer);

        // Input profil
        etEmail = findViewById(R.id.etEmail);
        etCurrentPassword = findViewById(R.id.etCurrentPassword);
        etNewPassword = findViewById(R.id.etNewPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);

        // Butang
        btnUpdate = findViewById(R.id.btnUpdate);
        btnCancel = findViewById(R.id.btnCancel);

        // Paparkan e-mel admin
        if (currentUser != null) {
            etEmail.setText(currentUser.getEmail());
        }

        // Buka sidebar
        findViewById(R.id.btnProfileMenu).setOnClickListener(v ->
                profileDrawer.openDrawer(GravityCompat.START));

        // Navigasi sidebar
        setupSidebar();

        // Kemaskini kata laluan
        btnUpdate.setOnClickListener(v -> confirmUpdatePassword());

        // Batal
        btnCancel.setOnClickListener(v -> finish());
    }

    private void setupSidebar() {

        // Dashboard
        findViewById(R.id.adminMenuDashboard).setOnClickListener(v -> {
            startActivity(new Intent(this, AdminDashboardActivity.class));
            finish();
        });

        // Applications
        findViewById(R.id.adminMenuApplications).setOnClickListener(v -> {
            startActivity(new Intent(this, AdminApplicationsActivity.class));
            finish();
        });

        // Inventory Machinery
        findViewById(R.id.adminMenuInventoryMachinery).setOnClickListener(v -> {
            startActivity(new Intent(this, AdminMachineryActivity.class));
            finish();
        });

        // Inventory Equipment
        findViewById(R.id.adminMenuInventoryEquipment).setOnClickListener(v -> {
            startActivity(new Intent(this, AdminEquipmentActivity.class));
            finish();
        });

        // Laporan Gotong-Royong
        findViewById(R.id.adminMenuReports).setOnClickListener(v -> {
            startActivity(new Intent(this, AdminReportsActivity.class));
            finish();
        });

        // Profil Admin (halaman semasa)
        findViewById(R.id.adminMenuProfile).setOnClickListener(v ->
                profileDrawer.closeDrawers());

        // Log Keluar
        findViewById(R.id.adminMenuLogout).setOnClickListener(v -> {

            new AlertDialog.Builder(this)
                    .setTitle("Log Keluar")
                    .setMessage("Anda pasti ingin log keluar?")
                    .setPositiveButton("Ya", (dialog, which) -> {

                        FirebaseAuth.getInstance().signOut();

                        Intent intent = new Intent(
                                AdminProfileActivity.this,
                                AdminLoginActivity.class
                        );

                        intent.setFlags(
                                Intent.FLAG_ACTIVITY_NEW_TASK |
                                        Intent.FLAG_ACTIVITY_CLEAR_TASK
                        );

                        startActivity(intent);
                        finish();
                    })
                    .setNegativeButton("Tidak", (dialog, which) ->
                            dialog.dismiss())
                    .show();
        });
    }

    private void confirmUpdatePassword() {

        new AlertDialog.Builder(this)
                .setTitle("Kemaskini Kata Laluan")
                .setMessage("Anda pasti ingin kemaskini kata laluan?")
                .setPositiveButton("Ya", (dialog, which) ->
                        updatePassword())
                .setNegativeButton("Tidak", (dialog, which) ->
                        dialog.dismiss())
                .show();
    }

    private void updatePassword() {

        String currentPassword =
                etCurrentPassword.getText().toString();

        String newPassword =
                etNewPassword.getText().toString();

        String confirmPassword =
                etConfirmPassword.getText().toString();

        // Semak ruangan kosong
        if (currentPassword.isEmpty() ||
                newPassword.isEmpty() ||
                confirmPassword.isEmpty()) {

            Toast.makeText(this,
                    "Sila lengkapkan semua ruangan.",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        // Semak panjang kata laluan
        if (newPassword.length() < 6) {
            etNewPassword.setError("Minimum 6 aksara");
            return;
        }

        // Semak pengesahan kata laluan
        if (!newPassword.equals(confirmPassword)) {
            etConfirmPassword.setError(
                    "Kata laluan tidak sepadan");
            return;
        }

        // Semak sesi admin
        if (currentUser == null || currentUser.getEmail() == null) {

            Toast.makeText(this,
                    "Sesi admin tidak dijumpai. Sila log masuk semula.",
                    Toast.LENGTH_LONG).show();
            return;
        }

        // Pengesahan kata laluan semasa
        String email = currentUser.getEmail();

        AuthCredential credential =
                EmailAuthProvider.getCredential(email, currentPassword);

        btnUpdate.setEnabled(false);

        currentUser.reauthenticate(credential)
                .addOnCompleteListener(task -> {

                    if (task.isSuccessful()) {

                        // Kemaskini kata laluan baru
                        currentUser.updatePassword(newPassword)
                                .addOnCompleteListener(updateTask -> {

                                    btnUpdate.setEnabled(true);

                                    if (updateTask.isSuccessful()) {

                                        Toast.makeText(this,
                                                "Kata laluan berjaya dikemaskini.",
                                                Toast.LENGTH_LONG).show();

                                        clearFields();

                                    } else {

                                        String errorMessage =
                                                updateTask.getException() != null
                                                        ? updateTask.getException().getMessage()
                                                        : "Ralat tidak diketahui";

                                        Toast.makeText(this,
                                                "Gagal mengemaskini kata laluan: "
                                                        + errorMessage,
                                                Toast.LENGTH_LONG).show();
                                    }
                                });

                    } else {

                        btnUpdate.setEnabled(true);

                        Toast.makeText(this,
                                "Kata laluan semasa tidak betul.",
                                Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void clearFields() {
        etCurrentPassword.setText("");
        etNewPassword.setText("");
        etConfirmPassword.setText("");
    }

    @Override
    public void onBackPressed() {

        if (profileDrawer != null &&
                profileDrawer.isDrawerOpen(GravityCompat.START)) {

            profileDrawer.closeDrawer(GravityCompat.START);

        } else {
            super.onBackPressed();
        }
    }
}
