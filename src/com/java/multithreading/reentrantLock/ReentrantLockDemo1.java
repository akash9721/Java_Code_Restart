package com.java.multithreading.reentrantLock;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.locks.ReentrantLock;

public class ReentrantLockDemo1 {

    private static final ReentrantLock lock = new ReentrantLock();
    public static void main(String[] args) {

        Runnable task= ()->{
            lock.lock();
            try {
                for(int i=1;i<=3;i++){
                    System.out.println(Thread.currentThread().getName()+" "+i);
                }
            }
            finally {
                lock.unlock();
            }
        };

        try(ExecutorService executor= Executors.newFixedThreadPool(4)){
            executor.submit(task);
            executor.submit(task);
            executor.submit(task);
            executor.submit(task);
        }
    }
}
