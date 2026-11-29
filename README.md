# PROG2004 Assessment 2 — Theme Park Management System

## Project layout

```
A2-jxie20/
├── src/
│   ├── AssignmentTwo.java      # main method, eight demo sections
│   ├── Staff.java              # Part 1: park employee
│   ├── Visitor.java             # Part 1: park visitor (Comparable, equals/hashCode)
│   ├── Inspectable.java        # Part 2: interface for anything inspectable
│   ├── Toilet.java              # Part 2: non-attraction inspectable facility
│   ├── Attraction.java         # Part 2/3/4/5: abstract base, shared queue & history
│   ├── Ride.java               # Part 2/5: inspectable ride, refuses on empty queue
│   ├── Show.java               # Part 2/5: runs even to an empty house
│   ├── Park.java                # Part 6: attraction registry + distinct visitor set
│   ├── ParkBackup.java          # Part 7: text-file backup / restore with error handling
│   └── ConcurrentParkRunner.java# Part 8: thread pool, latch, atomic total
└── README.md
```

## How to compile and run

```
javac src/*.java -d out
java -cp out AssignmentTwo
```

The console output is the only "window" into the system: every action prints a
clear log line.

## Design decisions and collection choices

| Concern | Choice | Why |
|---|---|---|
| Waiting line (Part 3) | `LinkedList` used as a FIFO `Queue` | Arrival order must be preserved, no fixed capacity; `Queue` gives `offer/poll` semantics. |
| Visit history (Part 4) | `ArrayList` | Grows without bound; duplicates are legitimate (same visitor served on several cycles). |
| Age ordering | `Visitor implements Comparable<Visitor>` | Natural ordering by age lives directly in the class (Part 1). |
| Name + age ordering | Lambda / `Comparator` in `displayHistoryByNameThenAge` | Independent of age; name first, age as tie-breaker. |
| Attraction lookup (Part 6) | `HashMap<id, Attraction>` | Single-step lookup by identifier. |
| Distinct visitors (Part 6) | `HashSet<Visitor>` | Repeats collapsed by `equals/hashCode` on visitor ID. |
| Backup I/O (Part 7) | `BufferedReader/BufferedWriter`, `finally` close | Text records one per line; missing/corrupt files reported, resources always released. |
| Concurrency (Part 8) | Fixed `ExecutorService` pool, `CountDownLatch`, `AtomicInteger` | Worker pool instead of hand-made threads; main waits for all; shared total stays race-free. |

## Validation and defensive design

- Constructors and setters reject blank names, negative ages, non-numeric IDs, blank
  ticket/role types and non-positive batch sizes with `IllegalArgumentException`, so
  an object can never enter an invalid state.
- Internal collections are never handed out live: the waiting line is returned as a
  copy, the history/registry/visitor set as unmodifiable views. Restore-time population
  goes through controlled `restoreWaitingVisitor`, `restoreHistoryVisitor` and
  `restoreCycleCount` methods instead of mutating internals from the backup layer.
- Backup record layout (Part 7):
  `A,<type>,<id>,<name>,<batchSize>,<cycleCount>,<operatorId>,<operatorName>,<operatorAge>,<operatorRole>`
  followed by `W,...` waiting visitors and `H,...` history visitors. After restore, the
  park-wide distinct visitor set is rebuilt from every restored history.

## OOP four pillars (to cover in the video)

- **Encapsulation**: private fields with controlled getters/setters and validation;
  internal collections are read-only externally (`Staff`, `Visitor`, `Attraction`,
  `Park`).
- **Abstraction**: `Attraction` hides shared queue/history machinery; `Inspectable`
  exposes only the inspection contract.
- **Inheritance**: `Ride` and `Show` extend `Attraction` and reuse its queue, history
  and cycle counting.
- **Polymorphism**: `runCycle()` rule differs by subclass; `Staff.performInspection`
  accepts any `Inspectable` (ride or toilet).

## Version control history

Commits are ordered to show incremental progress:

1. `chore` — project scaffold, README, gitignore
2. `feat(part1)` — Staff and Visitor modelling
3. `feat(part2)` — Attraction hierarchy, Inspectable, Ride/Show/Toilet
4. `feat(part6)` — Park registry (HashMap) and distinct visitors (HashSet)
5. `feat(part7)` — CSV backup/restore with error handling
6. `feat(part8)` — concurrent runner with pool, latch, atomic total
7. `demo` — eight-part main simulation in `AssignmentTwo`

## GenAI declaration

I acknowledge that I have not knowingly used GenAI to write the code or comments in
this submission.
