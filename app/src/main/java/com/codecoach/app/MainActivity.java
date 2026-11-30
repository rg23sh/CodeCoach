package com.codecoach.app;

import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.codecoach.app.history.SubmissionHistoryActivity;
import com.codecoach.app.navigation.AppNavigator;
import com.codecoach.app.questions.QuestionListActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class MainActivity extends AppCompatActivity implements View.OnClickListener {

    private FirebaseAuth auth;
    private TextView welcomeText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        auth = FirebaseAuth.getInstance();

        welcomeText = findViewById(R.id.dashboard_welcome);
        Button questionsButton = findViewById(R.id.dashboard_questions);
        Button historyButton = findViewById(R.id.dashboard_history);

        questionsButton.setOnClickListener(this);
        historyButton.setOnClickListener(this);
    }

    @Override
    protected void onStart() {
        super.onStart();
        FirebaseUser user = auth.getCurrentUser();
        if (user == null) {
            AppNavigator.goToLogin(this);
            return;
        }
        welcomeText.setText(getString(R.string.dashboard_welcome) + " " + user.getEmail());
    }

    @Override
    public void onClick(View v) {
        if (v.getId() == R.id.dashboard_questions) {
            AppNavigator.open(this, QuestionListActivity.class);
        } else if (v.getId() == R.id.dashboard_history) {
            AppNavigator.open(this, SubmissionHistoryActivity.class);
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.menu_questions) {
            AppNavigator.open(this, QuestionListActivity.class);
            return true;
        } else if (item.getItemId() == R.id.menu_history) {
            AppNavigator.open(this, SubmissionHistoryActivity.class);
            return true;
        } else if (item.getItemId() == R.id.menu_logout) {
            auth.signOut();
            AppNavigator.goToLogin(this);
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}