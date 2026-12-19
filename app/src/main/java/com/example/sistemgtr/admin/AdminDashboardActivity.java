package com.example.sistemgtr.admin;

import android.content.Intent;
import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.core.view.GravityCompat;

import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.widget.TableLayout;
import android.widget.TableRow;


import java.util.Calendar;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import com.example.sistemgtr.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class AdminDashboardActivity extends AppCompatActivity {

    private static final String ADMIN_UID =
            "EwpHsIFeIEar3nKVamtgoN7xVp43";

    private DrawerLayout adminDrawerLayout;
    private TextView btnAdminMenu;
    private TextView adminMenuLogout;

    private TextView txtTotalApplications;
    private TextView txtNewApplications;
    private TextView txtInProgressApplications;
    private TextView txtCompletedApplications;
    private TextView txtCancelledApplications;

    private StatusPieChartView statusPieChartView;

    private LinearLayout layoutWeeklyChart;
    private TableLayout tableRecentApplications;

    private DatabaseReference applicationsRef;
    private ValueEventListener applicationsListener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);

        // Semak akaun admin
        if (FirebaseAuth.getInstance().getCurrentUser() == null ||
                !FirebaseAuth.getInstance().getCurrentUser()
                        .getUid().equals(ADMIN_UID)) {

            FirebaseAuth.getInstance().signOut();

            Toast.makeText(this,
                    "Akses tidak dibenarkan.",
                    Toast.LENGTH_LONG).show();

            startActivity(new Intent(
                    this, AdminLoginActivity.class));

            finish();
            return;
        }

        // Sambungkan sidebar
        adminDrawerLayout = findViewById(R.id.adminDrawerLayout);
        btnAdminMenu = findViewById(R.id.btnAdminMenu);
        adminMenuLogout = findViewById(R.id.adminMenuLogout);

        btnAdminMenu.setOnClickListener(v ->
                adminDrawerLayout.openDrawer(GravityCompat.START));

        findViewById(R.id.adminMenuDashboard).setOnClickListener(v ->
                adminDrawerLayout.closeDrawer(GravityCompat.START));

        findViewById(R.id.adminMenuApplications).setOnClickListener(v -> {

            Intent intent = new Intent(
                    AdminDashboardActivity.this,
                    AdminApplicationsActivity.class
            );

            startActivity(intent);
        });

        findViewById(R.id.adminMenuInventoryMachinery).setOnClickListener(v -> {

            Intent intent = new Intent(
                    AdminDashboardActivity.this,
                    AdminMachineryActivity.class
            );

            startActivity(intent);
        });

        findViewById(R.id.adminMenuInventoryEquipment).setOnClickListener(v -> {

            Intent intent = new Intent(
                    AdminDashboardActivity.this,
                    AdminEquipmentActivity.class
            );

            startActivity(intent);
        });

        // Menu Laporan Gotong-Royong
        findViewById(R.id.adminMenuReports).setOnClickListener(v -> {

            Intent intent = new Intent(
                    AdminDashboardActivity.this,
                    AdminReportsActivity.class
            );

            startActivity(intent);
        });

        // Menu Profil Admin
        findViewById(R.id.adminMenuProfile).setOnClickListener(v -> {

            Intent intent = new Intent(
                    AdminDashboardActivity.this,
                    AdminProfileActivity.class
            );

            startActivity(intent);
        });

        // Log keluar
        adminMenuLogout.setOnClickListener(v -> {

            FirebaseAuth.getInstance().signOut();

            Toast.makeText(this,
                    "Anda telah log keluar.",
                    Toast.LENGTH_SHORT).show();

            Intent intent = new Intent(
                    AdminDashboardActivity.this,
                    AdminLoginActivity.class
            );

            intent.setFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK |
                            Intent.FLAG_ACTIVITY_CLEAR_TASK
            );

            startActivity(intent);
            finish();
        });

        // Sambungkan paparan statistik
        txtTotalApplications = findViewById(R.id.txtTotalApplications);
        txtNewApplications = findViewById(R.id.txtNewApplications);

        txtInProgressApplications =
                findViewById(R.id.txtInProgressApplications);

        txtCompletedApplications =
                findViewById(R.id.txtCompletedApplications);

        txtCancelledApplications =
                findViewById(R.id.txtCancelledApplications);

        // Sambungkan Pie Chart
        statusPieChartView =
                findViewById(R.id.statusPieChartView);

        // Sambungkan graf mingguan
        layoutWeeklyChart =
                findViewById(R.id.layoutWeeklyChart);

        // Sambungkan jadual permohonan terkini
        tableRecentApplications =
                findViewById(R.id.tableRecentApplications);

        // Sambungan Firebase
        applicationsRef = FirebaseDatabase.getInstance()
                .getReference("applications");

        loadApplications();
    }

    private void loadApplications() {

        applicationsListener = new ValueEventListener() {

            @Override
            public void onDataChange(DataSnapshot snapshot) {

                int total = 0;
                int baru = 0;
                int dalamProses = 0;
                int selesai = 0;
                int batal = 0;

                List<DataSnapshot> applicationList =
                        new ArrayList<>();

                for (DataSnapshot application : snapshot.getChildren()) {

                    total++;

                    String status = application.child("status")
                            .getValue(String.class);

                    if (status == null) {
                        status = "";
                    }

                    switch (status.trim()) {

                        case "Baru":
                            baru++;
                            break;

                        case "Dalam Proses":
                            dalamProses++;
                            break;

                        case "Selesai":
                        case "Diluluskan":
                            selesai++;
                            break;

                        case "Batal":
                            batal++;
                            break;
                    }

                    applicationList.add(application);
                }

                // Paparkan jumlah permohonan
                txtTotalApplications.setText(String.valueOf(total));
                txtNewApplications.setText(String.valueOf(baru));

                txtInProgressApplications.setText(
                        String.valueOf(dalamProses));

                txtCompletedApplications.setText(
                        String.valueOf(selesai));

                txtCancelledApplications.setText(
                        String.valueOf(batal));

                // Paparkan Pie Chart
                displayStatusChart(
                        baru, dalamProses, selesai, batal);

                // Paparkan graf permohonan mingguan
                displayWeeklyChart(applicationList);

                // Susun permohonan terkini
                Collections.sort(applicationList,
                        new Comparator<DataSnapshot>() {

                            @Override
                            public int compare(
                                    DataSnapshot a,
                                    DataSnapshot b) {

                                long timeA = getSubmittedTime(a);
                                long timeB = getSubmittedTime(b);

                                return Long.compare(timeB, timeA);
                            }
                        });

                displayRecentApplications(applicationList);
            }

            @Override
            public void onCancelled(DatabaseError error) {

                Toast.makeText(
                        AdminDashboardActivity.this,
                        "Gagal mendapatkan data permohonan.",
                        Toast.LENGTH_SHORT
                ).show();
            }
        };

        applicationsRef.addValueEventListener(applicationsListener);
    }

    private long getSubmittedTime(DataSnapshot application) {

        Long timestamp = application.child("submittedAt")
                .getValue(Long.class);

        return timestamp != null ? timestamp : 0;
    }

    // Paparkan Pie Chart mengikut status
    private void displayStatusChart(
            int baru,
            int dalamProses,
            int selesai,
            int batal) {

        statusPieChartView.setStatusCounts(
                baru,
                dalamProses,
                selesai,
                batal
        );
    }

    private void displayRecentApplications(
            List<DataSnapshot> applicationList) {

        tableRecentApplications.removeAllViews();

        // Header jadual
        TableRow header = new TableRow(this);
        header.setBackgroundColor(Color.parseColor("#08785F"));

        addCell(header, "Bil.", true, 50);
        addCell(header, "Nama Pemohon", true, 150);
        addCell(header, "Jenis Kerja", true, 150);
        addCell(header, "Status", true, 110);

        tableRecentApplications.addView(header);

        if (applicationList.isEmpty()) {

            TableRow emptyRow = new TableRow(this);

            addCell(emptyRow,
                    "Tiada permohonan buat masa ini.",
                    false, 460);

            tableRecentApplications.addView(emptyRow);
            return;
        }

        // Paparkan maksimum 5 permohonan terkini
        int count = Math.min(5, applicationList.size());

        for (int i = 0; i < count; i++) {

            DataSnapshot application = applicationList.get(i);

            String name = application.child("applicantName")
                    .getValue(String.class);

            String status = application.child("status")
                    .getValue(String.class);

            String workTypes = getWorkTypes(application);

            if (name == null) name = "-";
            if (status == null) status = "-";

            TableRow row = new TableRow(this);

            if (i % 2 == 0) {
                row.setBackgroundColor(Color.parseColor("#F1F6F3"));
            } else {
                row.setBackgroundColor(Color.WHITE);
            }

            addCell(row, String.valueOf(i + 1), false, 50);
            addCell(row, name, false, 150);
            addCell(row, workTypes, false, 150);

            String displayStatus =
                    (status.equalsIgnoreCase("Selesai") ||
                            status.equalsIgnoreCase("Diluluskan"))
                            ? "Diluluskan" : status;

            TextView statusCell = createCell(displayStatus, true, 110);
            statusCell.setTextColor(getStatusColor(status));

            row.addView(statusCell);

            tableRecentApplications.addView(row);
        }
    }

    private void addCell(
            TableRow row,
            String text,
            boolean isHeader,
            int width) {

        TextView cell = createCell(text, isHeader, width);
        row.addView(cell);
    }

    private TextView createCell(
            String text,
            boolean isHeader,
            int width) {

        TextView cell = new TextView(this);

        cell.setText(text);
        cell.setTextSize(14);
        cell.setGravity(Gravity.CENTER);
        cell.setPadding(10, 14, 10, 14);

        TableRow.LayoutParams params =
                new TableRow.LayoutParams(
                        width,
                        TableRow.LayoutParams.WRAP_CONTENT);

        cell.setLayoutParams(params);

        if (isHeader) {
            cell.setTextColor(Color.WHITE);
            cell.setTypeface(null, Typeface.BOLD);
        } else {
            cell.setTextColor(Color.parseColor("#333333"));
        }

        return cell;
    }

    private int getStatusColor(String status) {

        if (status == null) {
            return Color.DKGRAY;
        }

        switch (status.trim()) {

            case "Baru":
                return Color.parseColor("#1976D2");

            case "Dalam Proses":
                return Color.parseColor("#D98C4A");

            case "Selesai":
            case "Diluluskan":
                return Color.parseColor("#29966B");

            case "Batal":
                return Color.parseColor("#B7473A");

            default:
                return Color.DKGRAY;
        }
    }

    private String getWorkTypes(DataSnapshot application) {

        DataSnapshot workTypesSnapshot =
                application.child("workTypes");

        Object value = workTypesSnapshot.getValue();

        if (value instanceof String) {
            return (String) value;
        }

        StringBuilder result = new StringBuilder();

        for (DataSnapshot item : workTypesSnapshot.getChildren()) {

            String work = item.getValue(String.class);

            if (work != null) {

                if (result.length() > 0) {
                    result.append(", ");
                }

                result.append(work);
            }
        }

        return result.length() > 0
                ? result.toString()
                : "Tidak dinyatakan";
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        if (applicationsRef != null &&
                applicationsListener != null) {

            applicationsRef.removeEventListener(
                    applicationsListener);
        }
    }


    // Graf permohonan 7 hari terkini
    private void displayWeeklyChart(List<DataSnapshot> applicationList) {

        layoutWeeklyChart.removeAllViews();

        String[] dayNames = {
                "Ahad", "Isnin", "Selasa", "Rabu",
                "Khamis", "Jumaat", "Sabtu"
        };

        int[] dailyCounts = new int[7];

        // Tarikh hari ini pada jam 12:00 tengah malam
        Calendar today = Calendar.getInstance();
        today.set(Calendar.HOUR_OF_DAY, 0);
        today.set(Calendar.MINUTE, 0);
        today.set(Calendar.SECOND, 0);
        today.set(Calendar.MILLISECOND, 0);

        // Tarikh mula: enam hari sebelum hari ini
        Calendar startDate = (Calendar) today.clone();
        startDate.add(Calendar.DAY_OF_YEAR, -6);

        // Kira permohonan dalam tempoh tujuh hari terkini
        for (DataSnapshot application : applicationList) {

            long timestamp = getSubmittedTime(application);

            // Abaikan rekod yang tiada tarikh
            if (timestamp <= 0) {
                continue;
            }

            // Tukar saat kepada milisaat jika perlu
            if (timestamp < 100000000000L) {
                timestamp = timestamp * 1000L;
            }

            Calendar applicationDate = Calendar.getInstance();
            applicationDate.setTimeInMillis(timestamp);

            // Abaikan masa, ambil tarikh sahaja
            applicationDate.set(Calendar.HOUR_OF_DAY, 0);
            applicationDate.set(Calendar.MINUTE, 0);
            applicationDate.set(Calendar.SECOND, 0);
            applicationDate.set(Calendar.MILLISECOND, 0);

            // Pastikan tarikh berada dalam tempoh 7 hari terkini
            if (applicationDate.before(startDate) ||
                    applicationDate.after(today)) {
                continue;
            }

            // Cari kedudukan hari dalam graf
            long difference = applicationDate.getTimeInMillis()
                    - startDate.getTimeInMillis();

            int index = (int) (difference / (24L * 60L * 60L * 1000L));

            if (index >= 0 && index < 7) {
                dailyCounts[index]++;
            }
        }

        // Dapatkan jumlah maksimum untuk skala batang graf
        int maxCount = 1;

        for (int count : dailyCounts) {
            if (count > maxCount) {
                maxCount = count;
            }
        }

        layoutWeeklyChart.setOrientation(LinearLayout.HORIZONTAL);
        layoutWeeklyChart.setGravity(Gravity.BOTTOM);

        // Paparkan tujuh hari mengikut turutan
        for (int i = 0; i < 7; i++) {

            Calendar currentDate = (Calendar) startDate.clone();
            currentDate.add(Calendar.DAY_OF_YEAR, i);

            int dayOfWeek = currentDate.get(Calendar.DAY_OF_WEEK);

            LinearLayout column = new LinearLayout(this);
            column.setOrientation(LinearLayout.VERTICAL);
            column.setGravity(Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);

            LinearLayout.LayoutParams columnParams =
                    new LinearLayout.LayoutParams(
                            0,
                            dpToPx(130),
                            1
                    );

            layoutWeeklyChart.addView(column, columnParams);

            // Jumlah permohonan
            TextView countText = new TextView(this);
            countText.setText(String.valueOf(dailyCounts[i]));
            countText.setTextSize(14);
            countText.setTextColor(Color.DKGRAY);
            countText.setGravity(Gravity.CENTER);

            column.addView(countText);

            // Batang graf
            View bar = new View(this);

            int barHeight;

            if (dailyCounts[i] == 0) {
                barHeight = dpToPx(5);
            } else {
                barHeight = dpToPx(
                        Math.max(8, (dailyCounts[i] * 70) / maxCount)
                );
            }

            LinearLayout.LayoutParams barParams =
                    new LinearLayout.LayoutParams(
                            dpToPx(18),
                            barHeight
                    );

            barParams.gravity = Gravity.CENTER_HORIZONTAL;
            barParams.topMargin = dpToPx(5);

            bar.setLayoutParams(barParams);
            bar.setBackgroundColor(Color.rgb(53, 107, 69));

            column.addView(bar);

            // Nama hari
            TextView dayText = new TextView(this);
            dayText.setText(dayNames[dayOfWeek - 1]);
            dayText.setTextSize(10);
            dayText.setTextColor(Color.DKGRAY);
            dayText.setGravity(Gravity.CENTER);
            dayText.setPadding(0, dpToPx(5), 0, 0);

            column.addView(dayText);
        }
    }


    private int dpToPx(int dp) {
        return (int) (dp * getResources().getDisplayMetrics().density);
    }
}
