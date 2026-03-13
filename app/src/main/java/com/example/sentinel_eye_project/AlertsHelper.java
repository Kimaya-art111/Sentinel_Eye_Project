package com.example.sentinel_eye_project;

import android.Manifest;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.location.Location;
import android.telephony.SmsManager;

import androidx.core.content.ContextCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;

public class AlertsHelper {

    // ✅ Old method still works (simple SMS)
    public static void sendSmsIfSaved(Context context, String message) {

        if (ContextCompat.checkSelfPermission(context, Manifest.permission.SEND_SMS)
                != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        SharedPreferences prefs = context.getSharedPreferences("SentinelPrefs", Context.MODE_PRIVATE);
        String n1 = prefs.getString("emergency1", "");
        String n2 = prefs.getString("emergency2", "");

        if (n1.isEmpty() || n2.isEmpty()) return;

        try {
            SmsManager smsManager = SmsManager.getDefault();
            smsManager.sendTextMessage(n1, null, message, null, null);
            smsManager.sendTextMessage(n2, null, message, null, null);
        } catch (Exception ignored) {}
    }

    // ✅ NEW: Send SMS with Live Location
    public static void sendSmsWithLiveLocation(Context context, String message) {

        // 1) Check SMS permission
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.SEND_SMS)
                != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        // 2) Check Location permission
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        // 3) Get saved numbers
        SharedPreferences prefs = context.getSharedPreferences("SentinelPrefs", Context.MODE_PRIVATE);
        String n1 = prefs.getString("emergency1", "");
        String n2 = prefs.getString("emergency2", "");
        if (n1.isEmpty() || n2.isEmpty()) return;

        // 4) Get phone location
        FusedLocationProviderClient fusedClient =
                LocationServices.getFusedLocationProviderClient(context);

        fusedClient.getLastLocation().addOnSuccessListener(location -> {

            String finalMsg = message;

            if (location != null) {
                double lat = location.getLatitude();
                double lng = location.getLongitude();
                String mapLink = "https://maps.google.com/?q=" + lat + "," + lng;

                finalMsg = message + "\n📍 Live Location: " + mapLink;
            } else {
                finalMsg = message + "\n📍 Location not available!";
            }

            try {
                SmsManager smsManager = SmsManager.getDefault();
                smsManager.sendTextMessage(n1, null, finalMsg, null, null);
                smsManager.sendTextMessage(n2, null, finalMsg, null, null);
            } catch (Exception ignored) {}
        });
    }
}
