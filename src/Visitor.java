import java.util.Objects;

/**
 * Represents a park visitor.
 *
 * Part 1: visitors are identifiable by a numeric-only ID, have a name and age,
 * plus a ticket type. The class implements {@link Comparable} so visitors can be
 * ordered by age directly, and overrides equals/hashCode so two objects referring
 * to the same person are recognised as one (used by history look-up and the park's
 * distinct-visitor set). Constructor and setter validation prevent an invalid state.
 */
public class Visitor implements Comparable<Visitor> {

    private final String visitorId;
    private String name;
    private int age;
    private String ticketType;

    /**
     * Full constructor.
     *
     * @param visitorId  numeric-only visitor identifier
     * @param name        full name
     * @param age         age in years
     * @param ticketType  ticket type (e.g. "Adult", "Child", "Senior")
     * @throws IllegalArgumentException if any value is invalid
     */
    public Visitor(String visitorId, String name, int age, String ticketType) {
        if (visitorId == null || !visitorId.matches("\\d+")) {
            throw new IllegalArgumentException("Visitor ID must contain digits only.");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name must not be blank.");
        }
        if (age < 0) {
            throw new IllegalArgumentException("Age must not be negative.");
        }
        if (ticketType == null || ticketType.isBlank()) {
            throw new IllegalArgumentException("Ticket type must not be blank.");
        }
        this.visitorId = visitorId;
        this.name = name.trim();
        this.age = age;
        this.ticketType = ticketType.trim();
    }

    /**
     * Convenience constructor with a default ticket type.
     *
     * @param visitorId numeric-only visitor identifier
     * @param name       full name
     * @param age        age in years
     */
    public Visitor(String visitorId, String name, int age) {
        this(visitorId, name, age, "Adult");
    }

    /**
     * Orders visitors by age (ascending). This is the age ordering required in Part 1.
     *
     * @param other the visitor to compare against
     * @return negative, zero or positive as in Comparable contract
     */
    @Override
    public int compareTo(Visitor other) {
        return Integer.compare(this.age, other.age);
    }

    /**
     * Secondary ordering used in Part 4: name first, then age as the tie-breaker.
     *
     * @param other the visitor to compare against
     * @return comparator-style result between the two visitors
     */
    public int compareByNameThenAge(Visitor other) {
        int byName = this.name.compareTo(other.name);
        if (byName != 0) {
            return byName;
        }
        return Integer.compare(this.age, other.age);
    }

    public String getVisitorId() {
        return visitorId;
    }

    public String getName() {
        return name;
    }

    public int getAge() {
        return age;
    }

    public String getTicketType() {
        return ticketType;
    }

    public void setName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name must not be blank.");
        }
        this.name = name.trim();
    }

    public void setAge(int age) {
        if (age < 0) {
            throw new IllegalArgumentException("Age must not be negative.");
        }
        this.age = age;
    }

    public void setTicketType(String ticketType) {
        if (ticketType == null || ticketType.isBlank()) {
            throw new IllegalArgumentException("Ticket type must not be blank.");
        }
        this.ticketType = ticketType.trim();
    }

    @Override
    public String toString() {
        return "Visitor{id='" + visitorId + "', name='" + name + "', age=" + age
                + ", ticket='" + ticketType + "'}";
    }

    /**
     * Two visitors are the same person when their IDs match.
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Visitor)) return false;
        Visitor visitor = (Visitor) o;
        return Objects.equals(visitorId, visitor.visitorId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(visitorId);
    }
}
