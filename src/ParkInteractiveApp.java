import java.util.Scanner;

/**
 * Interactive entry point for the theme park system.
 *
 * The assessed demonstration lives in {@link AssignmentTwo#main(String[])}, which
 * runs the eight scripted parts and then finishes without waiting for keyboard
 * input. This class is a separate, optional entry point that starts the same model
 * through {@link ParkConsole}, for showing the system being driven by hand.
 *
 * Running it is a choice, so the marked program can never appear to hang:
 *   java -cp out AssignmentTwo        scripted demonstration, no input needed
 *   java -cp out ParkInteractiveApp   interactive console
 *
 * The scanner is closed by the try-with-resources statement when the session ends,
 * whether the user typed 0 or the input stream ran out.
 */
public class ParkInteractiveApp {

    /**
     * Starts the interactive console.
     *
     * @param args not used
     */
    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in)) {
            new ParkConsole(scanner).start();
        }
    }
}
