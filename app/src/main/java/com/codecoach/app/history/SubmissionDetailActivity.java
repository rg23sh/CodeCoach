package com.codecoach.app.history;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.codecoach.app.R;
import com.codecoach.app.data.SubmissionRecord;
import com.codecoach.app.data.FirebaseRepository;

/**
 * Member 5 - shows one past submission: the code and the AI feedback it got.
 * Start it with EXTRA_SUBMISSION_ID.
 */
public class SubmissionDetailActivity extends AppCompatActivity {

    public static final String EXTRA_SUBMISSION_ID = "submission_id";

    private FirebaseRepository repository;
    private String submissionId;

    private ProgressBar progressBar;
    private View content;
    private TextView title, difficulty, date, code;
    private TextView logic, complexity, edgeCases, readability, suggestions;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_submission_detail);

        repository = FirebaseRepository.getInstance();
        submissionId = getIntent().getStringExtra(EXTRA_SUBMISSION_ID);

        progressBar = findViewById(R.id.progressDetail);
        content = findViewById(R.id.layoutDetailContent);
        title = findViewById(R.id.textDetailTitle);
        difficulty = findViewById(R.id.textDetailDifficulty);
        date = findViewById(R.id.textDetailDate);
        code = findViewById(R.id.textDetailCode);
        logic = findViewById(R.id.textLogic);
        complexity = findViewById(R.id.textComplexity);
        edgeCases = findViewById(R.id.textEdgeCases);
        readability = findViewById(R.id.textReadability);
        suggestions = findViewById(R.id.textSuggestions);

        findViewById(R.id.buttonDetailBack).setOnClickListener(v -> finish());
        Button deleteButton = findViewById(R.id.buttonDelete);
        deleteButton.setOnClickListener(v -> confirmDelete());

        if (submissionId == null) {
            Toast.makeText(this, "Submission not found.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        loadSubmission();
    }

    private void loadSubmission() {
        progressBar.setVisibility(View.VISIBLE);
        content.setVisibility(View.GONE);

        repository.getSubmission(submissionId, new FirebaseRepository.ResultCallback<SubmissionRecord>() {
            @Override
            public void onSuccess(SubmissionRecord s) {
                if (isFinishing() || isDestroyed()) return;
                progressBar.setVisibility(View.GONE);
                content.setVisibility(View.VISIBLE);
                show(s);
            }

            @Override
            public void onFailure(String errorMessage) {
                if (isFinishing() || isDestroyed()) return;
                Toast.makeText(SubmissionDetailActivity.this, errorMessage, Toast.LENGTH_LONG).show();
                finish();
            }
        });
    }

    private void show(SubmissionRecord s) {
        String noFeedback = "No feedback available.";
        title.setText(SubmissionAdapter.textOr(s.getQuestionTitle(), "Untitled question"));
        String diff = SubmissionAdapter.textOr(s.getDifficulty(), "-");
        difficulty.setText(diff);
        difficulty.setTextColor(SubmissionAdapter.difficultyColor(diff));
        date.setText(SubmissionAdapter.formatDate(s.getSubmittedAt()));
        code.setText(SubmissionAdapter.textOr(s.getSourceCode(), "(no code)"));
        logic.setText(SubmissionAdapter.textOr(s.getLogicFeedback(), noFeedback));
        complexity.setText(SubmissionAdapter.textOr(s.getComplexityFeedback(), noFeedback));
        edgeCases.setText(SubmissionAdapter.textOr(s.getEdgeCaseFeedback(), noFeedback));
        readability.setText(SubmissionAdapter.textOr(s.getReadabilityFeedback(), noFeedback));
        suggestions.setText(SubmissionAdapter.textOr(s.getSuggestions(), noFeedback));
    }

    private void confirmDelete() {
        new AlertDialog.Builder(this)
                .setTitle("Delete submission")
                .setMessage("Are you sure you want to delete this submission?")
                .setPositiveButton("Delete", (dialog, which) -> deleteSubmission())
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void deleteSubmission() {
        repository.deleteSubmission(submissionId, new FirebaseRepository.ResultCallback<Void>() {
            @Override
            public void onSuccess(Void result) {
                if (isFinishing() || isDestroyed()) return;
                Toast.makeText(SubmissionDetailActivity.this, "Submission deleted.", Toast.LENGTH_SHORT).show();
                finish();
            }

            @Override
            public void onFailure(String errorMessage) {
                if (isFinishing() || isDestroyed()) return;
                Toast.makeText(SubmissionDetailActivity.this, errorMessage, Toast.LENGTH_LONG).show();
            }
        });
    }
}