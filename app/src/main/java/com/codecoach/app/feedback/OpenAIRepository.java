
package com.codecoach.app.feedback;

import com.google.firebase.functions.FirebaseFunctions;
import com.google.firebase.functions.FirebaseFunctionsException;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

public class OpenAIRepository {

    private final FirebaseFunctions functions;

    public OpenAIRepository() {
        functions = FirebaseFunctions.getInstance("us-central1");
    }

    public interface EvaluationCallback {

        void onSuccess(EvaluationResult result);

        void onError(String message);
    }

    public void analyzeCode(
            String question,
            String sourceCode,
            EvaluationCallback callback) {

        if (question == null || question.trim().isEmpty()) {
            callback.onError("A coding question is required.");
            return;
        }

        if (sourceCode == null || sourceCode.trim().isEmpty()) {
            callback.onError("Please enter your Java solution.");
            return;
        }

        if (question.length() > 10000) {
            callback.onError("The question is too long.");
            return;
        }

        if (sourceCode.length() > 20000) {
            callback.onError("The submitted code is too long.");
            return;
        }

        Map<String, Object> request = new HashMap<>();

        request.put("question", question);
        request.put("sourceCode", sourceCode);

        functions
                .getHttpsCallable("analyzeCode")
                .withTimeout(125, TimeUnit.SECONDS)
                .call(request)
                .addOnSuccessListener(response -> {

                    EvaluationResult evaluation;

                    try {

                        Object responseData = response.getData();

                        if (!(responseData instanceof Map)) {
                            throw new IllegalArgumentException(
                                    "Invalid server response."
                            );
                        }

                        Map<?, ?> responseMap =
                                (Map<?, ?>) responseData;

                        if (!Boolean.TRUE.equals(
                                responseMap.get("success"))) {

                            throw new IllegalArgumentException(
                                    "Evaluation was unsuccessful."
                            );
                        }

                        Object feedback =
                                responseMap.get("feedback");

                        if (!(feedback instanceof Map)) {
                            throw new IllegalArgumentException(
                                    "Feedback is missing."
                            );
                        }

                        evaluation =
                                EvaluationResult.fromMap(
                                        (Map<?, ?>) feedback
                                );

                    } catch (Exception exception) {

                        callback.onError(
                                "Unable to process AI feedback."
                        );
                        return;
                    }

                    callback.onSuccess(evaluation);
                })
                .addOnFailureListener(exception -> {

                    callback.onError(
                            getErrorMessage(exception)
                    );
                });
    }

    private String getErrorMessage(Exception exception) {

        if (exception instanceof FirebaseFunctionsException) {

            FirebaseFunctionsException error =
                    (FirebaseFunctionsException) exception;

            switch (error.getCode()) {

                case UNAUTHENTICATED:
                    return "Please log in before submitting code.";

                case INVALID_ARGUMENT:
                    return "Please check your submitted code.";

                case RESOURCE_EXHAUSTED:
                    return "AI service is busy. Please try again later.";

                case DEADLINE_EXCEEDED:
                    return "The evaluation timed out. Please try again.";

                case UNAVAILABLE:
                    return "Service unavailable. Check your connection.";

                default:
                    return "Unable to analyze code. Please try again.";
            }
        }

        return "Unable to connect to the AI service.";
    }
}
