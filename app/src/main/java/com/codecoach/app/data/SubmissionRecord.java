package com.codecoach.app.data;

import com.google.firebase.firestore.DocumentId;
import com.google.firebase.firestore.ServerTimestamp;

import java.util.Date;

/**
 * One code submission and the AI feedback it got.
 *
 * Stored in Firestore at: users/{userId}/submissions/{submissionId}
 *
 * Firestore needs:
 *  - a public no-argument constructor
 *  - a public getter and setter for every field
 */
public class SubmissionRecord {

    // Filled in automatically by Firestore with the document ID when reading
    @DocumentId
    private String id;

    private String userId;

    // Question info (copied from the Question so history still works if questions change)
    private String questionId;
    private String questionTitle;
    private String difficulty;      // "Easy", "Medium" or "Hard"

    // The user's code
    private String language = "Java";
    private String sourceCode;

    // AI feedback (filled in from Member 4's OpenAI result)
    private String logicFeedback;
    private String complexityFeedback;   // time and space complexity
    private String edgeCaseFeedback;
    private String readabilityFeedback;
    private String suggestions;

    // Set by the Firestore server when the submission is saved
    @ServerTimestamp
    private Date submittedAt;

    /** Required by Firestore. */
    public SubmissionRecord() {
    }

    public SubmissionRecord(String questionId, String questionTitle, String difficulty, String sourceCode) {
        this.questionId = questionId;
        this.questionTitle = questionTitle;
        this.difficulty = difficulty;
        this.sourceCode = sourceCode;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getQuestionId() { return questionId; }
    public void setQuestionId(String questionId) { this.questionId = questionId; }

    public String getQuestionTitle() { return questionTitle; }
    public void setQuestionTitle(String questionTitle) { this.questionTitle = questionTitle; }

    public String getDifficulty() { return difficulty; }
    public void setDifficulty(String difficulty) { this.difficulty = difficulty; }

    public String getLanguage() { return language; }
    public void setLanguage(String language) { this.language = language; }

    public String getSourceCode() { return sourceCode; }
    public void setSourceCode(String sourceCode) { this.sourceCode = sourceCode; }

    public String getLogicFeedback() { return logicFeedback; }
    public void setLogicFeedback(String logicFeedback) { this.logicFeedback = logicFeedback; }

    public String getComplexityFeedback() { return complexityFeedback; }
    public void setComplexityFeedback(String complexityFeedback) { this.complexityFeedback = complexityFeedback; }

    public String getEdgeCaseFeedback() { return edgeCaseFeedback; }
    public void setEdgeCaseFeedback(String edgeCaseFeedback) { this.edgeCaseFeedback = edgeCaseFeedback; }

    public String getReadabilityFeedback() { return readabilityFeedback; }
    public void setReadabilityFeedback(String readabilityFeedback) { this.readabilityFeedback = readabilityFeedback; }

    public String getSuggestions() { return suggestions; }
    public void setSuggestions(String suggestions) { this.suggestions = suggestions; }

    public Date getSubmittedAt() { return submittedAt; }
    public void setSubmittedAt(Date submittedAt) { this.submittedAt = submittedAt; }
}