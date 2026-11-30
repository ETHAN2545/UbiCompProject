package com.example.dublin8community.activities;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.dublin8community.R;
import com.example.dublin8community.models.Event;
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

    private boolean isSubscribed = false;
    private boolean subscriptionRequestInProgress = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_event_details);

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

        eventsRef.child(eventId).addListenerForSingleValueEvent(
                new ValueEventListener() {

                    @Override
                    public void onDataChange(DataSnapshot snapshot) {

                        Event event = snapshot.getValue(Event.class);

                        if (event == null) {

                            Toast.makeText(EventDetailsActivity.this, "Unable to load event details", Toast.LENGTH_SHORT).show();

                            finish();
                            return;
                        }

                        eventNameText.setText(event.eventName);
                        categoryText.setText("Category: " + event.category);
                        descriptionText.setText(event.description);
                        locationText.setText(event.locationName);
                        addressText.setText(event.address);

                        SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());

                        startTimeText.setText("Starts: " + dateFormat.format(new Date(event.startTime)));

                        endTimeText.setText("Ends: " + dateFormat.format(new Date(event.endTime)));
                    }

                    @Override
                    public void onCancelled(DatabaseError error) {

                        Toast.makeText(EventDetailsActivity.this, "Database error: " + error.getMessage(), Toast.LENGTH_LONG).show();
                    }
                }
        );
    }

    private void checkSubscriptionStatus() {

        subscriptionsRef.child(eventId).addListenerForSingleValueEvent(
                new ValueEventListener() {

                    @Override
                    public void onDataChange(DataSnapshot snapshot) {

                        isSubscribed = snapshot.exists();

                        updateSubscribeButton();
                    }

                    @Override
                    public void onCancelled(DatabaseError error) {

                        Toast.makeText(EventDetailsActivity.this, "Unable to check subscription: " + error.getMessage(), Toast.LENGTH_LONG).show();
                    }
                }
        );
    }

    private void subscribeToEvent() {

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

                        updateSubscribeButton();

                        Toast.makeText(EventDetailsActivity.this, "Successfully subscribed to event", Toast.LENGTH_SHORT).show();

                    } else {

                        Toast.makeText(EventDetailsActivity.this, "Subscription failed: " + task.getException().getMessage(), Toast.LENGTH_LONG).show();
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

                        updateSubscribeButton();

                        Toast.makeText(EventDetailsActivity.this, "Unsubscribed from event", Toast.LENGTH_SHORT).show();

                    } else {

                        Toast.makeText(EventDetailsActivity.this, "Unable to unsubscribe: " + task.getException().getMessage(), Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void updateSubscribeButton() {

        if (isSubscribed) {

            subscribeButton.setText("Unsubscribe");

        } else {

            subscribeButton.setText("Subscribe to Event");
        }
    }
}
