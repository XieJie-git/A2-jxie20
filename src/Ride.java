/**
 * A ride (e.g. roller coaster, merry-go-round). It is inspectable, and only runs a
 * cycle when at least one visitor is waiting and it is not closed for inspection.
 *
 * Part 2 / 5: Ride implements {@link Inspectable} directly; the shared attraction
 * state lives in {@link Attraction}.
 */
public class Ride extends Attraction implements Inspectable {

    /**
     * @param rideId    unique ride identifier
     * @param name      ride name
     * @param batchSize maximum riders dispatched per cycle
     */
    public Ride(String rideId, String name, int batchSize) {
        super(rideId, name, batchSize);
    }

    @Override
    protected boolean canRunCycle() {
        return !getWaitingLine().isEmpty();
    }

    @Override
    protected String refusalReason() {
        return "waiting line is empty.";
    }

    // ---- Inspectable contract ---------------------------------------------

    @Override
    public boolean isClosed() {
        return isClosedForInspection();
    }

    @Override
    public void closeForInspection() {
        setClosedForInspection(true);
        System.out.println("[Ride] " + getName() + " is now CLOSED for inspection.");
    }

    @Override
    public void recordInspection(boolean passed) {
        recordInspectionResult(passed);
        System.out.println("[Ride] " + getName() + " inspection recorded: "
                + (passed ? "PASSED" : "FAILED"));
    }

    @Override
    public void reopenAfterInspection() {
        setClosedForInspection(false);
        System.out.println("[Ride] " + getName() + " reopened after inspection.");
    }

    @Override
    public String getTypeLabel() {
        return "Ride";
    }
}
