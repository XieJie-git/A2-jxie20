/**
 * A park facility that is not an attraction but can still be inspected by staff.
 *
 * Part 2: demonstrates that the {@link Inspectable} contract applies to types that
 * share no ancestor with a ride.
 */
public class Toilet implements Inspectable {

    private final String facilityId;
    private final String name;
    private boolean closed;
    private Boolean lastInspectionPassed;

    /**
     * @param facilityId unique facility identifier
     * @param name       human-readable name
     */
    public Toilet(String facilityId, String name) {
        this.facilityId = facilityId;
        this.name = name;
        this.closed = false;
    }

    @Override
    public String getName() {
        return name;
    }

    public String getFacilityId() {
        return facilityId;
    }

    @Override
    public boolean isClosed() {
        return closed;
    }

    @Override
    public void closeForInspection() {
        this.closed = true;
        System.out.println("[Toilet] " + name + " is now CLOSED for inspection.");
    }

    @Override
    public void recordInspection(boolean passed) {
        this.lastInspectionPassed = passed;
        System.out.println("[Toilet] " + name + " inspection recorded: "
                + (passed ? "PASSED" : "FAILED"));
    }

    @Override
    public void reopenAfterInspection() {
        this.closed = false;
        System.out.println("[Toilet] " + name + " reopened after inspection.");
    }

    public Boolean getLastInspectionPassed() {
        return lastInspectionPassed;
    }

    @Override
    public String toString() {
        return "Toilet{id='" + facilityId + "', name='" + name
                + "', closed=" + closed + "}";
    }
}
