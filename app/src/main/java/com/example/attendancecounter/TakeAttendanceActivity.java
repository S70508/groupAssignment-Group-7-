package com.example.attendancecounter;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import android.widget.ImageButton;


public class TakeAttendanceActivity extends AppCompatActivity {

    // Views
    LinearLayout layoutMembers;
    TextView textDate, textCounter;
    EditText editTitle, editNotes;
    Button btnSave, btnSelectAll, btnDeselectAll;
    ImageButton btnBack;

    // Data
    List<CheckBox> checkBoxes = new ArrayList<>();
    List<Integer> memberIds = new ArrayList<>();
    String clubName, matric;
    int clubId;
    DatabaseHandler db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_take_attendance);

        // Get data from MainActivity
        Intent intent = getIntent();
        matric = intent.getStringExtra("matric");
        clubName = intent.getStringExtra("clubName");

        // Initialize database
        db = new DatabaseHandler(this);
        clubId = db.getClubId(clubName, matric);

        // Find all views
        findViews();

        // Set today's date
        setCurrentDate();

        // Load club members
        loadMembers();

        // Set button listeners
        setButtonListeners();
    }

    private void findViews() {
        layoutMembers = findViewById(R.id.layoutMembers);
        textDate = findViewById(R.id.textDate);
        textCounter = findViewById(R.id.textCounter);
        editTitle = findViewById(R.id.editTitle);
        editNotes = findViewById(R.id.editNotes);
        btnSave = findViewById(R.id.btnSave);
        btnSelectAll = findViewById(R.id.btnSelectAll);
        btnDeselectAll = findViewById(R.id.btnDeselectAll);
        btnBack = findViewById(R.id.btnBack);
    }

    private void setCurrentDate() {
        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
        textDate.setText("Date: " + today);
    }

    private void loadMembers() {
        // Clear previous views
        layoutMembers.removeAllViews();
        checkBoxes.clear();
        memberIds.clear();

        // Get members from database
        List<String[]>members = db.getClubMembersForAttendance(clubId);

        if (members.isEmpty()) {
            // Show message if no members
            TextView tvNoMembers = new TextView(this);
            tvNoMembers.setText("No members found.\nAdd members first in Manage Members.");
            tvNoMembers.setTextSize(16);
            tvNoMembers.setTextColor(getResources().getColor(R.color.text_dark));
            tvNoMembers.setGravity(View.TEXT_ALIGNMENT_CENTER);
            tvNoMembers.setPadding(0, 40, 0, 0);
            layoutMembers.addView(tvNoMembers);
            return;
        }

        // Create checkboxes for each member
        for (String[] member : members) { // Changed to String[]
            String memberId = member[0];  // ID
            String name = member[1];      // Name
            String matricNo = member[2];  // Matric

            CheckBox checkBox = new CheckBox(this);
            checkBox.setText(name + " (" + matricNo + ")");
            checkBox.setTextSize(16);
            checkBox.setPadding(20, 15, 20, 15);

            // Store member ID
            memberIds.add(Integer.parseInt(memberId));
            checkBoxes.add(checkBox);

            // Add click listener to update counter
            checkBox.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    updateCounter();
                }
            });

            // Add to layout
            layoutMembers.addView(checkBox);
        }

        // Update counter
        updateCounter();
    }

    private void updateCounter() {
        int present = 0;
        for (CheckBox cb : checkBoxes) {
            if (cb.isChecked()) present++;
        }
        textCounter.setText(present + " of " + checkBoxes.size() + " present");
    }

    private void setButtonListeners() {
        // Back button
        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        // Select All
        btnSelectAll.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                for (CheckBox cb : checkBoxes) {
                    cb.setChecked(true);
                }
                updateCounter();
            }
        });

        // Deselect All
        btnDeselectAll.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                for (CheckBox cb : checkBoxes) {
                    cb.setChecked(false);
                }
                updateCounter();
            }
        });

        // Save Attendance
        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveAttendance();
            }
        });
    }

    private void saveAttendance() {
        // Get session details
        String title = editTitle.getText().toString().trim();
        String notes = editNotes.getText().toString().trim();
        String date = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());

        // Set default title if empty
        if (title.isEmpty()) {
            title = "Weekly Meeting";
        }

        // Check if there are members
        if (checkBoxes.isEmpty()) {
            Toast.makeText(this, "No members to take attendance for", Toast.LENGTH_SHORT).show();
            return;
        }

        // Count present members
        int total = checkBoxes.size();
        int present = 0;

        for (int i = 0; i < checkBoxes.size(); i++) {
            if (checkBoxes.get(i).isChecked()) {
                present++;
            }
        }

        // Calculate attendance rate
        float rate = 0;
        if (total > 0) {
            rate = (present * 100.0f) / total;
        }

        // Save to database
        long sessionId = db.saveSession(title, date, total, present, rate, notes, clubId);

        if (sessionId != -1) {
            // Save each member's attendance
            for (int i = 0; i < checkBoxes.size(); i++) {
                String status = checkBoxes.get(i).isChecked() ? "present" : "absent";
                db.saveMemberAttendance(memberIds.get(i), sessionId, status);
            }

            // Show success message
            String message = "Attendance saved!\n" +
                    present + "/" + total + " members present\n" +
                    "Rate: " + String.format("%.1f", rate) + "%";

            Toast.makeText(this, message, Toast.LENGTH_LONG).show();

            // Go back to MainActivity
            finish();
        } else {
            Toast.makeText(this, "Failed to save attendance", Toast.LENGTH_SHORT).show();
        }
    }
}