package com.codecoach.app.questions;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.annotation.NonNull;

import com.codecoach.app.R;

import java.util.List;

/** Shows each question as a card in the questions list. */
public class QuestionAdapter extends ArrayAdapter<Question> {

    public QuestionAdapter(Context context, List<Question> questions) {
        super(context, 0, questions);
    }

    @NonNull
    @Override
    public View getView(int position, View convertView, @NonNull ViewGroup parent) {

        // Reuse the old row if there is one, otherwise create it from the XML
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext())
                    .inflate(R.layout.item_question, parent, false);
        }

        Question question = getItem(position);

        TextView title = convertView.findViewById(R.id.questionItemTitle);
        TextView description = convertView.findViewById(R.id.questionItemDescription);
        TextView category = convertView.findViewById(R.id.questionItemCategory);
        TextView difficulty = convertView.findViewById(R.id.questionItemDifficulty);

        title.setText(question.getTitle());
        description.setText(question.getDescription());
        category.setText(question.getCategory());
        DifficultyHelper.applyChip(difficulty, question.getDifficulty());

        return convertView;
    }
}