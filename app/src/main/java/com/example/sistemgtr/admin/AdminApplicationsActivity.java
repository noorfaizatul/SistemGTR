package com.example.sistemgtr.admin;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import com.example.sistemgtr.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class AdminApplicationsActivity extends AppCompatActivity {

    private static final String ADMIN_UID =
            "EwpHsIFeIEar3nKVamtgoN7xVp43";

    private DrawerLayout drawerLayout;
    private LinearLayout applicationsList;
    private TextView txtLoading;

    private DatabaseReference applicationsRef;
    private ValueEventListener applicationsListener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_applications);

        // Semakan admin
        String currentUid = FirebaseAuth.getInstance()
                .getCurrentUser() != null
                ? FirebaseAuth.getInstance().getCurrentUser().getUid()
                : "";

        if (!ADMIN_UID.equals(currentUid)) {
            Toast.makeText(this,
                    "Akses tidak dibenarkan.",
                    Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Sambungan komponen XML
        drawerLayout = findViewById(R.id.adminApplicationsDrawer);
        applicationsList = findViewById(R.id.layoutApplicationsList);
        txtLoading = findViewById(R.id.txtApplicationsLoading);

        // Butang hamburger
        TextView btnAdminMenu = findViewById(R.id.btnAdminMenu);

        btnAdminMenu.setOnClickListener(v ->
                drawerLayout.openDrawer(GravityCompat.START));

        // Sidebar
        setupSidebar();

        // Firebase
        applicationsRef = FirebaseDatabase.getInstance()
                .getReference("applications");

        loadApplications();
    }

    // =========================================
    // SIDEBAR
    // =========================================

    private void setupSidebar() {

        findViewById(R.id.adminMenuDashboard).setOnClickListener(v -> {
            Intent intent = new Intent(
                    AdminApplicationsActivity.this,
                    AdminDashboardActivity.class
            );
            startActivity(intent);
            finish();
        });

        findViewById(R.id.adminMenuApplications).setOnClickListener(v ->
                drawerLayout.closeDrawer(GravityCompat.START));

        findViewById(R.id.adminMenuInventoryMachinery)
                .setOnClickListener(v -> {
                    startActivity(new Intent(
                            AdminApplicationsActivity.this,
                            AdminMachineryActivity.class
                    ));
                });

        findViewById(R.id.adminMenuInventoryEquipment)
                .setOnClickListener(v -> {
                    startActivity(new Intent(
                            AdminApplicationsActivity.this,
                            AdminEquipmentActivity.class
                    ));
                });

        findViewById(R.id.adminMenuReports).setOnClickListener(v -> {
            startActivity(new Intent(
                    AdminApplicationsActivity.this,
                    AdminReportsActivity.class
            ));
        });

        findViewById(R.id.adminMenuProfile).setOnClickListener(v -> {
            startActivity(new Intent(
                    AdminApplicationsActivity.this,
                    AdminProfileActivity.class
            ));
        });

        findViewById(R.id.adminMenuLogout).setOnClickListener(v -> {

            FirebaseAuth.getInstance().signOut();

            Intent intent = new Intent(
                    AdminApplicationsActivity.this,
                    AdminLoginActivity.class
            );

            intent.setFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK |
                            Intent.FLAG_ACTIVITY_CLEAR_TASK
            );

            startActivity(intent);
            finish();
        });
    }

    // =========================================
    // LOAD APPLICATIONS
    // =========================================

    private void loadApplications() {

        txtLoading.setVisibility(View.VISIBLE);
        txtLoading.setText("Memuatkan permohonan...");

        applicationsRef.addValueEventListener(
                applicationsListener = new ValueEventListener() {

                    @Override
                    public void onDataChange(DataSnapshot snapshot) {

                        applicationsList.removeAllViews();

                        List<DataSnapshot> applicationList =
                                new ArrayList<>();

                        for (DataSnapshot child : snapshot.getChildren()) {
                            applicationList.add(child);
                        }

                        // Susun rekod terkini dahulu
                        Collections.sort(applicationList,
                                (a, b) -> Long.compare(
                                        getLong(b.child("submittedAt")),
                                        getLong(a.child("submittedAt"))
                                ));

                        txtLoading.setVisibility(View.GONE);

                        if (applicationList.isEmpty()) {
                            txtLoading.setVisibility(View.VISIBLE);
                            txtLoading.setText(
                                    "Tiada permohonan direkodkan."
                            );
                            return;
                        }

                        for (DataSnapshot application : applicationList) {
                            addApplicationCard(application);
                        }
                    }

                    @Override
                    public void onCancelled(DatabaseError error) {

                        txtLoading.setVisibility(View.VISIBLE);
                        txtLoading.setText(
                                "Gagal memuatkan permohonan."
                        );

                        Toast.makeText(
                                AdminApplicationsActivity.this,
                                error.getMessage(),
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                }
        );
    }

    // =========================================
    // APPLICATION CARD
    // =========================================

    private void addApplicationCard(DataSnapshot application) {

        String applicationId = application.getKey();

        String applicantName = getStringValue(
                application, "applicantName");

        String status = getStringValue(
                application, "status");

        String activityDate = getStringValue(
                application, "activityDate");

        String workTypes = getWorkTypes(
                application.child("workTypes"));

        String instruction = getStringValue(
                application, "instruction");

        if (applicantName.isEmpty()) {
            applicantName = "Nama pemohon tidak dinyatakan";
        }

        if (status.isEmpty()) {
            status = "Baru";
        }

        // Kad utama
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dpToPx(16), dpToPx(14),
                dpToPx(16), dpToPx(14));

        GradientDrawable cardBackground = new GradientDrawable();
        cardBackground.setColor(Color.WHITE);
        cardBackground.setCornerRadius(dpToPx(12));
        cardBackground.setStroke(dpToPx(1),
                Color.rgb(225, 225, 225));

        card.setBackground(cardBackground);
        card.setElevation(dpToPx(2));

        LinearLayout.LayoutParams cardParams =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                );

        cardParams.setMargins(
                dpToPx(12),
                dpToPx(7),
                dpToPx(12),
                dpToPx(7)
        );

        card.setLayoutParams(cardParams);

        // Baris nama pemohon + status
        LinearLayout topRow = new LinearLayout(this);
        topRow.setOrientation(LinearLayout.HORIZONTAL);
        topRow.setGravity(Gravity.CENTER_VERTICAL);

        TextView txtApplicant = new TextView(this);
        txtApplicant.setText(applicantName);
        txtApplicant.setTextColor(Color.rgb(45, 45, 45));
        txtApplicant.setTextSize(16);
        txtApplicant.setTypeface(null, Typeface.BOLD);

        LinearLayout.LayoutParams applicantParams =
                new LinearLayout.LayoutParams(
                        0,
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                        1
                );

        txtApplicant.setLayoutParams(applicantParams);

        // Paparan status Selesai sebagai Diluluskan
        String displayStatus = status.equalsIgnoreCase("Selesai")
                ? "Diluluskan"
                : status;

        TextView txtStatus = new TextView(this);
        txtStatus.setText(displayStatus);
        txtStatus.setTextSize(11);
        txtStatus.setTypeface(null, Typeface.BOLD);
        txtStatus.setTextColor(getStatusColor(displayStatus));
        txtStatus.setPadding(
                dpToPx(10),
                dpToPx(6),
                dpToPx(10),
                dpToPx(6)
        );

        GradientDrawable statusBackground = new GradientDrawable();
        statusBackground.setColor(
                getStatusBackground(displayStatus)
        );
        statusBackground.setCornerRadius(dpToPx(20));

        txtStatus.setBackground(statusBackground);

        topRow.addView(txtApplicant);
        topRow.addView(txtStatus);

        card.addView(topRow);

        // Jenis kerja
        TextView txtWork = createText(
                "Jenis Kerja: " + workTypes,
                13,
                Color.DKGRAY
        );

        txtWork.setPadding(0, dpToPx(10), 0, 0);
        card.addView(txtWork);

        // Tarikh aktiviti
        TextView txtDate = createText(
                "Tarikh Aktiviti: " +
                        (activityDate.isEmpty()
                                ? "-"
                                : activityDate),
                13,
                Color.DKGRAY
        );

        txtDate.setPadding(0, dpToPx(5), 0, 0);
        card.addView(txtDate);

        // Catatan / arahan
        if (!instruction.isEmpty()) {

            TextView txtInstruction = createText(
                    "Catatan: " + instruction,
                    13,
                    Color.DKGRAY
            );

            txtInstruction.setPadding(
                    0, dpToPx(5), 0, 0
            );

            card.addView(txtInstruction);
        }

        // Label Lihat Butiran Penuh
        TextView txtViewDetails = new TextView(this);

        txtViewDetails.setText("Lihat Butiran Penuh  →");
        txtViewDetails.setTextSize(13);
        txtViewDetails.setTextColor(Color.rgb(53, 107, 69));
        txtViewDetails.setTypeface(null, Typeface.BOLD);
        txtViewDetails.setGravity(Gravity.END);
        txtViewDetails.setPadding(0, dpToPx(14), 0, 0);

        card.addView(txtViewDetails);

        // Klik kad untuk lihat butiran permohonan
        card.setOnClickListener(v -> {

            Intent intent = new Intent(
                    AdminApplicationsActivity.this,
                    ApplicationDetailsActivity.class
            );

            intent.putExtra("applicationId", applicationId);
            startActivity(intent);
        });

        applicationsList.addView(card);
    }

    // =========================================
    // TEXT VIEW HELPER
    // =========================================

    private TextView createText(
            String text,
            int textSize,
            int textColor) {

        TextView textView = new TextView(this);

        textView.setText(text);
        textView.setTextSize(textSize);
        textView.setTextColor(textColor);

        return textView;
    }

    // =========================================
    // STATUS COLOUR
    // =========================================

    private int getStatusColor(String status) {

        switch (status) {

            case "Baru":
                return Color.rgb(21, 101, 192);

            case "Dalam Proses":
                return Color.rgb(230, 126, 34);

            case "Diluluskan":
                return Color.rgb(46, 125, 50);

            case "Batal":
                return Color.rgb(198, 40, 40);

            default:
                return Color.DKGRAY;
        }
    }

    private int getStatusBackground(String status) {

        switch (status) {

            case "Baru":
                return Color.rgb(227, 242, 253);

            case "Dalam Proses":
                return Color.rgb(255, 243, 224);

            case "Diluluskan":
                return Color.rgb(232, 245, 233);

            case "Batal":
                return Color.rgb(255, 235, 238);

            default:
                return Color.rgb(238, 238, 238);
        }
    }

    // =========================================
    // FIREBASE DATA HELPERS
    // =========================================

    private String getStringValue(
            DataSnapshot snapshot,
            String key) {

        String value = snapshot.child(key).getValue(String.class);

        return value != null ? value : "";
    }

    private String getWorkTypes(DataSnapshot snapshot) {

        List<String> workList = new ArrayList<>();

        if (snapshot.exists()) {

            if (snapshot.getValue() instanceof String) {
                return snapshot.getValue(String.class);
            }

            for (DataSnapshot item : snapshot.getChildren()) {

                String value = item.getValue(String.class);

                if (value != null && !value.trim().isEmpty()) {
                    workList.add(value);
                }
            }
        }

        return workList.isEmpty()
                ? "-"
                : android.text.TextUtils.join(", ", workList);
    }

    private long getLong(DataSnapshot snapshot) {

        Object value = snapshot.getValue();

        if (value instanceof Long) {
            return (Long) value;
        }

        if (value instanceof Integer) {
            return ((Integer) value).longValue();
        }

        if (value instanceof Double) {
            return ((Double) value).longValue();
        }

        if (value instanceof String) {
            try {
                return Long.parseLong((String) value);
            } catch (NumberFormatException ignored) {
                return 0;
            }
        }

        return 0;
    }

    private int dpToPx(int dp) {
        return (int) (dp * getResources()
                .getDisplayMetrics().density);
    }

    // =========================================
    // REMOVE FIREBASE LISTENER
    // =========================================

    @Override
    protected void onDestroy() {
        super.onDestroy();

        if (applicationsRef != null && applicationsListener != null) {
            applicationsRef.removeEventListener(applicationsListener);
        }
    }

    @Override
    public void onBackPressed() {

        if (drawerLayout != null &&
                drawerLayout.isDrawerOpen(GravityCompat.START)) {

            drawerLayout.closeDrawer(GravityCompat.START);

        } else {
            super.onBackPressed();
        }
    }
}