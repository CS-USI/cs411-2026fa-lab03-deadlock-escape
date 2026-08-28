// Lab 3: The Deadlock Escape -- starter (DEADLOCKS ON PURPOSE, as shipped).
//
// Compile: javac DeadlockEscape.java
// Run:     java DeadlockEscape
//
// As shipped, every philosopher grabs their left fork then blocks
// forever waiting on their right fork -- this reliably deadlocks
// within a few seconds. Your job (Part B): confirm the deadlock with
// a thread dump, then fix Philosopher.run() to use tryLock() with a
// timeout and randomized backoff. Do not change the class/method
// signatures below.

import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.locks.ReentrantLock;

public class DeadlockEscape {

    static final int NUM_PHILOSOPHERS = 5;
    static final int MEALS_REQUIRED = 3;
    static final AtomicInteger mealsEatenTotal = new AtomicInteger(0);
    static final int[] mealsPerPhilosopher = new int[NUM_PHILOSOPHERS];

    static class Philosopher implements Runnable {
        final int id;
        final ReentrantLock leftFork;
        final ReentrantLock rightFork;
        int mealsEaten = 0;

        Philosopher(int id, ReentrantLock leftFork, ReentrantLock rightFork) {
            this.id = id;
            this.leftFork = leftFork;
            this.rightFork = rightFork;
        }

        @Override
        public void run() {
            // TODO (Part B, Requirement 2 and 3): replace this naive
            // blocking lock()/lock() sequence with
            // tryLock(timeout, TimeUnit) for BOTH forks. If either
            // acquisition fails within the timeout, release whatever
            // fork you DID acquire and retry after a short, RANDOMIZED
            // backoff delay (not a fixed delay -- see Part A, Question 4
            // on livelock). Keep eating until mealsEaten >= MEALS_REQUIRED,
            // then exit the loop and record your final count into
            // mealsPerPhilosopher[id] and increment mealsEatenTotal.
            while (mealsEaten < MEALS_REQUIRED) {
                leftFork.lock();
                // Hold the left fork briefly before reaching for the right
                // one -- without this, the critical section below is so
                // short that all 5 threads can race through their full
                // meal count without ever overlapping, and the deadlock
                // never actually happens. This sleep is what guarantees
                // every philosopher is holding their left fork and blocked
                // on their right at the same moment (the circular wait).
                try {
                    Thread.sleep(50);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                rightFork.lock();
                try {
                    mealsEaten++;
                    mealsEatenTotal.incrementAndGet();
                    System.out.println("Philosopher " + id + " is eating (meal " + mealsEaten + ")");
                } finally {
                    rightFork.unlock();
                    leftFork.unlock();
                }
            }
            mealsPerPhilosopher[id] = mealsEaten;
        }
    }

    public static void main(String[] args) throws InterruptedException {
        ReentrantLock[] forks = new ReentrantLock[NUM_PHILOSOPHERS];
        for (int i = 0; i < NUM_PHILOSOPHERS; i++) {
            forks[i] = new ReentrantLock();
        }

        Thread[] threads = new Thread[NUM_PHILOSOPHERS];
        for (int i = 0; i < NUM_PHILOSOPHERS; i++) {
            // Classic setup: every philosopher grabs the LEFT fork first,
            // then the RIGHT -- this symmetry is exactly what causes the
            // circular wait. Philosopher i's left fork is forks[i], right
            // fork is forks[(i + 1) % NUM_PHILOSOPHERS].
            ReentrantLock left = forks[i];
            ReentrantLock right = forks[(i + 1) % NUM_PHILOSOPHERS];
            threads[i] = new Thread(new Philosopher(i, left, right), "Philosopher-" + i);
        }

        long startTime = System.currentTimeMillis();
        for (Thread t : threads) {
            t.start();
        }

        // TODO (Part B, Requirement 4): the program must terminate
        // cleanly (all threads joined) within 30 seconds. As shipped
        // (naive blocking locks), this join() will hang forever --
        // that hang IS your deadlock evidence (capture a thread dump
        // with `jstack <pid>` while it's hanging, per Requirement 1).
        for (Thread t : threads) {
            t.join();
        }

        long elapsedMs = System.currentTimeMillis() - startTime;
        System.out.println("\n--- Meal Summary (" + elapsedMs + "ms) ---");
        for (int i = 0; i < NUM_PHILOSOPHERS; i++) {
            System.out.println("Philosopher " + i + " ate " + mealsPerPhilosopher[i] + " times");
        }

        boolean everyoneAte = true;
        for (int meals : mealsPerPhilosopher) {
            if (meals < MEALS_REQUIRED) {
                everyoneAte = false;
            }
        }

        if (everyoneAte && elapsedMs < 30000) {
            System.out.println("\nSUCCESS TOKEN: FIVE-PHILOSOPHERS-FED");
        } else {
            System.out.println("\nNot every philosopher ate " + MEALS_REQUIRED + " times within 30s. No token issued.");
        }
    }
}
