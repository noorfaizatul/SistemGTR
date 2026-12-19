package com.example.sistemgtr.admin;

import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import android.print.PrintManager;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.content.Context;
import android.print.PrintAttributes;

import androidx.appcompat.app.AppCompatActivity;

import com.example.sistemgtr.R;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.HashMap;
import java.util.Map;

public class AdminReportFormActivity extends AppCompatActivity {

    private DatabaseReference reportRef;
    private DatabaseReference applicationRef;

    private EditText edtReportDate, edtReportTime, edtReportEndTime;
    private EditText edtReportPlace, edtReportOrganizer, edtReportCouncilMember;

    private EditText edtStaffMPJ, edtStaffJKKK, edtStaffSWM;
    private EditText edtOtherAgencies, edtStaffOther;

    private EditText edtGrassQuantity, edtDrainQuantity;
    private EditText edtTreeQuantity, edtWasteQuantity;
    private EditText edtRubbishQuantity, edtAreaQuantity;
    private EditText edtOtherWork, edtOtherWorkQuantity;

    private EditText edtFollowUp, edtFollowUpDate;

    private EditText edtRemarks, edtRemarksDate;
    private CheckBox chkGrassDone, chkGrassNotDone;
    private CheckBox chkDrainDone, chkDrainNotDone;
    private CheckBox chkTreeDone, chkTreeNotDone;
    private CheckBox chkWasteDone, chkWasteNotDone;
    private CheckBox chkRubbishDone, chkRubbishNotDone;
    private CheckBox chkAreaDone, chkAreaNotDone;
    private CheckBox chkOtherWorkDone, chkOtherWorkNotDone;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_report_form);

        String applicationId = getIntent().getStringExtra("applicationId");

        if (applicationId == null || applicationId.isEmpty()) {
            Toast.makeText(this,
                    "ID permohonan tidak dijumpai.",
                    Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        DatabaseReference root = FirebaseDatabase.getInstance().getReference();

        applicationRef = root.child("applications").child(applicationId);
        reportRef = root.child("reports").child(applicationId);

        initializeViews();

        TextView txtBack = findViewById(R.id.txtBack);
        txtBack.setOnClickListener(v -> finish());

        Button btnSaveDraft = findViewById(R.id.btnSaveDraft);
        Button btnSubmitReport = findViewById(R.id.btnSubmitReport);
        Button btnPrintReport = findViewById(R.id.btnPrintReport);

        btnSaveDraft.setOnClickListener(v -> saveReport("Draf"));
        btnSubmitReport.setOnClickListener(v -> saveReport("Lengkap"));
        btnPrintReport.setOnClickListener(v -> printReport());

        // Ambil maklumat permohonan dahulu.
        loadApplicationDetails();
    }

    private void initializeViews() {

        edtReportDate = findViewById(R.id.edtReportDate);
        edtReportTime = findViewById(R.id.edtReportTime);
        edtReportEndTime = findViewById(R.id.edtReportEndTime);
        edtReportPlace = findViewById(R.id.edtReportPlace);
        edtReportOrganizer = findViewById(R.id.edtReportOrganizer);
        edtReportCouncilMember = findViewById(R.id.edtReportCouncilMember);

        setReadOnly(edtReportDate);
        setReadOnly(edtReportTime);
        setReadOnly(edtReportEndTime);
        setReadOnly(edtReportPlace);
        setReadOnly(edtReportOrganizer);
        setReadOnly(edtReportCouncilMember);

        edtStaffMPJ = findViewById(R.id.edtStaffMPJ);
        edtStaffJKKK = findViewById(R.id.edtStaffJKKK);
        edtStaffSWM = findViewById(R.id.edtStaffSWM);
        edtOtherAgencies = findViewById(R.id.edtOtherAgencies);
        edtStaffOther = findViewById(R.id.edtStaffOther);

        edtGrassQuantity = findViewById(R.id.edtGrassQuantity);
        edtDrainQuantity = findViewById(R.id.edtDrainQuantity);
        edtTreeQuantity = findViewById(R.id.edtTreeQuantity);
        edtWasteQuantity = findViewById(R.id.edtWasteQuantity);
        edtRubbishQuantity = findViewById(R.id.edtRubbishQuantity);
        edtAreaQuantity = findViewById(R.id.edtAreaQuantity);
        edtOtherWork = findViewById(R.id.edtOtherWork);
        edtOtherWorkQuantity = findViewById(R.id.edtOtherWorkQuantity);

        edtFollowUp = findViewById(R.id.edtFollowUp);
        edtFollowUpDate = findViewById(R.id.edtFollowUpDate);

        edtRemarks = findViewById(R.id.edtRemarks);
        edtRemarksDate = findViewById(R.id.edtRemarksDate);

        chkGrassDone = findViewById(R.id.chkGrassDone);
        chkGrassNotDone = findViewById(R.id.chkGrassNotDone);
        chkDrainDone = findViewById(R.id.chkDrainDone);
        chkDrainNotDone = findViewById(R.id.chkDrainNotDone);
        chkTreeDone = findViewById(R.id.chkTreeDone);
        chkTreeNotDone = findViewById(R.id.chkTreeNotDone);
        chkWasteDone = findViewById(R.id.chkWasteDone);
        chkWasteNotDone = findViewById(R.id.chkWasteNotDone);
        chkRubbishDone = findViewById(R.id.chkRubbishDone);
        chkRubbishNotDone = findViewById(R.id.chkRubbishNotDone);
        chkAreaDone = findViewById(R.id.chkAreaDone);
        chkAreaNotDone = findViewById(R.id.chkAreaNotDone);
        chkOtherWorkDone = findViewById(R.id.chkOtherWorkDone);
        chkOtherWorkNotDone = findViewById(R.id.chkOtherWorkNotDone);
    }

    private void setReadOnly(EditText field) {
        field.setFocusable(false);
        field.setFocusableInTouchMode(false);
        field.setClickable(false);
        field.setCursorVisible(false);
        field.setLongClickable(false);
    }

    // AUTOFILL MAKLUMAT DARIPADA PERMOHONAN
    private void loadApplicationDetails() {

        applicationRef.get().addOnSuccessListener(snapshot -> {

            if (snapshot.exists()) {

                setDefaultText(edtReportDate, snapshot.child("activityDate"));
                setDefaultText(edtReportTime, snapshot.child("startTime"));
                setDefaultText(edtReportEndTime, snapshot.child("endTime"));
                setDefaultText(edtReportPlace, snapshot.child("activityLocation"));
                setDefaultText(edtReportOrganizer, snapshot.child("applicantName"));
                setDefaultText(edtReportCouncilMember, snapshot.child("ahliMajlis"));
            }

            // Data laporan sedia ada akan mengatasi maklumat autofill.
            loadExistingReport();

        }).addOnFailureListener(error -> {

            Toast.makeText(this,
                    "Gagal mendapatkan maklumat permohonan.",
                    Toast.LENGTH_SHORT).show();

            loadExistingReport();
        });
    }

    private String getText(EditText editText) {
        return editText.getText().toString().trim();
    }

    private void setDefaultText(EditText editText, DataSnapshot snapshot) {

        String value = snapshot.getValue(String.class);

        if (value != null && !value.trim().isEmpty()) {
            editText.setText(value);
        }
    }

    private void saveReport(String status) {

        if ("Lengkap".equals(status) && !validateReport()) {
            return;
        }

        Map<String, Object> report = new HashMap<>();

        report.put("status", status);

        Map<String, Object> program = new HashMap<>();
        program.put("date", getText(edtReportDate));
        program.put("startTime", getText(edtReportTime));
        program.put("endTime", getText(edtReportEndTime));
        program.put("place", getText(edtReportPlace));
        program.put("organizer", getText(edtReportOrganizer));
        program.put("councilMember", getText(edtReportCouncilMember));

        report.put("program", program);

        Map<String, Object> involvement = new HashMap<>();
        involvement.put("mpj", getText(edtStaffMPJ));
        involvement.put("jkkk", getText(edtStaffJKKK));
        involvement.put("swm", getText(edtStaffSWM));
        involvement.put("otherAgencies", getText(edtOtherAgencies));
        involvement.put("otherCount", getText(edtStaffOther));

        report.put("involvement", involvement);

        Map<String, Object> tasks = new HashMap<>();

        tasks.put("grass", createTask(
                chkGrassDone, chkGrassNotDone, edtGrassQuantity));

        tasks.put("drain", createTask(
                chkDrainDone, chkDrainNotDone, edtDrainQuantity));

        tasks.put("tree", createTask(
                chkTreeDone, chkTreeNotDone, edtTreeQuantity));

        tasks.put("waste", createTask(
                chkWasteDone, chkWasteNotDone, edtWasteQuantity));

        tasks.put("rubbish", createTask(
                chkRubbishDone, chkRubbishNotDone, edtRubbishQuantity));

        tasks.put("area", createTask(
                chkAreaDone, chkAreaNotDone, edtAreaQuantity));

        Map<String, Object> otherWork = createTask(
                chkOtherWorkDone,
                chkOtherWorkNotDone,
                edtOtherWorkQuantity);

        otherWork.put("description", getText(edtOtherWork));
        tasks.put("other", otherWork);

        report.put("tasks", tasks);

        Map<String, Object> followUp = new HashMap<>();
        followUp.put("remarks", getText(edtFollowUp));
        followUp.put("date", getText(edtFollowUpDate));

        report.put("followUp", followUp);

        Map<String, Object> remarks = new HashMap<>();
        remarks.put("remarks", getText(edtRemarks));
        remarks.put("date", getText(edtRemarksDate));

        report.put("remarksAndApproval", remarks);

        report.put("updatedAt", System.currentTimeMillis());

        reportRef.updateChildren(report)
                .addOnSuccessListener(unused -> {

                    Toast.makeText(this,
                            status.equals("Draf")
                                    ? "Draf laporan berjaya disimpan."
                                    : "Laporan berjaya disimpan.",
                            Toast.LENGTH_LONG).show();

                    finish();
                })
                .addOnFailureListener(error -> {

                    Toast.makeText(this,
                            "Gagal menyimpan laporan: " + error.getMessage(),
                            Toast.LENGTH_LONG).show();
                });
    }


    private void printReport() {

        WebView webView = new WebView(this);

        StringBuilder html = new StringBuilder();

        html.append("<html><head><meta charset='UTF-8'>");
        html.append("<style>");

        html.append("@page { size: A4; margin: 12mm; }");
        html.append("body { font-family: Arial; font-size: 11px; color: black; }");
        html.append("table { width:100%; border-collapse:collapse; margin-bottom:12px; }");
        html.append("td, th { border:1px solid black; padding:5px; }");
        html.append("th { background:#ddd; text-align:center; }");
        html.append(".center { text-align:center; }");
        html.append(".title { text-align:center; font-weight:bold; }");
        html.append(".small { font-size:10px; }");
        html.append(".space { height:115px; vertical-align:top; }");
        html.append(".signature { height:25px; text-align:right; vertical-align:bottom; }");
        html.append("</style></head><body>");

        // TAJUK LAPORAN
        html.append("<table><tr>");
        html.append("<td style='border:none;width:75%; text-align:center;' class='title'>");
        html.append("MAJLIS PERBANDARAN JASIN<br>");
        html.append("LAPORAN GOTONG-ROYONG / GERAK TUMPUAN");
        html.append("</td>");
        html.append("<td class='center'><b>PK-JLPB-004/R3</b><br>");
        html.append("No. Pindaan : 02</td>");
        html.append("</tr></table>");

        // MAKLUMAT PROGRAM
        html.append("<table>");
        html.append("<tr>");
        html.append("<td> TARIKH : " + htmlText(getText(edtReportDate)) + "</td>");
        html.append("<td> MASA : " + htmlText(getText(edtReportTime)) + "</td>");
        html.append("<td> HINGGA : " + htmlText(getText(edtReportEndTime)) + "</td>");
        html.append("</tr>");

        html.append("<tr><td colspan='3'>TEMPAT : "
                + htmlText(getText(edtReportPlace)) + "</td></tr>");

        html.append("<tr><td colspan='3'>PENGANJUR : "
                + htmlText(getText(edtReportOrganizer)) + "</td></tr>");

        html.append("<tr><td colspan='3'>AHLI MAJLIS : "
                + htmlText(getText(edtReportCouncilMember)) + "</td></tr>");
        html.append("</table>");

        // PENGLIBATAN
        html.append("<table>");
        html.append("<tr><th colspan='8'>PENGLIBATAN</th></tr>");
        html.append("<tr>");
        html.append("<th rowspan='2'>TENAGA<br>KERJA</th>");
        html.append("<th rowspan='2'>MPJ</th>");
        html.append("<th rowspan='2'>JKKK</th>");
        html.append("<th rowspan='2'>SWM</th>");
        html.append("<th colspan='3'>LAIN-LAIN AGENSI</th>");
        html.append("<th rowspan='2'>JUMLAH</th>");
        html.append("</tr>");
        html.append("<tr><th></th><th></th><th></th></tr>");

        html.append("<tr class='center'>");
        html.append("<td></td>");
        html.append("<td>" + htmlText(getText(edtStaffMPJ)) + "</td>");
        html.append("<td>" + htmlText(getText(edtStaffJKKK)) + "</td>");
        html.append("<td>" + htmlText(getText(edtStaffSWM)) + "</td>");
        html.append("<td colspan='3'>" + htmlText(getText(edtOtherAgencies)) + "</td>");
        html.append("<td>" + htmlText(getText(edtStaffOther)) + "</td>");
        html.append("</tr>");
        html.append("</table>");

        // KERJA-KERJA YANG DILAKSANAKAN
        html.append("<table>");
        html.append("<tr>");
        html.append("<th rowspan='2'>KERJA-KERJA YANG DIPOHON</th>");
        html.append("<th colspan='3'>KERJA-KERJA YANG DILAKSANAKAN</th>");
        html.append("</tr>");
        html.append("<tr>");
        html.append("<th>SELESAI</th>");
        html.append("<th>TIDAK SELESAI</th>");
        html.append("<th>KUANTITI</th>");
        html.append("</tr>");

        html.append(taskRow("Pemotongan Rumput",
                chkGrassDone, chkGrassNotDone, edtGrassQuantity));

        html.append(taskRow("Pengorekan Longkang",
                chkDrainDone, chkDrainNotDone, edtDrainQuantity));

        html.append(taskRow("Penebangan Pokok",
                chkTreeDone, chkTreeNotDone, edtTreeQuantity));

        html.append(taskRow("Pembuangan Sampah",
                chkWasteDone, chkWasteNotDone, edtWasteQuantity));

        html.append(taskRow("Pembersihan Sampah Sarap",
                chkRubbishDone, chkRubbishNotDone, edtRubbishQuantity));

        html.append(taskRow("Pembersihan Kawasan",
                chkAreaDone, chkAreaNotDone, edtAreaQuantity));

        String otherDescription = getText(edtOtherWork);
        if (otherDescription.isEmpty()) {
            otherDescription = "Lain-lain Kerja";
        }

        html.append(taskRow(otherDescription,
                chkOtherWorkDone, chkOtherWorkNotDone, edtOtherWorkQuantity));

        html.append("</table>");

        // SYOR TINDAKAN SUSULAN
        html.append("<table>");
        html.append("<tr><td class='space'>SYOR TINDAKAN SUSULAN :<br><br>");
        html.append(htmlText(getText(edtFollowUp)));
        html.append("</td></tr>");

        html.append("<tr><td style='border-top:none;height:35px'>");
        html.append("Tarikh : " + htmlText(getText(edtFollowUpDate)));
        html.append("<div class='signature'>(Tandatangan &amp; Cop PKA)</div>");
        html.append("</td></tr>");
        html.append("</table>");

        // ULASAN & PERAKUAN
        html.append("<table>");
        html.append("<tr><td class='space'>ULASAN &amp; PERAKUAN :<br><br>");
        html.append(htmlText(getText(edtRemarks)));
        html.append("</td></tr>");

        html.append("<tr><td style='border-top:none;height:35px'>");
        html.append("Tarikh : " + htmlText(getText(edtRemarksDate)));
        html.append("<div class='signature'>(Tandatangan &amp; Cop AL)</div>");
        html.append("</td></tr>");
        html.append("</table>");

        html.append("</body></html>");

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageFinished(WebView view, String url) {

                PrintManager printManager =
                        (PrintManager) getSystemService(Context.PRINT_SERVICE);

                String jobName = "Laporan Gotong-Royong MPJ";

                printManager.print(
                        jobName,
                        view.createPrintDocumentAdapter(jobName),
                        new PrintAttributes.Builder()
                                .setMediaSize(PrintAttributes.MediaSize.ISO_A4)
                                .setMinMargins(PrintAttributes.Margins.NO_MARGINS)
                                .build()
                );
            }
        });

        webView.loadDataWithBaseURL(
                null,
                html.toString(),
                "text/html",
                "UTF-8",
                null
        );
    }

    private String taskRow(String name,
                           CheckBox done,
                           CheckBox notDone,
                           EditText quantity) {

        return "<tr>"
                + "<td>" + htmlText(name) + "</td>"
                + "<td class='center'>" + (done.isChecked() ? "&#10003;" : "") + "</td>"
                + "<td class='center'>" + (notDone.isChecked() ? "&#10003;" : "") + "</td>"
                + "<td class='center'>" + htmlText(getText(quantity)) + "</td>"
                + "</tr>";
    }


    // ELAK TEKS MENGGANGGU KOD HTML
    private String htmlText(String value) {

        if (value == null) return "";

        return value.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("\n", "<br>");
    }



    private boolean validateReport() {

        // 1. Maklumat program
        if (getText(edtReportDate).isEmpty() ||
                getText(edtReportTime).isEmpty() ||
                getText(edtReportEndTime).isEmpty() ||
                getText(edtReportPlace).isEmpty() ||
                getText(edtReportOrganizer).isEmpty()) {

            Toast.makeText(this,
                    "Sila lengkapkan maklumat program.",
                    Toast.LENGTH_LONG).show();
            return false;
        }

        // 2. Maklumat penglibatan
        if (getText(edtStaffMPJ).isEmpty() ||
                getText(edtStaffJKKK).isEmpty() ||
                getText(edtStaffSWM).isEmpty()) {

            Toast.makeText(this,
                    "Sila lengkapkan maklumat penglibatan.",
                    Toast.LENGTH_LONG).show();
            return false;
        }

        // 3. Sekurang-kurangnya satu jenis kerja mesti dipilih
        boolean hasSelectedTask =
                isTaskSelected(chkGrassDone, chkGrassNotDone) ||
                        isTaskSelected(chkDrainDone, chkDrainNotDone) ||
                        isTaskSelected(chkTreeDone, chkTreeNotDone) ||
                        isTaskSelected(chkWasteDone, chkWasteNotDone) ||
                        isTaskSelected(chkRubbishDone, chkRubbishNotDone) ||
                        isTaskSelected(chkAreaDone, chkAreaNotDone) ||
                        isTaskSelected(chkOtherWorkDone, chkOtherWorkNotDone);

        if (!hasSelectedTask) {
            Toast.makeText(this,
                    "Sila pilih sekurang-kurangnya satu kerja yang dilaksanakan.",
                    Toast.LENGTH_LONG).show();
            return false;
        }

        // 4. Kuantiti wajib jika kerja ditandakan Selesai
        if ((chkGrassDone.isChecked() && getText(edtGrassQuantity).isEmpty()) ||
                (chkDrainDone.isChecked() && getText(edtDrainQuantity).isEmpty()) ||
                (chkTreeDone.isChecked() && getText(edtTreeQuantity).isEmpty()) ||
                (chkWasteDone.isChecked() && getText(edtWasteQuantity).isEmpty()) ||
                (chkRubbishDone.isChecked() && getText(edtRubbishQuantity).isEmpty()) ||
                (chkAreaDone.isChecked() && getText(edtAreaQuantity).isEmpty()) ||
                (chkOtherWorkDone.isChecked() &&
                        (getText(edtOtherWork).isEmpty() ||
                                getText(edtOtherWorkQuantity).isEmpty()))) {

            Toast.makeText(this,
                    "Sila isi keterangan dan bilangan bagi kerja yang selesai.",
                    Toast.LENGTH_LONG).show();
            return false;
        }

        // 5. Kerja lain yang diisi mesti mempunyai status
        if (!getText(edtOtherWork).isEmpty() &&
                !isTaskSelected(chkOtherWorkDone, chkOtherWorkNotDone)) {

            Toast.makeText(this,
                    "Sila pilih status bagi kerja lain.",
                    Toast.LENGTH_LONG).show();
            return false;
        }

        return true;
    }


    private boolean isTaskSelected(CheckBox done, CheckBox notDone) {
        return done.isChecked() != notDone.isChecked();
    }

    private Map<String, Object> createTask(
            CheckBox done,
            CheckBox notDone,
            EditText quantity) {

        Map<String, Object> task = new HashMap<>();

        task.put("completed", done.isChecked());
        task.put("notCompleted", notDone.isChecked());
        task.put("quantity", getText(quantity));

        return task;
    }

    private void loadExistingReport() {

        reportRef.get().addOnSuccessListener(snapshot -> {

            if (!snapshot.exists()) {
                return;
            }

            setText(edtReportDate, snapshot.child("program/date"));
            setText(edtReportTime, snapshot.child("program/startTime"));
            setText(edtReportEndTime, snapshot.child("program/endTime"));
            setText(edtReportPlace, snapshot.child("program/place"));
            setText(edtReportOrganizer, snapshot.child("program/organizer"));
            setText(edtReportCouncilMember, snapshot.child("program/councilMember"));

            setText(edtStaffMPJ, snapshot.child("involvement/mpj"));
            setText(edtStaffJKKK, snapshot.child("involvement/jkkk"));
            setText(edtStaffSWM, snapshot.child("involvement/swm"));
            setText(edtOtherAgencies, snapshot.child("involvement/otherAgencies"));
            setText(edtStaffOther, snapshot.child("involvement/otherCount"));

            loadTask(snapshot, "grass",
                    chkGrassDone, chkGrassNotDone, edtGrassQuantity);

            loadTask(snapshot, "drain",
                    chkDrainDone, chkDrainNotDone, edtDrainQuantity);

            loadTask(snapshot, "tree",
                    chkTreeDone, chkTreeNotDone, edtTreeQuantity);

            loadTask(snapshot, "waste",
                    chkWasteDone, chkWasteNotDone, edtWasteQuantity);

            loadTask(snapshot, "rubbish",
                    chkRubbishDone, chkRubbishNotDone, edtRubbishQuantity);

            loadTask(snapshot, "area",
                    chkAreaDone, chkAreaNotDone, edtAreaQuantity);

            loadTask(snapshot, "other",
                    chkOtherWorkDone, chkOtherWorkNotDone,
                    edtOtherWorkQuantity);

            setText(edtOtherWork, snapshot.child("tasks/other/description"));

            setText(edtFollowUp, snapshot.child("followUp/remarks"));
            setText(edtFollowUpDate, snapshot.child("followUp/date"));

            setText(edtRemarks, snapshot.child("remarksAndApproval/remarks"));
            setText(edtRemarksDate, snapshot.child("remarksAndApproval/date"));
        });
    }

    private void setText(EditText editText, DataSnapshot snapshot) {

        String value = snapshot.getValue(String.class);

        if (value != null) {
            editText.setText(value);
        }
    }

    private void loadTask(
            DataSnapshot snapshot,
            String taskName,
            CheckBox done,
            CheckBox notDone,
            EditText quantity) {

        DataSnapshot task = snapshot.child("tasks").child(taskName);

        Boolean completed = task.child("completed").getValue(Boolean.class);
        Boolean notCompleted = task.child("notCompleted").getValue(Boolean.class);

        done.setChecked(completed != null && completed);
        notDone.setChecked(notCompleted != null && notCompleted);

        setText(quantity, task.child("quantity"));
    }
}
