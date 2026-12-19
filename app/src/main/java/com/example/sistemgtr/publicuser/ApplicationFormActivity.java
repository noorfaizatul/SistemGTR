package com.example.sistemgtr.publicuser;

import android.app.DatePickerDialog;
import java.util.Calendar;

import android.graphics.Color;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.EditText;
import android.widget.CheckBox;
import android.widget.ImageButton;
import android.widget.PopupMenu;
import android.app.TimePickerDialog;
import androidx.appcompat.app.AlertDialog;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.sistemgtr.R;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class ApplicationFormActivity extends AppCompatActivity {

    private static final int PICK_FILE_REQUEST = 1;
    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_application_form);

        // Window Insets
        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main), (v, insets) -> {

                    Insets systemBars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars()
                    );

                    v.setPadding(
                            systemBars.left,
                            systemBars.top,
                            systemBars.right,
                            systemBars.bottom
                    );

                    return insets;
                }
        );

        // Get selected applicant category
        String category = getIntent().getStringExtra("applicantCategory");

        // Display applicant category
        TextView txtCategory = findViewById(R.id.txtApplicantCategory);
        txtCategory.setText(category);

        // DUN Spinner
        Spinner spinnerArea = findViewById(R.id.spinnerArea);

        ArrayAdapter<CharSequence> areaAdapter =
                ArrayAdapter.createFromResource(
                        this,
                        R.array.dun_list,
                        android.R.layout.simple_spinner_item
                );

        areaAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinnerArea.setAdapter(areaAdapter);

        // Ahli Majlis Spinner
        TextView lblAhliMajlis = findViewById(R.id.lblAhliMajlis);
        Spinner spinnerAhliMajlis = findViewById(R.id.spinnerAhliMajlis);

        if ("Orang Awam".equals(category)) {

            lblAhliMajlis.setVisibility(View.VISIBLE);
            spinnerAhliMajlis.setVisibility(View.VISIBLE);

            ArrayAdapter<CharSequence> ahliMajlisAdapter =
                    ArrayAdapter.createFromResource(
                            this,
                            R.array.ahli_majlis_list,
                            android.R.layout.simple_spinner_item
                    );

            ahliMajlisAdapter.setDropDownViewResource(
                    android.R.layout.simple_spinner_dropdown_item
            );

            spinnerAhliMajlis.setAdapter(ahliMajlisAdapter);

        } else {

            lblAhliMajlis.setVisibility(View.GONE);
            spinnerAhliMajlis.setVisibility(View.GONE);
        }

        // Back Button
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());


        // Tarikh Gotong-Royong
        TextView etActivityDate = findViewById(R.id.etActivityDate);

        etActivityDate.setOnClickListener(v -> {

            Calendar calendar = Calendar.getInstance();

            Calendar minDate = Calendar.getInstance();
            minDate.add(Calendar.DAY_OF_MONTH, 10);

            DatePickerDialog datePickerDialog = new DatePickerDialog(
                    ApplicationFormActivity.this,
                    (view, year, month, dayOfMonth) -> {

                        String selectedDate = String.format(
                                java.util.Locale.getDefault(),
                                "%02d/%02d/%04d",
                                dayOfMonth,
                                month + 1,
                                year
                        );

                        etActivityDate.setText(selectedDate);

                    },
                    minDate.get(Calendar.YEAR),
                    minDate.get(Calendar.MONTH),
                    minDate.get(Calendar.DAY_OF_MONTH)
            );

            datePickerDialog.getDatePicker().setMinDate(
                    minDate.getTimeInMillis()
            );

            datePickerDialog.show();
        });


        // Masa Mula
        TextView etStartTime = findViewById(R.id.etStartTime);

        etStartTime.setOnClickListener(v -> {

            Calendar calendar = Calendar.getInstance();

            TimePickerDialog timePickerDialog = new TimePickerDialog(
                    ApplicationFormActivity.this,
                    (view, hourOfDay, minute) -> {

                        String selectedTime = String.format(
                                java.util.Locale.getDefault(),
                                "%02d:%02d",
                                hourOfDay,
                                minute
                        );

                        etStartTime.setText(selectedTime);

                    },
                    calendar.get(Calendar.HOUR_OF_DAY),
                    calendar.get(Calendar.MINUTE),
                    true
            );

            timePickerDialog.show();
        });

        // Masa Tamat
        TextView etEndTime = findViewById(R.id.etEndTime);

        etEndTime.setOnClickListener(v -> {

            Calendar calendar = Calendar.getInstance();

            TimePickerDialog timePickerDialog = new TimePickerDialog(
                    ApplicationFormActivity.this,
                    (view, hourOfDay, minute) -> {

                        String selectedTime = String.format(
                                java.util.Locale.getDefault(),
                                "%02d:%02d",
                                hourOfDay,
                                minute
                        );

                        etEndTime.setText(selectedTime);

                    },
                    calendar.get(Calendar.HOUR_OF_DAY),
                    calendar.get(Calendar.MINUTE),
                    true
            );

            timePickerDialog.show();
        });

        // Pilih Lampiran
        Button btnChooseFile = findViewById(R.id.btnChooseFile);

        btnChooseFile.setOnClickListener(v -> {

            Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);

            intent.setType("*/*");

            intent.putExtra(Intent.EXTRA_MIME_TYPES, new String[]{
                    "application/pdf",
                    "image/jpeg",
                    "image/png",
                    "application/msword"
            });

            intent.addCategory(Intent.CATEGORY_OPENABLE);

            startActivityForResult(intent, PICK_FILE_REQUEST);
        });


        // Floating Panduan Button
        Button btnPanduan = findViewById(R.id.btnPanduan);

        btnPanduan.setOnClickListener(v -> {

            PopupMenu popupMenu = new PopupMenu(
                    ApplicationFormActivity.this,
                    btnPanduan
            );

            popupMenu.getMenu().add("Senarai Peralatan");
            popupMenu.getMenu().add("Senarai Jentera");
            popupMenu.getMenu().add("Senarai Ahli Majlis & Kawasan");

            popupMenu.setOnMenuItemClickListener(item -> {

                String selectedGuide = item.getTitle().toString();

                if (selectedGuide.equals("Senarai Peralatan")) {

                    showEquipmentGuide();

                } else if (selectedGuide.equals("Senarai Jentera")) {

                    showMachineryGuide();

                } else if (selectedGuide.equals("Senarai Ahli Majlis & Kawasan")) {

                    showAhliMajlisGuide();
                }

                return true;
            });


            popupMenu.show();
        });

        // Reset Borang
        Button btnReset = findViewById(R.id.btnReset);

        btnReset.setOnClickListener(v -> {

            new AlertDialog.Builder(ApplicationFormActivity.this)
                    .setTitle("Reset Borang")
                    .setMessage("Anda pasti mahu mengosongkan semua maklumat yang telah diisi?")
                    .setPositiveButton("Ya", (dialog, which) -> resetForm())
                    .setNegativeButton("Tidak", (dialog, which) -> dialog.dismiss())
                    .show();

        });

        // Hantar Permohonan
        Button btnSubmit = findViewById(R.id.btnSubmit);

        btnSubmit.setOnClickListener(v -> {
            validateForm();
        });

    }

    private void resetForm() {

        // Kosongkan maklumat pemohon
        ((EditText) findViewById(R.id.etApplicantName)).setText("");
        ((EditText) findViewById(R.id.etPosition)).setText("");
        ((EditText) findViewById(R.id.etPhone)).setText("");
        ((EditText) findViewById(R.id.etEmail)).setText("");
        ((EditText) findViewById(R.id.etNotes)).setText("");

        // Kosongkan maklumat aktiviti
        ((EditText) findViewById(R.id.etActivityLocation)).setText("");
        ((EditText) findViewById(R.id.etMeetingPlace)).setText("");
        ((EditText) findViewById(R.id.etActivityDate)).setText("");
        ((EditText) findViewById(R.id.etStartTime)).setText("");
        ((EditText) findViewById(R.id.etEndTime)).setText("");
        ((EditText) findViewById(R.id.etParticipantCount)).setText("");

        // Reset checkbox Jenis Kerja
        ((CheckBox) findViewById(R.id.cbPembersihanAwam)).setChecked(false);
        ((CheckBox) findViewById(R.id.cbCantasanPokok)).setChecked(false);
        ((CheckBox) findViewById(R.id.cbPembersihanTanah)).setChecked(false);
        ((CheckBox) findViewById(R.id.cbGerakTumpu)).setChecked(false);
        ((CheckBox) findViewById(R.id.cbAduanBencana)).setChecked(false);

        // Reset dropdown
        ((Spinner) findViewById(R.id.spinnerArea)).setSelection(0);
        ((Spinner) findViewById(R.id.spinnerAhliMajlis)).setSelection(0);

        // Reset lampiran
        ((TextView) findViewById(R.id.txtAttachment))
                .setText("Tiada fail dipilih");

        // Paparkan mesej berjaya
        new AlertDialog.Builder(this)
                .setTitle("Berjaya")
                .setMessage("Semua maklumat borang telah dikosongkan.")
                .setPositiveButton("OK", null)
                .show();
    }


    private void validateForm() {

        // 1. Nama Pemohon
        EditText etName = findViewById(R.id.etApplicantName);

        if (etName.getText().toString().trim().isEmpty()) {
            etName.setError("Sila masukkan nama pemohon");
            etName.requestFocus();
            return;
        }

        // 2. Jawatan
        EditText etPosition = findViewById(R.id.etPosition);

        if (etPosition.getText().toString().trim().isEmpty()) {
            etPosition.setError("Sila masukkan jawatan");
            etPosition.requestFocus();
            return;
        }

        // 3. No. Telefon
        EditText etPhone = findViewById(R.id.etPhone);
        String phone = etPhone.getText().toString().trim();

        if (phone.isEmpty()) {
            etPhone.setError("Sila masukkan nombor telefon");
            etPhone.requestFocus();
            return;
        }

        String phoneDigits = phone.replaceAll("[^0-9]", "");

        if (phoneDigits.length() < 9 || phoneDigits.length() > 12) {
            etPhone.setError("Sila masukkan nombor telefon yang sah");
            etPhone.requestFocus();
            return;
        }

        // 4. Email
        EditText etEmail = findViewById(R.id.etEmail);
        String email = etEmail.getText().toString().trim();

        if (email.isEmpty()) {
            etEmail.setError("Sila masukkan email");
            etEmail.requestFocus();
            return;
        }

        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Sila masukkan email yang sah");
            etEmail.requestFocus();
            return;
        }

        // 5. Kawasan DUN
        Spinner spinnerArea = findViewById(R.id.spinnerArea);

        if (spinnerArea.getSelectedItemPosition() == 0) {
            new AlertDialog.Builder(this)
                    .setMessage("Sila pilih Kawasan DUN.")
                    .setPositiveButton("OK", null)
                    .show();
            return;
        }

        // 6. Ahli Majlis Kawasan (Orang Awam sahaja)
        String category = getIntent().getStringExtra("applicantCategory");

        if ("Orang Awam".equals(category)) {

            Spinner spinnerAhliMajlis = findViewById(R.id.spinnerAhliMajlis);

            if (spinnerAhliMajlis.getSelectedItemPosition() == 0) {
                new AlertDialog.Builder(this)
                        .setMessage("Sila pilih Ahli Majlis Kawasan.")
                        .setPositiveButton("OK", null)
                        .show();
                return;
            }
        }

        // 7. Jenis Kerja
        CheckBox cb1 = findViewById(R.id.cbPembersihanAwam);
        CheckBox cb2 = findViewById(R.id.cbCantasanPokok);
        CheckBox cb3 = findViewById(R.id.cbPembersihanTanah);
        CheckBox cb4 = findViewById(R.id.cbGerakTumpu);
        CheckBox cb5 = findViewById(R.id.cbAduanBencana);

        if (!cb1.isChecked() && !cb2.isChecked()
                && !cb3.isChecked() && !cb4.isChecked()
                && !cb5.isChecked()) {

            new AlertDialog.Builder(this)
                    .setMessage("Sila pilih sekurang-kurangnya satu Jenis Kerja.")
                    .setPositiveButton("OK", null)
                    .show();
            return;
        }

        // 8. Lokasi Gotong-Royong
        EditText etLocation = findViewById(R.id.etActivityLocation);

        if (etLocation.getText().toString().trim().isEmpty()) {
            etLocation.setError("Sila masukkan lokasi gotong-royong");
            etLocation.requestFocus();
            return;
        }

        // 9. Tempat Berkumpul
        EditText etMeeting = findViewById(R.id.etMeetingPlace);

        if (etMeeting.getText().toString().trim().isEmpty()) {
            etMeeting.setError("Sila masukkan tempat berkumpul");
            etMeeting.requestFocus();
            return;
        }

        // 10. Tarikh Gotong-Royong
        EditText etDate = findViewById(R.id.etActivityDate);

        if (etDate.getText().toString().trim().isEmpty()) {
            etDate.setError("Sila pilih tarikh gotong-royong");
            etDate.requestFocus();
            return;
        }

        // 11. Masa Mula
        EditText etStart = findViewById(R.id.etStartTime);

        if (etStart.getText().toString().trim().isEmpty()) {
            etStart.setError("Sila pilih masa mula");
            etStart.requestFocus();
            return;
        }

        // 12. Masa Tamat
        EditText etEnd = findViewById(R.id.etEndTime);

        if (etEnd.getText().toString().trim().isEmpty()) {
            etEnd.setError("Sila pilih masa tamat");
            etEnd.requestFocus();
            return;
        }

        // Pastikan masa tamat selepas masa mula
        String startTime = etStart.getText().toString().trim();
        String endTime = etEnd.getText().toString().trim();

        if (endTime.compareTo(startTime) <= 0) {
            etEnd.setError("Masa tamat mesti selepas masa mula");
            etEnd.requestFocus();
            return;
        }

        // 13. Bilangan Peserta
        EditText etParticipants = findViewById(R.id.etParticipantCount);
        String participants = etParticipants.getText().toString().trim();

        if (participants.isEmpty()) {
            etParticipants.setError("Sila masukkan bilangan peserta");
            etParticipants.requestFocus();
            return;
        }

        if (Integer.parseInt(participants) <= 0) {
            etParticipants.setError("Bilangan peserta mestilah lebih daripada 0");
            etParticipants.requestFocus();
            return;
        }

        // Semua validation berjaya
        openReviewPage();
    }

    private void showEquipmentGuide() {
        View dialogView = getLayoutInflater()
                .inflate(R.layout.dialog_equipment_guide, null);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(dialogView)
                .create();

        LinearLayout rows = dialogView.findViewById(R.id.layoutEquipmentGuideRows);
        TextView loading = dialogView.findViewById(R.id.txtEquipmentGuideLoading);

        androidx.appcompat.widget.AppCompatImageButton btnClose =
                dialogView.findViewById(R.id.btnCloseGuide);

        btnClose.setOnClickListener(v -> dialog.dismiss());

        dialog.show();

        DatabaseReference ref = FirebaseDatabase.getInstance()
                .getReference("inventoryEquipment");

        ValueEventListener listener = new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                rows.removeAllViews();

                if (!snapshot.exists()) {
                    loading.setText("Tiada rekod peralatan.");
                    loading.setVisibility(View.VISIBLE);
                    return;
                }

                loading.setVisibility(View.GONE);

                int index = 1;

                for (DataSnapshot item : snapshot.getChildren()) {
                    String name = item.child("name").getValue(String.class);
                    String catatan = item.child("catatan").getValue(String.class);

                    if (name == null) name = "-";
                    if (catatan == null || catatan.trim().isEmpty()) {
                        catatan = "-";
                    }

                    int rowIndex = index++;

                    LinearLayout row = new LinearLayout(ApplicationFormActivity.this);
                    row.setOrientation(LinearLayout.HORIZONTAL);
                    row.setGravity(Gravity.CENTER_VERTICAL);
                    row.setPadding(dp(4), dp(12), dp(4), dp(12));

                    // Warna latar berselang-seli
                    if (rowIndex % 2 == 1) {
                        row.setBackgroundColor(Color.WHITE);
                    } else {
                        row.setBackgroundColor(Color.parseColor("#F1F7F2"));
                    }

                    TextView number = new TextView(ApplicationFormActivity.this);
                    number.setText(String.valueOf(rowIndex));
                    number.setTextSize(14);
                    number.setGravity(Gravity.CENTER);

                    TextView equipmentName = new TextView(ApplicationFormActivity.this);
                    equipmentName.setText(name);
                    equipmentName.setTextSize(14);
                    equipmentName.setGravity(Gravity.CENTER_VERTICAL);
                    equipmentName.setPadding(dp(4), 0, dp(4), 0);

                    TextView equipmentNote = new TextView(ApplicationFormActivity.this);
                    equipmentNote.setText(catatan);
                    equipmentNote.setTextSize(14);
                    equipmentNote.setGravity(Gravity.CENTER_VERTICAL);
                    equipmentNote.setPadding(dp(4), 0, dp(4), 0);

                    row.addView(number,
                            new LinearLayout.LayoutParams(dp(35), -2));

                    row.addView(equipmentName,
                            new LinearLayout.LayoutParams(0, -2, 0.8f));

                    row.addView(equipmentNote,
                            new LinearLayout.LayoutParams(0, -2, 1.5f));

                    rows.addView(row);

                    View divider = new View(ApplicationFormActivity.this);
                    divider.setBackgroundColor(Color.parseColor("#DCE7DE"));

                    rows.addView(divider, new LinearLayout.LayoutParams(
                            -1, dp(1)
                    ));
                }
            }

            @Override
            public void onCancelled(DatabaseError error) {
                loading.setText("Gagal memuatkan senarai peralatan.");
                loading.setVisibility(View.VISIBLE);
            }
        };

        ref.addValueEventListener(listener);

        dialog.setOnDismissListener(d ->
                ref.removeEventListener(listener)
        );
    }
    private void showMachineryGuide() {
        View dialogView = getLayoutInflater()
                .inflate(R.layout.dialog_machinery_guide, null);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(dialogView)
                .create();

        LinearLayout rows = dialogView.findViewById(R.id.layoutMachineryGuideRows);
        TextView loading = dialogView.findViewById(R.id.txtMachineryGuideLoading);
        androidx.appcompat.widget.AppCompatImageButton btnClose =
                dialogView.findViewById(R.id.btnCloseMachineryGuide);

        btnClose.setOnClickListener(v -> dialog.dismiss());

        dialog.show();

        DatabaseReference ref = FirebaseDatabase.getInstance()
                .getReference("inventoryMachinery");

        ValueEventListener listener = new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                rows.removeAllViews();

                if (!snapshot.exists()) {
                    loading.setText("Tiada rekod jentera.");
                    loading.setVisibility(View.VISIBLE);
                    return;
                }

                loading.setVisibility(View.GONE);

                int index = 1;

                for (DataSnapshot item : snapshot.getChildren()) {
                    String name = item.child("name").getValue(String.class);
                    String kegunaan = item.child("kegunaan").getValue(String.class);
                    String generalStatus = item.child("generalStatus").getValue(String.class);

                    if (name == null) name = "-";
                    if (kegunaan == null || kegunaan.trim().isEmpty()) {
                        kegunaan = "-";
                    }
                    if (generalStatus == null || generalStatus.trim().isEmpty()) {
                        generalStatus = "-";
                    }

                    int rowIndex = index++;

                    LinearLayout row = new LinearLayout(ApplicationFormActivity.this);
                    row.setOrientation(LinearLayout.HORIZONTAL);
                    row.setGravity(Gravity.CENTER_VERTICAL);
                    row.setPadding(dp(4), dp(12), dp(4), dp(12));

                    // Warna latar berselang-seli
                    if (rowIndex % 2 == 1) {
                        row.setBackgroundColor(Color.WHITE);
                    } else {
                        row.setBackgroundColor(Color.parseColor("#F1F7F2"));
                    }

                    TextView number = new TextView(ApplicationFormActivity.this);
                    number.setText(String.valueOf(rowIndex));
                    number.setTextSize(14);
                    number.setGravity(Gravity.CENTER);

                    TextView machineName = new TextView(ApplicationFormActivity.this);
                    machineName.setText(name);
                    machineName.setTextSize(14);
                    machineName.setGravity(Gravity.CENTER_VERTICAL);
                    machineName.setPadding(dp(4), 0, dp(4), 0);

                    TextView machineUsage = new TextView(ApplicationFormActivity.this);
                    machineUsage.setText(kegunaan);
                    machineUsage.setTextSize(14);
                    machineUsage.setGravity(Gravity.CENTER_VERTICAL);
                    machineUsage.setPadding(dp(4), 0, dp(4), 0);

                    TextView machineGeneralStatus = new TextView(ApplicationFormActivity.this);
                    machineGeneralStatus.setText(generalStatus);
                    machineGeneralStatus.setTextSize(14);
                    machineGeneralStatus.setGravity(Gravity.CENTER);
                    machineGeneralStatus.setTypeface(null, android.graphics.Typeface.BOLD);

                    if (generalStatus.equalsIgnoreCase("Aktif")) {
                        machineGeneralStatus.setTextColor(Color.parseColor("#388E3C"));
                    } else if (generalStatus.equalsIgnoreCase("Terhad")) {
                        machineGeneralStatus.setTextColor(Color.parseColor("#F9A825"));
                    } else if (generalStatus.equalsIgnoreCase("Bergilir")) {
                        machineGeneralStatus.setTextColor(Color.parseColor("#757575"));
                    } else {
                        machineGeneralStatus.setTextColor(Color.DKGRAY);
                    }

                    row.addView(number, new LinearLayout.LayoutParams(dp(35), -2));
                    row.addView(machineName, new LinearLayout.LayoutParams(0, -2, 1.2f));
                    row.addView(machineUsage, new LinearLayout.LayoutParams(0, -2, 1.8f));
                    row.addView(machineGeneralStatus, new LinearLayout.LayoutParams(dp(75), -2));

                    rows.addView(row);

                    View divider = new View(ApplicationFormActivity.this);
                    divider.setBackgroundColor(Color.parseColor("#DCE7DE"));
                    rows.addView(divider, new LinearLayout.LayoutParams(
                            -1, dp(1)
                    ));
                }
            }

            @Override
            public void onCancelled(DatabaseError error) {
                loading.setText("Gagal memuatkan senarai jentera.");
                loading.setVisibility(View.VISIBLE);
            }
        };

        ref.addValueEventListener(listener);

        dialog.setOnDismissListener(d ->
                ref.removeEventListener(listener)
        );
    }

    private void showAhliMajlisGuide() {

        View dialogView = getLayoutInflater().inflate(
                R.layout.dialog_ahli_majlis_guide,
                null
        );

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(dialogView)
                .create();

        ImageButton btnClose = dialogView.findViewById(
                R.id.btnCloseAhliMajlisGuide
        );

        TextView txtLoading = dialogView.findViewById(
                R.id.txtAhliMajlisGuideLoading
        );

        LinearLayout layoutRows = dialogView.findViewById(
                R.id.layoutAhliMajlisGuideRows
        );

        btnClose.setOnClickListener(v -> dialog.dismiss());

        dialog.show();

        DatabaseReference ref = FirebaseDatabase.getInstance()
                .getReference("guides")
                .child("ahliMajlisGuide");

        ref.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {

                layoutRows.removeAllViews();

                if (!snapshot.exists()) {
                    txtLoading.setText("Tiada rekod Ahli Majlis.");
                    return;
                }

                txtLoading.setVisibility(View.GONE);

                for (DataSnapshot data : snapshot.getChildren()) {

                    String bil = data.child("bil").getValue(String.class);
                    String nama = data.child("nama").getValue(String.class);
                    String jawatan = data.child("jawatan").getValue(String.class);
                    String alamat = data.child("alamat").getValue(String.class);
                    String telefon = data.child("telefon").getValue(String.class);
                    String kawasan = data.child("kawasan").getValue(String.class);


                    LinearLayout row = new LinearLayout(
                            ApplicationFormActivity.this
                    );

                    row.setOrientation(LinearLayout.HORIZONTAL);
                    row.setPadding(8, 14, 8, 14);
                    row.setGravity(Gravity.CENTER_VERTICAL);

                    // Warna latar berselang-seli
                    if ((layoutRows.getChildCount() / 2) % 2 == 0) {
                        row.setBackgroundColor(Color.WHITE);
                    } else {
                        row.setBackgroundColor(Color.parseColor("#F1F7F2"));
                    }


                    TextView txtBil = createGuideText(
                            bil == null ? String.valueOf(layoutRows.getChildCount() / 2 + 1) : bil,
                            0.6f
                    );

                    LinearLayout nameLayout = new LinearLayout(ApplicationFormActivity.this);
                    nameLayout.setOrientation(LinearLayout.VERTICAL);
                    nameLayout.setPadding(4, 6, 4, 6);

                    nameLayout.setLayoutParams(new LinearLayout.LayoutParams(
                            0,
                            ViewGroup.LayoutParams.WRAP_CONTENT,
                            2.4f
                    ));

                    // Nama
                    TextView txtNama = new TextView(ApplicationFormActivity.this);
                    txtNama.setText(nama == null ? "-" : nama);
                    txtNama.setTextColor(Color.parseColor("#356B45"));
                    txtNama.setTextSize(14);
                    txtNama.setTypeface(null, android.graphics.Typeface.BOLD);

                    // Jawatan
                    TextView txtJawatan = new TextView(ApplicationFormActivity.this);
                    txtJawatan.setText(jawatan == null ? "" : jawatan);
                    txtJawatan.setTextColor(Color.parseColor("#6F4E37"));
                    txtJawatan.setTextSize(14);
                    txtJawatan.setTypeface(null, android.graphics.Typeface.BOLD);

                    // Alamat
                    TextView txtAlamat = new TextView(ApplicationFormActivity.this);
                    txtAlamat.setText(alamat == null ? "" : alamat);
                    txtAlamat.setTextColor(Color.GRAY);
                    txtAlamat.setTextSize(12);

                    nameLayout.addView(txtNama);
                    nameLayout.addView(txtJawatan);
                    nameLayout.addView(txtAlamat);

                    TextView txtPhone = createGuideText(
                            telefon == null ? "-" : telefon,
                            1.2f
                    );

                    String areaText = "";

                    if (kawasan != null && !kawasan.trim().isEmpty()) {

                        String[] areaList = kawasan.split(";");

                        for (String item : areaList) {
                            if (!item.trim().isEmpty()) {
                                areaText += "• " + item.trim() + "\n";
                            }
                        }

                    } else {
                        areaText = "-";
                    }

                    TextView txtArea = createGuideText(
                            areaText.trim(),
                            2.0f
                    );

                    txtArea.setTextSize(11);


                    row.addView(txtBil);
                    row.addView(nameLayout);
                    row.addView(txtPhone);
                    row.addView(txtArea);

                    layoutRows.addView(row);

                    View divider = new View(
                            ApplicationFormActivity.this
                    );

                    divider.setLayoutParams(new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT, 1
                    ));

                    divider.setBackgroundColor(Color.parseColor("#DCE7DE"));

                    LinearLayout.LayoutParams dividerParams =
                            new LinearLayout.LayoutParams(
                                    ViewGroup.LayoutParams.MATCH_PARENT,
                                    1
                            );

                    divider.setLayoutParams(dividerParams);
                    layoutRows.addView(divider);
                }
            }

            @Override
            public void onCancelled(DatabaseError error) {
                txtLoading.setText(
                        "Ralat: " + error.getMessage()
                );
            }
        });
    }


    private TextView createGuideText(String value, float weight) {

        TextView text = new TextView(ApplicationFormActivity.this);

        text.setText(value);
        text.setTextColor(Color.DKGRAY);
        text.setTextSize(12);
        text.setPadding(5, 5, 5, 5);
        text.setGravity(Gravity.CENTER_VERTICAL);
        text.setLineSpacing(3, 1.0f);

        text.setLayoutParams(new LinearLayout.LayoutParams(
                0,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                weight
        ));

        return text;
    }

    private void openReviewPage() {

        Intent intent = new Intent(
                ApplicationFormActivity.this,
                ReviewApplicationActivity.class
        );

        // Maklumat pemohon
        intent.putExtra("category",
                getIntent().getStringExtra("applicantCategory"));

        intent.putExtra("name",
                ((EditText) findViewById(R.id.etApplicantName)).getText().toString());

        intent.putExtra("position",
                ((EditText) findViewById(R.id.etPosition)).getText().toString());

        intent.putExtra("phone",
                ((EditText) findViewById(R.id.etPhone)).getText().toString());

        intent.putExtra("email",
                ((EditText) findViewById(R.id.etEmail)).getText().toString());

        intent.putExtra("area",
                ((Spinner) findViewById(R.id.spinnerArea)).getSelectedItem().toString());

        // Ahli Majlis Kawasan
        String category = getIntent().getStringExtra("applicantCategory");

        if ("Orang Awam".equals(category)) {
            intent.putExtra("ahliMajlis",
                    ((Spinner) findViewById(R.id.spinnerAhliMajlis))
                            .getSelectedItem().toString());
        }

        intent.putExtra("notes",
                ((EditText) findViewById(R.id.etNotes)).getText().toString());

        // Jenis Kerja
        java.util.ArrayList<String> workTypes = new java.util.ArrayList<>();

        if (((CheckBox) findViewById(R.id.cbPembersihanAwam)).isChecked())
            workTypes.add("Pembersihan Awam/Kawasan");

        if (((CheckBox) findViewById(R.id.cbCantasanPokok)).isChecked())
            workTypes.add("Cantasan/Penebangan Pokok");

        if (((CheckBox) findViewById(R.id.cbPembersihanTanah)).isChecked())
            workTypes.add("Pembersihan Tanah Lapang");

        if (((CheckBox) findViewById(R.id.cbGerakTumpu)).isChecked())
            workTypes.add("Gerak Tumpu/Operasi Bersama Agensi Luar");

        if (((CheckBox) findViewById(R.id.cbAduanBencana)).isChecked())
            workTypes.add("Aduan/Bencana Alam");

        intent.putStringArrayListExtra("workTypes", workTypes);

        // Maklumat aktiviti
        intent.putExtra("location",
                ((EditText) findViewById(R.id.etActivityLocation)).getText().toString());

        intent.putExtra("meetingPlace",
                ((EditText) findViewById(R.id.etMeetingPlace)).getText().toString());

        intent.putExtra("date",
                ((EditText) findViewById(R.id.etActivityDate)).getText().toString());

        intent.putExtra("startTime",
                ((EditText) findViewById(R.id.etStartTime)).getText().toString());

        intent.putExtra("endTime",
                ((EditText) findViewById(R.id.etEndTime)).getText().toString());

        intent.putExtra("participants",
                ((EditText) findViewById(R.id.etParticipantCount)).getText().toString());

        intent.putExtra("attachment",
                ((TextView) findViewById(R.id.txtAttachment)).getText().toString());

        startActivity(intent);
    }


    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == PICK_FILE_REQUEST && resultCode == RESULT_OK && data != null) {

            Uri fileUri = data.getData();

            if (fileUri != null) {

                String fileName = "Fail dipilih";

                Cursor cursor = getContentResolver().query(
                        fileUri,
                        null,
                        null,
                        null,
                        null
                );

                if (cursor != null) {
                    if (cursor.moveToFirst()) {

                        int nameIndex = cursor.getColumnIndex(
                                OpenableColumns.DISPLAY_NAME
                        );

                        if (nameIndex != -1) {
                            fileName = cursor.getString(nameIndex);
                        }
                    }

                    cursor.close();
                }

                TextView txtAttachment = findViewById(R.id.txtAttachment);
                txtAttachment.setText(fileName);
            }
        }
    }
}