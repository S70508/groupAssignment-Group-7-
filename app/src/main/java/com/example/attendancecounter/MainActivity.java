package com.example.attendancecounter;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.drawerlayout.widget.DrawerLayout;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import java.util.List; // <-- needed for List<>
import java.util.ArrayList; // optional, if you use ArrayList




public class MainActivity extends AppCompatActivity {

    // TextViews
    TextView textWelcome, textClubName;
    TextView textTotalMembers, textLastSession, textAttendanceRate;

    LinearLayout layoutRecentSession;
    TextView textRecentSessionTitle, textRecentSessionDetails;
    // Buttons
    Button btnTakeAttendance, btnManageMembers, btnViewStats, btnSettings;
    ImageButton btnMenu;
    Button btnProfile;

    // Navigation Drawer
    DrawerLayout drawerLayout;
    View navDrawer;
    Button btnNavMembers, btnNavAttendance, btnNavHistory, btnNavStatistics, btnNavSettings, btnNavLogout;


    // Variables
    String matric, clubName;
    DatabaseHandler db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Get data from Login/Register
        Intent intent = getIntent();
        matric = intent.getStringExtra("matric");
        clubName = intent.getStringExtra("clubName");


        LinearLayout layoutRecentSession = findViewById(R.id.layoutRecentSession);
        LinearLayout layoutTotalMembers = findViewById(R.id.layoutTotalMembers);
        TextView tvProfileInitial = findViewById(R.id.tvProfileInitial);
        TextView tvProfileName = findViewById(R.id.tvProfileName);
        TextView tvProfileMatric = findViewById(R.id.tvProfileMatric);





        // Initialize database
        db = new DatabaseHandler(this);

        // Find all views
        findViews();

        // Set user info
        String userName = db.getUserName(matric);
        textWelcome.setText("Welcome, " + userName);
        textClubName.setText(clubName);
        tvProfileName.setText(userName);
        tvProfileMatric.setText(matric);

        if (userName != null && !userName.isEmpty()) {
            tvProfileInitial.setText(userName.substring(0, 1).toUpperCase());
        }
        if (userName == null || userName.isEmpty()) {
            userName = "U"; // fallback if somehow empty
        }
        //to bar profile initial
        btnProfile.setText(userName.substring(0, 1).toUpperCase());

        // Set placeholder stats
        updateStats();
        loadRecentSession();

        // Setup button listeners
        setupButtonListeners();

        layoutRecentSession.setOnClickListener(v -> {
            // Log to check if click works
            Log.d("MainActivity", "Recent Session clicked!");

            // Open SessionHistoryActivity
            Intent sessionIntent = new Intent(MainActivity.this, SessionHistoryActivity.class);
            sessionIntent.putExtra("clubName", clubName);
            sessionIntent.putExtra("matric", matric);
            startActivity(sessionIntent);
        });
        layoutTotalMembers.setOnClickListener(v -> {
            Intent membersIntent = new Intent(MainActivity.this, MembersActivity.class);
            membersIntent.putExtra("clubName", clubName);
            membersIntent.putExtra("matric", matric);
            startActivity(membersIntent);
        });

    }

    private void findViews() {
        // Dashboard views
        textWelcome = findViewById(R.id.textWelcome);
        textClubName = findViewById(R.id.textClubName);
        textTotalMembers = findViewById(R.id.textTotalMembers);
        textLastSession = findViewById(R.id.textLastSession);
        textAttendanceRate = findViewById(R.id.textAttendanceRate);

        // Action buttons
        btnTakeAttendance = findViewById(R.id.btnTakeAttendance);
        btnManageMembers = findViewById(R.id.btnManageMembers);
        btnViewStats = findViewById(R.id.btnViewStats);
        btnSettings = findViewById(R.id.btnSettings);

        // Top bar buttons
        btnMenu = findViewById(R.id.btnMenu);
        btnProfile = findViewById(R.id.btnProfile);

        // Navigation drawer
        drawerLayout = findViewById(R.id.drawerLayout);
        navDrawer = findViewById(R.id.navDrawer);
        btnNavMembers = findViewById(R.id.btnNavMembers);
        btnNavAttendance = findViewById(R.id.btnNavAttendance);
        btnNavHistory = findViewById(R.id.btnNavHistory);
        btnNavStatistics = findViewById(R.id.btnNavStatistics);
        btnNavSettings = findViewById(R.id.btnNavSettings);
        btnNavLogout = findViewById(R.id.btnNavLogout);

        // Recent Session card
        layoutRecentSession = findViewById(R.id.layoutRecentSession);
        textRecentSessionTitle = findViewById(R.id.textRecentSessionTitle);
        textRecentSessionDetails = findViewById(R.id.textRecentSessionDetails);


    }





    private void updateStats() {
        // Total members
        int totalMembers = db.getTotalMembersCount(db.getClubId(clubName, matric));
        textTotalMembers.setText(String.valueOf(totalMembers));

        // Last session date
        String lastSession = db.getLatestSessionDate(db.getClubId(clubName, matric));
        textLastSession.setText(lastSession);

        // Average attendance rate
        float avgRate = db.getAverageAttendanceRate(db.getClubId(clubName, matric));
        textAttendanceRate.setText(String.format("%.0f%%", avgRate));
    }

    private void loadRecentSession() {
        int clubId = db.getClubId(clubName, matric);
        List<String[]> sessions = db.getClubSessions(clubId);

        if (sessions != null && !sessions.isEmpty()) {
            // Get the newest session (first one because you ordered DESC)
            String[] recentSession = sessions.get(0);
            // Example: update your TextViews
            textRecentSessionTitle.setText(recentSession[1]); // session_title
            textRecentSessionDetails.setText(recentSession[2] + " • " + recentSession[4] + "/" + recentSession[3] + " attended"); // date • present/total
        } else {
            textRecentSessionTitle.setText("--");
            textRecentSessionDetails.setText("No recent session");
        }
    }





    private void setupButtonListeners() {
        // Menu button - opens sidebar
        btnMenu.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openSidebar();
            }
        });

        // Profile button
        btnProfile.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                viewProfile();
            }
        });

        // Dashboard action buttons
        btnTakeAttendance.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                takeAttendance();
            }
        });

        btnManageMembers.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                manageMembers();
            }
        });

        btnViewStats.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                viewStatistics();
            }
        });

        btnSettings.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openSettings();
            }
        });

        // Navigation drawer buttons
        btnNavMembers.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                closeSidebar();
                manageMembers();
            }
        });

        btnNavAttendance.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                closeSidebar();
                takeAttendance();
            }
        });

        btnNavHistory.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                closeSidebar();
                viewSessionHistory();
            }
        });

        btnNavStatistics.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                closeSidebar();
                viewStatistics();
            }
        });

        btnNavSettings.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                closeSidebar();
                openSettings();
            }
        });

        btnNavLogout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                logout();
            }
        });

        // Close sidebar when clicking outside
        drawerLayout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                closeSidebar();
            }
        });
        textTotalMembers.setOnClickListener(v -> manageMembers());
        textLastSession.setOnClickListener(v -> viewSessionHistory());
        textAttendanceRate.setOnClickListener(v -> viewStatistics());
    }

    private void openSidebar() {
        drawerLayout.openDrawer(navDrawer);
    }

    private void closeSidebar() {
        drawerLayout.closeDrawer(navDrawer);
    }

    private void viewProfile() {
        Intent intent = new Intent(MainActivity.this, ProfileActivity.class);
        intent.putExtra("matric", matric);
        intent.putExtra("clubName", clubName);
        startActivity(intent);
    }

    private void takeAttendance() {
        Intent intent = new Intent(MainActivity.this, TakeAttendanceActivity.class);
        intent.putExtra("matric", matric);
        intent.putExtra("clubName", clubName);
        startActivity(intent);
    }

    private void manageMembers() {
        Intent intent = new Intent(MainActivity.this, MembersActivity.class);
        intent.putExtra("matric", matric);
        intent.putExtra("clubName", clubName);
        startActivity(intent);
    }

    private void viewStatistics() {
        Intent intent = new Intent(MainActivity.this, SimpleStatisticsActivity.class);
        intent.putExtra("matric", matric);
        intent.putExtra("clubName", clubName);
        startActivity(intent);
    }

    private void viewSessionHistory() {
        Intent intent = new Intent(MainActivity.this, SessionHistoryActivity.class);
        intent.putExtra("matric", matric);
        intent.putExtra("clubName", clubName);
        startActivity(intent);
    }

    private void openSettings() {
        Intent intent = new Intent(MainActivity.this, SettingsActivity.class);
        intent.putExtra("matric", matric);
        intent.putExtra("clubName", clubName);
        startActivity(intent);
    }

    private void logout() {
        Intent intent = new Intent(this, LoginActivity.class);
        startActivity(intent);
        finish();
    }

    // Back button closes sidebar first
    @Override
    public void onBackPressed() {
        if (drawerLayout.isDrawerOpen(navDrawer)) {
            closeSidebar();
        } else {
            super.onBackPressed();
        }
    }
}