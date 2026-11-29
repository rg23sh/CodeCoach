package com.codecoach.app.feedback;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.codecoach.app.R;

public class FeedbackActivity extends AppCompatActivity {

    public static final String EXTRA_QUESTION = "question";
    public static final String EXTRA_SOURCE_CODE = "sourceCode";

    private TextView tvStatus;
    private TextView tvLogic;
    private TextView tvTimeComplexity;
    private TextView tvSpaceComplexity;
    private TextView tvEdgeCases;
    private TextView tvReadability;
    private TextView tvRecommendations;

    private ProgressBar progressBar;
    private LinearLayout feedbackContainer;
    private Button btnRetry;
    private Button btnBack;

    private OpenAIRepository repository;

    private String question;
    private String sourceCode;

    private boolean isAnalyzing = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_feedback);

        initializeViews();

        Intent intent = getIntent();

        question = intent.getStringExtra(EXTRA_QUESTION);
        sourceCode = intent.getStringExtra(EXTRA_SOURCE_CODE);

        btnBack.setOnClickListener(view -> finish());

        btnRetry.setOnClickListener(view -> analyzeSubmission());

        if (question == null || question.trim().isEmpty()
                || sourceCode == null
                || sourceCode.trim().isEmpty()) {

            showError("No valid code submission was received.");
            btnRetry.setVisibility(View.GONE);
            return;
        }

        analyzeSubmission();
    }

    private void initializeViews() {

        tvStatus = findViewById(R.id.tvStatus);
        tvLogic = findViewById(R.id.tvLogic);
        tvTimeComplexity = findViewById(R.id.tvTimeComplexity);
        tvSpaceComplexity = findViewById(R.id.tvSpaceComplexity);
        tvEdgeCases = findViewById(R.id.tvEdgeCases);
        tvReadability = findViewById(R.id.tvReadability);
        tvRecommendations = findViewById(R.id.tvRecommendations);

        progressBar = findViewById(R.id.progressBar);
        feedbackContainer = findViewById(R.id.feedbackContainer);

        btnRetry = findViewById(R.id.btnRetry);
        btnBack = findViewById(R.id.btnBack);
    }

    private void analyzeSubmission() {

        if (isAnalyzing) {
            return;
        }

        isAnalyzing = true;

        progressBar.setVisibility(View.VISIBLE);
        feedbackContainer.setVisibility(View.GONE);
        btnRetry.setVisibility(View.GONE);

        tvStatus.setText("Analyzing your Java solution...");

        try {

            if (repository == null) {
                repository = new OpenAIRepository();
            }

            repository.analyzeCode(
                    question,
                    sourceCode,
                    new OpenAIRepository.EvaluationCallback() {

                        @Override
                        public void onSuccess(EvaluationResult result) {

                            runOnUiThread(() -> {

                                if (!isFinishing() && !isDestroyed()) {
                                    displayFeedback(result);
                                }
                            });
                        }

                        @Override
                        public void onError(String message) {

                            runOnUiThread(() -> {

                                if (!isFinishing() && !isDestroyed()) {
                                    showError(message);
                                }
                            });
                        }
                    });

        } catch (Exception exception) {

            showError("AI service is not configured or available.");
        }
    }

    private void displayFeedback(EvaluationResult result) {

        isAnalyzing = false;

        progressBar.setVisibility(View.GONE);
        btnRetry.setVisibility(View.GONE);

        tvStatus.setText("Analysis completed successfully.");

        tvLogic.setText(result.getLogic());
        tvTimeComplexity.setText(result.getTimeComplexity());
        tvSpaceComplexity.setText(result.getSpaceComplexity());
        tvEdgeCases.setText(result.getEdgeCases());
        tvReadability.setText(result.getReadability());
        tvRecommendations.setText(result.getRecommendations());

        feedbackContainer.setVisibility(View.VISIBLE);
    }

    private void showError(String message) {

        isAnalyzing = false;

        progressBar.setVisibility(View.GONE);
        feedbackContainer.setVisibility(View.GONE);

        tvStatus.setText(message);

        btnRetry.setVisibility(View.VISIBLE);
    }
}
