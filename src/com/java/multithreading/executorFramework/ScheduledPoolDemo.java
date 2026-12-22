/*
What it is: A pool designed to execute tasks after a specific delay or repeatedly at intervals.
Use Case: Background maintenance tasks, heartbeats, or cleanup jobs (e.g., sweeping temporary files every 24 hours).
* */


package com.java.multithreading.executorFramework;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class ScheduledPoolDemo {
    public static void main(String[] args) throws InterruptedException {
        // ScheduledExecutorService is a sub-interface with scheduling capabilities
        try (ScheduledExecutorService executor = Executors.newScheduledThreadPool(1)) {

            System.out.println("Submitting task at: " + System.currentTimeMillis());

            // Schedule a task to run once after a 2-second delay
            executor.schedule(() -> {
                System.out.println(Thread.currentThread().getName() + " ran delayed task at: " + System.currentTimeMillis());
            }, 2, TimeUnit.SECONDS);

            // Keep main alive long enough to see execution
            Thread.sleep(2500);
        }
    }
}
