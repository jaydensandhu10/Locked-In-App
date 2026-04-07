package cosc.brocku.ca.lockedin.data.model;

public class Task {
    private String id;
    private String title;
    private boolean completed;
    private long createdAt;

    public Task() {
        id = "";
        title = "";
        completed = false;
        createdAt = System.currentTimeMillis();
    }

    public Task(String title) {
        id = "";
        this.title = title;
        completed = false;
        createdAt = System.currentTimeMillis();
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public boolean isCompleted() { return completed; }
    public void setCompleted(boolean completed) { this.completed = completed; }
    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }
}
