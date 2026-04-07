package cosc.brocku.ca.lockedin.repository;

import androidx.annotation.NonNull;

import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.UserProfileChangeRequest;

public class AuthRepository {
    private final FirebaseAuth auth = FirebaseAuth.getInstance();

    public interface AuthCallback {
        void onResult(boolean success, String errorMessage);
    }

    public interface LinkCallback {
        void onResult(boolean success, String errorMessage, boolean isCollision);
    }

    public FirebaseUser currentUser() {
        return auth.getCurrentUser();
    }

    public void signInAnonymously(AuthCallback callback) {
        auth.signInAnonymously()
                .addOnSuccessListener(authResult -> callback.onResult(true, null))
                .addOnFailureListener(e -> callback.onResult(false, e.getMessage()));
    }

    public boolean isAnonymousUser() {
        FirebaseUser user = auth.getCurrentUser();
        return user != null && user.isAnonymous();
    }

    public void updateDisplayName(String name, AuthCallback callback) {
        FirebaseUser user = auth.getCurrentUser();
        if (user == null) {
            callback.onResult(false, "User not logged in");
            return;
        }

        UserProfileChangeRequest profileUpdates = new UserProfileChangeRequest.Builder()
                .setDisplayName(name)
                .build();

        user.updateProfile(profileUpdates)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        callback.onResult(true, null);
                    } else {
                        callback.onResult(false, task.getException() != null ? task.getException().getMessage() : "Update failed");
                    }
                });
    }

    public void linkGoogleCredential(@NonNull AuthCredential credential, @NonNull LinkCallback callback) {
        FirebaseUser user = auth.getCurrentUser();

        if (user == null) {
            callback.onResult(false, "no signed in user", false);
            return;
        }

        user.linkWithCredential(credential)
                .addOnSuccessListener(authResult -> callback.onResult(true, null, false))
                .addOnFailureListener(e -> {
                    boolean isCollision = e instanceof FirebaseAuthUserCollisionException;
                    callback.onResult(false, e.getMessage(), isCollision);
                });
    }

    public void signInWithCredential(@NonNull AuthCredential credential, @NonNull AuthCallback callback) {
        auth.signInWithCredential(credential)
                .addOnSuccessListener(authResult -> callback.onResult(true, null))
                .addOnFailureListener(e -> callback.onResult(false, e.getMessage()));
    }

    public void signOut() {
        auth.signOut();
    }
}