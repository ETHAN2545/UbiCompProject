package com.example.dublin8community.activities;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.dublin8community.R;
import com.example.dublin8community.models.Survey;
import com.example.dublin8community.models.SurveyQuestion;
import com.example.dublin8community.models.SurveyResponse;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.HashMap;

public class CompleteSurveyActivity extends AppCompatActivity {

    private TextView surveyTitleText;
    private TextView surveyDescriptionText;
    private LinearLayout questionsContainer;
    private Button submitSurveyButton;

    private DatabaseReference surveysRef;
    private DatabaseReference usersRef;
    private DatabaseReference responsesRef;

    private FirebaseUser currentUser;

    private Survey currentSurvey;
    private String surveyId;
    private String userName = "Community Member";

    private final HashMap<String, View> answerViews = new HashMap<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_complete_survey);

        surveyTitleText = findViewById(R.id.surveyTitleText);
        surveyDescriptionText = findViewById(R.id.surveyDescriptionText);
        questionsContainer = findViewById(R.id.questionsContainer);
        submitSurveyButton = findViewById(R.id.submitSurveyButton);

        surveyId = getIntent().getStringExtra("surveyId");

        currentUser = FirebaseAuth.getInstance().getCurrentUser();

        if (surveyId == null || currentUser == null) {
            Toast.makeText(this, "Unable to open survey. Please log in again.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        surveysRef = FirebaseDatabase.getInstance().getReference("surveys");
        usersRef = FirebaseDatabase.getInstance().getReference("users");
        responsesRef = FirebaseDatabase.getInstance().getReference("surveyResponses");

        submitSurveyButton.setEnabled(false);
        submitSurveyButton.setOnClickListener(v -> submitSurvey());

        loadSurvey();
        loadUserName();
    }

    private void loadSurvey() {
        surveysRef.child(surveyId).addListenerForSingleValueEvent(new ValueEventListener() {

            @Override
            public void onDataChange(DataSnapshot snapshot) {

                if (!snapshot.exists()) {
                    Toast.makeText(CompleteSurveyActivity.this, "This survey no longer exists.", Toast.LENGTH_LONG).show();
                    finish();
                    return;
                }

                currentSurvey = snapshot.getValue(Survey.class);

                if (currentSurvey == null || !currentSurvey.active) {
                    Toast.makeText(CompleteSurveyActivity.this, "This survey is no longer active.", Toast.LENGTH_LONG).show();

                    finish();
                    return;
                }

                currentSurvey.surveyId = surveyId;

                if (currentSurvey.questions == null || currentSurvey.questions.isEmpty()) {

                    Toast.makeText(CompleteSurveyActivity.this, "This survey has no questions.", Toast.LENGTH_LONG).show();
                    finish();
                    return;
                }

                surveyTitleText.setText(currentSurvey.title);
                surveyDescriptionText.setText(currentSurvey.description);

                checkPreviousSubmission();
            }

            @Override
            public void onCancelled(DatabaseError error) {

                Toast.makeText(CompleteSurveyActivity.this, "Unable to load survey: " + error.getMessage(), Toast.LENGTH_LONG).show();
                finish();
            }
        });
    }

    private void loadUserName() {
        usersRef.child(currentUser.getUid()).addListenerForSingleValueEvent(new ValueEventListener() {

            @Override
            public void onDataChange(DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    String name = snapshot.child("name").getValue(String.class);

                    if (name != null && !name.trim().isEmpty()) {
                        userName = name;
                    }
                }
            }

            @Override
            public void onCancelled(DatabaseError error) {
            }
        });
    }

    private void checkPreviousSubmission() {

        responsesRef.child(surveyId).child(currentUser.getUid()).addListenerForSingleValueEvent(new ValueEventListener() {

            @Override
            public void onDataChange(DataSnapshot snapshot) {

                if (snapshot.exists()) {

                    Toast.makeText(CompleteSurveyActivity.this, "You have already submitted this survey.", Toast.LENGTH_LONG).show();
                    finish();
                    return;
                        }

                displayQuestions();
                submitSurveyButton.setEnabled(true);
            }

            @Override
            public void onCancelled(DatabaseError error) {
                Toast.makeText(CompleteSurveyActivity.this, "Unable to check previous submissions: " + error.getMessage(), Toast.LENGTH_LONG).show();
                finish();
            }
        });
    }

    private void displayQuestions() {
        questionsContainer.removeAllViews();
        answerViews.clear();

        int questionNumber = 1;

        for (SurveyQuestion question : currentSurvey.questions) {

            TextView questionText = new TextView(this);
            questionText.setText(questionNumber + ". " + question.questionText);
            questionText.setTextSize(18);
            questionText.setPadding(0, 24, 0, 12);
            questionsContainer.addView(questionText);

            if ("multiple_choice".equals(question.questionType)) {
                displayMultipleChoiceQuestion(question);
            } else if ("text".equals(question.questionType)) {
                displayWrittenQuestion(question);
            }

            questionNumber++;
        }
    }

    private void displayMultipleChoiceQuestion(SurveyQuestion question) {

        RadioGroup radioGroup = new RadioGroup(this);
        radioGroup.setOrientation(RadioGroup.VERTICAL);

        if (question.options != null) {
            for (String option : question.options) {

                RadioButton radioButton = new RadioButton(this);
                radioButton.setText(option);
                radioButton.setTextSize(16);

                radioGroup.addView(radioButton);
            }
        }

        questionsContainer.addView(radioGroup);
        answerViews.put(question.questionId, radioGroup);
    }

    private void displayWrittenQuestion(SurveyQuestion question) {

        EditText answerInput = new EditText(this);
        answerInput.setHint("Enter your answer");
        answerInput.setTextSize(16);
        answerInput.setMinLines(2);
        answerInput.setGravity(android.view.Gravity.TOP);
        answerInput.setPadding(16, 12, 16, 12);

        questionsContainer.addView(answerInput);
        answerViews.put(question.questionId, answerInput);
    }

    private void submitSurvey() {

        if (currentSurvey == null) {
            return;
        }

        HashMap<String, String> answers = new HashMap<>();

        for (int i = 0; i < currentSurvey.questions.size(); i++) {

            SurveyQuestion question = currentSurvey.questions.get(i);
            String questionId = question.questionId;

            if (questionId == null || questionId.trim().isEmpty()) {
                questionId = "question_" + (i + 1);
            }

            View answerView = answerViews.get(question.questionId);

            if (answerView == null) {
                answerView = answerViews.get(questionId);
            }

            String answer = "";

            if (answerView instanceof RadioGroup) {

                RadioGroup radioGroup = (RadioGroup) answerView;
                int selectedId = radioGroup.getCheckedRadioButtonId();

                if (selectedId != -1) {
                    RadioButton selectedButton = radioGroup.findViewById(selectedId);
                    answer = selectedButton.getText().toString().trim();
                }

            } else if (answerView instanceof EditText) {

                EditText answerInput = (EditText) answerView;
                answer = answerInput.getText().toString().trim();
            }

            if (answer.isEmpty()) {
                Toast.makeText(this, "Please answer question " + (i + 1) + ".", Toast.LENGTH_SHORT).show();
                return;
            }

            answers.put(questionId, answer);
        }

        submitSurveyButton.setEnabled(false);

        String uid = currentUser.getUid();

        SurveyResponse response = new SurveyResponse(uid, surveyId, uid, userName, System.currentTimeMillis(), answers);

        responsesRef.child(surveyId).child(uid).setValue(response).addOnSuccessListener(unused -> {

            Toast.makeText(CompleteSurveyActivity.this, "Survey submitted successfully.", Toast.LENGTH_LONG).show();
            finish();
        })
                .addOnFailureListener(error -> {

                    submitSurveyButton.setEnabled(true);
                    Toast.makeText(CompleteSurveyActivity.this, "Unable to submit survey: " + error.getMessage(), Toast.LENGTH_LONG).show();
                });
    }
}
