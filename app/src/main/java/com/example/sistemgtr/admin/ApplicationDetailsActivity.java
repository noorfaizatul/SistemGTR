package com.example.sistemgtr.admin;

import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import android.app.AlertDialog;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.text.InputType;

import java.util.HashMap;
import java.util.Map;

import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;

import android.widget.CheckBox;
import android.widget.ScrollView;
import android.view.Gravity;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;

import android.content.Context;
import android.print.PrintAttributes;
import android.print.PrintManager;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.text.Html;

import com.example.sistemgtr.utils.EmailJSHelper;
import org.json.JSONObject;

import com.example.sistemgtr.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.database.MutableData;
import com.google.firebase.database.Transaction;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class ApplicationDetailsActivity extends AppCompatActivity {

    private static final String ADMIN_UID =
            "EwpHsIFeIEar3nKVamtgoN7xVp43";

    private DatabaseReference applicationRef;
    private ValueEventListener applicationListener;

    private String currentStatus = "Baru";
    private String currentAdminNote = "";
    private String currentMachinery = "";
    private String currentEquipment = "";
    private String currentReferenceNumber = "";
    private String currentSubmissionDate = "-";

    private Map<String, Integer> currentMachineryItems = new LinkedHashMap<>();
    private Map<String, Integer> currentEquipmentItems = new LinkedHashMap<>();
    private boolean currentInventoryDeducted = false;
    private String currentApplicationStatus = "";

    private TextView txtReference, txtCategory, txtName;
    private TextView txtPosition, txtPhone, txtEmail;
    private TextView txtArea, txtAhliMajlis, txtNotes;
    private TextView txtWorkTypes, txtLocation, txtMeetingPlace;
    private TextView txtDate, txtStartTime, txtEndTime;
    private TextView txtParticipants, txtAttachment;
    private TextView txtStatus, txtUpdatedAt;
    private TextView txtAdminNote, txtMachinery, txtEquipment;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_application_details);

        if (FirebaseAuth.getInstance().getCurrentUser() == null ||
                !ADMIN_UID.equals(
                        FirebaseAuth.getInstance().getCurrentUser().getUid())) {
            Toast.makeText(this,
                    "Akses tidak dibenarkan",
                    Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        initializeViews();

        TextView btnBack = findViewById(R.id.btnDetailsBack);
        btnBack.setOnClickListener(v -> finish());

        String applicationId =
                getIntent().getStringExtra("applicationId");

        if (applicationId == null || applicationId.isEmpty()) {
            Toast.makeText(this,
                    "ID permohonan tidak dijumpai",
                    Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        applicationRef = FirebaseDatabase.getInstance()
                .getReference("applications")
                .child(applicationId);

        loadApplicationDetails();

        findViewById(R.id.btnUpdateApplication).setOnClickListener(v -> {
            showUpdateDialog();
        });

        findViewById(R.id.btnPrintApplication).setOnClickListener(v -> {
            printApplicationForm();
        });
    }

    private void initializeViews() {

        txtReference = findViewById(R.id.txtDetailsReference);
        txtCategory = findViewById(R.id.txtDetailsCategory);
        txtName = findViewById(R.id.txtDetailsName);
        txtPosition = findViewById(R.id.txtDetailsPosition);
        txtPhone = findViewById(R.id.txtDetailsPhone);
        txtEmail = findViewById(R.id.txtDetailsEmail);
        txtArea = findViewById(R.id.txtDetailsArea);
        txtAhliMajlis = findViewById(R.id.txtDetailsAhliMajlis);
        txtNotes = findViewById(R.id.txtDetailsNotes);
        txtWorkTypes = findViewById(R.id.txtDetailsWorkTypes);
        txtLocation = findViewById(R.id.txtDetailsLocation);
        txtMeetingPlace = findViewById(R.id.txtDetailsMeetingPlace);
        txtDate = findViewById(R.id.txtDetailsDate);
        txtStartTime = findViewById(R.id.txtDetailsStartTime);
        txtEndTime = findViewById(R.id.txtDetailsEndTime);
        txtParticipants = findViewById(R.id.txtDetailsParticipants);
        txtAttachment = findViewById(R.id.txtDetailsAttachment);
        txtStatus = findViewById(R.id.txtDetailsStatus);
        txtUpdatedAt = findViewById(R.id.txtDetailsUpdatedAt);
        txtAdminNote = findViewById(R.id.txtDetailsAdminNote);
        txtMachinery = findViewById(R.id.txtDetailsMachinery);
        txtEquipment = findViewById(R.id.txtDetailsEquipment);
    }

    private void loadApplicationDetails() {

        applicationListener = new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {

                if (!snapshot.exists()) {
                    Toast.makeText(ApplicationDetailsActivity.this,
                            "Permohonan tidak dijumpai",
                            Toast.LENGTH_SHORT).show();
                    finish();
                    return;
                }

                txtReference.setText("No. Rujukan: " +
                        readText(snapshot, "referenceNumber"));

                txtCategory.setText("Kategori Pemohon: " +
                        readText(snapshot, "applicantCategory"));

                txtName.setText("Nama Pemohon: " +
                        readText(snapshot, "applicantName"));

                txtPosition.setText("Jawatan: " +
                        readText(snapshot, "position"));

                txtPhone.setText("No. Telefon: " +
                        readText(snapshot, "phoneNumber"));

                txtEmail.setText("E-mel: " +
                        readText(snapshot, "email"));

                txtArea.setText("Kawasan: " +
                        readText(snapshot, "area"));

                String category =
                        readText(snapshot, "applicantCategory");

                if ("Orang Awam".equalsIgnoreCase(category)) {
                    txtAhliMajlis.setVisibility(TextView.VISIBLE);
                    txtAhliMajlis.setText("Ahli Majlis: " +
                            readText(snapshot, "ahliMajlis"));
                } else {
                    txtAhliMajlis.setVisibility(TextView.GONE);
                }

                txtNotes.setText("Catatan: " +
                        readText(snapshot, "notes"));

                txtWorkTypes.setText("Jenis Kerja: " +
                        readWorkTypes(snapshot));

                txtLocation.setText("Lokasi Aktiviti: " +
                        readText(snapshot, "activityLocation"));

                txtMeetingPlace.setText("Tempat Berkumpul: " +
                        readText(snapshot, "meetingPlace"));

                txtDate.setText("Tarikh: " +
                        readText(snapshot, "activityDate"));

                txtStartTime.setText("Masa Mula: " +
                        readText(snapshot, "startTime"));

                txtEndTime.setText("Masa Tamat: " +
                        readText(snapshot, "endTime"));

                txtParticipants.setText("Bilangan Peserta: " +
                        readText(snapshot, "participantCount"));

                txtAttachment.setText("Lampiran: " +
                        readText(snapshot, "attachments"));

                currentStatus = readText(snapshot, "status");
                currentAdminNote = readText(snapshot, "adminNote");
                currentMachinery = readText(snapshot, "assignedMachinery");
                currentEquipment = readText(snapshot, "assignedEquipment");
                currentReferenceNumber = readText(snapshot, "referenceNumber");
                currentMachineryItems = readAssignedItems(
                        snapshot.child("assignedMachineryItems"));

                currentEquipmentItems = readAssignedItems(
                        snapshot.child("assignedEquipmentItems"));

                currentInventoryDeducted =
                        Boolean.TRUE.equals(
                                snapshot.child("inventoryDeducted").getValue(Boolean.class)
                        );
                currentApplicationStatus =
                        snapshot.child("status").getValue(String.class);

                String displayStatus = currentStatus.equals("Selesai")
                        ? "Diluluskan" : currentStatus;

                txtStatus.setText(displayStatus);

                int statusColor;

                switch (currentStatus) {
                    case "Baru":
                        statusColor = Color.parseColor("#1976D2");
                        break;

                    case "Dalam Proses":
                        statusColor = Color.parseColor("#D99A18");
                        break;

                    case "Selesai":
                    case "Diluluskan":
                        statusColor = Color.parseColor("#25834A");
                        break;

                    case "Batal":
                        statusColor = Color.parseColor("#C62828");
                        break;

                    default:
                        statusColor = Color.GRAY;
                }

                txtStatus.setTextColor(statusColor);

                txtUpdatedAt.setText("Kemaskini Terakhir: " +
                        formatTimestamp(snapshot.child("updatedAt")));

                currentSubmissionDate =
                        formatTimestamp(snapshot.child("submittedAt"));

                txtAdminNote.setText("Catatan Admin: " +
                        readText(snapshot, "adminNote"));

                txtMachinery.setText("Jentera Ditetapkan: " +
                        readText(snapshot, "assignedMachinery"));

                txtEquipment.setText("Peralatan Ditetapkan: " +
                        readText(snapshot, "assignedEquipment"));
            }

            @Override
            public void onCancelled(DatabaseError error) {
                Toast.makeText(ApplicationDetailsActivity.this,
                        "Gagal membaca maklumat: " + error.getMessage(),
                        Toast.LENGTH_LONG).show();
            }
        };

        applicationRef.addValueEventListener(applicationListener);
    }

    private String readText(DataSnapshot snapshot, String key) {

        String value = snapshot.child(key).getValue(String.class);

        if (value == null || value.trim().isEmpty()) {
            return "-";
        }

        return value;
    }

    private Map<String, Integer> readAssignedItems(DataSnapshot snapshot) {

        Map<String, Integer> items = new LinkedHashMap<>();

        for (DataSnapshot item : snapshot.getChildren()) {

            Integer quantity = item.getValue(Integer.class);

            if (quantity == null) {
                Long value = item.getValue(Long.class);

                if (value != null) {
                    quantity = value.intValue();
                }
            }

            if (quantity != null && quantity > 0) {
                items.put(item.getKey(), quantity);
            }
        }

        return items;
    }

    private void adjustInventoryStock(
            String inventoryPath,
            String itemId,
            int difference,
            Runnable onSuccess,
            java.util.function.Consumer<String> onError) {

        if (difference == 0) {
            onSuccess.run();
            return;
        }

        DatabaseReference itemRef =
                FirebaseDatabase.getInstance()
                        .getReference(inventoryPath)
                        .child(itemId);

        final String[] abortReason = {
                "Transaksi dibatalkan oleh Firebase."
        };

        itemRef.get()
                .addOnSuccessListener(initialSnapshot -> {

                    if (!initialSnapshot.exists()) {
                        onError.accept("Rekod item tidak dijumpai: " + itemId);
                        return;
                    }

                    itemRef.runTransaction(new Transaction.Handler() {

                        @Override
                        public Transaction.Result doTransaction(MutableData data) {

                            if (data.getValue() == null) {
                                data.setValue(initialSnapshot.getValue());
                            }

                            Object quantityValue =
                                    data.child("quantity").getValue();

                            if (!(quantityValue instanceof Number)) {
                                abortReason[0] =
                                        "Kuantiti stok tidak sah untuk " + itemId;
                                return Transaction.abort();
                            }

                            long currentQuantity =
                                    ((Number) quantityValue).longValue();

                            String status =
                                    data.child("status").getValue(String.class);

                            if (difference < 0 &&
                                    !"Sedia".equalsIgnoreCase(status)) {

                                abortReason[0] =
                                        "Status item bukan Sedia. Status sekarang: "
                                                + status;
                                return Transaction.abort();
                            }

                            long newQuantity = currentQuantity + difference;

                            if (newQuantity < 0) {
                                abortReason[0] =
                                        "Stok tidak mencukupi. Baki: "
                                                + currentQuantity;
                                return Transaction.abort();
                            }

                            data.child("quantity").setValue(newQuantity);

                            data.child("status").setValue(
                                    newQuantity > 0 ? "Sedia" : "Tidak Sedia"
                            );

                            return Transaction.success(data);
                        }

                        @Override
                        public void onComplete(
                                DatabaseError error,
                                boolean committed,
                                DataSnapshot snapshot) {

                            if (error != null) {

                                onError.accept(
                                        "Ralat Firebase: " + error.getMessage()
                                );

                            } else if (!committed) {

                                onError.accept(
                                        "Transaksi dibatalkan: " + abortReason[0]
                                );

                            } else {

                                onSuccess.run();
                            }
                        }
                    });
                })
                .addOnFailureListener(error ->
                        onError.accept(
                                "Gagal membaca item " + itemId + ": "
                                        + error.getMessage()
                        )
                );
    }

    private Map<String, Integer> calculateStockChanges(
            Map<String, Integer> oldItems,
            Map<String, Integer> newItems) {

        Map<String, Integer> changes = new LinkedHashMap<>();

        // Kumpulkan semua ID inventori
        List<String> allIds = new ArrayList<>();

        for (String id : oldItems.keySet()) {
            if (!allIds.contains(id)) {
                allIds.add(id);
            }
        }

        for (String id : newItems.keySet()) {
            if (!allIds.contains(id)) {
                allIds.add(id);
            }
        }

        for (String id : allIds) {

            int oldQuantity = oldItems.containsKey(id)
                    ? oldItems.get(id) : 0;

            int newQuantity = newItems.containsKey(id)
                    ? newItems.get(id) : 0;

            int difference = oldQuantity - newQuantity;

            if (difference != 0) {
                changes.put(id, difference);
            }
        }

        return changes;
    }


    private void processStockChanges(
            String inventoryPath,
            Map<String, Integer> changes,
            List<String> itemIds,
            int index,
            List<String> completedIds,
            Runnable onSuccess,
            java.util.function.Consumer<String> onError) {

        if (index >= itemIds.size()) {
            onSuccess.run();
            return;
        }

        String itemId = itemIds.get(index);
        int difference = changes.get(itemId);

        adjustInventoryStock(
                inventoryPath,
                itemId,
                difference,
                () -> {
                    completedIds.add(itemId);

                    processStockChanges(
                            inventoryPath,
                            changes,
                            itemIds,
                            index + 1,
                            completedIds,
                            onSuccess,
                            onError
                    );
                },
                errorMessage -> {
                    rollbackStockChanges(
                            inventoryPath,
                            changes,
                            completedIds,
                            completedIds.size() - 1,
                            () -> onError.accept(errorMessage),
                            rollbackError -> onError.accept(
                                    errorMessage +
                                            "\nPemulihan stok juga gagal: " +
                                            rollbackError
                            )
                    );
                }
        );
    }

    private void rollbackStockChanges(
            String inventoryPath,
            Map<String, Integer> changes,
            List<String> completedIds,
            int index,
            Runnable onSuccess,
            java.util.function.Consumer<String> onError) {

        if (index < 0) {
            onSuccess.run();
            return;
        }

        String itemId = completedIds.get(index);
        int reverseDifference = -changes.get(itemId);

        adjustInventoryStock(
                inventoryPath,
                itemId,
                reverseDifference,
                () -> rollbackStockChanges(
                        inventoryPath,
                        changes,
                        completedIds,
                        index - 1,
                        onSuccess,
                        onError
                ),
                onError
        );
    }


    private void applyAllStockChanges(
            Map<String, Integer> machineryChanges,
            Map<String, Integer> equipmentChanges,
            Runnable onSuccess,
            java.util.function.Consumer<String> onError) {

        List<String> completedMachinery = new ArrayList<>();

        List<String> machineryIds =
                new ArrayList<>(machineryChanges.keySet());

        processStockChanges(
                "inventoryMachinery",
                machineryChanges,
                machineryIds,
                0,
                completedMachinery,
                () -> {

                    List<String> completedEquipment = new ArrayList<>();

                    List<String> equipmentIds =
                            new ArrayList<>(equipmentChanges.keySet());

                    processStockChanges(
                            "inventoryEquipment",
                            equipmentChanges,
                            equipmentIds,
                            0,
                            completedEquipment,
                            onSuccess,
                            equipmentError -> {

                                rollbackStockChanges(
                                        "inventoryMachinery",
                                        machineryChanges,
                                        completedMachinery,
                                        completedMachinery.size() - 1,
                                        () -> onError.accept(equipmentError),
                                        rollbackError -> onError.accept(
                                                equipmentError +
                                                        "\nPemulihan stok jentera gagal: " +
                                                        rollbackError
                                        )
                                );
                            }
                    );
                },
                onError
        );
    }


    private Map<String, Integer> reverseStockChanges(
            Map<String, Integer> changes) {

        Map<String, Integer> reversed = new LinkedHashMap<>();

        for (Map.Entry<String, Integer> entry : changes.entrySet()) {
            reversed.put(entry.getKey(), -entry.getValue());
        }

        return reversed;
    }



    private String readWorkTypes(DataSnapshot snapshot) {

        DataSnapshot workSnapshot = snapshot.child("workTypes");

        StringBuilder result = new StringBuilder();

        for (DataSnapshot item : workSnapshot.getChildren()) {

            String value = item.getValue(String.class);

            if (value != null && !value.isEmpty()) {
                if (result.length() > 0) {
                    result.append(", ");
                }

                result.append(value);
            }
        }

        if (result.length() == 0) {
            return "-";
        }

        return result.toString();
    }

    private String formatTimestamp(DataSnapshot timestampSnapshot) {

        Long timestamp = timestampSnapshot.getValue(Long.class);

        if (timestamp == null || timestamp == 0) {
            return "-";
        }

        SimpleDateFormat formatter =
                new SimpleDateFormat("dd/MM/yyyy, HH:mm",
                        Locale.getDefault());

        return formatter.format(new Date(timestamp));
    }

    private void showUpdateDialog() {

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(40, 20, 40, 10);

        TextView statusLabel = new TextView(this);
        statusLabel.setText("Status Permohonan");
        statusLabel.setTextSize(14);
        layout.addView(statusLabel);

        Spinner spinnerStatus = new Spinner(this);

        String[] statuses = {
                "Baru", "Dalam Proses", "Diluluskan", "Batal"
        };

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                statuses
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinnerStatus.setAdapter(adapter);

        for (int i = 0; i < statuses.length; i++) {
            if (statuses[i].equals(currentStatus)) {
                spinnerStatus.setSelection(i);
                break;
            }
        }

        layout.addView(spinnerStatus);

        TextView noteLabel = new TextView(this);
        noteLabel.setText("Catatan Admin");
        noteLabel.setTextSize(14);
        noteLabel.setPadding(0, 18, 0, 4);
        layout.addView(noteLabel);

        EditText inputNote = new EditText(this);
        inputNote.setHint("Masukkan catatan admin");
        inputNote.setText(
                currentAdminNote.equals("-") ? "" : currentAdminNote
        );
        inputNote.setMinLines(2);
        inputNote.setGravity(Gravity.TOP);
        layout.addView(inputNote);

        // Salinan pilihan inventori semasa
        Map<String, Integer> selectedMachinery =
                new LinkedHashMap<>(currentMachineryItems);

        Map<String, Integer> selectedEquipment =
                new LinkedHashMap<>(currentEquipmentItems);

        TextView machineryLabel = new TextView(this);
        machineryLabel.setText("Jentera Ditetapkan");
        machineryLabel.setTextSize(14);
        machineryLabel.setPadding(0, 18, 0, 4);
        layout.addView(machineryLabel);

        TextView machinerySummary = new TextView(this);
        machinerySummary.setText(
                currentMachinery.equals("-") ?
                        "Belum ada jentera dipilih" : currentMachinery
        );
        layout.addView(machinerySummary);

        android.widget.Button btnMachinery =
                new android.widget.Button(this);
        btnMachinery.setText("Pilih Jentera");
        layout.addView(btnMachinery);

        TextView equipmentLabel = new TextView(this);
        equipmentLabel.setText("Peralatan Ditetapkan");
        equipmentLabel.setTextSize(14);
        equipmentLabel.setPadding(0, 18, 0, 4);
        layout.addView(equipmentLabel);

        TextView equipmentSummary = new TextView(this);
        equipmentSummary.setText(
                currentEquipment.equals("-") ?
                        "Belum ada peralatan dipilih" : currentEquipment
        );
        layout.addView(equipmentSummary);

        android.widget.Button btnEquipment =
                new android.widget.Button(this);
        btnEquipment.setText("Pilih Peralatan");
        layout.addView(btnEquipment);

        btnMachinery.setOnClickListener(v -> {
            showInventorySelectionDialog(
                    "Senarai Jentera",
                    "inventoryMachinery",
                    selectedMachinery,
                    (items, summary) -> {
                        selectedMachinery.clear();
                        selectedMachinery.putAll(items);
                        machinerySummary.setText(summary);
                    }
            );
        });

        btnEquipment.setOnClickListener(v -> {
            showInventorySelectionDialog(
                    "Senarai Peralatan",
                    "inventoryEquipment",
                    selectedEquipment,
                    (items, summary) -> {
                        selectedEquipment.clear();
                        selectedEquipment.putAll(items);
                        equipmentSummary.setText(summary);
                    }
            );
        });

        new AlertDialog.Builder(this)
                .setTitle("Kemaskini Permohonan")
                .setView(layout)
                .setNegativeButton("Batal", null)
                .setPositiveButton("Simpan", (dialog, which) -> {

                    String status =
                            spinnerStatus.getSelectedItem().toString();

                    String note =
                            inputNote.getText().toString().trim();

                    saveApplicationUpdate(
                            status,
                            note,
                            machinerySummary.getText().toString(),
                            equipmentSummary.getText().toString(),
                            selectedMachinery,
                            selectedEquipment
                    );
                })
                .show();
    }


    private interface InventorySelectionCallback {
        void onSelected(
                Map<String, Integer> items,
                String summary
        );
    }

    private void showInventorySelectionDialog(
            String title,
            String inventoryPath,
            Map<String, Integer> previouslySelected,
            InventorySelectionCallback callback) {

        DatabaseReference inventoryRef =
                FirebaseDatabase.getInstance()
                        .getReference(inventoryPath);

        inventoryRef.get().addOnSuccessListener(snapshot -> {

            if (!snapshot.exists()) {
                Toast.makeText(this,
                        "Inventori belum mempunyai rekod",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            LinearLayout listLayout = new LinearLayout(this);
            listLayout.setOrientation(LinearLayout.VERTICAL);
            listLayout.setPadding(24, 12, 24, 12);

            ScrollView scrollView = new ScrollView(this);
            scrollView.addView(listLayout);

            Map<String, CheckBox> checkBoxes =
                    new LinkedHashMap<>();

            Map<String, EditText> quantityInputs =
                    new LinkedHashMap<>();

            Map<String, String> itemNames =
                    new LinkedHashMap<>();

            Map<String, Integer> stockAmounts =
                    new LinkedHashMap<>();

            Map<String, String> itemStatuses =
                    new LinkedHashMap<>();

            for (DataSnapshot item : snapshot.getChildren()) {

                String id = item.getKey();

                if (id == null) continue;

                String name = item.child("name")
                        .getValue(String.class);

                String status = item.child("status")
                        .getValue(String.class);

                Long quantityValue = item.child("quantity")
                        .getValue(Long.class);

                int stock = quantityValue == null ?
                        0 : quantityValue.intValue();

                if (name == null) name = id;
                if (status == null) status = "Sedia";

                boolean wasSelected =
                        previouslySelected.containsKey(id);

                itemNames.put(id, name);
                stockAmounts.put(id, stock);
                itemStatuses.put(id, status);

                LinearLayout row = new LinearLayout(this);
                row.setOrientation(LinearLayout.VERTICAL);
                row.setPadding(0, 10, 0, 10);

                CheckBox checkBox = new CheckBox(this);

                checkBox.setText(
                        name + "  |  Stok: " + stock +
                                "  |  " + status
                );

                checkBox.setChecked(wasSelected);

                // Item tidak sedia tidak boleh dipilih baharu
                checkBox.setEnabled(
                        "Sedia".equalsIgnoreCase(status) || wasSelected
                );

                EditText quantityInput = new EditText(this);
                quantityInput.setHint("Masukkan kuantiti");
                quantityInput.setInputType(
                        InputType.TYPE_CLASS_NUMBER
                );

                quantityInput.setSingleLine(true);
                quantityInput.setEnabled(wasSelected);

                if (wasSelected) {
                    quantityInput.setText(
                            String.valueOf(previouslySelected.get(id))
                    );
                }

                checkBox.setOnCheckedChangeListener(
                        (buttonView, isChecked) -> {
                            quantityInput.setEnabled(isChecked);

                            if (!isChecked) {
                                quantityInput.setText("");
                            }
                        }
                );

                row.addView(checkBox);
                row.addView(quantityInput);

                listLayout.addView(row);

                checkBoxes.put(id, checkBox);
                quantityInputs.put(id, quantityInput);
            }

            AlertDialog dialog = new AlertDialog.Builder(this)
                    .setTitle(title)
                    .setView(scrollView)
                    .setNegativeButton("Batal", null)
                    .setPositiveButton("Pilih", null)
                    .create();

            dialog.setOnShowListener(d -> {

                dialog.getButton(
                        AlertDialog.BUTTON_POSITIVE
                ).setOnClickListener(v -> {

                    Map<String, Integer> selected =
                            new LinkedHashMap<>();

                    StringBuilder summary = new StringBuilder();

                    for (String id : checkBoxes.keySet()) {

                        if (!checkBoxes.get(id).isChecked()) {
                            continue;
                        }

                        String quantityText =
                                quantityInputs.get(id)
                                        .getText().toString().trim();

                        if (quantityText.isEmpty()) {
                            quantityInputs.get(id).setError(
                                    "Masukkan kuantiti"
                            );
                            return;
                        }

                        int quantity;

                        try {
                            quantity = Integer.parseInt(quantityText);
                        } catch (NumberFormatException e) {
                            quantityInputs.get(id).setError(
                                    "Kuantiti tidak sah"
                            );
                            return;
                        }

                        if (quantity <= 0) {
                            quantityInputs.get(id).setError(
                                    "Kuantiti mestilah lebih daripada 0"
                            );
                            return;
                        }

                        boolean wasSelected =
                                previouslySelected.containsKey(id);

                        // Item baharu hanya boleh dipilih jika status Sedia
                        if (!"Sedia".equalsIgnoreCase(itemStatuses.get(id))
                                && !wasSelected) {

                            Toast.makeText(this,
                                    itemNames.get(id) + " tidak tersedia",
                                    Toast.LENGTH_SHORT).show();
                            return;
                        }

                        // Jika stok sudah pernah ditolak,
                        // tambah semula kuantiti yang telah diperuntukkan
                        int availableStock = stockAmounts.get(id);

                        if (currentInventoryDeducted && wasSelected) {
                            availableStock += previouslySelected.get(id);
                        }

                        if (quantity > availableStock) {
                            Toast.makeText(this,
                                    "Stok " + itemNames.get(id) +
                                            " tidak mencukupi",
                                    Toast.LENGTH_SHORT).show();
                            return;
                        }

                        selected.put(id, quantity);

                        if (summary.length() > 0) {
                            summary.append("\n");
                        }

                        summary.append(itemNames.get(id))
                                .append(" (")
                                .append(quantity)
                                .append(")");
                    }

                    if (summary.length() == 0) {
                        summary.append("Tiada pilihan");
                    }

                    callback.onSelected(selected, summary.toString());

                    dialog.dismiss();
                });
            });

            dialog.show();

        }).addOnFailureListener(error -> {

            Toast.makeText(this,
                    "Gagal membaca inventori: " +
                            error.getMessage(),
                    Toast.LENGTH_LONG).show();
        });
    }

    private void saveApplicationUpdate(
            String status,
            String note,
            String machinery,
            String equipment,
            Map<String, Integer> selectedMachinery,
            Map<String, Integer> selectedEquipment) {

        DatabaseReference rootRef =
                FirebaseDatabase.getInstance().getReference();

        String applicationId =
                getIntent().getStringExtra("applicationId");

        if (applicationId == null || applicationId.isEmpty()) {
            Toast.makeText(this,
                    "ID permohonan tidak dijumpai",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        String referenceNumber = currentReferenceNumber;
        final String previousStatus = currentApplicationStatus;

        // Stok lama hanya dikira jika pernah ditolak
        Map<String, Integer> oldMachineryForStock =
                currentInventoryDeducted
                        ? new LinkedHashMap<>(currentMachineryItems)
                        : new LinkedHashMap<>();

        Map<String, Integer> oldEquipmentForStock =
                currentInventoryDeducted
                        ? new LinkedHashMap<>(currentEquipmentItems)
                        : new LinkedHashMap<>();

        // Jika permohonan Batal, kosongkan penetapan baharu
        Map<String, Integer> newMachineryForStock =
                "Batal".equals(status)
                        ? new LinkedHashMap<>()
                        : new LinkedHashMap<>(selectedMachinery);

        Map<String, Integer> newEquipmentForStock =
                "Batal".equals(status)
                        ? new LinkedHashMap<>()
                        : new LinkedHashMap<>(selectedEquipment);

        Map<String, Integer> machineryChanges =
                calculateStockChanges(
                        oldMachineryForStock,
                        newMachineryForStock
                );

        Map<String, Integer> equipmentChanges =
                calculateStockChanges(
                        oldEquipmentForStock,
                        newEquipmentForStock
                );

        List<String> machineryIds =
                new ArrayList<>(machineryChanges.keySet());

        List<String> equipmentIds =
                new ArrayList<>(equipmentChanges.keySet());

        HashMap<String, Object> updates = new HashMap<>();

        updates.put(
                "applications/" + applicationId + "/status",
                status
        );

        updates.put(
                "applications/" + applicationId + "/adminNote",
                note
        );

        updates.put(
                "applications/" + applicationId + "/assignedMachinery",
                machinery
        );

        updates.put(
                "applications/" + applicationId + "/assignedEquipment",
                equipment
        );

        updates.put(
                "applications/" + applicationId + "/assignedMachineryItems",
                selectedMachinery.isEmpty()
                        ? null : new HashMap<>(selectedMachinery)
        );

        updates.put(
                "applications/" + applicationId + "/assignedEquipmentItems",
                selectedEquipment.isEmpty()
                        ? null : new HashMap<>(selectedEquipment)
        );

        updates.put(
                "applications/" + applicationId + "/updatedAt",
                com.google.firebase.database.ServerValue.TIMESTAMP
        );

        if (referenceNumber != null &&
                !referenceNumber.equals("-") &&
                !referenceNumber.isEmpty()) {

            updates.put(
                    "statusLookup/" + referenceNumber + "/status",
                    status
            );
        }


        applyAllStockChanges(
                machineryChanges,
                equipmentChanges,
                () -> {

                    // Simpan maklumat permohonan selepas stok berjaya dikemaskini
                    updates.put(
                            "applications/" + applicationId + "/assignedMachineryItems",
                            newMachineryForStock.isEmpty()
                                    ? null : new HashMap<>(newMachineryForStock)
                    );

                    updates.put(
                            "applications/" + applicationId + "/assignedEquipmentItems",
                            newEquipmentForStock.isEmpty()
                                    ? null : new HashMap<>(newEquipmentForStock)
                    );

                    updates.put(
                            "applications/" + applicationId + "/assignedMachinery",
                            newMachineryForStock.isEmpty()
                                    ? "Tiada pilihan" : machinery
                    );

                    updates.put(
                            "applications/" + applicationId + "/assignedEquipment",
                            newEquipmentForStock.isEmpty()
                                    ? "Tiada pilihan" : equipment
                    );

                    boolean hasAssignment =
                            !newMachineryForStock.isEmpty()
                                    || !newEquipmentForStock.isEmpty();

                    updates.put(
                            "applications/" + applicationId + "/inventoryDeducted",
                            hasAssignment
                    );

                    rootRef.updateChildren(updates)
                            .addOnSuccessListener(unused -> {

                                currentMachineryItems =
                                        new LinkedHashMap<>(newMachineryForStock);

                                currentEquipmentItems =
                                        new LinkedHashMap<>(newEquipmentForStock);

                                currentInventoryDeducted = hasAssignment;

                                // Simpan status terkini
                                currentApplicationStatus = status;

                                Toast.makeText(this,
                                        "Permohonan berjaya dikemaskini",
                                        Toast.LENGTH_SHORT).show();

                                // Hantar e-mel apabila status keputusan berubah
                                boolean isDecisionStatus =
                                        "Diluluskan".equalsIgnoreCase(status) ||
                                                "Selesai".equalsIgnoreCase(status) ||
                                                "Batal".equalsIgnoreCase(status);

                                if (!status.equalsIgnoreCase(previousStatus) && isDecisionStatus) {

                                    sendDecisionEmail(
                                            applicationId,
                                            status,
                                            note
                                    );
                                }

                            })
                            .addOnFailureListener(error -> {

                                // Pulihkan stok jika penyimpanan permohonan gagal
                                applyAllStockChanges(
                                        reverseStockChanges(machineryChanges),
                                        reverseStockChanges(equipmentChanges),
                                        () -> Toast.makeText(this,
                                                "Gagal menyimpan permohonan. Stok telah dipulihkan.",
                                                Toast.LENGTH_LONG).show(),
                                        rollbackError -> Toast.makeText(this,
                                                "Gagal menyimpan dan memulihkan stok: "
                                                        + rollbackError,
                                                Toast.LENGTH_LONG).show()
                                );

                            });
                },
                errorMessage -> Toast.makeText(this,
                        "Gagal mengemaskini stok: " + errorMessage,
                        Toast.LENGTH_LONG).show()
        );

    }


    private void printApplicationForm() {

        String area = getValueAfterColon(txtArea.getText().toString());
        String workTypes = getValueAfterColon(txtWorkTypes.getText().toString());

        String applicantName = getValueAfterColon(txtName.getText().toString());
        String location = getValueAfterColon(txtLocation.getText().toString());
        String activityDate = getValueAfterColon(txtDate.getText().toString());

        String startTime = getValueAfterColon(txtStartTime.getText().toString());
        String endTime = getValueAfterColon(txtEndTime.getText().toString());

        String time = startTime + " - " + endTime;

        String participants = getValueAfterColon(
                txtParticipants.getText().toString()
        );

        String notes = getValueAfterColon(txtNotes.getText().toString());

        // Tarikh permohonan daripada Firebase submittedAt
        String submissionDate = currentSubmissionDate;

        // Senarai DUN
        String[] dunList = {
                "DUN ASAHAN",
                "DUN RIM",
                "DUN BEMBAN",
                "DUN MERLIMAU",
                "DUN SUNGAI RAMBAI",
                "DUN SERKAM"
        };

        // Senarai jenis kerja
        String[] jobList = {
                "PEMBERSIHAN AWAM / PEMBERSIHAN KAWASAN",
                "CANTASAN / PENEBANGAN POKOK",
                "PEMBERSIHAN KAWASAN TANAH LAPANG",
                "GERAK TUMPU / OPERASI BERSAMA AGENSI LUAR",
                "ADUAN / BENCANA ALAM",
                "LAIN-LAIN"
        };

        StringBuilder html = new StringBuilder();

        html.append("<html>");
        html.append("<head>");
        html.append("<meta charset='UTF-8'>");

        html.append("<style>");

        html.append("@page { size: A4 portrait; margin: 12mm; }");

        html.append("body {");
        html.append("font-family: Arial, sans-serif;");
        html.append("color: #000;");
        html.append("font-size: 10px;");
        html.append("}");

        html.append("table {");
        html.append("width: 100%;");
        html.append("border-collapse: collapse;");
        html.append("}");

        html.append("td, th {");
        html.append("border: 1px solid #000;");
        html.append("padding: 5px;");
        html.append("}");

        html.append(".header {");
        html.append("text-align: center;");
        html.append("font-weight: bold;");
        html.append("font-size: 15px;");
        html.append("}");

        html.append(".logo {");
        html.append("width: 20%;");
        html.append("text-align: center;");
        html.append("vertical-align: middle;");
        html.append("}");

        html.append(".logo img {");
        html.append("width: 85px;");
        html.append("height: 100px;");
        html.append("object-fit: contain;");
        html.append("}");

        html.append(".title {");
        html.append("background-color: #ddd;");
        html.append("text-align: center;");
        html.append("font-weight: bold;");
        html.append("font-size: 14px;");
        html.append("}");

        html.append(".section {");
        html.append("font-weight: bold;");
        html.append("font-size: 11px;");
        html.append("}");

        // Jadual luar: tiada border
        html.append(".layout-table {");
        html.append("border: none;");
        html.append("}");

        html.append(".layout-table > tbody > tr > td {");
        html.append("border: none;");
        html.append("vertical-align: top;");
        html.append("padding: 5px;");
        html.append("}");

        // Border khas untuk jadual Kawasan dan Jenis Kerja
        html.append(".selection-table {");
        html.append("width: 100%;");
        html.append("border-collapse: collapse;");
        html.append("border: 1px solid #000;");
        html.append("}");

        html.append(".selection-table td {");
        html.append("border: 1px solid #000;");
        html.append("padding: 6px;");
        html.append("}");

        html.append(".check {");
        html.append("width: 25px;");
        html.append("text-align: center;");
        html.append("font-size: 12px;");
        html.append("}");

        html.append(".label {");
        html.append("width: 32%;");
        html.append("font-weight: bold;");
        html.append("}");

        html.append(".value {");
        html.append("height: 27px;");
        html.append("}");

        html.append(".notes {");
        html.append("height: 20px;");
        html.append("border-bottom: 1px dotted #000;");
        html.append("}");

        html.append(".center {");
        html.append("text-align: center;");
        html.append("}");

        html.append(".approval {");
        html.append("height: 125px;");
        html.append("vertical-align: top;");
        html.append("}");

        html.append(".small {");
        html.append("font-size: 9px;");
        html.append("}");

        html.append(".no-border td {");
        html.append("border: none;");
        html.append("}");

        html.append("</style>");
        html.append("</head>");
        html.append("<body>");

        // ==========================================
        // HEADER BORANG
        // ==========================================

        html.append("<table>");
        html.append("<tr>");

        // LOGO MPJ
        html.append("<td class='logo' rowspan='4'>");

        html.append("<img src='file:///android_res/drawable/logo.png' ");
        html.append("alt='Logo MPJ'>");

        html.append("</td>");

        html.append("<td class='title' colspan='4'>");
        html.append("BORANG PERMOHONAN GOTONG ROYONG");
        html.append("</td>");

        html.append("</tr>");

        html.append("<tr>");
        html.append("<td>NO. DOKUMEN ISO</td>");
        html.append("<td>MPJ-JLPB(0)-04</td>");
        html.append("<td>TARIKH</td>");
        html.append("<td>01 JUN 2023</td>");
        html.append("</tr>");

        html.append("<tr>");
        html.append("<td>NO. KELUARAN</td>");
        html.append("<td>01</td>");
        html.append("<td>MUKA SURAT</td>");
        html.append("<td>01 / 01</td>");
        html.append("</tr>");

        html.append("<tr>");
        html.append("<td>PINDAAN</td>");
        html.append("<td>01</td>");
        html.append("<td>NO. BORANG</td>");
        html.append("<td>PK-JLPB-004/R1</td>");
        html.append("</tr>");

        html.append("</table>");

        // ==========================================
        // KAWASAN DAN JENIS KERJA
        // ==========================================

        html.append("<table class='layout-table' style='margin-top:20px;'>");
        html.append("<tr>");

        // KAWASAN
        html.append("<td style='width:35%;'>");

        html.append("<b>KAWASAN :</b><br><br>");

        html.append("<table class='selection-table'>");

        for (String dun : dunList) {

            boolean selected = area.toUpperCase(Locale.ROOT)
                    .contains(dun.replace("DUN ", ""));

            html.append("<tr>");

            html.append("<td class='check'>");
            html.append(selected ? "&#10003;" : "");
            html.append("</td>");

            html.append("<td>");
            html.append(escapeHtml(dun));
            html.append("</td>");

            html.append("</tr>");
        }

        html.append("</table>");
        html.append("</td>");

        // JENIS KERJA
        html.append("<td style='width:65%;'>");

        html.append("<b>JENIS KERJA :</b><br><br>");

        html.append("<table class='selection-table'>");

        for (String job : jobList) {

            String normalizedWorkTypes = workTypes
                    .toUpperCase(Locale.ROOT)
                    .replaceAll("\\s*/\\s*", "/")
                    .trim();

            String normalizedJob = job
                    .toUpperCase(Locale.ROOT)
                    .replaceAll("\\s*/\\s*", "/")
                    .trim();

            boolean selected = normalizedWorkTypes.contains(normalizedJob);

            html.append("<tr>");

            html.append("<td class='check'>");
            html.append(selected ? "&#10003;" : "");
            html.append("</td>");

            html.append("<td>");
            html.append(escapeHtml(job));
            html.append("</td>");

            html.append("</tr>");
        }

        html.append("</table>");
        html.append("</td>");

        html.append("</tr>");
        html.append("</table>");

        // ==========================================
        // MAKLUMAT PERMOHONAN
        // ==========================================

        html.append("<table style='margin-top:20px;'>");

        addFormRow(html, "NAMA PEMOHON", applicantName);
        addFormRow(html, "LOKASI GOTONG-ROYONG", location);
        addFormRow(html, "TARIKH GOTONG-ROYONG", activityDate);
        addFormRow(html, "MASA", time);
        addFormRow(html, "BILANGAN PESERTA", participants);

        html.append("</table>");

        // ==========================================
        // CATATAN
        // ==========================================

        html.append("<div style='margin-top:25px;'>");

        html.append("<b>CATATAN :</b><br>");

        html.append("<div style='height:22px; border-bottom:1px dotted #000;'>");
        html.append(escapeHtml(notes));
        html.append("</div>");

        for (int i = 0; i < 3; i++) {
            html.append("<div class='notes'></div>");
        }

        html.append("</div>");

        // ==========================================
        // TARIKH DAN TANDATANGAN
        // ==========================================

        html.append("<table class='no-border' style='margin-top:25px;'>");

        html.append("<tr>");

        html.append("<td style='width:40%;'>");
        html.append("<b>TARIKH PERMOHONAN :</b><br>");
        html.append(escapeHtml(submissionDate));
        html.append("</td>");

        html.append("<td>");
        html.append("<b>TANDATANGAN &amp; COP JAWATAN :</b><br>");
        //html.append("................................................");
        html.append("</td>");

        html.append("</tr>");

        html.append("</table>");

        // ==========================================
        // KELULUSAN PERMOHONAN
        // ==========================================

        html.append("<table style='margin-top:25px;'>");

        html.append("<tr>");

        html.append("<td colspan='2' class='center'>");

        html.append("<b>KELULUSAN PERMOHONAN GOTONG-ROYONG</b><br>");

        html.append("<span class='small'>");
        html.append("(Untuk Kegunaan Pejabat : Jabatan Landskap Dan Perkhidmatan Bandar)");
        html.append("</span>");

        html.append("</td>");

        html.append("</tr>");

        html.append("<tr>");

        html.append("<th>BUTIRAN GOTONG-ROYONG</th>");
        html.append("<th>KELULUSAN</th>");

        html.append("</tr>");

        html.append("<tr>");

        // BUTIRAN GOTONG-ROYONG
        html.append("<td class='approval'>");

        html.append("1. REKOD BUKU DAFTAR : ....................................<br><br>");

        html.append("2. TARIKH REKOD : ...........................................<br><br>");

        html.append("3. NOTA : ........................................................<br><br>");

        html.append("....................................................................");

        html.append("</td>");

        // KEPUTUSAN KELULUSAN
        html.append("<td class='approval center'>");

        String decision = "";

        if ("Selesai".equalsIgnoreCase(currentStatus) ||
                "Diluluskan".equalsIgnoreCase(currentStatus)) {

            decision = "LULUS";

        } else if ("Batal".equalsIgnoreCase(currentStatus)) {

            decision = "TIDAK DILULUSKAN";
        }

        html.append("<br><br><b>");

        html.append(decision.isEmpty()
                ? "LULUS / TIDAK DILULUSKAN"
                : decision);

        html.append("</b>");

        html.append("<br><br><br>");

        html.append("....................................");

        html.append("<br><br>");

        html.append("Tandatangan pegawai");

        html.append("</td>");

        html.append("</tr>");

        html.append("</table>");

        html.append("</body>");
        html.append("</html>");

        // ==========================================
        // CETAK BORANG A4
        // ==========================================

        WebView webView = new WebView(this);

        webView.setWebViewClient(new WebViewClient() {

            @Override
            public void onPageFinished(WebView view, String url) {

                PrintManager printManager =
                        (PrintManager) getSystemService(Context.PRINT_SERVICE);

                String jobName = "Borang Permohonan GTR-MPJ";

                printManager.print(
                        jobName,
                        view.createPrintDocumentAdapter(jobName),

                        new PrintAttributes.Builder()
                                .setMediaSize(PrintAttributes.MediaSize.ISO_A4)
                                .setResolution(
                                        new PrintAttributes.Resolution(
                                                "default",
                                                "Default",
                                                300,
                                                300
                                        )
                                )
                                .setMinMargins(
                                        PrintAttributes.Margins.NO_MARGINS
                                )
                                .build()
                );
            }
        });

        webView.loadDataWithBaseURL(
                "file:///android_res/",
                html.toString(),
                "text/html",
                "UTF-8",
                null
        );
    }

    private String getValueAfterColon(String text) {
        if (text == null) {
            return "-";
        }

        int index = text.indexOf(":");

        if (index >= 0 && index < text.length() - 1) {
            return text.substring(index + 1).trim();
        }

        return text.trim();
    }

    private void addFormRow(
            StringBuilder html,
            String label,
            String value
    ) {
        html.append("<tr>");

        html.append("<td class='label'>");
        html.append(escapeHtml(label));
        html.append("</td>");

        html.append("<td class='value'>: ");
        html.append(escapeHtml(value));
        html.append("</td>");

        html.append("</tr>");
    }


    private void addPrintField(StringBuilder html, TextView textView) {
        html.append("<p>");
        html.append(escapeHtml(textView.getText().toString()));
        html.append("</p>");
    }

    private String escapeHtml(String value) {
        return Html.escapeHtml(value);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        if (applicationRef != null && applicationListener != null) {
            applicationRef.removeEventListener(applicationListener);
        }
    }


    private void sendDecisionEmail(
            String applicationId,
            String decision,
            String adminRemark) {

        DatabaseReference applicationRef =
                FirebaseDatabase.getInstance()
                        .getReference("applications")
                        .child(applicationId);

        applicationRef.get().addOnSuccessListener(snapshot -> {

            if (!snapshot.exists()) {
                Toast.makeText(this,
                        "Maklumat permohonan tidak dijumpai untuk e-mel.",
                        Toast.LENGTH_LONG).show();
                return;
            }

            try {
                JSONObject emailParams = new JSONObject();

                emailParams.put("email",
                        snapshot.child("email").getValue(String.class));

                emailParams.put("reference_number",
                        snapshot.child("referenceNumber").getValue(String.class));

                emailParams.put("applicant_name",
                        snapshot.child("applicantName").getValue(String.class));

                emailParams.put("activity_date",
                        snapshot.child("activityDate").getValue(String.class));

                emailParams.put("activity_location",
                        snapshot.child("activityLocation").getValue(String.class));

                boolean isApproved =
                        "Diluluskan".equalsIgnoreCase(decision) ||
                                "Selesai".equalsIgnoreCase(decision);

                emailParams.put("decision",
                        isApproved ? "Diluluskan" : "Ditolak");

                emailParams.put("admin_remark",
                        adminRemark == null || adminRemark.trim().isEmpty()
                                ? "Tiada catatan daripada pihak MPJ."
                                : adminRemark);

                EmailJSHelper.sendEmail(
                        "template_x8xnpgo",
                        emailParams,
                        new EmailJSHelper.EmailCallback() {

                            @Override
                            public void onSuccess() {
                                runOnUiThread(() ->
                                        Toast.makeText(
                                                ApplicationDetailsActivity.this,
                                                "E-mel keputusan berjaya dihantar.",
                                                Toast.LENGTH_SHORT
                                        ).show()
                                );
                            }

                            @Override
                            public void onFailure(String error) {
                                runOnUiThread(() ->
                                        Toast.makeText(
                                                ApplicationDetailsActivity.this,
                                                "Status berjaya dikemaskini, tetapi e-mel gagal: "
                                                        + error,
                                                Toast.LENGTH_LONG
                                        ).show()
                                );
                            }
                        }
                );

            } catch (Exception e) {
                e.printStackTrace();
            }

        }).addOnFailureListener(error ->
                Toast.makeText(this,
                        "Gagal membaca maklumat e-mel: " + error.getMessage(),
                        Toast.LENGTH_LONG).show()
        );
    }

}