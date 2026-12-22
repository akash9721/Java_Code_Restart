package com.java.multithreading.reentrantLock;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantLock;

public class TryLockTimeoutDemo {
    private static final ReentrantLock LOCK = new ReentrantLock();

    public static void main(String[] args) {
        Runnable databaseTask=()->{
            String ThreadName=Thread.currentThread().getName();
            try {
                if(LOCK.tryLock(50, TimeUnit.MILLISECONDS)){
                    try {
                        System.out.println(ThreadName + " acquired DB lock successfully.");
                        Thread.sleep(100);
                        System.out.println(ThreadName+" completed DB task");
                    }finally {
                        LOCK.unlock();
                        System.out.println(ThreadName + " released DB lock.");
                    }
                }
                else {
                    System.out.println(ThreadName+" FAILED: Connection timeout after 50ms. Try again later.");
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        };

        try (ExecutorService executor = Executors.newFixedThreadPool(2)) {
            executor.submit(databaseTask);
            // Give the first thread a tiny head start to make sure it grabs the lock first
            Thread.sleep(10);
            executor.submit(databaseTask);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
