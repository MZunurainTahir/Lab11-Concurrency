import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;

public class Task4_BankSystem {

    // Version 1: synchronized methods
    static class SyncAccount {
        private int balance;
        SyncAccount(int initial) { balance = initial; }
        public synchronized void deposit(int amt) { balance += amt; }
        public synchronized boolean withdraw(int amt) {
            if (balance >= amt) { balance -= amt; return true; }
            return false;                                    // insufficient funds
        }
        public synchronized int getBalance() { return balance; }
    }

    // Version 2: lock-free using AtomicInteger (compare-and-set loop)
    static class AtomicAccount {
        private final AtomicInteger balance;
        AtomicAccount(int initial) { balance = new AtomicInteger(initial); }
        public void deposit(int amt) { balance.addAndGet(amt); }
        public boolean withdraw(int amt) {
            while (true) {
                int cur = balance.get();
                if (cur < amt) return false;
                if (balance.compareAndSet(cur, cur - amt)) return true;
            }
        }
        public int getBalance() { return balance.get(); }
    }

    // Version 3: UNSAFE - for comparison only
    static class UnsafeAccount {
        private int balance;
        UnsafeAccount(int initial) { balance = initial; }
        public void deposit(int amt) { balance += amt; }
        public boolean withdraw(int amt) {
            if (balance >= amt) { balance -= amt; return true; }
            return false;
        }
        public int getBalance() { return balance; }
    }

    interface Account { void deposit(int a); boolean withdraw(int a); int getBalance(); }

    static final int CLIENTS = 8, OPS = 20_000, INITIAL = 1000;

    static void simulate(String name, Account acc, boolean verbose) throws InterruptedException {
        AtomicInteger deposited = new AtomicInteger(), withdrawn = new AtomicInteger();
        AtomicInteger okW = new AtomicInteger(), failedW = new AtomicInteger();
        Thread[] clients = new Thread[CLIENTS];
        for (int c = 0; c < CLIENTS; c++) {
            final int id = c + 1;
            clients[c] = new Thread(() -> {
                Random rnd = new Random(id * 31L);
                for (int i = 0; i < OPS; i++) {
                    int amt = 1 + rnd.nextInt(100);
                    if (rnd.nextBoolean()) { acc.deposit(amt); deposited.addAndGet(amt); }
                    else if (acc.withdraw(amt)) { withdrawn.addAndGet(amt); okW.incrementAndGet(); }
                    else failedW.incrementAndGet();
                }
            }, "Client-" + id);
        }
        for (Thread t : clients) t.start();
        for (Thread t : clients) t.join();

        int expected = INITIAL + deposited.get() - withdrawn.get();
        int actual = acc.getBalance();
        System.out.println("--- " + name + " ---");
        System.out.println("Initial balance        : " + INITIAL);
        System.out.println("Total deposited        : " + deposited.get());
        System.out.println("Total withdrawn        : " + withdrawn.get() + " (" + okW.get() + " successful, " + failedW.get() + " rejected: insufficient funds)");
        System.out.println("Expected final balance : " + expected);
        System.out.println("Actual final balance   : " + actual);
        System.out.println("Result                 : " + (expected == actual ? "ACCURATE" : "INCONSISTENT (difference " + (actual - expected) + ")"));
        System.out.println();
    }

    public static void main(String[] args) throws InterruptedException {
        System.out.println("Bank simulation: " + CLIENTS + " client threads x " + OPS + " random operations each\n");

        SyncAccount s = new SyncAccount(INITIAL);
        simulate("Synchronized account", new Account() {
            public void deposit(int a) { s.deposit(a); }
            public boolean withdraw(int a) { return s.withdraw(a); }
            public int getBalance() { return s.getBalance(); }
        }, true);

        AtomicAccount a = new AtomicAccount(INITIAL);
        simulate("AtomicInteger account", new Account() {
            public void deposit(int x) { a.deposit(x); }
            public boolean withdraw(int x) { return a.withdraw(x); }
            public int getBalance() { return a.getBalance(); }
        }, true);

        UnsafeAccount u = new UnsafeAccount(INITIAL);
        simulate("Unsafe account (no synchronization)", new Account() {
            public void deposit(int x) { u.deposit(x); }
            public boolean withdraw(int x) { return u.withdraw(x); }
            public int getBalance() { return u.getBalance(); }
        }, true);
    }
}
