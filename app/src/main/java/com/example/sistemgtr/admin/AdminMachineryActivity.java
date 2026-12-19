
package com.example.sistemgtr.admin;

import android.os.Bundle;
import android.content.Intent;
import android.graphics.Color;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TableLayout;
import android.widget.TableRow;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.core.view.GravityCompat;

import com.example.sistemgtr.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.HashMap;
import java.util.Map;

public class AdminMachineryActivity extends AppCompatActivity {

    private static final String ADMIN_UID =
            "EwpHsIFeIEar3nKVamtgoN7xVp43";

    private DrawerLayout machineryDrawer;
    private TableLayout tableMachinery;
    private TextView txtMachineryLoading;

    private DatabaseReference machineryRef;
    private DatabaseReference rootRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_machinery);

        if (FirebaseAuth.getInstance().getCurrentUser() == null ||
                !ADMIN_UID.equals(
                        FirebaseAuth.getInstance().getCurrentUser().getUid())) {

            Toast.makeText(this,
                    "Akses admin tidak dibenarkan",
                    Toast.LENGTH_SHORT).show();

            finish();
            return;
        }

        machineryDrawer = findViewById(R.id.machineryDrawer);
        tableMachinery = findViewById(R.id.tableMachinery);
        txtMachineryLoading = findViewById(R.id.txtMachineryLoading);

        rootRef = FirebaseDatabase.getInstance().getReference();
        machineryRef = rootRef.child("inventoryMachinery");

        findViewById(R.id.btnMachineryMenu).setOnClickListener(v ->
                machineryDrawer.openDrawer(GravityCompat.START));

        findViewById(R.id.btnAddMachinery).setOnClickListener(v ->
                showMachineryDialog(null, null, 1, "", "Aktif", "Sedia"));

        setupSidebar();
        seedInitialMachinery();
    }

    // ==============================
    // DATA AWAL JENTERA
    // ==============================

    private void seedInitialMachinery() {

        rootRef.child("systemConfig")
                .child("initialMachinerySeeded")
                .get()
                .addOnSuccessListener(markerSnapshot -> {

                    if (markerSnapshot.exists() &&
                            Boolean.TRUE.equals(markerSnapshot.getValue(Boolean.class))) {
                        loadMachinery();
                        return;
                    }

                    machineryRef.get().addOnSuccessListener(snapshot -> {

                        // Jika sudah ada data, jangan masukkan semula.
                        if (snapshot.exists()) {
                            rootRef.child("systemConfig")
                                    .child("initialMachinerySeeded")
                                    .setValue(true);

                            loadMachinery();
                            return;
                        }

                        String[] names = {
                                "ARM ROLL - MAF 2533",
                                "ARM ROLL - MU 9562",
                                "ARM ROLL - WJY 1776",
                                "ARM ROLL - WJY 1778",
                                "JCB - MAF 6261",
                                "JCB - WJY 7237",
                                "SKY LIFT",
                                "TIPPER - WKG 2324",
                                "TRAKTOR - MAF 8057",
                                "TRAKTOR - MT 9354"
                        };

                        Map<String, Object> updates = new HashMap<>();

                        for (int i = 0; i < names.length; i++) {

                            Map<String, Object> item = new HashMap<>();
                            item.put("name", names[i]);
                            item.put("quantity", 1);
                            item.put("status", "Sedia");

                            String key = String.format(
                                    java.util.Locale.US,
                                    "machinery_%03d", i + 1);

                            updates.put("inventoryMachinery/" + key, item);
                        }

                        updates.put(
                                "systemConfig/initialMachinerySeeded", true);

                        rootRef.updateChildren(updates)
                                .addOnSuccessListener(unused -> loadMachinery())
                                .addOnFailureListener(e ->
                                        showError("Gagal menyediakan data jentera"));
                    });
                })
                .addOnFailureListener(e ->
                        showError("Gagal menyemak data Firebase"));
    }

    // ==============================
    // PAPAR SENARAI JENTERA
    // ==============================

    private void loadMachinery() {

        txtMachineryLoading.setVisibility(View.VISIBLE);
        txtMachineryLoading.setText("Memuatkan inventori...");

        machineryRef.get().addOnSuccessListener(snapshot -> {

            tableMachinery.removeViews(
                    1, Math.max(0, tableMachinery.getChildCount() - 1));

            if (!snapshot.exists()) {
                txtMachineryLoading.setText("Tiada rekod jentera.");
                return;
            }

            for (DataSnapshot item : snapshot.getChildren()) {

                String key = item.getKey();
                String name = item.child("name").getValue(String.class);

                Long quantityValue =
                        item.child("quantity").getValue(Long.class);

                String status =
                        item.child("status").getValue(String.class);

                String kegunaan = item.child("kegunaan").getValue(String.class);

                String generalStatus = item.child("generalStatus").getValue(String.class);

                if (name == null) name = "-";
                if (quantityValue == null) quantityValue = 0L;
                if (status == null) status = "Sedia";
                if (kegunaan == null) kegunaan = "";
                if (generalStatus == null) generalStatus = "Aktif";

                addMachineryRow(
                        key, name, quantityValue.intValue(), kegunaan, generalStatus, status);
            }

            txtMachineryLoading.setVisibility(View.GONE);

        }).addOnFailureListener(e -> {
            txtMachineryLoading.setText("Gagal memuatkan inventori.");
            showError("Sila semak sambungan Firebase");
        });
    }


    private void addMachineryRow(
            String key,
            String name,
            int quantity,
            String kegunaan,
            String generalStatus,
            String status) {

        TableRow row = new TableRow(this);
        row.setBackgroundColor(Color.WHITE);
        row.setGravity(Gravity.CENTER_VERTICAL);

        // Nama jentera
        TextView nameText = createCell(name, Gravity.START);
        nameText.setTextSize(14);
        nameText.setMaxWidth(dp(125));

        // Bilangan
        TextView quantityText =
                createCell(String.valueOf(quantity), Gravity.CENTER);
        quantityText.setTextSize(14);
        quantityText.setLayoutParams(
                new TableRow.LayoutParams(dp(55), dp(48)));

        // Kegunaan
        TextView useText = createCell(kegunaan, Gravity.START);
        useText.setTextSize(14);
        useText.setMaxWidth(dp(180));

        // Status Umum
        TextView generalStatusText =
                createCell(generalStatus, Gravity.CENTER);
        generalStatusText.setTextSize(14);
        generalStatusText.setMaxWidth(dp(90));

        if ("Aktif".equalsIgnoreCase(generalStatus)) {
            generalStatusText.setTextColor(Color.rgb(35, 130, 65));
        } else if ("Terhad".equalsIgnoreCase(generalStatus)) {
            generalStatusText.setTextColor(Color.rgb(230, 150, 20));
        } else {
            generalStatusText.setTextColor(Color.rgb(100, 100, 100));
        }

        // Status Ketersediaan
        TextView statusText = createCell(status, Gravity.CENTER);
        statusText.setTextSize(14);
        statusText.setMaxWidth(dp(100));

        if ("Sedia".equalsIgnoreCase(status)) {
            statusText.setTextColor(Color.rgb(35, 130, 65));
        } else {
            statusText.setTextColor(Color.RED);
        }

        // Butang tindakan
        LinearLayout actions = new LinearLayout(this);
        actions.setGravity(Gravity.CENTER);
        actions.setOrientation(LinearLayout.HORIZONTAL);

        TextView editButton = createAction("✎", "#356B45");
        TextView deleteButton = createAction("🗑", "#C62828");

        editButton.setOnClickListener(v ->
                showMachineryDialog(
                        key, name, quantity,
                        kegunaan, generalStatus, status));

        deleteButton.setOnClickListener(v ->
                confirmDelete(key, name));

        actions.addView(editButton,
                new LinearLayout.LayoutParams(dp(30), dp(40)));

        actions.addView(deleteButton,
                new LinearLayout.LayoutParams(dp(30), dp(40)));

        // Masukkan mengikut susunan lajur XML
        row.addView(nameText);
        row.addView(quantityText);
        row.addView(useText);
        row.addView(generalStatusText);
        row.addView(statusText);
        row.addView(actions);

        tableMachinery.addView(row);

        View divider = new View(this);
        divider.setBackgroundColor(Color.LTGRAY);

        TableLayout.LayoutParams dividerParams =
                new TableLayout.LayoutParams(
                        TableLayout.LayoutParams.MATCH_PARENT, dp(1));

        tableMachinery.addView(divider, dividerParams);
    }


    private TextView createCell(String text, int gravity) {

        TextView cell = new TextView(this);
        cell.setText(text);
        cell.setTextColor(Color.DKGRAY);
        cell.setTextSize(11);
        cell.setGravity(gravity | Gravity.CENTER_VERTICAL);
        cell.setPadding(dp(4), dp(8), dp(4), dp(8));

        return cell;
    }

    private TextView createAction(String symbol, String color) {

        TextView button = new TextView(this);
        button.setText(symbol);
        button.setTextSize(17);
        button.setTextColor(Color.parseColor(color));
        button.setGravity(Gravity.CENTER);
        button.setClickable(true);
        button.setFocusable(true);

        return button;
    }

    // ==============================
    // TAMBAH DAN EDIT JENTERA
    // ==============================

    private void showMachineryDialog(
            String key,
            String oldName,
            int oldQuantity,
            String oldUse,
            String oldGeneralStatus,
            String oldAvailability) {

        boolean isEdit = key != null;

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(dp(20), dp(8), dp(20), dp(4));

        EditText nameInput = new EditText(this);
        nameInput.setHint("Jenis jentera");
        nameInput.setSingleLine(true);
        if (oldName != null) nameInput.setText(oldName);

        EditText quantityInput = new EditText(this);
        quantityInput.setHint("Bilangan");
        quantityInput.setInputType(InputType.TYPE_CLASS_NUMBER);
        quantityInput.setSingleLine(true);
        quantityInput.setText(String.valueOf(oldQuantity));

        EditText useInput = new EditText(this);
        useInput.setHint("Kegunaan jentera");
        useInput.setMinLines(2);
        useInput.setGravity(Gravity.TOP);
        if (oldUse != null) useInput.setText(oldUse);

        TextView generalLabel = new TextView(this);
        generalLabel.setText("Status Umum");
        generalLabel.setTextColor(Color.DKGRAY);
        generalLabel.setPadding(0, dp(12), 0, dp(4));

        Spinner generalSpinner = new Spinner(this);

        String[] generalStatuses = {
                "Aktif", "Terhad", "Bergilir"
        };

        ArrayAdapter<String> generalAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_dropdown_item,
                generalStatuses
        );

        generalSpinner.setAdapter(generalAdapter);

        int generalPosition = 0;
        for (int i = 0; i < generalStatuses.length; i++) {
            if (generalStatuses[i].equalsIgnoreCase(oldGeneralStatus)) {
                generalPosition = i;
                break;
            }
        }
        generalSpinner.setSelection(generalPosition);

        TextView availabilityLabel = new TextView(this);
        availabilityLabel.setText("Status Ketersediaan");
        availabilityLabel.setTextColor(Color.DKGRAY);
        availabilityLabel.setPadding(0, dp(12), 0, dp(4));

        Spinner availabilitySpinner = new Spinner(this);

        String[] availabilityStatuses = {
                "Sedia", "Tidak Sedia"
        };

        ArrayAdapter<String> availabilityAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_dropdown_item,
                availabilityStatuses
        );

        availabilitySpinner.setAdapter(availabilityAdapter);

        if ("Tidak Sedia".equalsIgnoreCase(oldAvailability)) {
            availabilitySpinner.setSelection(1);
        }

        layout.addView(nameInput);
        layout.addView(quantityInput);
        layout.addView(useInput);
        layout.addView(generalLabel);
        layout.addView(generalSpinner);
        layout.addView(availabilityLabel);
        layout.addView(availabilitySpinner);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(isEdit ? "Kemaskini Jentera" : "Tambah Jentera")
                .setView(layout)
                .setNegativeButton("Batal", null)
                .setPositiveButton(isEdit ? "Simpan" : "Tambah", null)
                .create();

        dialog.setOnShowListener(unused ->
                dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                        .setOnClickListener(v -> {

                            String name = nameInput.getText().toString().trim();
                            String quantityString = quantityInput.getText().toString().trim();
                            String kegunaan = useInput.getText().toString().trim();

                            if (name.isEmpty() || quantityString.isEmpty()
                                    || kegunaan.isEmpty()) {

                                Toast.makeText(this,
                                        "Sila lengkapkan semua maklumat",
                                        Toast.LENGTH_SHORT).show();
                                return;
                            }

                            int quantity;

                            try {
                                quantity = Integer.parseInt(quantityString);
                            } catch (NumberFormatException e) {
                                quantity = -1;
                            }

                            if (quantity < 0) {
                                Toast.makeText(this,
                                        "Bilangan tidak sah",
                                        Toast.LENGTH_SHORT).show();
                                return;
                            }

                            String generalStatus =
                                    generalSpinner.getSelectedItem().toString();

                            String availability =
                                    availabilitySpinner.getSelectedItem().toString();

                            saveMachinery(
                                    key, name, quantity,
                                    kegunaan, generalStatus, availability
                            );

                            dialog.dismiss();
                        }));

        dialog.show();
    }

    private void saveMachinery(
            String key,
            String name,
            int quantity,
            String kegunaan,
            String generalStatus,
            String availability) {

        Map<String, Object> data = new HashMap<>();

        data.put("name", name);
        data.put("quantity", quantity);
        data.put("kegunaan", kegunaan);
        data.put("generalStatus", generalStatus);

        // Kekalkan nama status lama untuk fungsi inventori sedia ada.
        data.put("status", availability);

        if (key == null) {

            String newKey = machineryRef.push().getKey();

            if (newKey == null) {
                showError("Gagal mencipta rekod");
                return;
            }

            machineryRef.child(newKey).setValue(data)
                    .addOnSuccessListener(unused -> {
                        Toast.makeText(this,
                                "Jentera berjaya ditambah",
                                Toast.LENGTH_SHORT).show();
                        loadMachinery();
                    })
                    .addOnFailureListener(e ->
                            showError("Gagal menambah jentera"));

        } else {

            machineryRef.child(key).updateChildren(data)
                    .addOnSuccessListener(unused -> {
                        Toast.makeText(this,
                                "Maklumat jentera dikemaskini",
                                Toast.LENGTH_SHORT).show();
                        loadMachinery();
                    })
                    .addOnFailureListener(e ->
                            showError("Gagal mengemaskini jentera"));
        }
    }

    // ==============================
    // DELETE JENTERA
    // ==============================

    private void confirmDelete(String key, String name) {

        new AlertDialog.Builder(this)
                .setTitle("Padam Jentera")
                .setMessage("Adakah anda pasti mahu memadam " + name + "?")
                .setNegativeButton("Batal", null)
                .setPositiveButton("Padam", (dialog, which) -> {

                    machineryRef.child(key).removeValue()
                            .addOnSuccessListener(unused -> {
                                Toast.makeText(this,
                                        "Jentera berjaya dipadam",
                                        Toast.LENGTH_SHORT).show();
                                loadMachinery();
                            })
                            .addOnFailureListener(e ->
                                    showError("Gagal memadam jentera"));
                })
                .show();
    }

    // ==============================
    // SIDEBAR ADMIN
    // ==============================

    private void setupSidebar() {

        findViewById(R.id.adminMenuDashboard).setOnClickListener(v -> {
            startActivity(new Intent(
                    this, AdminDashboardActivity.class));
            finish();
        });

        findViewById(R.id.adminMenuApplications).setOnClickListener(v -> {
            startActivity(new Intent(
                    this, AdminApplicationsActivity.class));
            finish();
        });

        findViewById(R.id.adminMenuInventoryMachinery).setOnClickListener(v ->
                machineryDrawer.closeDrawer(GravityCompat.START));

        findViewById(R.id.adminMenuInventoryEquipment).setOnClickListener(v -> {

            Intent intent = new Intent(
                    AdminMachineryActivity.this,
                    AdminEquipmentActivity.class
            );

            startActivity(intent);
            finish();
        });

        // Laporan Gotong-Royong
        findViewById(R.id.adminMenuReports).setOnClickListener(v -> {
            startActivity(new Intent(this, AdminReportsActivity.class));
            finish();
        });

        // Profil Admin
        findViewById(R.id.adminMenuProfile).setOnClickListener(v -> {
            startActivity(new Intent(this, AdminProfileActivity.class));
            finish();
        });

        findViewById(R.id.adminMenuLogout).setOnClickListener(v -> {

            new AlertDialog.Builder(this)
                    .setTitle("Log Keluar")
                    .setMessage("Adakah anda pasti mahu log keluar?")
                    .setNegativeButton("Batal", null)
                    .setPositiveButton("Ya", (dialog, which) -> {
                        FirebaseAuth.getInstance().signOut();

                        Intent intent = new Intent(this,
                                com.example.sistemgtr.admin.AdminLoginActivity.class);

                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK |
                                Intent.FLAG_ACTIVITY_CLEAR_TASK);

                        startActivity(intent);
                        finish();
                    })
                    .show();
        });
    }

    private int dp(int value) {
        return (int) (value *
                getResources().getDisplayMetrics().density);
    }

    private void showError(String message) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }
}
