package com.example.sistemgtr.publicuser;

import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import com.example.sistemgtr.AboutActivity;
import com.example.sistemgtr.admin.AdminLoginActivity;
import com.example.sistemgtr.MainActivity;
import com.example.sistemgtr.R;

public class CategoryActivity extends AppCompatActivity {

    private DrawerLayout drawerLayout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_category);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());

            v.setPadding(
                    systemBars.left + 20,
                    systemBars.top,
                    systemBars.right + 20,
                    systemBars.bottom
            );

            return insets;
        });

        drawerLayout = findViewById(R.id.drawerLayout);

        // Buka Sidebar
        findViewById(R.id.btnMenu).setOnClickListener(v -> {
            drawerLayout.openDrawer(Gravity.START);
        });

        // Sidebar - Home
        findViewById(R.id.menuHome).setOnClickListener(v -> {
            navigateTo(MainActivity.class);
        });

        // Sidebar - Permohonan
        findViewById(R.id.menuPermohonan).setOnClickListener(v -> {
            drawerLayout.closeDrawer(Gravity.START);
        });

        // Sidebar - Semak Status
        findViewById(R.id.menuStatus).setOnClickListener(v -> {
            navigateTo(CheckStatusActivity.class);
        });

        // Sidebar - Maklumat Sistem
        findViewById(R.id.menuMaklumatSistem).setOnClickListener(v -> {
            navigateTo(MainActivity.class);
        });

        // Sidebar - Tentang Aplikasi
        findViewById(R.id.menuAbout).setOnClickListener(v -> {
            navigateTo(AboutActivity.class);
        });

        // Sidebar - Log Masuk Admin
        findViewById(R.id.menuAdminLogin).setOnClickListener(v -> {
            navigateTo(AdminLoginActivity.class);
        });

        // Bottom Navigation - Home
        findViewById(R.id.navHome).setOnClickListener(v -> {
            navigateTo(MainActivity.class);
        });

        // Bottom Navigation - Permohonan
        findViewById(R.id.navPermohonan).setOnClickListener(v -> {
            // Sudah berada di halaman Permohonan
        });

        // Bottom Navigation - Semak Status
        findViewById(R.id.navStatus).setOnClickListener(v -> {
            navigateTo(CheckStatusActivity.class);
        });

        // Bottom Navigation - Maklumat
        findViewById(R.id.navMaklumat).setOnClickListener(v -> {
            navigateTo(AboutActivity.class);
        });

        // Ahli Majlis
        findViewById(R.id.btnAhliMajlis).setOnClickListener(v -> {
            openApplicationForm("Ahli Majlis");
        });

        // Orang Awam
        findViewById(R.id.btnOrangAwam).setOnClickListener(v -> {
            openApplicationForm("Orang Awam");
        });

        // Agensi
        findViewById(R.id.btnAgensi).setOnClickListener(v -> {
            openApplicationForm("Agensi");
        });
    }

    private void openApplicationForm(String category) {
        Intent intent = new Intent(CategoryActivity.this, ApplicationFormActivity.class);
        intent.putExtra("applicantCategory", category);
        startActivity(intent);
    }

    private void navigateTo(Class<?> activityClass) {
        Intent intent = new Intent(CategoryActivity.this, activityClass);
        startActivity(intent);
        finish();
    }

    @Override
    public void onBackPressed() {
        if (drawerLayout != null && drawerLayout.isDrawerOpen(Gravity.START)) {
            drawerLayout.closeDrawer(Gravity.START);
        } else {
            super.onBackPressed();
        }
    }
}