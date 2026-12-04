# SE-314 Software Construction - Lab 11: Concurrency

**Name:** Muhammad Zun U Rain Tahir  |  **CMS ID:** 527352  |  **Class:** BESE 15 B

| File | Task |
|------|------|
| `src/Task1_Multithreading.java` | Two threads (Thread class + Runnable) printing numbers and squares |
| `src/Task2_Synchronization.java` | Shared counter, 3 threads, `synchronized`, race-condition demo |
| `src/Task3_ConcurrentCollections.java` | `CopyOnWriteArrayList` and `ConcurrentHashMap` with readers/writers |
| `src/Task4_BankSystem.java` | Bank account with synchronized, AtomicInteger and unsafe versions |

## Run
```
cd src
javac *.java
java Task1_Multithreading
java Task2_Synchronization
java Task3_ConcurrentCollections
java Task4_BankSystem
```
Requires JDK 8 or later.
