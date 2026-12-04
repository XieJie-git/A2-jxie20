import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Scanner;

/**
 * Interactive console over the park backbone.
 *
 * Started by {@link ParkInteractiveApp} as an optional second entry point, so the
 * same model classes can also be driven by hand. It is not part of the assessed
 * demonstration: {@link AssignmentTwo} runs the eight scripted parts and finishes
 * without asking for input. There is no GUI here either — every action reads a line
 * from {@link Scanner} and prints its result to the console.
 *
 * Keyboard input can run out — a redirected input file ends, or the user closes the
 * stream. {@link Scanner#nextLine()} then throws {@link NoSuchElementException}, so
 * the menu loop catches it and leaves the session cleanly rather than letting the
 * program die with a stack trace.
 */
public class ParkConsole {

    private Park park;
    private final Scanner scanner;
    private final ParkBackup backup = new ParkBackup();
    /** staffId -> staff member known to this console. */
    private final Map<String, Staff> staffRoster = new HashMap<>();
    /** A facility that is inspectable but is not an attraction. */
    private final Toilet toilet = new Toilet("T1", "Main Street Toilet");

    /**
     * Builds a console with a seeded park: two rides, one show, operators and a few
     * waiting visitors.
     *
     * @param scanner shared scanner for reading console input
     */
    public ParkConsole(Scanner scanner) {
        this.scanner = scanner;
        park = new Park("Interactive Park");
        Staff alice = new Staff("1001", "Alice Wong", 34, "Ride Operator");
        Staff bob = new Staff("1002", "Bob Chen", 41, "Safety Inspector");
        staffRoster.put(alice.getStaffId(), alice);
        staffRoster.put(bob.getStaffId(), bob);

        Ride coaster = new Ride("R1", "Thunder Coaster", 2);
        Ride carousel = new Ride("R2", "Merry Go Round", 3);
        Show magicShow = new Show("S1", "Magic Show", 5);
        coaster.assignOperator(alice);
        carousel.assignOperator(alice);
        magicShow.assignOperator(bob);

        park.registerAttraction(coaster);
        park.registerAttraction(carousel);
        park.registerAttraction(magicShow);

        coaster.addToLine(new Visitor("2001", "Grace", 28, "Adult"));
        coaster.addToLine(new Visitor("2002", "Henry", 12, "Child"));
        magicShow.addToLine(new Visitor("2003", "Ivy", 45, "Senior"));
    }

    /**
     * Runs the interactive menu until the user chooses to exit or the input ends.
     */
    public void start() {
        System.out.println("\n=== Interactive Park Console (type 0 to exit) ===");
        try {
            int choice;
            do {
                printMenu();
                choice = readInt("Enter option: ", 0, 16);
                handleChoice(choice);
            } while (choice != 0);
        } catch (NoSuchElementException e) {
            System.out.println("Input stream closed; leaving the interactive console.");
        }
    }

    /**
     * Dispatches one menu choice.
     *
     * @param choice the option number the user entered
     */
    private void handleChoice(int choice) {
        switch (choice) {
            case 1:
                park.reportAttractionCounts();
                break;
            case 2:
                addVisitorToQueue();
                break;
            case 3:
                runOneCycle();
                break;
            case 4:
                viewWaitingLine();
                break;
            case 5:
                viewHistory();
                break;
            case 6:
                addStaff();
                break;
            case 7:
                listStaff();
                break;
            case 8:
                assignOperator();
                break;
            case 9:
                removeOperator();
                break;
            case 10:
                inspectRide();
                break;
            case 11:
                addAttraction();
                break;
            case 12:
                backupPark();
                break;
            case 13:
                restorePark();
                break;
            case 14:
                runAllConcurrently();
                break;
            case 15:
                park.reportDistinctVisitors();
                break;
            case 16:
                inspectToilet();
                break;
            case 0:
                System.out.println("Exiting console.");
                break;
            default:
                System.out.println("Unknown option.");
        }
    }

    /** Prints the main menu. */
    private void printMenu() {
        System.out.println("\n---- Park Menu ----");
        System.out.println("1.  List attractions and served counts");
        System.out.println("2.  Add a visitor to a queue");
        System.out.println("3.  Run one cycle on an attraction");
        System.out.println("4.  View a waiting line");
        System.out.println("5.  View a visit history");
        System.out.println("6.  Add a new staff member");
        System.out.println("7.  List staff members");
        System.out.println("8.  Assign an operator to an attraction");
        System.out.println("9.  Remove an operator from an attraction");
        System.out.println("10. Inspect a ride (pass / fail)");
        System.out.println("11. Add a new attraction (ride / show)");
        System.out.println("12. Backup park to a file");
        System.out.println("13. Restore park from a file");
        System.out.println("14. Run all attractions concurrently");
        System.out.println("15. Show distinct visitor count");
        System.out.println("16. Inspect the toilet (same Inspectable contract)");
        System.out.println("0.  Exit");
    }

    // ---- People -------------------------------------------------------------

    /** Prompts for staff details and adds the member to the roster. */
    private void addStaff() {
        String id = readNonEmpty("Staff ID (digits only): ");
        String name = readNonEmpty("Staff name: ");
        int age = readInt("Staff age: ", 0, 120);
        String role = readNonEmpty("Role: ");
        try {
            Staff staff = new Staff(id, name, age, role);
            staffRoster.put(staff.getStaffId(), staff);
            System.out.println("Staff added: " + staff);
        } catch (IllegalArgumentException e) {
            System.out.println("Staff not added: " + e.getMessage());
        }
    }

    /** Prints every staff member in the roster. */
    private void listStaff() {
        System.out.println("Staff roster (" + staffRoster.size() + "):");
        if (staffRoster.isEmpty()) {
            System.out.println("  (empty)");
            return;
        }
        for (Staff s : staffRoster.values()) {
            System.out.println("  - " + s);
        }
    }

    /** Prompts for an attraction and a staff ID, then assigns the operator. */
    private void assignOperator() {
        Attraction attraction = promptAttraction();
        if (attraction == null) {
            return;
        }
        Staff staff = promptStaff();
        if (staff != null) {
            attraction.assignOperator(staff);
        }
    }

    /** Prompts for an attraction and removes its current operator. */
    private void removeOperator() {
        Attraction attraction = promptAttraction();
        if (attraction != null) {
            attraction.removeOperator();
        }
    }

    // ---- Attractions --------------------------------------------------------

    /** Prompts for a new ride or show and registers it with the park. */
    private void addAttraction() {
        System.out.println("1. Ride  2. Show");
        int type = readInt("Attraction type: ", 1, 2);
        String id = readNonEmpty("Attraction ID: ");
        String name = readNonEmpty("Attraction name: ");
        int batchSize = readInt("Batch size (visitors per cycle): ", 1, 100);
        try {
            Attraction attraction;
            if (type == 1) {
                attraction = new Ride(id, name, batchSize);
            } else {
                attraction = new Show(id, name, batchSize);
            }
            park.registerAttraction(attraction);
        } catch (IllegalArgumentException e) {
            System.out.println("Attraction not added: " + e.getMessage());
        }
    }

    /**
     * Asks for a ride ID and runs a staff inspection on it.
     * Only rides can be inspected; shows are not inspectable.
     */
    private void inspectRide() {
        Attraction attraction = promptAttraction();
        if (attraction == null) {
            return;
        }
        if (!(attraction instanceof Ride)) {
            System.out.println("Only rides can be inspected; "
                    + attraction.getName() + " is a "
                    + attraction.getTypeLabel() + ".");
            return;
        }
        Staff inspector = promptStaff();
        if (inspector == null) {
            return;
        }
        System.out.println("1. Pass  2. Fail");
        int result = readInt("Inspection result: ", 1, 2);
        // Ride is passed as an Inspectable, exactly like the toilet below.
        inspector.performInspection((Ride) attraction, result == 1);
    }

    /**
     * Runs a staff inspection on the toilet. Same call as the ride one: the inspector
     * only knows the Inspectable contract, not which kind of thing it is holding.
     */
    private void inspectToilet() {
        Staff inspector = promptStaff();
        if (inspector == null) {
            return;
        }
        System.out.println("1. Pass  2. Fail");
        int result = readInt("Inspection result: ", 1, 2);
        inspector.performInspection(toilet, result == 1);
        System.out.println("Toilet closed after the inspection? " + toilet.isClosed());
    }

    // ---- Visitors and cycles -------------------------------------------------

    /** Prompts for an attraction ID and adds a new visitor to its queue. */
    private void addVisitorToQueue() {
        Attraction attraction = promptAttraction();
        if (attraction == null) {
            return;
        }
        String id = readNonEmpty("Visitor ID (digits only): ");
        String name = readNonEmpty("Visitor name: ");
        int age = readInt("Visitor age: ", 0, 120);
        String ticket = readNonEmpty("Ticket type: ");
        try {
            Visitor visitor = new Visitor(id, name, age, ticket);
            attraction.addToLine(visitor);
        } catch (IllegalArgumentException e) {
            System.out.println("Visitor not added: " + e.getMessage());
        }
    }

    /** Runs one cycle on the chosen attraction. */
    private void runOneCycle() {
        Attraction attraction = promptAttraction();
        if (attraction == null) {
            return;
        }
        attraction.runCycle();
    }

    /** Shows the waiting line of the chosen attraction. */
    private void viewWaitingLine() {
        Attraction attraction = promptAttraction();
        if (attraction != null) {
            attraction.displayWaitingLine();
        }
    }

    /** Shows the history of the chosen attraction in a chosen order. */
    private void viewHistory() {
        Attraction attraction = promptAttraction();
        if (attraction == null) {
            return;
        }
        System.out.println("1. Insertion order  2. By age  3. By name then ticket");
        int order = readInt("Choose order: ", 1, 3);
        switch (order) {
            case 2:
                attraction.displayHistoryByAge();
                break;
            case 3:
                attraction.displayHistoryByNameThenTicket();
                break;
            default:
                attraction.displayHistory();
        }
    }

    // ---- Backup / restore / concurrency --------------------------------------

    /** Writes the current park to a user-named file. */
    private void backupPark() {
        String fileName = readNonEmpty("Backup file name: ");
        backup.backup(park, fileName);
    }

    /** Replaces the working park with one restored from a user-named file. */
    private void restorePark() {
        String fileName = readNonEmpty("File name to restore: ");
        park = backup.restore(fileName);
        repopulateStaffRoster();
    }

    /** Runs every registered attraction concurrently and reports the total. */
    private void runAllConcurrently() {
        List<Attraction> attractions = new ArrayList<>(park.getAttractions().values());
        if (attractions.isEmpty()) {
            System.out.println("No attractions to run.");
            return;
        }
        ConcurrentParkRunner runner = new ConcurrentParkRunner();
        runner.runConcurrently(attractions, 2);
        System.out.println("Concurrent run served total: " + runner.getParkServedTotal());
    }

    // ---- Helpers -------------------------------------------------------------

    /**
     * Asks for an attraction ID and returns the matching attraction.
     *
     * @return the attraction, or null if not found
     */
    private Attraction promptAttraction() {
        String id = readNonEmpty("Attraction ID: ");
        Attraction attraction = park.findById(id);
        if (attraction == null) {
            System.out.println("No attraction with that ID.");
        }
        return attraction;
    }

    /**
     * Asks for a staff ID and returns the matching roster member.
     *
     * @return the staff member, or null if not found
     */
    private Staff promptStaff() {
        String id = readNonEmpty("Staff ID: ");
        Staff staff = staffRoster.get(id);
        if (staff == null) {
            System.out.println("No staff member with that ID.");
        }
        return staff;
    }

    /** Rebuilds the console roster from operators attached to restored attractions. */
    private void repopulateStaffRoster() {
        staffRoster.clear();
        for (Attraction a : park.getAttractions().values()) {
            Staff op = a.getOperator();
            if (op != null) {
                staffRoster.put(op.getStaffId(), op);
            }
        }
    }

    /**
     * Reads an integer within an inclusive range, re-prompting on bad input.
     *
     * @param prompt text shown to the user
     * @param min    minimum accepted value
     * @param max    maximum accepted value
     * @return parsed integer
     */
    private int readInt(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            try {
                int value = Integer.parseInt(line);
                if (value < min || value > max) {
                    System.out.println("Please enter a number between " + min
                            + " and " + max + ".");
                } else {
                    return value;
                }
            } catch (NumberFormatException e) {
                System.out.println("That is not a valid number, try again.");
            }
        }
    }

    /**
     * Reads a non-empty trimmed line.
     *
     * @param prompt text shown to the user
     * @return non-empty trimmed input
     */
    private String readNonEmpty(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            if (!line.isEmpty()) {
                return line;
            }
            System.out.println("This field cannot be blank.");
        }
    }
}
