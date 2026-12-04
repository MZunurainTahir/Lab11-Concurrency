public class Task1_Multithreading {

    // Thread created by extending the Thread class: prints 1..10
    static class NumberThread extends Thread {
        NumberThread() { super("Number-Thread"); }
        @Override
        public void run() {
            for (int i = 1; i <= 10; i++) {
                System.out.println("[" + getName() + "] Number : " + i);
                pause(50);
            }
        }
    }

    // Thread created by implementing the Runnable interface: prints squares 1..10
    static class SquareTask implements Runnable {
        @Override
        public void run() {
            for (int i = 1; i <= 10; i++) {
                System.out.println("[" + Thread.currentThread().getName() + "] Square : " + i + "^2 = " + (i * i));
                pause(50);
            }
        }
    }

    private static void pause(long ms) {
        try { Thread.sleep(ms); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
    }

    public static void main(String[] args) throws InterruptedException {
        Thread t1 = new NumberThread();                         // Thread class
        Thread t2 = new Thread(new SquareTask(), "Square-Thread"); // Runnable interface

        System.out.println("Starting both threads...");
        t1.start();
        t2.start();

        t1.join();
        t2.join();
        System.out.println("Both threads finished. Main thread exiting.");
    }
}
