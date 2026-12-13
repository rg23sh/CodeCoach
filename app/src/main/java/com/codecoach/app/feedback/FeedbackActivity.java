package com.codecoach.app.feedback;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import com.codecoach.app.data.FirebaseRepository;
import com.codecoach.app.data.SubmissionRecord;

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

    private final android.os.Handler timeoutHandler =
            new android.os.Handler(android.os.Looper.getMainLooper());

    private int analysisAttempt = 0;

    private boolean hasInternet() {
        android.net.ConnectivityManager manager =
                (android.net.ConnectivityManager)
                getSystemService(CONNECTIVITY_SERVICE);

        if (manager == null) return false;

        android.net.Network network = manager.getActiveNetwork();
        if (network == null) return false;

        android.net.NetworkCapabilities capabilities =
                manager.getNetworkCapabilities(network);

        return capabilities != null
                && capabilities.hasCapability(
                    android.net.NetworkCapabilities.NET_CAPABILITY_INTERNET)
                && capabilities.hasCapability(
                    android.net.NetworkCapabilities.NET_CAPABILITY_VALIDATED);
    }

    private void analyzeSubmission() {
        if (isAnalyzing) return;

        if (!hasInternet()) {
            showError("No internet connection. Reconnect and press Retry.");
            return;
        }

        isAnalyzing = true;
        final int attempt = ++analysisAttempt;

        progressBar.setVisibility(View.VISIBLE);
        feedbackContainer.setVisibility(View.GONE);
        btnRetry.setVisibility(View.GONE);
        tvStatus.setText("Analyzing your Java solution...");

        timeoutHandler.postDelayed(() -> {
            if (isAnalyzing && attempt == analysisAttempt
                    && !isFinishing() && !isDestroyed()) {
                showError("Request timed out. Check your internet and retry.");
            }
        }, 30000L);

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
                                if (isFinishing() || isDestroyed()
                                        || !isAnalyzing
                                        || attempt != analysisAttempt) return;

                                timeoutHandler.removeCallbacksAndMessages(null);
                                displayFeedback(result);
                                saveToHistory(result);
                            });
                        }

                        @Override
                        public void onError(String message) {
                            runOnUiThread(() -> {
                                if (isFinishing() || isDestroyed()
                                        || !isAnalyzing
                                        || attempt != analysisAttempt) return;

                                timeoutHandler.removeCallbacksAndMessages(null);
                                showError(message);
                            });
                        }
                    });
        } catch (Exception exception) {
            timeoutHandler.removeCallbacksAndMessages(null);
            showError("AI service is unavailable. Please retry.");
        }
    }

    @Override
    protected void onDestroy() {
        timeoutHandler.removeCallbacksAndMessages(null);
        analysisAttempt++;
        super.onDestroy();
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
    /** Member 5: saves the submission and AI feedback to Submission History. */
    private void saveToHistory(EvaluationResult result) {
        if (result == null) {
            return;
        }

        // The question extra is "title + description", so the first line is the title
        String title = question;
        if (title != null && title.contains("\n")) {
            title = title.substring(0, title.indexOf("\n"));
        }

        SubmissionRecord record = new SubmissionRecord(null, title, null, sourceCode);
        record.setLogicFeedback(result.getLogic());
        record.setComplexityFeedback("Time: " + result.getTimeComplexity()
                + "\nSpace: " + result.getSpaceComplexity());
        record.setEdgeCaseFeedback(result.getEdgeCases());
        record.setReadabilityFeedback(result.getReadability());
        record.setSuggestions(result.getRecommendations());

        FirebaseRepository.getInstance().saveSubmission(record,
                new FirebaseRepository.ResultCallback<String>() {
                    @Override
                    public void onSuccess(String id) { }

                    @Override
                    public void onFailure(String error) {
                        // Feedback is still shown even if saving fails, so no crash
                    }
                });
    }
}
