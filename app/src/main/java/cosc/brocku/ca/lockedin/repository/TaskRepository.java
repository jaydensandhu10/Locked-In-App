package cosc.brocku.ca.lockedin.repository;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.QuerySnapshot;
import com.google.firebase.firestore.WriteBatch;

import java.util.ArrayList;
import java.util.List;

import cosc.brocku.ca.lockedin.data.model.Task;

public class TaskRepository {

    public interface TaskListCallback {
        void onTasksChanged(List<Task> tasks);
    }

    public interface ErrorCallback {
        void onError(String message);
    }

    public interface SimpleCallback {
        void onComplete(boolean success);
    }

    private final FirebaseFirestore db = FirebaseFirestore.getInstance();
    private final FirebaseAuth auth = FirebaseAuth.getInstance();

    private com.google.firebase.firestore.CollectionReference taskCollection() {
        String uid = auth.getCurrentUser() != null ? auth.getCurrentUser().getUid() : "";
        return db.collection("users").document(uid).collection("tasks");
    }

    public ListenerRegistration listenToTasks(TaskListCallback taskCallback, ErrorCallback errorCallback) {
        return taskCollection().orderBy("createdAt")
                .addSnapshotListener((QuerySnapshot value, com.google.firebase.firestore.FirebaseFirestoreException error) -> {
                    if (error != null) {
                        errorCallback.onError(error.getMessage() != null ? error.getMessage() : "unknown error");
                        return;
                    }

                    List<Task> tasks = new ArrayList<>();
                    if (value != null) {
                        for (DocumentSnapshot doc : value.getDocuments()) {
                            Task task = doc.toObject(Task.class);
                            if (task != null) {
                                task.setId(doc.getId());
                                tasks.add(task);
                            }
                        }
                    }
                    taskCallback.onTasksChanged(tasks);
                });
    }

    public void addTask(String title, SimpleCallback callback) {
        taskCollection().add(new Task(title))
                .addOnSuccessListener(documentReference -> callback.onComplete(true))
                .addOnFailureListener(e -> callback.onComplete(false));
    }

    public void updateTask(Task task, SimpleCallback callback) {
        taskCollection().document(task.getId()).set(task)
                .addOnSuccessListener(unused -> callback.onComplete(true))
                .addOnFailureListener(e -> callback.onComplete(false));
    }

    public void deleteTask(String taskId, SimpleCallback callback) {
        taskCollection().document(taskId).delete()
                .addOnSuccessListener(unused -> callback.onComplete(true))
                .addOnFailureListener(e -> callback.onComplete(false));
    }

    public void deleteCompletedTasks(SimpleCallback callback) {
        taskCollection().whereEqualTo("completed", true).get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    WriteBatch batch = db.batch();
                    for (DocumentSnapshot doc : queryDocumentSnapshots) {
                        batch.delete(doc.getReference());
                    }
                    batch.commit()
                            .addOnSuccessListener(unused -> callback.onComplete(true))
                            .addOnFailureListener(e -> callback.onComplete(false));
                })
                .addOnFailureListener(e -> callback.onComplete(false));
    }

    public void deleteAllTasks(SimpleCallback callback) {
        taskCollection().get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    WriteBatch batch = db.batch();
                    for (DocumentSnapshot doc : queryDocumentSnapshots) {
                        batch.delete(doc.getReference());
                    }
                    batch.commit()
                            .addOnSuccessListener(unused -> callback.onComplete(true))
                            .addOnFailureListener(e -> callback.onComplete(false));
                })
                .addOnFailureListener(e -> callback.onComplete(false));
    }
}
