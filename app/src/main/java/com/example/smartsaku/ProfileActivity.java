package com.example.smartsaku;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class ProfileActivity extends AppCompatActivity {

    TextView tvUsername;
    Button btnLogout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        // --- UPDATED: Enable the Title Bar with Back Arrow ---
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("My Profile");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true); // Show the arrow
        }

        tvUsername = findViewById(R.id.tvUsernameProfile);
        btnLogout = findViewById(R.id.btnLogout);

        // 1. Get Saved Username
        SharedPreferences prefs = getSharedPreferences("BudgetApp", MODE_PRIVATE);
        String user = prefs.getString("current_user", "Guest");
        tvUsername.setText(user);

        // 2. Logout Logic
        btnLogout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(ProfileActivity.this, LoginActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
            }
        });
    }

    // --- NEW FUNCTION: Make the Back Arrow work ---
    @Override
    public boolean onSupportNavigateUp() {
        finish(); // Closes this activity and returns to the previous one (Dashboard)
        return true;
    }
}