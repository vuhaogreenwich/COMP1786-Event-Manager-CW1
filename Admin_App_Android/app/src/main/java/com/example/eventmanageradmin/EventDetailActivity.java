package com.example.eventmanageradmin;

import android.content.ContentValues;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.util.Patterns;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;
import com.journeyapps.barcodescanner.BarcodeEncoder;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.Locale;
import java.util.Map;

public class EventDetailActivity extends AppCompatActivity {

    private TextView tvDetailName, tvDetailInfo, tvTotalSessions;
    private Button btnEditEvent, btnAddSession, btnDeleteEvent, btnDeleteAllSessions, btnExportSchedule;
    private EditText etSearchSession;
    private ListView listViewSessions;

    private DatabaseHelper dbHelper;
    private long eventId;
    private String eventName = "";
    private String eventDate = "";
    private String eventLocation = "";

    private ArrayList<String> sessionList;
    private ArrayList<Long> sessionIdList;
    private ArrayList<String> sessionDetailList;
    private ArrayList<String> sessionQrDataList;

    private ArrayList<String> sessionNameList;
    private ArrayList<String> sessionTimeList;
    private ArrayList<String> sessionSpeakerList;
    private ArrayList<String> sessionRoomList;
    private ArrayList<String> sessionTypeList;
    private ArrayList<String> sessionDescList;

    private ArrayAdapter<String> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_event_detail);

        dbHelper = new DatabaseHelper(this);

        tvDetailName = findViewById(R.id.tvDetailName);
        tvDetailInfo = findViewById(R.id.tvDetailInfo);
        tvTotalSessions = findViewById(R.id.tvTotalSessions);
        btnEditEvent = findViewById(R.id.btnEditEvent);
        btnAddSession = findViewById(R.id.btnAddSession);
        btnDeleteEvent = findViewById(R.id.btnDeleteEvent);
        btnDeleteAllSessions = findViewById(R.id.btnDeleteAllSessions);
        btnExportSchedule = findViewById(R.id.btnExportSchedule);
        etSearchSession = findViewById(R.id.etSearchSession);
        listViewSessions = findViewById(R.id.listViewSessions);

        eventId = getIntent().getLongExtra("EVENT_ID", -1);
        eventName = getIntent().getStringExtra("EVENT_NAME");
        eventDate = getIntent().getStringExtra("EVENT_DATE");
        eventLocation = getIntent().getStringExtra("EVENT_LOCATION");

        if (eventName == null) eventName = "";
        if (eventDate == null) eventDate = "";
        if (eventLocation == null) eventLocation = "";

        updateEventHeaderUI();

        sessionList = new ArrayList<>();
        sessionIdList = new ArrayList<>();
        sessionDetailList = new ArrayList<>();
        sessionQrDataList = new ArrayList<>();
        sessionNameList = new ArrayList<>();
        sessionTimeList = new ArrayList<>();
        sessionSpeakerList = new ArrayList<>();
        sessionRoomList = new ArrayList<>();
        sessionTypeList = new ArrayList<>();
        sessionDescList = new ArrayList<>();

        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, sessionList);
        listViewSessions.setAdapter(adapter);

        loadSessions("");

        btnEditEvent.setOnClickListener(v -> showEditEventDialog());
        btnAddSession.setOnClickListener(v -> showSessionFormDialog(-1, "", "", "", "", "Workshop", ""));
        btnDeleteEvent.setOnClickListener(v -> confirmDeleteEvent());
        btnDeleteAllSessions.setOnClickListener(v -> confirmDeleteAllSessions());
        btnExportSchedule.setOnClickListener(v -> exportScheduleToTxt());

        etSearchSession.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                loadSessions(s.toString().trim());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        listViewSessions.setOnItemClickListener((parent, view, position, id) -> showSessionDetailDialog(position));

        listViewSessions.setOnItemLongClickListener((parent, view, position, id) -> {
            confirmDeleteSingleSession(sessionIdList.get(position));
            return true;
        });
    }

    private void updateEventHeaderUI() {
        tvDetailName.setText(eventName);
        tvDetailInfo.setText("Date: " + eventDate + " | Location: " + eventLocation);
    }

    private boolean isValidDate(String dateStr) {
        if (!dateStr.matches("\\d{2}/\\d{2}/\\d{4}")) {
            return false;
        }
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
        sdf.setLenient(false);
        try {
            sdf.parse(dateStr);
            return true;
        } catch (ParseException e) {
            return false;
        }
    }

    private void showEditEventDialog() {
        Cursor cursor = dbHelper.getEventById(eventId);
        if (cursor == null || !cursor.moveToFirst()) {
            if (cursor != null) cursor.close();
            Toast.makeText(this, "Event data not found!", Toast.LENGTH_SHORT).show();
            return;
        }

        String curName = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_EVENT_NAME));
        String curDate = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_EVENT_DATE));
        String curLocation = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_EVENT_LOCATION));
        String curOrganiser = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_EVENT_ORGANISER));
        String curType = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_EVENT_TYPE));
        String curStatus = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_EVENT_STATUS));
        String curDesc = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_EVENT_DESC));
        String curEmail = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_EVENT_EMAIL));
        String curPhone = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_EVENT_PHONE));
        cursor.close();

        ScrollView scrollView = new ScrollView(this);
        LinearLayout container = new LinearLayout(this);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setPadding(48, 24, 48, 12);
        scrollView.addView(container);

        EditText etName = createFormInput(container, "Event Name *", curName, InputType.TYPE_CLASS_TEXT);
        EditText etDate = createFormInput(container, "Date (DD/MM/YYYY) *", curDate, InputType.TYPE_CLASS_DATETIME);
        EditText etLocation = createFormInput(container, "Location *", curLocation, InputType.TYPE_CLASS_TEXT);
        EditText etOrganiser = createFormInput(container, "Organiser *", curOrganiser, InputType.TYPE_CLASS_TEXT);

        TextView tvTypeLabel = new TextView(this);
        tvTypeLabel.setText("Event Type");
        tvTypeLabel.setTextSize(12f);
        tvTypeLabel.setPadding(0, 12, 0, 4);
        container.addView(tvTypeLabel);

        Spinner spType = new Spinner(this);
        String[] types = {"Conference", "Workshop", "Seminar", "Social", "Other"};
        spType.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, types));
        for (int i = 0; i < types.length; i++) {
            if (types[i].equalsIgnoreCase(curType)) {
                spType.setSelection(i);
                break;
            }
        }
        container.addView(spType);

        TextView tvStatusLabel = new TextView(this);
        tvStatusLabel.setText("Status");
        tvStatusLabel.setTextSize(12f);
        tvStatusLabel.setPadding(0, 12, 0, 4);
        container.addView(tvStatusLabel);

        Spinner spStatus = new Spinner(this);
        String[] statuses = {"Upcoming", "Completed", "Cancelled"};
        spStatus.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, statuses));
        for (int i = 0; i < statuses.length; i++) {
            if (statuses[i].equalsIgnoreCase(curStatus)) {
                spStatus.setSelection(i);
                break;
            }
        }
        container.addView(spStatus);

        EditText etDesc = createFormInput(container, "Description (Optional)", curDesc, InputType.TYPE_CLASS_TEXT);
        EditText etEmail = createFormInput(container, "Contact Email (Optional)", curEmail, InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
        EditText etPhone = createFormInput(container, "Contact Phone (Optional)", curPhone, InputType.TYPE_CLASS_PHONE);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Edit Event")
                .setView(scrollView)
                .setPositiveButton("Update", null)
                .setNegativeButton("Cancel", null)
                .create();

        dialog.setOnShowListener(d -> {
            Button btnUpdate = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
            btnUpdate.setOnClickListener(v -> {
                etName.setError(null);
                etDate.setError(null);
                etLocation.setError(null);
                etOrganiser.setError(null);
                etEmail.setError(null);
                etPhone.setError(null);

                String name = etName.getText().toString().trim();
                String date = etDate.getText().toString().trim();
                String location = etLocation.getText().toString().trim();
                String organiser = etOrganiser.getText().toString().trim();
                String type = spType.getSelectedItem().toString();
                String status = spStatus.getSelectedItem().toString();
                String desc = etDesc.getText().toString().trim();
                String email = etEmail.getText().toString().trim();
                String phone = etPhone.getText().toString().trim();

                boolean isValid = true;

                if (name.isEmpty()) {
                    etName.setError("Event name is required");
                    isValid = false;
                }
                if (date.isEmpty()) {
                    etDate.setError("Event date is required");
                    isValid = false;
                } else if (!isValidDate(date)) {
                    etDate.setError("Invalid date (use valid DD/MM/YYYY)");
                    isValid = false;
                }
                if (location.isEmpty()) {
                    etLocation.setError("Location is required");
                    isValid = false;
                }
                if (organiser.isEmpty()) {
                    etOrganiser.setError("Organiser is required");
                    isValid = false;
                }
                if (!email.isEmpty() && !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                    etEmail.setError("Invalid email format");
                    isValid = false;
                }
                if (!phone.isEmpty() && !Patterns.PHONE.matcher(phone).matches()) {
                    etPhone.setError("Invalid phone format");
                    isValid = false;
                }

                if (!isValid) {
                    Toast.makeText(this, "Please fix the highlighted errors!", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (dbHelper.isEventExistsExcludingId(eventId, name, date)) {
                    Toast.makeText(this, "Another event with the same name and date already exists!", Toast.LENGTH_LONG).show();
                    return;
                }

                boolean updated = dbHelper.updateEvent(eventId, name, date, location, organiser, type, status, desc, email, phone);
                if (updated) {
                    eventName = name;
                    eventDate = date;
                    eventLocation = location;
                    updateEventHeaderUI();
                    loadSessions(etSearchSession.getText().toString().trim());
                    Toast.makeText(this, "Event updated successfully!", Toast.LENGTH_SHORT).show();
                    dialog.dismiss();
                } else {
                    Toast.makeText(this, "Failed to update event!", Toast.LENGTH_SHORT).show();
                }
            });
        });

        dialog.show();
    }

    private EditText createFormInput(LinearLayout parent, String label, String value, int inputType) {
        TextView tv = new TextView(this);
        tv.setText(label);
        tv.setTextSize(12f);
        tv.setPadding(0, 12, 0, 2);
        parent.addView(tv);

        EditText et = new EditText(this);
        et.setText(value != null ? value : "");
        et.setInputType(inputType);
        et.setTextSize(14f);
        parent.addView(et);
        return et;
    }

    private void showSessionDetailDialog(int position) {
        long sessionId = sessionIdList.get(position);
        String detailText = sessionDetailList.get(position);
        String qrContent = sessionQrDataList.get(position);

        new AlertDialog.Builder(this)
                .setTitle("Session Details")
                .setMessage(detailText)
                .setPositiveButton("Edit", (dialog, which) -> showSessionFormDialog(
                        sessionId,
                        sessionNameList.get(position),
                        sessionTimeList.get(position),
                        sessionSpeakerList.get(position),
                        sessionRoomList.get(position),
                        sessionTypeList.get(position),
                        sessionDescList.get(position)
                ))
                .setNeutralButton("QR Code", (dialog, which) -> showSessionQrDialog(detailText, qrContent))
                .setNegativeButton("Delete", (dialog, which) -> confirmDeleteSingleSession(sessionId))
                .show();
    }

    private void confirmDeleteSingleSession(long sessionId) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Session")
                .setMessage("Are you sure you want to delete this session?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    if (dbHelper.deleteSession(sessionId)) {
                        Toast.makeText(this, "Session deleted successfully", Toast.LENGTH_SHORT).show();
                        loadSessions(etSearchSession.getText().toString().trim());
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private String cleanText(String input) {
        if (input == null) return "";
        String normalized = Normalizer.normalize(input, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .replace('\u0111', 'd')
                .replace('\u0110', 'D');
        return normalized.replaceAll("[\\r\\n]+", " ").trim();
    }

    private void exportScheduleToTxt() {
        Cursor cursor = dbHelper.getSessionsForEvent(eventId);
        if (cursor == null || !cursor.moveToFirst()) {
            if (cursor != null) cursor.close();
            Toast.makeText(this, "No sessions to export", Toast.LENGTH_SHORT).show();
            return;
        }

        StringBuilder sb = new StringBuilder();
        sb.append("EVENT SCHEDULE\n");
        sb.append("==============================\n");
        sb.append("Event   : ").append(eventName).append("\n");
        sb.append("Date    : ").append(eventDate).append("\n");
        sb.append("Location: ").append(eventLocation).append("\n");
        sb.append("==============================\n\n");

        int index = 1;
        do {
            String sName = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_SESSION_NAME));
            String sTime = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_SESSION_TIME));
            String sType = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_SESSION_TYPE));
            String sRoom = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_SESSION_ROOM));

            String sSpeaker = "";
            int speakerIdx = cursor.getColumnIndex(DatabaseHelper.COL_SESSION_SPEAKER);
            if (speakerIdx != -1 && cursor.getString(speakerIdx) != null) {
                sSpeaker = cursor.getString(speakerIdx);
            }

            sb.append(index++).append(". ").append(sName).append(" (").append(sType).append(")\n");
            sb.append("   Time   : ").append(sTime).append("\n");
            sb.append("   Room   : ").append(sRoom).append("\n");
            if (!sSpeaker.isEmpty()) {
                sb.append("   Speaker: ").append(sSpeaker).append("\n");
            }
            sb.append("\n");
        } while (cursor.moveToNext());
        cursor.close();

        String fileName = "event_" + eventId + "_schedule.txt";
        byte[] bytes = sb.toString().getBytes(StandardCharsets.UTF_8);

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                ContentValues values = new ContentValues();
                values.put(MediaStore.Downloads.DISPLAY_NAME, fileName);
                values.put(MediaStore.Downloads.MIME_TYPE, "text/plain");
                values.put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS);

                Uri uri = getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values);
                if (uri == null) throw new Exception("Cannot create file in Downloads");

                try (OutputStream os = getContentResolver().openOutputStream(uri)) {
                    if (os == null) throw new Exception("Cannot open output stream");
                    os.write(bytes);
                }
            } else {
                File downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
                if (!downloadsDir.exists() && !downloadsDir.mkdirs()) {
                    throw new Exception("Cannot access Downloads folder");
                }
                File outFile = new File(downloadsDir, fileName);
                try (FileOutputStream fos = new FileOutputStream(outFile)) {
                    fos.write(bytes);
                }
            }

            Toast.makeText(this, "Exported to Downloads/" + fileName, Toast.LENGTH_LONG).show();
        } catch (Exception e) {
            Toast.makeText(this, "Export failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void loadSessions(String query) {
        sessionList.clear();
        sessionIdList.clear();
        sessionDetailList.clear();
        sessionQrDataList.clear();
        sessionNameList.clear();
        sessionTimeList.clear();
        sessionSpeakerList.clear();
        sessionRoomList.clear();
        sessionTypeList.clear();
        sessionDescList.clear();

        Cursor cursor;
        if (query.isEmpty()) {
            cursor = dbHelper.getSessionsForEvent(eventId);
        } else {
            cursor = dbHelper.searchSessions(eventId, query);
        }

        if (cursor != null && cursor.moveToFirst()) {
            do {
                long sId = cursor.getLong(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_SESSION_ID));
                String sName = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_SESSION_NAME));
                String sTime = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_SESSION_TIME));
                String sType = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_SESSION_TYPE));
                String sRoom = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_SESSION_ROOM));

                String sSpeaker = "";
                int speakerIdx = cursor.getColumnIndex(DatabaseHelper.COL_SESSION_SPEAKER);
                if (speakerIdx != -1) {
                    String val = cursor.getString(speakerIdx);
                    if (val != null) sSpeaker = val;
                }

                String sDesc = "";
                int descIdx = cursor.getColumnIndex(DatabaseHelper.COL_SESSION_DESC);
                if (descIdx != -1) {
                    String val = cursor.getString(descIdx);
                    if (val != null) sDesc = val;
                }

                sessionList.add("#" + sId + " - " + sName + " (" + sType + ")\nTime: " + sTime + " | Room: " + (sRoom.isEmpty() ? "-" : sRoom));
                sessionIdList.add(sId);
                sessionNameList.add(sName);
                sessionTimeList.add(sTime);
                sessionSpeakerList.add(sSpeaker);
                sessionRoomList.add(sRoom);
                sessionTypeList.add(sType);
                sessionDescList.add(sDesc);

                String detailText = "Session ID: #" + sId
                        + "\nEvent: " + eventName
                        + "\nSession: " + sName
                        + "\nType: " + sType
                        + "\nTime: " + sTime
                        + "\nRoom: " + (sRoom.isEmpty() ? "-" : sRoom)
                        + "\nSpeaker: " + (sSpeaker.isEmpty() ? "-" : sSpeaker)
                        + "\nDescription: " + (sDesc.isEmpty() ? "-" : sDesc);

                String qrCompact = "Event: " + cleanText(eventName)
                        + " | Session: " + cleanText(sName)
                        + " | Type: " + cleanText(sType)
                        + " | Time: " + cleanText(sTime)
                        + " | Room: " + cleanText(sRoom)
                        + (sSpeaker.isEmpty() ? "" : " | Speaker: " + cleanText(sSpeaker));

                sessionDetailList.add(detailText);
                sessionQrDataList.add(qrCompact);
            } while (cursor.moveToNext());
        }
        if (cursor != null) cursor.close();

        adapter.notifyDataSetChanged();

        int total = dbHelper.getSessionCountForEvent(eventId);
        tvTotalSessions.setText("Total Sessions: " + total);
    }

    private void showSessionQrDialog(String displayText, String qrContent) {
        try {
            Map<EncodeHintType, Object> hints = new EnumMap<>(EncodeHintType.class);
            hints.put(EncodeHintType.CHARACTER_SET, "UTF-8");
            hints.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.L);
            hints.put(EncodeHintType.MARGIN, 3);

            MultiFormatWriter writer = new MultiFormatWriter();
            BitMatrix bitMatrix = writer.encode(qrContent, BarcodeFormat.QR_CODE, 800, 800, hints);
            Bitmap bitmap = new BarcodeEncoder().createBitmap(bitMatrix);

            ImageView imageView = new ImageView(this);
            imageView.setImageBitmap(bitmap);
            imageView.setAdjustViewBounds(true);
            imageView.setMaxHeight(650);
            imageView.setPadding(24, 24, 24, 12);

            new AlertDialog.Builder(this)
                    .setTitle("Session QR Code")
                    .setMessage(displayText)
                    .setView(imageView)
                    .setPositiveButton("Close", null)
                    .show();
        } catch (Exception e) {
            Toast.makeText(this, "Failed to generate QR code: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void showSessionFormDialog(long sessionId, String oldName, String oldTime,
                                       String oldSpeaker, String oldRoom, String oldType, String oldDesc) {
        boolean isEdit = sessionId > 0;
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(isEdit ? "Edit Session (#" + sessionId + ")" : "Add New Session");

        View view = LayoutInflater.from(this).inflate(R.layout.dialog_add_session, null);
        EditText etSessionName = view.findViewById(R.id.etSessionName);
        EditText etSessionTime = view.findViewById(R.id.etSessionTime);
        EditText etSessionSpeaker = view.findViewById(R.id.etSessionSpeaker);
        EditText etSessionRoom = view.findViewById(R.id.etSessionRoom);
        EditText etSessionDesc = view.findViewById(R.id.etSessionDesc);
        Spinner spSessionType = view.findViewById(R.id.spSessionType);

        String[] types = {"Workshop", "Presentation", "Panel Discussion", "Networking", "Keynote", "Others"};
        ArrayAdapter<String> typeAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, types);
        spSessionType.setAdapter(typeAdapter);

        if (isEdit) {
            etSessionName.setText(oldName);
            etSessionTime.setText(oldTime);
            etSessionSpeaker.setText(oldSpeaker);
            etSessionRoom.setText(oldRoom);
            etSessionDesc.setText(oldDesc);
            for (int i = 0; i < types.length; i++) {
                if (types[i].equalsIgnoreCase(oldType)) {
                    spSessionType.setSelection(i);
                    break;
                }
            }
        }

        builder.setView(view);
        builder.setPositiveButton(isEdit ? "Update" : "Save", (dialog, which) -> {
            String sName = etSessionName.getText().toString().trim();
            String sTime = etSessionTime.getText().toString().trim();
            String sSpeaker = etSessionSpeaker.getText().toString().trim();
            String sRoom = etSessionRoom.getText().toString().trim();
            String sDesc = etSessionDesc.getText().toString().trim();
            String sType = spSessionType.getSelectedItem().toString();

            if (sName.isEmpty() || sTime.isEmpty()) {
                Toast.makeText(this, "Session Name and Time are required!", Toast.LENGTH_SHORT).show();
                return;
            }

            if (isEdit) {
                boolean updated = dbHelper.updateSession(sessionId, sName, sTime, sSpeaker, sRoom, sType, sDesc);
                if (updated) {
                    Toast.makeText(this, "Session updated successfully!", Toast.LENGTH_SHORT).show();
                    loadSessions(etSearchSession.getText().toString().trim());
                }
            } else {
                long res = dbHelper.insertSession(sName, sTime, sSpeaker, sRoom, sType, sDesc, eventId);
                if (res > 0) {
                    Toast.makeText(this, "Session added successfully!", Toast.LENGTH_SHORT).show();
                    loadSessions(etSearchSession.getText().toString().trim());
                }
            }
        });
        builder.setNegativeButton("Cancel", null);
        builder.show();
    }

    private void confirmDeleteEvent() {
        new AlertDialog.Builder(this)
                .setTitle("Delete Event")
                .setMessage("Deleting this event will also delete all its sessions! Are you sure?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    if (dbHelper.deleteEvent(eventId)) {
                        Toast.makeText(this, "Event deleted successfully", Toast.LENGTH_SHORT).show();
                        finish();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void confirmDeleteAllSessions() {
        new AlertDialog.Builder(this)
                .setTitle("Delete All Sessions")
                .setMessage("Are you sure you want to delete all sessions for this event?")
                .setPositiveButton("Delete All", (dialog, which) -> {
                    dbHelper.deleteAllSessionsForEvent(eventId);
                    Toast.makeText(this, "All sessions deleted", Toast.LENGTH_SHORT).show();
                    loadSessions("");
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}