package com.example.dublin8community.activities;

import android.os.Bundle;
import android.widget.TextView;
import android.content.Intent;
import android.widget.Button;

import com.google.firebase.auth.FirebaseAuth;
import com.example.dublin8community.MainActivity;
import com.example.dublin8community.activities.UserEventsActivity;
import com.example.dublin8community.activities.CalendarActivity;
import com.example.dublin8community.activities.UserSurveysActivity;

import androidx.appcompat.app.AppCompatActivity;

import com.example.dublin8community.R;

public class UserDashboardActivity extends AppCompatActivity {

    private TextView welcomeText;
    private Button eventsButton;
    private Button servicesButton;
    private Button eventsMapButton;
    private Button servicesMapButton;
    private Button subscriptionsButton;
    private Button surveysButton;
    private Button calendarButton;
    private Button remindersButton;
    private Button logoutButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_dashboard);

        welcomeText = findViewById(R.id.welcomeText);
        eventsButton = findViewById(R.id.eventsButton);
        servicesButton = findViewById(R.id.servicesButton);
        surveysButton = findViewById(R.id.surveysButton);
        eventsMapButton = findViewById(R.id.eventsMapButton);
        servicesMapButton = findViewById(R.id.servicesMapButton);
        subscriptionsButton = findViewById(R.id.subscriptionsButton);
        calendarButton = findViewById(R.id.calendarButton);
        remindersButton = findViewById(R.id.remindersButton);
        logoutButton = findViewById(R.id.logoutButton);


        welcomeText.setText("Dublin 8 Community");

        eventsButton.setOnClickListener(v -> {

            Intent intent = new Intent(UserDashboardActivity.this, UserEventsActivity.class);

            startActivity(intent);
        });

        servicesButton.setOnClickListener(v -> {

            Intent intent = new Intent(UserDashboardActivity.this, UserServicesActivity.class);

            startActivity(intent);
        });

        surveysButton.setOnClickListener(v -> {

            Intent intent = new Intent(UserDashboardActivity.this, UserSurveysActivity.class);

            startActivity(intent);
        });

        eventsMapButton.setOnClickListener(v -> {

            Intent intent = new Intent(UserDashboardActivity.this, EventsMapActivity.class);

            startActivity(intent);
        });

        servicesMapButton.setOnClickListener(v -> {

            Intent intent = new Intent(UserDashboardActivity.this, ServicesMapActivity.class);

            startActivity(intent);
        });

        subscriptionsButton.setOnClickListener(v -> {

            Intent intent = new Intent(UserDashboardActivity.this, MySubscriptionsActivity.class);

            startActivity(intent);
        });

        calendarButton.setOnClickListener(v -> {

            Intent intent = new Intent(UserDashboardActivity.this, CalendarActivity.class);

            startActivity(intent);
        });

        remindersButton.setOnClickListener(v -> {
            Intent intent = new Intent(UserDashboardActivity.this, MyRemindersActivity.class);

            startActivity(intent);
        });

        logoutButton.setOnClickListener(v -> {

            FirebaseAuth.getInstance().signOut();

            Intent intent = new Intent(UserDashboardActivity.this, MainActivity.class);

            startActivity(intent);
            finish();
        });
    }
}
