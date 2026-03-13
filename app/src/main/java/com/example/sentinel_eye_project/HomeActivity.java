package com.example.sentinel_eye_project;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

public class HomeActivity extends AppCompatActivity {

    CardView cardCamera, cardAlerts, cardLiveLocation, cardProfile, cardAboutUs, cardFeedback, cardLogout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        cardCamera = findViewById(R.id.cardCamera);
        cardAlerts = findViewById(R.id.cardAlerts);
        cardLiveLocation = findViewById(R.id.cardLiveLocation);
        cardProfile = findViewById(R.id.cardProfile);
        cardAboutUs = findViewById(R.id.cardAboutUs);
        cardFeedback = findViewById(R.id.cardFeedback);
        cardLogout = findViewById(R.id.cardLogout);

        // Camera module
        cardCamera.setOnClickListener(view -> {
            Toast.makeText(this, "Opening Camera...", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(HomeActivity.this, LiveCameraActivity.class));
        });

        // Alerts module
        cardAlerts.setOnClickListener(view -> {
            Toast.makeText(this, "Opening Alerts...", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(HomeActivity.this, AlertsActivity.class));
        });

        // Live Location module
        cardLiveLocation.setOnClickListener(view -> {
            Toast.makeText(this, "Opening Live Location...", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(HomeActivity.this, LocationActivity.class));
        });

        // Profile module
        cardProfile.setOnClickListener(view -> {
            Toast.makeText(this, "Opening Profile...", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(HomeActivity.this, ProfileActivity.class));
        });

        // About Us module
        cardAboutUs.setOnClickListener(view -> {
            Toast.makeText(this, "Opening About Us...", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(HomeActivity.this, AboutUsActivity.class));
        });

        // Feedback module
        cardFeedback.setOnClickListener(view -> {
            Toast.makeText(this, "Opening Feedback...", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(HomeActivity.this, FeedbackActivity.class));
        });

        // Logout module
        cardLogout.setOnClickListener(view -> {
            Toast.makeText(this, "Logged out successfully!", Toast.LENGTH_SHORT).show();

            Intent intent = new Intent(HomeActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
    }
}
