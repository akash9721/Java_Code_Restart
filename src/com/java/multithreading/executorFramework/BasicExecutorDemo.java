package com.java.multithreading.executorFramework;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class BasicExecutorDemo {
    public static void main(String[] args) {

        // 1. Define the task using a Lambda expression
        Runnable task = () -> {
            System.out.println(Thread.currentThread().getName() + " is processing an order.");
        };

        // 2. Create a managed Thread Pool with exactly 3 worker threads
        // Using modern try-with-resources (Java 19+) for automatic cleanup
        try (ExecutorService executor = Executors.newFixedThreadPool(3)) {

            // 3. Submit 5 tasks to the pool.
            // The framework will automatically assign these 5 tasks to the 3 available threads.
            for (int i = 0; i < 5; i++) {
                executor.submit(task);
            }
        } // The executor automatically shuts down and finishes all tasks here
    }
}
