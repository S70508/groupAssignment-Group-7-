package com.example.attendancecounter;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class RegisterActivity extends AppCompatActivity {

    EditText editName, editMatric, editClubName, editPassword, editConfirmPassword;
    Button btnRegister, btnLogin;
    DatabaseHandler db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        db = new DatabaseHandler(this);

        editName = findViewById(R.id.editName);
        editMatric = findViewById(R.id.editMatric);
        editClubName = findViewById(R.id.editClubName);
        editPassword = findViewById(R.id.editPassword);
        editConfirmPassword = findViewById(R.id.editConfirmPassword);
        btnRegister = findViewById(R.id.btnRegister);
        btnLogin = findViewById(R.id.btnLogin);

        btnRegister.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                registerUserAndClub();
            }
        });

        btnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                goToLogin();
            }
        });
    }

    private void registerUserAndClub() {
        String name = editName.getText().toString().trim();
        String matric = editMatric.getText().toString().trim();
        String clubName = editClubName.getText().toString().trim();
        String password = editPassword.getText().toString().trim();
        String confirmPassword = editConfirmPassword.getText().toString().trim();

        // Validation
        if (name.isEmpty() || matric.isEmpty() || clubName.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!password.equals(confirmPassword)) {
            Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show();
            return;
        }

        if (password.length() < 4 || password.length() > 6) {
            Toast.makeText(this, "Password must be 4-6 digits", Toast.LENGTH_SHORT).show();
            return;
        }

        // Add user only if not exists
        if (!db.checkMatricExists(matric)) {
            boolean userSuccess = db.addUser(name, matric, password);
            if (!userSuccess) {
                Toast.makeText(this, "User registration failed", Toast.LENGTH_SHORT).show();
                return;
            }
        }

        // Add club (always attempt)
        boolean clubSuccess = db.addClub(clubName, matric);
        if (clubSuccess) {
            Toast.makeText(this, "Club registration successful!", Toast.LENGTH_SHORT).show();

            // Automatically login
            Intent intent = new Intent(RegisterActivity.this, MainActivity.class);
            intent.putExtra("matric", matric);
            intent.putExtra("clubName", clubName);
            startActivity(intent);
            finish();
        } else {
            Toast.makeText(this, "Club registration failed", Toast.LENGTH_SHORT).show();
        }
    }

    private void goToLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        startActivity(intent);
        finish();
    }
}