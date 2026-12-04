import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Scanner;

/**
 * Main entry point for PROG2004 Assessment 2: the theme park management system.
 *
 * The eight scripted parts of the brief print in order and need no keyboard input.
 * That output is the assessed demonstration. When the program is started with no
 * argument it then hands over to {@link ParkConsole}, an optional menu that drives
 * the same model by hand; passing the single word {@code demo} skips the menu and
 * ends the program, so a run that must not wait for a keystroke can be had too.
 *
 * There is no GUI: the console log is the only window into the running system.
 */
public class AssignmentTwo {

    /**
     * Program entry point: the eight scripted parts, then the interactive menu.
     *
     * @param args optional single word {@code demo} to stop after the scripted parts
     */
    public static void main(String[] args) {
        runScriptedDemonstration();
        System.out.println("\n========== DEMONSTRATION COMPLETE ==========");

        if (args != null && args.length > 0 && args[0].trim().equalsIgnoreCase("demo")) {
            System.out.println("Scripted-only run requested; the interactive console was skipped.");
            return;
        }

        // The assessed output is already on screen, so the same park can now be driven
        // by hand. The scanner is closed when the session ends, whether the user typed
        // 0 or the input stream ran out.
        System.out.println("The same model is now yours to drive by hand.");
        try (Scanner scanner = new Scanner(System.in)) {
            new ParkConsole(scanner).start();
        }
    }

    /**
     * The submitted demonstration: the eight parts of the brief, in order.
     *
     * Every action prints a clear log line to the console; the method finishes on its
     * own and never reads keyboard input.
     */
    private static void runScriptedDemonstration() {

        // ================================================================
        // PART 1 - Modelling the park's people
        // ================================================================
        System.out.println("\n========== PART 1: PEOPLE ==========");

        Staff alice = new Staff("1001", "Alice Wong", 34, "Ride Operator");
        Staff bob = new Staff("1002", "Bob Chen", 41, "Safety Inspector");
        System.out.println("Staff created:");
        System.out.println("  " + alice);
        System.out.println("  " + bob);

        Visitor v1 = new Visitor("2001", "Grace", 28, "Adult");
        Visitor v2 = new Visitor("2002", "Henry", 12, "Child");
        Visitor v3 = new Visitor("2003", "Ivy", 45, "Senior");
        Visitor v4 = new Visitor("2004", "Jack", 7, "Child");

        List<Visitor> visitors = new ArrayList<>();
        visitors.add(v1);
        visitors.add(v2);
        visitors.add(v3);
        visitors.add(v4);

        System.out.println("\nVisitors before sorting:");
        for (Visitor v : visitors) {
            System.out.println("  " + v);
        }

        Collections.sort(visitors); // Comparable: age ascending
        System.out.println("\nVisitors sorted by age:");
        for (Visitor v : visitors) {
            System.out.println("  " + v);
        }

        // Equality check: two references to the same person are equal by ID.
        Visitor duplicate = new Visitor("2001", "Grace", 28, "Adult");
        System.out.println("\nEquality check: v1 equals duplicate? "
                + v1.equals(duplicate));

        // ================================================================
        // PART 2 - Modelling the park's attractions
        // ================================================================
        System.out.println("\n========== PART 2: ATTRACTIONS ==========");

        Ride coaster = new Ride("R301", "Thunder Coaster", 4);
        Show parade = new Show("S401", "Evening Parade", 10);
        Toilet restroom = new Toilet("T501", "Main Street Toilet");

        System.out.println("Created: " + coaster);
        System.out.println("Created: " + parade);
        System.out.println("Created: " + restroom);

        coaster.assignOperator(alice);
        parade.assignOperator(bob);

        System.out.println("\nRemoving operator from the show:");
        parade.removeOperator();
        parade.assignOperator(bob);

        // One staff method, two unrelated types: the ride and the toilet are both
        // inspectable, so performInspection works on either without knowing which.
        System.out.println("\nInspecting a ride:");
        bob.performInspection(coaster, true);
        System.out.println("Coaster closed after inspection? " + coaster.isClosed());

        System.out.println("\nInspecting a toilet through the same method:");
        System.out.println("Toilet closed before inspection? " + restroom.isClosed());
        bob.performInspection(restroom, false);
        System.out.println("Toilet closed after inspection? " + restroom.isClosed());

        // ================================================================
        // PART 3 - The waiting line
        // ================================================================
        System.out.println("\n========== PART 3: WAITING LINE ==========");

        Ride carousel = new Ride("R302", "Merry Go Round", 3);
        carousel.assignOperator(alice);

        carousel.addToLine(v1);
        carousel.addToLine(v2);
        carousel.addToLine(v3);

        carousel.displayWaitingLine();

        System.out.println("\nRemoving the next visitor to serve:");
        carousel.removeNextVisitor();
        carousel.displayWaitingLine();

        // ================================================================
        // PART 4 - The visit history
        // ================================================================
        System.out.println("\n========== PART 4: VISIT HISTORY ==========");

        Show magicShow = new Show("S402", "Magic Show", 5);
        magicShow.assignOperator(bob);

        magicShow.recordHistory(v4);
        magicShow.recordHistory(v2);
        magicShow.recordHistory(v1);
        magicShow.recordHistory(v3);

        System.out.println("\nIs v2 already in history? " + magicShow.hasVisited(v2));
        System.out.println("Is a stranger in history? "
                + magicShow.hasVisited(new Visitor("2099", "Nobody", 30)));
        System.out.println("History count: " + magicShow.historyCount());

        System.out.println("\nHistory in insertion order:");
        magicShow.displayHistory();

        System.out.println("\nHistory ordered by age:");
        magicShow.displayHistoryByAge();

        System.out.println("\nHistory ordered by name then ticket type:");
        magicShow.displayHistoryByNameThenTicket();

        // ================================================================
        // PART 5 - Operating an attraction
        // ================================================================
        System.out.println("\n========== PART 5: OPERATING ==========");

        Ride fastRide = new Ride("R303", "Free Fall", 2);
        Show stageShow = new Show("S403", "Stage Show", 4);

        fastRide.assignOperator(alice);
        stageShow.assignOperator(bob);

        // Cycle counts before anything runs, so the after count at the end of this
        // section can be compared against a matching "before" figure.
        System.out.println("Cycle counts before running: fastRide="
                + fastRide.getCycleCount() + ", stageShow="
                + stageShow.getCycleCount());

        // Refusal cases for the ride.
        System.out.println("\n- Ride with an empty queue:");
        fastRide.runCycle();

        System.out.println("\n- Ride with no operator assigned:");
        fastRide.removeOperator();
        fastRide.runCycle();
        fastRide.assignOperator(alice);

        System.out.println("\n- Ride closed for inspection:");
        fastRide.closeForInspection();
        fastRide.addToLine(v1);
        fastRide.runCycle();
        fastRide.reopenAfterInspection();

        System.out.println("\n- Ride with visitors waiting:");
        fastRide.addToLine(v2);
        fastRide.addToLine(v3);
        fastRide.addToLine(v4);
        fastRide.runCycle();
        fastRide.displayWaitingLine();
        fastRide.displayHistory();

        System.out.println("\n- Show running to an empty house:");
        stageShow.runCycle();

        System.out.println("\n- Show with visitors:");
        stageShow.addToLine(v1);
        stageShow.addToLine(v2);
        stageShow.runCycle();
        stageShow.displayHistory();

        System.out.println("\nCycle counts: fastRide=" + fastRide.getCycleCount()
                + ", stageShow=" + stageShow.getCycleCount());

        // ================================================================
        // PART 6 - Managing the park
        // ================================================================
        System.out.println("\n========== PART 6: PARK MANAGEMENT ==========");

        Park park = new Park("Sunnyvale Park");
        park.registerAttraction(coaster);
        park.registerAttraction(carousel);
        park.registerAttraction(magicShow);
        park.registerAttraction(fastRide);
        park.registerAttraction(stageShow);

        Attraction lookedUp = park.findById("R303");
        if (lookedUp == null) {
            System.out.println("[Park] No attraction found with id 'R303'.");
        } else {
            System.out.println("[Park] Looked up id 'R303' -> " + lookedUp);
        }

        // The magic show was populated directly through recordHistory in Part 4;
        // run one cycle here so its cycle count is non-zero in the park report.
        magicShow.runCycle();

        park.reportAttractionCounts();
        park.reportDistinctVisitors();

        // ================================================================
        // PART 7 - Backing up and restoring the park
        // ================================================================
        System.out.println("\n========== PART 7: BACKUP / RESTORE ==========");

        ParkBackup backup = new ParkBackup();
        String backupFile = "park_backup.csv";

        // Build a source park with waiting and served visitors.
        Park source = new Park("Backup Source");
        Ride backupRide = new Ride("R901", "Backup Coaster", 3);
        Show backupShow = new Show("S901", "Backup Show", 6);
        backupRide.assignOperator(alice);
        backupShow.assignOperator(bob);
        source.registerAttraction(backupRide);
        source.registerAttraction(backupShow);

        backupRide.addToLine(v1);
        backupRide.addToLine(v2);
        backupRide.recordHistory(v3);
        backupShow.addToLine(v4);
        backupShow.recordHistory(v1);
        backupShow.recordHistory(v2);

        backup.backup(source, backupFile);

        System.out.println("\nRestoring into a fresh park:");
        Park restored = backup.restore(backupFile);
        backup.compareParks(source, restored);

        // Missing file gracefully handled.
        System.out.println("\nRestoring from a missing file:");
        backup.restore("does_not_exist.csv");

        // Mixed file: some valid lines interspersed with malformed ones. The bad
        // lines must be skipped while the valid attractions/visitors still load.
        System.out.println("\nRestoring from a mixed valid/corrupted file:");
        try (java.io.PrintWriter badWriter = new java.io.PrintWriter("corrupted.csv")) {
            // Bad line first: a visitor whose attraction has not been read yet must
            // still resolve, because attractions are restored in a pass of their own.
            badWriter.println("W,R777,2010,Cleo,9,Child");
            // Valid attraction: Ride R777, batch 3, 1 cycle, operator 1001 Alice 34
            badWriter.println("A,Ride,R777,Surviving Ride,3,1,1001,Alice,34,Ride Operator");
            // Bad line: unknown record type.
            badWriter.println("X,999,not-a-record");
            // Bad line: unknown attraction type.
            badWriter.println("A,UnknownType,R778,Weird,abc,1,1002,Bob,41,Inspector");
            // Bad line: non-numeric batch size.
            badWriter.println("A,Ride,R779,Bad Batch,abc,0,1001,Alice,34,Ride Operator");
        } catch (java.io.IOException e) {
            System.out.println("[Restore] Could not prepare corrupted file: "
                    + e.getMessage());
        }
        Park corrupted = backup.restore("corrupted.csv");
        System.out.println("Restored after corruption check: "
                + corrupted.getAttractions().size() + " attraction(s) kept.");
        corrupted.reportAttractionCounts();
        // The visitor line was stored before its attraction; it must still be here.
        Attraction survived = corrupted.findById("R777");
        if (survived != null) {
            survived.displayWaitingLine();
        }

        // ================================================================
        // PART 8 - Running the park concurrently
        // ================================================================
        System.out.println("\n========== PART 8: CONCURRENT RUN ==========");

        Park concurrentPark = new Park("Concurrent Park");
        Ride raceRide = new Ride("R801", "Racing Coaster", 2);
        Show nightShow = new Show("S801", "Night Show", 5);
        raceRide.assignOperator(alice);
        nightShow.assignOperator(bob);

        raceRide.addToLine(v1);
        raceRide.addToLine(v2);
        raceRide.addToLine(v3);
        raceRide.addToLine(v4);
        nightShow.addToLine(v1);
        nightShow.addToLine(v3);

        concurrentPark.registerAttraction(raceRide);
        concurrentPark.registerAttraction(nightShow);

        ConcurrentParkRunner runner = new ConcurrentParkRunner();
        List<Attraction> toRun = new ArrayList<>();
        toRun.add(raceRide);
        toRun.add(nightShow);

        runner.runConcurrently(toRun, 3);

        System.out.println("\nFinal park-wide visitors served: "
                + runner.getParkServedTotal());
    }
}
