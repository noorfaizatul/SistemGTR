
package com.example.sistemgtr.admin;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.ArrayAdapter;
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

import com.example.sistemgtr.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.HashMap;
import java.util.Map;

public class AdminEquipmentActivity extends AppCompatActivity {

    private static final String ADMIN_UID =
            "EwpHsIFeIEar3nKVamtgoN7xVp43";

    private DrawerLayout equipmentDrawer;
    private TableLayout tableEquipment;
    private TextView txtEquipmentLoading;

    private DatabaseReference equipmentRef;
    private DatabaseReference rootRef;

    private final String[] initialNames = {
            "BAKUL BUAIAN",
            "CANGKUL",
            "CANGKUL LONGKANG",
            "CHAIN SAW",
            "KARUNG SAMPAH PLASTIK",
            "LAIN-LAIN",
            "MESIN SANDANG",
            "PARANG",
            "PENCAKAR SAMPAH",
            "PONGKIS",
            "SISIH",
            "WHEEL BARROW"
    };

    private final int[] initialQuantities = {
            2, 2, 2, 2, 5, 10, 2, 2, 2, 2, 2, 2
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_equipment);

        if (FirebaseAuth.getInstance().getCurrentUser() == null ||
                !ADMIN_UID.equals(
                        FirebaseAuth.getInstance().getCurrentUser().getUid())) {

            Toast.makeText(this,
                    "Akses tidak dibenarkan",
                    Toast.LENGTH_SHORT).show();

            finish();
            return;
        }

        equipmentDrawer = findViewById(R.id.equipmentDrawer);
        tableEquipment = findViewById(R.id.tableEquipment);
        txtEquipmentLoading = findViewById(R.id.txtEquipmentLoading);

        equipmentRef = FirebaseDatabase.getInstance()
                .getReference("inventoryEquipment");

        rootRef = FirebaseDatabase.getInstance()
                .getReference();

        findViewById(R.id.btnAddEquipment)
                .setOnClickListener(v -> showEquipmentDialog(null));

        findViewById(R.id.btnEquipmentMenu)
                .setOnClickListener(v -> equipmentDrawer.open());

        setupSidebar();
        seedInitialEquipment();
    }

    // ==============================
    // SIDEBAR
    // ==============================

    private void setupSidebar() {

        findViewById(R.id.adminMenuDashboard).setOnClickListener(v -> {
            startActivity(new Intent(this, AdminDashboardActivity.class));
            finish();
        });

        findViewById(R.id.adminMenuApplications).setOnClickListener(v -> {
            startActivity(new Intent(this, AdminApplicationsActivity.class));
            finish();
        });

        findViewById(R.id.adminMenuInventoryMachinery).setOnClickListener(v -> {
            startActivity(new Intent(this, AdminMachineryActivity.class));
            finish();
        });

        findViewById(R.id.adminMenuInventoryEquipment).setOnClickListener(v ->
                equipmentDrawer.closeDrawers());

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

            FirebaseAuth.getInstance().signOut();

            Intent intent = new Intent(this, AdminLoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK |
                    Intent.FLAG_ACTIVITY_CLEAR_TASK);

            startActivity(intent);
            finish();
        });
    }

    // ==============================
    // DATA AWAL PERALATAN
    // ==============================

    private void seedInitialEquipment() {

        DatabaseReference seedRef =
                rootRef.child("systemConfig/initialEquipmentSeeded");

        seedRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {

                if (Boolean.TRUE.equals(snapshot.getValue(Boolean.class))) {
                    loadEquipment();
                    return;
                }

                equipmentRef.addListenerForSingleValueEvent(
                        new ValueEventListener() {
                            @Override
                            public void onDataChange(DataSnapshot equipmentSnapshot) {

                                if (equipmentSnapshot.exists()) {
                                    seedRef.setValue(true);
                                    loadEquipment();
                                    return;
                                }

                                Map<String, Object> updates = new HashMap<>();

                                for (int i = 0; i < initialNames.length; i++) {

                                    String key = String.format(
                                            "equipment_%03d", i + 1);

                                    Map<String, Object> item = new HashMap<>();
                                    item.put("name", initialNames[i]);
                                    item.put("quantity", initialQuantities[i]);
                                    item.put("status", "Sedia");

                                    updates.put(
                                            "inventoryEquipment/" + key, item);
                                }

                                updates.put(
                                        "systemConfig/initialEquipmentSeeded",
                                        true);

                                rootRef.updateChildren(updates)
                                        .addOnSuccessListener(unused -> loadEquipment())
                                        .addOnFailureListener(e ->
                                                Toast.makeText(
                                                        AdminEquipmentActivity.this,
                                                        "Gagal menyediakan inventori",
                                                        Toast.LENGTH_SHORT
                                                ).show());
                            }

                            @Override
                            public void onCancelled(DatabaseError error) {
                                Toast.makeText(
                                        AdminEquipmentActivity.this,
                                        error.getMessage(),
                                        Toast.LENGTH_SHORT
                                ).show();
                            }
                        });
            }

            @Override
            public void onCancelled(DatabaseError error) {
                Toast.makeText(
                        AdminEquipmentActivity.this,
                        error.getMessage(),
                        Toast.LENGTH_SHORT
                ).show();
            }
        });
    }

    // ==============================
    // PAPAR SENARAI PERALATAN
    // ==============================


    private void loadEquipment() {

        txtEquipmentLoading.setVisibility(View.VISIBLE);
        txtEquipmentLoading.setText("Memuatkan senarai peralatan...");

        equipmentRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {

                tableEquipment.removeViews(
                        1,
                        Math.max(0, tableEquipment.getChildCount() - 1)
                );

                txtEquipmentLoading.setVisibility(View.GONE);

                if (!snapshot.exists()) {
                    txtEquipmentLoading.setVisibility(View.VISIBLE);
                    txtEquipmentLoading.setText("Tiada rekod peralatan.");
                    return;
                }

                for (DataSnapshot item : snapshot.getChildren()) {

                    String id = item.getKey();
                    String name = item.child("name").getValue(String.class);
                    String status = item.child("status").getValue(String.class);
                    String catatan = item.child("catatan").getValue(String.class);

                    Long quantityValue =
                            item.child("quantity").getValue(Long.class);

                    final String itemId = id;
                    final String itemName = name == null ? "" : name;
                    final String itemStatus =
                            status == null ? "Sedia" : status;
                    final String itemCatatan =
                            catatan == null ? "" : catatan;
                    final int itemQuantity =
                            quantityValue == null ? 0 : quantityValue.intValue();

                    addTableRow(
                            itemId,
                            itemName,
                            itemQuantity,
                            itemCatatan,
                            itemStatus
                    );
                }
            }

            @Override
            public void onCancelled(DatabaseError error) {
                txtEquipmentLoading.setVisibility(View.VISIBLE);
                txtEquipmentLoading.setText("Gagal memuatkan data.");
            }
        });
    }


    // ==============================
    // BINA BARIS JADUAL
    // ==============================


    private void addTableRow(
            String id,
            String name,
            int quantity,
            String catatan,
            String status) {

        TableRow row = new TableRow(this);
        row.setBackgroundColor(Color.WHITE);
        row.setGravity(Gravity.CENTER_VERTICAL);

        TextView nameText = createCell(name, Gravity.START);
        nameText.setPadding(dp(8), dp(12), dp(8), dp(12));

        TextView quantityText = createCell(
                String.valueOf(quantity), Gravity.CENTER);

        TextView catatanText = createCell(
                catatan.isEmpty() ? "-" : catatan, Gravity.START);

        TextView statusText = createCell(status, Gravity.CENTER);
        statusText.setTextColor(
                "Sedia".equalsIgnoreCase(status)
                        ? Color.parseColor("#388E3C")
                        : Color.parseColor("#C62828")
        );

        LinearLayout actions = new LinearLayout(this);
        actions.setGravity(Gravity.CENTER);
        actions.setOrientation(LinearLayout.HORIZONTAL);

        // IKON EDIT DAN PADAM
        TextView editButton = createAction("✎", "#356B45");
        TextView deleteButton = createAction("🗑", "#C62828");

        editButton.setOnClickListener(v ->
                showEquipmentDialog(id));

        deleteButton.setOnClickListener(v ->
                confirmDelete(id, name));

        actions.addView(editButton,
                new LinearLayout.LayoutParams(dp(40), dp(40)));

        actions.addView(deleteButton,
                new LinearLayout.LayoutParams(dp(40), dp(40)));

        row.addView(nameText, new TableRow.LayoutParams(
                dp(130), TableRow.LayoutParams.WRAP_CONTENT));

        row.addView(quantityText, new TableRow.LayoutParams(
                dp(65), TableRow.LayoutParams.WRAP_CONTENT));

        row.addView(catatanText, new TableRow.LayoutParams(
                dp(200), TableRow.LayoutParams.WRAP_CONTENT));

        row.addView(statusText, new TableRow.LayoutParams(
                dp(100), TableRow.LayoutParams.WRAP_CONTENT));

        row.addView(actions, new TableRow.LayoutParams(
                dp(100), TableRow.LayoutParams.WRAP_CONTENT));

        tableEquipment.addView(row);

        View divider = new View(this);
        divider.setBackgroundColor(Color.LTGRAY);

        TableLayout.LayoutParams dividerParams =
                new TableLayout.LayoutParams(
                        TableLayout.LayoutParams.MATCH_PARENT, dp(1));

        tableEquipment.addView(divider, dividerParams);
    }


    // ==============================
    // FUNGSI IKON
    // ==============================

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

    private TextView createCell(String value, int gravity) {

        TextView text = new TextView(this);
        text.setText(value);
        text.setTextSize(14);
        text.setTextColor(Color.BLACK);
        text.setGravity(gravity);
        text.setPadding(dp(4), dp(12), dp(4), dp(12));

        return text;
    }

    // ==============================
    // TAMBAH DAN EDIT PERALATAN
    // ==============================


    private void showEquipmentDialog(String id) {

        boolean isEdit = id != null;

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(dp(20), dp(8), dp(20), dp(8));

        EditText nameInput = new EditText(this);
        nameInput.setHint("Nama peralatan");
        layout.addView(nameInput);

        EditText quantityInput = new EditText(this);
        quantityInput.setHint("Bilangan");
        quantityInput.setInputType(
                android.text.InputType.TYPE_CLASS_NUMBER);
        layout.addView(quantityInput);

        EditText catatanInput = new EditText(this);
        catatanInput.setHint("Catatan / Kegunaan peralatan");
        catatanInput.setMinLines(2);
        catatanInput.setMaxLines(4);
        catatanInput.setGravity(Gravity.TOP | Gravity.START);
        layout.addView(catatanInput);

        Spinner statusSpinner = new Spinner(this);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_dropdown_item,
                new String[]{"Sedia", "Tidak Sedia"}
        );

        statusSpinner.setAdapter(adapter);
        layout.addView(statusSpinner);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(isEdit ? "Edit Peralatan" : "Tambah Peralatan")
                .setView(layout)
                .setNegativeButton("Batal", null)
                .setPositiveButton(isEdit ? "Simpan" : "Tambah", null)
                .create();

        if (isEdit) {

            equipmentRef.child(id)
                    .addListenerForSingleValueEvent(
                            new ValueEventListener() {
                                @Override
                                public void onDataChange(DataSnapshot snapshot) {

                                    nameInput.setText(
                                            snapshot.child("name")
                                                    .getValue(String.class));

                                    Long quantity = snapshot.child("quantity")
                                            .getValue(Long.class);

                                    quantityInput.setText(
                                            quantity == null
                                                    ? "0"
                                                    : String.valueOf(quantity));

                                    catatanInput.setText(
                                            snapshot.child("catatan")
                                                    .getValue(String.class));

                                    String status = snapshot.child("status")
                                            .getValue(String.class);

                                    statusSpinner.setSelection(
                                            "Tidak Sedia".equals(status) ? 1 : 0);
                                }

                                @Override
                                public void onCancelled(DatabaseError error) {
                                    Toast.makeText(
                                            AdminEquipmentActivity.this,
                                            "Gagal mendapatkan rekod",
                                            Toast.LENGTH_SHORT
                                    ).show();
                                }
                            });
        }

        dialog.setOnShowListener(d -> {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                    .setOnClickListener(v -> {

                        String name = nameInput.getText()
                                .toString().trim();

                        String quantityText = quantityInput.getText()
                                .toString().trim();

                        String catatan = catatanInput.getText()
                                .toString().trim();

                        if (name.isEmpty() || quantityText.isEmpty()) {
                            Toast.makeText(this,
                                    "Sila lengkapkan nama dan bilangan",
                                    Toast.LENGTH_SHORT).show();
                            return;
                        }

                        int quantity;

                        try {
                            quantity = Integer.parseInt(quantityText);

                            if (quantity < 0) {
                                Toast.makeText(this,
                                        "Bilangan tidak boleh negatif",
                                        Toast.LENGTH_SHORT).show();
                                return;
                            }

                        } catch (NumberFormatException e) {
                            Toast.makeText(this,
                                    "Bilangan tidak sah",
                                    Toast.LENGTH_SHORT).show();
                            return;
                        }

                        String status = statusSpinner.getSelectedItem()
                                .toString();

                        Map<String, Object> data = new HashMap<>();
                        data.put("name", name);
                        data.put("quantity", quantity);
                        data.put("catatan", catatan);
                        data.put("status", status);

                        DatabaseReference target = isEdit
                                ? equipmentRef.child(id)
                                : equipmentRef.push();

                        target.updateChildren(data)
                                .addOnSuccessListener(unused -> {
                                    Toast.makeText(this,
                                            isEdit
                                                    ? "Peralatan berjaya dikemaskini"
                                                    : "Peralatan berjaya ditambah",
                                            Toast.LENGTH_SHORT).show();
                                    dialog.dismiss();
                                    loadEquipment();
                                })
                                .addOnFailureListener(e ->
                                        Toast.makeText(this,
                                                "Gagal menyimpan: " + e.getMessage(),
                                                Toast.LENGTH_SHORT).show());
                    });
        });

        dialog.show();
    }


    // ==============================
    // PADAM PERALATAN
    // ==============================

    private void confirmDelete(String id, String name) {

        new AlertDialog.Builder(this)
                .setTitle("Padam Peralatan")
                .setMessage("Adakah anda pasti mahu memadam " + name + "?")
                .setNegativeButton("Batal", null)
                .setPositiveButton("Padam", (dialog, which) -> {

                    equipmentRef.child(id).removeValue()
                            .addOnSuccessListener(unused -> {
                                Toast.makeText(this,
                                        "Peralatan berjaya dipadam",
                                        Toast.LENGTH_SHORT).show();
                                loadEquipment();
                            })
                            .addOnFailureListener(e ->
                                    Toast.makeText(this,
                                            "Gagal memadam peralatan",
                                            Toast.LENGTH_SHORT).show());
                })
                .show();
    }

    // ==============================
    // DP
    // ==============================

    private int dp(int value) {
        return (int) (value * getResources()
                .getDisplayMetrics().density);
    }
}
