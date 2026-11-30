package com.codecoach.app.data;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Member 5 - Firebase and Submission History.
 *
 * The ONE place in the app that talks to Firebase Authentication and Firestore.
 * Other members call these methods instead of using Firebase directly.
 *
 * Firestore layout:
 *   users/{uid}                      -> name, email, createdAt
 *   users/{uid}/submissions/{id}     -> SubmissionRecord objects
 *
 * Every method is asynchronous: the result comes back through a ResultCallback
 * on the main thread, so it is safe to update the UI inside the callback.
 */
public class FirebaseRepository {

    public static final String USERS = "users";
    public static final String SUBMISSIONS = "submissions";

    /** Callback used by every async method in this class. */
    public interface ResultCallback<T> {
        void onSuccess(T result);
        void onFailure(String errorMessage);
    }

    private static FirebaseRepository instance;

    private final FirebaseAuth auth;
    private final FirebaseFirestore db;

    private FirebaseRepository() {
        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
    }

    public static synchronized FirebaseRepository getInstance() {
        if (instance == null) {
            instance = new FirebaseRepository();
        }
        return instance;
    }

    // ------------------------------------------------------------------
    // Authentication (used by Member 1's Login / Register screens)
    // ------------------------------------------------------------------

    public boolean isLoggedIn() {
        return auth.getCurrentUser() != null;
    }

    @Nullable
    public FirebaseUser getCurrentUser() {
        return auth.getCurrentUser();
    }

    @Nullable
    public String getCurrentUserId() {
        FirebaseUser user = auth.getCurrentUser();
        return user == null ? null : user.getUid();
    }

    /** Creates the account, then saves a profile document in users/{uid}. */
    public void register(String name, String email, String password,
                         @NonNull ResultCallback<FirebaseUser> callback) {
        if (isBlank(email) || isBlank(password)) {
            callback.onFailure("Email and password are required.");
            return;
        }
        auth.createUserWithEmailAndPassword(email.trim(), password)
                .addOnSuccessListener(result -> {
                    FirebaseUser user = result.getUser();
                    if (user == null) {
                        callback.onFailure("Registration failed. Please try again.");
                        return;
                    }
                    Map<String, Object> profile = new HashMap<>();
                    profile.put("name", name == null ? "" : name.trim());
                    profile.put("email", user.getEmail());
                    profile.put("createdAt", FieldValue.serverTimestamp());

                    // The account already exists at this point, so report success
                    // even if the profile write has a problem.
                    db.collection(USERS).document(user.getUid()).set(profile)
                            .addOnCompleteListener(task -> callback.onSuccess(user));
                })
                .addOnFailureListener(e -> callback.onFailure(message(e)));
    }

    public void login(String email, String password,
                      @NonNull ResultCallback<FirebaseUser> callback) {
        if (isBlank(email) || isBlank(password)) {
            callback.onFailure("Email and password are required.");
            return;
        }
        auth.signInWithEmailAndPassword(email.trim(), password)
                .addOnSuccessListener(result -> callback.onSuccess(result.getUser()))
                .addOnFailureListener(e -> callback.onFailure(message(e)));
    }

    public void sendPasswordReset(String email, @NonNull ResultCallback<Void> callback) {
        if (isBlank(email)) {
            callback.onFailure("Please enter your email.");
            return;
        }
        auth.sendPasswordResetEmail(email.trim())
                .addOnSuccessListener(unused -> callback.onSuccess(null))
                .addOnFailureListener(e -> callback.onFailure(message(e)));
    }

    public void logout() {
        auth.signOut();
    }

    // ------------------------------------------------------------------
    // Submissions (save: Member 3/4 call this after feedback comes back,
    //              read: Submission History screen and Member 1's dashboard)
    // ------------------------------------------------------------------

    /** Saves a submission for the logged-in user. Returns the new submission ID. */
    public void saveSubmission(@NonNull SubmissionRecord submission,
                               @NonNull ResultCallback<String> callback) {
        CollectionReference ref = submissionsRef();
        if (ref == null) {
            callback.onFailure("You must be logged in to save a submission.");
            return;
        }
        DocumentReference doc = ref.document();   // new auto-generated ID
        submission.setUserId(getCurrentUserId());
        doc.set(submission)
                .addOnSuccessListener(unused -> {
                    submission.setId(doc.getId());
                    callback.onSuccess(doc.getId());
                })
                .addOnFailureListener(e -> callback.onFailure(message(e)));
    }

    /** All submissions of the logged-in user, newest first. */
    public void getSubmissionHistory(@NonNull ResultCallback<List<SubmissionRecord>> callback) {
        CollectionReference ref = submissionsRef();
        if (ref == null) {
            callback.onFailure("You must be logged in to view your history.");
            return;
        }
        ref.orderBy("submittedAt", Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(snapshot -> {
                    List<SubmissionRecord> list = new ArrayList<>();
                    for (DocumentSnapshot doc : snapshot.getDocuments()) {
                        SubmissionRecord s = doc.toObject(SubmissionRecord.class);
                        if (s != null) {
                            list.add(s);
                        }
                    }
                    callback.onSuccess(list);
                })
                .addOnFailureListener(e -> callback.onFailure(message(e)));
    }

    /** One submission by its ID. */
    public void getSubmission(String submissionId, @NonNull ResultCallback<SubmissionRecord> callback) {
        CollectionReference ref = submissionsRef();
        if (ref == null) {
            callback.onFailure("You must be logged in.");
            return;
        }
        if (isBlank(submissionId)) {
            callback.onFailure("Submission not found.");
            return;
        }
        ref.document(submissionId).get()
                .addOnSuccessListener(doc -> {
                    SubmissionRecord s = doc.exists() ? doc.toObject(SubmissionRecord.class) : null;
                    if (s == null) {
                        callback.onFailure("Submission not found.");
                    } else {
                        callback.onSuccess(s);
                    }
                })
                .addOnFailureListener(e -> callback.onFailure(message(e)));
    }

    public void deleteSubmission(String submissionId, @NonNull ResultCallback<Void> callback) {
        CollectionReference ref = submissionsRef();
        if (ref == null) {
            callback.onFailure("You must be logged in.");
            return;
        }
        if (isBlank(submissionId)) {
            callback.onFailure("Submission not found.");
            return;
        }
        ref.document(submissionId).delete()
                .addOnSuccessListener(unused -> callback.onSuccess(null))
                .addOnFailureListener(e -> callback.onFailure(message(e)));
    }

    /** Number of submissions the user has made (for the home dashboard). */
    public void getSubmissionCount(@NonNull ResultCallback<Integer> callback) {
        CollectionReference ref = submissionsRef();
        if (ref == null) {
            callback.onFailure("You must be logged in.");
            return;
        }
        ref.get()
                .addOnSuccessListener(snapshot -> callback.onSuccess(snapshot.size()))
                .addOnFailureListener(e -> callback.onFailure(message(e)));
    }

    // ------------------------------------------------------------------
    // Helpers
    // ------------------------------------------------------------------

    @Nullable
    private CollectionReference submissionsRef() {
        String uid = getCurrentUserId();
        if (uid == null) {
            return null;
        }
        return db.collection(USERS).document(uid).collection(SUBMISSIONS);
    }

    private static boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }

    private static String message(Exception e) {
        if (e == null || e.getMessage() == null) {
            return "Something went wrong. Please try again.";
        }
        return e.getMessage();
    }
}
