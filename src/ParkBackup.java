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
 * instead of crashing; readers/writers are released by try-with-resources so they
 * are always closed. Loading happens in two passes over the records — every
 * attraction first, then every waiting/history visitor — so the order the lines
 * happen to sit in the file cannot break the restore.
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
     * Reads a backup file and rebuilds a fresh park. A missing file produces an empty
     * park with a clear message; a malformed line is skipped and reported so one bad
     * record cannot cost the rest of the park's data.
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

        List<String> attractionRecords = new ArrayList<>();
        List<String> visitorRecords = new ArrayList<>();
        List<String> unknownRecords = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String record = line.trim();
                if (record.isEmpty()) {
                    continue;
                }
                String type = recordTypeOf(record);
                if ("A".equals(type)) {
                    attractionRecords.add(record);
                } else if ("W".equals(type) || "H".equals(type)) {
                    visitorRecords.add(record);
                } else {
                    unknownRecords.add(record);
                }
            }
        } catch (IOException e) {
            System.out.println("[Restore] Could not read '" + fileName
                    + "': " + e.getMessage());
            return restored;
        }

        int badLines = 0;
        // Pass 1: attractions, so every visitor record below has something to attach to.
        for (String record : attractionRecords) {
            badLines += applyRecord(record, restored);
        }
        // Pass 2: visitors still waiting, then visitors already served.
        for (String record : visitorRecords) {
            badLines += applyRecord(record, restored);
        }
        // Pass 3: anything that is not a record this program wrote.
        for (String record : unknownRecords) {
            badLines++;
            System.out.println("[Restore] Skipped unknown record: '" + record + "'");
        }

        System.out.println("[Restore] Park loaded from '" + fileName + "': "
                + restored.getAttractions().size() + " attraction(s), "
                + badLines + " bad line(s) skipped.");
        return restored;
    }

    /**
     * Applies one record, converting a parsing failure into a report plus a count.
     *
     * @param record   one non-blank line from the file
     * @param restored park being rebuilt
     * @return 0 if the record was applied, 1 if it was skipped
     */
    private int applyRecord(String record, Park restored) {
        try {
            processLine(record, restored);
            return 0;
        } catch (IllegalArgumentException | ArrayIndexOutOfBoundsException e) {
            System.out.println("[Restore] Skipped malformed line: '" + record
                    + "' (" + e.getMessage() + ")");
            return 1;
        }
    }

    /**
     * @param record one non-blank line
     * @return the leading record-type field, e.g. "A", "W" or "H"
     */
    private String recordTypeOf(String record) {
        int comma = record.indexOf(DELIMITER);
        return (comma < 0) ? record : record.substring(0, comma);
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
                if (cycleCount < 0) {
                    throw new IllegalArgumentException("negative cycle count");
                }
                Staff operator = null;
                if (!parts[6].isEmpty()) {
                    operator = new Staff(parts[6], parts[7],
                            Integer.parseInt(parts[8]), parts[9]);
                }
                Attraction attraction;
                if ("Ride".equals(type)) {
                    attraction = new Ride(id, name, batchSize);
                } else if ("Show".equals(type)) {
                    attraction = new Show(id, name, batchSize);
                } else {
                    throw new IllegalArgumentException("unknown type: " + type);
                }
                // Everything on the line has parsed by now, so registering cannot leave
                // a half-restored attraction behind when a later field turns out to be bad.
                restored.registerAttraction(attraction);
                attraction.restoreCycleCount(cycleCount);
                if (operator != null) {
                    attraction.assignOperator(operator);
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
     * Compares two parks for demonstration: attraction count, operator details,
     * cycle count, and the full visitor details of each queue and history.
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
            boolean opMatch = sameStaff(ea.getOperator(), ra.getOperator());
            boolean cyclesMatch = ea.getCycleCount() == ra.getCycleCount();
            boolean waitingMatch = detailMatch(ea.getWaitingLine(), ra.getWaitingLine());
            boolean historyMatch = detailMatch(ea.getVisitHistory(), ra.getVisitHistory());

            System.out.println("  - " + ea.getName() + " (" + id + ")");
            System.out.println("      operator: " + ea.getOperator()
                    + " -> " + ra.getOperator() + " (match=" + opMatch + ")");
            System.out.println("      cycles: " + ea.getCycleCount() + " -> "
                    + ra.getCycleCount() + " (match=" + cyclesMatch + ")");
            System.out.println("      waiting: " + expand(ea.getWaitingLine())
                    + " -> " + expand(ra.getWaitingLine())
                    + " (match=" + waitingMatch + ")");
            System.out.println("      history: " + expand(ea.getVisitHistory())
                    + " -> " + expand(ra.getVisitHistory())
                    + " (match=" + historyMatch + ")");
        }

        System.out.println("[Restore] Distinct visitors: original="
                + expected.distinctVisitorCount() + ", restored="
                + actual.distinctVisitorCount() + ", match="
                + (expected.distinctVisitorCount() == actual.distinctVisitorCount()));
    }

    /**
     * Compares two visitor sequences element by element on every field, not just the
     * ID that {@link Visitor#equals(Object)} looks at, so a restore that lost a name
     * or an age cannot pass as a match.
     *
     * @param expected source sequence
     * @param actual   restored sequence
     * @return true if sizes match and every pair matches in all details
     */
    private boolean detailMatch(Iterable<Visitor> expected, Iterable<Visitor> actual) {
        List<Visitor> e = new ArrayList<>();
        List<Visitor> r = new ArrayList<>();
        for (Visitor v : expected) {
            e.add(v);
        }
        for (Visitor v : actual) {
            r.add(v);
        }
        if (e.size() != r.size()) {
            return false;
        }
        for (int i = 0; i < e.size(); i++) {
            if (!sameVisitor(e.get(i), r.get(i))) {
                System.out.println("      mismatch at position " + i + ": expected "
                        + e.get(i) + " but found " + r.get(i));
                return false;
            }
        }
        return true;
    }

    /**
     * @return true if both visitors carry the same ID, name, age and ticket type
     */
    private boolean sameVisitor(Visitor first, Visitor second) {
        return first.getVisitorId().equals(second.getVisitorId())
                && first.getName().equals(second.getName())
                && first.getAge() == second.getAge()
                && first.getTicketType().equals(second.getTicketType());
    }

    /**
     * @return true if both staff members carry the same ID, name, age and role
     */
    private boolean sameStaff(Staff first, Staff second) {
        if (first == null || second == null) {
            return first == second;
        }
        return first.getStaffId().equals(second.getStaffId())
                && first.getName().equals(second.getName())
                && first.getAge() == second.getAge()
                && first.getRole().equals(second.getRole());
    }

    /**
     * @return compact "name#id" listing of a visitor sequence, for the comparison log
     */
    private String expand(Iterable<Visitor> visitors) {
        StringBuilder text = new StringBuilder("[");
        boolean first = true;
        for (Visitor v : visitors) {
            if (!first) {
                text.append(", ");
            }
            text.append(v.getName()).append('#').append(v.getVisitorId());
            first = false;
        }
        return text.append(']').toString();
    }
}
