
//        What it is: A pool with a strict, unchanging maximum number of threads.
//        How it works: If all threads are busy, extra tasks wait in an unbounded FIFO queue (LinkedBlockingQueue).
//        Use Case: When you want to limit resource consumption (e.g., limiting database connections to 10).
package com.java.multithreading.executorFramework;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class FixedThreadPoolDemo {
    public static void main(String[] args) {
        // Creates a pool with exactly 2 worker threads
        try (ExecutorService executor = Executors.newFixedThreadPool(2)) {
            for (int i = 1; i <= 4; i++) {
                final int taskId = i;
                executor.submit(() -> {
                    System.out.println(Thread.currentThread().getName() + " executing Task " + taskId);
                    try {
                        Thread.sleep(50);
                    }
                    catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                });
            }
        } // Auto-closes here
    }
}
