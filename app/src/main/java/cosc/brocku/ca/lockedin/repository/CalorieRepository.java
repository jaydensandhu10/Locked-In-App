package cosc.brocku.ca.lockedin.repository;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.Query;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

import cosc.brocku.ca.lockedin.data.model.CalorieEntry;

public class CalorieRepository {
    private final FirebaseFirestore db = FirebaseFirestore.getInstance();
    private final FirebaseAuth auth = FirebaseAuth.getInstance();

    private CollectionReference calorieCollection() {
        String uid = auth.getUid();
        if (uid == null) return null;
        return db.collection("users").document(uid).collection("calories");
    }

    public interface CalorieListCallback {
        void onCallback(List<CalorieEntry> entries);
    }

    public interface SimpleCallback {
        void onResult(boolean success);
    }

    public void addEntry(String foodName, int calories, SimpleCallback callback) {
        CollectionReference ref = calorieCollection();
        if (ref == null) {
            callback.onResult(false);
            return;
        }

        String id = ref.document().getId();
        CalorieEntry entry = new CalorieEntry(id, foodName, calories, System.currentTimeMillis());
        ref.document(id).set(entry)
                .addOnSuccessListener(aVoid -> callback.onResult(true))
                .addOnFailureListener(e -> callback.onResult(false));
    }

    public void updateEntry(CalorieEntry entry, SimpleCallback callback) {
        CollectionReference ref = calorieCollection();
        if (ref == null) {
            callback.onResult(false);
            return;
        }
        ref.document(entry.getId()).set(entry)
                .addOnSuccessListener(aVoid -> callback.onResult(true))
                .addOnFailureListener(e -> callback.onResult(false));
    }

    public ListenerRegistration listenToTodayEntries(CalorieListCallback callback) {
        CollectionReference ref = calorieCollection();
        if (ref == null) return null;

        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        long startOfDay = cal.getTimeInMillis();

        return ref.whereGreaterThanOrEqualTo("timestamp", startOfDay)
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .addSnapshotListener((value, error) -> {
                    if (error != null || value == null) return;
                    List<CalorieEntry> entries = new ArrayList<>();
                    for (com.google.firebase.firestore.DocumentSnapshot doc : value.getDocuments()) {
                        CalorieEntry entry = doc.toObject(CalorieEntry.class);
                        if (entry != null) entries.add(entry);
                    }
                    callback.onCallback(entries);
                });
    }

    public void deleteEntry(String id, SimpleCallback callback) {
        CollectionReference ref = calorieCollection();
        if (ref == null) {
            callback.onResult(false);
            return;
        }
        ref.document(id).delete()
                .addOnSuccessListener(aVoid -> callback.onResult(true))
                .addOnFailureListener(e -> callback.onResult(false));
    }
}
