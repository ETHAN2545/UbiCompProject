package com.example.dublin8community.models;

import java.util.ArrayList;

public class Survey {

    public String surveyId;
    public String title;
    public String description;

    public boolean active;

    public String createdBy;
    public long createdAt;

    public ArrayList<SurveyQuestion> questions;

    public Survey() {
    }

    public Survey(String surveyId, String title, String description, boolean active, String createdBy, long createdAt, ArrayList<SurveyQuestion> questions) {

        this.surveyId = surveyId;
        this.title = title;
        this.description = description;
        this.active = active;
        this.createdBy = createdBy;
        this.createdAt = createdAt;
        this.questions = questions;
    }
}
