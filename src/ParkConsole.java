import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Scanner;
import java.util.function.Consumer;

/**
 * Optional interactive console over the park backbone.
 *
 * Started by {@link AssignmentTwo#main(String[])} once the eight scripted parts have
 * printed, unless {@code demo} was passed. It is a thin input layer only: every
 * option reads a line from {@link Scanner} and calls a public model method, so no
 * business rule is duplicated here and no assessed class knows it exists.
 *
 * Input that runs out (a redirected file ends, or the stream is closed) makes
 * {@link Scanner#nextLine()} throw {@link NoSuchElementException}, which ends the
 * session cleanly instead of dying with a stack trace.
 */
public class ParkConsole {

    private final Scanner in;
    private final ParkBackup backup = new ParkBackup();
    /** staffId -> staff member known to this console. */
    private final Map<String, Staff> staff = new HashMap<>();
    /** A facility that is inspectable but is not an attraction. */
    private final Toilet toilet = new Toilet("T1", "Main Street Toilet");
    private Park park = new Park("Interactive Park");

    /**
     * @param in shared scanner for reading console input
     */
    public ParkConsole(Scanner in) {
        this.in = in;
    }

    /** Seeds the park, then loops over the menu until 0 or the input ends. */
    public void start() {
        System.out.println("\n========== INTERACTIVE CONSOLE ==========");
        System.out.println("A freshly seeded park, driven by hand (0 exits).");
        seed();
        try {
            int option;
            do {
                printMenu();
                option = number("Enter option: ", 0, 16);
                handle(option);
            } while (option != 0);
        } catch (NoSuchElementException e) {
            System.out.println("Input stream closed; leaving the interactive console.");
        }
    }

    /** Two rides, one show, their operators and a few waiting visitors. */
    private void seed() {
        Staff alice = new Staff("1001", "Alice Wong", 34, "Ride Operator");
        Staff bob = new Staff("1002", "Bob Chen", 41, "Safety Inspector");
        staff.put(alice.getStaffId(), alice);
        staff.put(bob.getStaffId(), bob);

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

    /** Two columns, so sixteen options do not scroll the log away. */
    private void printMenu() {
        System.out.println("\n---- Park Menu ----");
        System.out.printf("%-44s%s%n", "1.  List attractions and served counts", "9.  Remove an operator");
        System.out.printf("%-44s%s%n", "2.  Add a visitor to a queue", "10. Inspect a ride (pass / fail)");
        System.out.printf("%-44s%s%n", "3.  Run one cycle on an attraction", "11. Add a new attraction");
        System.out.printf("%-44s%s%n", "4.  View a waiting line", "12. Backup park to a file");
        System.out.printf("%-44s%s%n", "5.  View a visit history", "13. Restore park from a file");
        System.out.printf("%-44s%s%n", "6.  Add a new staff member", "14. Run all attractions concurrently");
        System.out.printf("%-44s%s%n", "7.  List staff members", "15. Show distinct visitor count");
        System.out.printf("%-44s%s%n", "8.  Assign an operator", "16. Inspect the toilet");
        System.out.println("0.  Exit");
    }

    /** Dispatches one option; every case is a single call into the model. */
    private void handle(int option) {
        switch (option) {
            case 1: park.reportAttractionCounts(); break;
            case 2: onAttraction(this::queueVisitor); break;
            case 3: onAttraction(Attraction::runCycle); break;
            case 4: onAttraction(Attraction::displayWaitingLine); break;
            case 5: onAttraction(this::showHistory); break;
            case 6: addStaff(); break;
            case 7:
                System.out.println("Staff roster (" + staff.size() + "):");
                staff.values().forEach(m -> System.out.println("  - " + m));
                break;
            case 8: onAttraction(this::assignOperator); break;
            case 9: onAttraction(Attraction::removeOperator); break;
            case 10: inspectRide(); break;
            case 11: addAttraction(); break;
            case 12: backup.backup(park, text("Backup file name: ")); break;
            case 13: restorePark(); break;
            case 14: runAllConcurrently(); break;
            case 15: park.reportDistinctVisitors(); break;
            case 16: inspectToilet(); break;
            case 0: System.out.println("Exiting console."); break;
            default: System.out.println("Unknown option.");
        }
    }

    /** Prompts for an attraction, then hands it to the chosen action. */
    private void onAttraction(Consumer<Attraction> action) {
        Attraction a = park.findById(text("Attraction ID: "));
        if (a == null) {
            System.out.println("No attraction with that ID.");
            return;
        }
        action.accept(a);
    }

    /** Option 2: types a visitor in and adds them to the chosen queue. */
    private void queueVisitor(Attraction a) {
        try {
            a.addToLine(new Visitor(text("Visitor ID (digits only): "),
                    text("Visitor name: "), number("Visitor age: ", 0, 120),
                    text("Ticket type: ")));
        } catch (IllegalArgumentException e) {
            System.out.println("Visitor not added: " + e.getMessage());
        }
    }

    /** Option 5: history in one of the three orderings the model offers. */
    private void showHistory(Attraction a) {
        System.out.println("1. Insertion order  2. By age  3. By name then ticket");
        switch (number("Choose order: ", 1, 3)) {
            case 2: a.displayHistoryByAge(); break;
            case 3: a.displayHistoryByNameThenTicket(); break;
            default: a.displayHistory();
        }
    }

    /** Option 6: adds a staff member, rejecting invalid details. */
    private void addStaff() {
        try {
            Staff member = new Staff(text("Staff ID (digits only): "), text("Staff name: "),
                    number("Staff age: ", 0, 120), text("Role: "));
            staff.put(member.getStaffId(), member);
            System.out.println("Staff added: " + member);
        } catch (IllegalArgumentException e) {
            System.out.println("Staff not added: " + e.getMessage());
        }
    }

    /** Option 8: attaches a roster member to the chosen attraction. */
    private void assignOperator(Attraction a) {
        Staff member = member();
        if (member != null) {
            a.assignOperator(member);
        }
    }

    /** Option 10: only a ride is inspectable; a show is refused with a reason. */
    private void inspectRide() {
        Attraction a = park.findById(text("Attraction ID: "));
        if (a == null) {
            System.out.println("No attraction with that ID.");
            return;
        }
        if (!(a instanceof Ride)) {
            System.out.println("Only rides can be inspected; " + a.getName()
                    + " is a " + a.getTypeLabel() + ".");
            return;
        }
        Staff inspector = member();
        if (inspector != null) {
            System.out.println("1. Pass  2. Fail");
            // Passed as an Inspectable, exactly like the toilet below.
            inspector.performInspection((Ride) a, number("Inspection result: ", 1, 2) == 1);
        }
    }

    /** Option 16: the toilet reaches the same staff method without an ancestor. */
    private void inspectToilet() {
        Staff inspector = member();
        if (inspector == null) {
            return;
        }
        System.out.println("1. Pass  2. Fail");
        inspector.performInspection(toilet, number("Inspection result: ", 1, 2) == 1);
        System.out.println("Toilet closed after the inspection? " + toilet.isClosed());
    }

    /** Option 11: registers a new ride or show with the park. */
    private void addAttraction() {
        System.out.println("1. Ride  2. Show");
        int type = number("Attraction type: ", 1, 2);
        String id = text("Attraction ID: ");
        String name = text("Attraction name: ");
        int batch = number("Batch size (visitors per cycle): ", 1, 100);
        try {
            Attraction created = (type == 1) ? new Ride(id, name, batch)
                    : new Show(id, name, batch);
            park.registerAttraction(created);
        } catch (IllegalArgumentException e) {
            System.out.println("Attraction not added: " + e.getMessage());
        }
    }

    /** Option 13: replaces the working park and rebuilds the roster from operators. */
    private void restorePark() {
        park = backup.restore(text("File name to restore: "));
        staff.clear();
        for (Attraction a : park.getAttractions().values()) {
            if (a.getOperator() != null) {
                staff.put(a.getOperator().getStaffId(), a.getOperator());
            }
        }
    }

    /** Option 14: every registered attraction runs on a thread pool. */
    private void runAllConcurrently() {
        List<Attraction> all = new ArrayList<>(park.getAttractions().values());
        if (all.isEmpty()) {
            System.out.println("No attractions to run.");
            return;
        }
        ConcurrentParkRunner runner = new ConcurrentParkRunner();
        runner.runConcurrently(all, 2);
        System.out.println("Concurrent run served total: " + runner.getParkServedTotal());
    }

    /** Prompts for a staff ID; reports and returns null when unknown. */
    private Staff member() {
        Staff member = staff.get(text("Staff ID: "));
        if (member == null) {
            System.out.println("No staff member with that ID.");
        }
        return member;
    }

    /** Reads a non-blank line, re-prompting while the field is empty. */
    private String text(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = in.nextLine().trim();
            if (!line.isEmpty()) {
                return line;
            }
            System.out.println("This field cannot be blank.");
        }
    }

    /** Reads an integer inside an inclusive range, re-prompting on bad input. */
    private int number(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            try {
                int value = Integer.parseInt(in.nextLine().trim());
                if (value >= min && value <= max) {
                    return value;
                }
                System.out.println("Please enter a number between " + min
                        + " and " + max + ".");
            } catch (NumberFormatException e) {
                System.out.println("That is not a valid number, try again.");
            }
        }
    }
}
