
/*
What it is: An elastic thread pool that creates new threads dynamically as needed.
How it works: If a thread is idle for 60 seconds, it is terminated. It uses a SynchronousQueue which holds 0 elements, forcing immediate handoffs.
Use Case: Short-lived, asynchronous tasks where execution spikes unpredictably (e.g., short web-request handling). Warning: Can cause OutOfMemoryError if flooded.
* */

package com.java.multithreading.executorFramework;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class CachedThreadPoolDemo {
    public static void main(String[] args) throws InterruptedException {
        try (ExecutorService executor = Executors.newCachedThreadPool()) {
            for (int i = 1; i <= 3; i++) {
                final int taskId = i;
                executor.submit(() -> {
                    System.out.println(Thread.currentThread().getName() + " handling Task " + taskId);
                });
            }
            // Give threads time to become idle
            Thread.sleep(100);

            // Submitting a new task will reuse an existing idle thread instead of creating thread-4
            executor.submit(() -> System.out.println(Thread.currentThread().getName() + " reusing thread for Task 4"));
        }
    }
}
