// Performance.java
public class Performance {
    private String memberId;
    private String month; // format YYYY-MM
    private boolean goalAchieved;
    private String notes;

    public Performance(String memberId, String month, boolean goalAchieved, String notes) {
        this.memberId = memberId;
        this.month = month;
        this.goalAchieved = goalAchieved;
        this.notes = notes;
    }

    public String getMemberId() { return memberId; }
    public String getMonth() { return month; }
    public boolean isGoalAchieved() { return goalAchieved; }
    public String getNotes() { return notes; }

    @Override
    public String toString() {
        return memberId + "," + month + "," + (goalAchieved ? "1" : "0") + "," + notes.replace(",", " ");
    }
}
