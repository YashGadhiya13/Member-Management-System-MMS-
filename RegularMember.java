// RegularMember.java
public class RegularMember extends Member {
    public RegularMember(String id, String firstName, String lastName, String email, double baseFee, int performanceRating) {
        super(id, firstName, lastName, email, baseFee, performanceRating);
    }

    @Override
    public double calculateFee() {
        // e.g., apply a discount for high performance
        if (getPerformanceRating() >= 80) return getBaseFee() * 0.9;
        return getBaseFee();
    }
}
