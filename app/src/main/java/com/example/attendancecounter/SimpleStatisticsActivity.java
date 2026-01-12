package com.example.attendancecounter;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.text.DecimalFormat;
import android.widget.ImageButton;



public class SimpleStatisticsActivity extends AppCompatActivity {

    // TextViews for statistics
    TextView textTotalSessions, textTotalMembers, textAvgAttendance, textBestRate;
    TextView textLatestSession, textTotalPresent, textAttendancePercentage;
    TextView textClubName;

    // Buttons
    ImageButton btnBack, btnRefresh;

    // Data
    String matric, clubName;
    int clubId;
    DatabaseHandler db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_simple_statistics);

        // Get data
        Intent intent = getIntent();
        matric = intent.getStringExtra("matric");
        clubName = intent.getStringExtra("clubName");

        // Initialize
        db = new DatabaseHandler(this);
        clubId = db.getClubId(clubName, matric);

        // Find views
        findViews();

        // Set club name
        textClubName.setText(clubName + " Statistics");

        // Load statistics
        loadStatistics();

        // Set button listeners
        setButtonListeners();
    }

    private void findViews() {
        // Club name
        textClubName = findViewById(R.id.textClubName);

        // Statistics TextViews
        textTotalSessions = findViewById(R.id.textTotalSessions);
        textTotalMembers = findViewById(R.id.textTotalMembers);
        textAvgAttendance = findViewById(R.id.textAvgAttendance);
        textBestRate = findViewById(R.id.textBestRate);
        textLatestSession = findViewById(R.id.textLatestSession);
        textTotalPresent = findViewById(R.id.textTotalPresent);
        textAttendancePercentage = findViewById(R.id.textAttendancePercentage);

        // Buttons
        btnBack = findViewById(R.id.btnBack);
        btnRefresh = findViewById(R.id.btnRefresh);
    }

    private void loadStatistics() {
        // Get all statistics from database
        int totalSessions = db.getTotalSessionsCount(clubId);
        int totalMembers = db.getTotalMembersCount(clubId);
        float avgRate = db.getAverageAttendanceRate(clubId);
        float bestRate = db.getBestAttendanceRate(clubId);
        String latestDate = db.getLatestSessionDate(clubId);
        int totalPresent = db.getTotalPresentCount(clubId);
        int totalPossible = db.getTotalPossibleAttendance(clubId);

        // Format numbers
        DecimalFormat df = new DecimalFormat("#.#");

        // Set statistics
        textTotalSessions.setText(String.valueOf(totalSessions));
        textTotalMembers.setText(String.valueOf(totalMembers));
        textAvgAttendance.setText(df.format(avgRate) + "%");
        textBestRate.setText(df.format(bestRate) + "%");
        textLatestSession.setText(latestDate);
        textTotalPresent.setText(totalPresent + " / " + totalPossible);

        // Calculate overall percentage
        float overallPercentage = 0;
        if (totalPossible > 0) {
            overallPercentage = (totalPresent * 100.0f) / totalPossible;
        }
        textAttendancePercentage.setText(df.format(overallPercentage) + "%");
    }

    private void setButtonListeners() {
        // Back button
        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        // Refresh button
        btnRefresh.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                loadStatistics();
                Toast.makeText(SimpleStatisticsActivity.this,
                        "Statistics updated", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Refresh when returning
        loadStatistics();
    }
}