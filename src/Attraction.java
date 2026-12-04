import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

/**
 * Abstract base for every park attraction (ride or show).
 *
 * Part 2 / 3 / 4 / 5: holds the shared state and behaviour that both kinds use —
 * identifier, name, waiting line, served history, operator, batch size and cycle
 * count — while leaving the "may this cycle run?" rule to each subclass. The class
 * is abstract so no one can create a "generic attraction" that is neither a ride
 * nor a show.
 *
 * The waiting line uses a {@link LinkedList} as a FIFO queue: arrival order is
 * preserved and there is no fixed capacity. The history uses an {@link ArrayList}:
 * it grows with served visitors and duplicates are allowed (the same person may be
 * served on several cycles). Internal collections are exposed only as unmodifiable
 * views; restore-time population goes through controlled methods.
 *
 * Nothing here knows about inspections. Being inspectable is independent of being
 * an attraction — a ride is, a show is not, and a toilet is inspectable without
 * being an attraction at all — so that state lives behind {@link Inspectable} and
 * in {@link InspectionRecord} instead, and {@link Ride} is the only subclass that
 * takes part in it.
 */
public abstract class Attraction {

    private final String attractionId;
    private final String name;
    private final int batchSize;

    /** FIFO waiting line, arrival order preserved. */
    private final Queue<Visitor> waitingLine = new LinkedList<>();

    /** Visitors already served; duplicates allowed. */
    private final List<Visitor> visitHistory = new ArrayList<>();

    /** Member of staff operating this attraction; null when none assigned. */
    private Staff operator;

    /** Number of completed cycles during the day. */
    private int cycleCount;

    /** Visitors taken from the line by the most recent cycle (0 for an empty show). */
    private int lastCycleServed;

    /**
     * @param attractionId unique identifier
     * @param name         human-readable name
     * @param batchSize    maximum visitors served per cycle
     * @throws IllegalArgumentException if any value is invalid
     */
    protected Attraction(String attractionId, String name, int batchSize) {
        if (attractionId == null || attractionId.isBlank()) {
            throw new IllegalArgumentException("Attraction ID must not be blank.");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Attraction name must not be blank.");
        }
        if (batchSize <= 0) {
            throw new IllegalArgumentException("Batch size must be positive.");
        }
        this.attractionId = attractionId.trim();
        this.name = name.trim();
        this.batchSize = batchSize;
        this.cycleCount = 0;
        this.lastCycleServed = 0;
    }

    // ---- Part 2: operator assignment / removal -----------------------------

    /**
     * Assigns a staff member to operate this attraction.
     *
     * @param operator the staff member; null clears the operator
     */
    public void assignOperator(Staff operator) {
        this.operator = operator;
        if (operator == null) {
            System.out.println("[Attraction] " + name + " has no operator now.");
        } else {
            System.out.println("[Attraction] " + name + " operator assigned: "
                    + operator.getName());
        }
    }

    /** Removes the current operator. */
    public void removeOperator() {
        System.out.println("[Attraction] " + name + " operator removed: "
                + (operator == null ? "none" : operator.getName()));
        this.operator = null;
    }

    // ---- Part 3: waiting line ---------------------------------------------

    /**
     * Adds a visitor to the end of the waiting line.
     *
     * @param visitor the visitor joining the queue
     */
    public void addToLine(Visitor visitor) {
        if (visitor == null) {
            System.out.println("[Attraction] " + name
                    + " rejected: cannot add a null visitor.");
            return;
        }
        waitingLine.offer(visitor);
        System.out.println("[Attraction] " + name + ": " + visitor.getName()
                + " joined the line (queue size=" + waitingLine.size() + ").");
    }

    /**
     * Removes and returns the visitor at the front of the line.
     *
     * @return the next visitor, or null if the line is empty
     */
    public Visitor removeNextVisitor() {
        Visitor next = waitingLine.poll();
        if (next == null) {
            System.out.println("[Attraction] " + name
                    + " line is empty; no visitor to serve next.");
        } else {
            System.out.println("[Attraction] " + name + ": next visitor served: "
                    + next.getName());
        }
        return next;
    }

    /**
     * @return number of visitors currently waiting
     */
    public int waitingCount() {
        return waitingLine.size();
    }

    /**
     * @return true if at least one visitor is waiting
     */
    public boolean hasWaitingVisitors() {
        return !waitingLine.isEmpty();
    }

    /** Prints every waiting visitor in arrival order. */
    public void displayWaitingLine() {
        System.out.println("[Attraction] " + name + " waiting line ("
                + waitingLine.size() + "):");
        if (waitingLine.isEmpty()) {
            System.out.println("  (empty)");
            return;
        }
        int position = 1;
        for (Visitor v : waitingLine) {
            System.out.println("  " + position + ". " + v);
            position++;
        }
    }

    // ---- Part 4: visit history ---------------------------------------------

    /**
     * Records a visitor as having been served. A null visitor is rejected.
     *
     * @param visitor the served visitor
     */
    public void recordHistory(Visitor visitor) {
        if (visitor == null) {
            System.out.println("[Attraction] " + name
                    + " rejected: cannot record a null visitor.");
            return;
        }
        visitHistory.add(visitor);
        System.out.println("[Attraction] " + name + " recorded in history: "
                + visitor.getName());
    }

    /**
     * Checks whether a visitor already appears in the history.
     *
     * @param visitor the visitor to look for
     * @return true if present (equality by visitor ID)
     */
    public boolean hasVisited(Visitor visitor) {
        boolean found = visitHistory.contains(visitor);
        String label = (visitor == null) ? "null" : visitor.getName();
        System.out.println("[Attraction] " + name + " history lookup for " + label
                + ": " + (found ? "found" : "not found"));
        return found;
    }

    /**
     * Counts the seats served: every entry in the history, repeats included.
     * Printing is left to the caller so a park-wide report stays readable.
     *
     * @return number of visitors recorded in the history
     */
    public int historyCount() {
        return visitHistory.size();
    }

    /** Prints the history in insertion order. */
    public void displayHistory() {
        System.out.println("[Attraction] " + name + " visit history ("
                + visitHistory.size() + "):");
        if (visitHistory.isEmpty()) {
            System.out.println("  (empty)");
            return;
        }
        for (Visitor v : visitHistory) {
            System.out.println("  - " + v);
        }
    }

    /** Prints the history ordered by visitor age (ascending). */
    public void displayHistoryByAge() {
        List<Visitor> sorted = new ArrayList<>(visitHistory);
        Collections.sort(sorted); // uses Visitor.compareTo (age)
        System.out.println("[Attraction] " + name + " history ordered by age:");
        if (sorted.isEmpty()) {
            System.out.println("  (empty)");
            return;
        }
        for (Visitor v : sorted) {
            System.out.println("  - " + v);
        }
    }

    /**
     * Prints the history ordered by name, then ticket type as the tie-breaker.
     * This ordering is fully independent of age: it is expressed with an external
     * {@link Comparator} rather than the class's natural {@link Comparable} ordering.
     */
    public void displayHistoryByNameThenTicket() {
        List<Visitor> sorted = new ArrayList<>(visitHistory);
        Comparator<Visitor> byNameThenTicket = new Comparator<Visitor>() {
            @Override
            public int compare(Visitor first, Visitor second) {
                int byName = first.getName().compareTo(second.getName());
                if (byName != 0) {
                    return byName;
                }
                return first.getTicketType().compareTo(second.getTicketType());
            }
        };
        sorted.sort(byNameThenTicket);
        System.out.println("[Attraction] " + name
                + " history ordered by name then ticket type:");
        if (sorted.isEmpty()) {
            System.out.println("  (empty)");
            return;
        }
        for (Visitor v : sorted) {
            System.out.println("  - " + v);
        }
    }

    // ---- Part 5: running a cycle -------------------------------------------

    /**
     * Reports whether this attraction may start a cycle. Implemented differently
     * by Ride and Show (template-method style): a ride needs someone waiting and
     * must not be closed for inspection, a show always goes ahead.
     *
     * @return true if a cycle may run
     */
    protected abstract boolean canRunCycle();

    /**
     * Human-readable reason why the attraction refuses to run, when it cannot.
     *
     * @return refusal reason
     */
    protected abstract String refusalReason();

    /**
     * Runs one cycle: takes up to batchSize visitors from the line, moves them into
     * the history, and increments the cycle count. The shared machinery lives here
     * once; only the go/no-go rule differs between ride and show.
     *
     * @return true if a cycle ran, false if it refused
     */
    public final boolean runCycle() {
        if (operator == null) {
            System.out.println("[Attraction] " + name
                    + " refuses to run: no operator assigned.");
            return false;
        }
        if (!canRunCycle()) {
            System.out.println("[Attraction] " + name + " refuses to run: "
                    + refusalReason());
            return false;
        }

        int servedThisCycle = 0;
        while (servedThisCycle < batchSize && !waitingLine.isEmpty()) {
            Visitor v = waitingLine.poll();
            recordHistory(v);
            servedThisCycle++;
        }
        lastCycleServed = servedThisCycle;
        cycleCount++;
        System.out.println("[Attraction] " + name
                + " cycle #" + cycleCount + " completed, served "
                + servedThisCycle + " visitor(s).");
        return true;
    }

    // ---- Restore-time controlled population (Part 7) ------------------------

    /**
     * Adds a restored visitor directly to the waiting line, without the normal
     * joining log. Used only by the backup/restore layer.
     *
     * @param visitor restored waiting visitor
     */
    public void restoreWaitingVisitor(Visitor visitor) {
        waitingLine.offer(visitor);
    }

    /**
     * Adds a restored visitor directly to the history, without the normal log.
     * Used only by the backup/restore layer.
     *
     * @param visitor restored served visitor
     */
    public void restoreHistoryVisitor(Visitor visitor) {
        visitHistory.add(visitor);
    }

    /**
     * Restores the recorded cycle count from backup.
     *
     * @param cycleCount number of cycles previously completed
     */
    public void restoreCycleCount(int cycleCount) {
        if (cycleCount < 0) {
            throw new IllegalArgumentException("Cycle count must not be negative.");
        }
        this.cycleCount = cycleCount;
    }

    // ---- Getters used by the park, backup and concurrency layers ----------

    /** @return unique attraction identifier */
    public String getAttractionId() {
        return attractionId;
    }

    /** @return human-readable attraction name */
    public String getName() {
        return name;
    }

    /** @return maximum visitors served per cycle */
    public int getBatchSize() {
        return batchSize;
    }

    /** @return the current operator, or null if none assigned */
    public Staff getOperator() {
        return operator;
    }

    /** @return number of completed cycles */
    public int getCycleCount() {
        return cycleCount;
    }

    /**
     * @return visitors served by the most recent cycle, 0 if it served nobody
     */
    public int getLastCycleServed() {
        return lastCycleServed;
    }

    /**
     * @return copy of the waiting line, so callers cannot reorder it
     */
    public Queue<Visitor> getWaitingLine() {
        return new LinkedList<>(waitingLine);
    }

    /**
     * @return unmodifiable view of the visit history
     */
    public List<Visitor> getVisitHistory() {
        return Collections.unmodifiableList(visitHistory);
    }

    /** @return the concrete type label used when writing the backup file */
    public abstract String getTypeLabel();

    @Override
    public String toString() {
        return getTypeLabel() + "{id='" + attractionId + "', name='" + name
                + "', waiting=" + waitingLine.size() + ", history="
                + visitHistory.size() + ", cycles=" + cycleCount + "}";
    }
}
