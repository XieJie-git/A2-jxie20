/**
 * A ride (e.g. roller coaster, merry-go-round). It is inspectable, and only runs a
 * cycle when at least one visitor is waiting and it is not closed for inspection.
 *
 * Part 2 / 5: Ride implements {@link Inspectable} directly and keeps its inspection
 * state in an {@link InspectionRecord}, while the shared attraction state lives in
 * {@link Attraction}. That split is deliberate: a show must not carry inspection
 * machinery it can never use, so the rule stays here rather than in the base class.
 */
public class Ride extends Attraction implements Inspectable {

    /** Closed-for-inspection flag and last outcome; shared with Toilet by composition. */
    private final InspectionRecord inspection = new InspectionRecord();

    /**
     * @param rideId    unique ride identifier
     * @param name      ride name
     * @param batchSize maximum riders dispatched per cycle
     */
    public Ride(String rideId, String name, int batchSize) {
        super(rideId, name, batchSize);
    }

    /**
     * A ride may run only when it is not closed for inspection and somebody is
     * waiting: it does nothing when its line is empty.
     *
     * @return true if a cycle may run
     */
    @Override
    protected boolean canRunCycle() {
        return !inspection.isClosed() && hasWaitingVisitors();
    }

    /**
     * @return the specific reason a ride declined to run
     */
    @Override
    protected String refusalReason() {
        if (inspection.isClosed()) {
            return "it is closed for inspection.";
        }
        return "waiting line is empty.";
    }

    // ---- Inspectable contract ---------------------------------------------

    @Override
    public boolean isClosed() {
        return inspection.isClosed();
    }

    @Override
    public void closeForInspection() {
        inspection.close();
        System.out.println("[Ride] " + getName() + " is now CLOSED for inspection ("
                + inspection.describe() + ").");
    }

    @Override
    public void recordInspection(boolean passed) {
        inspection.record(passed);
        System.out.println("[Ride] " + getName() + " inspection recorded: "
                + (passed ? "PASSED" : "FAILED") + " (" + inspection.describe() + ").");
    }

    @Override
    public void reopenAfterInspection() {
        inspection.reopen();
        System.out.println("[Ride] " + getName() + " reopened after inspection ("
                + inspection.describe() + ").");
    }

    /**
     * @return true or false for the latest outcome, or null if never inspected
     */
    public Boolean getLastInspectionPassed() {
        return inspection.getLastResult();
    }

    @Override
    public String getTypeLabel() {
        return "Ride";
    }
}
