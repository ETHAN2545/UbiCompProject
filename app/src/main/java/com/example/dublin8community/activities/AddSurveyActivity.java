package com.example.dublin8community.activities;

import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.dublin8community.R;
import com.example.dublin8community.models.Survey;
import com.example.dublin8community.models.SurveyQuestion;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;

public class AddSurveyActivity extends AppCompatActivity {

    private EditText surveyTitleInput;
    private EditText surveyDescriptionInput;

    private EditText questionTextInput;
    private EditText questionOptionsInput;

    private Spinner questionTypeSpinner;

    private CheckBox activeCheckBox;

    private Button addQuestionButton;
    private Button saveSurveyButton;

    private TextView questionsListText;

    private DatabaseReference surveysRef;

    private ArrayList<SurveyQuestion> questionList;

    private String surveyId;
    private String createdBy;

    private long createdAt;

    private int questionCounter = 1;

    private boolean isEditing = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_survey);

        surveyTitleInput = findViewById(R.id.surveyTitleInput);
        surveyDescriptionInput = findViewById(R.id.surveyDescriptionInput);

        questionTextInput = findViewById(R.id.questionTextInput);
        questionOptionsInput = findViewById(R.id.questionOptionsInput);

        questionTypeSpinner = findViewById(R.id.questionTypeSpinner);

        activeCheckBox = findViewById(R.id.activeCheckBox);

        addQuestionButton = findViewById(R.id.addQuestionButton);
        saveSurveyButton = findViewById(R.id.saveSurveyButton);

        questionsListText = findViewById(R.id.questionsListText);

        surveysRef = FirebaseDatabase.getInstance().getReference("surveys");

        questionList = new ArrayList<>();

        setupQuestionTypeSpinner();

        surveyId = getIntent().getStringExtra("surveyId");

        if (surveyId != null) {

            isEditing = true;

            setTitle("Edit Survey");
            saveSurveyButton.setText("Update Survey");

            loadSurvey(surveyId);

        } else {

            setTitle("Create Survey");
            saveSurveyButton.setText("Save Survey");
        }

        addQuestionButton.setOnClickListener(v -> addQuestion());

        saveSurveyButton.setOnClickListener(v -> saveSurvey());
    }

    private void setupQuestionTypeSpinner() {

        String[] questionTypes = {"Multiple Choice", "Written Answer"};

        ArrayAdapter<String> questionTypeAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, questionTypes);

        questionTypeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

        questionTypeSpinner.setAdapter(questionTypeAdapter);

        questionTypeSpinner.setOnItemSelectedListener(
                new AdapterView.OnItemSelectedListener() {

                    @Override
                    public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {

                        if (position == 0) {

                            questionOptionsInput.setVisibility(View.VISIBLE);

                        } else {

                            questionOptionsInput.setVisibility(View.GONE);
                        }
                    }

                    @Override
                    public void onNothingSelected(AdapterView<?> parent) {
                    }
                }
        );
    }

    private void loadSurvey(String surveyId) {

        surveysRef.child(surveyId).addListenerForSingleValueEvent(new ValueEventListener() {

            @Override
            public void onDataChange(DataSnapshot snapshot) {

                Survey survey = snapshot.getValue(Survey.class);

                if (survey == null) {

                    Toast.makeText(AddSurveyActivity.this, "Survey could not be found", Toast.LENGTH_SHORT).show();

                    finish();
                    return;
                }

                surveyTitleInput.setText(survey.title);

                surveyDescriptionInput.setText(survey.description);

                activeCheckBox.setChecked(survey.active);

                createdBy = survey.createdBy;
                createdAt = survey.createdAt;

                questionList.clear();

                if (survey.questions != null) {

                    questionList.addAll(survey.questions);
                }

                questionCounter = questionList.size() + 1;

                updateQuestionsList();
            }

            @Override
            public void onCancelled(DatabaseError error) {

                Toast.makeText(AddSurveyActivity.this, "Unable to load survey: " + error.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void addQuestion() {

        String questionText = questionTextInput.getText().toString().trim();

        String questionType;

        ArrayList<String> options = new ArrayList<>();

        if (questionText.isEmpty()) {

            questionTextInput.setError("Enter a question");
            questionTextInput.requestFocus();
            return;
        }

        if (questionTypeSpinner.getSelectedItemPosition() == 0) {

            questionType = "multiple_choice";

            String optionsText = questionOptionsInput.getText().toString().trim();

            if (optionsText.isEmpty()) {

                questionOptionsInput.setError("Enter at least two answer options");

                questionOptionsInput.requestFocus();
                return;
            }

            String[] optionArray = optionsText.split("\\n");

            for (String option : optionArray) {

                String cleanedOption = option.trim();

                if (!cleanedOption.isEmpty()) {

                    options.add(cleanedOption);
                }
            }

            if (options.size() < 2) {

                questionOptionsInput.setError("A multiple-choice question needs at least two options");

                questionOptionsInput.requestFocus();
                return;
            }

        } else {

            questionType = "text";
        }

        String questionId = "question_" + questionCounter;

        SurveyQuestion question = new SurveyQuestion(questionId, questionText, questionType, options);

        questionList.add(question);

        questionCounter++;

        updateQuestionsList();

        questionTextInput.setText("");
        questionOptionsInput.setText("");

        questionTypeSpinner.setSelection(0);

        Toast.makeText(this, "Question added successfully", Toast.LENGTH_SHORT).show();
    }

    private void updateQuestionsList() {

        StringBuilder builder = new StringBuilder();

        for (int i = 0; i < questionList.size(); i++) {

            SurveyQuestion question = questionList.get(i);

            builder.append(i + 1).append(". ").append(question.questionText).append("\n");

            if ("multiple_choice".equals(question.questionType)) {

                builder.append("   Type: Multiple Choice\n");

                if (question.options != null) {

                    for (String option : question.options) {

                        builder.append("   - ").append(option).append("\n");
                    }
                }

            } else {

                builder.append("   Type: Written Answer\n");
            }

            builder.append("\n");
        }

        if (questionList.isEmpty()) {

            builder.append("No questions added yet.");
        }

        questionsListText.setText(builder.toString());
    }

    private void saveSurvey() {

        String title = surveyTitleInput.getText().toString().trim();

        String description = surveyDescriptionInput.getText().toString().trim();

        if (title.isEmpty()) {

            surveyTitleInput.setError("Enter a survey title");
            surveyTitleInput.requestFocus();
            return;
        }

        if (description.isEmpty()) {

            surveyDescriptionInput.setError("Enter a survey description");

            surveyDescriptionInput.requestFocus();
            return;
        }

        if (questionList.isEmpty()) {

            Toast.makeText(this, "Add at least one question before saving", Toast.LENGTH_SHORT).show();

            return;
        }

        String userId = FirebaseAuth.getInstance().getUid();

        if (userId == null) {

            Toast.makeText(this, "Please log in first", Toast.LENGTH_SHORT).show();

            return;
        }

        if (!isEditing) {

            surveyId = surveysRef.push().getKey();

            if (surveyId == null) {

                Toast.makeText(this, "Unable to generate survey ID", Toast.LENGTH_SHORT).show();

                return;
            }

            createdBy = userId;
            createdAt = System.currentTimeMillis();
        }

        Survey survey = new Survey(surveyId, title, description, activeCheckBox.isChecked(), createdBy, createdAt, questionList);

        saveSurveyButton.setEnabled(false);

        surveysRef.child(surveyId).setValue(survey).addOnCompleteListener(task -> {

            saveSurveyButton.setEnabled(true);

            if (task.isSuccessful()) {

                String message = isEditing ? "Survey updated successfully" : "Survey created successfully";

                Toast.makeText(AddSurveyActivity.this, message, Toast.LENGTH_LONG).show();

                finish();

            } else {

                String errorMessage = task.getException() != null ? task.getException().getMessage() : "Unknown error";

                Toast.makeText(AddSurveyActivity.this, "Unable to save survey: " + errorMessage, Toast.LENGTH_LONG).show();
            }
        });
    }
}
