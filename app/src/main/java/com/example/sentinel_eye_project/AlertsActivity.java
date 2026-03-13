package com.example.sentinel_eye_project;

import android.Manifest;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.telephony.SmsManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

public class AlertsActivity extends AppCompatActivity {

    EditText etNumber1, etNumber2;
    Button btnSave, btnTestSms;
    TextView txtSaved;

    SharedPreferences prefs;

    private static final int SMS_PERMISSION_CODE = 1001;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_alerts);

        etNumber1 = findViewById(R.id.etNumber1);
        etNumber2 = findViewById(R.id.etNumber2);
        btnSave = findViewById(R.id.btnSave);
        btnTestSms = findViewById(R.id.btnTestSms);
        txtSaved = findViewById(R.id.txtSaved);

        prefs = getSharedPreferences("SentinelPrefs", MODE_PRIVATE);

        loadSavedContacts();

        btnSave.setOnClickListener(v -> {
            String n1 = etNumber1.getText().toString().trim();
            String n2 = etNumber2.getText().toString().trim();

            if (n1.isEmpty() || n2.isEmpty()) {
                Toast.makeText(this, "Please enter both numbers", Toast.LENGTH_SHORT).show();
                return;
            }

            prefs.edit()
                    .putString("emergency1", n1)
                    .putString("emergency2", n2)
                    .apply();

            Toast.makeText(this, "Contacts saved successfully ✅", Toast.LENGTH_SHORT).show();
            loadSavedContacts();
        });

        btnTestSms.setOnClickListener(v -> {
            if (!hasSmsPermission()) {
                requestSmsPermission();
                return;
            }
            sendHelpAlertSMS("TEST ALERT: Sentinel Eye detected help gesture!");
        });
    }

    private void loadSavedContacts() {
        String n1 = prefs.getString("emergency1", "");
        String n2 = prefs.getString("emergency2", "");

        if (!n1.isEmpty()) etNumber1.setText(n1);
        if (!n2.isEmpty()) etNumber2.setText(n2);

        if (n1.isEmpty() || n2.isEmpty()) {
            txtSaved.setText("No contacts saved yet.");
        } else {
            txtSaved.setText("Saved Contacts:\n1) " + n1 + "\n2) " + n2);
        }
    }

    private boolean hasSmsPermission() {
        return ContextCompat.checkSelfPermission(this, Manifest.permission.SEND_SMS)
                == PackageManager.PERMISSION_GRANTED;
    }

    private void requestSmsPermission() {
        ActivityCompat.requestPermissions(this,
                new String[]{Manifest.permission.SEND_SMS},
                SMS_PERMISSION_CODE);
    }

    // ✅ this is the function you will call when HELP is detected
    public void sendHelpAlertSMS(String message) {
        String n1 = prefs.getString("emergency1", "");
        String n2 = prefs.getString("emergency2", "");

        if (n1.isEmpty() || n2.isEmpty()) {
            Toast.makeText(this, "Please save emergency contacts first!", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            SmsManager smsManager = SmsManager.getDefault();
            smsManager.sendTextMessage(n1, null, message, null, null);
            smsManager.sendTextMessage(n2, null, message, null, null);

            Toast.makeText(this, "Emergency SMS sent ✅", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Toast.makeText(this, "SMS failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == SMS_PERMISSION_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "SMS permission granted ✅", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "SMS permission denied ❌", Toast.LENGTH_SHORT).show();
            }
        }
    }
}
