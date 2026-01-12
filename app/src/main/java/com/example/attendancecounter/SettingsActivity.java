package com.example.attendancecounter;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import android.widget.ImageButton;


public class SettingsActivity extends AppCompatActivity {

    // TextViews
    TextView textClubName, textPresidentName, textPresidentMatric;

    // Buttons
    Button btnChangeClubName, btnExportData, btnClearData, btnAbout;
    Button btnLogout;
    ImageButton btnBack;

    // Data
    String matric, clubName;
    DatabaseHandler db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        // Get data
        Intent intent = getIntent();
        matric = intent.getStringExtra("matric");
        clubName = intent.getStringExtra("clubName");

        // Initialize database
        db = new DatabaseHandler(this);

        // Find views
        findViews();

        // Set user info
        setUserInfo();

        // Set button listeners
        setButtonListeners();
    }

    private void findViews() {
        textClubName = findViewById(R.id.textClubName);
        textPresidentName = findViewById(R.id.textPresidentName);
        textPresidentMatric = findViewById(R.id.textPresidentMatric);

        btnBack = findViewById(R.id.btnBack);
        btnChangeClubName = findViewById(R.id.btnChangeClubName);
        btnExportData = findViewById(R.id.btnExportData);
        btnClearData = findViewById(R.id.btnClearData);
        btnAbout = findViewById(R.id.btnAbout);
        btnLogout = findViewById(R.id.btnLogout);
    }

    private void setUserInfo() {
        // Set club name
        textClubName.setText(clubName);

        // Get and set president info
        String presidentName = db.getUserName(matric);
        textPresidentName.setText(presidentName);
        textPresidentMatric.setText(matric);
    }

    private void setButtonListeners() {
        // Back button
        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        // Change Club Name
        btnChangeClubName.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                changeClubName();
            }
        });

        // Export Data
        btnExportData.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                exportData();
            }
        });

        // Clear Data
        btnClearData.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                clearData();
            }
        });

        // About
        btnAbout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showAbout();
            }
        });

        // Logout
        btnLogout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                logout();
            }
        });
    }

    private void changeClubName() {
        // Simple dialog to change club name
        Toast.makeText(this, "Club name change feature coming soon", Toast.LENGTH_SHORT).show();
        // In future: Show dialog with EditText
    }

    private void exportData() {
        // Export data to file
        Toast.makeText(this, "Export feature coming soon", Toast.LENGTH_SHORT).show();
        // In future: Create CSV/Excel file
    }

    private void clearData() {
        // Show confirmation dialog
        AlertDialog.Builder builder = new AlertDialog.Builder(this, android.R.style.Theme_Material_Light_Dialog_Alert);

        builder.setTitle("Clear All Data");
        builder.setMessage("Are you sure you want to delete ALL data?\n\nThis will delete:\n• All members\n• All attendance records\n• All sessions\n\nThis action cannot be undone!");
        builder.setPositiveButton("DELETE", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                // Clear all data
                clearAllData();
            }
        });
        builder.setNegativeButton("CANCEL", null);
        builder.show();
    }

    private void clearAllData() {
        // In real app: Delete all club-specific data
        // For now, just show message
        Toast.makeText(this, "Data cleared (simulated)", Toast.LENGTH_SHORT).show();

        // Go back to MainActivity
        finish();
    }

    private void showAbout() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this, android.R.style.Theme_Material_Light_Dialog_Alert);

        builder.setTitle("About Club Attendance");
        builder.setMessage(
                "Club Attendance App v1.0\n\n" +
                        "Features:\n" +
                        "• Track member attendance\n" +
                        "• View session history\n" +
                        "• View statistics\n" +
                        "• Manage club members\n\n" +
                        "For university project\n" +
                        "Simple SQLite database"
        );
        builder.setPositiveButton("OK", null);
        builder.show();
    }

    private void logout() {
        // Go to LoginActivity
        Intent intent = new Intent(SettingsActivity.this, LoginActivity.class);
        startActivity(intent);
        finish();
    }
}