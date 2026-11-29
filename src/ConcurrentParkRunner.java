import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Runs several attractions concurrently and keeps a single park-wide tally.
 *
 * Part 8:
 *  - A fixed thread pool hands each attraction's cycles to a worker thread instead of
 *    creating a thread by hand.
 *  - A {@link CountDownLatch} makes the main program wait until every attraction has
 *    finished before reporting the total.
 *  - The shared served-visitor total is an {@link AtomicInteger} so concurrent updates
 *    cannot lose increments.
 */
public class ConcurrentParkRunner {

    /** Park-wide total of visitors served across all attractions (thread-safe). */
    private final AtomicInteger parkServedTotal = new AtomicInteger(0);

    /**
     * Runs each supplied attraction for the given number of cycles concurrently.
     *
     * @param attractions attractions to run
     * @param cyclesPerAttraction how many cycles each attraction should attempt
     */
    public void runConcurrently(List<Attraction> attractions, int cyclesPerAttraction) {
        int poolSize = Math.max(1, attractions.size());
        ExecutorService pool = Executors.newFixedThreadPool(poolSize);
        CountDownLatch finished = new CountDownLatch(attractions.size());

        for (Attraction a : attractions) {
            pool.submit(() -> {
                try {
                    for (int i = 0; i < cyclesPerAttraction; i++) {
                        int before = a.getVisitHistory().size();
                        boolean ran = a.runCycle();
                        if (ran) {
                            int served = a.getVisitHistory().size() - before;
                            parkServedTotal.addAndGet(served);
                        }
                        // Small pause so the concurrent interleaving is visible.
                        Thread.sleep(50);
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    System.out.println("[Concurrent] Interrupted while running "
                            + a.getName());
                } finally {
                    finished.countDown();
                }
            });
        }

        try {
            System.out.println("[Concurrent] Waiting for all attractions to finish...");
            finished.await();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("[Concurrent] Main thread interrupted while waiting.");
        } finally {
            pool.shutdown();
        }

        System.out.println("[Concurrent] All attractions finished.");
    }

    /**
     * @return park-wide number of visitors served so far
     */
    public int getParkServedTotal() {
        return parkServedTotal.get();
    }
}
