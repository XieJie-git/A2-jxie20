import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Manages the whole collection of attractions and the park-wide visitor tally.
 *
 * Part 6: a {@link HashMap} maps each attraction ID straight to its attraction for
 * single-step lookup. The park-wide distinct visitor count is not stored in a set
 * that callers must keep in sync; instead it is computed on demand as the union of
 * every attraction's served history. A {@link HashSet} performs that union and
 * collapses repeats by {@link Visitor} equals/hashCode, so the same person attending
 * several attractions counts only once park-wide.
 *
 * Lookup is deliberately silent: the restore layer looks an attraction up once per
 * stored record, and logging every one of those would bury the messages that matter.
 * Reporting is the caller's job.
 */
public class Park {

    private final String parkName;

    /** attractionId -> attraction */
    private final Map<String, Attraction> attractions = new HashMap<>();

    /**
     * @param parkName park display name
     */
    public Park(String parkName) {
        this.parkName = parkName;
    }

    /**
     * Registers an attraction with the park. Duplicate or null IDs are rejected so
     * the registry can never silently overwrite an existing attraction.
     *
     * @param attraction the attraction to register
     * @throws IllegalArgumentException if the attraction is null or its ID is already registered
     */
    public void registerAttraction(Attraction attraction) {
        if (attraction == null) {
            throw new IllegalArgumentException("Attraction must not be null.");
        }
        String id = attraction.getAttractionId();
        if (attractions.containsKey(id)) {
            throw new IllegalArgumentException("Attraction ID already registered: " + id);
        }
        attractions.put(id, attraction);
        System.out.println("[Park] Registered " + attraction.getTypeLabel()
                + " '" + attraction.getName() + "' (" + id + ").");
    }

    /**
     * Looks an attraction up by its identifier in a single step. Silent by design;
     * the caller reports the result it cares about.
     *
     * @param attractionId the identifier to search for
     * @return the matching attraction, or null if none
     */
    public Attraction findById(String attractionId) {
        if (attractionId == null) {
            return null;
        }
        return attractions.get(attractionId);
    }

    /**
     * Builds the union of every served visitor across all attractions. The set is
     * rebuilt each call from the live histories, so it can never drift out of sync
     * with what the attractions actually served.
     *
     * @return a fresh set of distinct served visitors
     */
    private Set<Visitor> collectDistinctVisitors() {
        Set<Visitor> distinct = new HashSet<>();
        for (Attraction a : attractions.values()) {
            distinct.addAll(a.getVisitHistory());
        }
        return distinct;
    }

    /**
     * Prints how many seats each attraction has served so far (repeats counted)
     * and how many cycles it has run.
     */
    public void reportAttractionCounts() {
        System.out.println("[Park] Per-attraction served counts:");
        if (attractions.isEmpty()) {
            System.out.println("  (no attractions registered)");
            return;
        }
        for (Attraction a : attractions.values()) {
            System.out.println("  - " + a.getName() + " (" + a.getTypeLabel()
                    + "): " + a.historyCount() + " seats served, "
                    + a.getCycleCount() + " cycles.");
        }
    }

    /**
     * @return number of distinct visitors admitted across the whole park
     */
    public int distinctVisitorCount() {
        return collectDistinctVisitors().size();
    }

    /**
     * Prints the park-wide distinct visitor count.
     */
    public void reportDistinctVisitors() {
        System.out.println("[Park] Distinct visitors admitted today: "
                + distinctVisitorCount());
    }

    /**
     * @return unmodifiable view of the attraction registry
     */
    public Map<String, Attraction> getAttractions() {
        return Collections.unmodifiableMap(attractions);
    }

    /**
     * @return unmodifiable view of the distinct served visitors
     */
    public Set<Visitor> getDistinctVisitors() {
        return Collections.unmodifiableSet(collectDistinctVisitors());
    }

    /** @return park display name */
    public String getParkName() {
        return parkName;
    }
}
