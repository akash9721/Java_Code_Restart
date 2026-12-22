package com.java.multithreading.executorFramework;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

public class EvenOddCounter {

    // Shared state variables
    private static final ReentrantLock lock = new ReentrantLock();
    private static final Condition condition = lock.newCondition();
    private static int counter = 1;
    private static final int MAX = 20;

    public static void main(String[] args) {

        // 1. Task specifically for printing ODD numbers
        Runnable oddTask = () -> {
            while (counter <= MAX) {
                lock.lock();
                try {
                    // While the counter is EVEN, this thread must wait
                    while (counter % 2 == 0 && counter <= MAX) {
                        condition.await();
                    }

                    // Double check bound before printing
                    if (counter <= MAX) {
                        System.out.println(Thread.currentThread().getName() + " (ODD Thread) -> " + counter);
                        counter++;
                        condition.signal(); // Wake up the even thread waiting in queue
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    lock.unlock();
                }
            }
        };

        // 2. Task specifically for printing EVEN numbers
        Runnable evenTask = () -> {
            while (counter <= MAX) {
                lock.lock();
                try {
                    // While the counter is ODD, this thread must wait
                    while (counter % 2 != 0 && counter <= MAX) {
                        condition.await();
                    }

                    if (counter <= MAX) {
                        System.out.println(Thread.currentThread().getName() + " (EVEN Thread) -> " + counter);
                        counter++;
                        condition.signal(); // Wake up the odd thread waiting in queue
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    lock.unlock();
                }
            }
        };

        // 3. Executing the 2 persistent tasks using your FixedThreadPool(2)
        try (ExecutorService executor = Executors.newFixedThreadPool(2)) {
            executor.submit(oddTask);
            executor.submit(evenTask);
        } // Executor service cleanly shuts down automatically here once tasks conclude
    }
}
