package com.example.dublin8community.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.dublin8community.R;
import com.example.dublin8community.adapters.EventAdapter;
import com.example.dublin8community.models.Event;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class MySubscriptionsActivity extends AppCompatActivity {

    private ListView subscriptionsListView;
    private TextView emptySubscriptionsText;

    private DatabaseReference subscriptionsRef;
    private DatabaseReference eventsRef;

    private List<Event> eventList;
    private EventAdapter eventAdapter;

    private ValueEventListener subscriptionsListener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_subscriptions);

        subscriptionsListView = findViewById(R.id.subscriptionsListView);
        emptySubscriptionsText = findViewById(R.id.emptySubscriptionsText);

        String userId = FirebaseAuth.getInstance().getUid();

        if (userId == null) {
            Toast.makeText(this, "Please log in first", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        subscriptionsRef = FirebaseDatabase.getInstance().getReference("subscriptions").child(userId);

        eventsRef = FirebaseDatabase.getInstance().getReference("events");

        eventList = new ArrayList<>();

        eventAdapter = new EventAdapter(this, eventList);
        subscriptionsListView.setAdapter(eventAdapter);

        subscriptionsListView.setOnItemClickListener((parent, view, position, id) -> {

            Event selectedEvent = eventList.get(position);

            Intent intent = new Intent(MySubscriptionsActivity.this, EventDetailsActivity.class);

            intent.putExtra("eventId", selectedEvent.eventId);

            startActivity(intent);
        });

        subscriptionsListView.setOnItemLongClickListener((parent, view, position, id) -> {

            Event selectedEvent = eventList.get(position);

            confirmUnsubscribe(selectedEvent);

            return true;
        });
    }

    @Override
    protected void onStart() {
        super.onStart();
        loadSubscriptions();
    }

    private void loadSubscriptions() {

        subscriptionsListener = new ValueEventListener() {

            @Override
            public void onDataChange(DataSnapshot snapshot) {

                eventList.clear();

                eventAdapter.notifyDataSetChanged();

                if (!snapshot.exists()) {
                    updateEmptyMessage();
                    return;
                }

                for (DataSnapshot subscriptionSnapshot : snapshot.getChildren()) {

                    String eventId = subscriptionSnapshot.getKey();

                    if (eventId != null) {
                        loadSubscribedEvent(eventId);
                    }
                }

                updateEmptyMessage();
            }

            @Override
            public void onCancelled(DatabaseError error) {

                Toast.makeText(MySubscriptionsActivity.this, "Failed to load subscriptions: " + error.getMessage(), Toast.LENGTH_LONG).show();
            }
        };

        subscriptionsRef.addValueEventListener(subscriptionsListener);
    }

    private void loadSubscribedEvent(String eventId) {

        eventsRef.child(eventId).addListenerForSingleValueEvent(
                new ValueEventListener() {

                    @Override
                    public void onDataChange(DataSnapshot snapshot) {

                        Event event = snapshot.getValue(Event.class);

                        if (event != null) {

                            event.eventId = eventId;

                            boolean alreadyAdded = false;

                            for (Event existingEvent : eventList) {
                                if (eventId.equals(existingEvent.eventId)) {
                                    alreadyAdded = true;
                                    break;
                                }
                            }

                            if (!alreadyAdded) {
                                eventList.add(event);
                            }
                        }

                        eventAdapter.notifyDataSetChanged();
                        updateEmptyMessage();
                    }

                    @Override
                    public void onCancelled(DatabaseError error) {

                        Toast.makeText(MySubscriptionsActivity.this, "Unable to load event: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                }
        );
    }

    private void confirmUnsubscribe(Event event) {

        new android.app.AlertDialog.Builder(this).setTitle("Unsubscribe").setMessage("Are you sure you want to unsubscribe from " + event.eventName + "?").setPositiveButton("Unsubscribe", (dialog, which) -> {

            subscriptionsRef.child(event.eventId).removeValue().addOnCompleteListener(task -> {

                if (task.isSuccessful()) {

                    Toast.makeText(MySubscriptionsActivity.this, "Successfully unsubscribed", Toast.LENGTH_SHORT).show();

                } else {

                    Toast.makeText(MySubscriptionsActivity.this, "Failed to unsubscribe", Toast.LENGTH_SHORT).show();
                }
            });
        })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void updateEmptyMessage() {

        if (eventList.isEmpty()) {

            emptySubscriptionsText.setVisibility(TextView.VISIBLE);
            subscriptionsListView.setVisibility(ListView.GONE);

        } else {

            emptySubscriptionsText.setVisibility(TextView.GONE);
            subscriptionsListView.setVisibility(ListView.VISIBLE);
        }
    }

    @Override
    protected void onStop() {
        super.onStop();

        if (subscriptionsListener != null) {
            subscriptionsRef.removeEventListener(subscriptionsListener);
        }
    }
}
