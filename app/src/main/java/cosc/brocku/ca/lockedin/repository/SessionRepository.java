package cosc.brocku.ca.lockedin.repository;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

import cosc.brocku.ca.lockedin.data.model.StudySession;

public class SessionRepository {

    public interface SessionListCallback {
        void onResult(List<StudySession> sessions);
    }

    public interface ErrorCallback {
        void onError(String message);
    }

    public interface SimpleCallback {
        void onComplete(boolean success);
    }

    private final FirebaseFirestore db = FirebaseFirestore.getInstance();
    private final FirebaseAuth auth = FirebaseAuth.getInstance();

    private com.google.firebase.firestore.CollectionReference sessionCollection() {
        String uid = auth.getCurrentUser() != null ? auth.getCurrentUser().getUid() : "";
        return db.collection("users").document(uid).collection("sessions");
    }

    public void addSession(int minutes, SimpleCallback callback) {
        sessionCollection().add(new StudySession(minutes))
                .addOnSuccessListener(documentReference -> callback.onComplete(true))
                .addOnFailureListener(e -> callback.onComplete(false));
    }

    public void getSessions(SessionListCallback callback, ErrorCallback errorCallback) {
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        long startOfDay = cal.getTimeInMillis();

        sessionCollection()
                .whereGreaterThanOrEqualTo("completedAt", startOfDay)
                .orderBy("completedAt", Query.Direction.ASCENDING)
                .get()
                .addOnSuccessListener(result -> {
                    List<StudySession> sessions = new ArrayList<>();
                    for (DocumentSnapshot doc : result.getDocuments()) {
                        StudySession session = doc.toObject(StudySession.class);
                        if (session != null) {
                            session.setId(doc.getId());
                            sessions.add(session);
                        }
                    }
                    callback.onResult(sessions);
                })
                .addOnFailureListener(e -> errorCallback.onError(e.getMessage() != null ? e.getMessage() : "unknown error"));
    }
}
