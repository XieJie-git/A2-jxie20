/**
 * A show (e.g. live stage performance). It runs a cycle whenever it has an operator,
 * even if nobody is waiting: an empty house still counts as a cycle. Shows are not
 * inspectable.
 *
 * Part 2 / 5: the run rule differs from a ride while the queue and history
 * machinery are inherited unchanged from {@link Attraction}.
 */
public class Show extends Attraction {

    /**
     * @param showId    unique show identifier
     * @param name      show name
     * @param batchSize maximum audience admitted per cycle
     */
    public Show(String showId, String name, int batchSize) {
        super(showId, name, batchSize);
    }

    @Override
    protected boolean canRunCycle() {
        // A show goes ahead regardless of how many visitors are waiting.
        return true;
    }

    @Override
    protected String refusalReason() {
        return "a show always runs once an operator is present.";
    }

    @Override
    public String getTypeLabel() {
        return "Show";
    }
}
