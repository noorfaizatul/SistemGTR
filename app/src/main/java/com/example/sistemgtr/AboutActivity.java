package com.example.sistemgtr;

import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.drawerlayout.widget.DrawerLayout;

import com.example.sistemgtr.admin.AdminLoginActivity;
import com.example.sistemgtr.publicuser.CategoryActivity;
import com.example.sistemgtr.publicuser.CheckStatusActivity;

public class AboutActivity extends AppCompatActivity {

    private DrawerLayout drawerLayout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about);

        drawerLayout = findViewById(R.id.drawerLayout);

        // Hamburger Button
        TextView btnMenu = findViewById(R.id.btnMenu);

        btnMenu.setOnClickListener(v ->
                drawerLayout.openDrawer(Gravity.START)
        );

        // Sidebar Menu

        // Utama
        TextView menuHome = findViewById(R.id.menuHome);

        menuHome.setOnClickListener(v -> {
            drawerLayout.closeDrawer(Gravity.START);
            navigateTo(MainActivity.class);
        });

        // Buat Permohonan
        TextView menuPermohonan = findViewById(R.id.menuPermohonan);

        menuPermohonan.setOnClickListener(v -> {
            drawerLayout.closeDrawer(Gravity.START);
            navigateTo(CategoryActivity.class);
        });

        // Semak Status
        TextView menuStatus = findViewById(R.id.menuStatus);

        menuStatus.setOnClickListener(v -> {
            drawerLayout.closeDrawer(Gravity.START);
            navigateTo(CheckStatusActivity.class);
        });

        // Maklumat Sistem
        TextView menuMaklumatSistem =
                findViewById(R.id.menuMaklumatSistem);

        menuMaklumatSistem.setOnClickListener(v -> {
            drawerLayout.closeDrawer(Gravity.START);
            navigateTo(MainActivity.class);
        });

        // Tentang Aplikasi
        TextView menuAbout = findViewById(R.id.menuAbout);

        menuAbout.setOnClickListener(v ->
                drawerLayout.closeDrawer(Gravity.START)
        );

        // Log Masuk Admin
        TextView menuAdminLogin =
                findViewById(R.id.menuAdminLogin);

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

        navStatus.setOnClickListener(v ->
                navigateTo(CheckStatusActivity.class)
        );

        navMaklumat.setOnClickListener(v -> {
            // Kekal di halaman AboutActivity
        });
    }

    private void navigateTo(Class<?> activityClass) {
        Intent intent = new Intent(AboutActivity.this, activityClass);
        startActivity(intent);
        finish();
    }

    @Override
    public void onBackPressed() {
        if (drawerLayout.isDrawerOpen(Gravity.START)) {
            drawerLayout.closeDrawer(Gravity.START);
        } else {
            super.onBackPressed();
        }
    }
}
