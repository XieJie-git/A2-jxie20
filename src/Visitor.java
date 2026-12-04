import java.util.Objects;

/**
 * Represents a park visitor.
 *
 * Part 1: visitors are identifiable by a numeric-only ID, have a name and age,
 * plus a ticket type. The class implements {@link Comparable} so its single natural
 * ordering is by age; any other ordering (e.g. by name and ticket type) is expressed
 * with an external {@link java.util.Comparator}, not by adding a second compare
 * method here. equals/hashCode recognise the same person by ID (used by history
 * look-up and the park's distinct-visitor set). Constructor and setter validation
 * prevent an invalid state.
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

    /** @return numeric-only visitor identifier */
    public String getVisitorId() {
        return visitorId;
    }

    /** @return full name */
    public String getName() {
        return name;
    }

    /** @return age in years */
    public int getAge() {
        return age;
    }

    /** @return ticket type (e.g. "Adult", "Child", "Senior") */
    public String getTicketType() {
        return ticketType;
    }

    /**
     * Sets the visitor's name.
     *
     * @param name full name; must not be blank
     * @throws IllegalArgumentException if the name is blank
     */
    public void setName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name must not be blank.");
        }
        this.name = name.trim();
    }

    /**
     * Sets the visitor's age.
     *
     * @param age age in years; must not be negative
     * @throws IllegalArgumentException if the age is negative
     */
    public void setAge(int age) {
        if (age < 0) {
            throw new IllegalArgumentException("Age must not be negative.");
        }
        this.age = age;
    }

    /**
     * Sets the ticket type.
     *
     * @param ticketType ticket type; must not be blank
     * @throws IllegalArgumentException if the ticket type is blank
     */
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
