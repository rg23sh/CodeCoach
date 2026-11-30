
package com.codecoach.app.questions;

import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

public class QuestionRepository {

    public interface QuestionsCallback {
        void onSuccess(List<Question> questions);
        void onError(String message);
    }

    private final FirebaseFirestore db;

    public QuestionRepository() {
        db = FirebaseFirestore.getInstance();
    }

    public void getQuestions(QuestionsCallback callback) {

        db.collection("questions")
                .get()
                .addOnSuccessListener(querySnapshot -> {

                    List<Question> questions = new ArrayList<>();

                    for (com.google.firebase.firestore.DocumentSnapshot document
                            : querySnapshot.getDocuments()) {

                        Question question = document.toObject(Question.class);

                        if (question != null) {
                            if (question.getId() == null ||
                                    question.getId().isEmpty()) {
                                question = new Question(
                                        document.getId(),
                                        question.getTitle(),
                                        question.getDifficulty(),
                                        question.getCategory(),
                                        question.getDescription(),
                                        question.getExampleInput(),
                                        question.getExampleOutput(),
                                        question.getExplanation(),
                                        question.getStarterCode()
                                );
                            }

                            questions.add(question);
                        }
                    }

                    if (questions.isEmpty()) {
                        callback.onSuccess(getSampleQuestions());
                    } else {
                        callback.onSuccess(questions);
                    }
                })
                .addOnFailureListener(error -> {
                    callback.onSuccess(getSampleQuestions());
                });
    }

    public Question getQuestionById(String id) {

        for (Question question : getSampleQuestions()) {
            if (question.getId().equals(id)) {
                return question;
            }
        }

        return null;
    }

    public List<Question> getSampleQuestions() {

        List<Question> questions = new ArrayList<>();

        questions.add(new Question(
                "two-sum",
                "Two Sum",
                "Easy",
                "Arrays",
                "Given an array of integers nums and an integer target, return the indices of the two numbers that add up to the target. You may assume that each input has exactly one solution.",
                "[2, 7, 11, 15], target = 9",
                "[0, 1]",
                "The numbers at indices 0 and 1 are 2 and 7. Their sum is 9.",
                "class Solution {\n" +
                        "    public int[] twoSum(int[] nums, int target) {\n" +
                        "        // Write your solution here\n" +
                        "        return new int[]{};\n" +
                        "    }\n" +
                        "}"
        ));

        questions.add(new Question(
                "reverse-string",
                "Reverse a String",
                "Easy",
                "Strings",
                "Write a method that reverses a given string and returns the reversed result.",
                "\"hello\"",
                "\"olleh\"",
                "The characters are returned in reverse order.",
                "class Solution {\n" +
                        "    public String reverseString(String input) {\n" +
                        "        // Write your solution here\n" +
                        "        return \"\";\n" +
                        "    }\n" +
                        "}"
        ));

        questions.add(new Question(
                "palindrome",
                "Valid Palindrome",
                "Easy",
                "Strings",
                "Determine whether a given string is a palindrome. Ignore spaces and differences between uppercase and lowercase letters.",
                "\"Race car\"",
                "true",
                "After ignoring spaces and case, Racecar reads the same forwards and backwards.",
                "class Solution {\n" +
                        "    public boolean isPalindrome(String input) {\n" +
                        "        // Write your solution here\n" +
                        "        return false;\n" +
                        "    }\n" +
                        "}"
        ));

        questions.add(new Question(
                "binary-search",
                "Binary Search",
                "Medium",
                "Searching",
                "Given a sorted array of integers and a target value, return the index of the target. Return -1 if the target does not exist.",
                "nums = [1, 3, 5, 7, 9], target = 5",
                "2",
                "The target value 5 is located at index 2.",
                "class Solution {\n" +
                        "    public int search(int[] nums, int target) {\n" +
                        "        // Write your solution here\n" +
                        "        return -1;\n" +
                        "    }\n" +
                        "}"
        ));

        questions.add(new Question(
                "maximum-subarray",
                "Maximum Subarray",
                "Hard",
                "Dynamic Programming",
                "Find the contiguous subarray within an integer array that has the largest sum. Return the largest sum.",
                "nums = [-2,1,-3,4,-1,2,1,-5,4]",
                "6",
                "The subarray [4,-1,2,1] has the largest sum, which is 6.",
                "class Solution {\n" +
                        "    public int maxSubArray(int[] nums) {\n" +
                        "        // Write your solution here\n" +
                        "        return 0;\n" +
                        "    }\n" +
                        "}"
        ));

        return questions;
    }
}
