package com.example.sistemgtr.admin;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;

import androidx.drawerlayout.widget.DrawerLayout;
import androidx.core.view.GravityCompat;

import com.google.firebase.auth.FirebaseAuth;

import com.example.sistemgtr.R;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class AdminReportsActivity extends AppCompatActivity {

    private LinearLayout layoutReports;
    private DatabaseReference applicationsRef;
    private DatabaseReference reportsRef;
    private ValueEventListener reportsStatusListener;
    private DrawerLayout reportsDrawer;

    private int completedCount = 0;
    private int pendingCount = 0;

    private TextView txtTotalReports;
    private TextView txtPendingReports;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_reports);

        reportsDrawer = findViewById(R.id.reportsDrawer);

        layoutReports = findViewById(R.id.layoutReports);

        txtTotalReports = findViewById(R.id.txtTotalReports);
        txtPendingReports = findViewById(R.id.txtPendingReports);

        // Buka sidebar
        findViewById(R.id.btnReportsMenu).setOnClickListener(v ->
                reportsDrawer.openDrawer(GravityCompat.START));

        // Tetapkan fungsi sidebar
        setupSidebar();

        applicationsRef = FirebaseDatabase.getInstance()
                .getReference("applications");

        reportsRef = FirebaseDatabase.getInstance()
                .getReference("reports");
    }

    @Override
    protected void onStart() {
        super.onStart();

        reportsStatusListener = new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                loadCompletedApplications();
            }

            @Override
            public void onCancelled(DatabaseError error) {
                showMessage("Gagal mengemas kini laporan.");
            }
        };

        reportsRef.addValueEventListener(reportsStatusListener);
    }

    @Override
    protected void onStop() {
        super.onStop();

        if (reportsStatusListener != null) {
            reportsRef.removeEventListener(reportsStatusListener);
            reportsStatusListener = null;
        }
    }


    private void loadCompletedApplications() {

        layoutReports.removeAllViews();
        showMessage("Sedang memuatkan senarai laporan...");

        applicationsRef.addListenerForSingleValueEvent(
                new ValueEventListener() {

                    @Override
                    public void onDataChange(DataSnapshot snapshot) {

                        layoutReports.removeAllViews();
                        completedCount = 0;
                        pendingCount = 0;

                        txtTotalReports.setText("0");
                        txtPendingReports.setText("0");

                        for (DataSnapshot application : snapshot.getChildren()) {

                            String status = application.child("status")
                                    .getValue(String.class);

                            if (status != null &&
                                    (status.trim().equalsIgnoreCase("Selesai") ||
                                            status.trim().equalsIgnoreCase("Diluluskan"))) {

                                completedCount++;
                                loadReportStatus(application);
                            }
                        }

                        if (completedCount == 0) {
                            showMessage(
                                    "Tiada permohonan berstatus Selesai buat masa ini."
                            );
                        }
                    }

                    @Override
                    public void onCancelled(DatabaseError error) {
                        showMessage(
                                "Gagal memuatkan data: " + error.getMessage()
                        );
                    }
                }
        );
    }

    private void loadReportStatus(DataSnapshot application) {

        String applicationId = application.getKey();

        String referenceNumber = application.child("referenceNumber")
                .getValue(String.class);

        String applicantName = application.child("applicantName")
                .getValue(String.class);

        if (referenceNumber == null || referenceNumber.isEmpty()) {
            referenceNumber = applicationId;
        }

        if (applicantName == null || applicantName.isEmpty()) {
            applicantName = "Nama pemohon tidak tersedia";
        }

        final String finalApplicationId = applicationId;
        final String finalReferenceNumber = referenceNumber;
        final String finalApplicantName = applicantName;

        reportsRef.child(applicationId).child("status")
                .addListenerForSingleValueEvent(
                        new ValueEventListener() {

                            @Override
                            public void onDataChange(DataSnapshot snapshot) {

                                String reportStatus =
                                        snapshot.getValue(String.class);

                                if (reportStatus == null || reportStatus.isEmpty()) {
                                    reportStatus = "Belum Diisi";
                                }

                                if (!"Lengkap".equalsIgnoreCase(reportStatus)) {
                                    pendingCount++;
                                }

                                txtTotalReports.setText(String.valueOf(completedCount));
                                txtPendingReports.setText(String.valueOf(pendingCount));

                                addReportCard(
                                        finalApplicationId,
                                        finalReferenceNumber,
                                        finalApplicantName,
                                        reportStatus
                                );
                            }

                            @Override
                            public void onCancelled(DatabaseError error) {

                                addReportCard(
                                        finalApplicationId,
                                        finalReferenceNumber,
                                        finalApplicantName,
                                        "Gagal memuatkan status"
                                );
                            }
                        }
                );
    }


    private void addReportCard(
            String applicationId,
            String referenceNumber,
            String applicantName,
            String reportStatus) {

        com.google.android.material.card.MaterialCardView card =
                new com.google.android.material.card.MaterialCardView(this);

        LinearLayout.LayoutParams cardParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        cardParams.setMargins(0, 0, 0, 14);
        card.setLayoutParams(cardParams);
        card.setRadius(16);
        card.setCardElevation(2);
        card.setStrokeWidth(1);
        card.setStrokeColor(Color.rgb(230, 235, 230));
        card.setCardBackgroundColor(Color.WHITE);
        card.setClickable(true);
        card.setFocusable(true);

        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(18, 16, 18, 16);

        // Bahagian nombor rujukan dan status
        LinearLayout topRow = new LinearLayout(this);
        topRow.setOrientation(LinearLayout.HORIZONTAL);
        topRow.setGravity(Gravity.CENTER_VERTICAL);

        TextView txtReference = new TextView(this);
        txtReference.setText(referenceNumber);
        txtReference.setTextSize(18);
        txtReference.setTextColor(Color.rgb(53, 107, 69));
        txtReference.setTypeface(null, Typeface.BOLD);

        LinearLayout.LayoutParams referenceParams =
                new LinearLayout.LayoutParams(
                        0,
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        1
                );

        txtReference.setLayoutParams(referenceParams);

        TextView txtStatus = new TextView(this);
        txtStatus.setText(reportStatus);
        txtStatus.setTextSize(14);
        txtStatus.setTypeface(null, Typeface.BOLD);
        txtStatus.setTextColor(getReportStatusColor(reportStatus));
        txtStatus.setPadding(10, 6, 10, 6);

        GradientDrawable statusBackground = new GradientDrawable();
        statusBackground.setColor(getReportStatusBackground(reportStatus));
        statusBackground.setCornerRadius(30);
        txtStatus.setBackground(statusBackground);

        topRow.addView(txtReference);
        topRow.addView(txtStatus);

        // Nama pemohon
        TextView txtApplicant = new TextView(this);
        txtApplicant.setText("Nama Pemohon");
        txtApplicant.setTextSize(16);
        txtApplicant.setTextColor(Color.GRAY);
        txtApplicant.setPadding(0, 15, 0, 3);

        TextView txtApplicantName = new TextView(this);
        txtApplicantName.setText(applicantName);
        txtApplicantName.setTextSize(16);
        txtApplicantName.setTextColor(Color.rgb(65, 65, 65));

        // Garisan pemisah
        View divider = new View(this);
        divider.setBackgroundColor(Color.rgb(235, 238, 235));

        LinearLayout.LayoutParams dividerParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        1
                );

        dividerParams.setMargins(0, 15, 0, 12);
        divider.setLayoutParams(dividerParams);

        // Tindakan
        LinearLayout bottomRow = new LinearLayout(this);
        bottomRow.setOrientation(LinearLayout.HORIZONTAL);
        bottomRow.setGravity(Gravity.CENTER_VERTICAL);

        TextView txtAction = new TextView(this);
        txtAction.setText(
                "Lengkap".equalsIgnoreCase(reportStatus)
                        ? "Lihat Laporan"
                        : "Draf".equalsIgnoreCase(reportStatus)
                        ? "Sambung Laporan"
                        : "Buka Borang Laporan"
        );

        txtAction.setTextSize(15);
        txtAction.setTextColor(Color.rgb(53, 107, 69));
        txtAction.setTypeface(null, Typeface.BOLD);

        TextView txtArrow = new TextView(this);
        txtArrow.setText("›");
        txtArrow.setTextSize(28);
        txtArrow.setTextColor(Color.rgb(53, 107, 69));

        bottomRow.addView(txtAction);

        LinearLayout.LayoutParams arrowParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        arrowParams.setMargins(0, -3, 0, 0);
        txtArrow.setLayoutParams(arrowParams);
        bottomRow.addView(txtArrow);

        content.addView(topRow);
        content.addView(txtApplicant);
        content.addView(txtApplicantName);
        content.addView(divider);
        content.addView(bottomRow);

        card.addView(content);

        // Buka borang laporan apabila kad ditekan
        card.setOnClickListener(v -> {

            Intent intent = new Intent(
                    AdminReportsActivity.this,
                    AdminReportFormActivity.class
            );

            intent.putExtra("applicationId", applicationId);
            startActivity(intent);
        });

        layoutReports.addView(card);
    }


    private int getReportStatusColor(String status) {

        if ("Lengkap".equalsIgnoreCase(status)) {
            return Color.rgb(41, 150, 107);
        }

        if ("Draf".equalsIgnoreCase(status)) {
            return Color.rgb(230, 160, 30);
        }

        if ("Belum Diisi".equalsIgnoreCase(status)) {
            return Color.rgb(33, 150, 243);
        }

        return Color.GRAY;
    }

    private int getReportStatusBackground(String status) {

        if ("Lengkap".equalsIgnoreCase(status)) {
            return Color.rgb(225, 242, 231);
        }

        if ("Draf".equalsIgnoreCase(status)) {
            return Color.rgb(255, 243, 220);
        }

        if ("Belum Diisi".equalsIgnoreCase(status)) {
            return Color.rgb(225, 240, 252);
        }

        return Color.rgb(240, 240, 240);
    }

    private void showMessage(String message) {

        TextView text = new TextView(this);
        text.setText(message);
        text.setTextSize(14);
        text.setTextColor(Color.GRAY);
        text.setGravity(Gravity.CENTER);
        text.setPadding(16, 40, 16, 40);

        layoutReports.addView(text);
    }

    private void setupSidebar() {

        // Dashboard
        findViewById(R.id.adminMenuDashboard).setOnClickListener(v -> {
            startActivity(new Intent(this, AdminDashboardActivity.class));
            finish();
        });

        // Permohonan
        findViewById(R.id.adminMenuApplications).setOnClickListener(v -> {
            startActivity(new Intent(this, AdminApplicationsActivity.class));
            finish();
        });

        // Inventori Jentera
        findViewById(R.id.adminMenuInventoryMachinery).setOnClickListener(v -> {
            startActivity(new Intent(this, AdminMachineryActivity.class));
            finish();
        });

        // Inventori Peralatan
        findViewById(R.id.adminMenuInventoryEquipment).setOnClickListener(v -> {
            startActivity(new Intent(this, AdminEquipmentActivity.class));
            finish();
        });

        // Laporan Gotong-Royong
        findViewById(R.id.adminMenuReports).setOnClickListener(v -> {
            reportsDrawer.closeDrawers();
        });

        // Profil Admin
        findViewById(R.id.adminMenuProfile).setOnClickListener(v -> {
            startActivity(new Intent(this, AdminProfileActivity.class));
            finish();
        });

        // Log Keluar
        findViewById(R.id.adminMenuLogout).setOnClickListener(v -> {

            FirebaseAuth.getInstance().signOut();

            Intent intent = new Intent(
                    AdminReportsActivity.this,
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
}
