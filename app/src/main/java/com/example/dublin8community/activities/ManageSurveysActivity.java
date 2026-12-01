package com.example.dublin8community.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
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

public class ManageSurveysActivity extends AppCompatActivity {

    private Button addSurveyButton;
    private ListView surveysListView;
    private TextView emptySurveysText;

    private DatabaseReference surveysRef;
    private ValueEventListener surveysListener;

    private ArrayList<Survey> surveyList;
    private SurveyAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_surveys);

        addSurveyButton = findViewById(R.id.addSurveyButton);
        surveysListView = findViewById(R.id.surveysListView);
        emptySurveysText = findViewById(R.id.emptySurveysText);

        surveyList = new ArrayList<>();

        adapter = new SurveyAdapter(this, surveyList);
        surveysListView.setAdapter(adapter);

        surveysRef = FirebaseDatabase.getInstance().getReference("surveys");

        addSurveyButton.setOnClickListener(v -> {

            Intent intent = new Intent(ManageSurveysActivity.this, AddSurveyActivity.class);

            startActivity(intent);
        });
    }

    @Override
    protected void onStart() {
        super.onStart();

        loadSurveys();
    }

    private void loadSurveys() {

        surveysListener = new ValueEventListener() {

            @Override
            public void onDataChange(DataSnapshot snapshot) {

                surveyList.clear();

                for (DataSnapshot surveySnapshot : snapshot.getChildren()) {

                    Survey survey = surveySnapshot.getValue(Survey.class);

                    if (survey != null) {

                        survey.surveyId = surveySnapshot.getKey();

                        surveyList.add(survey);
                    }
                }

                adapter.notifyDataSetChanged();

                if (surveyList.isEmpty()) {
                    emptySurveysText.setVisibility(TextView.VISIBLE);
                } else {
                    emptySurveysText.setVisibility(TextView.GONE);
                }
            }

            @Override
            public void onCancelled(DatabaseError error) {

                Toast.makeText(ManageSurveysActivity.this, "Unable to load surveys: " + error.getMessage(), Toast.LENGTH_LONG).show();
            }
        };

        surveysRef.addValueEventListener(surveysListener);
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
