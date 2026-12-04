public class Task2_Synchronization {

    // Shared counter WITHOUT synchronization (race condition possible)
    static class UnsafeCounter {
        private int count = 0;
        public void increment() {                      // read-modify-write: NOT atomic
            int temp = count;                          // 1. read
            Thread.yield();                            // (widens the race window so it is visible)
            count = temp + 1;                          // 2. write back (may overwrite another thread's update)
        }
        public int get() { return count; }
    }

    // Shared counter WITH synchronization (thread safe)
    static class SafeCounter {
        private int count = 0;
        public synchronized void increment() { count++; }
        public synchronized int get() { return count; }
    }

    interface Counter { void increment(); int get(); }

    static int run(Counter c, int threads, int incrementsEach) throws InterruptedException {
        Thread[] ts = new Thread[threads];
        for (int i = 0; i < threads; i++) {
            ts[i] = new Thread(() -> {
                for (int k = 0; k < incrementsEach; k++) c.increment();
            }, "Worker-" + (i + 1));
            ts[i].start();
        }
        for (Thread t : ts) t.join();
        return c.get();
    }

    public static void main(String[] args) throws InterruptedException {
        // Part 1: the lab requirement - 3 threads x 100 increments, synchronized
        SafeCounter safe = new SafeCounter();
        int result = run(new Counter() {
            public void increment() { safe.increment(); }
            public int get() { return safe.get(); }
        }, 3, 100);
        System.out.println("=== Lab requirement: 3 threads x 100 increments (synchronized) ===");
        System.out.println("Expected = 300, Actual = " + result + (result == 300 ? "  -> CORRECT" : "  -> WRONG"));

        // Part 2: demonstrate the race condition with a heavier load
        int load = 20_000;
        UnsafeCounter u = new UnsafeCounter();
        SafeCounter s = new SafeCounter();
        int unsafeResult = run(new Counter() {
            public void increment() { u.increment(); }
            public int get() { return u.get(); }
        }, 3, load);
        int safeResult = run(new Counter() {
            public void increment() { s.increment(); }
            public int get() { return s.get(); }
        }, 3, load);

        System.out.println();
        System.out.println("=== Race condition demo: 3 threads x " + load + " increments ===");
        System.out.println("Expected             = " + (3 * load));
        System.out.println("Without synchronized = " + unsafeResult + "  (lost updates: " + (3 * load - unsafeResult) + ")");
        System.out.println("With synchronized    = " + safeResult + "  (lost updates: " + (3 * load - safeResult) + ")");
    }
}
