package com.example.attendancecounter;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.util.ArrayList;
import java.util.List;

public class DatabaseHandler extends SQLiteOpenHelper {

    // Database Version
    private static final int DATABASE_VERSION = 2;
    private static final String DATABASE_NAME = "AttendanceDB";

    // ========== TABLE NAMES ==========
    public static final String TABLE_USERS = "users";
    public static final String TABLE_CLUBS = "clubs";
    public static final String TABLE_CLUB_MEMBERS = "club_members";
    public static final String TABLE_SESSIONS = "sessions";
    public static final String TABLE_ATTENDANCE = "member_attendance"; // ADDED!

    // ========== COMMON COLUMN NAMES ==========
    public static final String COLUMN_ID = "id";

    // ========== USERS TABLE COLUMNS ==========
    public static final String COLUMN_NAME = "name";
    public static final String COLUMN_MATRIC = "matric_no";
    public static final String COLUMN_PASSWORD = "password";

    // ========== CLUBS TABLE COLUMNS ==========
    public static final String COLUMN_CLUB_ID = "club_id";
    public static final String COLUMN_CLUB_NAME = "club_name";
    public static final String COLUMN_CLUB_PRESIDENT = "president_matric";

    // ========== CLUB MEMBERS TABLE COLUMNS ==========
    public static final String COLUMN_MEMBER_ID = "member_id";
    public static final String COLUMN_MEMBER_NAME = "member_name";
    public static final String COLUMN_MEMBER_MATRIC = "member_matric";
    public static final String COLUMN_EMAIL = "email";
    public static final String COLUMN_PHONE = "phone";
    public static final String COLUMN_POSITION = "position";
    public static final String COLUMN_CLUB_ID_FK = "club_id";

    // ========== SESSIONS TABLE COLUMNS ==========
    public static final String COLUMN_SESSION_ID = "session_id";
    public static final String COLUMN_SESSION_TITLE = "session_title";
    public static final String COLUMN_SESSION_DATE = "session_date";
    public static final String COLUMN_TOTAL_MEMBERS = "total_members";
    public static final String COLUMN_PRESENT_COUNT = "present_count";
    public static final String COLUMN_ATTENDANCE_RATE = "attendance_rate";
    public static final String COLUMN_NOTES = "notes";

    public DatabaseHandler(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // ========== CREATE ALL TABLES ==========

        // 1. USERS TABLE
        String CREATE_USERS_TABLE = "CREATE TABLE " + TABLE_USERS + "("
                + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COLUMN_NAME + " TEXT,"
                + COLUMN_MATRIC + " TEXT UNIQUE,"
                + COLUMN_PASSWORD + " TEXT"
                + ")";
        db.execSQL(CREATE_USERS_TABLE);

        // 2. CLUBS TABLE
        String CREATE_CLUBS_TABLE = "CREATE TABLE " + TABLE_CLUBS + "("
                + COLUMN_CLUB_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COLUMN_CLUB_NAME + " TEXT,"
                + COLUMN_CLUB_PRESIDENT + " TEXT"
                + ")";
        db.execSQL(CREATE_CLUBS_TABLE);

        // 3. CLUB MEMBERS TABLE (with ALL columns needed)
        String CREATE_CLUB_MEMBERS_TABLE = "CREATE TABLE " + TABLE_CLUB_MEMBERS + "("
                + COLUMN_MEMBER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COLUMN_MEMBER_NAME + " TEXT,"
                + COLUMN_MEMBER_MATRIC + " TEXT,"
                + COLUMN_EMAIL + " TEXT,"
                + COLUMN_PHONE + " TEXT,"
                + COLUMN_POSITION + " TEXT,"
                + COLUMN_CLUB_ID_FK + " INTEGER"
                + ")";
        db.execSQL(CREATE_CLUB_MEMBERS_TABLE);

        // 4. SESSIONS TABLE
        String CREATE_SESSIONS_TABLE = "CREATE TABLE " + TABLE_SESSIONS + "("
                + COLUMN_SESSION_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COLUMN_SESSION_TITLE + " TEXT,"
                + COLUMN_SESSION_DATE + " TEXT,"
                + COLUMN_TOTAL_MEMBERS + " INTEGER,"
                + COLUMN_PRESENT_COUNT + " INTEGER,"
                + COLUMN_ATTENDANCE_RATE + " REAL,"
                + COLUMN_NOTES + " TEXT,"
                + COLUMN_CLUB_ID_FK + " INTEGER"
                + ")";
        db.execSQL(CREATE_SESSIONS_TABLE);

        // 5. ATTENDANCE TABLE (ADDED for saveMemberAttendance method!)
        String CREATE_ATTENDANCE_TABLE = "CREATE TABLE " + TABLE_ATTENDANCE + "("
                + "attendance_id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "member_id INTEGER,"
                + "session_id INTEGER,"
                + "status TEXT"
                + ")";
        db.execSQL(CREATE_ATTENDANCE_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Drop all tables
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_CLUBS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_CLUB_MEMBERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_SESSIONS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ATTENDANCE);

        // Create tables again
        onCreate(db);
    }
    // ========== USER METHODS ==========

    // Add new user - used in RegisterActivity
    public boolean addUser(String name, String matric, String password) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_NAME, name);
        values.put(COLUMN_MATRIC, matric);
        values.put(COLUMN_PASSWORD, password);

        long result = db.insert(TABLE_USERS, null, values);
        db.close();
        return result != -1;
    }

    // Check user login - used in LoginActivity
    public boolean checkUser(String matric, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_USERS +
                        " WHERE " + COLUMN_MATRIC + " = ? AND " +
                        COLUMN_PASSWORD + " = ?",
                new String[]{matric, password});
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        db.close();
        return exists;
    }

    // Check if matric exists - used in RegisterActivity
    public boolean checkMatricExists(String matric) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_USERS +
                        " WHERE " + COLUMN_MATRIC + " = ?",
                new String[]{matric});
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        db.close();
        return exists;
    }

    // Get user name by matric - used in MainActivity, SettingsActivity
    public String getUserName(String matric) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT " + COLUMN_NAME + " FROM " + TABLE_USERS +
                        " WHERE " + COLUMN_MATRIC + " = ?",
                new String[]{matric});

        String name = "";
        if (cursor.moveToFirst()) {
            name = cursor.getString(0);
        }
        cursor.close();
        db.close();
        return name;
    }

    // ========== CLUB METHODS ==========

    // Add new club - used in RegisterActivity
    public boolean addClub(String clubName, String presidentMatric) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_CLUB_NAME, clubName);
        values.put(COLUMN_CLUB_PRESIDENT, presidentMatric);

        long result = db.insert(TABLE_CLUBS, null, values);
        db.close();
        return result != -1;
    }

    // Get club ID - used in MANY activities
    public int getClubId(String clubName, String presidentMatric) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT " + COLUMN_CLUB_ID + " FROM " + TABLE_CLUBS +
                        " WHERE " + COLUMN_CLUB_NAME + " = ? AND " +
                        COLUMN_CLUB_PRESIDENT + " = ?",
                new String[]{clubName, presidentMatric});

        int clubId = -1;
        if (cursor.moveToFirst()) {
            clubId = cursor.getInt(0);
        }
        cursor.close();
        db.close();
        return clubId;
    }

    // Get club name - used in LoginActivity
    public String getClubName(String presidentMatric) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT " + COLUMN_CLUB_NAME + " FROM " + TABLE_CLUBS +
                        " WHERE " + COLUMN_CLUB_PRESIDENT + " = ?",
                new String[]{presidentMatric});

        String clubName = "My Club";
        if (cursor.moveToFirst()) {
            clubName = cursor.getString(0);
        }
        cursor.close();
        db.close();
        return clubName;
    }
    // Get all clubs where user is president
    public List<String[]> getClubsByPresident(String matric) {
        List<String[]> clubs = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT " + COLUMN_CLUB_ID + ", " + COLUMN_CLUB_NAME +
                        " FROM " + TABLE_CLUBS +
                        " WHERE " + COLUMN_CLUB_PRESIDENT + " = ?",
                new String[]{matric}
        );

        if (cursor.moveToFirst()) {
            do {
                clubs.add(new String[]{
                        cursor.getString(0), // club_id
                        cursor.getString(1)  // club_name
                });
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
        return clubs;
    }


    // Check if user is president - used in LoginActivity
    public boolean isPresident(String matric) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_CLUBS +
                        " WHERE " + COLUMN_CLUB_PRESIDENT + " = ?",
                new String[]{matric});
        boolean isPresident = cursor.getCount() > 0;
        cursor.close();
        db.close();
        return isPresident;
    }

    // ========== CLUB MEMBERS METHODS ==========

    // Add club member - used in AddMemberActivity (with ALL 6 parameters)
    public boolean addClubMember(String name, String matric, String email,
                                 String phone, String position, int clubId) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_MEMBER_NAME, name);
        values.put(COLUMN_MEMBER_MATRIC, matric);
        values.put(COLUMN_EMAIL, email);
        values.put(COLUMN_PHONE, phone);
        values.put(COLUMN_POSITION, position);
        values.put(COLUMN_CLUB_ID_FK, clubId);

        long result = db.insert(TABLE_CLUB_MEMBERS, null, values);
        db.close();
        return result != -1;
    }

    // Get club members - used in MembersActivity
    public List<String[]> getClubMembers(int clubId) {
        List<String[]> members = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery("SELECT " + COLUMN_MEMBER_ID + ", " + COLUMN_MEMBER_NAME + ", " +
                        COLUMN_MEMBER_MATRIC + ", " + COLUMN_EMAIL + ", " +
                        COLUMN_PHONE + ", " + COLUMN_POSITION +
                        " FROM " + TABLE_CLUB_MEMBERS +
                        " WHERE " + COLUMN_CLUB_ID_FK + " = ?",
                new String[]{String.valueOf(clubId)});

        if (cursor.moveToFirst()) {
            do {
                String id = cursor.getString(0);
                String name = cursor.getString(1);
                String matric = cursor.getString(2);
                String email = cursor.getString(3);
                String phone = cursor.getString(4);
                String position = cursor.getString(5);
                members.add(new String[]{id, name, matric, email, phone, position});
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return members;
    }

    // Delete club member - used in MembersActivity
    public boolean deleteClubMember(int memberId) {
        SQLiteDatabase db = this.getWritableDatabase();
        int result = db.delete(TABLE_CLUB_MEMBERS, COLUMN_MEMBER_ID + " = ?",
                new String[]{String.valueOf(memberId)});
        db.close();
        return result > 0;
    }

    // Get club members for attendance - used in TakeAttendanceActivity
    public List<String[]> getClubMembersForAttendance(int clubId) {
        // Returns only ID, Name, Matric for attendance checkboxes
        List<String[]> members = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery("SELECT " + COLUMN_MEMBER_ID + ", " +
                        COLUMN_MEMBER_NAME + ", " + COLUMN_MEMBER_MATRIC +
                        " FROM " + TABLE_CLUB_MEMBERS +
                        " WHERE " + COLUMN_CLUB_ID_FK + " = ?",
                new String[]{String.valueOf(clubId)});

        if (cursor.moveToFirst()) {
            do {
                String id = cursor.getString(0);
                String name = cursor.getString(1);
                String matric = cursor.getString(2);
                members.add(new String[]{id, name, matric});
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return members;
    }

    // ========== ATTENDANCE METHODS ==========

    // Save a session - used in TakeAttendanceActivity
    public long saveSession(String title, String date, int totalMembers,
                            int presentCount, float rate, String notes, int clubId) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_SESSION_TITLE, title);
        values.put(COLUMN_SESSION_DATE, date);
        values.put(COLUMN_TOTAL_MEMBERS, totalMembers);
        values.put(COLUMN_PRESENT_COUNT, presentCount);
        values.put(COLUMN_ATTENDANCE_RATE, rate);
        values.put(COLUMN_NOTES, notes);
        values.put(COLUMN_CLUB_ID_FK, clubId);

        long sessionId = db.insert(TABLE_SESSIONS, null, values);
        db.close();
        return sessionId;
    }

    // Save member attendance - used in TakeAttendanceActivity
    public boolean saveMemberAttendance(int memberId, long sessionId, String status) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("member_id", memberId);
        values.put("session_id", sessionId);
        values.put("status", status);

        long result = db.insert("member_attendance", null, values);
        db.close();
        return result != -1;
    }

    // ========== SESSION HISTORY METHODS ==========

    // Get all sessions for a club - used in SessionHistoryActivity
    public List<String[]> getClubSessions(int clubId) {
        List<String[]> sessions = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery("SELECT " + COLUMN_SESSION_ID + ", " + COLUMN_SESSION_TITLE + ", " +
                        COLUMN_SESSION_DATE + ", " + COLUMN_TOTAL_MEMBERS + ", " +
                        COLUMN_PRESENT_COUNT + ", " + COLUMN_ATTENDANCE_RATE +
                        " FROM " + TABLE_SESSIONS +
                        " WHERE " + COLUMN_CLUB_ID_FK + " = ? " +
                        "ORDER BY " + COLUMN_SESSION_DATE + " DESC",
                new String[]{String.valueOf(clubId)});

        if (cursor.moveToFirst()) {
            do {
                String id = cursor.getString(0);
                String title = cursor.getString(1);
                String date = cursor.getString(2);
                String total = cursor.getString(3);
                String present = cursor.getString(4);
                String rate = cursor.getString(5);
                sessions.add(new String[]{id, title, date, total, present, rate});
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return sessions;
    }

    // Get session details - used in SessionDetailActivity
    public String[] getSessionDetails(int sessionId) {
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery("SELECT " + COLUMN_SESSION_ID + ", " + COLUMN_SESSION_TITLE + ", " +
                        COLUMN_SESSION_DATE + ", " + COLUMN_TOTAL_MEMBERS + ", " +
                        COLUMN_PRESENT_COUNT + ", " + COLUMN_ATTENDANCE_RATE + ", " +
                        COLUMN_NOTES + " FROM " + TABLE_SESSIONS +
                        " WHERE " + COLUMN_SESSION_ID + " = ?",
                new String[]{String.valueOf(sessionId)});

        if (cursor.moveToFirst()) {
            String[] session = new String[7];
            for (int i = 0; i < 7; i++) {
                session[i] = cursor.getString(i);
            }
            cursor.close();
            db.close();
            return session;
        }
        cursor.close();
        db.close();
        return null;
    }

    // Delete session - used in SessionHistoryActivity and SessionDetailActivity
    public boolean deleteSession(int sessionId) {
        SQLiteDatabase db = this.getWritableDatabase();
        int result = db.delete(TABLE_SESSIONS, COLUMN_SESSION_ID + " = ?",
                new String[]{String.valueOf(sessionId)});
        db.close();
        return result > 0;
    }

    // ========== STATISTICS METHODS ==========

    // Get total sessions count - used in SimpleStatisticsActivity
    public int getTotalSessionsCount(int clubId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_SESSIONS +
                        " WHERE " + COLUMN_CLUB_ID_FK + " = ?",
                new String[]{String.valueOf(clubId)});

        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();
        db.close();
        return count;
    }

    // Get total members count - used in SimpleStatisticsActivity
    public int getTotalMembersCount(int clubId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_CLUB_MEMBERS +
                        " WHERE " + COLUMN_CLUB_ID_FK + " = ?",
                new String[]{String.valueOf(clubId)});

        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();
        db.close();
        return count;
    }

    // Get average attendance rate - used in SimpleStatisticsActivity
    public float getAverageAttendanceRate(int clubId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT AVG(" + COLUMN_ATTENDANCE_RATE + ") FROM " + TABLE_SESSIONS +
                        " WHERE " + COLUMN_CLUB_ID_FK + " = ?",
                new String[]{String.valueOf(clubId)});

        float avg = 0;
        if (cursor.moveToFirst()) {
            avg = cursor.getFloat(0);
        }
        cursor.close();
        db.close();
        return avg;
    }

    // Get best attendance rate - used in SimpleStatisticsActivity
    public float getBestAttendanceRate(int clubId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT MAX(" + COLUMN_ATTENDANCE_RATE + ") FROM " + TABLE_SESSIONS +
                        " WHERE " + COLUMN_CLUB_ID_FK + " = ?",
                new String[]{String.valueOf(clubId)});

        float best = 0;
        if (cursor.moveToFirst()) {
            best = cursor.getFloat(0);
        }
        cursor.close();
        db.close();
        return best;
    }

    // Get latest session date - used in SimpleStatisticsActivity
    public String getLatestSessionDate(int clubId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT " + COLUMN_SESSION_DATE + " FROM " + TABLE_SESSIONS +
                        " WHERE " + COLUMN_CLUB_ID_FK + " = ? ORDER BY " +
                        COLUMN_SESSION_DATE + " DESC LIMIT 1",
                new String[]{String.valueOf(clubId)});

        String date = "No sessions yet";
        if (cursor.moveToFirst()) {
            date = cursor.getString(0);
        }
        cursor.close();
        db.close();
        return date;
    }

    // Get total present count - used in SimpleStatisticsActivity
    public int getTotalPresentCount(int clubId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT SUM(" + COLUMN_PRESENT_COUNT + ") FROM " + TABLE_SESSIONS +
                        " WHERE " + COLUMN_CLUB_ID_FK + " = ?",
                new String[]{String.valueOf(clubId)});

        int total = 0;
        if (cursor.moveToFirst()) {
            total = cursor.getInt(0);
        }
        cursor.close();
        db.close();
        return total;
    }

    // Get total possible attendance - used in SimpleStatisticsActivity
    public int getTotalPossibleAttendance(int clubId) {
        int totalMembers = getTotalMembersCount(clubId);
        int totalSessions = getTotalSessionsCount(clubId);
        return totalMembers * totalSessions;
    }
}

