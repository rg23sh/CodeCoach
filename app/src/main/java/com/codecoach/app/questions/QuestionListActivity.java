package com.codecoach.app.questions;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.codecoach.app.R;

import java.util.ArrayList;
import java.util.List;

public class QuestionListActivity extends AppCompatActivity {

    private ListView questionList;
    private Spinner difficultySpinner;
    private ProgressBar progressBar;
    private TextView emptyText;

    private QuestionRepository repository;

    private final List<Question> allQuestions = new ArrayList<>();
    private final List<Question> displayedQuestions = new ArrayList<>();
    private final List<String> questionNames = new ArrayList<>();

    private ArrayAdapter<String> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_questions);

        questionList = findViewById(R.id.questionList);
        difficultySpinner = findViewById(R.id.difficultySpinner);
        progressBar = findViewById(R.id.progressBar);
        emptyText = findViewById(R.id.emptyText);

        repository = new QuestionRepository();

        // Create the list adapter once; filterQuestions() only changes its data
        adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                questionNames
        );
        questionList.setAdapter(adapter);

        setupDifficultyFilter();
        loadQuestions();

        questionList.setOnItemClickListener((parent, view, position, id) -> {

            Question selectedQuestion = displayedQuestions.get(position);

            Intent intent = new Intent(
                    QuestionListActivity.this,
                    QuestionDetailActivity.class
            );

            intent.putExtra("questionId", selectedQuestion.getId());
            intent.putExtra("title", selectedQuestion.getTitle());
            intent.putExtra("difficulty", selectedQuestion.getDifficulty());
            intent.putExtra("category", selectedQuestion.getCategory());
            intent.putExtra("description", selectedQuestion.getDescription());
            intent.putExtra("exampleInput", selectedQuestion.getExampleInput());
            intent.putExtra("exampleOutput", selectedQuestion.getExampleOutput());
            intent.putExtra("explanation", selectedQuestion.getExplanation());
            intent.putExtra("starterCode", selectedQuestion.getStarterCode());

            startActivity(intent);
        });
    }

    private void setupDifficultyFilter() {

        String[] difficulties = {
                "All Difficulties",
                "Easy",
                "Medium",
                "Hard"
        };

        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                difficulties
        );

        spinnerAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        difficultySpinner.setAdapter(spinnerAdapter);

        difficultySpinner.setOnItemSelectedListener(
                new AdapterView.OnItemSelectedListener() {

                    @Override
                    public void onItemSelected(
                            AdapterView<?> parent,
                            View view,
                            int position,
                            long id) {

                        filterQuestions(difficulties[position]);
                    }

                    @Override
                    public void onNothingSelected(AdapterView<?> parent) {
                    }
                }
        );
    }

    private void loadQuestions() {

        progressBar.setVisibility(View.VISIBLE);
        emptyText.setVisibility(View.GONE);

        repository.getQuestions(new QuestionRepository.QuestionsCallback() {

            @Override
            public void onSuccess(List<Question> questions) {

                if (isFinishing() || isDestroyed()) {
                    return;
                }

                progressBar.setVisibility(View.GONE);

                allQuestions.clear();
                allQuestions.addAll(questions);

                filterQuestions(
                        difficultySpinner.getSelectedItem().toString()
                );
            }

            @Override
            public void onError(String message) {

                if (isFinishing() || isDestroyed()) {
                    return;
                }

                progressBar.setVisibility(View.GONE);
                emptyText.setText(message);
                emptyText.setVisibility(View.VISIBLE);
            }
        });
    }

    private void filterQuestions(String difficulty) {

        // The spinner fires once at start-up, before the questions have loaded.
        // Wait for the data so "No questions available." does not flash on screen.
        if (allQuestions.isEmpty()) {
            return;
        }

        displayedQuestions.clear();
        questionNames.clear();

        for (Question question : allQuestions) {

            if (difficulty.equals("All Difficulties")
                    || difficulty.equalsIgnoreCase(question.getDifficulty())) {

                displayedQuestions.add(question);

                questionNames.add(
                        question.getTitle()
                                + "\nDifficulty: " + question.getDifficulty()
                                + " | Category: " + question.getCategory()
                );
            }
        }

        adapter.notifyDataSetChanged();

        if (displayedQuestions.isEmpty()) {
            emptyText.setText("No questions available.");
            emptyText.setVisibility(View.VISIBLE);
        } else {
            emptyText.setVisibility(View.GONE);
        }
    }
}