package com.example.sistemgtr.publicuser;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import android.widget.Button;
import android.widget.Toast;
import android.app.AlertDialog;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.HashMap;
import java.util.Map;

import com.example.sistemgtr.utils.EmailJSHelper;
import org.json.JSONObject;

import androidx.appcompat.app.AppCompatActivity;

import com.example.sistemgtr.R;

public class ReviewApplicationActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_review_application);

        // Butang kembali
        TextView btnBackReview = findViewById(R.id.btnBack);
        btnBackReview.setOnClickListener(v -> finish());

        btnBackReview.setOnClickListener(v -> finish());

        // Butang kembali ke borang
        findViewById(R.id.btnBackToForm).setOnClickListener(v -> finish());


        // Ambil maklumat daripada ApplicationFormActivity
        String category = getIntent().getStringExtra("category");
        String name = getIntent().getStringExtra("name");
        String position = getIntent().getStringExtra("position");
        String phone = getIntent().getStringExtra("phone");
        String email = getIntent().getStringExtra("email");
        String area = getIntent().getStringExtra("area");
        String ahliMajlis = getIntent().getStringExtra("ahliMajlis");
        String notes = getIntent().getStringExtra("notes");

        // Paparkan maklumat pemohon
        ((TextView) findViewById(R.id.reviewCategory))
                .setText(category);

        ((TextView) findViewById(R.id.reviewApplicantName))
                .setText("Nama Pemohon: " + name);

        ((TextView) findViewById(R.id.reviewPosition))
                .setText("Jawatan: " + position);

        ((TextView) findViewById(R.id.reviewPhone))
                .setText("No. Telefon: " + phone);

        ((TextView) findViewById(R.id.reviewEmail))
                .setText("Email: " + email);

        ((TextView) findViewById(R.id.reviewArea))
                .setText("Kawasan DUN: " + area);

        TextView txtAhliMajlis = findViewById(R.id.reviewAhliMajlis);

        if ("Orang Awam".equals(category)) {
            txtAhliMajlis.setVisibility(View.VISIBLE);
            txtAhliMajlis.setText("Ahli Majlis Kawasan: " + ahliMajlis);
        }

        if (notes == null || notes.trim().isEmpty()) {
            notes = "Tiada";
        }

        ((TextView) findViewById(R.id.reviewNotes))
                .setText("Catatan / Keperluan: " + notes);


        // Ambil maklumat aktiviti
        java.util.ArrayList<String> workTypes =
                getIntent().getStringArrayListExtra("workTypes");

        String location = getIntent().getStringExtra("location");
        String meetingPlace = getIntent().getStringExtra("meetingPlace");
        String date = getIntent().getStringExtra("date");
        String startTime = getIntent().getStringExtra("startTime");
        String endTime = getIntent().getStringExtra("endTime");
        String participants = getIntent().getStringExtra("participants");
        String attachment = getIntent().getStringExtra("attachment");

        // Paparkan Jenis Kerja
        String workTypesText = "Tiada";

        if (workTypes != null && !workTypes.isEmpty()) {
            workTypesText = "• " + android.text.TextUtils.join("\n• ", workTypes);
        }

        ((TextView) findViewById(R.id.reviewWorkTypes))
                .setText("Jenis Kerja:\n" + workTypesText);

        // Paparkan maklumat lokasi dan aktiviti
        ((TextView) findViewById(R.id.reviewLocation))
                .setText("Lokasi Gotong-Royong: " + location);

        ((TextView) findViewById(R.id.reviewMeetingPlace))
                .setText("Tempat Berkumpul: " + meetingPlace);

        ((TextView) findViewById(R.id.reviewDate))
                .setText("Tarikh Gotong-Royong: " + date);

        ((TextView) findViewById(R.id.reviewStartTime))
                .setText("Masa Mula: " + startTime);

        ((TextView) findViewById(R.id.reviewEndTime))
                .setText("Masa Tamat: " + endTime);

        ((TextView) findViewById(R.id.reviewParticipants))
                .setText("Bilangan Peserta: " + participants);

        // Paparkan lampiran
        if (attachment == null || attachment.equals("Tiada fail dipilih")) {
            attachment = "Tiada";
        }

        ((TextView) findViewById(R.id.reviewAttachment))
                .setText("Lampiran: " + attachment);

        // Butang Sahkan & Hantar
        Button btnConfirmSubmit = findViewById(R.id.btnConfirmSubmit);

        btnConfirmSubmit.setOnClickListener(v -> {
            submitApplication();
        });

    }


    private void submitApplication() {

        Button btnConfirmSubmit = findViewById(R.id.btnConfirmSubmit);
        btnConfirmSubmit.setEnabled(false);

        FirebaseAuth.getInstance().signInAnonymously()
                .addOnCompleteListener(this, authTask -> {

                    if (!authTask.isSuccessful()) {
                        btnConfirmSubmit.setEnabled(true);
                        Toast.makeText(this,
                                "Gagal mengesahkan pengguna. Sila cuba lagi.",
                                Toast.LENGTH_LONG).show();
                        return;
                    }

                    String uid = FirebaseAuth.getInstance()
                            .getCurrentUser().getUid();

                    DatabaseReference root = FirebaseDatabase.getInstance()
                            .getReference();

                    DatabaseReference applicationsRef = root.child("applications");

                    String applicationId = applicationsRef.push().getKey();

                    if (applicationId == null) {
                        btnConfirmSubmit.setEnabled(true);
                        Toast.makeText(this,
                                "Gagal menjana nombor permohonan.",
                                Toast.LENGTH_LONG).show();
                        return;
                    }

                    String referenceNumber = "GTR-" + System.currentTimeMillis();

                    Intent intent = getIntent();

                    Map<String, Object> application = new HashMap<>();

                    application.put("referenceNumber", referenceNumber);
                    application.put("applicantCategory", intent.getStringExtra("category"));
                    application.put("applicantName", intent.getStringExtra("name"));
                    application.put("position", intent.getStringExtra("position"));
                    application.put("phoneNumber", intent.getStringExtra("phone"));
                    application.put("email", intent.getStringExtra("email"));
                    application.put("area", intent.getStringExtra("area"));
                    application.put("ahliMajlis", intent.getStringExtra("ahliMajlis"));
                    application.put("notes", intent.getStringExtra("notes"));
                    application.put("workTypes", intent.getStringArrayListExtra("workTypes"));
                    application.put("activityLocation", intent.getStringExtra("location"));
                    application.put("meetingPlace", intent.getStringExtra("meetingPlace"));
                    application.put("activityDate", intent.getStringExtra("date"));
                    application.put("startTime", intent.getStringExtra("startTime"));
                    application.put("endTime", intent.getStringExtra("endTime"));
                    application.put("participantCount", intent.getStringExtra("participants"));
                    application.put("attachments", intent.getStringExtra("attachment"));

                    application.put("status", "Baru");
                    application.put("submittedAt",
                            com.google.firebase.database.ServerValue.TIMESTAMP);
                    application.put("updatedAt",
                            com.google.firebase.database.ServerValue.TIMESTAMP);
                    application.put("createdBy", uid);

                    // Status Lookup Record
                    Map<String, Object> statusRecord = new HashMap<>();
                    statusRecord.put("email", intent.getStringExtra("email"));
                    statusRecord.put("status", "Baru");
                    statusRecord.put("createdBy", uid);

                    // Save both records together
                    Map<String, Object> updates = new HashMap<>();

                    updates.put("applications/" + applicationId, application);
                    updates.put("statusLookup/" + referenceNumber, statusRecord);

                    root.updateChildren(updates)
                            .addOnCompleteListener(task -> {

                                btnConfirmSubmit.setEnabled(true);

                                if (task.isSuccessful()) {

                                    try {
                                        JSONObject emailParams = new JSONObject();

                                        emailParams.put("email",
                                                intent.getStringExtra("email"));

                                        emailParams.put("reference_number",
                                                referenceNumber);

                                        emailParams.put("applicant_name",
                                                intent.getStringExtra("name"));

                                        emailParams.put("activity_date",
                                                intent.getStringExtra("date"));

                                        emailParams.put("activity_location",
                                                intent.getStringExtra("location"));

                                        EmailJSHelper.sendEmail(
                                                "template_bix02o9",
                                                emailParams,
                                                new EmailJSHelper.EmailCallback() {

                                                    @Override
                                                    public void onSuccess() {
                                                        runOnUiThread(() ->
                                                                Toast.makeText(
                                                                        ReviewApplicationActivity.this,
                                                                        "E-mel pengesahan berjaya dihantar.",
                                                                        Toast.LENGTH_SHORT
                                                                ).show()
                                                        );
                                                    }

                                                    @Override
                                                    public void onFailure(String error) {
                                                        runOnUiThread(() ->
                                                                Toast.makeText(
                                                                        ReviewApplicationActivity.this,
                                                                        "EmailJS Error: " + error,
                                                                        Toast.LENGTH_LONG
                                                                ).show()
                                                        );
                                                    }
                                                }
                                        );

                                    } catch (Exception e) {
                                        e.printStackTrace();
                                    }

                                    Intent confirmationIntent = new Intent(
                                            ReviewApplicationActivity.this,
                                            ConfirmationActivity.class
                                    );

                                    confirmationIntent.putExtra(
                                            "referenceNumber",
                                            referenceNumber
                                    );

                                    startActivity(confirmationIntent);
                                    finish();

                                } else {

                                    Toast.makeText(this,
                                            "Permohonan gagal dihantar. Sila cuba lagi.",
                                            Toast.LENGTH_LONG).show();
                                }
                            });
                });
    }

}
