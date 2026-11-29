import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Manages the whole collection of attractions and the park-wide visitor tally.
 *
 * Part 6: a {@link HashMap} maps each attraction ID straight to its attraction for
 * single-step lookup; a {@link HashSet} keeps all served visitors without duplicates
 * so the same person attending several attractions counts only once park-wide.
 */
public class Park {

    private final String parkName;

    /** attractionId -> attraction */
    private final Map<String, Attraction> attractions = new HashMap<>();

    /** distinct visitors admitted across the whole day */
    private final Set<Visitor> distinctVisitors = new HashSet<>();

    /**
     * @param parkName park display name
     */
    public Park(String parkName) {
        this.parkName = parkName;
    }

    /**
     * Registers an attraction with the park.
     *
     * @param attraction the attraction to register
     */
    public void registerAttraction(Attraction attraction) {
        attractions.put(attraction.getAttractionId(), attraction);
        System.out.println("[Park] Registered " + attraction.getTypeLabel()
                + " '" + attraction.getName() + "' ("
                + attraction.getAttractionId() + ").");
    }

    /**
     * Looks up an attraction by its identifier.
     *
     * @param attractionId the identifier to search for
     * @return the matching attraction, or null if none
     */
    public Attraction findById(String attractionId) {
        Attraction found = attractions.get(attractionId);
        if (found == null) {
            System.out.println("[Park] No attraction found with id '"
                    + attractionId + "'.");
        } else {
            System.out.println("[Park] Looked up id '" + attractionId
                    + "' -> " + found.getName());
        }
        return found;
    }

    /**
     * Adds a visitor to the park-wide distinct visitor set. Called whenever an
     * attraction serves someone.
     *
     * @param visitor the served visitor
     */
    public void addDistinctVisitor(Visitor visitor) {
        distinctVisitors.add(visitor);
    }

    /**
     * Prints how many seats each attraction has served so far (repeats counted).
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
        return distinctVisitors.size();
    }

    /**
     * Prints the park-wide distinct visitor count.
     */
    public void reportDistinctVisitors() {
        System.out.println("[Park] Distinct visitors admitted today: "
                + distinctVisitors.size());
    }

    /**
     * @return unmodifiable view of the attraction registry
     */
    public Map<String, Attraction> getAttractions() {
        return Collections.unmodifiableMap(attractions);
    }

    /**
     * @return unmodifiable view of the distinct visitor set
     */
    public Set<Visitor> getDistinctVisitors() {
        return Collections.unmodifiableSet(distinctVisitors);
    }

    public String getParkName() {
        return parkName;
    }
}
