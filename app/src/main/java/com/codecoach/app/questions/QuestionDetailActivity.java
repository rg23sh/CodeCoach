package com.codecoach.app.questions;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.codecoach.app.R;
import com.codecoach.app.editor.CodeEditorActivity;

public class QuestionDetailActivity extends AppCompatActivity {

    private Question selectedQuestion;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_question_detail);

        TextView titleText = findViewById(R.id.detailTitle);
        TextView difficultyText = findViewById(R.id.detailDifficulty);
        TextView categoryText = findViewById(R.id.detailCategory);
        TextView descriptionText = findViewById(R.id.detailDescription);
        TextView exampleInputText = findViewById(R.id.detailExampleInput);
        TextView exampleOutputText = findViewById(R.id.detailExampleOutput);
        TextView explanationText = findViewById(R.id.detailExplanation);

        Button solveButton = findViewById(R.id.solveButton);

        loadQuestion();

        if (selectedQuestion == null) {
            Toast.makeText(this, "Question not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        titleText.setText(selectedQuestion.getTitle());
        difficultyText.setText("Difficulty: " + selectedQuestion.getDifficulty());
        categoryText.setText("Category: " + selectedQuestion.getCategory());
        descriptionText.setText(selectedQuestion.getDescription());
        exampleInputText.setText(selectedQuestion.getExampleInput());
        exampleOutputText.setText(selectedQuestion.getExampleOutput());
        explanationText.setText(selectedQuestion.getExplanation());

        solveButton.setOnClickListener(v -> openCodeEditor());
    }

    private void loadQuestion() {

        Intent intent = getIntent();

        String id = intent.getStringExtra("questionId");

        // Normal case: QuestionListActivity sends every field of the question
        String title = intent.getStringExtra("title");

        if (title != null) {
            selectedQuestion = new Question(
                    id,
                    title,
                    intent.getStringExtra("difficulty"),
                    intent.getStringExtra("category"),
                    intent.getStringExtra("description"),
                    intent.getStringExtra("exampleInput"),
                    intent.getStringExtra("exampleOutput"),
                    intent.getStringExtra("explanation"),
                    intent.getStringExtra("starterCode")
            );
            return;
        }

        // only an id was sent, so we look it up in the built-in sample questions
        selectedQuestion = new QuestionRepository().getQuestionById(id);
    }

    private void openCodeEditor() {

        Intent intent = new Intent(
                QuestionDetailActivity.this,
                CodeEditorActivity.class
        );

        // The editor and the AI feedback only receive one description field,
        String fullDescription = selectedQuestion.getDescription()
                + "\n\nExample input: " + selectedQuestion.getExampleInput()
                + "\nExample output: " + selectedQuestion.getExampleOutput()
                + "\nExplanation: " + selectedQuestion.getExplanation();

        intent.putExtra(CodeEditorActivity.EXTRA_QUESTION_ID, selectedQuestion.getId());
        intent.putExtra(CodeEditorActivity.EXTRA_TITLE, selectedQuestion.getTitle());
        intent.putExtra(CodeEditorActivity.EXTRA_DIFFICULTY, selectedQuestion.getDifficulty());
        intent.putExtra(CodeEditorActivity.EXTRA_DESCRIPTION, fullDescription);
        intent.putExtra(CodeEditorActivity.EXTRA_STARTER_CODE, selectedQuestion.getStarterCode());

        startActivity(intent);
    }
}