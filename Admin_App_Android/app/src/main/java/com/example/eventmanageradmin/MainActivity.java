package com.example.eventmanageradmin;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    private TextView tvEventCount;
    private EditText etSearchEvent;
    private ListView listViewEvents;
    private Button btnSyncCloud, btnAddEvent;

    private DatabaseHelper dbHelper;
    private ArrayList<String> eventDisplayList;
    private ArrayList<Long> eventIdList;
    private ArrayList<String> eventNameList;
    private ArrayList<String> eventDateList;
    private ArrayList<String> eventLocationList;
    private ArrayAdapter<String> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dbHelper = new DatabaseHelper(this);

        tvEventCount = findViewById(R.id.tvEventCount);
        etSearchEvent = findViewById(R.id.etSearchEvent);
        listViewEvents = findViewById(R.id.listViewEvents);
        btnSyncCloud = findViewById(R.id.btnSyncCloud);
        btnAddEvent = findViewById(R.id.btnAddEvent);

        eventDisplayList = new ArrayList<>();
        eventIdList = new ArrayList<>();
        eventNameList = new ArrayList<>();
        eventDateList = new ArrayList<>();
        eventLocationList = new ArrayList<>();

        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, eventDisplayList);
        listViewEvents.setAdapter(adapter);

        btnAddEvent.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AddEventActivity.class);
            startActivity(intent);
        });

        btnSyncCloud.setOnClickListener(v ->
                CloudSyncHelper.syncAllToCloud(this, dbHelper, true)
        );

        etSearchEvent.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                loadEvents(s.toString().trim());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        listViewEvents.setOnItemClickListener((parent, view, position, id) -> {
            Intent intent = new Intent(MainActivity.this, EventDetailActivity.class);
            intent.putExtra("EVENT_ID", eventIdList.get(position));
            intent.putExtra("EVENT_NAME", eventNameList.get(position));
            intent.putExtra("EVENT_DATE", eventDateList.get(position));
            intent.putExtra("EVENT_LOCATION", eventLocationList.get(position));
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadEvents(etSearchEvent.getText().toString().trim());
        // Automatically sync changes to the cloud in the background when online
        CloudSyncHelper.syncAllToCloud(this, dbHelper, false);
    }

    private void loadEvents(String keyword) {
        eventDisplayList.clear();
        eventIdList.clear();
        eventNameList.clear();
        eventDateList.clear();
        eventLocationList.clear();

        Cursor cursor = keyword.isEmpty() ? dbHelper.getAllEvents() : dbHelper.searchEvents(keyword);

        if (cursor != null && cursor.moveToFirst()) {
            do {
                long id = cursor.getLong(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_EVENT_ID));
                String name = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_EVENT_NAME));
                String date = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_EVENT_DATE));
                String location = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_EVENT_LOCATION));
                String organiser = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_EVENT_ORGANISER));
                String type = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_EVENT_TYPE));
                String status = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_EVENT_STATUS));

                int sessionCount = dbHelper.getSessionCountForEvent(id);

                eventIdList.add(id);
                eventNameList.add(name);
                eventDateList.add(date);
                eventLocationList.add(location);

                eventDisplayList.add(
                        name + " (" + type + " - " + status + ")\n"
                                + "Date: " + date + " | Location: " + location + "\n"
                                + "Organiser: " + organiser + " | Sessions: " + sessionCount
                );
            } while (cursor.moveToNext());
        }
        if (cursor != null) cursor.close();

        adapter.notifyDataSetChanged();
        tvEventCount.setText("Total Events: " + eventDisplayList.size());
    }
}