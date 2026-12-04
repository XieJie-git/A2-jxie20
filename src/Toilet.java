/**
 * A park facility that is not an attraction but can still be inspected by staff.
 *
 * Part 2: demonstrates that the {@link Inspectable} contract applies to types that
 * share no ancestor with a ride. The closed-while-inspected rule and the last
 * outcome are held in an {@link InspectionRecord} — the same collaborator a ride
 * uses — so the rule is written once instead of duplicated in two unrelated classes.
 */
public class Toilet implements Inspectable {

    private final String facilityId;
    private final String name;

    /** Closed-for-inspection flag and last outcome. */
    private final InspectionRecord inspection = new InspectionRecord();

    /**
     * @param facilityId unique facility identifier
     * @param name       human-readable name
     * @throws IllegalArgumentException if the ID or name is blank
     */
    public Toilet(String facilityId, String name) {
        if (facilityId == null || facilityId.isBlank()) {
            throw new IllegalArgumentException("Facility ID must not be blank.");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Facility name must not be blank.");
        }
        this.facilityId = facilityId.trim();
        this.name = name.trim();
    }

    @Override
    public String getName() {
        return name;
    }

    /** @return unique facility identifier */
    public String getFacilityId() {
        return facilityId;
    }

    // ---- Inspectable contract ---------------------------------------------

    @Override
    public boolean isClosed() {
        return inspection.isClosed();
    }

    @Override
    public void closeForInspection() {
        inspection.close();
        System.out.println("[Toilet] " + name + " is now CLOSED for inspection ("
                + inspection.describe() + ").");
    }

    @Override
    public void recordInspection(boolean passed) {
        inspection.record(passed);
        System.out.println("[Toilet] " + name + " inspection recorded: "
                + (passed ? "PASSED" : "FAILED") + " (" + inspection.describe() + ").");
    }

    @Override
    public void reopenAfterInspection() {
        inspection.reopen();
        System.out.println("[Toilet] " + name + " reopened after inspection ("
                + inspection.describe() + ").");
    }

    /**
     * @return true or false for the latest outcome, or null if never inspected
     */
    public Boolean getLastInspectionPassed() {
        return inspection.getLastResult();
    }

    @Override
    public String toString() {
        return "Toilet{id='" + facilityId + "', name='" + name + "', " + inspection.describe() + "}";
    }
}
