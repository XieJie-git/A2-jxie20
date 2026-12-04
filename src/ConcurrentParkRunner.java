import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Runs several attractions concurrently and keeps a single park-wide tally.
 *
 * Part 8:
 *  - A fixed thread pool hands each attraction's cycles to a worker thread instead
 *    of starting a thread by hand.
 *  - {@code invokeAll} blocks until every submitted task has finished, which is how
 *    the main thread knows all attractions are done before it reports the total.
 *  - The shared served-visitor total is an {@link AtomicInteger}: several worker
 *    threads add to the same variable, and a plain {@code int} with {@code count += n}
 *    would lose updates whenever two threads interleave between read and write.
 *  - Each attraction is run by exactly one task, so its own queue and history are
 *    only ever touched by one thread; only the park-wide total is shared.
 */
public class ConcurrentParkRunner {

    /** Pause between cycles so that the overlap between attractions is visible. */
    private static final long CYCLE_PAUSE_MS = 60L;

    /** Park-wide total of visitors served across all attractions (thread-safe). */
    private final AtomicInteger parkServedTotal = new AtomicInteger(0);

    /**
     * Runs each supplied attraction for the given number of cycles concurrently and
     * returns only once every attraction has finished.
     *
     * @param attractions        attractions to run
     * @param cyclesPerAttraction how many cycles each attraction should attempt
     */
    public void runConcurrently(List<Attraction> attractions, int cyclesPerAttraction) {
        if (attractions.isEmpty()) {
            System.out.println("[Concurrent] No attractions to run.");
            return;
        }

        ExecutorService pool = Executors.newFixedThreadPool(attractions.size());
        List<Callable<Void>> tasks = new ArrayList<>();

        for (Attraction a : attractions) {
            tasks.add(new Callable<Void>() {
                @Override
                public Void call() throws InterruptedException {
                    System.out.println("[Concurrent] " + a.getName() + " started on "
                            + Thread.currentThread().getName());
                    for (int i = 0; i < cyclesPerAttraction; i++) {
                        boolean ran = a.runCycle();
                        if (ran) {
                            // Only this thread runs this attraction, so reading the
                            // count it just recorded is safe; the total is atomic.
                            parkServedTotal.addAndGet(a.getLastCycleServed());
                        }
                        // A cycle takes a moment in a real park; the pause only makes
                        // the overlap between attractions visible in the log.
                        Thread.sleep(CYCLE_PAUSE_MS);
                    }
                    System.out.println("[Concurrent] " + a.getName() + " finished on "
                            + Thread.currentThread().getName());
                    return null;
                }
            });
        }

        try {
            System.out.println("[Concurrent] Running " + attractions.size()
                    + " attraction(s) at the same time...");
            List<Future<Void>> results = pool.invokeAll(tasks); // blocks until all finish
            for (Future<Void> result : results) {
                result.get(); // surface any exception the worker threw
            }
            System.out.println("[Concurrent] All attractions finished.");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("[Concurrent] Main thread interrupted while waiting.");
        } catch (ExecutionException e) {
            System.out.println("[Concurrent] An attraction failed: " + e.getCause());
        } finally {
            pool.shutdown();
        }
    }

    /**
     * @return park-wide number of visitors served so far
     */
    public int getParkServedTotal() {
        return parkServedTotal.get();
    }
}
