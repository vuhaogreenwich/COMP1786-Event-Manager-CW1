package com.example.eventmanageradmin;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "EventManager.db";
    private static final int DATABASE_VERSION = 1;

    // Events Table
    public static final String TABLE_EVENTS = "events";
    public static final String COL_EVENT_ID = "id";
    public static final String COL_EVENT_NAME = "name";
    public static final String COL_EVENT_DATE = "date";
    public static final String COL_EVENT_LOCATION = "location";
    public static final String COL_EVENT_ORGANISER = "organiser";
    public static final String COL_EVENT_TYPE = "type";
    public static final String COL_EVENT_STATUS = "status";
    public static final String COL_EVENT_DESC = "description";
    public static final String COL_EVENT_EMAIL = "email";
    public static final String COL_EVENT_PHONE = "phone";

    // Sessions Table
    public static final String TABLE_SESSIONS = "sessions";
    public static final String COL_SESSION_ID = "id";
    public static final String COL_SESSION_NAME = "name";
    public static final String COL_SESSION_TIME = "time";
    public static final String COL_SESSION_SPEAKER = "speaker";
    public static final String COL_SESSION_ROOM = "room";
    public static final String COL_SESSION_TYPE = "type";
    public static final String COL_SESSION_DESC = "description";
    public static final String COL_SESSION_EVENT_ID = "event_id";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        // Enable foreign key support for cascade delete
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createEventTable = "CREATE TABLE " + TABLE_EVENTS + " ("
                + COL_EVENT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_EVENT_NAME + " TEXT NOT NULL, "
                + COL_EVENT_DATE + " TEXT NOT NULL, "
                + COL_EVENT_LOCATION + " TEXT NOT NULL, "
                + COL_EVENT_ORGANISER + " TEXT NOT NULL, "
                + COL_EVENT_TYPE + " TEXT NOT NULL, "
                + COL_EVENT_STATUS + " TEXT NOT NULL, "
                + COL_EVENT_DESC + " TEXT, "
                + COL_EVENT_EMAIL + " TEXT, "
                + COL_EVENT_PHONE + " TEXT);";

        String createSessionTable = "CREATE TABLE " + TABLE_SESSIONS + " ("
                + COL_SESSION_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_SESSION_NAME + " TEXT NOT NULL, "
                + COL_SESSION_TIME + " TEXT NOT NULL, "
                + COL_SESSION_SPEAKER + " TEXT, "
                + COL_SESSION_ROOM + " TEXT, "
                + COL_SESSION_TYPE + " TEXT NOT NULL, "
                + COL_SESSION_DESC + " TEXT, "
                + COL_SESSION_EVENT_ID + " INTEGER NOT NULL, "
                + "FOREIGN KEY(" + COL_SESSION_EVENT_ID + ") REFERENCES "
                + TABLE_EVENTS + "(" + COL_EVENT_ID + ") ON DELETE CASCADE);";

        db.execSQL(createEventTable);
        db.execSQL(createSessionTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_SESSIONS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_EVENTS);
        onCreate(db);
    }

    // Check duplicate event by name and date
    public boolean isEventExists(String name, String date) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_EVENTS, new String[]{COL_EVENT_ID},
                COL_EVENT_NAME + "=? AND " + COL_EVENT_DATE + "=?",
                new String[]{name, date}, null, null, null);
        boolean exists = (cursor.getCount() > 0);
        cursor.close();
        return exists;
    }

    // Check duplicate event excluding the current event being edited
    public boolean isEventExistsExcludingId(long excludeEventId, String name, String date) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_EVENTS, new String[]{COL_EVENT_ID},
                COL_EVENT_ID + "!=? AND " + COL_EVENT_NAME + "=? AND " + COL_EVENT_DATE + "=?",
                new String[]{String.valueOf(excludeEventId), name, date}, null, null, null);
        boolean exists = (cursor.getCount() > 0);
        cursor.close();
        return exists;
    }

    // Insert new event
    public long insertEvent(String name, String date, String location, String organiser,
                            String type, String status, String desc, String email, String phone) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_EVENT_NAME, name);
        values.put(COL_EVENT_DATE, date);
        values.put(COL_EVENT_LOCATION, location);
        values.put(COL_EVENT_ORGANISER, organiser);
        values.put(COL_EVENT_TYPE, type);
        values.put(COL_EVENT_STATUS, status);
        values.put(COL_EVENT_DESC, desc);
        values.put(COL_EVENT_EMAIL, email);
        values.put(COL_EVENT_PHONE, phone);

        return db.insert(TABLE_EVENTS, null, values);
    }

    // Get all events
    public Cursor getAllEvents() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_EVENTS + " ORDER BY " + COL_EVENT_ID + " DESC", null);
    }

    // Get single event details by ID
    public Cursor getEventById(long eventId) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_EVENTS + " WHERE " + COL_EVENT_ID + "=?",
                new String[]{String.valueOf(eventId)});
    }

    // Update an existing event
    public boolean updateEvent(long eventId, String name, String date, String location, String organiser,
                               String type, String status, String desc, String email, String phone) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_EVENT_NAME, name);
        values.put(COL_EVENT_DATE, date);
        values.put(COL_EVENT_LOCATION, location);
        values.put(COL_EVENT_ORGANISER, organiser);
        values.put(COL_EVENT_TYPE, type);
        values.put(COL_EVENT_STATUS, status);
        values.put(COL_EVENT_DESC, desc);
        values.put(COL_EVENT_EMAIL, email);
        values.put(COL_EVENT_PHONE, phone);

        return db.update(TABLE_EVENTS, values, COL_EVENT_ID + "=?",
                new String[]{String.valueOf(eventId)}) > 0;
    }

    // Delete event (associated sessions deleted automatically via cascade)
    public boolean deleteEvent(long eventId) {
        SQLiteDatabase db = this.getWritableDatabase();
        return db.delete(TABLE_EVENTS, COL_EVENT_ID + "=?", new String[]{String.valueOf(eventId)}) > 0;
    }

    // Insert session for an event
    public long insertSession(String name, String time, String speaker, String room,
                              String type, String desc, long eventId) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_SESSION_NAME, name);
        values.put(COL_SESSION_TIME, time);
        values.put(COL_SESSION_SPEAKER, speaker);
        values.put(COL_SESSION_ROOM, room);
        values.put(COL_SESSION_TYPE, type);
        values.put(COL_SESSION_DESC, desc);
        values.put(COL_SESSION_EVENT_ID, eventId);

        return db.insert(TABLE_SESSIONS, null, values);
    }

    // Update an existing session
    public boolean updateSession(long sessionId, String name, String time, String speaker,
                                 String room, String type, String desc) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_SESSION_NAME, name);
        values.put(COL_SESSION_TIME, time);
        values.put(COL_SESSION_SPEAKER, speaker);
        values.put(COL_SESSION_ROOM, room);
        values.put(COL_SESSION_TYPE, type);
        values.put(COL_SESSION_DESC, desc);

        return db.update(TABLE_SESSIONS, values, COL_SESSION_ID + "=?",
                new String[]{String.valueOf(sessionId)}) > 0;
    }

    // Get sessions for a specific event
    public Cursor getSessionsForEvent(long eventId) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_SESSIONS + " WHERE " + COL_SESSION_EVENT_ID + "=? ORDER BY " + COL_SESSION_ID + " DESC",
                new String[]{String.valueOf(eventId)});
    }

    // Delete a single session
    public boolean deleteSession(long sessionId) {
        SQLiteDatabase db = this.getWritableDatabase();
        return db.delete(TABLE_SESSIONS, COL_SESSION_ID + "=?", new String[]{String.valueOf(sessionId)}) > 0;
    }

    // Delete all sessions for a specific event
    public boolean deleteAllSessionsForEvent(long eventId) {
        SQLiteDatabase db = this.getWritableDatabase();
        return db.delete(TABLE_SESSIONS, COL_SESSION_EVENT_ID + "=?", new String[]{String.valueOf(eventId)}) > 0;
    }

    // Count sessions for an event
    public int getSessionCountForEvent(long eventId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_SESSIONS + " WHERE " + COL_SESSION_EVENT_ID + "=?",
                new String[]{String.valueOf(eventId)});
        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();
        return count;
    }

    // Universal Smart Search across name, description, date, and organiser
    public Cursor searchEvents(String keyword) {
        SQLiteDatabase db = this.getReadableDatabase();
        if (keyword == null || keyword.trim().isEmpty()) {
            return getAllEvents();
        }

        String query = "SELECT * FROM " + TABLE_EVENTS + " WHERE "
                + COL_EVENT_NAME + " LIKE ? OR "
                + COL_EVENT_DESC + " LIKE ? OR "
                + COL_EVENT_DATE + " LIKE ? OR "
                + COL_EVENT_ORGANISER + " LIKE ? "
                + "ORDER BY " + COL_EVENT_ID + " DESC";

        String searchPattern = "%" + keyword.trim() + "%";
        return db.rawQuery(query, new String[]{searchPattern, searchPattern, searchPattern, searchPattern});
    }

    // Search sessions within an event by name or description
    public Cursor searchSessions(long eventId, String keyword) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT * FROM " + TABLE_SESSIONS + " WHERE " + COL_SESSION_EVENT_ID + " = ?"
                + " AND (" + COL_SESSION_NAME + " LIKE ? OR " + COL_SESSION_DESC + " LIKE ?)"
                + " ORDER BY " + COL_SESSION_ID + " DESC";
        String pattern = "%" + keyword.trim() + "%";
        return db.rawQuery(query, new String[]{String.valueOf(eventId), pattern, pattern});
    }
}