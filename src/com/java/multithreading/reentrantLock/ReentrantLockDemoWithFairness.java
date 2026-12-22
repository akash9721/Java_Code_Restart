package com.java.multithreading.reentrantLock;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.locks.ReentrantLock;

public class ReentrantLockDemoWithFairness {

    private static final ReentrantLock lock = new ReentrantLock();
    public static void main(String[] args) throws InterruptedException {

        Runnable task = () -> {
            lock.lock();
            try {
                for (int i = 1; i <= 3; i++) {
                    System.out.println(Thread.currentThread().getName() + " " + i);
                }
            } finally {
                lock.unlock();
            }
        };

        try (ExecutorService executor = Executors.newFixedThreadPool(4)){
        executor.submit(task);
        Thread.sleep(40);
        executor.submit(task);
        Thread.sleep(40);
        executor.submit(task);
        Thread.sleep(40);
        executor.submit(task);
        Thread.sleep(40);
    }
    }
}
