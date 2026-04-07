package cosc.brocku.ca.lockedin.data.model;

public class StudySession {
    private String id;
    private int durationMinutes;
    private long completedAt;

    public StudySession() {
        id = "";
        durationMinutes = 0;
        completedAt = System.currentTimeMillis();
    }

    public StudySession(int durationMinutes) {
        id = "";
        this.durationMinutes = durationMinutes;
        completedAt = System.currentTimeMillis();
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public int getDurationMinutes() { return durationMinutes; }
    public void setDurationMinutes(int durationMinutes) { this.durationMinutes = durationMinutes; }
    public long getCompletedAt() { return completedAt; }
    public void setCompletedAt(long completedAt) { this.completedAt = completedAt; }
}
