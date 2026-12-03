package com.example.eventmanageradmin;

import android.content.Context;
import android.database.Cursor;
import android.net.ConnectivityManager;
import android.net.NetworkCapabilities;
import android.widget.Toast;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.WriteBatch;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class CloudSyncHelper {

    public static boolean isNetworkAvailable(Context context) {
        ConnectivityManager cm = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
        if (cm == null) return false;
        NetworkCapabilities capabilities = cm.getNetworkCapabilities(cm.getActiveNetwork());
        return capabilities != null && (
                capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
                        capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) ||
                        capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)
        );
    }

    public static void syncAllToCloud(Context context, DatabaseHelper dbHelper, boolean showFeedbackToast) {
        if (!isNetworkAvailable(context)) {
            if (showFeedbackToast) {
                Toast.makeText(context, "No internet connection! Please check your network.", Toast.LENGTH_LONG).show();
            }
            return;
        }

        FirebaseFirestore firestore = FirebaseFirestore.getInstance();
        Cursor eventCursor = dbHelper.getAllEvents();

        Map<String, Map<String, Object>> localEventsMap = new HashMap<>();
        Set<String> localIds = new HashSet<>();

        if (eventCursor != null && eventCursor.moveToFirst()) {
            do {
                long eId = eventCursor.getLong(eventCursor.getColumnIndexOrThrow(DatabaseHelper.COL_EVENT_ID));
                String docId = String.valueOf(eId);
                localIds.add(docId);

                Map<String, Object> eventData = new HashMap<>();
                eventData.put("id", eId);
                eventData.put("name", eventCursor.getString(eventCursor.getColumnIndexOrThrow(DatabaseHelper.COL_EVENT_NAME)));
                eventData.put("date", eventCursor.getString(eventCursor.getColumnIndexOrThrow(DatabaseHelper.COL_EVENT_DATE)));
                eventData.put("location", eventCursor.getString(eventCursor.getColumnIndexOrThrow(DatabaseHelper.COL_EVENT_LOCATION)));
                eventData.put("organiser", eventCursor.getString(eventCursor.getColumnIndexOrThrow(DatabaseHelper.COL_EVENT_ORGANISER)));
                eventData.put("type", eventCursor.getString(eventCursor.getColumnIndexOrThrow(DatabaseHelper.COL_EVENT_TYPE)));
                eventData.put("status", eventCursor.getString(eventCursor.getColumnIndexOrThrow(DatabaseHelper.COL_EVENT_STATUS)));
                eventData.put("description", eventCursor.getString(eventCursor.getColumnIndexOrThrow(DatabaseHelper.COL_EVENT_DESC)));
                eventData.put("email", eventCursor.getString(eventCursor.getColumnIndexOrThrow(DatabaseHelper.COL_EVENT_EMAIL)));
                eventData.put("phone", eventCursor.getString(eventCursor.getColumnIndexOrThrow(DatabaseHelper.COL_EVENT_PHONE)));

                // Attach child sessions to the event document
                List sessionsList = new ArrayList();
                Cursor sCursor = dbHelper.getSessionsForEvent(eId);
                if (sCursor != null && sCursor.moveToFirst()) {
                    do {
                        Map<String, Object> sMap = new HashMap<>();
                        sMap.put("id", sCursor.getLong(sCursor.getColumnIndexOrThrow(DatabaseHelper.COL_SESSION_ID)));
                        sMap.put("name", sCursor.getString(sCursor.getColumnIndexOrThrow(DatabaseHelper.COL_SESSION_NAME)));
                        sMap.put("time", sCursor.getString(sCursor.getColumnIndexOrThrow(DatabaseHelper.COL_SESSION_TIME)));
                        sMap.put("speaker", sCursor.getString(sCursor.getColumnIndexOrThrow(DatabaseHelper.COL_SESSION_SPEAKER)));
                        sMap.put("room", sCursor.getString(sCursor.getColumnIndexOrThrow(DatabaseHelper.COL_SESSION_ROOM)));
                        sMap.put("type", sCursor.getString(sCursor.getColumnIndexOrThrow(DatabaseHelper.COL_SESSION_TYPE)));
                        sMap.put("description", sCursor.getString(sCursor.getColumnIndexOrThrow(DatabaseHelper.COL_SESSION_DESC)));
                        sessionsList.add(sMap);
                    } while (sCursor.moveToNext());
                }
                if (sCursor != null) sCursor.close();

                eventData.put("sessions", sessionsList);
                localEventsMap.put(docId, eventData);
            } while (eventCursor.moveToNext());
        }
        if (eventCursor != null) eventCursor.close();

        // Upsert current local events and remove cloud documents deleted locally
        firestore.collection("events").get()
                .addOnSuccessListener(querySnapshot -> {
                    WriteBatch batch = firestore.batch();

                    for (DocumentSnapshot doc : querySnapshot.getDocuments()) {
                        if (!localIds.contains(doc.getId())) {
                            batch.delete(doc.getReference());
                        }
                    }

                    for (Map.Entry<String, Map<String, Object>> entry : localEventsMap.entrySet()) {
                        batch.set(firestore.collection("events").document(entry.getKey()), entry.getValue());
                    }

                    batch.commit()
                            .addOnSuccessListener(unused -> {
                                if (showFeedbackToast) {
                                    Toast.makeText(
                                            context,
                                            "Synced " + localEventsMap.size() + " event(s) to Cloud!",
                                            Toast.LENGTH_SHORT
                                    ).show();
                                }
                            })
                            .addOnFailureListener(e -> {
                                if (showFeedbackToast) {
                                    Toast.makeText(
                                            context,
                                            "Cloud sync failed: " + e.getMessage(),
                                            Toast.LENGTH_LONG
                                    ).show();
                                }
                            });
                })
                .addOnFailureListener(e -> {
                    if (showFeedbackToast) {
                        Toast.makeText(
                                context,
                                "Cannot connect to Cloud: " + e.getMessage(),
                                Toast.LENGTH_LONG
                        ).show();
                    }
                });
    }
}