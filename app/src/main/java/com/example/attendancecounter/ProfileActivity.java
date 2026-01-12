package com.example.attendancecounter;

import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class ProfileActivity extends AppCompatActivity {

    TextView tvProfileInitial, tvName, tvMatric, tvClub;
    Button btnEditProfile;
    ImageButton btnBack;

    String matric, clubName;
    DatabaseHandler db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        // Get data from intent
        matric = getIntent().getStringExtra("matric");
        clubName = getIntent().getStringExtra("clubName");

        // Initialize DB
        db = new DatabaseHandler(this);

        // Find views
        btnBack = findViewById(R.id.btnBack);
        tvProfileInitial = findViewById(R.id.tvProfileInitial);
        tvName = findViewById(R.id.tvName);
        tvMatric = findViewById(R.id.tvMatric);
        tvClub = findViewById(R.id.tvClub);


        // Load user data
        String name = db.getUserName(matric);

        tvName.setText(name != null ? name : "-");
        tvMatric.setText(matric != null ? matric : "-");
        tvClub.setText(clubName != null ? clubName : "-");

// Profile initial
        if (name != null && !name.isEmpty()) {
            tvProfileInitial.setText(name.substring(0, 1).toUpperCase());
        }

        // Back button
        btnBack.setOnClickListener(v -> finish());

        // Edit profile button

    }
}
