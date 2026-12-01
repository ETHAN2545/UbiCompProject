package com.example.dublin8community.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.dublin8community.R;
import com.example.dublin8community.models.Survey;

import java.util.ArrayList;

public class SurveyAdapter extends ArrayAdapter<Survey> {

    public SurveyAdapter(Context context, ArrayList<Survey> surveys) {
        super(context, 0, surveys);
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {

        if (convertView == null) {
            convertView = LayoutInflater.from(getContext()).inflate(R.layout.survey_list_item, parent, false);
        }

        Survey survey = getItem(position);

        TextView surveyTitleText = convertView.findViewById(R.id.surveyTitleText);

        TextView surveyDescriptionText = convertView.findViewById(R.id.surveyDescriptionText);

        TextView surveyStatusText = convertView.findViewById(R.id.surveyStatusText);

        if (survey != null) {

            surveyTitleText.setText(survey.title);
            surveyDescriptionText.setText(survey.description);

            if (survey.active) {
                surveyStatusText.setText("Status: Active");
            } else {
                surveyStatusText.setText("Status: Inactive");
            }
        }

        return convertView;
    }
}
