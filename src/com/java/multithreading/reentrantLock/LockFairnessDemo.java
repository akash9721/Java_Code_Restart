package com.java.multithreading.reentrantLock;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.locks.ReentrantLock;

public class LockFairnessDemo {
    private static final ReentrantLock fairLock = new ReentrantLock(true);
    private static int globalCounter=0;

    public static void main(String[] args) {
        Runnable task = ()->{
            String threadName = Thread.currentThread().getName();
            // Each thread attempts to increment the shared counter 3 separate times
            for(int i=0;i<3;i++){
                fairLock.lock();
                try {
                    globalCounter++;
                    System.out.println(threadName+" accessed critical section counter "+globalCounter);
                    // Tiny pause to mimic processing and let other threads queue up at the lock gate
                    Thread.sleep(10);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    fairLock.unlock();
                }
            }
        };
        try(ExecutorService executor = Executors.newFixedThreadPool(3)){
            executor.submit(task);
            executor.submit(task);
            executor.submit(task);
        }
    }
}
