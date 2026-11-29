import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Backs a park up to a text file and restores it on restart.
 *
 * Part 7: one record per line, comma-separated. The format is:
 *   A,<type>,<id>,<name>,<batchSize>,<cycleCount>,<operatorId>,<operatorName>,<operatorAge>,<operatorRole>
 *   W,<attractionId>,<visitorId>,<name>,<age>,<ticketType>
 *   H,<attractionId>,<visitorId>,<name>,<age>,<ticketType>
 *
 * File-missing, unreadable, malformed-line and IO problems are reported clearly
 * instead of crashing; readers/writers are released by try-with-resources so
 * they are always closed.
 */
public class ParkBackup {

    private static final String DELIMITER = ",";

    /**
     * Writes the park's attractions, operators, waiting visitors and history to file.
     *
     * @param park     the park to back up
     * @param fileName destination file path
     */
    public void backup(Park park, String fileName) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(fileName))) {
            for (Attraction a : park.getAttractions().values()) {
                Staff op = a.getOperator();
                String opId = op == null ? "" : op.getStaffId();
                String opName = op == null ? "" : op.getName();
                String opAge = op == null ? "" : String.valueOf(op.getAge());
                String opRole = op == null ? "" : op.getRole();

                writer.write("A" + DELIMITER + a.getTypeLabel() + DELIMITER
                        + a.getAttractionId() + DELIMITER + a.getName()
                        + DELIMITER + a.getBatchSize() + DELIMITER
                        + a.getCycleCount() + DELIMITER + opId
                        + DELIMITER + opName + DELIMITER + opAge + DELIMITER
                        + opRole);
                writer.newLine();

                for (Visitor v : a.getWaitingLine()) {
                    writer.write("W" + DELIMITER + a.getAttractionId() + DELIMITER
                            + v.getVisitorId() + DELIMITER + v.getName()
                            + DELIMITER + v.getAge() + DELIMITER
                            + v.getTicketType());
                    writer.newLine();
                }
                for (Visitor v : a.getVisitHistory()) {
                    writer.write("H" + DELIMITER + a.getAttractionId() + DELIMITER
                            + v.getVisitorId() + DELIMITER + v.getName()
                            + DELIMITER + v.getAge() + DELIMITER
                            + v.getTicketType());
                    writer.newLine();
                }
            }
            System.out.println("[Backup] Park saved to '" + fileName + "'.");
        } catch (IOException e) {
            System.out.println("[Backup] Failed to write '" + fileName
                    + "': " + e.getMessage());
        }
    }

    /**
     * Reads a backup file and rebuilds a fresh park. Malformed lines are skipped and
     * reported; a missing file produces an empty park with a clear message. After
     * loading, the park-wide distinct visitor set is rebuilt from every history.
     *
     * @param fileName source file path
     * @return restored park (never null, but may be empty)
     */
    public Park restore(String fileName) {
        Park restored = new Park("Restored Park");
        File file = new File(fileName);

        if (!file.exists()) {
            System.out.println("[Restore] File '" + fileName
                    + "' is missing; restored park is empty.");
            return restored;
        }

        int badLines = 0;
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                try {
                    processLine(line, restored);
                } catch (IllegalArgumentException | ArrayIndexOutOfBoundsException e) {
                    badLines++;
                    System.out.println("[Restore] Skipped malformed line: '"
                            + line + "' (" + e.getMessage() + ")");
                }
            }

            // Rebuild the park-wide distinct visitor set from restored histories.
            for (Attraction a : restored.getAttractions().values()) {
                for (Visitor v : a.getVisitHistory()) {
                    restored.addDistinctVisitor(v);
                }
            }

            System.out.println("[Restore] Park loaded from '" + fileName
                    + "'. Bad lines skipped: " + badLines + ".");
        } catch (IOException e) {
            System.out.println("[Restore] Could not read '" + fileName
                    + "': " + e.getMessage());
        }
        return restored;
    }

    /**
     * Parses one backup line and applies it to the restored park.
     *
     * @param line     raw line from the file
     * @param restored park being rebuilt
     */
    private void processLine(String line, Park restored) {
        String[] parts = line.split(DELIMITER, -1);
        String recordType = parts[0];

        switch (recordType) {
            case "A": {
                if (parts.length < 10) {
                    throw new IllegalArgumentException("attraction record too short");
                }
                String type = parts[1];
                String id = parts[2];
                String name = parts[3];
                int batchSize = Integer.parseInt(parts[4]);
                int cycleCount = Integer.parseInt(parts[5]);
                Attraction attraction;
                if ("Ride".equals(type)) {
                    attraction = new Ride(id, name, batchSize);
                } else if ("Show".equals(type)) {
                    attraction = new Show(id, name, batchSize);
                } else {
                    throw new IllegalArgumentException("unknown type: " + type);
                }
                restored.registerAttraction(attraction);
                attraction.restoreCycleCount(cycleCount);

                if (!parts[6].isEmpty()) {
                    Staff op = new Staff(parts[6], parts[7],
                            Integer.parseInt(parts[8]), parts[9]);
                    attraction.assignOperator(op);
                }
                break;
            }
            case "W":
            case "H": {
                if (parts.length < 6) {
                    throw new IllegalArgumentException("visitor record too short");
                }
                String attractionId = parts[1];
                Visitor v = new Visitor(parts[2], parts[3],
                        Integer.parseInt(parts[4]), parts[5]);
                Attraction attraction = restored.findById(attractionId);
                if (attraction == null) {
                    throw new IllegalArgumentException("attraction not found: "
                            + attractionId);
                }
                if ("W".equals(recordType)) {
                    attraction.restoreWaitingVisitor(v);
                } else {
                    attraction.restoreHistoryVisitor(v);
                }
                break;
            }
            default:
                throw new IllegalArgumentException("unknown record type: "
                        + recordType);
        }
    }

    /**
     * Compares two parks for demonstration: attraction count, operator, cycle count,
     * and visitor queue/history sizes plus per-visitor detail equality.
     *
     * @param expected original park
     * @param actual   restored park
     */
    public void compareParks(Park expected, Park actual) {
        Map<String, Attraction> a = expected.getAttractions();
        Map<String, Attraction> b = actual.getAttractions();

        System.out.println("[Restore] Comparison: original attractions="
                + a.size() + ", restored attractions=" + b.size());

        for (String id : a.keySet()) {
            Attraction ea = a.get(id);
            Attraction ra = b.get(id);
            if (ra == null) {
                System.out.println("  - " + id + ": MISSING in restored park.");
                continue;
            }
            boolean opMatch = (ea.getOperator() == null && ra.getOperator() == null)
                    || (ea.getOperator() != null && ra.getOperator() != null
                        && ea.getOperator().equals(ra.getOperator()));
            boolean cyclesMatch = ea.getCycleCount() == ra.getCycleCount();
            boolean waitingMatch = detailMatch(ea.getWaitingLine(), ra.getWaitingLine());
            boolean historyMatch = detailMatch(ea.getVisitHistory(), ra.getVisitHistory());

            System.out.println("  - " + ea.getName() + ": waiting "
                    + ea.getWaitingLine().size() + " -> "
                    + ra.getWaitingLine().size() + " (detail match=" + waitingMatch
                    + "); history " + ea.getVisitHistory().size() + " -> "
                    + ra.getVisitHistory().size() + " (detail match=" + historyMatch
                    + "); operator match=" + opMatch + "; cycles match="
                    + cyclesMatch);
        }

        System.out.println("[Restore] Distinct visitors: original="
                + expected.distinctVisitorCount() + ", restored="
                + actual.distinctVisitorCount() + ", match="
                + (expected.distinctVisitorCount() == actual.distinctVisitorCount()));
    }

    /**
     * Compares two visitor sequences element by element using visitor equality.
     *
     * @param expected source sequence
     * @param actual   restored sequence
     * @return true if sizes match and every pair equals
     */
    private boolean detailMatch(Iterable<Visitor> expected, Iterable<Visitor> actual) {
        List<Visitor> e = new ArrayList<>();
        List<Visitor> r = new ArrayList<>();
        expected.forEach(e::add);
        actual.forEach(r::add);
        if (e.size() != r.size()) {
            return false;
        }
        for (int i = 0; i < e.size(); i++) {
            if (!e.get(i).equals(r.get(i))) {
                return false;
            }
        }
        return true;
    }
}
