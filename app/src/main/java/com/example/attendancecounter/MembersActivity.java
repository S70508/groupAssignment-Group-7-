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
import android.widget.ImageButton;


public class MembersActivity extends AppCompatActivity {

    // Views
    ListView listViewMembers;
    TextView textTitle, textEmpty;
    ImageButton btnAddMember, btnBack;

    // Variables
    String matric, clubName;
    int clubId;
    DatabaseHandler db;
    List<String[]> membersList;
    ArrayAdapter<String> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_members);

        // Get data from MainActivity
        Intent intent = getIntent();
        matric = intent.getStringExtra("matric");
        clubName = intent.getStringExtra("clubName");

        // Initialize database
        db = new DatabaseHandler(this);

        // Get club ID
        clubId = db.getClubId(clubName, matric);

        // Find views
        listViewMembers = findViewById(R.id.listViewMembers);
        textTitle = findViewById(R.id.textTitle);
        textEmpty = findViewById(R.id.textEmpty);
        btnAddMember = findViewById(R.id.btnAddMember);
        btnBack = findViewById(R.id.btnBack);

        // Set title
        textTitle.setText("Members - " + clubName);

        // Load members
        loadMembers();

        // Button listeners
        btnAddMember.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                addNewMember();
            }
        });

        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                goBack();
            }
        });

        // List item click
        listViewMembers.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                viewMemberDetails(position);
            }
        });

        // List item long click (for delete)
        listViewMembers.setOnItemLongClickListener(new AdapterView.OnItemLongClickListener() {
            @Override
            public boolean onItemLongClick(AdapterView<?> parent, View view, int position, long id) {
                deleteMember(position);
                return true;
            }
        });
    }

    private void loadMembers() {
        // Get members from database
        membersList = db.getClubMembers(clubId);

        // Create simple list of member names
        ArrayList<String> memberNames = new ArrayList<>();

        if (membersList.isEmpty()) {
            textEmpty.setVisibility(View.VISIBLE);
            textEmpty.setText("No members yet. Add your first member!");
        } else {
            textEmpty.setVisibility(View.GONE);
            for (String[] member : membersList) {
                String name = member[1]; // member name
                String matric = member[2]; // member matric
                memberNames.add(name + " - " + matric);
            }
        }

        // Set up adapter
        adapter = new ArrayAdapter<>(this,
                R.layout.list_item_member, R.id.textMemberName, memberNames);
        listViewMembers.setAdapter(adapter);
    }

    private void addNewMember() {
        // Go to AddMemberActivity
        Intent intent = new Intent(MembersActivity.this, AddMemberActivity.class);
        intent.putExtra("clubId", clubId);
        intent.putExtra("clubName", clubName);
        startActivity(intent);
    }

    private void viewMemberDetails(int position) {
        if (position < membersList.size()) {
            String[] member = membersList.get(position);
            String details = "Name: " + member[1] + "\n"
                    + "Matric: " + member[2] + "\n"
                    + "Email: " + member[3] + "\n"
                    + "Phone: " + member[4] + "\n"
                    + "Position: " + member[5];

            Toast.makeText(this, details, Toast.LENGTH_LONG).show();
        }
    }

    private void deleteMember(int position) {
        if (position < membersList.size()) {
            String memberId = membersList.get(position)[0];
            boolean success = db.deleteClubMember(Integer.parseInt(memberId));

            if (success) {
                Toast.makeText(this, "Member deleted", Toast.LENGTH_SHORT).show();
                loadMembers(); // Refresh list
            } else {
                Toast.makeText(this, "Failed to delete", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void goBack() {
        finish(); // Go back to MainActivity
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Refresh members list when returning from AddMemberActivity
        loadMembers();
    }
}