package com.codecoach.app.history;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.codecoach.app.R;
import com.codecoach.app.data.SubmissionRecord;
import com.codecoach.app.questions.DifficultyHelper;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/** Shows each submission as one row in the history list. */
public class SubmissionAdapter extends RecyclerView.Adapter<SubmissionAdapter.ViewHolder> {

    public interface OnSubmissionClickListener {
        void onSubmissionClick(SubmissionRecord submission);
    }

    private final List<SubmissionRecord> submissions = new ArrayList<>();
    private final OnSubmissionClickListener listener;

    public SubmissionAdapter(OnSubmissionClickListener listener) {
        this.listener = listener;
    }

    public void setSubmissions(List<SubmissionRecord> newList) {
        submissions.clear();
        if (newList != null) {
            submissions.addAll(newList);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_submission, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        SubmissionRecord s = submissions.get(position);

        holder.title.setText(textOr(s.getQuestionTitle(), "Untitled question"));
        holder.language.setText(textOr(s.getLanguage(), "Java"));
        holder.date.setText(formatDate(s.getSubmittedAt()));

        String difficulty = textOr(s.getDifficulty(), "-");
        // Shows the difficulty as a coloured tag (green / orange / red)
        DifficultyHelper.applyChip(holder.difficulty, difficulty);

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onSubmissionClick(s);
            }
        });
    }

    @Override
    public int getItemCount() {
        return submissions.size();
    }

    static String formatDate(Date date) {
        if (date == null) {
            return "Just now";   // server time not written yet
        }
        return new SimpleDateFormat("MMM d, yyyy  h:mm a", Locale.getDefault()).format(date);
    }

    static int difficultyColor(String difficulty) {
        if (difficulty == null) {
            return Color.GRAY;
        }
        switch (difficulty.trim().toLowerCase(Locale.ROOT)) {
            case "easy":
                return Color.parseColor("#2E7D32");
            case "medium":
                return Color.parseColor("#EF6C00");
            case "hard":
                return Color.parseColor("#C62828");
            default:
                return Color.GRAY;
        }
    }

    static String textOr(String value, String fallback) {
        return (value == null || value.trim().isEmpty()) ? fallback : value;
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final TextView title;
        final TextView difficulty;
        final TextView language;
        final TextView date;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.textQuestionTitle);
            difficulty = itemView.findViewById(R.id.textDifficulty);
            language = itemView.findViewById(R.id.textLanguage);
            date = itemView.findViewById(R.id.textDate);
        }
    }
}