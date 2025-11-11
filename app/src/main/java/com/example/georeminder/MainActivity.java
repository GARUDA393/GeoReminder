package com.example.georeminder;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import android.Manifest;
import android.app.PendingIntent;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.google.android.gms.location.Geofence;
import com.google.android.gms.location.GeofencingClient;
import com.google.android.gms.location.GeofencingRequest;
import com.google.android.gms.location.LocationServices;

public class MainActivity extends AppCompatActivity {

    private static final int PERMISSION_REQUEST_CODE = 1001;
    private GeofencingClient geofencingClient;
    private PendingIntent geofencePendingIntent;

    private EditText message, latitude, longitude, radius;
    private Button setReminderButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize UI elements
        message = findViewById(R.id.editTextMessage);
        latitude = findViewById(R.id.editTextLatitude);
        longitude = findViewById(R.id.editTextLongitude);
        radius = findViewById(R.id.editTextRadius);
        setReminderButton = findViewById(R.id.buttonSetReminder);

        // Initialize Geofencing client
        geofencingClient = LocationServices.getGeofencingClient(this);

        setReminderButton.setOnClickListener(v -> checkPermissionsAndSetGeofence());
    }

    private void checkPermissionsAndSetGeofence() {
        String[] permissions = (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) ?
                new String[]{Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_BACKGROUND_LOCATION} :
                new String[]{Manifest.permission.ACCESS_FINE_LOCATION};

        // Check if permissions are granted
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            // Request permissions
            ActivityCompat.requestPermissions(this, permissions, PERMISSION_REQUEST_CODE);
            return;
        }

        // Permissions are granted, proceed to set geofence
        setGeofence();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                // Permission granted, set geofence
                setGeofence();
            } else {
                Toast.makeText(this, "Location permission is required for reminders.", Toast.LENGTH_LONG).show();
            }
        }
    }

    private void setGeofence() {
        try {
            // 1. Get user input
            String reminderMessage = message.getText().toString();
            double lat = Double.parseDouble(latitude.getText().toString());
            double lon = Double.parseDouble(longitude.getText().toString());
            float rad = Float.parseFloat(radius.getText().toString());

            // 2. Build the Geofence object
            Geofence geofence = new Geofence.Builder()
                    .setRequestId("MY_REMINDER_ID_" + System.currentTimeMillis()) // Unique ID
                    .setCircularRegion(lat, lon, rad) // Latitude, Longitude, Radius (meters)
                    .setExpirationDuration(Geofence.NEVER_EXPIRE) // Geofence stays active
                    .setTransitionTypes(Geofence.GEOFENCE_TRANSITION_ENTER) // Trigger on entering
                    .setLoiteringDelay(5000) // Optional: wait 5s before triggering (to prevent false alarms)
                    .build();

            // 3. Create the Geofencing Request
            GeofencingRequest geofencingRequest = new GeofencingRequest.Builder()
                    .setInitialTrigger(GeofencingRequest.INITIAL_TRIGGER_ENTER)
                    .addGeofence(geofence)
                    .build();

            // 4. Create the Pending Intent for the Geofence transition
            Intent intent = new Intent(this, GeofenceBroadcastReceiver.class);
            // Pass the reminder message to the BroadcastReceiver
            intent.putExtra("reminder_message", reminderMessage);

            int flags = (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) ? PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_MUTABLE : PendingIntent.FLAG_UPDATE_CURRENT;
            geofencePendingIntent = PendingIntent.getBroadcast(this, 0, intent, flags);

            // 5. Add the Geofences
            geofencingClient.addGeofences(geofencingRequest, geofencePendingIntent)
                    .addOnSuccessListener(aVoid ->
                            Toast.makeText(MainActivity.this, "Reminder Set: " + reminderMessage, Toast.LENGTH_LONG).show())
                    .addOnFailureListener(e ->
                            Toast.makeText(MainActivity.this, "Failed to set reminder: " + e.getMessage(), Toast.LENGTH_LONG).show());

        } catch (NumberFormatException e) {
            Toast.makeText(this, "Please enter valid numbers for location and radius.", Toast.LENGTH_SHORT).show();
        } catch (SecurityException e) {
            Toast.makeText(this, "Location permission denied.", Toast.LENGTH_SHORT).show();
        }
    }
}