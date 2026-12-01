package com.example.dublin8community.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.NotificationManagerCompat;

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
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class MyRemindersActivity extends AppCompatActivity {

    private ListView remindersListView;
    private TextView emptyRemindersText;

    private DatabaseReference subscriptionsRef;
    private DatabaseReference eventsRef;

    private ArrayList<String> reminderList;
    private ArrayList<String> eventIds;

    private ArrayAdapter<String> adapter;

    private boolean notificationsEnabled;

    private ValueEventListener subscriptionsListener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_reminders);

        remindersListView = findViewById(R.id.remindersListView);
        emptyRemindersText = findViewById(R.id.emptyRemindersText);

        reminderList = new ArrayList<>();
        eventIds = new ArrayList<>();

        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, reminderList);

        remindersListView.setAdapter(adapter);

        String userId = FirebaseAuth.getInstance().getUid();

        if (userId == null) {
            Toast.makeText(this, "Please log in first", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        subscriptionsRef = FirebaseDatabase.getInstance().getReference("subscriptions").child(userId);

        eventsRef = FirebaseDatabase.getInstance().getReference("events");

        remindersListView.setOnItemClickListener((parent, view, position, id) -> {

            if (position < eventIds.size()) {

                String eventId = eventIds.get(position);

                Intent intent = new Intent(MyRemindersActivity.this, EventDetailsActivity.class);

                intent.putExtra("eventId", eventId);
                startActivity(intent);
            }
        });
    }

    @Override
    protected void onStart() {
        super.onStart();

        notificationsEnabled = NotificationManagerCompat.from(this).areNotificationsEnabled();

        loadReminders();
    }

    private void loadReminders() {

        subscriptionsListener = new ValueEventListener() {

            @Override
            public void onDataChange(DataSnapshot snapshot) {

                reminderList.clear();
                eventIds.clear();

                adapter.notifyDataSetChanged();

                if (!snapshot.exists()) {
                    updateEmptyMessage();
                    return;
                }

                for (DataSnapshot subscription : snapshot.getChildren()) {

                    String eventId = subscription.getKey();

                    if (eventId != null) {
                        loadEventReminder(eventId);
                    }
                }
            }

            @Override
            public void onCancelled(DatabaseError error) {

                Toast.makeText(MyRemindersActivity.this, "Unable to load reminders: " + error.getMessage(), Toast.LENGTH_LONG).show();
            }
        };

        subscriptionsRef.addValueEventListener(subscriptionsListener);
    }

    private void loadEventReminder(String eventId) {

        eventsRef.child(eventId).addListenerForSingleValueEvent(new ValueEventListener() {

            @Override
            public void onDataChange(DataSnapshot snapshot) {

                Event event = snapshot.getValue(Event.class);

                if (event == null) {
                    return;
                }

                event.eventId = eventId;

                long currentTime = System.currentTimeMillis();

                long reminderTime = event.startTime - (60 * 60 * 1000);

                SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());

                String reminderDate = dateFormat.format(new Date(reminderTime));

                String eventDate = dateFormat.format(new Date(event.startTime));

                String status;

                if (!notificationsEnabled) {

                    EventReminder.cancelReminder(MyRemindersActivity.this, eventId);

                    status = "Notifications disabled";

                } else if (reminderTime <= currentTime) {

                    EventReminder.cancelReminder(MyRemindersActivity.this, eventId);

                    status = "Reminder time has passed";

                } else {

                    EventReminder.scheduleReminder(MyRemindersActivity.this, eventId, event.eventName, event.locationName, event.startTime);

                    if (EventReminder.isReminderScheduled(MyRemindersActivity.this, eventId)) {

                        status = "Reminder scheduled";

                    } else {

                        status = "Reminder not scheduled";
                    }
                }

                String reminderDetails = event.eventName + "\n" + "Location: " + event.locationName + "\n" + "Event starts: " + eventDate + "\n" + "Reminder time: " + reminderDate + "\n" + "Status: " + status + "\n" + "Tap to view event details";

                if (!eventIds.contains(eventId)) {

                    eventIds.add(eventId);
                    reminderList.add(reminderDetails);

                    adapter.notifyDataSetChanged();
                }

                updateEmptyMessage();
            }

            @Override
            public void onCancelled(DatabaseError error) {

                Toast.makeText(MyRemindersActivity.this, "Unable to load event: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void updateEmptyMessage() {

        if (reminderList.isEmpty()) {

            emptyRemindersText.setVisibility(TextView.VISIBLE);
            emptyRemindersText.setText("You have not subscribed to any events.");

        } else {

            emptyRemindersText.setVisibility(TextView.GONE);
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
