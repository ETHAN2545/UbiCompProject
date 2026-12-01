package com.example.dublin8community.models;

import java.util.HashMap;

public class SurveyResponse {

    public String responseId;
    public String surveyId;
    public String userId;
    public String userName;

    public long submittedAt;

    public HashMap<String, String> answers;

    public SurveyResponse() {
    }

    public SurveyResponse(String responseId, String surveyId, String userId, String userName, long submittedAt, HashMap<String, String> answers) {

        this.responseId = responseId;
        this.surveyId = surveyId;
        this.userId = userId;
        this.userName = userName;
        this.submittedAt = submittedAt;
        this.answers = answers;
    }
}
