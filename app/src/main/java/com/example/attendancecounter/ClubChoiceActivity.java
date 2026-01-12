package com.example.attendancecounter;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;
import java.util.List;
import android.view.ViewGroup;

public class ClubChoiceActivity extends AppCompatActivity {

    ListView listViewClubs;
    TextView textTitle;
    Button btnLogout;
    DatabaseHandler db;
    String matric;
    List<String[]> clubsList;



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_club_choice);

        db = new DatabaseHandler(this);
        matric = getIntent().getStringExtra("matric");

        listViewClubs = findViewById(R.id.listViewClubs);
        textTitle = findViewById(R.id.textTitle);
        btnLogout = findViewById(R.id.btnLogout);

        // Get user's name
        String userName = db.getUserName(matric);
        textTitle.setText("Welcome, " + userName);

        // Get clubs where user is president
        clubsList = db.getClubsByPresident(matric);

        if (clubsList.isEmpty()) {
            Toast.makeText(this, "No clubs found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Create list of club names
        ArrayList<String> clubNames = new ArrayList<>();
        for (String[] club : clubsList) {
            clubNames.add(club[1]); // club name is at index 1
        }


// Set up list adapter
        ArrayAdapter<String> adapter = new ArrayAdapter<String>(this,
                R.layout.club_item, R.id.textClubName, clubNames) {
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                View view = super.getView(position, convertView, parent);

                TextView clubNameText = view.findViewById(R.id.textClubName);
                clubNameText.setText(clubNames.get(position));

                return view;
            }
        };

        listViewClubs.setAdapter(adapter);

        // Handle club selection
        listViewClubs.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                String selectedClubName = clubNames.get(position);
                String selectedClubId = clubsList.get(position)[0];

                Intent intent = new Intent(ClubChoiceActivity.this, MainActivity.class);
                intent.putExtra("matric", matric);
                intent.putExtra("clubName", selectedClubName);
                intent.putExtra("clubId", selectedClubId);
                startActivity(intent);
                finish();
            }
        });

        // Logout button
        btnLogout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                logout();
            }
        });
    }

    private void logout() {
        Intent intent = new Intent(this, LoginActivity.class);
        startActivity(intent);
        finish();
    }
}