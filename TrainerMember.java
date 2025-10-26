// TrainerMember.java
public class TrainerMember extends Member {
    private String trainerName;

    public TrainerMember(String id, String firstName, String lastName, String email, double baseFee, int performanceRating, String trainerName) {
        super(id, firstName, lastName, email, baseFee, performanceRating);
        this.trainerName = trainerName;
    }

    public String getTrainerName() { return trainerName; }
    public void setTrainerName(String t) { this.trainerName = t; }

    @Override
    public double calculateFee() {
        // trainer members pay small surcharge for trainer services
        return getBaseFee() * 1.08;
    }

    @Override
    public String toString() {
        return super.toString() + ",Trainer," + trainerName;
    }
}
