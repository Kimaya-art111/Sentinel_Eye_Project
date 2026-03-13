package com.example.sentinel_eye_project;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

public class AboutUsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_aboutus);

        // OPTIONAL: if you want back arrow in actionbar
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("About Us");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish(); // back to previous page
        return true;
    }

    // ✅ Open Email App
    public void openEmail() {
        Intent intent = new Intent(Intent.ACTION_SENDTO);
        intent.setData(Uri.parse("mailto:sentinel.eye.support@gmail.com"));
        intent.putExtra(Intent.EXTRA_SUBJECT, "Sentinel Eye Support");
        startActivity(intent);
    }

    // ✅ Open Website
    public void openWebsite() {
        Intent intent = new Intent(Intent.ACTION_VIEW);
        intent.setData(Uri.parse("https://www.sentineleye.app"));
        startActivity(intent);
    }
}
