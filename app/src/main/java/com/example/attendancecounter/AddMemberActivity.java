package com.example.attendancecounter;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class AddMemberActivity extends AppCompatActivity {

    // Form fields
    EditText editName, editMatric, editEmail, editPhone, editPosition;
    Button btnSave, btnCancel;

    // Variables
    int clubId;
    String clubName;
    DatabaseHandler db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_member);

        // Get club info
        clubId = getIntent().getIntExtra("clubId", -1);
        clubName = getIntent().getStringExtra("clubName");

        // Initialize database
        db = new DatabaseHandler(this);

        // Find views
        editName = findViewById(R.id.editName);
        editMatric = findViewById(R.id.editMatric);
        editEmail = findViewById(R.id.editEmail);
        editPhone = findViewById(R.id.editPhone);
        editPosition = findViewById(R.id.editPosition);
        btnSave = findViewById(R.id.btnSave);
        btnCancel = findViewById(R.id.btnCancel);

        // Button listeners
        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveMember();
            }
        });

        btnCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                cancel();
            }
        });
    }

    private void saveMember() {
        // Get form data
        String name = editName.getText().toString().trim();
        String matric = editMatric.getText().toString().trim();
        String email = editEmail.getText().toString().trim();
        String phone = editPhone.getText().toString().trim();
        String position = editPosition.getText().toString().trim();

        // Validation
        if (name.isEmpty() || matric.isEmpty()) {
            Toast.makeText(this, "Name and Matric are required", Toast.LENGTH_SHORT).show();
            return;
        }

        // Save to database
        boolean success = db.addClubMember(name, matric, email, phone, position, clubId);

        if (success) {
            Toast.makeText(this, "Member added successfully!", Toast.LENGTH_SHORT).show();
            finish(); // Go back to MembersActivity
        } else {
            Toast.makeText(this, "Failed to add member", Toast.LENGTH_SHORT).show();
        }
    }

    private void cancel() {
        finish(); // Go back to MembersActivity
    }
}