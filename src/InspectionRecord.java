/**
 * Holds the two pieces of state that every inspectable item needs: whether the item
 * is currently closed for an inspection, and the outcome of the most recent one.
 *
 * Part 2: a ride and a toilet share no ancestor, so the "closed while being
 * inspected" rule cannot live in a common superclass without inventing a fake one.
 * {@link Inspectable} declares the contract; this collaborator supplies the state
 * and the rule behind it, and both {@link Ride} and {@link Toilet} hold one and
 * delegate to it. That keeps the rule written once instead of copy-pasted into two
 * unrelated classes, and leaves each item free to log in its own voice, because
 * this class prints nothing.
 */
public class InspectionRecord {

    /** True while an inspection is in progress and the item must not be used. */
    private boolean closed;

    /** Outcome of the most recent inspection, or null if never inspected. */
    private Boolean lastResult;

    /** Creates a record for an item that is open and has never been inspected. */
    public InspectionRecord() {
        this.closed = false;
        this.lastResult = null;
    }

    /** Closes the item so it cannot be used until the inspection finishes. */
    public void close() {
        this.closed = true;
    }

    /** Reopens the item once the inspection has finished. */
    public void reopen() {
        this.closed = false;
    }

    /**
     * @return true while the item is closed for an inspection
     */
    public boolean isClosed() {
        return closed;
    }

    /**
     * Records the outcome of the inspection that has just finished.
     *
     * @param passed true if the item passed the inspection
     */
    public void record(boolean passed) {
        this.lastResult = passed;
    }

    /**
     * @return true or false for the latest outcome, or null if never inspected
     */
    public Boolean getLastResult() {
        return lastResult;
    }

    /**
     * @return one-line summary of the current state, used in the console log
     */
    public String describe() {
        String result = (lastResult == null) ? "never inspected"
                : (lastResult ? "last PASSED" : "last FAILED");
        return "closed=" + closed + ", " + result;
    }
}
