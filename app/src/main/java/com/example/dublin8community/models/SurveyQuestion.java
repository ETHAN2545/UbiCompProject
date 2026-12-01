package com.example.dublin8community.models;

import java.util.ArrayList;

public class SurveyQuestion {

    public String questionId;
    public String questionText;
    public String questionType;
    public ArrayList<String> options;

    public SurveyQuestion() {
    }

    public SurveyQuestion(String questionId, String questionText, String questionType, ArrayList<String> options) {

        this.questionId = questionId;
        this.questionText = questionText;
        this.questionType = questionType;
        this.options = options;
    }
}
