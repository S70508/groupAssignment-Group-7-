package com.example.attendancecounter;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import android.widget.ImageButton;


public class SessionDetailActivity extends AppCompatActivity {

    // Views
    TextView textTitle, textDate, textStats, textTotal, textPresent, textRate, textNotes;
    Button  btnEdit, btnDelete;
    ImageButton btnBack;

    // Data
    int sessionId;
    DatabaseHandler db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_session_detail);

        // Get session data
        Intent intent = getIntent();
        sessionId = intent.getIntExtra("sessionId", -1);
        String title = intent.getStringExtra("sessionTitle");
        String date = intent.getStringExtra("sessionDate");
        String stats = intent.getStringExtra("sessionStats");
        int total = intent.getIntExtra("totalMembers", 0);
        int present = intent.getIntExtra("presentCount", 0);
        float rate = intent.getFloatExtra("attendanceRate", 0);
        // Initialize database
        db = new DatabaseHandler(this);

        // Find views
        findViews();

        // Set data
        setSessionData(title, date, stats, total, present, rate);

        // Set listeners
        setListeners();

        // Load notes from database
        loadNotes();
    }

    private void findViews() {
        textTitle = findViewById(R.id.textTitle);
        textDate = findViewById(R.id.textDate);
        textStats = findViewById(R.id.textStats);
        textTotal = findViewById(R.id.textTotal);
        textPresent = findViewById(R.id.textPresent);
        textRate = findViewById(R.id.textRate);
        textNotes = findViewById(R.id.textNotes);
        btnBack = findViewById(R.id.btnBack);
        btnEdit = findViewById(R.id.btnEdit);
        btnDelete = findViewById(R.id.btnDelete);
    }

    private void setSessionData(String title, String date, String stats,
                                int total, int present, float rate) {
        textTitle.setText(title);
        textDate.setText("Date: " + date);
        textStats.setText(stats);
        textTotal.setText("Total Members: " + total);
        textPresent.setText("Present: " + present);
        textRate.setText("Attendance Rate: " + String.format("%.1f", rate) + "%");
    }

    private void loadNotes() {
        // Use DatabaseHandler's getSessionDetails which returns String[]
        String[] sessionDetails = db.getSessionDetails(sessionId);
        if (sessionDetails != null && sessionDetails.length >= 7) {
            // sessionDetails[6] should be notes
            String notes = sessionDetails[6];
            textNotes.setText(notes != null ? notes : "No notes available");
        } else {
            textNotes.setText("No notes available");
        }
    }

    private void setListeners() {
        // Back button
        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        // Edit button
        btnEdit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                editSession();
            }
        });

        // Delete button
        btnDelete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                deleteSession();
            }
        });
    }

    private void editSession() {
        Toast.makeText(this, "Edit feature coming soon", Toast.LENGTH_SHORT).show();
        // In future: Open edit activity
    }

    private void deleteSession() {
        // Delete from database
        boolean success = db.deleteSession(sessionId);

        if (success) {
            Toast.makeText(this, "Session deleted", Toast.LENGTH_SHORT).show();
            finish(); // Go back to history
        } else {
            Toast.makeText(this, "Failed to delete", Toast.LENGTH_SHORT).show();
        }
    }
}