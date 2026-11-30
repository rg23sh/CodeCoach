
package com.codecoach.app.questions;

public class Question {

    private String id;
    private String title;
    private String difficulty;
    private String category;
    private String description;
    private String exampleInput;
    private String exampleOutput;
    private String explanation;
    private String starterCode;

    public Question() {
        // Empty constructor for Firebase Firestore
    }

    public Question(String id, String title, String difficulty,
                    String category, String description,
                    String exampleInput, String exampleOutput,
                    String explanation, String starterCode) {

        this.id = id;
        this.title = title;
        this.difficulty = difficulty;
        this.category = category;
        this.description = description;
        this.exampleInput = exampleInput;
        this.exampleOutput = exampleOutput;
        this.explanation = explanation;
        this.starterCode = starterCode;
    }

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDifficulty() {
        return difficulty;
    }

    public String getCategory() {
        return category;
    }

    public String getDescription() {
        return description;
    }

    public String getExampleInput() {
        return exampleInput;
    }

    public String getExampleOutput() {
        return exampleOutput;
    }

    public String getExplanation() {
        return explanation;
    }

    public String getStarterCode() {
        return starterCode;
    }
    public void setId(String id) { this.id = id; }
    public void setTitle(String title) { this.title = title; }
    public void setDifficulty(String difficulty) { this.difficulty = difficulty; }
    public void setCategory(String category) { this.category = category; }
    public void setDescription(String description) { this.description = description; }
    public void setExampleInput(String exampleInput) { this.exampleInput = exampleInput; }
    public void setExampleOutput(String exampleOutput) { this.exampleOutput = exampleOutput; }
    public void setExplanation(String explanation) { this.explanation = explanation; }
    public void setStarterCode(String starterCode) { this.starterCode = starterCode; }
}
