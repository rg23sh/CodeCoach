package com.codecoach.app.questions;

import android.widget.TextView;

import androidx.core.content.ContextCompat;

import com.codecoach.app.R;

import java.util.Locale;

/** Small helper that turns a TextView into a coloured difficulty tag. */
public class DifficultyHelper {

    public static void applyChip(TextView view, String difficulty) {
        String text = (difficulty == null) ? "" : difficulty.trim();
        view.setText(text);

        // Pick the background and text colour from the difficulty
        int background;
        int textColor;

        switch (text.toLowerCase(Locale.ROOT)) {
            case "easy":
                background = R.drawable.bg_chip_easy;
                textColor = R.color.easy_text;
                break;
            case "medium":
                background = R.drawable.bg_chip_medium;
                textColor = R.color.medium_text;
                break;
            case "hard":
                background = R.drawable.bg_chip_hard;
                textColor = R.color.hard_text;
                break;
            default:
                background = R.drawable.bg_chip_category;
                textColor = R.color.text_gray;
                break;
        }

        view.setBackgroundResource(background);
        view.setTextColor(ContextCompat.getColor(view.getContext(), textColor));
    }
}
