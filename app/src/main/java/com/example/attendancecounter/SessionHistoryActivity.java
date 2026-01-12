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
import android.widget.ImageButton;



public class SessionHistoryActivity extends AppCompatActivity {

    // Views
    ListView listViewSessions;
    TextView textTitle, textEmpty;
    ImageButton btnBack, btnNew;

    // Data
    List<String[]> sessionsList;  // CHANGED from List<DatabaseHandler.Session>
    String clubName, matric;
    int clubId;
    DatabaseHandler db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_session_history);

        // Get data
        Intent intent = getIntent();
        matric = intent.getStringExtra("matric");
        clubName = intent.getStringExtra("clubName");

        // Initialize
        db = new DatabaseHandler(this);
        clubId = db.getClubId(clubName, matric);
        if (clubId == -1) {
            Toast.makeText(this, "Club not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Find views
        findViews();

        // Set title
        textTitle.setText("Sessions - " + clubName);

        // Load sessions
        loadSessions();

        // Set listeners
        setListeners();
    }

    private void findViews() {
        listViewSessions = findViewById(R.id.listViewSessions);
        textTitle = findViewById(R.id.textTitle);
        textEmpty = findViewById(R.id.textEmpty);
        btnBack = findViewById(R.id.btnBack);
        btnNew = findViewById(R.id.btnNew);
    }

    private void loadSessions() {
        // Get sessions from database - RETURNS List<String[]>
        sessionsList = db.getClubSessions(clubId);  // CHANGED

        if (sessionsList.isEmpty()) {
            // Show empty message
            textEmpty.setVisibility(View.VISIBLE);
            textEmpty.setText("No sessions yet.\nTake your first attendance!");
            return;
        }

        textEmpty.setVisibility(View.GONE);

        // Create list for adapter
        ArrayList<String> displayList = new ArrayList<>();
        for (String[] session : sessionsList) {  // CHANGED
            // session[0]=id, [1]=title, [2]=date, [3]=total, [4]=present, [5]=rate
            String item = session[1] + "\n" +  // title
                    session[2] + " • " +  // date
                    session[4] + "/" + session[3] + " (" + session[5] + "%)";  // stats
            displayList.add(item);
        }

        // Set adapter
        ArrayAdapter<String[]> adapter = new ArrayAdapter<String[]>(this,
                R.layout.session_item, R.id.textSessionTitle, sessionsList) {
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                View view = super.getView(position, convertView, parent);

                String[] session = getItem(position);

                TextView title = view.findViewById(R.id.textSessionTitle);
                TextView stats = view.findViewById(R.id.textSessionStats);

                title.setText(session[1]); // session title
                stats.setText(session[2] + " • " + session[4] + "/" + session[3] + " (" + session[5] + "%)");

                return view;
            }
        };

        listViewSessions.setAdapter(adapter);

    }

    private void setListeners() {
        // Back button
        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        // New Session button
        btnNew.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Go to Take Attendance
                Intent intent = new Intent(SessionHistoryActivity.this, TakeAttendanceActivity.class);
                intent.putExtra("matric", matric);
                intent.putExtra("clubName", clubName);
                startActivity(intent);
            }
        });

        // Session click - view details
        listViewSessions.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                viewSessionDetails(position);
            }
        });

        // Session long click - delete
        listViewSessions.setOnItemLongClickListener(new AdapterView.OnItemLongClickListener() {
            @Override
            public boolean onItemLongClick(AdapterView<?> parent, View view, int position, long id) {
                deleteSession(position);
                return true;
            }
        });
    }

    private void viewSessionDetails(int position) {
        if (position < sessionsList.size()) {
            String[] session = sessionsList.get(position);
            // session[0]=id, [1]=title, [2]=date, [3]=total, [4]=present, [5]=rate

            Intent intent = new Intent(this, SessionDetailActivity.class);
            intent.putExtra("sessionId", Integer.parseInt(session[0]));
            intent.putExtra("sessionTitle", session[1]);
            intent.putExtra("sessionDate", session[2]);
            intent.putExtra("totalMembers", Integer.parseInt(session[3]));
            intent.putExtra("presentCount", Integer.parseInt(session[4]));
            intent.putExtra("attendanceRate", Float.parseFloat(session[5]));
            intent.putExtra("sessionStats", session[4] + "/" + session[3] + " (" + session[5] + "%)");
            startActivity(intent);
        }
    }

    private void deleteSession(int position) {
        if (position < sessionsList.size()) {  // CHANGED
            String[] session = sessionsList.get(position);  // CHANGED
            int sessionId = Integer.parseInt(session[0]);

            // Delete from database
            boolean success = db.deleteSession(sessionId);  // CHANGED

            if (success) {
                Toast.makeText(this, "Session deleted", Toast.LENGTH_SHORT).show();
                loadSessions(); // Refresh list
            } else {
                Toast.makeText(this, "Failed to delete", Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Refresh when returning from other activities
        loadSessions();
    }
}