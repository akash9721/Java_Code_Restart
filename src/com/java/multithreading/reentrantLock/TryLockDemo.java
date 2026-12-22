package com.java.multithreading.reentrantLock;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.locks.ReentrantLock;

public class TryLockDemo {
    private static final ReentrantLock lock = new ReentrantLock();

    public static void main(String[] args) {
        Runnable task = ()->{
            String name = Thread.currentThread().getName();
            if(lock.tryLock()){
                try {
                    System.out.println(name+" acquire lock for heavy work!");
                    Thread.sleep(5);
                    System.out.println(name + " finished heavy work.");
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                } finally {
                    lock.unlock();
                }
            }
            else{
                System.out.println(name + " found lock BUSY! Diverting to alternative background task...");
            }
        };

//        Thread t1 = new Thread(task);
//        t1.start();
//        Thread t2 = new Thread(task);
//        t2.start();
        // Best Practice: Using try-with-resources manages automatic shutdown
        try (ExecutorService executor = Executors.newFixedThreadPool(4)) {
            // Using a loop to submit the task 4 times
            for (int i = 0; i < 4; i++) {
                executor.submit(task);
            }
        } // The executor automatically shuts down and waits for tasks to finish here
    }
}
