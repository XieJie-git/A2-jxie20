/**
 * Contract for anything in the park that staff may inspect for safety.
 *
 * Part 2: the contract must stay free of attraction-specific behaviour. A ride and
 * a toilet both honour it, although they share no common ancestor.
 *
 * An inspectable thing can report its name, report whether it is closed, be closed
 * while an inspection is underway, record the inspection outcome, and be reopened.
 */
public interface Inspectable {

    /**
     * @return human-readable name of the item
     */
    String getName();

    /**
     * @return true if the item is currently closed and cannot be used
     */
    boolean isClosed();

    /**
     * Closes the item so it cannot be used while an inspection runs.
     */
    void closeForInspection();

    /**
     * Records the outcome of the most recent inspection.
     *
     * @param passed true if the inspection passed
     */
    void recordInspection(boolean passed);

    /**
     * Reopens the item once the inspection has finished.
     */
    void reopenAfterInspection();
}
