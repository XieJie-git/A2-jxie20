# PROG2004 Assessment 2 — Theme Park Management System

A Java backbone for a theme park's attraction and visitor management: staff operate
attractions, visitors queue for and take part in them, the park serves visitors in
cycles, saves and restores its state, and runs several attractions at once. There is
no GUI — the console log is the only window into the running system.

## Project layout

```
A2-jxie20/
├── src/
│   ├── AssignmentTwo.java       # main method: the eight scripted parts, then the menu
│   ├── ParkConsole.java         # beyond the brief: opt-in Scanner menu, no model logic
│   ├── Staff.java               # Part 1: park employee, performs inspections
│   ├── Visitor.java             # Part 1: park visitor (Comparable, equals/hashCode)
│   ├── Inspectable.java         # Part 2: interface for anything inspectable
│   ├── InspectionRecord.java    # Part 2: closed/last-result state shared by Ride & Toilet
│   ├── Toilet.java              # Part 2: non-attraction inspectable facility
│   ├── Attraction.java          # Part 2/3/4/5: abstract base, shared queue & history
│   ├── Ride.java                # Part 2/5: inspectable ride, refuses on empty queue
│   ├── Show.java                # Part 2/5: runs even to an empty house
│   ├── Park.java                # Part 6: attraction registry + distinct visitor union
│   ├── ParkBackup.java          # Part 7: text-file backup / restore with error handling
│   └── ConcurrentParkRunner.java# Part 8: thread pool, invokeAll, atomic total
└── README.md
```

## How to compile and run

```
javac -d out src/*.java
```

One entry point, one run that shows both halves of the submission:

```
java -cp out AssignmentTwo        # eight scripted parts, then the interactive menu
java -cp out AssignmentTwo demo   # eight scripted parts only, no keyboard input
```

`AssignmentTwo` is the submission's demonstration: it prints all eight parts first,
so the assessed output is complete and on screen, then hands the same model to the
console so it can be driven by hand — typing `0` leaves the program. The single word
`demo` stops after the scripted parts for a run that must never wait for a keystroke;
a run with input exhausted also leaves the console cleanly instead of throwing.

### Beyond the brief: an interactive console

The brief asks for a scripted demonstration with no user interface, and that is what
the first eight sections of `AssignmentTwo` are. On top of it I added one thing of my
own: a console menu that drives the same backbone by hand, so the model can be
exercised past the fixed script — running another cycle, inspecting the toilet,
saving and restoring the park, and so on.

It is an enhancement, not a replacement, and it is kept out of the submission class:
`AssignmentTwo` is the eight parts plus a twenty-line `main`, about 340 lines in all,
while the menu lives in `ParkConsole` (~280 lines). `AssignmentTwo` still prints all
eight parts and none of the model classes were changed to accommodate the menu. The
console uses nothing the eight parts do not already use: `Scanner` for input, the same
model classes, and `ParkBackup` for save and restore.

`ParkConsole` is a thin layer over those classes with no business logic of its own.
It supports: listing attractions and served counts, adding a visitor to a queue,
running one cycle, viewing a queue or history (three orderings), adding and listing
staff, assigning or removing an operator, inspecting a ride, inspecting the toilet,
adding a ride or show, backup, restore, running all attractions concurrently, and the
distinct visitor count.

Two points worth noting:

- Inspection is driven through one method, `Staff.performInspection(Inspectable, boolean)`.
  The ride and the toilet reach it without sharing an ancestor.
- Malformed menu input is re-prompted, and an exhausted input stream ends the session
  cleanly instead of throwing.

## Design decisions and collection choices

| Concern | Choice | Why |
|---|---|---|
| Waiting line (Part 3) | `LinkedList` used as a FIFO `Queue` | Arrival order must be preserved and there is no fixed capacity; `Queue` gives `offer`/`poll` semantics. `ArrayList` would make removal from the front O(n) and a `Set` would lose the order. |
| Visit history (Part 4) | `ArrayList` | Grows without bound; duplicates are legitimate because the same visitor may be served on several cycles. A `Set` would wrongly collapse them. |
| Age ordering | `Visitor implements Comparable<Visitor>` | The natural ordering by age belongs in the class itself (Part 1). |
| Name + ticket ordering | External `Comparator` | A second ordering, fully independent of age, kept out of the model class; name first, ticket type as the tie-breaker. Written as an anonymous class so the comparison logic is visible in place. |
| Attraction lookup (Part 6) | `HashMap<String, Attraction>` | Single-step lookup by identifier instead of scanning every attraction. |
| Distinct visitors (Part 6) | `HashSet<Visitor>` union over all histories | Repeats collapse through `equals`/`hashCode`, which compare visitor ID. The union is recomputed from live histories, so no separate set can drift out of sync. |
| Backup I/O (Part 7) | `BufferedReader`/`BufferedWriter`, try-with-resources | One record per line, comma separated; malformed lines reported and skipped; resources closed by the try-with-resources statement whether or not an exception is thrown. |
| Concurrency (Part 8) | Fixed `ExecutorService` pool, `invokeAll`, `AtomicInteger` | Work is handed to a pool of worker threads instead of hand-started threads; `invokeAll` returns only when every task has finished, so the main thread can report afterwards; the shared total is atomic because a plain `int +=` would lose updates. |

## Validation and defensive design

- Constructors and setters reject blank names, negative ages, non-numeric IDs, blank
  ticket/role types and non-positive batch sizes with `IllegalArgumentException`, so an
  object can never enter an invalid state.
- Internal collections are never handed out live: the waiting line is returned as a
  copy, the history/registry/visitor set as unmodifiable views. Restore-time population
  goes through controlled `restoreWaitingVisitor`, `restoreHistoryVisitor` and
  `restoreCycleCount` methods instead of mutating internals from the backup layer.
- `Attraction` is abstract, so a "generic attraction" that is neither ride nor show
  cannot be created.
- Nothing in `Attraction` knows about inspections: the closed flag and the last outcome
  live in `InspectionRecord`, which `Ride` and `Toilet` each hold and delegate to.
  That keeps the "closed while being inspected" rule in one place without forcing a
  show to carry state it can never use.
- Backup record layout (Part 7):
  `A,<type>,<id>,<name>,<batchSize>,<cycleCount>,<operatorId>,<operatorName>,<operatorAge>,<operatorRole>`
  followed by `W,...` waiting visitors and `H,...` history visitors.
- Restore reads every attraction record before any visitor record, so a file whose
  lines are out of order still loads. A missing file yields an empty park; a malformed
  line is reported and skipped while the rest of the park is kept.
- `compareParks` checks the restored park against the original field by field — ID,
  name, age and ticket type for visitors, ID/name/age/role for the operator — rather
  than relying on `Visitor.equals`, which only compares IDs.

## OOP four pillars (to cover in the video)

- **Encapsulation**: private fields with validating setters; internal collections
  exposed only as copies or unmodifiable views (`Staff`, `Visitor`, `Attraction`, `Park`).
- **Abstraction**: `Attraction` hides the queue/history machinery behind a single
  `runCycle()`; `Inspectable` exposes only what an inspection needs, not how an
  attraction runs.
- **Inheritance**: `Ride` and `Show` extend `Attraction` and reuse its waiting line,
  history and cycle counting, overriding only the go/no-go rule.
- **Polymorphism**: `runCycle()` behaves per subclass; `Staff.performInspection` accepts
  any `Inspectable`, so one method serves a ride and a toilet.

## Version control

The project is kept in a GitHub repository with descriptive commit messages, so the
history shows how the system grew part by part.
