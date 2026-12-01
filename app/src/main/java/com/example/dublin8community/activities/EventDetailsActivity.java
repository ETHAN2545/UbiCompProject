package com.example.dublin8community.activities;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.example.dublin8community.R;
import com.example.dublin8community.models.Event;
import com.example.dublin8community.utils.EventReminder;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class EventDetailsActivity extends AppCompatActivity {

    private TextView eventNameText;
    private TextView categoryText;
    private TextView descriptionText;
    private TextView locationText;
    private TextView addressText;
    private TextView startTimeText;
    private TextView endTimeText;

    private Button subscribeButton;

    private DatabaseReference eventsRef;
    private DatabaseReference subscriptionsRef;

    private String eventId;
    private String userId;

    private Event currentEvent;

    private boolean isSubscribed = false;
    private boolean remindersEnabled = true;
    private boolean subscriptionRequestInProgress = false;

    private ActivityResultLauncher<String> notificationPermissionLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_event_details);

        notificationPermissionLauncher = registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
            if (!isGranted) {
                Toast.makeText(this, "Notifications are disabled. You can enable them in Settings.", Toast.LENGTH_LONG).show();
            }
        });

        eventNameText = findViewById(R.id.eventNameText);
        categoryText = findViewById(R.id.categoryText);
        descriptionText = findViewById(R.id.descriptionText);
        locationText = findViewById(R.id.locationText);
        addressText = findViewById(R.id.addressText);
        startTimeText = findViewById(R.id.startTimeText);
        endTimeText = findViewById(R.id.endTimeText);

        subscribeButton = findViewById(R.id.subscribeButton);

        eventsRef = FirebaseDatabase.getInstance().getReference("events");

        userId = FirebaseAuth.getInstance().getUid();

        if (userId == null) {
            Toast.makeText(this, "Please log in first", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        subscriptionsRef = FirebaseDatabase.getInstance().getReference("subscriptions").child(userId);

        eventId = getIntent().getStringExtra("eventId");

        if (eventId != null) {
            loadEventDetails(eventId);
            checkSubscriptionStatus();
        } else {
            Toast.makeText(this, "Event not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        subscribeButton.setOnClickListener(v -> {

            if (!subscriptionRequestInProgress) {

                if (isSubscribed) {
                    unsubscribeFromEvent();
                } else {
                    subscribeToEvent();
                }
            }
        });
    }

    private void loadEventDetails(String eventId) {

        eventsRef.child(eventId).addListenerForSingleValueEvent(new ValueEventListener() {

            @Override
            public void onDataChange(DataSnapshot snapshot) {

                Event event = snapshot.getValue(Event.class);

                if (event == null) {
                    Toast.makeText(EventDetailsActivity.this, "Unable to load event details", Toast.LENGTH_SHORT).show();
                    finish();
                    return;
                }

                event.eventId = eventId;
                currentEvent = event;

                eventNameText.setText(event.eventName);
                categoryText.setText("Category: " + event.category);
                descriptionText.setText(event.description);
                locationText.setText(event.locationName);
                addressText.setText(event.address);

                SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());

                startTimeText.setText("Starts: " + dateFormat.format(new Date(event.startTime)));

                endTimeText.setText("Ends: " + dateFormat.format(new Date(event.endTime)));

                refreshReminderIfNeeded();
            }

            @Override
            public void onCancelled(DatabaseError error) {

                Toast.makeText(EventDetailsActivity.this, "Database error: " + error.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void checkSubscriptionStatus() {

        subscriptionsRef.child(eventId).addListenerForSingleValueEvent(new ValueEventListener() {

            @Override
            public void onDataChange(DataSnapshot snapshot) {

                isSubscribed = snapshot.exists();

                Boolean enabled = snapshot.child("remindersEnabled").getValue(Boolean.class);

                remindersEnabled = enabled == null || enabled;

                updateSubscribeButton();

                refreshReminderIfNeeded();
            }

            @Override
            public void onCancelled(DatabaseError error) {

                Toast.makeText(EventDetailsActivity.this, "Unable to check subscription: " + error.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void subscribeToEvent() {

        if (currentEvent == null) {
            Toast.makeText(this, "Event details are still loading. Please try again.", Toast.LENGTH_SHORT).show();
            return;
        }

        subscriptionRequestInProgress = true;
        subscribeButton.setEnabled(false);

        Map<String, Object> subscription = new HashMap<>();

        subscription.put("subscribedAt", System.currentTimeMillis());
        subscription.put("remindersEnabled", true);

        subscriptionsRef.child(eventId).setValue(subscription).addOnCompleteListener(task -> {

            subscriptionRequestInProgress = false;
            subscribeButton.setEnabled(true);

            if (task.isSuccessful()) {

                isSubscribed = true;
                remindersEnabled = true;

                updateSubscribeButton();

                requestNotificationPermission();

                refreshReminderIfNeeded();

                Toast.makeText(EventDetailsActivity.this, "Successfully subscribed to event", Toast.LENGTH_SHORT).show();

            } else {

                String errorMessage = task.getException() != null ? task.getException().getMessage() : "Unknown error";

                Toast.makeText(EventDetailsActivity.this, "Subscription failed: " + errorMessage, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void unsubscribeFromEvent() {

        subscriptionRequestInProgress = true;
        subscribeButton.setEnabled(false);

        subscriptionsRef.child(eventId).removeValue().addOnCompleteListener(task -> {

            subscriptionRequestInProgress = false;
            subscribeButton.setEnabled(true);

            if (task.isSuccessful()) {

                isSubscribed = false;
                remindersEnabled = false;

                updateSubscribeButton();

                EventReminder.cancelReminder(EventDetailsActivity.this, eventId);

                Toast.makeText(EventDetailsActivity.this, "Unsubscribed from event", Toast.LENGTH_SHORT).show();

            } else {

                String errorMessage = task.getException() != null ? task.getException().getMessage() : "Unknown error";

                Toast.makeText(EventDetailsActivity.this, "Unable to unsubscribe: " + errorMessage, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void refreshReminderIfNeeded() {

        if (currentEvent == null || eventId == null) {
            return;
        }

        if (isSubscribed && remindersEnabled) {

            EventReminder.scheduleReminder(EventDetailsActivity.this, eventId, currentEvent.eventName, currentEvent.locationName, currentEvent.startTime);

        } else {

            EventReminder.cancelReminder(EventDetailsActivity.this, eventId
            );
        }
    }

    private void requestNotificationPermission() {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {

            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {

                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS);
            }
        }
    }

    private void updateSubscribeButton() {

        subscribeButton.setText(isSubscribed ? "Unsubscribe" : "Subscribe to Event");
    }
}
