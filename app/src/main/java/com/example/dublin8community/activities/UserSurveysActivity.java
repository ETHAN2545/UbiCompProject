package com.example.dublin8community.activities;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.dublin8community.R;
import com.example.dublin8community.adapters.SurveyAdapter;
import com.example.dublin8community.models.Survey;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;

public class UserSurveysActivity extends AppCompatActivity {

    private ListView surveysListView;
    private TextView emptySurveysText;

    private DatabaseReference surveysRef;
    private ValueEventListener surveysListener;

    private ArrayList<Survey> surveyList;
    private SurveyAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_surveys);

        surveysListView = findViewById(R.id.surveysListView);
        emptySurveysText = findViewById(R.id.emptySurveysText);

        surveyList = new ArrayList<>();

        adapter = new SurveyAdapter(this, surveyList);
        surveysListView.setAdapter(adapter);

        surveysRef = FirebaseDatabase.getInstance().getReference("surveys");

        surveysListView.setOnItemClickListener((parent, view, position, id) -> {

            Survey survey = surveyList.get(position);

            showSurveyDetails(survey);
        });
    }

    @Override
    protected void onStart() {
        super.onStart();

        loadActiveSurveys();
    }

    private void loadActiveSurveys() {

        surveysListener = new ValueEventListener() {

            @Override
            public void onDataChange(DataSnapshot snapshot) {

                surveyList.clear();

                for (DataSnapshot surveySnapshot : snapshot.getChildren()) {

                    Survey survey = surveySnapshot.getValue(Survey.class);

                    if (survey != null && survey.active) {

                        survey.surveyId = surveySnapshot.getKey();

                        surveyList.add(survey);
                    }
                }

                adapter.notifyDataSetChanged();

                updateEmptyMessage();
            }

            @Override
            public void onCancelled(DatabaseError error) {

                Toast.makeText(UserSurveysActivity.this, "Unable to load surveys: " + error.getMessage(), Toast.LENGTH_LONG).show();
            }
        };

        surveysRef.addValueEventListener(surveysListener);
    }


    private void showSurveyDetails(Survey survey) {

        int questionCount = survey.questions == null ? 0 : survey.questions.size();

        String message = survey.description + "\n\nNumber of questions: " + questionCount;

        new AlertDialog.Builder(this).setTitle(survey.title).setMessage(message).setPositiveButton("Start Survey", (dialog, which) -> {

            Intent intent = new Intent(UserSurveysActivity.this, CompleteSurveyActivity.class);

            intent.putExtra("surveyId", survey.surveyId);
            startActivity(intent);
        })
                .setNegativeButton("Cancel", null)
                .show();
    }


    private void updateEmptyMessage() {

        if (surveyList.isEmpty()) {

            emptySurveysText.setVisibility(TextView.VISIBLE);

            emptySurveysText.setText("There are currently no active surveys available.");

        } else {

            emptySurveysText.setVisibility(TextView.GONE);
        }
    }

    @Override
    protected void onStop() {
        super.onStop();

        if (surveysRef != null && surveysListener != null) {

            surveysRef.removeEventListener(surveysListener);
            surveysListener = null;
        }
    }
}
