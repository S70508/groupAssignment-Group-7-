package com.example.attendancecounter;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {

    EditText editMatric, editPassword;
    Button btnLogin, btnRegister;
    DatabaseHandler db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        db = new DatabaseHandler(this);

        editMatric = findViewById(R.id.editMatric);
        editPassword = findViewById(R.id.editPassword);
        btnLogin = findViewById(R.id.btnLogin);
        btnRegister = findViewById(R.id.btnRegister);

        btnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                loginUser();
            }
        });

        btnRegister.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                goToRegister();
            }
        });
    }

    private void loginUser() {
        String matric = editMatric.getText().toString().trim();
        String password = editPassword.getText().toString().trim();

        if (matric.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Please enter matric and password", Toast.LENGTH_SHORT).show();
            return;
        }

        // Check credentials
        if (db.checkUser(matric, password)) {
            Toast.makeText(this, "Login successful!", Toast.LENGTH_SHORT).show();

            // Check if user is president (has clubs)
            if (db.isPresident(matric)) {
                // Go to Club Choice page
                Intent intent = new Intent(LoginActivity.this, ClubChoiceActivity.class);
                intent.putExtra("matric", matric);
                startActivity(intent);
            } else {
                // If user is not president of any club
                Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                intent.putExtra("matric", matric);
                startActivity(intent);
            }
            finish();
        } else {
            Toast.makeText(this, "Invalid matric or password", Toast.LENGTH_SHORT).show();
        }
    }

    private void goToRegister() {
        Intent intent = new Intent(this, RegisterActivity.class);
        startActivity(intent);
        finish();
    }
}