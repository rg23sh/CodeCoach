package com.codecoach.app.history;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.codecoach.app.R;
import com.codecoach.app.data.SubmissionRecord;
import com.codecoach.app.data.FirebaseRepository;

import java.util.List;

/**
 * Member 5 - Submission History screen.
 * Lists the logged-in user's past submissions (newest first).
 * Tapping one opens SubmissionDetailActivity.
 */
public class SubmissionHistoryActivity extends AppCompatActivity {

    private FirebaseRepository repository;
    private SubmissionAdapter adapter;
    private ProgressBar progressBar;
    private TextView emptyText;
    private RecyclerView recyclerView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        repository = FirebaseRepository.getInstance();

        progressBar = findViewById(R.id.progressHistory);
        emptyText = findViewById(R.id.textEmptyHistory);
        recyclerView = findViewById(R.id.recyclerHistory);
        findViewById(R.id.buttonBack).setOnClickListener(v -> finish());

        adapter = new SubmissionAdapter(this::openSubmission);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        if (!repository.isLoggedIn()) {
            Toast.makeText(this, "Please log in to see your history.", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Reload every time the screen is shown so new or deleted submissions appear
        if (repository.isLoggedIn()) {
            loadHistory();
        }
    }

    private void loadHistory() {
        progressBar.setVisibility(View.VISIBLE);
        emptyText.setVisibility(View.GONE);

        repository.getSubmissionHistory(new FirebaseRepository.ResultCallback<List<SubmissionRecord>>() {
            @Override
            public void onSuccess(List<SubmissionRecord> result) {
                if (isFinishing() || isDestroyed()) return;
                progressBar.setVisibility(View.GONE);
                adapter.setSubmissions(result);
                boolean empty = result == null || result.isEmpty();
                emptyText.setText("No submissions yet.\nSolve a question to see it here.");
                emptyText.setVisibility(empty ? View.VISIBLE : View.GONE);
                recyclerView.setVisibility(empty ? View.GONE : View.VISIBLE);
            }

            @Override
            public void onFailure(String errorMessage) {
                if (isFinishing() || isDestroyed()) return;
                progressBar.setVisibility(View.GONE);
                recyclerView.setVisibility(View.GONE);
                emptyText.setText("Could not load history.\n" + errorMessage);
                emptyText.setVisibility(View.VISIBLE);
            }
        });
    }

    private void openSubmission(SubmissionRecord submission) {
        if (submission == null || submission.getId() == null) return;
        Intent intent = new Intent(this, SubmissionDetailActivity.class);
        intent.putExtra(SubmissionDetailActivity.EXTRA_SUBMISSION_ID, submission.getId());
        startActivity(intent);
    }
}