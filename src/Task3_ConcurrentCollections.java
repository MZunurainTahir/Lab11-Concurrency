import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicInteger;

public class Task3_ConcurrentCollections {

    static final int WRITERS = 4, READERS = 2, ITEMS_PER_WRITER = 250;

    public static void main(String[] args) throws InterruptedException {
        List<String> sharedList = new CopyOnWriteArrayList<>();
        Map<String, Integer> sharedMap = new ConcurrentHashMap<>();
        AtomicInteger readPasses = new AtomicInteger();   // how many full reads finished without error
        AtomicInteger readErrors = new AtomicInteger();   // ConcurrentModificationException count

        Thread[] threads = new Thread[WRITERS + READERS];

        // Writer threads: add to the list and update the map concurrently
        for (int w = 0; w < WRITERS; w++) {
            final int id = w + 1;
            threads[w] = new Thread(() -> {
                for (int i = 1; i <= ITEMS_PER_WRITER; i++) {
                    sharedList.add("Writer-" + id + "-item-" + i);
                    sharedMap.merge("Writer-" + id, 1, Integer::sum);   // atomic per-key update
                    sharedMap.merge("TOTAL", 1, Integer::sum);
                }
            }, "Writer-" + id);
        }

        // Reader threads: iterate the list while writers are still modifying it
        for (int r = 0; r < READERS; r++) {
            threads[WRITERS + r] = new Thread(() -> {
                for (int pass = 0; pass < 200; pass++) {
                    try {
                        int seen = 0;
                        for (String s : sharedList) seen++;       // iterator works on a snapshot
                        readPasses.incrementAndGet();
                    } catch (Exception e) {
                        readErrors.incrementAndGet();
                    }
                }
            }, "Reader-" + (r + 1));
        }

        for (Thread t : threads) t.start();
        for (Thread t : threads) t.join();

        int expected = WRITERS * ITEMS_PER_WRITER;
        System.out.println("=== CopyOnWriteArrayList / ConcurrentHashMap ===");
        System.out.println("Writers: " + WRITERS + ", Readers: " + READERS + ", items per writer: " + ITEMS_PER_WRITER);
        System.out.println("List size       : " + sharedList.size() + " (expected " + expected + ")");
        System.out.println("Map TOTAL       : " + sharedMap.get("TOTAL") + " (expected " + expected + ")");
        for (int w = 1; w <= WRITERS; w++)
            System.out.println("Map Writer-" + w + "    : " + sharedMap.get("Writer-" + w) + " (expected " + ITEMS_PER_WRITER + ")");
        System.out.println("Reader passes   : " + readPasses.get() + " completed, " + readErrors.get() + " ConcurrentModificationException");
        boolean ok = sharedList.size() == expected && sharedMap.get("TOTAL") == expected && readErrors.get() == 0;
        System.out.println("Result          : " + (ok ? "ALL CHECKS PASSED" : "FAILED"));
    }
}
