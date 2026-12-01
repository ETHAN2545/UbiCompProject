package com.example.dublin8community.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.CalendarView;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.dublin8community.R;
import com.example.dublin8community.adapters.EventAdapter;
import com.example.dublin8community.models.Event;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class CalendarActivity extends AppCompatActivity {

    private CalendarView calendarView;
    private TextView selectedDateText;
    private TextView emptyEventsText;
    private ListView calendarEventsListView;

    private DatabaseReference eventsRef;
    private ValueEventListener eventsListener;

    private ArrayList<Event> allEvents;
    private ArrayList<Event> filteredEvents;

    private EventAdapter adapter;

    private long selectedDate;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_calendar);

        calendarView = findViewById(R.id.calendarView);
        selectedDateText = findViewById(R.id.selectedDateText);
        emptyEventsText = findViewById(R.id.emptyEventsText);
        calendarEventsListView = findViewById(R.id.calendarEventsListView);

        allEvents = new ArrayList<>();
        filteredEvents = new ArrayList<>();

        adapter = new EventAdapter(this, filteredEvents);
        calendarEventsListView.setAdapter(adapter);

        eventsRef = FirebaseDatabase.getInstance().getReference("events");

        selectedDate = getStartOfDay(System.currentTimeMillis());

        updateSelectedDateText();
        filterEventsByDate();

        calendarView.setOnDateChangeListener((view, year, month, dayOfMonth) -> {

            Calendar calendar = Calendar.getInstance();

            calendar.set(year, month, dayOfMonth, 0, 0, 0);

            calendar.set(Calendar.MILLISECOND, 0);

            selectedDate = calendar.getTimeInMillis();

            updateSelectedDateText();
            filterEventsByDate();
        });

        calendarEventsListView.setOnItemClickListener((parent, view, position, id) -> {

            Event event = filteredEvents.get(position);

            Intent intent = new Intent(CalendarActivity.this, EventDetailsActivity.class);

            intent.putExtra("eventId", event.eventId);

            startActivity(intent);
        });
    }

    @Override
    protected void onStart() {
        super.onStart();

        loadEvents();
    }

    private void loadEvents() {

        eventsListener = new ValueEventListener() {

            @Override
            public void onDataChange(DataSnapshot snapshot) {

                allEvents.clear();

                for (DataSnapshot eventSnapshot : snapshot.getChildren()) {

                    Event event = eventSnapshot.getValue(Event.class);

                    if (event != null) {

                        event.eventId = eventSnapshot.getKey();

                        allEvents.add(event);
                    }
                }

                filterEventsByDate();
            }

            @Override
            public void onCancelled(DatabaseError error) {

                Toast.makeText(CalendarActivity.this, "Unable to load events: " + error.getMessage(), Toast.LENGTH_LONG).show();
            }
        };

        eventsRef.addValueEventListener(eventsListener);
    }

    private void filterEventsByDate() {

        filteredEvents.clear();

        long dayStart = getStartOfDay(selectedDate);
        long dayEnd = getEndOfDay(selectedDate);

        for (Event event : allEvents) {

            if (event.startTime <= dayEnd && event.endTime >= dayStart) {

                filteredEvents.add(event);
            }
        }

        adapter.notifyDataSetChanged();

        updateEmptyEventsMessage();
    }

    private long getStartOfDay(long time) {

        Calendar calendar = Calendar.getInstance();

        calendar.setTimeInMillis(time);

        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);

        return calendar.getTimeInMillis();
    }

    private long getEndOfDay(long time) {

        Calendar calendar = Calendar.getInstance();

        calendar.setTimeInMillis(time);

        calendar.set(Calendar.HOUR_OF_DAY, 23);
        calendar.set(Calendar.MINUTE, 59);
        calendar.set(Calendar.SECOND, 59);
        calendar.set(Calendar.MILLISECOND, 999);

        return calendar.getTimeInMillis();
    }

    private void updateSelectedDateText() {

        SimpleDateFormat dateFormat = new SimpleDateFormat("EEEE, dd MMMM yyyy", Locale.getDefault());

        selectedDateText.setText("Events for " + dateFormat.format(new Date(selectedDate)));
    }

    private void updateEmptyEventsMessage() {

        if (filteredEvents.isEmpty()) {

            emptyEventsText.setVisibility(TextView.VISIBLE);

            emptyEventsText.setText("There are no events scheduled for this date.");

        } else {

            emptyEventsText.setVisibility(TextView.GONE);
        }
    }

    @Override
    protected void onStop() {
        super.onStop();

        if (eventsRef != null && eventsListener != null) {

            eventsRef.removeEventListener(eventsListener);
            eventsListener = null;
        }
    }
}
