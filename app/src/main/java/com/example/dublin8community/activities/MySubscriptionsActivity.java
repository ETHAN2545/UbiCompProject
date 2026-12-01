package com.example.dublin8community.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import android.app.AlertDialog;

import androidx.appcompat.app.AppCompatActivity;

import com.example.dublin8community.R;
import com.example.dublin8community.adapters.EventAdapter;
import com.example.dublin8community.models.Event;
import com.example.dublin8community.utils.EventReminder;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;

public class MySubscriptionsActivity extends AppCompatActivity {

    private ListView subscriptionsListView;
    private TextView emptySubscriptionsText;

    private DatabaseReference subscriptionsRef;
    private DatabaseReference eventsRef;

    private ArrayList<Event> eventList;
    private EventAdapter adapter;

    private ValueEventListener subscriptionsListener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_subscriptions);

        subscriptionsListView = findViewById(R.id.subscriptionsListView);
        emptySubscriptionsText = findViewById(R.id.emptySubscriptionsText);

        eventList = new ArrayList<>();

        adapter = new EventAdapter(this, eventList);
        subscriptionsListView.setAdapter(adapter);

        String userId = FirebaseAuth.getInstance().getUid();

        if (userId == null) {
            Toast.makeText(this, "Please log in first", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        subscriptionsRef = FirebaseDatabase.getInstance().getReference("subscriptions").child(userId);

        eventsRef = FirebaseDatabase.getInstance().getReference("events");

        subscriptionsListView.setOnItemClickListener((parent, view, position, id) -> {

            Event event = eventList.get(position);

            Intent intent = new Intent(MySubscriptionsActivity.this, EventDetailsActivity.class);

            intent.putExtra("eventId", event.eventId);
            startActivity(intent);
        });

        subscriptionsListView.setOnItemLongClickListener((parent, view, position, id) -> {

            Event event = eventList.get(position);
            confirmUnsubscribe(event);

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
                adapter.notifyDataSetChanged();

                if (!snapshot.exists()) {
                    updateEmptyMessage();
                    return;
                }

                for (DataSnapshot subscription : snapshot.getChildren()) {

                    String eventId = subscription.getKey();

                    if (eventId != null) {
                        loadSubscribedEvent(eventId);
                    }
                }
            }

            @Override
            public void onCancelled(DatabaseError error) {

                Toast.makeText(MySubscriptionsActivity.this, "Unable to load subscriptions: " + error.getMessage(), Toast.LENGTH_LONG).show();
            }
        };

        subscriptionsRef.addValueEventListener(subscriptionsListener);
    }

    private void loadSubscribedEvent(String eventId) {

        eventsRef.child(eventId).addListenerForSingleValueEvent(new ValueEventListener() {

            @Override
            public void onDataChange(DataSnapshot snapshot) {

                Event event = snapshot.getValue(Event.class);

                if (event == null) {
                    return;
                }

                event.eventId = eventId;

                for (Event existingEvent : eventList) {
                    if (existingEvent.eventId.equals(eventId)) {
                        return;
                    }
                }

                eventList.add(event);

                adapter.notifyDataSetChanged();
                updateEmptyMessage();
            }

            @Override
            public void onCancelled(DatabaseError error) {

                Toast.makeText(MySubscriptionsActivity.this, "Unable to load event: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void confirmUnsubscribe(Event event) {

        new AlertDialog.Builder(this).setTitle("Unsubscribe from Event").setMessage("Are you sure you want to unsubscribe from " + event.eventName + "?").setPositiveButton("Unsubscribe", (dialog, which) -> {

            subscriptionsRef.child(event.eventId).removeValue().addOnCompleteListener(task -> {

                if (task.isSuccessful()) {

                    EventReminder.cancelReminder(MySubscriptionsActivity.this, event.eventId);

                    eventList.remove(event);

                    adapter.notifyDataSetChanged();
                    updateEmptyMessage();

                    Toast.makeText(MySubscriptionsActivity.this, "Successfully unsubscribed", Toast.LENGTH_SHORT).show();

                } else {

                    String errorMessage = task.getException() != null ? task.getException().getMessage() : "Unknown error";

                    Toast.makeText(MySubscriptionsActivity.this, "Failed to unsubscribe: " + errorMessage, Toast.LENGTH_LONG).show();
                }
            });
        })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void updateEmptyMessage() {

        if (eventList.isEmpty()) {

            emptySubscriptionsText.setVisibility(TextView.VISIBLE);
            emptySubscriptionsText.setText("You have not subscribed to any events.");

        } else {

            emptySubscriptionsText.setVisibility(TextView.GONE);
        }
    }

    @Override
    protected void onStop() {
        super.onStop();

        if (subscriptionsRef != null && subscriptionsListener != null) {
            subscriptionsRef.removeEventListener(subscriptionsListener);
            subscriptionsListener = null;
        }
    }
}
