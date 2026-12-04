import java.util.Objects;

/**
 * Represents a park employee who operates an attraction or performs an inspection.
 *
 * Part 1: modelling the park's people. A staff member has a numeric-only ID, a name,
 * an age, and a role description. Constructor and setter validation keep the object
 * out of an invalid state.
 */
public class Staff {

    private final String staffId;
    private String name;
    private int age;
    private String role;

    /**
     * Full constructor.
     *
     * @param staffId numeric-only staff identifier
     * @param name     full name
     * @param age      age in years
     * @param role     job role (e.g. "Ride Operator", "Safety Inspector")
     * @throws IllegalArgumentException if any value is invalid
     */
    public Staff(String staffId, String name, int age, String role) {
        if (staffId == null || !staffId.matches("\\d+")) {
            throw new IllegalArgumentException("Staff ID must contain digits only.");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name must not be blank.");
        }
        if (age < 0) {
            throw new IllegalArgumentException("Age must not be negative.");
        }
        if (role == null || role.isBlank()) {
            throw new IllegalArgumentException("Role must not be blank.");
        }
        this.staffId = staffId;
        this.name = name.trim();
        this.age = age;
        this.role = role.trim();
    }

    /**
     * Convenience constructor with a default role.
     *
     * @param staffId numeric-only staff identifier
     * @param name    full name
     * @param age     age in years
     */
    public Staff(String staffId, String name, int age) {
        this(staffId, name, age, "Attendant");
    }

    /**
     * Carries out an inspection on anything that can be inspected.
     * While the inspection runs the item is closed; afterwards its outcome is recorded.
     *
     * @param inspectable the ride, toilet or other inspectable item
     * @param passed      true if the item passed the safety inspection
     */
    public void performInspection(Inspectable inspectable, boolean passed) {
        System.out.println("[Staff] " + name + " begins inspection of "
                + inspectable.getName());
        inspectable.closeForInspection();
        System.out.println("[Staff] " + name + " checks status: "
                + inspectable.getName() + " closed = " + inspectable.isClosed());
        inspectable.recordInspection(passed);
        inspectable.reopenAfterInspection();
        System.out.println("[Staff] " + name + " finished inspection of "
                + inspectable.getName() + " -> "
                + (passed ? "PASSED" : "FAILED"));
    }

    /** @return numeric-only staff identifier */
    public String getStaffId() {
        return staffId;
    }

    /** @return full name */
    public String getName() {
        return name;
    }

    /** @return age in years */
    public int getAge() {
        return age;
    }

    /** @return job role */
    public String getRole() {
        return role;
    }

    /**
     * Sets the staff member's name.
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
     * Sets the staff member's age.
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
     * Sets the job role.
     *
     * @param role job role; must not be blank
     * @throws IllegalArgumentException if the role is blank
     */
    public void setRole(String role) {
        if (role == null || role.isBlank()) {
            throw new IllegalArgumentException("Role must not be blank.");
        }
        this.role = role.trim();
    }

    @Override
    public String toString() {
        return "Staff{id='" + staffId + "', name='" + name + "', age=" + age
                + ", role='" + role + "'}";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Staff)) return false;
        Staff staff = (Staff) o;
        return Objects.equals(staffId, staff.staffId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(staffId);
    }
}
