package com.example.eventmanageradmin;

import android.os.Bundle;
import android.util.Patterns;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Locale;

public class AddEventActivity extends AppCompatActivity {

    private EditText etName, etDate, etLocation, etOrganiser, etDesc, etEmail, etPhone;
    private Spinner spType, spStatus;
    private Button btnSave;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_event);

        dbHelper = new DatabaseHelper(this);

        etName = findViewById(R.id.etName);
        etDate = findViewById(R.id.etDate);
        etLocation = findViewById(R.id.etLocation);
        etOrganiser = findViewById(R.id.etOrganiser);
        etDesc = findViewById(R.id.etDesc);
        etEmail = findViewById(R.id.etEmail);
        etPhone = findViewById(R.id.etPhone);
        spType = findViewById(R.id.spType);
        spStatus = findViewById(R.id.spStatus);
        btnSave = findViewById(R.id.btnSave);

        setupSpinners();

        btnSave.setOnClickListener(v -> validateAndConfirm());
    }

    private void setupSpinners() {
        String[] types = {"Conference", "Workshop", "Seminar", "Social", "Other"};
        ArrayAdapter<String> typeAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, types);
        spType.setAdapter(typeAdapter);

        String[] statuses = {"Upcoming", "Completed", "Cancelled"};
        ArrayAdapter<String> statusAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, statuses);
        spStatus.setAdapter(statusAdapter);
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

    private void validateAndConfirm() {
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
        String desc = etDesc.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        String type = spType.getSelectedItem().toString();
        String status = spStatus.getSelectedItem().toString();

        boolean isValid = true;

        // Validation for all required fields simultaneously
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

        // Validation for optional fields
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

        // Check duplicated event (Name + Date)
        if (dbHelper.isEventExists(name, date)) {
            Toast.makeText(this, "An event with the same name and date already exists!", Toast.LENGTH_LONG).show();
            return;
        }

        // Confirmation dialog showing all required + optional fields
        String details = "Name: " + name
                + "\nDate: " + date
                + "\nLocation: " + location
                + "\nOrganiser: " + organiser
                + "\nType: " + type
                + "\nStatus: " + status
                + "\nDescription: " + (desc.isEmpty() ? "(None)" : desc)
                + "\nContact Email: " + (email.isEmpty() ? "(None)" : email)
                + "\nContact Phone: " + (phone.isEmpty() ? "(None)" : phone);

        new AlertDialog.Builder(this)
                .setTitle("Confirm Event Details")
                .setMessage(details)
                .setPositiveButton("Save", (dialog, which) -> {
                    long id = dbHelper.insertEvent(name, date, location, organiser, type, status, desc, email, phone);
                    if (id > 0) {
                        Toast.makeText(this, "Event added successfully!", Toast.LENGTH_SHORT).show();
                        finish();
                    } else {
                        Toast.makeText(this, "Failed to save event!", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Edit", null)
                .show();
    }
}