package cosc.brocku.ca.lockedin.data.model;

public class CalorieEntry {
    private String id;
    private String foodName;
    private int calories;
    private long timestamp;

    public CalorieEntry() {}

    public CalorieEntry(String id, String foodName, int calories, long timestamp) {
        this.id = id;
        this.foodName = foodName;
        this.calories = calories;
        this.timestamp = timestamp;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getFoodName() { return foodName; }
    public void setFoodName(String foodName) { this.foodName = foodName; }

    public int getCalories() { return calories; }
    public void setCalories(int calories) { this.calories = calories; }

    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }
}
