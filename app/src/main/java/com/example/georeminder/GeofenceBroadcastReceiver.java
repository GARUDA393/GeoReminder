package com.example.georeminder;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.util.Log;

import androidx.core.app.NotificationCompat;

import com.google.android.gms.location.Geofence;
import com.google.android.gms.location.GeofencingEvent;

public class GeofenceBroadcastReceiver extends BroadcastReceiver {

    private static final String TAG = "GeofenceReceiver";
    private static final String CHANNEL_ID = "Geofence_Channel";

    @Override
    public void onReceive(Context context, Intent intent) {
        // 1. Get the geofencing event
        GeofencingEvent geofencingEvent = GeofencingEvent.fromIntent(intent);
        if (geofencingEvent.hasError()) {
            Log.e(TAG, "Geofencing Error: " + geofencingEvent.getErrorCode());
            return;
        }

        // 2. Check the transition type
        int geofenceTransition = geofencingEvent.getGeofenceTransition();

        if (geofenceTransition == Geofence.GEOFENCE_TRANSITION_ENTER) {
            // User entered the geofence

            String reminderMessage = intent.getStringExtra("reminder_message");
            if (reminderMessage == null) {
                reminderMessage = "You've entered a reminder location!";
            }

            // 3. Display the notification
            sendNotification(context, "Location Reminder!", reminderMessage);

            // OPTIONAL: Remove the geofence after it triggers
            // This is more complex and usually handled in a Geofence-specific IntentService or by the client.

        } else {
            // Log other transitions if needed
            Log.d(TAG, "Geofence transition: " + geofenceTransition);
        }
    }

    private void sendNotification(Context context, String title, String message) {
        NotificationManager notificationManager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);

        // Create the NotificationChannel for Android O and above
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "Geofence Reminders",
                    NotificationManager.IMPORTANCE_HIGH
            );
            notificationManager.createNotificationChannel(channel);
        }

        // Build the notification
        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_launcher_background) // A simple default icon
                .setContentTitle(title)
                .setContentText(message)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true);

        // Display the notification
        notificationManager.notify(0, builder.build());
    }
}